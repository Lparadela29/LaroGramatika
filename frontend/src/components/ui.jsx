import { Children, useState } from 'react';
import { Link } from 'react-router-dom';
import { toEnglish } from '../i18n/translate.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { Avatar, BadgeIcon, Logo, Mascot } from './Art.jsx';

/** Rounded line arrows for Bumalik / Susunod buttons; they take the button's text color and size. */
export function BackIcon() {
  return (
    <svg className="btn-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      <path d="M19 12H5M11 6l-6 6 6 6" />
    </svg>
  );
}

export function NextIcon() {
  return (
    <svg className="btn-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      <path d="M5 12h14M13 6l6 6-6 6" />
    </svg>
  );
}

/** The owl's speech bubble. Plain text gets the Translate button automatically when it has a translation. */
export function GuideOwl({ children, mood = 'happy' }) {
  const parts = Children.toArray(children);
  const plain = parts.length > 0 && parts.every((p) => typeof p === 'string');
  return (
    <div className="guide">
      <div className={`guide-owl ${mood}`} aria-hidden="true"><Mascot mood={mood} /></div>
      <div className="guide-bubble">{plain ? <WithEnglish text={parts} /> : children}</div>
    </div>
  );
}

/** English for one text, or for several texts shown together (all must have a translation). */
function englishFor(text) {
  const parts = (Array.isArray(text) ? text : [text]).filter((t) => typeof t === 'string' && t.trim());
  if (!parts.length) return null;
  const english = parts.map(toEnglish);
  return english.every(Boolean) ? english.join(' ') : null;
}

/**
 * Filipino text with a small Translate button that shows its English meaning underneath (draft translations
 * in i18n/en.json). The Filipino stays on screen, so the learner reads both. No translation, no button.
 * Never use it on answer choices or game sentences: the English would give the answer away.
 */
export function WithEnglish({ text, as: Tag = 'span', className = '', icon = null }) {
  const [open, setOpen] = useState(false);
  const english = englishFor(text);
  const shown = Array.isArray(text) ? text.join('') : text;
  return (
    <Tag className={`with-en ${className}`}>
      {icon}{shown}
      {english && (
        <button
          type="button"
          className={`en-btn ${open ? 'on' : ''}`}
          aria-pressed={open}
          aria-label={open ? 'Hide English' : 'Translate to English'}
          title={open ? 'Hide English' : 'Translate to English'}
          onClick={(e) => {
            e.stopPropagation();
            setOpen(!open);
          }}
        >
          Translate
        </button>
      )}
      {english && open && <span className="en-text" lang="en">{english}</span>}
    </Tag>
  );
}

export function Stars({ count, max = 3, size = 'md' }) {
  return (
    <span className={`stars stars-${size}`} aria-label={`${count} sa ${max} na bituin`}>
      {Array.from({ length: max }, (_, i) => (
        <span key={i} className={i < count ? 'star on' : 'star'}>★</span>
      ))}
    </span>
  );
}

export function Lives({ lives, max }) {
  return (
    <span className="lives" aria-label={`${lives} buhay`}>
      {Array.from({ length: max }, (_, i) => (
        <span key={i} className={i < lives ? 'heart on' : 'heart'}>♥</span>
      ))}
    </span>
  );
}

export function Loading({ text = 'Sandali lang...' }) {
  return <div className="loading"><span className="spinner" /> {text}</div>;
}

export function ErrorBox({ message, onRetry }) {
  if (!message) return null;
  return (
    <div className="error-box" role="alert">
      {message}
      {onRetry && <button className="btn small" onClick={onRetry}>Subukan ulit</button>}
    </div>
  );
}

export function TopBar({ back, title }) {
  const { user } = useAuth();
  return (
    <header className="topbar">
      <div className="topbar-left">
        <Link to="/map" aria-label="LaroGramatika" style={{ textDecoration: 'none' }}><Logo variant="compact" /></Link>
        {back && <Link className="btn ghost" to={back}><BackIcon /> Bumalik</Link>}
        {title && <h1 className="topbar-title">{title}</h1>}
      </div>
      <nav className="topbar-right">
        <Link className="icon-link" to="/badges" title="Mga Badge"><BadgeIcon code="TATLONG_BITUIN" size={34} /></Link>
        <Link className="icon-link" to="/avatar" title="Aking Avatar">
          <Avatar code={user?.avatarCode} className="avatar-sm" />
          <span className="nick">{user?.nickname}</span>
        </Link>
        <Link className="icon-link" to="/settings" title="Settings">⚙️</Link>
      </nav>
    </header>
  );
}

export function Modal({ children, onClose }) {
  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()} role="dialog" aria-modal="true">
        {children}
      </div>
    </div>
  );
}
