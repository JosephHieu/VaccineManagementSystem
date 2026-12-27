import { render, screen } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import App from './App'

function giaLapFetch(phanHoi: () => Promise<Response>) {
  vi.stubGlobal('fetch', vi.fn(phanHoi))
}

test('hiển thị đang kiểm tra khi chưa có phản hồi', () => {
  giaLapFetch(() => new Promise<Response>(() => undefined))
  render(<App />)
  expect(screen.getByRole('status')).toHaveTextContent('Đang kiểm tra')
})

test('hiển thị đã kết nối khi backend trả UP', async () => {
  giaLapFetch(() => Promise.resolve(Response.json({ status: 'UP' })))
  render(<App />)
  expect(await screen.findByText(/Đã kết nối/)).toBeInTheDocument()
})

test('hiển thị mất kết nối khi database ngừng (503)', async () => {
  giaLapFetch(() => Promise.resolve(Response.json({ status: 'DOWN' }, { status: 503 })))
  render(<App />)
  expect(await screen.findByText(/Mất kết nối/)).toBeInTheDocument()
})

test('hiển thị mất kết nối khi không gọi được backend', async () => {
  giaLapFetch(() => Promise.reject(new TypeError('Failed to fetch')))
  render(<App />)
  expect(await screen.findByText(/Mất kết nối/)).toBeInTheDocument()
})
