import { fireEvent, render, screen } from '@testing-library/react'
import { lazy } from 'react'
import { Link, MemoryRouter, Route, Routes } from 'react-router-dom'
import { expect, test, vi } from 'vitest'
import TaiTrang from './TaiTrang'

test('không tải được trang thì báo lỗi, sang trang khác vẫn dùng được', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => undefined)
  const TrangHong = lazy(() => Promise.reject(new TypeError('Failed to fetch dynamically imported module')))
  render(
    <MemoryRouter initialEntries={['/hong']}>
      <Link to="/khac">Trang khác</Link>
      <TaiTrang>
        <Routes>
          <Route path="/hong" element={<TrangHong />} />
          <Route path="/khac" element={<h1>Đã mở</h1>} />
        </Routes>
      </TaiTrang>
    </MemoryRouter>,
  )
  expect(screen.getByRole('status')).toHaveTextContent('Đang tải…')
  expect(await screen.findByRole('alert')).toHaveTextContent('Không mở được trang này.')
  expect(screen.getByRole('button', { name: 'Thử lại' })).toBeInTheDocument()

  fireEvent.click(screen.getByRole('link', { name: 'Trang khác' }))
  expect(await screen.findByRole('heading', { name: 'Đã mở' })).toBeInTheDocument()
  vi.restoreAllMocks()
})
