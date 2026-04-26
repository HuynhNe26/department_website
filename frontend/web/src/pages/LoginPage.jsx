import { Building2, ShieldHalf, WalletCards } from 'lucide-react';
import { useState } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const defaultForm = {
  email: '',
  password: '',
  fullName: '',
  phone: '',
};

export function LoginPage() {
  const location = useLocation();
  const { user, login, register } = useAuth();
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState(defaultForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  if (user) {
    return <Navigate to={location.state?.from ?? '/'} replace />;
  }

  const onSubmit = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError('');

    try {
      if (mode === 'login') {
        await login({ email: form.email, password: form.password });
      } else {
        await register({
          fullName: form.fullName,
          email: form.email,
          password: form.password,
          phone: form.phone,
        });
      }
    } catch (requestError) {
      setError(requestError.response?.data?.message ?? 'Không thể xác thực. Hãy kiểm tra backend.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-screen">
      <div className="auth-hero">
        <p className="eyebrow">Nền tảng quản trị phòng trọ</p>
        <h1>Điều hành từ admin tới người thuê bằng cookie auth, dữ liệu tháng hiện tại và hỗ trợ realtime.</h1>
        <div className="hero-points">
          <article>
            <Building2 size={20} />
            <div>
              <strong>Quản lý phòng trọ chuyên nghiệp</strong>
              <p>Admin quản lý phòng, hợp đồng, điện nước, phiếu thu và lịch sử người dùng trên một dashboard thống nhất.</p>
            </div>
          </article>
          <article>
            <WalletCards size={20} />
            <div>
              <strong>Cư dân xem ngay tháng hiện tại</strong>
              <p>Ngay sau đăng nhập, cư dân thấy thông tin cá nhân, chi phí kỳ hiện tại, chứng từ ảnh và tình trạng hợp đồng.</p>
            </div>
          </article>
          <article>
            <ShieldHalf size={20} />
            <div>
              <strong>Bảo mật phiên đăng nhập</strong>
              <p>Access token 15 phút, refresh token 7 ngày, cookie HttpOnly và audit đăng nhập hỗ trợ vai trò an ninh mạng.</p>
            </div>
          </article>
        </div>
      </div>

      <form className="auth-card" onSubmit={onSubmit}>
        <div className="auth-card-head">
          <p className="eyebrow">{mode === 'login' ? 'Đăng nhập' : 'Đăng ký cư dân'}</p>
          <h2>{mode === 'login' ? 'Truy cập hệ thống' : 'Tạo tài khoản để xem thông tin phòng trọ'}</h2>
        </div>

        {mode === 'register' ? (
          <label>
            Họ tên
            <input value={form.fullName} onChange={(event) => setForm((current) => ({ ...current, fullName: event.target.value }))} />
          </label>
        ) : null}

        <label>
          Email
          <input type="email" value={form.email} onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))} />
        </label>

        {mode === 'register' ? (
          <label>
            Số điện thoại
            <input value={form.phone} onChange={(event) => setForm((current) => ({ ...current, phone: event.target.value }))} />
          </label>
        ) : null}

        <label>
          Mật khẩu
          <input type="password" value={form.password} onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))} />
        </label>

        {error ? <div className="error-banner">{error}</div> : null}

        <button className="primary-button wide" type="submit" disabled={submitting}>
          {submitting ? 'Đang xử lý...' : mode === 'login' ? 'Đăng nhập' : 'Tạo tài khoản'}
        </button>

        <button
          className="text-button"
          type="button"
          onClick={() => setMode((current) => (current === 'login' ? 'register' : 'login'))}
        >
          {mode === 'login' ? 'Chưa có tài khoản? Đăng ký' : 'Đã có tài khoản? Đăng nhập'}
        </button>
      </form>
    </div>
  );
}
