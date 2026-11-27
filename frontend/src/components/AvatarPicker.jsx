import { AVATARS } from './avatars.js';
import { Avatar } from './Art.jsx';

export default function AvatarPicker({ value, onChange }) {
  return (
    <div className="avatar-grid" role="radiogroup">
      {AVATARS.map((a) => (
        <button
          type="button"
          key={a.code}
          role="radio"
          aria-checked={value === a.code}
          className={`avatar-choice ${value === a.code ? 'selected' : ''}`}
          onClick={() => onChange(a.code)}
        >
          <Avatar code={a.code} className="avatar-emoji" />
          <span>{a.name}</span>
        </button>
      ))}
    </div>
  );
}
