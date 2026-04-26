import { SectionCard } from '../../components/SectionCard.jsx';
import { useAuth } from '../../context/AuthContext.jsx';
import { currency, dateLabel } from '../../lib/format.js';

export function UserContractPage() {
  const { user } = useAuth();

  return (
    <>
      <SectionCard title="Tình trạng hợp đồng" subtitle="Thông tin pháp lý sử dụng phòng">
        <div className="contract-grid">
          <div className="contract-panel">
            <span>Phòng</span>
            <strong>{user?.contract?.roomCode ?? '--'}</strong>
          </div>
          <div className="contract-panel">
            <span>Bắt đầu</span>
            <strong>{dateLabel(user?.contract?.startDate)}</strong>
          </div>
          <div className="contract-panel">
            <span>Kết thúc</span>
            <strong>{dateLabel(user?.contract?.endDate)}</strong>
          </div>
          <div className="contract-panel">
            <span>Tiền thuê</span>
            <strong>{currency(user?.contract?.monthlyRent)}</strong>
          </div>
          <div className="contract-panel">
            <span>Tiền cọc</span>
            <strong>{currency(user?.contract?.securityDeposit)}</strong>
          </div>
          <div className="contract-panel">
            <span>Trạng thái</span>
            <strong>{user?.contract?.status ?? '--'}</strong>
          </div>
        </div>
      </SectionCard>

      <SectionCard title="Quyền lợi khi sử dụng phòng" subtitle="Theo hợp đồng hiện tại">
        <p className="multiline-copy">
          {user?.contract?.benefits || 'Admin có thể nhập danh sách quyền lợi, quy định, dịch vụ đi kèm và chính sách hỗ trợ ngay trong hợp đồng.'}
        </p>
      </SectionCard>
    </>
  );
}
