import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { lichTiemSchema } from '../schemas'
import type { LichTiem, LichTiemFormValues, LichTiemInput } from '../types'
import CanhBaoForm from './CanhBaoForm'
import ChonNhanVien from './ChonNhanVien'
import DoiTuongFields from './DoiTuongFields'

interface Props {
  nutGui: string
  veTrang: string
  /** Có khi sửa. */
  cu?: LichTiem
  dangGui: boolean
  loi: unknown
  /** Trả về lỗi nếu có, để gắn vào từng ô. */
  onGui: (v: LichTiemInput) => Promise<unknown>
}

function giaTriDau(cu?: LichTiem): LichTiemFormValues {
  return {
    maVacXin: cu?.maVacXin ?? '',
    ngayTiem: cu ? dinhDangNgay(cu.ngayTiem) : '',
    gioBatDau: cu?.gioBatDau ?? '',
    gioKetThuc: cu?.gioKetThuc ?? '',
    soLuongNguoiTiem: cu ? dinhDangSo(cu.soLuongNguoiTiem) : '',
    tuoiToiThieuThang: cu?.tuoiToiThieuThang.toString() ?? '',
    tuoiToiDaThang: cu?.tuoiToiDaThang?.toString() ?? '',
    diaDiem: cu?.diaDiem ?? '',
    maNhanVien: cu?.cacNhanVien.map((n) => n.maNhanVien) ?? [],
    ghiChu: cu?.ghiChu ?? '',
  }
}

/** LT-01: dùng cho cả tạo và sửa. Cảnh báo không chặn lưu (Q37, Q38). */
export default function LichTiemForm({ nutGui, veTrang, cu, dangGui, loi, onGui }: Props) {
  const form = useForm({ resolver: zodResolver(lichTiemSchema), defaultValues: giaTriDau(cu) })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (!loiMoi) return
    const loiApi = thanhLoiApi(loiMoi)
    // Vắc xin này sắp biến khỏi danh sách; bỏ chọn để không gửi lại
    if (loiApi.code === 'VAC_XIN_NGUNG_SU_DUNG') form.setValue('maVacXin', '')
    ganLoiVaoForm(loiApi, form, [
      'maVacXin',
      'ngayTiem',
      'gioBatDau',
      'gioKetThuc',
      'soLuongNguoiTiem',
      'tuoiToiThieuThang',
      'tuoiToiDaThang',
      'diaDiem',
      'maNhanVien',
      'ghiChu',
    ])
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} noValidate>
        <Phieu
          chan={
            <>
              <Button disabled={dangGui}>{nutGui}</Button>
              <Link to={veTrang} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
                {cu ? 'Không sửa nữa' : 'Hủy'}
              </Link>
            </>
          }
        >
          <ThongBaoLoi loi={loi} />
          <DoiTuongFields cu={cu} />
          <div className="grid gap-5 border-t-2 border-dashed border-ke pt-5 md:grid-cols-2">
            <Input
              nhan="Giờ bắt đầu (giờ:phút)"
              required
              autoComplete="off"
              loi={errors.gioBatDau?.message}
              {...register('gioBatDau')}
            />
            <Input
              nhan="Giờ kết thúc (giờ:phút)"
              required
              autoComplete="off"
              loi={errors.gioKetThuc?.message}
              {...register('gioKetThuc')}
            />
          </div>
          <div>
            <Input nhan="Địa điểm" required loi={errors.diaDiem?.message} {...register('diaDiem')} />
            {!!cu?.soDangKy && (
              <p className="mt-1 text-chu-nho text-mo">
                Đổi giờ hoặc địa điểm thì {dinhDangSo(cu.soDangKy)} người đã đăng ký sẽ nhận được email báo thay đổi.
              </p>
            )}
          </div>
          <div>
            <Input
              nhan="Số lượng tối đa (người)"
              inputMode="numeric"
              required
              autoComplete="off"
              loi={errors.soLuongNguoiTiem?.message}
              {...register('soLuongNguoiTiem')}
            />
            {!!cu?.soDangKy && (
              <p className="mt-1 text-chu-nho text-mo">
                Không thấp hơn {dinhDangSo(cu.soDangKy)} người đã đăng ký.
              </p>
            )}
          </div>
          <ChonNhanVien daPhanCong={cu?.cacNhanVien ?? []} loi={errors.maNhanVien?.message} />
          <Input nhan="Ghi chú" loi={errors.ghiChu?.message} {...register('ghiChu')} />
          <CanhBaoForm maLich={cu?.maLichTiem} />
        </Phieu>
      </form>
    </FormProvider>
  )
}
