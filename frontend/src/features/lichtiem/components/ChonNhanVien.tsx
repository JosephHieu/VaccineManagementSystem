import { useState } from 'react'
import { useFormContext } from 'react-hook-form'
import { useTatCaNhanVienYTeQuery } from '../api'
import type { LichTiemFormValues, NhanVienThamGia } from '../types'

interface Props {
  /** Người đang được phân công khi mở form sửa. */
  daPhanCong: NhanVienThamGia[]
  loi?: string
}

/**
 * Người đã từng hiện thì giữ lại dù vừa bị khóa, kèm lời nhắc; ẩn đi thì mã vẫn nằm trong form mà không bỏ chọn được.
 */
export default function ChonNhanVien({ daPhanCong, loi }: Props) {
  const { register } = useFormContext<LichTiemFormValues>()
  const { data = [] } = useTatCaNhanVienYTeQuery()
  const [lucMo] = useState(data)
  const dangHoatDong = new Map(data.map((n) => [n.maNhanVien, n]))
  const khongCon = new Map(
    [...daPhanCong, ...lucMo].filter((n) => !dangHoatDong.has(n.maNhanVien)).map((n) => [n.maNhanVien, n]),
  )
  return (
    <fieldset aria-describedby={loi ? 'loi-nhan-vien' : undefined}>
      <legend className="font-semibold">Nhân viên y tế tham gia *</legend>
      <div className="grid gap-x-5 md:grid-cols-2">
        {[...khongCon.values(), ...data].map((n) => (
          <label key={n.maNhanVien} className="flex min-h-11 items-center gap-3 py-1">
            <input
              type="checkbox"
              className="size-5 shrink-0 accent-than"
              value={n.maNhanVien}
              {...register('maNhanVien')}
            />
            <span className="min-w-0 wrap-anywhere">
              {n.tenNhanVien}
              {'tenDangNhap' in n && <span className="text-chu-nho text-mo"> ({n.tenDangNhap})</span>}
              {khongCon.has(n.maNhanVien) && (
                <span className="block text-chu-nho">Không còn hoạt động, hãy bỏ chọn</span>
              )}
            </span>
          </label>
        ))}
      </div>
      {loi && (
        <p id="loi-nhan-vien" className="font-semibold text-do">
          {loi}
        </p>
      )}
    </fieldset>
  )
}
