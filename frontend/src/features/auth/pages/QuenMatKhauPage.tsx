import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useQuenMatKhauMutation } from '../api'
import { quenMatKhauSchema } from '../schemas'

/** TK-02 */
export default function QuenMatKhauPage() {
  const [yeuCau, { isLoading, isSuccess, error }] = useQuenMatKhauMutation()
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ resolver: zodResolver(quenMatKhauSchema), defaultValues: { email: '' } })

  if (isSuccess) {
    return (
      <>
        <h2>Kiểm tra email</h2>
        <p>Nếu email này thuộc một tài khoản đang hoạt động, bạn sẽ nhận được liên kết đặt lại mật khẩu.</p>
        <Link to="/dang-nhap">Về trang đăng nhập</Link>
      </>
    )
  }

  const khiGui = handleSubmit(async (v) => {
    await yeuCau(v)
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <h2>Quên mật khẩu</h2>
      <ThongBaoLoi loi={error} />
      <Input
        nhan="Email của tài khoản"
        type="email"
        autoComplete="email"
        required
        loi={errors.email?.message}
        {...register('email')}
      />
      <button disabled={isLoading}>Gửi liên kết</button>
      <Link to="/dang-nhap">Về trang đăng nhập</Link>
    </form>
  )
}
