import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link, Navigate } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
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

  if (nguoiDung)
    return <Navigate to={nguoiDung.phaiDoiMatKhau ? '/doi-mat-khau' : trangDau(nguoiDung.vaiTro)} replace />

  const khiGui = handleSubmit(async (v) => {
    await dangNhap(v)
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Phieu
        chan={
          <Link to="/quen-mat-khau" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
            Quên mật khẩu?
          </Link>
        }
      >
        <h2 className="text-trang text-than">Đăng nhập</h2>
        <ThongBaoLoi loi={error} />
        <Input
          nhan="Tên đăng nhập"
          autoComplete="username"
          autoCapitalize="none"
          spellCheck={false}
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
        <Button co="lon" disabled={isLoading}>
          Đăng nhập
        </Button>
      </Phieu>
    </form>
  )
}
