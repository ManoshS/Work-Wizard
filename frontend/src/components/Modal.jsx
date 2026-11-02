import { Modal as MantineModal, Group } from '@mantine/core'

export default function Modal({ title, onClose, children, footer }) {
  return (
    <MantineModal opened onClose={onClose} title={title} centered radius="md">
      {children}
      {footer && (
        <Group justify="flex-end" mt="lg">
          {footer}
        </Group>
      )}
    </MantineModal>
  )
}
