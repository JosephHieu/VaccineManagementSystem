import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { CAC_VAI_TRO, TEN_VAI_TRO } from '@/lib/vaiTro'
import { taiKhoanSchema } from '../schemas'
import type { TaiKhoanChiTiet, TaiKhoanFormValues, TaiKhoanInput } from '../types'
import ThongTinChungFields from './ThongTinChungFields'

interface Props {
  tieuDe: string
  nutGui: string
  veDanhSach: string
  /** Có khi sửa. */
  cu?: TaiKhoanChiTiet
  dangGui: boolean
  loi: unknown
  /** Trả về lỗi nếu có, để gắn vào từng ô. */
  onGui: (v: TaiKhoanInput) => Promise<unknown>
}

function giaTriDau(cu?: TaiKhoanChiTiet): TaiKhoanFormValues {
  return {
    tenDangNhap: cu?.tenDangNhap ?? '',
    hoTen: cu?.hoTen ?? '',
    email: cu?.email ?? '',
    cmnd: cu?.cmnd ?? '',
    noiO: cu?.noiO ?? '',
    moTa: cu?.moTa ?? '',
    namSinh: cu?.namSinh?.toString() ?? '',
    sdt: cu?.sdt ?? '',
    vaiTro: cu?.vaiTro ?? [],
  }
}

/** TK-03: dùng cho cả tạo mới và sửa. */
export default function TaiKhoanForm({ tieuDe, nutGui, veDanhSach, cu, dangGui, loi, onGui }: Props) {
  const form = useForm({ resolver: zodResolver(taiKhoanSchema), defaultValues: giaTriDau(cu) })
  const { errors } = form.formState

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) {
      ganLoiVaoForm(thanhLoiApi(loiMoi), form, [
        'tenDangNhap', 'hoTen', 'email', 'cmnd', 'noiO', 'moTa', 'namSinh', 'sdt', 'vaiTro',
      ])
    }
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} className="hep" noValidate>
        <h1>{tieuDe}</h1>
        <ThongBaoLoi loi={loi} />
        <ThongTinChungFields khoaTenDangNhap={cu !== undefined} />
        <fieldset aria-describedby={errors.vaiTro ? 'loi-vai-tro' : undefined}>
          <legend>Quyền *</legend>
          {CAC_VAI_TRO.map((v) => (
            <label key={v}>
              <input type="checkbox" value={v} {...form.register('vaiTro')} />
              {TEN_VAI_TRO[v]}
            </label>
          ))}
          {errors.vaiTro && (
            <p id="loi-vai-tro" className="loi">
              {errors.vaiTro.message}
            </p>
          )}
        </fieldset>
        <fieldset>
          <legend>Dành cho nhân viên</legend>
          <Input nhan="Năm sinh" inputMode="numeric" loi={errors.namSinh?.message} {...form.register('namSinh')} />
          <Input nhan="Số điện thoại" type="tel" loi={errors.sdt?.message} {...form.register('sdt')} />
        </fieldset>
        <Input nhan="Mô tả" loi={errors.moTa?.message} {...form.register('moTa')} />
        <button disabled={dangGui}>{nutGui}</button>
        <Link to={veDanhSach}>Hủy</Link>
      </form>
    </FormProvider>
  )
}
