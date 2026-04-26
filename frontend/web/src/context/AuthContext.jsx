import {
  createContext,
  startTransition,
  useContext,
  useEffect,
  useState,
} from 'react';
import { api } from '../lib/api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [networkError, setNetworkError] = useState('');

  const loadProfile = async () => {
    try {
      const response = await api.get('/api/users/me');
      startTransition(() => {
        setUser(response.data);
        setNetworkError('');
      });
    } catch (error) {
      if (error.response?.status === 401) {
        startTransition(() => setUser(null));
      } else {
        setNetworkError('Backend hiện chưa sẵn sàng hoặc cấu hình API chưa đúng.');
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProfile();
  }, []);

  const login = async (payload) => {
    const response = await api.post('/api/auth/login', payload);
    await loadProfile();
    return response.data;
  };

  const register = async (payload) => {
    const response = await api.post('/api/auth/register', payload);
    await loadProfile();
    return response.data;
  };

  const logout = async () => {
    try {
      await api.post('/api/auth/logout');
    } finally {
      startTransition(() => setUser(null));
    }
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        networkError,
        login,
        register,
        logout,
        refreshProfile: loadProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
