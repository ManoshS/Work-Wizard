import { useDroppable } from '@dnd-kit/core'
import { Group, Text, Badge } from '@mantine/core'
import { STATUS_COLOR } from '../theme'
import DefectCard from './DefectCard'

export default function KanbanColumn({ status, defects, dropState }) {
  const { setNodeRef } = useDroppable({ id: status })
  const cls =
    dropState === 'ok' ? ' drop-ok' : dropState === 'no' ? ' drop-no' : ''

  return (
    <div ref={setNodeRef} className={`col${cls}`}>
      <Group justify="space-between" px="sm" py="xs">
        <Group gap={6}>
          <Badge size="xs" circle color={STATUS_COLOR[status]} variant="filled" />
          <Text size="sm" fw={600}>
            {status}
          </Text>
        </Group>
        <Badge size="sm" variant="default" circle>
          {defects.length}
        </Badge>
      </Group>
      <div className="col-body">
        {defects.map((d) => (
          <DefectCard key={d.id} defect={d} />
        ))}
      </div>
    </div>
  )
}
