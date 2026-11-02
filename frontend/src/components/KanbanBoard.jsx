import { useMemo, useState } from 'react'
import { DndContext, PointerSensor, useSensor, useSensors } from '@dnd-kit/core'
import { STATUSES, canMove } from '../lib/lifecycle'
import { useChangeStatus } from '../lib/hooks'
import KanbanColumn from './KanbanColumn'

export default function KanbanBoard({ defects }) {
  const changeStatus = useChangeStatus()
  const [dragFrom, setDragFrom] = useState(null)
  // 8px activation distance so a click (open detail) isn't swallowed by drag.
  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } }),
  )

  const byStatus = useMemo(() => {
    const g = Object.fromEntries(STATUSES.map((s) => [s, []]))
    for (const d of defects) (g[d.status] ||= []).push(d)
    return g
  }, [defects])

  function onDragEnd({ active, over }) {
    setDragFrom(null)
    if (!over) return
    const from = active.data.current?.status
    const to = over.id
    if (from === to || !canMove(from, to)) return // illegal/same -> no request
    changeStatus.mutate({ id: active.id, status: to })
  }

  return (
    <DndContext
      sensors={sensors}
      onDragStart={({ active }) => setDragFrom(active.data.current?.status)}
      onDragCancel={() => setDragFrom(null)}
      onDragEnd={onDragEnd}
    >
      <div className="board">
        {STATUSES.map((s) => (
          <KanbanColumn
            key={s}
            status={s}
            defects={byStatus[s]}
            dropState={
              !dragFrom ? null : canMove(dragFrom, s) ? 'ok' : 'no'
            }
          />
        ))}
      </div>
    </DndContext>
  )
}
