import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { levelApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, GuideOwl, Loading, Stars, TopBar } from '../components/ui.jsx';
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
          <h2>{result.cleared ? 'Natapos mo ang antas!' : 'Halos na! Subukan ulit.'}</h2>
          <p className="big-number">{result.correctFirstTry} / {result.totalItems} tama sa unang subok</p>
          <GuideOwl mood={result.cleared ? 'celebrating' : 'thinking'}>
            {result.cleared
              ? result.stars === 3
                ? 'Napakahusay! Tatlong bituin nang walang tulong!'
                : 'Magaling! Subukan ulit nang walang hint para makakuha ng mas maraming bituin.'
              : 'Kailangan ng 70% na tama sa unang subok para matapos. Kaya mo iyan!'}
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
            <button className="btn" onClick={() => navigate(`/levels/${result.levelId}/play`)}>Ulitin</button>
            {result.unlocked?.levelId && (
              <button className="btn primary" onClick={() => navigate(`/levels/${result.unlocked.levelId}/intro`)}>
                Susunod na Antas →
              </button>
            )}
            <Link className="btn" to={`/islands/${result.islandId}`}>Mapa</Link>
          </div>
        </div>
      </main>
    </>
  );
}
