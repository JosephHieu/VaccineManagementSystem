import { useId } from 'react'
import type { FieldErrors, UseFormRegister } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import Input from '@/components/Input'
import Select from '@/components/Select'
import { useTatCaNhaCungCapQuery, useTatCaNuocSanXuatQuery } from '../api'

/** Các ô chung của form nhập và form sửa lô, giá trị trước khi Zod chuyển đổi. */
export interface ThongTinLoValues {
  maNhaCungCap: string
  soLo: string
  hanSuDung: string
  ngayNhan: string
  giayPhep: string
  nuocSanXuat: string
  giaNhap: string
}

export const CAC_O_THONG_TIN = [
  'maNhaCungCap',
  'soLo',
  'hanSuDung',
  'ngayNhan',
  'giayPhep',
  'nuocSanXuat',
  'giaNhap',
] as const

interface Props {
  register: UseFormRegister<ThongTinLoValues>
  errors: FieldErrors<ThongTinLoValues>
}

export default function ThongTinLoFields({ register, errors }: Props) {
  const idNuoc = useId()
  const { data: cacNcc = [], refetch, isFetching } = useTatCaNhaCungCapQuery()
  // Chỉ để gợi ý; không tải được thì vẫn gõ tay được
  const { data: cacNuoc = [] } = useTatCaNuocSanXuatQuery()
  return (
    <>
      <div>
        <Select nhan="Nhà cung cấp" required loi={errors.maNhaCungCap?.message} {...register('maNhaCungCap')}>
          <option value="">Chọn nhà cung cấp</option>
          {cacNcc.map((n) => (
            <option key={n.maNhaCungCap} value={n.maNhaCungCap}>
              {n.tenNhaCungCap}
            </option>
          ))}
        </Select>
        {/* Mở tab mới, vì rời trang này là mất dữ liệu đang nhập */}
        <div className="mt-1 flex flex-wrap gap-x-5">
          <Link to="/kho/nha-cung-cap" target="_blank" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
            Thêm nhà cung cấp (tab mới)
          </Link>
          <Button type="button" kieu="dong" co="dong" disabled={isFetching} onClick={() => void refetch()}>
            Tải lại danh sách
          </Button>
        </div>
      </div>
      <Input nhan="Số lô" required autoComplete="off" loi={errors.soLo?.message} {...register('soLo')} />
      <div className="grid gap-5 md:grid-cols-2">
        <Input
          nhan="Ngày nhận"
          placeholder="ngày/tháng/năm"
          inputMode="numeric"
          required
          autoComplete="off"
          loi={errors.ngayNhan?.message}
          {...register('ngayNhan')}
        />
        <Input
          nhan="Hạn sử dụng"
          placeholder="ngày/tháng/năm"
          inputMode="numeric"
          required
          autoComplete="off"
          loi={errors.hanSuDung?.message}
          {...register('hanSuDung')}
        />
      </div>
      <Input nhan="Số giấy phép" required autoComplete="off" loi={errors.giayPhep?.message} {...register('giayPhep')} />
      <div>
        <Input
          nhan="Nước sản xuất"
          required
          list={idNuoc}
          autoComplete="off"
          loi={errors.nuocSanXuat?.message}
          {...register('nuocSanXuat')}
        />
        <datalist id={idNuoc}>
          {cacNuoc.map((n) => (
            <option key={n} value={n} />
          ))}
        </datalist>
      </div>
      <Input
        nhan="Giá nhập một liều (đồng, 0 là được cấp)"
        inputMode="numeric"
        required
        loi={errors.giaNhap?.message}
        {...register('giaNhap')}
      />
    </>
  )
}
