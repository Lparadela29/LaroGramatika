import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { mapApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, GuideOwl, Loading, TopBar } from '../components/ui.jsx';
import { IslandArt } from '../components/Art.jsx';

export default function IslandMapPage() {
  const location = useLocation();
  const [map, setMap] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    setError('');
    mapApi.getMap().then(setMap).catch((err) => setError(errorMessage(err)));
  }, []);
  useEffect(load, [load]);

  return (
    <>
      <TopBar title="Mapa ng mga Isla" />
      <main className="page">
        <GuideOwl>
          {location.state?.welcome
            ? 'Maligayang pagdating! Magsimula tayo sa Isla 1.'
            : 'Pumili ng isla. Tapusin ang lahat ng antas para mabuksan ang susunod na isla!'}
        </GuideOwl>
        <ErrorBox message={error} onRetry={load} />
        {!map && !error && <Loading />}
        {map && (
          <div className="island-grid">
            {map.islands.map((isl) => {
              const content = (
                <>
                  <div className="island-art"><IslandArt n={isl.number} locked={!isl.unlocked} /></div>
                  <div className="island-name">Isla {isl.number}: {isl.name}</div>
                  <div className="muted">{isl.gradingPeriod}</div>
                  <div className="island-stars">★ {isl.starsEarned} / {isl.starsPossible}</div>
                  {isl.cleared && <span className="tag ok">Tapos na!</span>}
                  {isl.islandId === map.currentIslandId && !isl.cleared && <span className="tag">Narito ka</span>}
                </>
              );
              return isl.unlocked ? (
                <Link key={isl.islandId} className="island card clickable" to={`/islands/${isl.islandId}`}>{content}</Link>
              ) : (
                <div key={isl.islandId} className="island card locked" title="Tapusin muna ang naunang isla">{content}</div>
              );
            })}
          </div>
        )}
      </main>
    </>
  );
}
