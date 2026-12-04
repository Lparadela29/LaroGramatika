import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { BackIcon, ErrorBox, GuideOwl, NextIcon } from '../components/ui.jsx';
import AvatarPicker from '../components/AvatarPicker.jsx';

const NICK_RE = /^[A-Za-z0-9]{3,15}$/;

/** Three-step wizard: nickname → password → avatar (SRS 1.1). */
export default function CreateAccountPage() {
  const navigate = useNavigate();
  const { signIn } = useAuth();
  const [step, setStep] = useState(1);
  const [nickname, setNickname] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [avatar, setAvatar] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function checkNickname(e) {
    e.preventDefault();
    setError('');
    setSuggestions([]);
    if (!NICK_RE.test(nickname)) {
      setError('Ang nickname ay 3 hanggang 15 na letra o numero. Walang espasyo.');
      return;
    }
    setBusy(true);
    try {
      const res = await authApi.checkNickname(nickname);
      if (res.available) setStep(2);
      else {
        setError('May gumagamit na ng nickname na ito. Pumili ng iba.');
        setSuggestions(res.suggestions || []);
      }
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  function checkPassword(e) {
    e.preventDefault();
    setError('');
    if (password.length < 6) return setError('Ang password ay hindi bababa sa 6 na titik.');
    if (password !== confirm) return setError('Hindi magkapareho ang dalawang password.');
    setStep(3);
  }

  async function finish() {
    setError('');
    if (!avatar) return setError('Pumili ng avatar.');
    setBusy(true);
    try {
      const res = await authApi.register({ nickname, password, confirmPassword: confirm, avatarCode: avatar });
      signIn(res);
      navigate('/map', { replace: true, state: { welcome: true } });
    } catch (err) {
      setError(errorMessage(err));
      if (err.response?.data?.error === 'NICKNAME_TAKEN') setStep(1);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="center-page">
      <div className="card form-card">
        <div className="steps">
          Hakbang {step} sa 3
          <div className="steps-bar" aria-hidden="true">
            {[1, 2, 3].map((n) => <span key={n} className={n <= step ? 'on' : ''} />)}
          </div>
        </div>
        {step === 1 && (
          <form onSubmit={checkNickname}>
            <GuideOwl>Ano ang gusto mong nickname? Huwag gamitin ang buo mong pangalan.</GuideOwl>
            <label className="field">
              Nickname
              <input value={nickname} autoFocus maxLength={15} onChange={(e) => setNickname(e.target.value.trim())} />
            </label>
            {suggestions.length > 0 && (
              <div className="chips">
                {suggestions.map((s) => (
                  <button type="button" key={s} className="chip" onClick={() => setNickname(s)}>{s}</button>
                ))}
              </div>
            )}
            <ErrorBox message={error} />
            <button className="btn primary big" disabled={busy}>Susunod <NextIcon /></button>
          </form>
        )}
        {step === 2 && (
          <form onSubmit={checkPassword}>
            <GuideOwl>Gumawa ng password. Ikaw lang ang dapat makaalam nito!</GuideOwl>
            <label className="field">
              Password
              <input type="password" value={password} autoFocus onChange={(e) => setPassword(e.target.value)} />
            </label>
            <label className="field">
              Ulitin ang password
              <input type="password" value={confirm} onChange={(e) => setConfirm(e.target.value)} />
            </label>
            <ErrorBox message={error} />
            <div className="row">
              <button type="button" className="btn" onClick={() => setStep(1)}><BackIcon /> Bumalik</button>
              <button className="btn primary big">Susunod <NextIcon /></button>
            </div>
          </form>
        )}
        {step === 3 && (
          <div>
            <GuideOwl>Pumili ng iyong avatar!</GuideOwl>
            <AvatarPicker value={avatar} onChange={setAvatar} />
            <ErrorBox message={error} />
            <div className="row">
              <button className="btn" onClick={() => setStep(2)}><BackIcon /> Bumalik</button>
              <button className="btn primary big" disabled={busy} onClick={finish}>Simulan!</button>
            </div>
          </div>
        )}
        <p className="muted">May account ka na? <Link to="/sign-in">Mag-sign in</Link></p>
      </div>
    </main>
  );
}
