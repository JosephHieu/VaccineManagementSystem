import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { TEN_GIOI_TINH } from '../gioiTinh'
import { lienHeSchema } from '../schemas'
import type { HoSo, LienHeInput } from '../types'

interface Props {
  cu: HoSo
  dangGui: boolean
  loi: unknown
  /** Trả về lỗi nếu có, để gắn vào từng ô. */
  onGui: (v: LienHeInput) => Promise<unknown>
}

/** Q29: khách chỉ sửa thông tin liên hệ. Tắt tự điền, để trình duyệt không nhớ thông tin bệnh nhân. */
export default function LienHeForm({ cu, dangGui, loi, onGui }: Props) {
  const form = useForm({
    resolver: zodResolver(lienHeSchema),
    defaultValues: { nguoiGiamHo: cu.nguoiGiamHo ?? '', diaChi: cu.diaChi, sdt: cu.sdt },
  })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) ganLoiVaoForm(thanhLoiApi(loiMoi), form, ['nguoiGiamHo', 'diaChi', 'sdt'])
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} className="max-w-180" noValidate autoComplete="off">
      <DauTrang tieuDe="Sửa thông tin liên hệ" />
      <Phieu
        chan={
          <>
            <Button co="lon" disabled={dangGui}>
              Lưu
            </Button>
            <Link to={`/ho-so/${cu.maBenhNhan}`} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Hủy
            </Link>
          </>
        }
      >
        <div className="wrap-anywhere">
          <p className="text-chu-dam">{cu.tenBenhNhan}</p>
          <p className="tabular-nums">
            {TEN_GIOI_TINH[cu.gioiTinh]}, sinh ngày {dinhDangNgay(cu.ngaySinh)}
          </p>
          <p className="mt-2 text-chu-nho text-mo">
            Nếu họ tên, ngày sinh hoặc giới tính chưa đúng, hãy liên hệ trung tâm để sửa.
          </p>
        </div>
        <ThongBaoLoi loi={loi} />
        <Input nhan="Điện thoại" type="tel" required loi={errors.sdt?.message} {...register('sdt')} />
        <Input nhan="Địa chỉ" required loi={errors.diaChi?.message} {...register('diaChi')} />
        <Input
          nhan="Người giám hộ (bắt buộc khi dưới 18 tuổi)"
          loi={errors.nguoiGiamHo?.message}
          {...register('nguoiGiamHo')}
        />
      </Phieu>
    </form>
  )
}
