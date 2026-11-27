import { useCallback, useEffect, useState } from 'react';
import { accountApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { ErrorBox, Loading, TopBar } from '../components/ui.jsx';
import AvatarPicker from '../components/AvatarPicker.jsx';

export default function SettingsPage() {
  const { signOut, updateUser } = useAuth();
  const [account, setAccount] = useState(null);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [email, setEmail] = useState('');
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });

  const load = useCallback(() => {
    setError('');
    accountApi.get().then(setAccount).catch((err) => setError(errorMessage(err)));
  }, []);
  useEffect(load, [load]);

  async function run(fn, success) {
    setError('');
    setNotice('');
    try {
      await fn();
      setNotice(success);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function changeAvatar(code) {
    await run(async () => {
      const res = await accountApi.changeAvatar(code);
      updateUser({ avatarCode: res.avatarCode });
    }, 'Napalitan ang avatar.');
  }

  async function savePassword(e) {
    e.preventDefault();
    if (pw.newPassword.length < 6) return setError('Ang password ay hindi bababa sa 6 na titik.');
    if (pw.newPassword !== pw.confirmPassword) return setError('Hindi magkapareho ang dalawang password.');
    await run(() => accountApi.changePassword(pw), 'Napalitan ang password.');
    setPw({ currentPassword: '', newPassword: '', confirmPassword: '' });
  }

  return (
    <>
      <TopBar back="/map" title="Settings" />
      <main className="page narrow">
        {notice && <div className="notice">{notice}</div>}
        <ErrorBox message={error} />
        {!account ? (
          <Loading />
        ) : (
          <>
            <section className="card">
              <h2>Avatar</h2>
              <AvatarPicker value={account.avatarCode} onChange={changeAvatar} />
            </section>

            <section className="card">
              <h2>Email ng Magulang</h2>
              <p className="muted">
                Para sa magulang: ilagay ang inyong email para makapag-reset ng password ang inyong anak. Gagamitin
                lamang ito para sa password reset.
              </p>
              {account.parentEmail ? (
                <>
                  <p>
                    <strong>{account.parentEmail}</strong>{' '}
                    {account.emailVerified ? <span className="tag ok">Na-verify</span> : <span className="tag warn">Hindi pa na-verify</span>}
                  </p>
                  <div className="row">
                    {!account.emailVerified && (
                      <button className="btn" onClick={() => run(accountApi.resend, 'Naipadala ulit ang link.')}>Ipadala ulit ang link</button>
                    )}
                    <button className="btn danger" onClick={() => run(accountApi.removeEmail, 'Natanggal ang email.')}>Tanggalin</button>
                  </div>
                </>
              ) : (
                <form
                  className="row"
                  onSubmit={(e) => {
                    e.preventDefault();
                    run(() => accountApi.setEmail(email), 'Naipadala ang verification link sa email.');
                  }}
                >
                  <input type="email" placeholder="magulang@email.com" value={email} onChange={(e) => setEmail(e.target.value)} />
                  <button className="btn primary" disabled={!email}>I-save</button>
                </form>
              )}
            </section>

            <section className="card">
              <h2>Palitan ang Password</h2>
              <form onSubmit={savePassword}>
                {[
                  ['currentPassword', 'Kasalukuyang password'],
                  ['newPassword', 'Bagong password'],
                  ['confirmPassword', 'Ulitin ang bagong password'],
                ].map(([k, label]) => (
                  <label className="field" key={k}>
                    {label}
                    <input type="password" value={pw[k]} onChange={(e) => setPw({ ...pw, [k]: e.target.value })} />
                  </label>
                ))}
                <button className="btn primary">I-save ang Password</button>
              </form>
            </section>

            <button className="btn danger big" onClick={() => signOut()}>Mag-sign Out</button>
          </>
        )}
      </main>
    </>
  );
}
