import { Timeline, Text } from '@mantine/core'

export default function HistoryTimeline({ history = [], userName }) {
  if (!history.length)
    return (
      <Text c="dimmed" ta="center" py="xl">
        No history yet.
      </Text>
    )
  return (
    <Timeline active={history.length} bulletSize={14} lineWidth={2}>
      {history.map((h, i) => (
        <Timeline.Item key={i} title={h.field}>
          <Text size="sm">
            {h.oldValue || '—'} → {h.newValue || '—'}
          </Text>
          <Text size="xs" c="dimmed" mt={2}>
            {userName(h.changedBy)} · {new Date(h.changedAt).toLocaleString()}
          </Text>
        </Timeline.Item>
      ))}
    </Timeline>
  )
}
