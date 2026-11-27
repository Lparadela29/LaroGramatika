import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { ErrorBox, GuideOwl } from '../components/ui.jsx';

export default function SignInPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { signIn } = useAuth();
  const [nickname, setNickname] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const notice = location.state?.notice;

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const res = await authApi.login({ nickname: nickname.trim(), password });
      signIn(res);
      navigate('/map', { replace: true });
    } catch (err) {
      const d = err.response?.data;
      if (d?.error === 'ACCOUNT_LOCKED') {
        setError(`Maraming maling subok. Maghintay ng ${d.minutesLeft ?? 5} minuto bago subukan ulit.`);
      } else {
        setError(errorMessage(err, 'Mali ang nickname o password.'));
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="center-page">
      <form className="card form-card" onSubmit={submit}>
        <GuideOwl>{notice || 'Maligayang pagbabalik! Ilagay ang iyong nickname at password.'}</GuideOwl>
        <label className="field">
          Nickname
          <input value={nickname} autoFocus onChange={(e) => setNickname(e.target.value)} />
        </label>
        <label className="field">
          Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        <ErrorBox message={error} />
        <button className="btn primary big" disabled={busy || !nickname || !password}>Mag-sign In</button>
        <p className="muted"><Link to="/forgot-password">Nakalimutan ang password?</Link></p>
        <p className="muted">Wala pang account? <Link to="/create-account">Gumawa</Link></p>
      </form>
    </main>
  );
}
