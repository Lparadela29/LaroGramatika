import Phaser from 'phaser';
import { MAZE_LAYOUTS } from './mazeLayouts.js';
import ghostUrl from '../../assets/art/sprites/ghost.svg';

export const CELL = 64;
const MOVE_MS = 150;
const DIRS = { up: [0, -1], down: [0, 1], left: [-1, 0], right: [1, 0] };
// Night theme (see styles/global.css). Wall vs floor is 3.2:1; label text vs pill is 16.6:1.
const FLOOR = 0x1a2240;
const FLOOR_DOT = 0x222b50;
const WALL = 0x5b6db0;
const WALL_EDGE = 0x3f4d85;
const WALL_TOP = 0x7083c8;
const OUTLINE = 0x0e1430;
const CHUNK_COLORS = [0xff8a5c, 0x3fd3c4, 0xffd24a, 0x5fdc8f, 0xb99bff];

/**
 * Maze-chase scene (SRS 3.1). The learner walks to the chunk that answers the question.
 * Chasers move slowly on the grid; touching one costs a life. The scene never knows the answer:
 * it only reports which chunk was collected, and React asks the server.
 *
 * Bus events in:  load {pieces, layoutIndex, stepMs, playerEmoji}, pause, resume, reset-positions,
 *                 remove [pieceIds], dir 'up'|'down'|'left'|'right'|null
 * Bus events out: ready, loaded (item drawn, still paused), collect pieceId, contact
 *
 * An item always loads paused; 'resume' starts it.
 */
export default class MazeScene extends Phaser.Scene {
  constructor() {
    super('MazeScene');
  }

  preload() {
    this.load.svg('ghost', ghostUrl, { width: 96, height: 96 });
  }

  create() {
    this.bus = this.registry.get('bus');
    this.paused = true;
    this.objects = [];
    this.touchDir = null;
    this.swipeDir = null;
    

    this.input.on('pointerdown', (p) => (this.swipeStart = { x: p.x, y: p.y }));
    this.input.on('pointerup', (p) => {
      if (!this.swipeStart) return;
      const dx = p.x - this.swipeStart.x;
      const dy = p.y - this.swipeStart.y;
      if (Math.max(Math.abs(dx), Math.abs(dy)) > 24) {
        this.swipeDir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : dy > 0 ? 'down' : 'up';
      }
      this.swipeStart = null;
    });

    const on = (evt, fn) => {
      this.bus.on(evt, fn, this);
      this.events.once('shutdown', () => this.bus.off(evt, fn, this));
    };
    on('load', this.loadItem);
    on('pause', () => this.freeze());
    on('resume', () => {
      this.paused = false;
      this.tweens.resumeAll();
      this.invulnerableUntil = this.time.now + 1200;
    });
    on('reset-positions', this.resetPositions);
    on('remove', (ids) => ids.forEach((id) => this.removeChunk(id)));
    on('dir', (d) => (this.touchDir = d));

    this.bus.emit('ready');
  }

  /** Stop the game and hold every sprite where it is (ghosts mid-glide included). */
  freeze() {
    this.paused = true;
    this.tweens.pauseAll();
  }

  loadItem({ pieces, layoutIndex = 0, stepMs = 650, playerEmoji = '🙂', playerArt = null }) {
    this.tweens.killAll();
    this.tweens.resumeAll();
    this.objects.forEach((o) => o.destroy());
    this.objects = [];
    if (this.chaserTimer) this.chaserTimer.remove();

    this.layout = MAZE_LAYOUTS[layoutIndex % MAZE_LAYOUTS.length];
    this.chaserStarts = [];
    const spots = [];
    this.layout.forEach((row, y) =>
      [...row].forEach((c, x) => {
        if (c === 'P') this.playerStart = { x, y };
        if (c === 'C') this.chaserStarts.push({ x, y });
        if (/[1-5]/.test(c)) spots.push({ x, y });
      }),
    );

    const g = this.add.graphics();
    this.objects.push(g);
    this.layout.forEach((row, y) =>
      [...row].forEach((c, x) => {
        const px = x * CELL;
        const py = y * CELL;
        if (c === '#') {
          // Rounded tile with a darker lower edge and a lighter top lip (light from above)
          g.fillStyle(WALL_EDGE, 1).fillRoundedRect(px + 3, py + 5, CELL - 6, CELL - 6, 12);
          g.fillStyle(WALL, 1).fillRoundedRect(px + 3, py + 3, CELL - 6, CELL - 8, 12);
          g.fillStyle(WALL_TOP, 1).fillRoundedRect(px + 10, py + 7, CELL - 20, 4, 2);
        } else {
          g.fillStyle(FLOOR, 1).fillRect(px, py, CELL, CELL);
          g.fillStyle(FLOOR_DOT, 1).fillCircle(px + CELL / 2, py + CELL / 2, 3);
        }
      }),
    );

    Phaser.Utils.Array.Shuffle(spots);
    this.chunks = pieces.slice(0, spots.length).map((piece, i) => {
      const s = spots[i];
      const cx = s.x * CELL + CELL / 2;
      const cy = s.y * CELL + CELL / 2;
      const gem = this.add.circle(cx, cy, 14, CHUNK_COLORS[i % CHUNK_COLORS.length]).setStrokeStyle(3, OUTLINE);
      const label = this.add
        .text(cx, cy - 26, piece.text, {
          fontFamily: 'Nunito, Arial, sans-serif',
          fontSize: '19px', // the board is scaled down on tablets; this stays readable there
          fontStyle: 'bold',
          color: '#f3f5fc',
          backgroundColor: '#0e1430',
          padding: { x: 8, y: 4 },
          align: 'center',
          wordWrap: { width: CELL * 2.4 },
        })
        .setOrigin(0.5, 1)
        .setDepth(5);
      this.tweens.add({ targets: gem, scale: 1.15, yoyo: true, repeat: -1, duration: 600 });
      this.objects.push(gem, label);
      return { pieceId: piece.id, x: s.x, y: s.y, gem, label };
    });

    this.player = { ...this.playerStart, moving: false, dir: null };
    const artKey = playerArt ? `player:${playerArt}` : null;
    this.playerSprite = artKey && this.textures.exists(artKey)
      ? this.add.image(0, 0, artKey).setDisplaySize(52, 52).setOrigin(0.5).setDepth(4)
      : this.add.text(0, 0, playerEmoji, { fontSize: '40px' }).setOrigin(0.5).setDepth(4);
    this.objects.push(this.playerSprite);
    if (artKey && !this.textures.exists(artKey)) this.swapPlayerToArt(artKey, playerArt);
    this.chasers = this.chaserStarts.map((s) => {
      const sprite = this.textures.exists('ghost')
        ? this.add.image(0, 0, 'ghost').setDisplaySize(66, 66).setOrigin(0.5).setDepth(3)
        : this.add.text(0, 0, '👻', { fontSize: '38px' }).setOrigin(0.5).setDepth(3);
      this.objects.push(sprite);
      return { ...s, sprite };
    });
    this.resetPositions();

    this.stepMs = stepMs;
    this.chaserTimer = this.time.addEvent({ delay: stepMs, loop: true, callback: this.moveChasers, callbackScope: this });
    // Every item opens paused so the learner can read the prompt first. Nothing moves (player or
    // chasers) until React sends 'resume' when the learner presses "Handa na!".
    this.paused = true;
    this.touchDir = null;
    this.invulnerableUntil = this.time.now + 1500;
    this.bus.emit('loaded');
  }

  /** Load the avatar SVG once, then replace the emoji stand-in at the same spot. */
  swapPlayerToArt(key, url) {
    this.load.svg(key, url, { width: 104, height: 104 });
    this.load.once('complete', () => {
      const old = this.playerSprite;
      if (!old?.active || !this.textures.exists(key)) return;
      const sprite = this.add.image(old.x, old.y, key).setDisplaySize(52, 52).setOrigin(0.5).setDepth(4);
      this.tweens.killTweensOf(old);
      this.player.moving = false;
      this.objects = this.objects.map((o) => (o === old ? sprite : o));
      this.playerSprite = sprite;
      old.destroy();
      this.place(sprite, this.player);
    });
    this.load.start();
  }

  resetPositions() {
    if (!this.player) return;
    this.tweens.killTweensOf(this.playerSprite);
    Object.assign(this.player, this.playerStart, { moving: false });
    this.place(this.playerSprite, this.player);
    this.chasers.forEach((c, i) => {
      this.tweens.killTweensOf(c.sprite);
      Object.assign(c, this.chaserStarts[i]);
      this.place(c.sprite, c);
    });
    this.swipeDir = null;
    this.invulnerableUntil = this.time.now + 1500;
  }

  removeChunk(pieceId) {
    const c = this.chunks?.find((k) => k.pieceId === pieceId);
    if (!c) return;
    c.gem.destroy();
    c.label.destroy();
    this.chunks = this.chunks.filter((k) => k !== c);
  }

  place(sprite, pos) {
    sprite.setPosition(pos.x * CELL + CELL / 2, pos.y * CELL + CELL / 2);
  }

  isOpen(x, y) {
    return this.layout[y]?.[x] !== undefined && this.layout[y][x] !== '#';
  }

    /** Direction from the keyboard or buttons (sent by React through 'dir'), else the last swipe. */
  heldDir() {
    return this.touchDir || this.swipeDir;
  }

  update() {
    if (this.paused || !this.player) return;
    if (!this.player.moving) this.stepPlayer();
    this.checkContact();
  }

  /**
   * Start a one-cell step in the held direction. When a step ends, the next one starts in the same frame,
   * so holding a key glides at a constant speed instead of pausing at every cell.
   */
  stepPlayer() {
    const dir = this.heldDir();
    if (!dir) return;
    const [dx, dy] = DIRS[dir];
    const nx = this.player.x + dx;
    const ny = this.player.y + dy;
    if (!this.isOpen(nx, ny)) {
      if (dir === this.swipeDir) this.swipeDir = null;
      return;
    }
    this.player.moving = true;
    this.player.x = nx;
    this.player.y = ny;
    this.tweens.add({
      targets: this.playerSprite,
      x: nx * CELL + CELL / 2,
      y: ny * CELL + CELL / 2,
      duration: MOVE_MS,
      ease: 'Linear',
      onComplete: () => {
        this.player.moving = false;
        this.checkChunk();
        if (!this.paused) this.stepPlayer();
      },
    });
  }

  checkChunk() {
    if (this.paused) return;
    const c = this.chunks.find((k) => k.x === this.player.x && k.y === this.player.y);
    if (c) {
      this.freeze();
      this.bus.emit('collect', c.pieceId);
    }
  }

  /** Checked every frame against where the sprites are drawn, so a touch counts the moment they meet. */
  checkContact() {
    if (this.paused || this.time.now < this.invulnerableUntil) return;
    const p = this.playerSprite;
    const reach = CELL * 0.6;
    const hit = this.chasers.some((c) => Math.abs(c.sprite.x - p.x) < reach && Math.abs(c.sprite.y - p.y) < reach);
    if (hit) {
      this.freeze();
      this.cameras.main.shake(200, 0.01);
      this.bus.emit('contact');
    }
  }

  moveChasers() {
    if (this.paused) return;
    this.chasers.forEach((c) => {
      const options = Object.values(DIRS)
        .map(([dx, dy]) => ({ x: c.x + dx, y: c.y + dy }))
        .filter((p) => this.isOpen(p.x, p.y));
      if (!options.length) return;
      let next;
      if (Math.random() < 0.65) next = this.stepToward(c, this.player);
      if (!next) next = Phaser.Utils.Array.GetRandom(options);
      c.x = next.x;
      c.y = next.y;
      // Glide for the whole step time (not a short hop then a wait), so ghosts drift steadily
      this.tweens.killTweensOf(c.sprite);
      this.tweens.add({
        targets: c.sprite,
        x: next.x * CELL + CELL / 2,
        y: next.y * CELL + CELL / 2,
        duration: this.stepMs * 0.95,
        ease: 'Linear',
      });
    });
  }

  /** First step of the shortest path from a to b (BFS over the grid). */
  stepToward(a, b) {
    const key = (p) => p.x + ',' + p.y;
    const prev = new Map([[key(a), null]]);
    const queue = [{ x: a.x, y: a.y }];
    while (queue.length) {
      const cur = queue.shift();
      if (cur.x === b.x && cur.y === b.y) {
        let p = cur;
        while (prev.get(key(p)) && key(prev.get(key(p))) !== key(a)) p = prev.get(key(p));
        return key(p) === key(a) ? null : p;
      }
      for (const [dx, dy] of Object.values(DIRS)) {
        const n = { x: cur.x + dx, y: cur.y + dy };
        if (this.isOpen(n.x, n.y) && !prev.has(key(n))) {
          prev.set(key(n), cur);
          queue.push(n);
        }
      }
    }
    return null;
  }
}
