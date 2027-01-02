import { zodResolver } from '@hookform/resolvers/zod'
import type { ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { CAC_GIOI_TINH, TEN_GIOI_TINH } from '../gioiTinh'
import { benhNhanSchema } from '../schemas'
import type { BenhNhanChiTiet, BenhNhanFormValues, BenhNhanInput } from '../types'

interface Props {
  tieuDe: string
  nutGui: string
  /** Có khi sửa. */
  cu?: BenhNhanChiTiet
  dangGui: boolean
  loi: unknown
  /** Trang quay về khi bấm Hủy. */
  veTrang: string
  /** Trả về lỗi nếu có, để gắn vào từng ô. */
  onGui: (v: BenhNhanInput) => Promise<unknown>
  /** Khu khách hàng: cột rộng hơn, nút chính rộng hết cột. */
  khuKhach?: boolean
  /** Phần riêng của trang, nằm cuối form. */
  children?: ReactNode
}

function giaTriDau(cu?: BenhNhanChiTiet): BenhNhanFormValues {
  return {
    tenBenhNhan: cu?.tenBenhNhan ?? '',
    ngaySinh: cu ? dinhDangNgay(cu.ngaySinh) : '',
    gioiTinh: cu?.gioiTinh ?? '',
    nguoiGiamHo: cu?.nguoiGiamHo ?? '',
    diaChi: cu?.diaChi ?? '',
    sdt: cu?.sdt ?? '',
  }
}

/** YT-02, KH-03: dùng cho cả tạo và sửa. Tắt tự điền, để trình duyệt không nhớ thông tin bệnh nhân. */
export default function BenhNhanForm({
  tieuDe,
  nutGui,
  cu,
  dangGui,
  loi,
  veTrang,
  onGui,
  khuKhach = false,
  children,
}: Props) {
  const form = useForm({ resolver: zodResolver(benhNhanSchema), defaultValues: giaTriDau(cu) })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) {
      ganLoiVaoForm(thanhLoiApi(loiMoi), form, ['tenBenhNhan', 'ngaySinh', 'gioiTinh', 'nguoiGiamHo', 'diaChi', 'sdt'])
    }
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} className={khuKhach ? 'max-w-180' : 'max-w-xl'} noValidate autoComplete="off">
      <DauTrang tieuDe={tieuDe} tomTat={cu && `Mã ${cu.maHienThi}`} />
      <Phieu
        chan={
          <>
            <Button co={khuKhach ? 'lon' : 'thuong'} disabled={dangGui}>
              {nutGui}
            </Button>
            <Link to={veTrang} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Hủy
            </Link>
          </>
        }
      >
        <ThongBaoLoi loi={loi} />
        <Input nhan="Họ và tên" required loi={errors.tenBenhNhan?.message} {...register('tenBenhNhan')} />
        <div className="grid gap-5 md:grid-cols-2">
          <Input
            nhan="Ngày sinh (ngày/tháng/năm)"
            required
            loi={errors.ngaySinh?.message}
            {...register('ngaySinh')}
          />
          <Select nhan="Giới tính" required loi={errors.gioiTinh?.message} {...register('gioiTinh')}>
            <option value="">Chọn giới tính</option>
            {CAC_GIOI_TINH.map((g) => (
              <option key={g} value={g}>
                {TEN_GIOI_TINH[g]}
              </option>
            ))}
          </Select>
        </div>
        <Input
          nhan="Người giám hộ (bắt buộc khi dưới 18 tuổi)"
          loi={errors.nguoiGiamHo?.message}
          {...register('nguoiGiamHo')}
        />
        <Input nhan="Điện thoại" type="tel" required loi={errors.sdt?.message} {...register('sdt')} />
        <Input nhan="Địa chỉ" required loi={errors.diaChi?.message} {...register('diaChi')} />
        {children}
      </Phieu>
    </form>
  )
}
