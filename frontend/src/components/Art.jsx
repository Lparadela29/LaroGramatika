// Hand-drawn SVG art set (src/assets/art). Any code without a drawing falls back to its emoji,
// so the database's emoji values keep working and art can be added file by file.
import markUrl from '../assets/art/logo/mark.svg';
import owlHappy from '../assets/art/mascot/owl-happy.svg';
import owlThinking from '../assets/art/mascot/owl-thinking.svg';
import owlCelebrating from '../assets/art/mascot/owl-celebrating.svg';
import lockUrl from '../assets/art/icons/lock.svg';
import { avatarEmoji } from './avatars.js';

const byName = (files) =>
  Object.fromEntries(Object.entries(files).map(([path, url]) => [path.split('/').pop().replace('.svg', ''), url]));
const glob = {
  avatars: byName(import.meta.glob('../assets/art/avatars/*.svg', { eager: true, import: 'default' })),
  items: byName(import.meta.glob('../assets/art/items/*.svg', { eager: true, import: 'default' })),
  islands: byName(import.meta.glob('../assets/art/islands/*.svg', { eager: true, import: 'default' })),
  badges: byName(import.meta.glob('../assets/art/badges/*.svg', { eager: true, import: 'default' })),
  icons: byName(import.meta.glob('../assets/art/icons/*.svg', { eager: true, import: 'default' })),
};
const MOODS = { happy: owlHappy, thinking: owlThinking, celebrating: owlCelebrating };

/** Where each item sits in the shared 96x96 avatar frame: [x, y, size] of a square around it, for thumbnails. */
const ITEM_CROP = {
  HAT_TOPHAT: [24, -6, 46], HAT_SALAKOT: [12, -14, 72], HAT_CROWN: [26, -3, 44],
  FACE_SHADES: [22, 20, 52], FACE_FLOWER: [50, 14, 36], FACE_MAGNIFIER: [42, 32, 40],
  BACK_MEDAL: [30, 58, 36], BACK_CAPE: [14, 50, 66], BACK_BACKPACK: [28, 52, 56], BACK_TOOLBOX: [54, 56, 38],
};
/** Paint order on the avatar: back items first, then face, then hat. */
const SLOT_ORDER = { BACK: 0, FACE: 1, HAT: 2 };

const ACTIVITY_ICON = {
  MAZE_BAHAGI: 'maze', MAZE_SUGNAY: 'maze', MAZE_TAMBALAN: 'maze', MAZE_PANANDA: 'pananda',
  BUILD_TAMBALAN: 'build', BUILD_TALATA: 'talata',
};

const Img = ({ src, className }) => <img className={className} src={src} alt="" draggable="false" />;

export function avatarArtUrl(code) {
  return glob.avatars[code] || null;
}

/** The learner's avatar. With `items` (equipped avatar items), draws them on in slot order. */
export function Avatar({ code, className = 'avatar-sm', items = [] }) {
  const url = avatarArtUrl(code);
  const worn = [...items].filter(Boolean).sort((a, b) => SLOT_ORDER[a.slot] - SLOT_ORDER[b.slot]);
  return (
    <span className={`avatar-art ${className}`} aria-hidden="true">
      {url ? <Img src={url} /> : avatarEmoji(code)}
      {worn.map((it) =>
        glob.items[it.code] ? (
          <Img key={it.code} className="avatar-item-layer" src={glob.items[it.code]} />
        ) : (
          <span key={it.code} className={`avatar-layer ${it.slot.toLowerCase()}`}>{it.image}</span>
        ),
      )}
    </span>
  );
}

/** One avatar item on its own, cropped from the avatar frame. Falls back to the item's emoji. */
export function ItemArt({ item, size = 56 }) {
  const url = item && glob.items[item.code];
  if (!url) return <span className="item-emoji" style={{ fontSize: size * 0.75 }} aria-hidden="true">{item?.image}</span>;
  const [x, y, s] = ITEM_CROP[item.code] || [0, 0, 95];
  return (
    <span
      className="item-art"
      aria-hidden="true"
      style={{
        width: size, height: size, backgroundImage: `url(${url})`,
        backgroundSize: `${(96 / s) * 100}%`,
        backgroundPosition: `${(x / (96 - s)) * 100}% ${(y / (96 - s)) * 100}%`,
      }}
    />
  );
}

export function Mascot({ mood = 'happy' }) {
  return <Img src={MOODS[mood] || owlHappy} />;
}

export function Logo({ variant = 'full', as: Tag = 'span' }) {
  return (
    <Tag className={`logo ${variant}`}>
      <img className="logo-mark" src={markUrl} alt="" />
      <span className="logo-word">Laro<span>Gramatika</span></span>
    </Tag>
  );
}

export function LockIcon({ className = '' }) {
  return <Img className={`lock-icon ${className}`} src={lockUrl} />;
}

/** Island illustration by island number; locked islands are dimmed with a padlock on top. */
export function IslandArt({ n, locked }) {
  const url = glob.islands[`island-${n}`];
  return (
    <span className={`island-pic ${locked ? 'locked' : ''}`} aria-hidden="true">
      {url && <Img src={url} />}
      {locked && <LockIcon className="lock-over" />}
    </span>
  );
}

/** Badge medal or shield; unearned badges are greyed with a padlock. */
export function BadgeIcon({ code, earned = true, size = 72 }) {
  const url = glob.badges[code];
  return (
    <span className={`badge-pic ${earned ? 'earned' : 'locked'}`} style={{ width: size, height: size }} aria-hidden="true">
      {url ? <Img src={url} /> : '🏅'}
      {!earned && <LockIcon className="lock-over" />}
    </span>
  );
}

/** Level path icon for an activity type, or the padlock when locked. */
export function ActivityIcon({ type, locked }) {
  return <Img className="activity-icon" src={locked ? lockUrl : glob.icons[ACTIVITY_ICON[type] || 'maze']} />;
}

/** Small interface icon from assets/art/icons (e.g. "hint", "settings"), sized to the surrounding text. */
export function UiIcon({ name, size = '1.25em' }) {
  return <img className="ui-icon" src={glob.icons[name]} alt="" draggable="false" style={{ width: size, height: size }} />;
}
