// English help for learners who know English better than Filipino (the Translate button).
// Translations live in en.json, keyed by the exact Filipino text the app shows.
import en from './en.json';

const norm = (s) => s.replace(/\s+/g, ' ').trim();

const phrases = new Map(Object.entries(en.phrases).map(([fil, eng]) => [norm(fil), eng]));

// Feedback messages are filled in on the server ("Ang '{choice}' ay {label}. ..."), so match them
// against their template and carry the filled-in values over. {choice} stays in Filipino: it is
// the learner's own answer. {label} is a grammar label and gets its English gloss.
const escape = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
const templates = Object.entries(en.templates).map(([fil, eng]) => {
  const names = [];
  const pattern = escape(norm(fil)).replace(/\\\{(\w+)\\\}/g, (_, name) => {
    names.push(name);
    return '(.+?)';
  });
  return { regex: new RegExp(`^${pattern}$`), names, eng };
});

export function translateLabel(label) {
  return en.labels[label] || label;
}

/** English for a Filipino text, or null when there is no translation (then no Translate button is shown). */
export function toEnglish(text) {
  if (typeof text !== 'string' || !text.trim()) return null;
  const key = norm(text);
  if (phrases.has(key)) return phrases.get(key);
  if (en.labels[key]) return en.labels[key];
  for (const t of templates) {
    const m = key.match(t.regex);
    if (!m) continue;
    const values = Object.fromEntries(t.names.map((n, i) => [n, m[i + 1]]));
    return t.eng.replace(/\{(\w+)\}/g, (_, n) => (n === 'label' ? translateLabel(values[n]) : values[n]));
  }
  return null;
}
