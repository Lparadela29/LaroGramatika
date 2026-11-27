import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { mapApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, Loading, Stars, TopBar } from '../components/ui.jsx';

import { ActivityIcon } from '../components/Art.jsx';

export default function LevelPathPage() {
  const { islandId } = useParams();
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    setError('');
    mapApi.getIslandLevels(islandId).then(setData).catch((err) => setError(errorMessage(err)));
  }, [islandId]);
  useEffect(load, [load]);

  return (
    <>
      <TopBar back="/map" title={data ? `Isla ${data.island.number}: ${data.island.name}` : 'Isla'} />
      <main className="page narrow">
        <ErrorBox message={error} onRetry={load} />
        {!data && !error && <Loading />}
        {data && (
          <ol className="level-path">
            {data.levels.map((lv) => {
              const body = (
                <>
                  <span className="level-num"><ActivityIcon type={lv.activityType} locked={lv.state === 'LOCKED'} /></span>
                  <span className="level-title">Antas {lv.orderNo}: {lv.title}</span>
                  {lv.state !== 'LOCKED' && <Stars count={lv.bestStars} size="sm" />}
                </>
              );
              return (
                <li key={lv.levelId} className={`level-node ${lv.state.toLowerCase()}`}>
                  {lv.state === 'LOCKED' ? (
                    <div className="level-card" title="Tapusin muna ang naunang antas">{body}</div>
                  ) : (
                    <Link className="level-card clickable" to={`/levels/${lv.levelId}/intro`}>{body}</Link>
                  )}
                </li>
              );
            })}
          </ol>
        )}
      </main>
    </>
  );
}
