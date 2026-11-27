import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { levelApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { ErrorBox, GuideOwl, Loading, TopBar } from '../components/ui.jsx';

/** Short lesson screens, then a worked example, before play (SRS 2.3). Replays may skip. */
export default function LevelIntroPage() {
  const { levelId } = useParams();
  const navigate = useNavigate();
  const [intro, setIntro] = useState(null);
  const [screen, setScreen] = useState(0);
  const [error, setError] = useState('');

  const load = useCallback(() => {
    setError('');
    levelApi.intro(levelId).then(setIntro).catch((err) => setError(errorMessage(err)));
  }, [levelId]);
  useEffect(load, [load]);

  const play = () => navigate(`/levels/${levelId}/play`);

  if (error) {
    return (<><TopBar back="/map" /><main className="page narrow"><ErrorBox message={error} onRetry={load} /></main></>);
  }
  if (!intro) return <Loading />;

  const screens = intro.introScreens || [];
  const ex = intro.workedExample;
  const total = screens.length + (ex ? 1 : 0);
  const onExample = screen >= screens.length;

  return (
    <>
      <TopBar back={`/islands/${intro.islandId}`} title={intro.title} />
      <main className="page narrow">
        <div className="card intro-card">
          {!onExample && <GuideOwl>{screens[screen]}</GuideOwl>}
          {onExample && ex && (
            <div className="worked-example">
              <GuideOwl>Tingnan ang halimbawa:</GuideOwl>
              <p className="example-sentence">
                {highlight(ex.sentence, ex.highlight)}
              </p>
              {ex.label && <p className="example-label">{ex.highlight} = <strong>{ex.label}</strong></p>}
              {ex.explain && <p>{ex.explain}</p>}
            </div>
          )}
          <div className="dots">
            {Array.from({ length: total }, (_, i) => <span key={i} className={i === screen ? 'dot on' : 'dot'} />)}
          </div>
          <div className="row">
            {screen > 0 && <button className="btn" onClick={() => setScreen(screen - 1)}>← Bumalik</button>}
            {screen < total - 1 ? (
              <button className="btn primary big" onClick={() => setScreen(screen + 1)}>Susunod →</button>
            ) : (
              <button className="btn primary big" onClick={play}>Maglaro!</button>
            )}
            {intro.clearedBefore && screen < total - 1 && (
              <button className="btn ghost" onClick={play}>Laktawan</button>
            )}
          </div>
        </div>
      </main>
    </>
  );
}

function highlight(sentence, part) {
  if (!part || !sentence?.includes(part)) return sentence;
  const i = sentence.indexOf(part);
  return (
    <>
      {sentence.slice(0, i)}
      <mark>{part}</mark>
      {sentence.slice(i + part.length)}
    </>
  );
}
