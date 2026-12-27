import { useFormContext } from 'react-hook-form'
import Input from '@/components/Input'
import type { KhachHangInput } from '../types'

/** Các ô có ở cả tài khoản nhân viên và khách hàng. Đặt trong FormProvider. */
export default function ThongTinChungFields({ khoaTenDangNhap = false }: { khoaTenDangNhap?: boolean }) {
  const {
    register,
    formState: { errors },
  } = useFormContext<KhachHangInput>()
  return (
    <>
      <Input
        nhan="Tên đăng nhập"
        autoComplete="off"
        required
        readOnly={khoaTenDangNhap}
        loi={errors.tenDangNhap?.message}
        {...register('tenDangNhap')}
      />
      <Input nhan="Họ tên" required loi={errors.hoTen?.message} {...register('hoTen')} />
      <Input nhan="Email" type="email" required loi={errors.email?.message} {...register('email')} />
      <Input nhan="Số CMND/CCCD" inputMode="numeric" loi={errors.cmnd?.message} {...register('cmnd')} />
      <Input nhan="Nơi ở" loi={errors.noiO?.message} {...register('noiO')} />
    </>
  )
}
