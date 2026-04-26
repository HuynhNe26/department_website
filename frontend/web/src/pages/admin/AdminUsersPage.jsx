import { useEffect, useState } from 'react';
import { api } from '../../lib/api.js';
import { SectionCard } from '../../components/SectionCard.jsx';
import { dateLabel } from '../../lib/format.js';

export function AdminUsersPage() {
  const [users, setUsers] = useState([]);

  useEffect(() => {
    api.get('/api/admin/users')
      .then(({ data }) => setUsers(data))
      .catch(() => {});
  }, []);

  return (
    <SectionCard title="Danh sách người dùng" subtitle="Người dùng, admin và security analyst">
      <div className="table-shell">
        <table>
          <thead>
            <tr>
              <th>Họ tên</th>
              <th>Email</th>
              <th>Điện thoại</th>
              <th>Role</th>
              <th>Trạng thái</th>
              <th>Đăng nhập cuối</th>
            </tr>
          </thead>
          <tbody>
            {users.map((item) => (
              <tr key={item.id}>
                <td>{item.fullName}</td>
                <td>{item.email}</td>
                <td>{item.phone || '--'}</td>
                <td>{item.role}</td>
                <td>{item.status}</td>
                <td>{dateLabel(item.lastLoginAt, 'HH:mm dd/MM')}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </SectionCard>
  );
}
