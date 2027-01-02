import { useState, type ReactNode } from 'react'
import DangTai from '@/components/DangTai'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useVacXinDangDungQuery } from '@/lib/vacXinApi'
import { useTatCaNhanVienYTeQuery } from '../api'

/**
 * Chờ danh sách vắc xin và nhân viên mới nhất rồi mới hiện form.
 * Đã hiện thì không gỡ ra nữa, để không mất dữ liệu đang nhập.
 * @param dangSua đợt đã có vắc xin, nên vẫn sửa được khi danh mục trống
 */
export default function ChuanBiForm({ dangSua = false, children }: { dangSua?: boolean; children: ReactNode }) {
  const vacXin = useVacXinDangDungQuery(undefined, { refetchOnMountOrArgChange: true })
  const nhanVien = useTatCaNhanVienYTeQuery(undefined, { refetchOnMountOrArgChange: true })
  const [daHien, setDaHien] = useState(false)
  const dangTai = vacXin.isFetching || nhanVien.isFetching
  const loi = vacXin.error ?? nhanVien.error
  const duVacXin = dangSua || !!vacXin.data?.length
  if (!daHien && !dangTai && !loi && duVacXin && nhanVien.data?.length) setDaHien(true)

  if (daHien) return children
  if (dangTai) return <DangTai />
  if (loi) {
    return (
      <ThongBaoLoi
        loi={loi}
        thuLai={() => {
          if (vacXin.error) void vacXin.refetch()
          if (nhanVien.error) void nhanVien.refetch()
        }}
      />
    )
  }
  return duVacXin ? (
    <Phieu>
      <h2 className="text-muc-lon">Chưa có nhân viên y tế nào</h2>
      <p>Mỗi đợt tiêm cần ít nhất một nhân viên. Hãy tạo tài khoản có quyền nhân viên y tế trước.</p>
    </Phieu>
  ) : (
    <Phieu>
      <h2 className="text-muc-lon">Chưa có vắc xin nào đang dùng</h2>
      <p>Hãy thêm vắc xin vào danh mục trước khi tạo đợt tiêm.</p>
    </Phieu>
  )
}
