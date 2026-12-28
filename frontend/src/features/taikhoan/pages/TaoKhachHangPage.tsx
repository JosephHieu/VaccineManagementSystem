import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { useTaoKhachHangMutation } from '../api'
import DaTaoTaiKhoan from '../components/DaTaoTaiKhoan'
import ThongTinChungFields from '../components/ThongTinChungFields'
import { khachHangSchema } from '../schemas'

const DANH_SACH = '/ho-tro/khach-hang'

/** TK-04 */
export default function TaoKhachHangPage() {
  const [tao, { data, isLoading, error }] = useTaoKhachHangMutation()
  const form = useForm({
    resolver: zodResolver(khachHangSchema),
    defaultValues: { tenDangNhap: '', hoTen: '', email: '', cmnd: '', noiO: '' },
  })
  if (data) return <DaTaoTaiKhoan ketQua={data} veDanhSach={DANH_SACH} />

  const khiGui = form.handleSubmit(async (v) => {
    const kq = await tao(v)
    if (kq.error) ganLoiVaoForm(thanhLoiApi(kq.error), form, ['tenDangNhap', 'hoTen', 'email', 'cmnd', 'noiO'])
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} className="max-w-xl" noValidate>
        <DauTrang tieuDe="Tạo tài khoản khách hàng" />
        <Phieu
          chan={
            <>
              <Button disabled={isLoading}>Tạo tài khoản</Button>
              <Link to={DANH_SACH} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
                Hủy
              </Link>
            </>
          }
        >
          <ThongBaoLoi loi={error} />
          <ThongTinChungFields />
        </Phieu>
      </form>
    </FormProvider>
  )
}
