import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { levelApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, GuideOwl, Loading, NextIcon, Stars, TopBar } from '../components/ui.jsx';
import { BadgeIcon, ItemArt } from '../components/Art.jsx';

export default function ResultsPage() {
  const { sessionId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const [result, setResult] = useState(location.state?.result || null);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!result) levelApi.results(sessionId).then(setResult).catch((err) => setError(errorMessage(err)));
  }, [sessionId, result]);

  if (error) return (<><TopBar back="/map" /><main className="page narrow"><ErrorBox message={error} /></main></>);
  if (!result) return <Loading />;

  const improved = result.stars > result.previousBestStars && result.previousBestStars > 0;
  return (
    <>
      <TopBar back={`/islands/${result.islandId}`} title={result.levelTitle} />
      <main className="page narrow">
        <div className="card results-card">
          <Stars count={result.stars} size="lg" />
          <h2>
            {result.livesOut ? 'Naubos ang iyong buhay!' : result.cleared ? 'Natapos mo ang antas!' : 'Hindi pa pasado. Subukan ulit.'}
          </h2>
          {result.livesOut ? (
            <p className="big-number">Hindi natapos ang antas</p>
          ) : (
            <p className="big-number">
              {Math.round(result.accuracy)}% · {result.mistakes ?? 0} mali
            </p>
          )}
          {(result.chaserContacts ?? 0) > 0 && (
            <p className="muted">
              {result.wrongAnswers} maling sagot · {result.chaserContacts} beses nahuli ng multo
            </p>
          )}
          <p className="muted">{result.correctItems ?? result.correctFirstTry} / {result.totalItems} tanong ang nasagot nang tama</p>
          <GuideOwl mood={result.cleared ? 'celebrating' : 'thinking'}>
            {result.livesOut
              ? 'Uulitin mo ang antas mula sa unang tanong. Mag-ingat sa mga multo at pag-isipan ang bawat sagot!'
              : result.cleared
                ? result.stars === 3
                  ? 'Napakahusay! Walang mali at walang tulong!'
                  : 'Magaling! Subukang walang mali, hindi mahuli ng multo, at walang hint para makakuha ng tatlong bituin.'
                : 'Kailangan ng 70% para pumasa. Bawat maling sagot at bawat pagkahuli ng multo ay nagpapababa ng iskor. Kaya mo iyan!'}
            {improved && ' Mas mataas na ang iyong bituin ngayon!'}
          </GuideOwl>

          {result.newBadges?.length > 0 && (
            <div className="new-badges">
              <h3>Bagong Badge!</h3>
              {result.newBadges.map((b) => (
                <div key={b.badgeId} className="badge-earned">
                  <BadgeIcon code={b.code} size={88} />
                  <div>
                    <strong>{b.name}</strong>
                    {b.unlocksItem && (
                      <div className="muted reward-line">Bagong gamit: <ItemArt item={b.unlocksItem} size={32} /> {b.unlocksItem.name}</div>
                    )}
                  </div>
                </div>
              ))}
              <Link to="/avatar" className="btn small">Isuot sa avatar</Link>
            </div>
          )}

          {result.unlocked && (
            <div className="notice">
              🔓 Bukas na: {result.unlocked.islandName ? `Isla — ${result.unlocked.islandName}` : result.unlocked.levelTitle}
            </div>
          )}

          <div className="row">
            <button className={result.cleared ? 'btn' : 'btn primary'} onClick={() => navigate(`/levels/${result.levelId}/play`)}>
              {result.cleared ? 'Ulitin' : 'Ulitin mula sa simula'}
            </button>
            {result.unlocked?.levelId && (
              <button className="btn primary" onClick={() => navigate(`/levels/${result.unlocked.levelId}/intro`)}>
                Susunod na Antas <NextIcon />
              </button>
            )}
            <Link className="btn" to={`/islands/${result.islandId}`}>Mapa</Link>
          </div>
        </div>
      </main>
    </>
  );
}
