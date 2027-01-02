import { useId } from 'react'
import { cn } from '@/lib/cn'
import { dinhDangTuoiHienTai } from '@/lib/dinhDang'
import type { HoSoDangKy, LyDoKhongChon } from '../types'

const LY_DO: Record<LyDoKhongChon, string> = {
  CHUA_DU_TUOI: 'Chưa đủ tuổi vào ngày tiêm',
  QUA_TUOI: 'Quá độ tuổi của đợt tiêm',
  DA_DANG_KY: 'Đã đăng ký đợt này',
}

interface Props {
  cacHoSo: HoSoDangKy[]
  daChon?: string
  onChon: (maBenhNhan: string) => void
  loi?: string
}

/** Người không đăng ký được vẫn hiện kèm lý do, để khách không tưởng là mất hồ sơ. */
export default function ChonNguoiTiem({ cacHoSo, daChon, onChon, loi }: Props) {
  const id = useId()
  return (
    <fieldset aria-describedby={loi ? `${id}-loi` : undefined}>
      <legend className="mb-2 text-muc-lon font-tieu-de font-semibold">Ai sẽ tiêm?</legend>
      <div className="grid gap-0.5">
        {cacHoSo.map((h) => (
          <label
            key={h.maBenhNhan}
            className={cn(
              'flex min-h-14.5 items-center gap-3 bg-nen px-4 py-3 wrap-anywhere',
              h.lyDoKhongChon ? 'text-mo' : 'cursor-pointer',
            )}
          >
            <input
              type="radio"
              name={id}
              className="size-5 shrink-0 accent-than"
              value={h.maBenhNhan}
              checked={daChon === h.maBenhNhan}
              disabled={!!h.lyDoKhongChon}
              onChange={() => onChon(h.maBenhNhan)}
            />
            <span className="min-w-0">
              <span className="block text-chu-dam">{h.tenBenhNhan}</span>
              <span className="block tabular-nums">
                {dinhDangTuoiHienTai(h.tuoiThang)} vào ngày tiêm, mã {h.maHienThi}
              </span>
              {h.lyDoKhongChon && <span className="block font-semibold">{LY_DO[h.lyDoKhongChon]}</span>}
            </span>
          </label>
        ))}
      </div>
      {loi && (
        <p id={`${id}-loi`} role="alert" className="mt-1 font-semibold text-do">
          {loi}
        </p>
      )}
    </fieldset>
  )
}
