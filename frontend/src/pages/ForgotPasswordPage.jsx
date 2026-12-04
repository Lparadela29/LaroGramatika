import { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { BackIcon, ErrorBox, GuideOwl } from '../components/ui.jsx';

/** Reset link goes only to a verified parent email (SRS 1.3). */
export default function ForgotPasswordPage() {
  const [nickname, setNickname] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const res = await authApi.requestReset(nickname.trim());
      setResult(res.emailSent ? 'sent' : 'none');
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="center-page">
      <div className="card form-card">
        {result === null && (
          <form onSubmit={submit}>
            <GuideOwl>Ilagay ang iyong nickname. Magpapadala kami ng link sa email ng iyong magulang.</GuideOwl>
            <label className="field">
              Nickname
              <input value={nickname} autoFocus onChange={(e) => setNickname(e.target.value)} />
            </label>
            <ErrorBox message={error} />
            <button className="btn primary big" disabled={busy || !nickname}>Ipadala ang Link</button>
          </form>
        )}
        {result === 'sent' && (
          <GuideOwl>Naipadala na! Hilingin sa iyong magulang na buksan ang email at sundin ang link sa loob ng 30 minuto.</GuideOwl>
        )}
        {result === 'none' && (
          <GuideOwl mood="thinking">
            Walang naka-verify na email ng magulang para sa account na ito. Humingi ng tulong sa iyong magulang o
            guro, o gumawa ng bagong account.
          </GuideOwl>
        )}
        <p className="muted"><Link className="icon-text-link" to="/sign-in"><BackIcon /><span>Bumalik sa Sign In</span></Link></p>
      </div>
    </main>
  );
}
