import { useDraggable } from '@dnd-kit/core'
import { useNavigate } from 'react-router-dom'
import { Card, Text, Group, Avatar } from '@mantine/core'
import { PriorityBadge } from './Badges'

export default function DefectCard({ defect }) {
  const nav = useNavigate()
  const { attributes, listeners, setNodeRef, isDragging } = useDraggable({
    id: defect.id,
    data: { status: defect.status },
  })

  return (
    <Card
      ref={setNodeRef}
      withBorder
      radius="md"
      padding="sm"
      className={`kard${isDragging ? ' dragging' : ''}`}
      {...listeners}
      {...attributes}
      onClick={() => nav(`/defects/${defect.id}`)}
    >
      <Text size="xs" c="dimmed" ff="monospace">
        {defect.defectNumber}
      </Text>
      <Text size="sm" fw={500} mt={2} mb="xs" lineClamp={2}>
        {defect.title}
      </Text>
      <Group justify="space-between" align="center">
        <PriorityBadge priority={defect.priority} />
        <Avatar size="sm" radius="xl" color={defect.assigneeId ? 'indigo' : 'gray'}>
          {defect.assigneeId ? `#${defect.assigneeId}` : '–'}
        </Avatar>
      </Group>
    </Card>
  )
}
