import { Bell, LogOut, ShieldCheck } from 'lucide-react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export function AppShell({ title, subtitle, navItems, children }) {
  const { user, logout, networkError } = useAuth();

  return (
    <div className="app-shell">
      <aside className="side-rail">
        <div className="brand-block">
          <span className="brand-mark">DH</span>
          <div>
            <p className="eyebrow">department_website</p>
            <h1>{title}</h1>
          </div>
        </div>

        <nav className="nav-list">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              to={item.path}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="trust-card">
          <ShieldCheck size={18} />
          <div>
            <strong>Cookie auth</strong>
            <p>Access token 15 phút và refresh token 7 ngày bằng HttpOnly cookie.</p>
          </div>
        </div>
      </aside>

      <main className="shell-main">
        <header className="topbar">
          <div>
            <p className="eyebrow">Vận hành realtime</p>
            <h2>{subtitle}</h2>
          </div>

          <div className="topbar-actions">
            <button className="icon-button" type="button" aria-label="notifications">
              <Bell size={18} />
            </button>

            <div className="profile-pill">
              <div>
                <strong>{user?.fullName}</strong>
                <span>{user?.email}</span>
              </div>
            </div>

            <button className="ghost-button" type="button" onClick={logout}>
              <LogOut size={16} />
              Đăng xuất
            </button>
          </div>
        </header>

        {networkError ? <div className="service-banner">{networkError}</div> : null}

        <section className="content-grid">
          {children}
        </section>

        <nav className="mobile-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
              to={item.path}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </main>
    </div>
  );
}
