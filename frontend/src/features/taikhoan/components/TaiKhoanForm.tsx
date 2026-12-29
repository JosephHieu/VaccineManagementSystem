import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { CAC_VAI_TRO, TEN_VAI_TRO } from '@/lib/vaiTro'
import { suaTaiKhoanSchema, taiKhoanSchema } from '../schemas'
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
  const form = useForm({ resolver: zodResolver(cu ? suaTaiKhoanSchema : taiKhoanSchema), defaultValues: giaTriDau(cu) })
  const { errors } = form.formState

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) {
      ganLoiVaoForm(thanhLoiApi(loiMoi), form, [
        'tenDangNhap',
        'hoTen',
        'email',
        'cmnd',
        'noiO',
        'moTa',
        'namSinh',
        'sdt',
        'vaiTro',
      ])
    }
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} className="max-w-xl" noValidate>
        <DauTrang tieuDe={tieuDe} />
        <Phieu
          chan={
            <>
              <Button disabled={dangGui}>{nutGui}</Button>
              <Link to={veDanhSach} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
                Hủy
              </Link>
            </>
          }
        >
          <ThongBaoLoi loi={loi} />
          <ThongTinChungFields khoaTenDangNhap={cu !== undefined} />
          <fieldset aria-describedby={errors.vaiTro ? 'loi-vai-tro' : undefined}>
            <legend className="font-semibold">Quyền *</legend>
            <div className="grid md:grid-cols-2">
              {CAC_VAI_TRO.map((v) => (
                <label key={v} className="flex min-h-11 items-center gap-3">
                  <input type="checkbox" className="size-5 accent-than" value={v} {...form.register('vaiTro')} />
                  {TEN_VAI_TRO[v]}
                </label>
              ))}
            </div>
            {errors.vaiTro && (
              <p id="loi-vai-tro" className="font-semibold text-do">
                {errors.vaiTro.message}
              </p>
            )}
          </fieldset>
          <fieldset className="grid gap-5 border-t-2 border-dashed border-ke pt-5">
            <legend className="float-left font-tieu-de text-muc-lon font-semibold">Dành cho nhân viên</legend>
            <Input nhan="Năm sinh" inputMode="numeric" loi={errors.namSinh?.message} {...form.register('namSinh')} />
            <Input nhan="Số điện thoại" type="tel" loi={errors.sdt?.message} {...form.register('sdt')} />
          </fieldset>
          <Input nhan="Mô tả" loi={errors.moTa?.message} {...form.register('moTa')} />
        </Phieu>
      </form>
    </FormProvider>
  )
}
