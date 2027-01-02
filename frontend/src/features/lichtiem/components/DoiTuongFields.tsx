import { useFormContext, useWatch } from 'react-hook-form'
import Input from '@/components/Input'
import Select from '@/components/Select'
import { dinhDangNgay, dinhDangTuoi } from '@/lib/dinhDang'
import { useVacXinDangDungQuery } from '@/lib/vacXinApi'
import type { LichTiem, LichTiemFormValues } from '../types'

/** Vắc xin, ngày và độ tuổi: phần không đổi được khi đã có người đăng ký (Q35). */
export default function DoiTuongFields({ cu }: { cu?: LichTiem }) {
  return cu && cu.soDangKy > 0 ? <DaKhoa lich={cu} /> : <CacO cu={cu} />
}

function DaKhoa({ lich: l }: { lich: LichTiem }) {
  return (
    <section className="grid gap-2 wrap-anywhere">
      <dl className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-2">
        <dt className="text-mo">Vắc xin</dt>
        <dd>{l.tenVacXin}</dd>
        <dt className="text-mo">Ngày tiêm</dt>
        <dd className="tabular-nums">{dinhDangNgay(l.ngayTiem)}</dd>
        <dt className="text-mo">Độ tuổi</dt>
        <dd>{dinhDangTuoi(l.tuoiToiThieuThang, l.tuoiToiDaThang)}</dd>
      </dl>
      <p className="text-chu-nho text-mo">
        Đã có người đăng ký nên không đổi được ba mục này. Nếu cần đổi, hãy hủy đợt này rồi tạo đợt mới.
      </p>
    </section>
  )
}

function CacO({ cu }: { cu?: LichTiem }) {
  const {
    register,
    setValue,
    clearErrors,
    formState: { errors },
  } = useFormContext<LichTiemFormValues>()
  const { data: cacVacXin = [] } = useVacXinDangDungQuery()
  const maVacXin = useWatch<LichTiemFormValues, 'maVacXin'>({ name: 'maVacXin' })
  const dangChon = cacVacXin.find((v) => v.maVacXin === maVacXin)
  const cuNgungDung = cu && !cacVacXin.some((v) => v.maVacXin === cu.maVacXin)

  // Độ tuổi của vắc xin trước không còn đúng, nên luôn điền lại (Q34)
  const dienTuoi = (ma: string) => {
    const v = cacVacXin.find((x) => x.maVacXin === ma)
    if (!v) return
    setValue('tuoiToiThieuThang', String(v.tuoiToiThieuThang))
    setValue('tuoiToiDaThang', v.tuoiToiDaThang?.toString() ?? '')
    clearErrors(['tuoiToiThieuThang', 'tuoiToiDaThang'])
  }
  return (
    <>
      <Select
        nhan="Vắc xin"
        required
        loi={errors.maVacXin?.message}
        {...register('maVacXin', { onChange: (e: { target: { value: string } }) => dienTuoi(e.target.value) })}
      >
        <option value="">Chọn vắc xin</option>
        {cuNgungDung && <option value={cu.maVacXin}>{cu.tenVacXin} (ngừng sử dụng)</option>}
        {cacVacXin.map((v) => (
          <option key={v.maVacXin} value={v.maVacXin}>
            {[v.tenVacXin, v.hamLuong, v.maHienThi].filter(Boolean).join(' · ')}
          </option>
        ))}
      </Select>
      <Input
        nhan="Ngày tiêm (ngày/tháng/năm)"
        inputMode="numeric"
        required
        autoComplete="off"
        loi={errors.ngayTiem?.message}
        {...register('ngayTiem')}
      />
      <fieldset className="grid gap-5 border-t-2 border-dashed border-ke pt-5 md:grid-cols-2">
        <legend className="float-left font-tieu-de text-muc-lon font-semibold md:col-span-2">Độ tuổi được tiêm</legend>
        <p className="text-chu-nho text-mo md:col-span-2">
          {dangChon &&
            `Vắc xin này dùng cho: ${dinhDangTuoi(dangChon.tuoiToiThieuThang, dangChon.tuoiToiDaThang).toLowerCase()}. `}
          Có thể thu hẹp cho đợt này, không được vượt ra ngoài độ tuổi của vắc xin. Bỏ trống tuổi tối đa nếu không giới
          hạn.
        </p>
        <Input
          nhan="Tối thiểu (tháng)"
          inputMode="numeric"
          required
          autoComplete="off"
          loi={errors.tuoiToiThieuThang?.message}
          {...register('tuoiToiThieuThang')}
        />
        <Input
          nhan="Tối đa (tháng)"
          inputMode="numeric"
          autoComplete="off"
          loi={errors.tuoiToiDaThang?.message}
          {...register('tuoiToiDaThang')}
        />
      </fieldset>
    </>
  )
}
