import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { setUnauthorizedHandler, TOKEN_KEY } from '../api/client.js';
import { authApi } from '../api/endpoints.js';

const USER_KEY = 'lg_user';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(sessionStorage.getItem(USER_KEY)) || null;
    } catch {
      return null;
    }
  });

  const signIn = useCallback((auth) => {
    sessionStorage.setItem(TOKEN_KEY, auth.token);
    const u = { nickname: auth.nickname, avatarCode: auth.avatarCode };
    sessionStorage.setItem(USER_KEY, JSON.stringify(u));
    setToken(auth.token);
    setUser(u);
  }, []);

  const signOut = useCallback(
    (reason) => {
      authApi.logout();
      sessionStorage.removeItem(TOKEN_KEY);
      sessionStorage.removeItem(USER_KEY);
      setToken(null);
      setUser(null);
      navigate('/sign-in', { replace: true, state: reason ? { notice: reason } : undefined });
    },
    [navigate],
  );

  const updateUser = useCallback((patch) => {
    setUser((prev) => {
      const next = { ...prev, ...patch };
      sessionStorage.setItem(USER_KEY, JSON.stringify(next));
      return next;
    });
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => signOut('Natapos ang iyong session. Mag-sign in ulit.'));
  }, [signOut]);

  const value = useMemo(
    () => ({ token, user, isSignedIn: !!token, signIn, signOut, updateUser }),
    [token, user, signIn, signOut, updateUser],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
