import { useCallback, useEffect, useState } from 'react';
import { rewardApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, Loading, TopBar } from '../components/ui.jsx';
import { Avatar, ItemArt, LockIcon } from '../components/Art.jsx';

const SLOT_NAME = { HAT: 'Sumbrero', FACE: 'Mukha', BACK: 'Likod' };

/** Avatar items are for display only; they never change gameplay (SRS 6.2). */
export default function AvatarPage() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    rewardApi.avatar().then(setData).catch((err) => setError(errorMessage(err)));
  }, []);
  useEffect(load, [load]);

  async function toggle(item) {
    if (item.state === 'LOCKED') return;
    setError('');
    try {
      setData(await rewardApi.toggleItem(item.itemId));
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  const equipped = (slot) => data?.items.find((i) => i.slot === slot && i.state === 'EQUIPPED');

  return (
    <>
      <TopBar back="/map" title="Aking Avatar" />
      <main className="page narrow">
        <ErrorBox message={error} />
        {!data ? (
          <Loading />
        ) : (
          <>
            <div className="avatar-stage card">
              <Avatar
                code={data.avatarCode}
                className="avatar-big"
                items={[equipped('BACK'), equipped('FACE'), equipped('HAT')]}
              />
              <div className="nick-big">{data.nickname}</div>
            </div>
            {Object.keys(SLOT_NAME).map((slot) => (
              <section key={slot} className="card">
                <h2>{SLOT_NAME[slot]}</h2>
                <div className="item-grid">
                  {data.items.filter((i) => i.slot === slot).map((item) => (
                    <button
                      key={item.itemId}
                      className={`item-tile ${item.state.toLowerCase()}`}
                      onClick={() => toggle(item)}
                      disabled={item.state === 'LOCKED'}
                      title={item.state === 'LOCKED' ? `Kunin ang badge: ${item.badgeNeeded}` : item.name}
                    >
                      <span className="item-img">
                        <ItemArt item={item} size={64} />
                        {item.state === 'LOCKED' && <LockIcon className="lock-over" />}
                      </span>
                      <span>{item.name}</span>
                      {item.state === 'LOCKED' && <small className="muted">Badge: {item.badgeNeeded}</small>}
                      {item.state === 'EQUIPPED' && <small className="tag ok">Suot</small>}
                    </button>
                  ))}
                </div>
              </section>
            ))}
          </>
        )}
      </main>
    </>
  );
}
