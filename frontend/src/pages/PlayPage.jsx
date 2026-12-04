import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { levelApi } from '../api/endpoints.js';
import { errorMessage } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { ErrorBox, GuideOwl, Lives, Loading, Modal, NextIcon, TopBar, WithEnglish } from '../components/ui.jsx';
import { avatarEmoji } from '../components/avatars.js';
import { avatarArtUrl } from '../components/Art.jsx';
import MazeGame from '../game/maze/MazeGame.jsx';
import BuildGame from '../game/build/BuildGame.jsx';

const CORRECT_PAUSE_MS = 1300;
/** Pause between submitting an answer and showing its feedback popup or answer reveal. */
const FEEDBACK_DELAY_MS = 1000;
const LIVES_OUT_MESSAGE = 'Naubos ang iyong buhay! Uulitin mo ang antas mula sa simula.';

/**
 * Runs one level session: shows each item, sends answers to the server, and shows the
 * feedback, hints, scaffold and answer reveal that come back (SRS Modules 3–5).
 */
export default function PlayPage() {
  const { levelId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const mazeRef = useRef(null);

  const [session, setSession] = useState(null);
  const [index, setIndex] = useState(0);
  const [lives, setLives] = useState(3);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState(null); // {kind, message, label}
  const [reveal, setReveal] = useState(null);
  const [hint, setHint] = useState(null); // {text, remaining}
  const [hintsLeft, setHintsLeft] = useState(2);
  const [removed, setRemoved] = useState([]);
  const [restartKey, setRestartKey] = useState(0);
  const itemStart = useRef(Date.now());
  const pendingFinish = useRef(null);
  const livesOutResult = useRef(null); // failed LevelResult when every heart is lost
  const mounted = useRef(true);
  useEffect(() => {
    mounted.current = true;
    return () => {
      mounted.current = false;
    };
  }, []);

  const load = useCallback(() => {
    setError('');
    levelApi
      .startSession(levelId)
      .then((s) => {
        setSession(s);
        setIndex(s.currentIndex);
        setLives(s.lives);
      })
      .catch((err) => setError(errorMessage(err)));
  }, [levelId]);
  useEffect(load, [load]);

  const item = session?.items[index];
  const isMaze = session?.activityType?.startsWith('MAZE_');

  // Reset per-item state when the item changes
  useEffect(() => {
    setRemoved([]);
    setHint(null);
    setHintsLeft(2);
    itemStart.current = Date.now();
  }, [item?.itemId]);

  const loadPayload = useMemo(() => {
    if (!isMaze || !item) return null;
    return {
      pieces: item.pieces.filter((p) => !removed.includes(p.id)),
      layoutIndex: index,
      stepMs: session.chaserStepMs,
      playerEmoji: avatarEmoji(user?.avatarCode),
      playerArt: avatarArtUrl(user?.avatarCode),
    };
    // removed is applied live through 'remove'; only reload on item change or restart
  }, [item?.itemId, restartKey, isMaze]); // eslint-disable-line react-hooks/exhaustive-deps

  // Start gate: each maze item loads paused. Tracked per payload, so a new item or a restart
  // (a new loadPayload) automatically needs "Handa na!" again.
  const [loadedFor, setLoadedFor] = useState(null);
  const [startedFor, setStartedFor] = useState(null);
  const mazeReady = !!loadPayload && loadedFor === loadPayload;
  const mazeStarted = !!loadPayload && startedFor === loadPayload;

  function startMaze() {
    if (!mazeReady || mazeStarted) return;
    setStartedFor(loadPayload);
    mazeRef.current?.send('resume');
  }

  const goToResults =(result) => navigate(`/results/${result.sessionId}`, { replace: true, state: { result } });

  function advance(res) {
    if (res.levelFinished) {
      goToResults(res.levelResult);
      return;
    }
    setIndex(res.currentIndex);
  }

  async function submit(response) {
    if (busy || !item) return;
    setBusy(true);
    const submittedAt = Date.now();
    // Wait until FEEDBACK_DELAY_MS after the answer was given (network time counts toward it),
    // so every popup appears a steady 1 s later. Input stays locked (busy) meanwhile.
    const afterDelay = () => new Promise((r) => setTimeout(r, Math.max(0, FEEDBACK_DELAY_MS - (Date.now() - submittedAt))));
    try {
      const res = await levelApi.submitAttempt(session.sessionId, {
        itemId: item.itemId,
        response,
        timeSpentMs: submittedAt - itemStart.current,
      });
      await afterDelay();
      if (!mounted.current) return;
      setLives(res.lives);
      if (res.levelResult?.livesOut) {
        // Last heart lost on a wrong answer: the level is failed and must be retaken from question 1.
        livesOutResult.current = res.levelResult;
        setFeedback({ kind: 'livesOut', message: LIVES_OUT_MESSAGE, label: res.chosenLabel });
      } else if (res.correct) {
        setFeedback({ kind: 'correct', message: res.message });
        setTimeout(() => {
          setFeedback(null);
          advance(res);
        }, CORRECT_PAUSE_MS);
      } else if (res.reveal) {
        pendingFinish.current = res;
        setReveal(res.reveal);
      } else {
        if (res.scaffoldRemovePieceIds?.length) {
          setRemoved((r) => [...r, ...res.scaffoldRemovePieceIds]);
          mazeRef.current?.send('remove', res.scaffoldRemovePieceIds);
        }
        setFeedback({
          kind: 'wrong',
          message: res.message,
          label: res.chosenLabel,
          scaffold: !!res.scaffoldRemovePieceIds?.length,
          lostLife: isMaze,
        });
      }
    } catch (err) {
      await afterDelay();
      if (!mounted.current) return;
      setFeedback({ kind: 'error', message: errorMessage(err) });
    } finally {
      if (mounted.current) setBusy(false);
    }
  }

  function closeFeedback() {
    setFeedback(null);
    if (isMaze) {
      mazeRef.current?.send('reset-positions');
      mazeRef.current?.send('resume');
    }
  }

  function closeReveal() {
    setReveal(null);
    const res = pendingFinish.current;
    pendingFinish.current = null;
    if (res) advance(res);
  }

  async function onContact() {
    try {
      const res = await levelApi.logEvent(session.sessionId, { itemId: item.itemId, type: 'CHASER_CONTACT' });
      setLives(res.lives);
      if (res.livesOut) {
        livesOutResult.current = res.levelResult;
        setFeedback({ kind: 'livesOut', message: LIVES_OUT_MESSAGE });
      } else {
        setFeedback({ kind: 'contact', message: 'Naabutan ka! Mag-ingat sa mga multo.' });
      }
    } catch (err) {
      setFeedback({ kind: 'error', message: errorMessage(err) });
    }
  }

  function closeContact(kind) {
    setFeedback(null);
    if (kind === 'livesOut') {
      // The server already ended this session as failed; show the failed results page.
      // "Ulitin" there starts a new session from question 1.
      const result = livesOutResult.current;
      if (result) goToResults(result);
    } else {
      mazeRef.current?.send('reset-positions');
      mazeRef.current?.send('resume');
    }
  }

  async function askHint() {
    if (hintsLeft <= 0 || !item) return;
    mazeRef.current?.send('pause');
    try {
      const res = await levelApi.hint(session.sessionId, item.itemId);
      setHint({ text: res.text, level: res.hintLevel });
      setHintsLeft(res.hintsRemaining);
    } catch (err) {
      if (err.response?.data?.error === 'NO_MORE_HINTS') setHintsLeft(0);
      setHint({ text: errorMessage(err) });
    }
  }

  function closeHint() {
    setHint(null);
    // Before "Handa na!" the maze stays paused; closing a hint must not start it.
    if (mazeStarted) mazeRef.current?.send('resume');
  }

  if (error) {
    return (<><TopBar back="/map" /><main className="page narrow"><ErrorBox message={error} onRetry={load} /></main></>);
  }
  if (!session || !item) return <Loading text="Inihahanda ang laro..." />;

  return (
    <>
      <TopBar back={`/levels/${levelId}/intro`} title={session.levelTitle} />
      <main className="page play">
        <div className="play-header">
          <span className="progress">Tanong {index + 1} sa {session.items.length}</span>
          {isMaze && <Lives lives={lives} max={session.maxLives} />}
          <button className="btn hint-btn" onClick={askHint} disabled={hintsLeft <= 0 || !!feedback || busy}>
            💡 Hint ({hintsLeft})
          </button>
        </div>
        <div className="prompt card">
          <WithEnglish as="p" className="prompt-text" text={item.prompt} />
          {item.content?.text && <p className="item-sentence">{item.content.text}</p>}
        </div>

        {isMaze ? (
          <MazeGame
            ref={mazeRef}
            loadPayload={loadPayload}
            onCollect={(id) => submit({ pieceId: id })}
            onContact={onContact}
            onLoaded={setLoadedFor}
            overlay={
              !mazeStarted && (
                <div className="maze-start" role="dialog" aria-label="Simulan ang laro">
                  <p className="maze-start-text">Basahin muna ang tanong sa itaas.</p>
                  <p className="maze-start-sub">Pindutin ang button kapag handa ka na.</p>
                  <button
                    key={mazeReady ? 'ready' : 'wait'} // remount so autoFocus lands once it is enabled
                    className="btn primary big"
                    autoFocus={mazeReady && !hint}
                    disabled={!mazeReady}
                    onClick={startMaze}
                  >
                    {mazeReady ? 'Handa na!' : 'Sandali...'}
                  </button>
                </div>
              )
            }
          />
        ) : (
          // Locked while an answer is being checked, so pieces can't move before the feedback appears
          <div className={busy ? 'build-locked' : undefined} aria-busy={busy}>
            {/* Each item's own type: the final challenge mixes sugnay, tambalan and talata steps.
                key: remount per item so a step never starts with the previous step's pieces. */}
            <BuildGame
              key={item.itemId}
              activityType={item.itemType || session.activityType}
              item={item}
              disabledIds={removed}
              busy={busy || !!feedback}
              onSubmit={submit}
            />
          </div>
        )}
      </main>

      {feedback && (
        <div className={`feedback ${feedback.kind}`} role="status">
          <GuideOwl mood={feedback.kind === 'correct' ? 'celebrating' : 'thinking'}>
            <strong><WithEnglish text={feedback.message} icon={feedback.kind === 'correct' ? '✔ ' : null} /></strong>
            {feedback.label && <WithEnglish as="div" className="chosen-label" text={`Ang napili mo ay: ${feedback.label}`} />}
            {feedback.scaffold && <WithEnglish as="div" className="muted" text="Tinanggal ko ang ilang pagpipilian para tulungan ka." />}
            {feedback.lostLife && <WithEnglish as="div" className="muted" text="Nabawasan ka ng isang buhay. ♥" />}
          </GuideOwl>
          {feedback.kind === 'wrong' || feedback.kind === 'error' ? (
            <button className="btn primary" autoFocus onClick={closeFeedback}>Subukan ulit</button>
          ) : feedback.kind === 'livesOut' ? (
            <button className="btn primary" autoFocus onClick={() => closeContact('livesOut')}>Tingnan ang resulta</button>
          ) : feedback.kind === 'contact' ? (
            <button className="btn primary" autoFocus onClick={() => closeContact('contact')}>Sige!</button>
          ) : null}
        </div>
      )}

      {hint && (
        <Modal onClose={closeHint}>
          <GuideOwl><WithEnglish text={hint.text} icon="💡 " /></GuideOwl>
          <button className="btn primary" autoFocus onClick={closeHint}>Salamat!</button>
        </Modal>
      )}

      {reveal && (
        <Modal onClose={closeReveal}>
          <h2>Ito ang tamang sagot</h2>
          <p className="reveal-answer">{reveal.answerText}</p>
          {reveal.explanation && <WithEnglish as="p" text={reveal.explanation} />}
          <button className="btn primary big" autoFocus onClick={closeReveal}>Susunod <NextIcon /></button>
        </Modal>
      )}
    </>
  );
}
