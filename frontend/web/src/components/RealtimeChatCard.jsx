import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { PhoneCall, SendHorizonal } from 'lucide-react';
import { useEffect, useEffectEvent, useState } from 'react';
import { api, endpoints } from '../lib/api.js';
import { dateLabel } from '../lib/format.js';
import { SectionCard } from './SectionCard.jsx';

export function RealtimeChatCard({ title, subtitle, compact = false }) {
  const [conversations, setConversations] = useState([]);
  const [activeConversationId, setActiveConversationId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState('');
  const [signalState, setSignalState] = useState('Chưa có tín hiệu cuộc gọi');

  useEffect(() => {
    api.get('/api/chat/conversations')
      .then(({ data }) => {
        setConversations(data);
        setActiveConversationId((current) => current ?? data[0]?.id ?? null);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!activeConversationId) {
      return;
    }

    api.get(`/api/chat/conversations/${activeConversationId}/messages`)
      .then(({ data }) => setMessages(data))
      .catch(() => {});
  }, [activeConversationId]);

  const onIncomingMessage = useEffectEvent((payload) => {
    setMessages((current) => [...current, JSON.parse(payload.body)]);
  });

  const onIncomingSignal = useEffectEvent((payload) => {
    const signal = JSON.parse(payload.body);
    setSignalState(`Tín hiệu ${signal.action} lúc ${new Date().toLocaleTimeString('vi-VN')}`);
  });

  useEffect(() => {
    if (!activeConversationId) {
      return undefined;
    }

    const client = new Client({
      webSocketFactory: () => new SockJS(endpoints.ws),
      reconnectDelay: 5000,
    });

    client.onConnect = () => {
      client.subscribe(`/topic/conversations/${activeConversationId}`, onIncomingMessage);
      client.subscribe(`/topic/calls/${activeConversationId}`, onIncomingSignal);
    };

    client.activate();
    return () => client.deactivate();
  }, [activeConversationId, onIncomingMessage, onIncomingSignal]);

  const sendMessage = async () => {
    if (!draft.trim() || !activeConversationId) {
      return;
    }

    await api.post(`/api/chat/conversations/${activeConversationId}/messages`, {
      content: draft,
      messageType: 'TEXT',
      attachmentUrl: null,
    });
    setDraft('');
  };

  const sendSignal = async (action) => {
    if (!activeConversationId) {
      return;
    }

    const activeConversation = conversations.find((conversation) => conversation.id === activeConversationId);
    await api.post(`/api/chat/conversations/${activeConversationId}/signals`, {
      action,
      payload: 'socket-call-request',
      targetUserId: activeConversation?.adminId ?? activeConversation?.tenantId,
    });
  };

  return (
    <SectionCard
      className={compact ? 'chat-card compact' : 'chat-card'}
      title={title}
      subtitle={subtitle}
      actions={(
        <button className="soft-button" type="button" onClick={() => sendSignal('CALL_REQUEST')}>
          <PhoneCall size={16} />
          Gọi qua socket
        </button>
      )}
    >
      <div className="chat-grid">
        <div className="conversation-list">
          {conversations.length === 0 ? <p className="muted">Chưa có hội thoại nào.</p> : null}
          {conversations.map((conversation) => (
            <button
              key={conversation.id}
              className={`conversation-pill ${conversation.id === activeConversationId ? 'active' : ''}`}
              type="button"
              onClick={() => setActiveConversationId(conversation.id)}
            >
              <strong>{conversation.topic || 'Hỗ trợ chung'}</strong>
              <span>{conversation.active ? 'Đang mở' : 'Đã đóng'}</span>
            </button>
          ))}
        </div>

        <div className="chat-thread">
          <div className="signal-strip">{signalState}</div>

          <div className="messages">
            {messages.map((message) => (
              <article
                key={message.id}
                className={`message-bubble ${message.senderType === 'ADMIN' ? 'admin' : ''} ${message.senderType === 'AI_AGENT' ? 'ai' : ''}`}
              >
                <div>
                  <strong>{message.senderType}</strong>
                  <time>{dateLabel(message.createdAt, 'HH:mm dd/MM')}</time>
                </div>
                <p>{message.content}</p>
              </article>
            ))}
          </div>

          <div className="composer">
            <textarea
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              placeholder="Nhắn cho quản trị viên hoặc AI agent..."
              rows={compact ? 3 : 4}
            />
            <button className="primary-button" type="button" onClick={sendMessage}>
              <SendHorizonal size={16} />
              Gửi
            </button>
          </div>
        </div>
      </div>
    </SectionCard>
  );
}
