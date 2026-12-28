import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { Link, useLocation } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import Phieu from '@/components/Phieu'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { xoaPhien } from '@/lib/phienSlice'
import { useDatLaiMatKhauMutation } from '../api'
import MatKhauMoiFields from '../components/MatKhauMoiFields'
import { datLaiMatKhauSchema } from '../schemas'

/** TK-02 */
export default function DatLaiMatKhauPage() {
  const token = new URLSearchParams(useLocation().hash.slice(1)).get('token')
  const dispatch = useAppDispatch()
  const [datLai, { isLoading, isSuccess, error }] = useDatLaiMatKhauMutation()
  const form = useForm({
    resolver: zodResolver(datLaiMatKhauSchema),
    defaultValues: { matKhauMoi: '', nhapLai: '' },
  })

  if (isSuccess) {
    return (
      <Phieu>
        <h2 className="text-trang text-than">Đã đặt lại mật khẩu</h2>
        <Link to="/dang-nhap" className={kieuNut({ co: 'lon' })}>
          Đăng nhập bằng mật khẩu mới
        </Link>
      </Phieu>
    )
  }
  if (!token) {
    return (
      <Phieu>
        <h2 className="text-trang text-than">Đặt lại mật khẩu</h2>
        <KhoiLoi>Liên kết không đầy đủ. Hãy mở lại liên kết trong email.</KhoiLoi>
        <Link to="/quen-mat-khau" className={kieuNut({ co: 'lon' })}>
          Yêu cầu liên kết mới
        </Link>
      </Phieu>
    )
  }

  const khiGui = form.handleSubmit(async ({ matKhauMoi }) => {
    const kq = await datLai({ token, matKhauMoi })
    if (kq.error) ganLoiVaoForm(thanhLoiApi(kq.error), form, ['matKhauMoi'])
    // Nếu trình duyệt đang đăng nhập tài khoản này thì phiên đó vừa bị kết thúc
    else dispatch(xoaPhien())
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} noValidate>
        <Phieu
          chan={
            <Link to="/quen-mat-khau" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Yêu cầu liên kết mới
            </Link>
          }
        >
          <h2 className="text-trang text-than">Đặt lại mật khẩu</h2>
          <ThongBaoLoi loi={error} />
          <MatKhauMoiFields />
          <Button co="lon" disabled={isLoading}>
            Đặt lại mật khẩu
          </Button>
        </Phieu>
      </form>
    </FormProvider>
  )
}
