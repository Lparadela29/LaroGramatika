import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { Avatar, BadgeIcon, Logo, Mascot, UiIcon } from './Art.jsx';

export function GuideOwl({ children, mood = 'happy' }) {
  return (
    <div className="guide">
      <div className={`guide-owl ${mood}`} aria-hidden="true"><Mascot mood={mood} /></div>
      <div className="guide-bubble">{children}</div>
    </div>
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
        {back && <Link className="btn ghost" to={back}>← Bumalik</Link>}
        {title && <h1 className="topbar-title">{title}</h1>}
      </div>
      <nav className="topbar-right">
        <Link className="icon-link" to="/badges" title="Mga Badge" aria-label="Mga Badge"><BadgeIcon code="TATLONG_BITUIN" size={34} /></Link>
        <Link className="icon-link" to="/avatar" title="Aking Avatar">
          <Avatar code={user?.avatarCode} className="avatar-sm" />
          <span className="nick">{user?.nickname}</span>
        </Link>
        <Link className="icon-link" to="/settings" title="Settings" aria-label="Settings"><UiIcon name="settings" size="32px" /></Link>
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
