import { Badge } from '@mantine/core'
import { STATUS_COLOR, PRIORITY_COLOR } from '../theme'

export function StatusBadge({ status }) {
  return (
    <Badge color={STATUS_COLOR[status] || 'gray'} variant="light" radius="sm">
      {status}
    </Badge>
  )
}

export function PriorityBadge({ priority }) {
  return (
    <Badge color={PRIORITY_COLOR[priority] || 'gray'} variant="light" radius="sm">
      {priority}
    </Badge>
  )
}
