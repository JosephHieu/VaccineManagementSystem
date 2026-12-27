import { selectNguoiDung } from '@/lib/phienSlice'
import { useAppSelector } from './hooks'

export default function TrangChuPage() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  return (
    <>
      <h1>Xin chào, {nguoiDung?.hoTen}</h1>
      <p>Các chức năng dành cho vai trò của bạn đang được xây dựng.</p>
    </>
  )
}
