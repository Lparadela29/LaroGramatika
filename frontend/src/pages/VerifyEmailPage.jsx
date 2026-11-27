import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { accountApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { GuideOwl, Loading } from '../components/ui.jsx';

export default function VerifyEmailPage() {
  const [params] = useSearchParams();
  const [state, setState] = useState('loading');
  const [message, setMessage] = useState('');
  const sent = useRef(false);

  useEffect(() => {
    if (sent.current) return; // StrictMode runs effects twice; tokens are single-use
    sent.current = true;
    const token = params.get('token');
    if (!token) {
      setState('error');
      setMessage('Kulang ang link.');
      return;
    }
    accountApi
      .verifyEmail(token)
      .then(() => setState('ok'))
      .catch((err) => {
        setState('error');
        setMessage(errorMessage(err, 'Hindi na gumagana ang link.'));
      });
  }, [params]);

  return (
    <main className="center-page">
      <div className="card form-card">
        {state === 'loading' && <Loading />}
        {state === 'ok' && <GuideOwl>Salamat! Na-verify na ang email ng magulang.</GuideOwl>}
        {state === 'error' && <GuideOwl mood="thinking">{message} Maaaring magpadala ulit ng link mula sa Settings.</GuideOwl>}
        <Link className="btn" to="/">Pumunta sa LaroGramatika</Link>
      </div>
    </main>
  );
}
