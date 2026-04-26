import { useAuth } from '../../context/AuthContext.jsx';
import { currency, monthLabel } from '../../lib/format.js';
import { SectionCard } from '../../components/SectionCard.jsx';
import { StatCard } from '../../components/StatCard.jsx';

export function UserHistoryPage() {
  const { user } = useAuth();
  const totalSpent = (user?.recentPayments ?? []).reduce((sum, payment) => sum + Number(payment.amount ?? 0), 0);

  return (
    <>
      <div className="stats-grid">
        <StatCard label="12 kỳ gần nhất" value={user?.recentUtilities?.length ?? 0} helper="Số tháng có dữ liệu" />
        <StatCard label="Tổng phiếu thu" value={totalSpent} helper="Cộng dồn các phiếu thu gần đây" type="currency" />
        <StatCard label="Trung bình điện" value={`${user?.habits?.averageElectricityUsage ?? 0} kWh`} helper="Do AI agent học từ lịch sử" />
        <StatCard label="Trung bình nước" value={`${user?.habits?.averageWaterUsage ?? 0} m³`} helper="Do AI agent học từ lịch sử" />
      </div>

      <SectionCard title="Lịch sử điện nước theo tháng" subtitle="Tìm kiếm theo tháng sử dụng">
        <div className="table-shell">
          <table>
            <thead>
              <tr>
                <th>Tháng</th>
                <th>Điện</th>
                <th>Nước</th>
                <th>Tổng tiền</th>
              </tr>
            </thead>
            <tbody>
              {(user?.recentUtilities ?? []).map((item) => (
                <tr key={item.id}>
                  <td>{monthLabel(item.billingMonth)}</td>
                  <td>{item.electricityUsage} kWh</td>
                  <td>{item.waterUsage} m³</td>
                  <td>{currency(item.totalCost)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </SectionCard>

      <SectionCard title="Lịch sử thanh toán" subtitle="Tiền thuê và điện nước">
        <div className="table-shell">
          <table>
            <thead>
              <tr>
                <th>Tháng</th>
                <th>Giá trị</th>
                <th>Trạng thái</th>
                <th>Ảnh xác nhận</th>
              </tr>
            </thead>
            <tbody>
              {(user?.recentPayments ?? []).map((item) => (
                <tr key={item.id}>
                  <td>{monthLabel(item.billingMonth)}</td>
                  <td>{currency(item.amount)}</td>
                  <td>{item.status}</td>
                  <td>{item.adminConfirmationImageUrl ? 'Đã có' : 'Chưa có'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </SectionCard>
    </>
  );
}
