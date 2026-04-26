import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext.jsx';
import { ProtectedRoute } from './components/ProtectedRoute.jsx';
import { AppShell } from './components/AppShell.jsx';
import { LoginPage } from './pages/LoginPage.jsx';
import { UserDashboardPage } from './pages/user/UserDashboardPage.jsx';
import { UserHistoryPage } from './pages/user/UserHistoryPage.jsx';
import { UserContractPage } from './pages/user/UserContractPage.jsx';
import { UserSupportPage } from './pages/user/UserSupportPage.jsx';
import { AdminDashboardPage } from './pages/admin/AdminDashboardPage.jsx';
import { AdminUsersPage } from './pages/admin/AdminUsersPage.jsx';
import { AdminRoomsPage } from './pages/admin/AdminRoomsPage.jsx';
import { AdminOperationsPage } from './pages/admin/AdminOperationsPage.jsx';
import { AdminChatPage } from './pages/admin/AdminChatPage.jsx';

const adminNav = [
  { label: 'Dashboard', path: '/admin/dashboard' },
  { label: 'Người dùng', path: '/admin/users' },
  { label: 'Phòng trọ', path: '/admin/rooms' },
  { label: 'Vận hành', path: '/admin/operations' },
  { label: 'Chat', path: '/admin/chat' },
];

const userNav = [
  { label: 'Tháng hiện tại', path: '/app/home' },
  { label: 'Lịch sử', path: '/app/history' },
  { label: 'Hợp đồng', path: '/app/contract' },
  { label: 'Hỗ trợ', path: '/app/support' },
];

function RoleLanding() {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return user.role === 'ADMIN' || user.role === 'SECURITY_ANALYST'
    ? <Navigate to="/admin/dashboard" replace />
    : <Navigate to="/app/home" replace />;
}

function UserLayout() {
  return (
    <AppShell
      accent="tenant"
      title="Cổng cư dân"
      subtitle="Tháng hiện tại, lịch sử sử dụng, hợp đồng và hỗ trợ trực tuyến."
      navItems={userNav}
    >
      <Outlet />
    </AppShell>
  );
}

function AdminLayout() {
  return (
    <AppShell
      accent="admin"
      title="Điều hành phòng trọ"
      subtitle="Tổng quan người dùng, vận hành điện nước, phiếu thu và kênh hỗ trợ realtime."
      navItems={adminNav}
    >
      <Outlet />
    </AppShell>
  );
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/" element={<RoleLanding />} />

        <Route element={<ProtectedRoute allowedRoles={['TENANT']} />}>
          <Route path="/app" element={<UserLayout />}>
            <Route path="home" element={<UserDashboardPage />} />
            <Route path="history" element={<UserHistoryPage />} />
            <Route path="contract" element={<UserContractPage />} />
            <Route path="support" element={<UserSupportPage />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'SECURITY_ANALYST']} />}>
          <Route path="/admin" element={<AdminLayout />}>
            <Route path="dashboard" element={<AdminDashboardPage />} />
            <Route path="users" element={<AdminUsersPage />} />
            <Route path="rooms" element={<AdminRoomsPage />} />
            <Route path="operations" element={<AdminOperationsPage />} />
            <Route path="chat" element={<AdminChatPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <AppRoutes />
      </BrowserRouter>
    </AuthProvider>
  );
}
