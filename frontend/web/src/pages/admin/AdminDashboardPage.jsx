import { useEffect, useState } from 'react';
import { api } from '../../lib/api.js';
import { SectionCard } from '../../components/SectionCard.jsx';
import { StatCard } from '../../components/StatCard.jsx';
import { dateLabel } from '../../lib/format.js';

export function AdminDashboardPage() {
  const [dashboard, setDashboard] = useState(null);

  useEffect(() => {
    api.get('/api/admin/dashboard')
      .then(({ data }) => setDashboard(data))
      .catch(() => {});
  }, []);

  return (
    <>
      <div className="stats-grid">
        <StatCard label="Người dùng" value={dashboard?.totalUsers ?? 0} helper="Tổng tài khoản trong hệ thống" />
        <StatCard label="Người thuê" value={dashboard?.totalTenants ?? 0} helper="Chỉ tính role TENANT" />
        <StatCard label="Phòng trọ" value={dashboard?.totalRooms ?? 0} helper="Tổng số phòng đang quản trị" />
        <StatCard label="Sự cố mở" value={dashboard?.openIncidents ?? 0} helper="Sự cố đang chờ xử lý" />
      </div>

      <SectionCard title="Lịch sử đăng nhập gần nhất" subtitle="Audit cho quản trị và an ninh">
        <div className="table-shell">
          <table>
            <thead>
              <tr>
                <th>Email</th>
                <th>Thành công</th>
                <th>IP</th>
                <th>Thiết bị</th>
                <th>Thời gian</th>
              </tr>
            </thead>
            <tbody>
              {(dashboard?.recentLogins ?? []).map((item) => (
                <tr key={item.id}>
                  <td>{item.email}</td>
                  <td>{item.successful ? 'Yes' : 'No'}</td>
                  <td>{item.ipAddress || '--'}</td>
                  <td>{item.userAgent || '--'}</td>
                  <td>{dateLabel(item.loggedInAt, 'HH:mm dd/MM')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </SectionCard>
    </>
  );
}
