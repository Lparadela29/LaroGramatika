/** Slot layouts for the construction activities (SRS 4.1, 4.2). */
export function slotsFor(activityType) {
  if (activityType === 'BUILD_TALATA') {
    return [
      { key: 'marker0', accepts: 'MARKER', label: 'Pananda' },
      { key: 'sentence0', accepts: 'SENTENCE', label: 'Pangungusap 1' },
      { key: 'marker1', accepts: 'MARKER', label: 'Pananda' },
      { key: 'sentence1', accepts: 'SENTENCE', label: 'Pangungusap 2' },
      { key: 'marker2', accepts: 'MARKER', label: 'Pananda' },
      { key: 'sentence2', accepts: 'SENTENCE', label: 'Pangungusap 3' },
      { key: 'missing', accepts: 'CHUNK', label: 'Pangatnig para sa ___' },
    ];
  }
  return [
    { key: 'clause1', accepts: 'CLAUSE', label: 'Unang sugnay' },
    { key: 'marker', accepts: 'MARKER', label: 'Pangatnig' },
    { key: 'clause2', accepts: 'CLAUSE', label: 'Ikalawang sugnay' },
  ];
}

export function buildResponse(activityType, placed) {
  if (activityType === 'BUILD_TALATA') {
    return {
      rows: [0, 1, 2].map((i) => ({ marker: placed[`marker${i}`], sentence: placed[`sentence${i}`] })),
      missing: placed.missing,
    };
  }
  return { clause1: placed.clause1, marker: placed.marker, clause2: placed.clause2 };
}

const cap = (s) => (s ? s.charAt(0).toUpperCase() + s.slice(1) : s);
const isQuestion = (...parts) => parts.some((p) => p && /\bba\b/i.test(p));

/** Sentence preview with automatic capitalization and punctuation, so learners focus on structure. */
export function previewText(activityType, placed, textOf) {
  if (activityType === 'BUILD_TALATA') {
    const missing = textOf(placed.missing) || '___';
    return [0, 1, 2]
      .map((i) => {
        const m = textOf(placed[`marker${i}`]);
        const s = textOf(placed[`sentence${i}`]);
        if (!m && !s) return '';
        const sentence = (s || '...').replace('___', missing);
        return m ? `${cap(m)}, ${sentence}` : cap(sentence);
      })
      .filter(Boolean)
      .join(' ');
  }
  const c1 = textOf(placed.clause1);
  const m = textOf(placed.marker);
  const c2 = textOf(placed.clause2);
  if (!c1 && !m && !c2) return '';
  const end = isQuestion(c1, c2) ? '?' : '.';
  return `${cap(c1 || '...')}, ${m || '___'} ${c2 || '...'}${c1 && m && c2 ? end : ''}`;
}
