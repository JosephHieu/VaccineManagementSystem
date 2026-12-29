import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { IdCard } from 'lucide-react'
import { MemoryRouter } from 'react-router-dom'
import { expect, test, vi } from 'vitest'
import type { MucChucNang } from '@/lib/vaiTro'
import { bam } from '@/test/giaLap'
import MenuChinh from './MenuChinh'

function moMenu(soChucNang: number, { duongDan = '/trang-1', chiDangXuat = false } = {}) {
  const chucNang = Array.from({ length: soChucNang }, (_, i): MucChucNang => ({
    duongDan: `/trang-${i + 1}`,
    nhan: `Chức năng ${i + 1}`,
    bieuTuong: IdCard,
    vaiTro: ['ADMIN'],
  }))
  const dangXuat = vi.fn()
  render(
    <MemoryRouter initialEntries={[duongDan]}>
      <MenuChinh chucNang={chucNang} chiDangXuat={chiDangXuat} dangXuat={dangXuat} dangXuLy={false} />
    </MemoryRouter>,
  )
  return dangXuat
}

const nutThem = () => screen.getByRole('button', { name: 'Thêm' })

test('tối đa 4 mục thì không có "Thêm"', () => {
  moMenu(2)
  expect(screen.getAllByRole('listitem')).toHaveLength(4)
  expect(screen.queryByRole('button', { name: 'Thêm' })).not.toBeInTheDocument()
})

test('mật khẩu tạm thì chỉ có đăng xuất', () => {
  moMenu(0, { chiDangXuat: true })
  expect(screen.getAllByRole('listitem')).toHaveLength(1)
  expect(screen.getByRole('button', { name: 'Đăng xuất' })).toBeInTheDocument()
})

test('quá 4 mục thì phần còn lại nằm trong "Thêm"', () => {
  moMenu(5)
  bam('Thêm')
  const bang = within(screen.getByRole('dialog', { name: 'Thêm' }))
  expect(bang.getAllByRole('link').map((l) => l.textContent)).toEqual(['Chức năng 5', 'Đổi mật khẩu'])
  expect(bang.getByRole('button', { name: 'Đăng xuất' })).toBeInTheDocument()
})

test('đóng "Thêm" bằng Escape thì focus về nút', async () => {
  moMenu(5)
  nutThem().focus()
  bam('Thêm')
  fireEvent.keyDown(screen.getByRole('dialog'), { key: 'Escape' })
  await waitFor(() => expect(nutThem()).toHaveFocus())
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
})

test('chọn trang trong "Thêm" thì chuyển trang, đóng bảng và đánh dấu nút', async () => {
  moMenu(5)
  expect(nutThem()).not.toHaveAttribute('aria-current')
  bam('Thêm')
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('link', { name: 'Chức năng 5' }))
  await waitFor(() => expect(nutThem()).toHaveAttribute('aria-current', 'true'))
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
})

test('đăng xuất được từ "Thêm"', () => {
  const dangXuat = moMenu(5)
  bam('Thêm')
  fireEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Đăng xuất' }))
  expect(dangXuat).toHaveBeenCalledOnce()
})
