import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link, Navigate } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { selectNguoiDung } from '@/lib/phienSlice'
import { trangDau } from '@/lib/vaiTro'
import { useDangNhapMutation } from '../api'
import { dangNhapSchema } from '../schemas'

/** TK-01 */
export default function DangNhapPage() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  const [dangNhap, { isLoading, error }] = useDangNhapMutation()
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ resolver: zodResolver(dangNhapSchema), defaultValues: { tenDangNhap: '', matKhau: '' } })

  if (nguoiDung) return <Navigate to={nguoiDung.phaiDoiMatKhau ? '/doi-mat-khau' : trangDau(nguoiDung.vaiTro)} replace />

  const khiGui = handleSubmit(async (v) => {
    await dangNhap(v)
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <h2>Đăng nhập</h2>
      <ThongBaoLoi loi={error} />
      <Input
        nhan="Tên đăng nhập"
        autoComplete="username"
        required
        loi={errors.tenDangNhap?.message}
        {...register('tenDangNhap')}
      />
      <Input
        nhan="Mật khẩu"
        type="password"
        autoComplete="current-password"
        required
        loi={errors.matKhau?.message}
        {...register('matKhau')}
      />
      <button disabled={isLoading}>Đăng nhập</button>
      <Link to="/quen-mat-khau">Quên mật khẩu?</Link>
    </form>
  )
}
