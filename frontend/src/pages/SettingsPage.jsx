import { useCallback, useEffect, useState } from 'react';
import { accountApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { ErrorBox, Loading, TopBar } from '../components/ui.jsx';

/** MVP settings: add an optional parent email (verified by an emailed link) and sign out. */
export default function SettingsPage() {
  const { signOut } = useAuth();
  const [account, setAccount] = useState(null);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [email, setEmail] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(() => {
    setError('');
    accountApi.get().then(setAccount).catch((err) => setError(errorMessage(err)));
  }, []);
  useEffect(load, [load]);

  async function saveEmail(e) {
    e.preventDefault();
    setError('');
    setNotice('');
    setBusy(true);
    try {
      setAccount(await accountApi.setEmail(email.trim()));
      setEmail('');
      setNotice('Naipadala ang verification link sa email. Valid ito sa loob ng 24 na oras.');
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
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
              <h2>Email ng Magulang</h2>
              <p className="muted">
                Para sa magulang: ilagay ang inyong email para makapag-reset ng password ang inyong anak. Gagamitin
                lamang ito para sa password reset.
              </p>
              {account.parentEmail && (
                <p>
                  <strong>{account.parentEmail}</strong>{' '}
                  {account.emailVerified ? <span className="tag ok">Na-verify</span> : <span className="tag warn">Hindi pa na-verify</span>}
                </p>
              )}
              {!account.emailVerified && (
                <form className="row" style={{ alignItems: 'flex-end' }} onSubmit={saveEmail}>
                  <label className="field" style={{ flex: 1, minWidth: 240 }}>
                    {account.parentEmail ? 'Ilagay ulit ang email para magpadala ng bagong link' : 'Email ng magulang'}
                    <input type="email" placeholder="magulang@email.com" value={email} onChange={(e) => setEmail(e.target.value)} />
                  </label>
                  <button className="btn primary" disabled={!email || busy}>I-save</button>
                </form>
              )}
            </section>

            <button className="btn danger big" onClick={() => signOut()}>Mag-sign Out</button>
          </>
        )}
      </main>
    </>
  );
}
