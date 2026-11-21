import { useState, useRef, useEffect } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import {
  ActionIcon,
  Paper,
  Group,
  Text,
  Stack,
  ScrollArea,
  Textarea,
  ThemeIcon,
  Badge,
  Tooltip,
  Box,
  Loader,
  Code,
} from '@mantine/core'
import { sendChat } from '../api/agent'

// Floating DTS assistant. Runs the Gemini tool-call agent on the backend and
// shows each tool it invoked (name + args + ok/error) under the reply, so the
// user can see exactly what actions were taken on their behalf.
const GREETING = {
  role: 'assistant',
  content:
    "Hi! I'm your DTS assistant. Ask me to create or assign defects, move them through the lifecycle, manage components, or pull a report.",
  actions: [],
}

export default function AgentChat() {
  const qc = useQueryClient()
  const [open, setOpen] = useState(false)
  const [messages, setMessages] = useState([GREETING])
  const [input, setInput] = useState('')
  const [busy, setBusy] = useState(false)
  const viewport = useRef(null)

  useEffect(() => {
    viewport.current?.scrollTo({ top: viewport.current.scrollHeight, behavior: 'smooth' })
  }, [messages, busy])

  async function send() {
    const text = input.trim()
    if (!text || busy) return
    const next = [...messages, { role: 'user', content: text }]
    setMessages(next)
    setInput('')
    setBusy(true)
    try {
      // Backend takes the conversation (minus our local-only greeting/actions).
      const history = next
        .filter((m) => m !== GREETING)
        .map((m) => ({ role: m.role, content: m.content }))
      const { reply, actions } = await sendChat(history)
      setMessages((m) => [...m, { role: 'assistant', content: reply, actions: actions || [] }])
      // The agent may have mutated data (defects/components/users) — refresh everything.
      if (actions?.some((a) => a.ok)) qc.invalidateQueries()
    } catch (e) {
      setMessages((m) => [
        ...m,
        { role: 'assistant', content: `⚠️ ${e.userMessage || 'Something went wrong.'}`, actions: [] },
      ])
    } finally {
      setBusy(false)
    }
  }

  function onKeyDown(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      send()
    }
  }

  if (!open) {
    return (
      <Tooltip label="DTS Assistant" position="left" withArrow>
        <ActionIcon
          onClick={() => setOpen(true)}
          size={56}
          radius="xl"
          variant="filled"
          aria-label="Open DTS assistant"
          style={{
            position: 'fixed',
            bottom: 24,
            right: 24,
            zIndex: 300,
            boxShadow: '0 8px 24px rgba(23,51,110,0.4)',
          }}
        >
          <ChatGlyph size={26} />
        </ActionIcon>
      </Tooltip>
    )
  }

  return (
    <Paper
      shadow="xl"
      withBorder
      radius="lg"
      style={{
        position: 'fixed',
        bottom: 24,
        right: 24,
        zIndex: 300,
        width: 400,
        maxWidth: 'calc(100vw - 32px)',
        height: 560,
        maxHeight: 'calc(100vh - 48px)',
        display: 'flex',
        flexDirection: 'column',
        overflow: 'hidden',
      }}
    >
      <Group
        justify="space-between"
        px="md"
        py="sm"
        bg="navy.7"
        c="white"
        style={{ flexShrink: 0 }}
      >
        <Group gap="xs">
          <ThemeIcon variant="white" color="navy" radius="xl" size="md">
            <ChatGlyph size={16} />
          </ThemeIcon>
          <div>
            <Text fw={700} size="sm" lh={1.1}>
              DTS Assistant
            </Text>
            <Text size="xs" opacity={0.85} lh={1.1}>
              Acts on your behalf
            </Text>
          </div>
        </Group>
        <ActionIcon variant="subtle" color="white" onClick={() => setOpen(false)} aria-label="Close">
          <CloseGlyph />
        </ActionIcon>
      </Group>

      <ScrollArea style={{ flex: 1 }} viewportRef={viewport} bg="var(--mantine-color-body)" p="md">
        <Stack gap="md">
          {messages.map((m, i) => (
            <Bubble key={i} message={m} />
          ))}
          {busy && (
            <Group gap="xs">
              <Loader size="xs" type="dots" />
              <Text size="sm" c="dimmed">
                Working…
              </Text>
            </Group>
          )}
        </Stack>
      </ScrollArea>

      <Box p="sm" style={{ flexShrink: 0, borderTop: '1px solid var(--mantine-color-default-border)' }}>
        <Group gap="xs" align="flex-end" wrap="nowrap">
          <Textarea
            placeholder="Ask the assistant to do something…"
            value={input}
            onChange={(e) => setInput(e.currentTarget.value)}
            onKeyDown={onKeyDown}
            autosize
            minRows={1}
            maxRows={4}
            disabled={busy}
            style={{ flex: 1 }}
          />
          <ActionIcon
            size={36}
            radius="md"
            variant="filled"
            onClick={send}
            disabled={busy || !input.trim()}
            aria-label="Send"
          >
            <SendGlyph />
          </ActionIcon>
        </Group>
      </Box>
    </Paper>
  )
}

function Bubble({ message }) {
  const mine = message.role === 'user'
  return (
    <Stack gap={6} align={mine ? 'flex-end' : 'flex-start'}>
      <Paper
        px="sm"
        py={8}
        radius="lg"
        withBorder={!mine}
        bg={mine ? 'navy.7' : 'var(--mantine-color-default)'}
        c={mine ? 'white' : undefined}
        style={{ maxWidth: '85%', whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}
      >
        <Text size="sm">{message.content}</Text>
      </Paper>
      {!mine && message.actions?.length > 0 && (
        <Stack gap={4} style={{ maxWidth: '85%' }}>
          {message.actions.map((a, i) => (
            <ToolCallChip key={i} action={a} />
          ))}
        </Stack>
      )}
    </Stack>
  )
}

// A single tool invocation the agent ran — expandable to show the args it passed.
function ToolCallChip({ action }) {
  const [show, setShow] = useState(false)
  const hasArgs = action.args && Object.keys(action.args).length > 0
  return (
    <Paper withBorder radius="md" p={6} bg="var(--mantine-color-body)">
      <Group gap="xs" wrap="nowrap" justify="space-between">
        <Group gap={6} wrap="nowrap" style={{ minWidth: 0 }}>
          <Badge
            size="xs"
            variant="light"
            color={action.ok ? 'teal' : 'red'}
            leftSection={action.ok ? '✓' : '✕'}
          >
            tool
          </Badge>
          <Code style={{ fontSize: 11 }}>{action.name}</Code>
        </Group>
        {(hasArgs || action.error) && (
          <ActionIcon size="xs" variant="subtle" color="gray" onClick={() => setShow((s) => !s)}>
            <Text size="xs">{show ? '−' : '⋯'}</Text>
          </ActionIcon>
        )}
      </Group>
      {show && (hasArgs || action.error) && (
        <Box>
          {hasArgs && (
            <Code block mt={6} style={{ fontSize: 11 }}>
              {JSON.stringify(action.args, null, 2)}
            </Code>
          )}
          {action.error && (
            <Text size="xs" c="red" mt={4}>
              {action.error}
            </Text>
          )}
        </Box>
      )}
    </Paper>
  )
}

/* --- inline glyphs (no icon dep in this project) --- */
function ChatGlyph({ size = 24 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
    </svg>
  )
}
function SendGlyph() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="22" y1="2" x2="11" y2="13" />
      <polygon points="22 2 15 22 11 13 2 9 22 2" />
    </svg>
  )
}
function CloseGlyph() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  )
}
