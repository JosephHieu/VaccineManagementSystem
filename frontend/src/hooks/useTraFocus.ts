import { useRef } from 'react'

/** Cho hộp thoại không có nút mở cố định: khi đóng thì tự trả focus về nút vừa bấm. */
export function useTraFocus() {
  const nutDaMo = useRef<Element | null>(null)
  return {
    onOpenAutoFocus: () => {
      nutDaMo.current = document.activeElement
    },
    onCloseAutoFocus: (e: Event) => {
      e.preventDefault()
      if (nutDaMo.current instanceof HTMLElement) nutDaMo.current.focus()
    },
  }
}
