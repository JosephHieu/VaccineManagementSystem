import { useWatch } from 'react-hook-form'
import { docGio, docNgay } from '@/lib/dinhDang'
import { soNguoiSchema } from '../schemas'
import type { LichTiemFormValues } from '../types'
import PhieuCanhBao from './PhieuCanhBao'

/** Cảnh báo theo những ô đã nhập đúng; ô chưa nhập hay nhập sai thì bỏ qua. */
export default function CanhBaoForm({ maLich }: { maLich?: string }) {
  const [maVacXin, ngay, batDau, ketThuc, soLuong, maNhanVien] = useWatch<
    LichTiemFormValues,
    ['maVacXin', 'ngayTiem', 'gioBatDau', 'gioKetThuc', 'soLuongNguoiTiem', 'maNhanVien']
  >({ name: ['maVacXin', 'ngayTiem', 'gioBatDau', 'gioKetThuc', 'soLuongNguoiTiem', 'maNhanVien'] })
  const gioBatDau = docGio(batDau.trim()) ?? undefined
  const gioKetThuc = docGio(ketThuc.trim()) ?? undefined
  const coGio = !!gioBatDau && !!gioKetThuc && gioBatDau < gioKetThuc
  return (
    <PhieuCanhBao
      hoi={{
        maVacXin: maVacXin || undefined,
        ngayTiem: docNgay(ngay.trim()) ?? undefined,
        gioBatDau: coGio ? gioBatDau : undefined,
        gioKetThuc: coGio ? gioKetThuc : undefined,
        maNhanVien: coGio ? [...maNhanVien].sort() : [],
        truLich: maLich,
      }}
      soLuong={soNguoiSchema.safeParse(soLuong).data ?? null}
    />
  )
}
