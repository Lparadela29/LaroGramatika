import { forwardRef, useEffect, useImperativeHandle, useRef } from 'react';
import Phaser from 'phaser';
import MazeScene, { CELL } from './MazeScene.js';

/**
 * React wrapper around the Phaser maze. The parent calls ref.send(type, payload) to control the scene.
 * Each item loads paused; onLoaded(payload) fires once it is drawn, and the parent sends 'resume' to start.
 * `overlay` is drawn on top of the maze (used for the "Handa na!" start screen).
 */
const MazeGame = forwardRef(function MazeGame({ loadPayload, onCollect, onContact, onLoaded, overlay }, ref) {
  const hostRef = useRef(null);
  const busRef = useRef(null);
  const readyRef = useRef(false);
  const pendingLoad = useRef(null);
  const handlers = useRef({ onCollect, onContact, onLoaded });
  handlers.current = { onCollect, onContact, onLoaded };

  useEffect(() => {
    // A fresh bus per game: in React StrictMode the first game is destroyed right away,
    // and its scene must not receive events meant for the second one.
    const bus = new Phaser.Events.EventEmitter();
    busRef.current = bus;
    const host = hostRef.current;
    host.replaceChildren(); // remove any canvas left behind by an earlier game
    const game = new Phaser.Game({
      type: Phaser.AUTO,
      parent: host,
      width: 13 * CELL,
      height: 9 * CELL,
      backgroundColor: '#1a2240', // maze floor, matches MazeScene FLOOR
      scale: { mode: Phaser.Scale.FIT, autoCenter: Phaser.Scale.CENTER_BOTH },
      scene: [],
      input: { keyboard: false }, // keys are handled below on the whole window
    });
    game.registry.set('bus', bus);
    bus.on('ready', () => {
      readyRef.current = true;
      if (pendingLoad.current) bus.emit('load', pendingLoad.current);
    });
    bus.on('collect', (id) => handlers.current.onCollect(id));
    bus.on('contact', () => handlers.current.onContact());
    bus.on('loaded', () => handlers.current.onLoaded?.(pendingLoad.current));
    game.scene.add('MazeScene', MazeScene, true);
    return () => {
      readyRef.current = false;
      if (busRef.current === bus) busRef.current = null;
      bus.removeAllListeners();
      game.destroy(true);
      // Phaser can keep its canvas if destroyed before it finished starting; remove it ourselves
      setTimeout(() => {
        if (game.canvas?.parentNode === host) host.removeChild(game.canvas);
      }, 0);
    };
  }, []);

  // Arrow keys and W/A/S/D anywhere on the page; no need to click the maze first
  useEffect(() => {
    const KEY_DIR = {
      ArrowUp: 'up', ArrowDown: 'down', ArrowLeft: 'left', ArrowRight: 'right',
      w: 'up', s: 'down', a: 'left', d: 'right', W: 'up', S: 'down', A: 'left', D: 'right',
    };
    const held = [];
    const onDown = (e) => {
      const dir = KEY_DIR[e.key];
      if (!dir || e.target.closest?.('input, textarea')) return;
      e.preventDefault(); // stop the page from scrolling
      if (!held.includes(dir)) held.push(dir);
      busRef.current?.emit('dir', dir);
    };
    const onUp = (e) => {
      const dir = KEY_DIR[e.key];
      if (!dir) return;
      const i = held.indexOf(dir);
      if (i >= 0) held.splice(i, 1);
      busRef.current?.emit('dir', held.length ? held[held.length - 1] : null);
    };
    const onBlur = () => {
      held.length = 0;
      busRef.current?.emit('dir', null);
    };
    window.addEventListener('keydown', onDown);
    window.addEventListener('keyup', onUp);
    window.addEventListener('blur', onBlur);
    return () => {
      window.removeEventListener('keydown', onDown);
      window.removeEventListener('keyup', onUp);
      window.removeEventListener('blur', onBlur);
    };
  }, []);

  useEffect(() => {
    if (!loadPayload) return;
    pendingLoad.current = loadPayload;
    if (readyRef.current) busRef.current?.emit('load', loadPayload);
  }, [loadPayload]);

  useImperativeHandle(ref, () => ({
    send: (type, payload) => {
      if (readyRef.current) busRef.current?.emit(type, payload);
    },
  }));

  const press = (d) => busRef.current?.emit('dir', d);
  const release = () => busRef.current?.emit('dir', null);
  const pad = (d, label) => (
    <button
      className={`dpad-btn ${d}`}
      aria-label={d}
      onPointerDown={(e) => {
        e.preventDefault();
        press(d);
      }}
      onPointerUp={release}
      onPointerLeave={release}
      onPointerCancel={release}
    >
      {label}
    </button>
  );

  return (
    <div className="maze-wrap">
      <div className="maze-stage">
        <div ref={hostRef} className="maze-canvas" />
        {overlay}
      </div>
      <p className="maze-help">Gamitin ang arrow keys, W A S D, o ang mga button para gumalaw.</p>
      <div className="dpad" aria-label="Mga kontrol">
        {pad('up', '▲')}
        {pad('left', '◀')}
        {pad('right', '▶')}
        {pad('down', '▼')}
      </div>
    </div>
  );
});

export default MazeGame;