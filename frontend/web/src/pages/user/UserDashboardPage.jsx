import { Sparkles } from 'lucide-react';
import { useAuth } from '../../context/AuthContext.jsx';
import { currency, dateLabel, monthLabel } from '../../lib/format.js';
import { RealtimeChatCard } from '../../components/RealtimeChatCard.jsx';
import { SectionCard } from '../../components/SectionCard.jsx';
import { StatCard } from '../../components/StatCard.jsx';

export function UserDashboardPage() {
  const { user } = useAuth();
  const currentUtility = user?.currentMonthUtility;

  return (
    <>
      <section className="hero-card tenant-hero">
        <div>
          <p className="eyebrow">Tháng hiện tại</p>
          <h2>{monthLabel(currentUtility?.billingMonth || new Date())}</h2>
          <p className="hero-copy">
            Chào {user?.fullName}. Đây là khu vực hiển thị đầu tiên sau đăng nhập, tập trung vào thông tin cá nhân,
            điện nước kỳ hiện tại và thời hạn hợp đồng.
          </p>
        </div>

        <div className="hero-meta">
          <span>Email: {user?.email}</span>
          <span>Điện thoại: {user?.phone || 'Chưa cập nhật'}</span>
          <span>Hết hạn hợp đồng: {dateLabel(user?.contract?.endDate)}</span>
        </div>
      </section>

      <div className="stats-grid">
        <StatCard label="Tổng tiền kỳ này" value={currentUtility?.totalCost} helper="Điện + nước tháng hiện tại" type="currency" />
        <StatCard label="Điện tiêu thụ" value={`${currentUtility?.electricityUsage ?? 0} kWh`} helper="Từ ảnh chụp đồng hồ điện" />
        <StatCard label="Nước tiêu thụ" value={`${currentUtility?.waterUsage ?? 0} m³`} helper="Từ ảnh chụp đồng hồ nước" />
        <StatCard label="Tiền thuê tháng" value={user?.contract?.monthlyRent} helper="Theo hợp đồng đang hiệu lực" type="currency" />
      </div>

      <SectionCard title="Thông tin hợp đồng và quyền lợi" subtitle="Hợp đồng đang áp dụng">
        <div className="two-column">
          <div>
            <strong>Phòng: {user?.contract?.roomCode ?? '--'}</strong>
            <p>Từ {dateLabel(user?.contract?.startDate)} đến {dateLabel(user?.contract?.endDate)}</p>
            <p>Tiền cọc: {currency(user?.contract?.securityDeposit)}</p>
          </div>
          <div className="feature-note">
            <Sparkles size={18} />
            <p>{user?.contract?.benefits || 'Quyền lợi hợp đồng sẽ hiển thị tại đây sau khi admin tạo hợp đồng.'}</p>
          </div>
        </div>
      </SectionCard>

      <SectionCard title="Ảnh minh chứng điện nước" subtitle="Cloudinary evidence">
        <div className="evidence-grid">
          <figure className="evidence-card">
            <img alt="Electricity meter" src={currentUtility?.electricityImageUrl || 'https://placehold.co/800x540?text=Electricity+Evidence'} />
            <figcaption>Ảnh điện tháng hiện tại</figcaption>
          </figure>
          <figure className="evidence-card">
            <img alt="Water meter" src={currentUtility?.waterImageUrl || 'https://placehold.co/800x540?text=Water+Evidence'} />
            <figcaption>Ảnh nước tháng hiện tại</figcaption>
          </figure>
        </div>
      </SectionCard>

      <RealtimeChatCard title="AI RAG + quản trị viên" subtitle="Chat realtime, hỏi thống kê, hợp đồng và quyền lợi" />
    </>
  );
}
