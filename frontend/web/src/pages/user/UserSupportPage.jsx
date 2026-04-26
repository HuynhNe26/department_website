import { useState } from 'react';
import { api } from '../../lib/api.js';
import { RealtimeChatCard } from '../../components/RealtimeChatCard.jsx';
import { SectionCard } from '../../components/SectionCard.jsx';

const initialIncident = {
  title: '',
  description: '',
  priority: 'MEDIUM',
  attachment: null,
};

export function UserSupportPage() {
  const [incident, setIncident] = useState(initialIncident);
  const [message, setMessage] = useState('');

  const submitIncident = async (event) => {
    event.preventDefault();
    const formData = new FormData();
    formData.append('title', incident.title);
    formData.append('description', incident.description);
    formData.append('priority', incident.priority);
    if (incident.attachment) {
      formData.append('attachment', incident.attachment);
    }

    await api.post('/api/incidents', formData);
    setMessage('Đã gửi báo cáo sự cố tới quản trị viên.');
    setIncident(initialIncident);
  };

  return (
    <>
      <RealtimeChatCard title="Trao đổi trực tuyến" subtitle="Chat realtime với admin, AI agent và tín hiệu gọi qua socket" />

      <SectionCard title="Báo cáo sự cố" subtitle="Khi có vấn đề tại phòng">
        <form className="stack-form" onSubmit={submitIncident}>
          <label>
            Tiêu đề
            <input value={incident.title} onChange={(event) => setIncident((current) => ({ ...current, title: event.target.value }))} />
          </label>
          <label>
            Mô tả sự cố
            <textarea rows={4} value={incident.description} onChange={(event) => setIncident((current) => ({ ...current, description: event.target.value }))} />
          </label>
          <label>
            Mức độ ưu tiên
            <select value={incident.priority} onChange={(event) => setIncident((current) => ({ ...current, priority: event.target.value }))}>
              <option value="LOW">LOW</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
              <option value="URGENT">URGENT</option>
            </select>
          </label>
          <label>
            Ảnh đính kèm
            <input type="file" accept="image/*" onChange={(event) => setIncident((current) => ({ ...current, attachment: event.target.files?.[0] ?? null }))} />
          </label>

          {message ? <div className="success-banner">{message}</div> : null}
          <button className="primary-button" type="submit">Gửi báo cáo</button>
        </form>
      </SectionCard>
    </>
  );
}
