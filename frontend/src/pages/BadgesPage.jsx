import { useEffect, useState } from 'react';
import { rewardApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, Loading, TopBar } from '../components/ui.jsx';
import { BadgeIcon, ItemArt } from '../components/Art.jsx';

export default function BadgesPage() {
  const [badges, setBadges] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    rewardApi.badges().then(setBadges).catch((err) => setError(errorMessage(err)));
  }, []);

  return (
    <>
      <TopBar back="/map" title="Mga Badge" />
      <main className="page narrow">
        <ErrorBox message={error} />
        {!badges ? (
          <Loading />
        ) : (
          <>
            <p className="muted">{badges.filter((b) => b.earned).length} sa {badges.length} na badge</p>
            <div className="badge-grid">
              {badges.map((b) => (
                <div key={b.badgeId} className={`badge-tile card ${b.earned ? 'earned' : 'locked'}`}>
                  <BadgeIcon code={b.code} earned={b.earned} size={80} />
                  <strong>{b.name}</strong>
                  <small>{b.criteria}</small>
                  {b.unlocksItem && (
                    <small className="muted reward-line">Gantimpala: <ItemArt item={b.unlocksItem} size={28} /> {b.unlocksItem.name}</small>
                  )}
                  {b.earned && b.earnedAt && <small className="muted">{new Date(b.earnedAt).toLocaleDateString('fil-PH')}</small>}
                </div>
              ))}
            </div>
          </>
        )}
      </main>
    </>
  );
}
