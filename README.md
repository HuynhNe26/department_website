# Department Website

Hệ thống quản trị viên quản lý phòng trọ theo mô hình monorepo:

- `backend`: Spring Boot, PostgreSQL, WebSocket, Cloudinary, JWT cookie auth, audit đăng nhập, dashboard admin, AI gateway.
- `frontend/web`: React web responsive cho điện thoại, máy tính bảng và desktop.
- `frontend/mobile`: React Native/Expo companion app cho cư dân.
- `backend/ai-agent`: Python FastAPI RAG agent đọc dữ liệu từ PostgreSQL.

## Kiến trúc chính

- `Access token` lưu trong cookie HttpOnly, sống 15 phút.
- `Refresh token` lưu trong cookie HttpOnly, sống 7 ngày và được xoay vòng khi refresh.
- `PostgreSQL + pgvector` lưu dữ liệu nghiệp vụ, lịch sử AI chat và knowledge chunks.
- `Cloudinary` lưu ảnh điện, ảnh nước, ảnh xác nhận thanh toán, ảnh sự cố.
- `WebSocket` phục vụ chat realtime và tín hiệu cuộc gọi.
- `Docker + GitHub Actions` hỗ trợ deploy thực tế.

## Chạy local

1. Tạo `.env` từ `.env.example`.
2. Điền `CLOUDINARY_URL`, `JWT_ACCESS_SECRET`, `JWT_REFRESH_SECRET`.
3. Chạy:

```bash
docker compose up --build
```

4. Web chạy ở `http://localhost:3000`, backend ở `http://localhost:8080`, AI agent ở `http://localhost:8100`.

## Tài khoản admin seed

- Email: `admin@department.local`
- Password: `Admin@123456`

## Chạy từng phần

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

### Frontend web

```bash
cd frontend/web
npm install
npm run dev
```

### React Native

```bash
cd frontend/mobile
npm install
npx expo start
```

Hãy cấu hình `EXPO_PUBLIC_API_URL` trỏ tới backend mà thiết bị thật truy cập được.

## API nền đã có

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/users/me`
- `GET /api/admin/dashboard`
- `GET/POST /api/admin/rooms`
- `POST /api/admin/contracts`
- `POST /api/admin/utilities`
- `GET /api/admin/utilities?month=YYYY-MM-DD`
- `GET /api/admin/payments?month=YYYY-MM-DD`
- `GET /api/admin/incidents`
- `GET /api/payments/me`
- `POST /api/payments/{paymentId}/proof`
- `PATCH /api/payments/{paymentId}/confirm`
- `GET /api/incidents/me`
- `POST /api/incidents`
- `GET /api/chat/conversations`
- `GET /api/chat/conversations/{id}/messages`
- `POST /api/chat/conversations/{id}/messages`
- `POST /api/chat/conversations/{id}/signals`
- `POST /api/ai/ask`

## Tài liệu deploy

Hướng dẫn AWS/VPS chuyên nghiệp nằm ở `docs/DEPLOY_AWS_VPS.md`.
