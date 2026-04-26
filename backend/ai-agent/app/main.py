from __future__ import annotations

import math
import uuid
from datetime import datetime, timezone

import numpy as np
from fastapi import FastAPI
from pydantic import BaseModel, Field
from sqlalchemy import text

from .config import settings
from .db import SessionLocal


class AskRequest(BaseModel):
    userId: uuid.UUID = Field(alias="userId")
    question: str


class AskResponse(BaseModel):
    answer: str
    references: list[str]


app = FastAPI(title=settings.app_name)


def _hash_embedding(value: str, dimensions: int) -> list[float]:
    tokens = value.lower().split()
    vector = np.zeros(dimensions, dtype=np.float32)
    for token in tokens:
        seed = sum(ord(char) for char in token)
        index = seed % dimensions
        vector[index] += 1.0
    norm = np.linalg.norm(vector)
    if norm:
        vector /= norm
    return vector.tolist()


def _cosine_similarity(left: list[float], right: list[float]) -> float:
    numerator = sum(a * b for a, b in zip(left, right))
    left_norm = math.sqrt(sum(a * a for a in left))
    right_norm = math.sqrt(sum(b * b for b in right))
    if not left_norm or not right_norm:
      return 0.0
    return numerator / (left_norm * right_norm)


def _upsert_context_chunks(session, user_id: uuid.UUID) -> list[str]:
    utilities = session.execute(
        text(
            """
            SELECT billing_month, electricity_usage, water_usage, total_cost
            FROM utility_snapshots
            WHERE user_id = :user_id
            ORDER BY billing_month DESC
            LIMIT 6
            """
        ),
        {"user_id": user_id},
    ).mappings().all()

    contract = session.execute(
        text(
            """
            SELECT c.start_date, c.end_date, c.monthly_rent, c.benefits, r.code AS room_code
            FROM contracts c
            JOIN rooms r ON r.id = c.room_id
            WHERE c.user_id = :user_id
            ORDER BY c.end_date DESC
            LIMIT 1
            """
        ),
        {"user_id": user_id},
    ).mappings().first()

    habits = session.execute(
        text(
            """
            SELECT average_electricity_usage, average_water_usage, preferred_payment_day, notes
            FROM user_habit_profiles
            WHERE user_id = :user_id
            LIMIT 1
            """
        ),
        {"user_id": user_id},
    ).mappings().first()

    chunks = []
    if utilities:
        utility_text = " | ".join(
            f"Tháng {row['billing_month']}: điện {row['electricity_usage']} kWh, nước {row['water_usage']} m3, tổng {row['total_cost']} VND"
            for row in utilities
        )
        chunks.append(("utility-history", "recent-utilities", utility_text))

    if contract:
        chunks.append(
            (
                "contract",
                "active-contract",
                f"Phòng {contract['room_code']}, bắt đầu {contract['start_date']}, kết thúc {contract['end_date']}, tiền thuê {contract['monthly_rent']} VND, quyền lợi: {contract['benefits']}",
            )
        )

    if habits:
        chunks.append(
            (
                "habit-profile",
                "habit-profile",
                f"Trung bình điện {habits['average_electricity_usage']} kWh, trung bình nước {habits['average_water_usage']} m3, ngày thanh toán ưu tiên {habits['preferred_payment_day']}, ghi chú: {habits['notes']}",
            )
        )

    for source_type, source_ref, content in chunks:
        embedding = _hash_embedding(content, settings.embedding_dimensions)
        session.execute(
            text(
                """
                INSERT INTO knowledge_chunks (id, user_id, source_type, source_ref, content, embedding, metadata)
                VALUES (:id, :user_id, :source_type, :source_ref, :content, CAST(:embedding AS vector), '{}'::jsonb)
                ON CONFLICT DO NOTHING
                """
            ),
            {
                "id": uuid.uuid4(),
                "user_id": user_id,
                "source_type": source_type,
                "source_ref": source_ref,
                "content": content,
                "embedding": str(embedding),
            },
        )
    return [source_ref for _, source_ref, _ in chunks]


def _load_chunks(session, user_id: uuid.UUID) -> list[dict]:
    rows = session.execute(
        text(
            """
            SELECT source_type, source_ref, content
            FROM knowledge_chunks
            WHERE user_id = :user_id
            ORDER BY updated_at DESC
            LIMIT 12
            """
        ),
        {"user_id": user_id},
    ).mappings().all()

    return [
        {
            "source_type": row["source_type"],
            "source_ref": row["source_ref"],
            "content": row["content"],
            "embedding": _hash_embedding(row["content"], settings.embedding_dimensions),
        }
        for row in rows
    ]


def _ensure_session(session, user_id: uuid.UUID) -> uuid.UUID:
    session_row = session.execute(
        text("SELECT id FROM ai_chat_sessions WHERE user_id = :user_id ORDER BY updated_at DESC LIMIT 1"),
        {"user_id": user_id},
    ).scalar_one_or_none()
    if session_row:
        return session_row

    session_id = uuid.uuid4()
    session.execute(
        text(
            """
            INSERT INTO ai_chat_sessions (id, user_id, last_summary)
            VALUES (:id, :user_id, :last_summary)
            """
        ),
        {"id": session_id, "user_id": user_id, "last_summary": "Session created"},
    )
    return session_id


def _store_chat_message(session, session_id: uuid.UUID, sender_type: str, content: str):
    embedding = _hash_embedding(content, settings.embedding_dimensions)
    session.execute(
        text(
            """
            INSERT INTO ai_chat_messages (id, session_id, sender_type, content, embedding)
            VALUES (:id, :session_id, :sender_type, :content, CAST(:embedding AS vector))
            """
        ),
        {
            "id": uuid.uuid4(),
            "session_id": session_id,
            "sender_type": sender_type,
            "content": content,
            "embedding": str(embedding),
        },
    )


@app.get("/health")
def health():
    return {"status": "ok", "time": datetime.now(timezone.utc)}


@app.post("/ask", response_model=AskResponse)
def ask(request: AskRequest):
    with SessionLocal.begin() as session:
        session_id = _ensure_session(session, request.userId)
        _upsert_context_chunks(session, request.userId)
        chunks = _load_chunks(session, request.userId)
        question_embedding = _hash_embedding(request.question, settings.embedding_dimensions)
        ranked = sorted(
            chunks,
            key=lambda chunk: _cosine_similarity(question_embedding, chunk["embedding"]),
            reverse=True,
        )[:3]
        references = [chunk["source_ref"] for chunk in ranked]
        context = " ".join(chunk["content"] for chunk in ranked)
        answer = (
            f"AI agent đang trả lời từ dữ liệu PostgreSQL của người dùng {request.userId}. "
            f"Ngữ cảnh chính: {context}. "
            f"Kết luận ngắn gọn: hãy ưu tiên đối chiếu tháng gần nhất, thời hạn hợp đồng và xu hướng điện nước trước khi ra quyết định."
        )
        _store_chat_message(session, session_id, "USER", request.question)
        _store_chat_message(session, session_id, "AI_AGENT", answer)
        session.execute(
            text("UPDATE ai_chat_sessions SET updated_at = NOW(), last_summary = :summary WHERE id = :id"),
            {"summary": answer[:1000], "id": session_id},
        )
    return AskResponse(answer=answer, references=references)
