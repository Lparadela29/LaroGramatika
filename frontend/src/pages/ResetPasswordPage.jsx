import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { authApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, GuideOwl } from '../components/ui.jsx';

export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get('token') || '';
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState('');
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setError('');
    if (password.length < 6) return setError('Ang password ay hindi bababa sa 6 na titik.');
    if (password !== confirm) return setError('Hindi magkapareho ang dalawang password.');
    setBusy(true);
    try {
      await authApi.confirmReset({ token, newPassword: password, confirmPassword: confirm });
      setDone(true);
    } catch (err) {
      setError(errorMessage(err, 'Hindi na gumagana ang link. Humingi ng bago.'));
    } finally {
      setBusy(false);
    }
  }

  if (!token) {
    return (
      <main className="center-page"><div className="card form-card">
        <GuideOwl mood="thinking">Kulang ang link. Buksan ulit ang link mula sa email.</GuideOwl>
      </div></main>
    );
  }

  return (
    <main className="center-page">
      <div className="card form-card">
        {done ? (
          <>
            <GuideOwl>Napalitan na ang password! Maaari ka nang mag-sign in.</GuideOwl>
            <Link className="btn primary big" to="/sign-in">Mag-sign In</Link>
          </>
        ) : (
          <form onSubmit={submit}>
            <GuideOwl>Gumawa ng bagong password.</GuideOwl>
            <label className="field">
              Bagong password
              <input type="password" value={password} autoFocus onChange={(e) => setPassword(e.target.value)} />
            </label>
            <label className="field">
              Ulitin ang bagong password
              <input type="password" value={confirm} onChange={(e) => setConfirm(e.target.value)} />
            </label>
            <ErrorBox message={error} />
            <button className="btn primary big" disabled={busy}>I-save</button>
          </form>
        )}
      </div>
    </main>
  );
}
