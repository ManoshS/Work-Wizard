import api from './client'

// messages: [{ role: 'user'|'assistant', content }] -> { reply, actions: [{name, args, ok, error}] }
export const sendChat = (messages) =>
  api.post('/agent/chat', { messages }).then((r) => r.data)
