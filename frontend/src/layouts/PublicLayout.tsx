import { Outlet } from 'react-router-dom'
import TrangThaiKetNoi from '@/components/TrangThaiKetNoi'

export default function PublicLayout() {
  return (
    <main className="hep">
      <h1>Quản lý tiêm chủng vắc xin</h1>
      <Outlet />
      <TrangThaiKetNoi />
    </main>
  )
}
