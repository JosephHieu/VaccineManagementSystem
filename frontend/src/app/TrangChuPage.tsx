import DauTrang from '@/components/DauTrang'
import { selectNguoiDung } from '@/lib/phienSlice'
import { useAppSelector } from './hooks'

export default function TrangChuPage() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  return (
    <>
      <DauTrang tieuDe={`Xin chào, ${nguoiDung?.hoTen ?? ''}`} />
      <p>Các chức năng dành cho vai trò của bạn đang được xây dựng.</p>
    </>
  )
}
