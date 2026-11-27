// Avatar list. Drawings live in src/assets/art/avatars/<code>.svg (see components/Art.jsx);
// the emoji is only a fallback for a code without a drawing.
export const AVATARS = [
  { code: 'turtle', name: 'Pagong', emoji: '🐢' },
  { code: 'parrot', name: 'Loro', emoji: '🦜' },
  { code: 'monkey', name: 'Unggoy', emoji: '🐒' },
  { code: 'fish', name: 'Isda', emoji: '🐟' },
  { code: 'butterfly', name: 'Paru-paro', emoji: '🦋' },
  { code: 'frog', name: 'Palaka', emoji: '🐸' },
  { code: 'cat', name: 'Pusa', emoji: '🐱' },
  { code: 'dog', name: 'Aso', emoji: '🐶' },
  { code: 'rabbit', name: 'Kuneho', emoji: '🐰' },
  { code: 'bear', name: 'Oso', emoji: '🐻' },
  { code: 'lion', name: 'Leon', emoji: '🦁' },
  { code: 'elephant', name: 'Elepante', emoji: '🐘' },
];

export function avatarEmoji(code) {
  return AVATARS.find((a) => a.code === code)?.emoji || '🙂';
}
