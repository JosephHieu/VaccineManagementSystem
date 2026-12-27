import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { expect, test } from 'vitest'
import { createStore } from '@/app/store'
import { CHUA_DANG_NHAP, giaLap, LAM_MOI, type XuLy } from '@/test/giaLap'
import TrangThaiKetNoi from './TrangThaiKetNoi'

function moVoi(health: XuLy) {
  giaLap({ [LAM_MOI]: CHUA_DANG_NHAP, 'GET /api/health': health })
  render(
    <Provider store={createStore()}>
      <TrangThaiKetNoi />
    </Provider>,
  )
}

test('hiển thị đang kiểm tra khi chưa có phản hồi', () => {
  moVoi(() => new Promise<Response>(() => undefined))
  expect(screen.getByRole('status')).toHaveTextContent('Đang kiểm tra')
})

test('hiển thị đã kết nối khi backend trả UP', async () => {
  moVoi(() => Response.json({ status: 'UP' }))
  expect(await screen.findByText(/Đã kết nối/)).toBeInTheDocument()
})

test('hiển thị mất kết nối khi database ngừng (503)', async () => {
  moVoi(() => Response.json({ status: 'DOWN' }, { status: 503 }))
  expect(await screen.findByText(/Mất kết nối/)).toBeInTheDocument()
})

test('hiển thị mất kết nối khi không gọi được backend', async () => {
  moVoi(() => Promise.reject(new TypeError('Failed to fetch')))
  expect(await screen.findByText(/Mất kết nối/)).toBeInTheDocument()
})
