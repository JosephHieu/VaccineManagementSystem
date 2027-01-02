import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useVacXinDangDungQuery } from '@/lib/vacXinApi'
import { useNhapLoMutation, useTatCaNhaCungCapQuery } from '../api'
import ThongTinLoFields, { CAC_O_THONG_TIN } from '../components/ThongTinLoFields'
import { nhapLoSchema } from '../schemas'

/** KHO-02 */
export default function NhapLoPage() {
  const vacXin = useVacXinDangDungQuery(undefined, { refetchOnMountOrArgChange: true })
  const ncc = useTatCaNhaCungCapQuery(undefined, { refetchOnMountOrArgChange: true })
  // Chờ danh sách mới nhất rồi mới hiện form; đã hiện thì không gỡ ra nữa, để không mất dữ liệu đang nhập
  const [daHien, setDaHien] = useState(false)
  const sanSang = !vacXin.isFetching && !ncc.isFetching && !!vacXin.data?.length && !!ncc.data?.length
  if (!daHien && sanSang) setDaHien(true)

  const loi = vacXin.error ?? ncc.error
  const thuLai = () => {
    if (vacXin.error) void vacXin.refetch()
    if (ncc.error) void ncc.refetch()
  }
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe="Nhập lô" />
      {daHien ? (
        <NhapLoForm />
      ) : loi ? (
        <ThongBaoLoi loi={loi} thuLai={thuLai} />
      ) : vacXin.isFetching || ncc.isFetching ? (
        <DangTai />
      ) : vacXin.data?.length ? (
        <Phieu>
          <h2 className="text-muc-lon">Chưa có nhà cung cấp nào</h2>
          <p>Mỗi lô phải có nhà cung cấp. Hãy thêm nhà cung cấp trước.</p>
          <Link to="/kho/nha-cung-cap" className={kieuNut({ className: 'justify-self-start' })}>
            Đến trang nhà cung cấp
          </Link>
        </Phieu>
      ) : (
        <Phieu>
          <h2 className="text-muc-lon">Chưa có vắc xin nào đang dùng</h2>
          <p>Bộ phận tài chính hoặc quản trị viên cần thêm vắc xin vào danh mục trước khi nhập lô.</p>
        </Phieu>
      )}
    </div>
  )
}

function NhapLoForm() {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const { data: cacVacXin = [] } = useVacXinDangDungQuery()
  const [nhap, { isLoading, error }] = useNhapLoMutation()
  const form = useForm({
    resolver: zodResolver(nhapLoSchema),
    defaultValues: {
      maVacXin: '',
      maNhaCungCap: '',
      soLo: '',
      soLuong: '',
      hanSuDung: '',
      ngayNhan: '',
      giayPhep: '',
      nuocSanXuat: '',
      giaNhap: '',
    },
  })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (body) => {
    const kq = await nhap(body)
    if (kq.error) {
      const loi = thanhLoiApi(kq.error)
      // Vắc xin này sắp biến khỏi danh sách; bỏ chọn để không gửi lại
      if (loi.code === 'VAC_XIN_NGUNG_SU_DUNG') form.setValue('maVacXin', '')
      ganLoiVaoForm(loi, form, ['maVacXin', 'soLuong', ...CAC_O_THONG_TIN])
      return
    }
    dispatch(baoXong(`Đã nhập lô ${kq.data.soLo}`))
    await chuyenTrang('/kho')
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Phieu
        chan={
          <>
            <Button disabled={isLoading}>Nhập lô</Button>
            <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Hủy
            </Link>
          </>
        }
      >
        <ThongBaoLoi loi={error} />
        <Select nhan="Vắc xin" required loi={errors.maVacXin?.message} {...register('maVacXin')}>
          <option value="">Chọn vắc xin</option>
          {cacVacXin.map((v) => (
            <option key={v.maVacXin} value={v.maVacXin}>
              {[v.tenVacXin, v.hamLuong, v.maHienThi].filter(Boolean).join(' · ')}
            </option>
          ))}
        </Select>
        <Input
          nhan="Số lượng (liều)"
          inputMode="numeric"
          required
          autoComplete="off"
          loi={errors.soLuong?.message}
          {...register('soLuong')}
        />
        <ThongTinLoFields register={register} errors={errors} />
      </Phieu>
    </form>
  )
}
