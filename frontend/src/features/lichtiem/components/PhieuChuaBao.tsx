import { TriangleAlert } from 'lucide-react'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangSo } from '@/lib/dinhDang'
import { lichTiemApi, useTinhHinhEmailQuery } from '../api'
import type { TinhHinhEmail } from '../types'

const NHIP_HOI = 3000

/** Người mà email gần nhất không gửi được, để nhân viên gọi điện (Q43). Không tải được thì phải báo, không im lặng. */
export default function PhieuChuaBao({ maLich }: { maLich: string }) {
  // Email được gửi sau khi hủy hay sửa xong, nên còn email đang gửi thì phải hỏi lại cho đến khi có kết quả
  const { data: daCo } = lichTiemApi.endpoints.tinhHinhEmail.useQueryState(maLich)
  const { currentData, error, refetch } = useTinhHinhEmailQuery(maLich, {
    refetchOnMountOrArgChange: true,
    pollingInterval: daCo?.soDangGui ? NHIP_HOI : 0,
  })
  if (error) return <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
  if (!currentData) return null
  const { soDangGui, chuaBao } = currentData
  return (
    <>
      {soDangGui > 0 && (
        <p role="status">Đang gửi email cho {dinhDangSo(soDangGui)} người. Trang tự cập nhật khi có kết quả.</p>
      )}
      {chuaBao.totalItems > 0 && <DanhSachCanGoi chuaBao={chuaBao} />}
    </>
  )
}

function DanhSachCanGoi({ chuaBao }: Pick<TinhHinhEmail, 'chuaBao'>) {
  return (
    <section className="max-w-xl bg-lien-vang p-5">
      <h2 className="flex items-center gap-2 text-muc-lon">
        <TriangleAlert aria-hidden="true" className="size-5 shrink-0" strokeWidth={3} />
        Chưa báo được qua email
      </h2>
      <p className="mt-1">
        Email gần nhất gửi cho {dinhDangSo(chuaBao.totalItems)} người không thành công. Hãy gọi điện cho họ.
      </p>
      <ul className="tabular-nums">
        {chuaBao.items.map((n) => (
          <li
            key={n.maChiTietDkTiem}
            className="border-b-2 border-dashed border-muc/40 py-3 wrap-anywhere last:border-b-0 last:pb-0"
          >
            <span className="text-chu-dam">{n.tenBenhNhan}</span>, {n.sdt}
          </li>
        ))}
      </ul>
    </section>
  )
}
