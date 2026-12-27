import { useFormContext } from 'react-hook-form'
import Input from '@/components/Input'

/** Đặt trong FormProvider của form có hai ô matKhauMoi và nhapLai. */
export default function MatKhauMoiFields() {
  const {
    register,
    formState: { errors },
  } = useFormContext<{ matKhauMoi: string; nhapLai: string }>()
  return (
    <>
      <Input
        nhan="Mật khẩu mới (ít nhất 8 ký tự)"
        type="password"
        autoComplete="new-password"
        required
        loi={errors.matKhauMoi?.message}
        {...register('matKhauMoi')}
      />
      <Input
        nhan="Nhập lại mật khẩu mới"
        type="password"
        autoComplete="new-password"
        required
        loi={errors.nhapLai?.message}
        {...register('nhapLai')}
      />
    </>
  )
}
