import { useEffect, useMemo, useState } from 'react';
import {
  DndContext, KeyboardSensor, PointerSensor, TouchSensor, useDraggable, useDroppable, useSensor, useSensors,
} from '@dnd-kit/core';
import { WithEnglish } from '../../components/ui.jsx';
import { buildResponse, previewText, slotsFor } from './slots.js';

const ROLE_CLASS = { CLAUSE: 'clause', MARKER: 'marker', SENTENCE: 'sentence', CHUNK: 'chunk' };

/**
 * Drag-and-drop construction workspace. Pieces can be dragged into slots or tapped:
 * tap a piece to put it in the first empty matching slot; tap a placed piece to take it back.
 */
export default function BuildGame({ activityType, item, disabledIds, busy, onSubmit }) {
  const slots = useMemo(() => slotsFor(activityType, item.content), [activityType, item.content]);
  const lockedSlot = item.content?.guided && item.content?.preplacedClauseId ? 'clause1' : null;
  const initial = () => (lockedSlot ? { clause1: item.content.preplacedClauseId } : {});
  const [placed, setPlaced] = useState(initial);

  useEffect(() => setPlaced(initial()), [item.itemId]); // eslint-disable-line react-hooks/exhaustive-deps

  // Scaffold: take back and hide pieces that are not part of any answer
  useEffect(() => {
    if (!disabledIds?.length) return;
    setPlaced((p) => Object.fromEntries(Object.entries(p).filter(([, id]) => !disabledIds.includes(id))));
  }, [disabledIds]);

  const pieceById = useMemo(() => Object.fromEntries(item.pieces.map((p) => [p.id, p])), [item.pieces]);
  const textOf = (id) => pieceById[id]?.text;
  const placedIds = new Set(Object.values(placed));
  const pool = item.pieces.filter((p) => !placedIds.has(p.id) && !disabledIds?.includes(p.id));
  const complete = slots.every((s) => placed[s.key] != null);

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 6 } }),
    useSensor(TouchSensor, { activationConstraint: { delay: 120, tolerance: 6 } }),
    useSensor(KeyboardSensor),
  );

  function putInSlot(pieceId, slotKey) {
    const slot = slots.find((s) => s.key === slotKey);
    const piece = pieceById[pieceId];
    if (!slot || !piece || piece.role !== slot.accepts || slotKey === lockedSlot) return;
    setPlaced((p) => {
      const next = Object.fromEntries(Object.entries(p).filter(([, id]) => id !== pieceId));
      next[slotKey] = pieceId;
      return next;
    });
  }

  function takeBack(pieceId) {
    setPlaced((p) => Object.fromEntries(Object.entries(p).filter(([k, id]) => id !== pieceId || k === lockedSlot)));
  }

  function tapPiece(piece) {
    const empty = slots.find((s) => s.accepts === piece.role && placed[s.key] == null && s.key !== lockedSlot);
    if (empty) putInSlot(piece.id, empty.key);
  }

  function onDragEnd({ active, over }) {
    const pieceId = active.data.current?.pieceId;
    if (!over || pieceId == null) return;
    if (over.id === 'pool') takeBack(pieceId);
    else putInSlot(pieceId, over.id);
  }

  const preview = previewText(activityType, placed, textOf);
  const layout = activityType === 'BUILD_TALATA'
    ? `paragraph${item.content?.sentencesOnly ? ' sentences-only' : ''}`
    : activityType === 'BUILD_SUGNAY' ? 'sugnay' : 'sentence';

  return (
    <DndContext sensors={sensors} onDragEnd={onDragEnd}>
      <div className="build">
        {item.content?.title && <h3 className="para-title">{item.content.title}</h3>}
        {item.content?.hint && <WithEnglish as="p" className="build-hint" text={item.content.hint} />}

        <div className={`slots ${layout}`}>
          {slots.map((s) => (
            <Slot key={s.key} slot={s} piece={pieceById[placed[s.key]]} locked={s.key === lockedSlot} onTap={takeBack} />
          ))}
        </div>

        <div className="preview" aria-live="polite">{preview || <WithEnglish text="Ilagay ang mga piraso sa mga kahon." />}</div>

        <Pool>
          {pool.map((p) => <Piece key={p.id} piece={p} onTap={() => tapPiece(p)} />)}
        </Pool>

        <button className="btn primary big" disabled={!complete || busy} onClick={() => onSubmit(buildResponse(activityType, placed))}>
          Suriin ✓
        </button>
      </div>
    </DndContext>
  );
}

function Slot({ slot, piece, locked, onTap }) {
  const { setNodeRef, isOver } = useDroppable({ id: slot.key });
  return (
    <div ref={setNodeRef} className={`slot ${ROLE_CLASS[slot.accepts]} ${isOver ? 'over' : ''} ${piece ? 'filled' : ''}`}>
      <span className="slot-label">{slot.label}</span>
      {piece ? (
        locked ? <div className={`piece ${ROLE_CLASS[piece.role]} locked`}>{piece.text}</div>
          : <Piece piece={piece} onTap={() => onTap(piece.id)} />
      ) : (
        <span className="slot-empty">＋</span>
      )}
    </div>
  );
}

function Pool({ children }) {
  const { setNodeRef, isOver } = useDroppable({ id: 'pool' });
  return <div ref={setNodeRef} className={`pool ${isOver ? 'over' : ''}`}>{children}</div>;
}

function Piece({ piece, onTap }) {
  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: `piece-${piece.id}`,
    data: { pieceId: piece.id },
  });
  const style = transform ? { transform: `translate(${transform.x}px, ${transform.y}px)`, zIndex: 50 } : undefined;
  return (
    <button
      ref={setNodeRef}
      style={style}
      className={`piece ${ROLE_CLASS[piece.role]} ${isDragging ? 'dragging' : ''}`}
      onClick={onTap}
      {...listeners}
      {...attributes}
    >
      {piece.text}
    </button>
  );
}
