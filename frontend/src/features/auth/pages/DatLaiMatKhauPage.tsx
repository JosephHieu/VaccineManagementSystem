import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { FormProvider, useForm } from 'react-hook-form'
import { Link, useLocation } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import Phieu from '@/components/Phieu'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { ketThucPhien } from '@/lib/baseApi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { useDatLaiMatKhauMutation } from '../api'
import MatKhauMoiFields from '../components/MatKhauMoiFields'
import { datLaiMatKhauSchema } from '../schemas'

/** TK-02 */
export default function DatLaiMatKhauPage() {
  const token = new URLSearchParams(useLocation().hash.slice(1)).get('token')
  const dispatch = useAppDispatch()
  const [datLai, { isLoading, error }] = useDatLaiMatKhauMutation()
  // Giữ riêng, vì kết thúc phiên sẽ xóa luôn trạng thái của mutation
  const [daXong, setDaXong] = useState(false)
  const form = useForm({
    resolver: zodResolver(datLaiMatKhauSchema),
    defaultValues: { matKhauMoi: '', nhapLai: '' },
  })

  if (daXong) {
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
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['matKhauMoi'])
      return
    }
    setDaXong(true)
    // Backend đã hủy phiên và cookie của trình duyệt này; ở đây chỉ còn dữ liệu trong bộ nhớ
    ketThucPhien(dispatch)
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
