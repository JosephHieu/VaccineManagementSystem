import { useEffect, useState } from 'react'
import { kiemTraKetNoi, type KetQuaKetNoi } from './ketNoi'

type TrangThai = 'dang-kiem-tra' | KetQuaKetNoi

const KIEM_TRA_LAI_SAU_MS = 5000

const NHAN: Record<TrangThai, string> = {
  'dang-kiem-tra': 'Đang kiểm tra kết nối…',
  'da-ket-noi': 'Đã kết nối máy chủ và cơ sở dữ liệu',
  'mat-ket-noi': 'Mất kết nối máy chủ hoặc cơ sở dữ liệu',
}

export default function App() {
  const [trangThai, setTrangThai] = useState<TrangThai>('dang-kiem-tra')

  useEffect(() => {
    const boDieuKhien = new AbortController()
    let hen: number | undefined

    async function kiemTra() {
      const ketQua = await kiemTraKetNoi(boDieuKhien.signal)
      if (boDieuKhien.signal.aborted) return
      setTrangThai(ketQua)
      hen = window.setTimeout(() => void kiemTra(), KIEM_TRA_LAI_SAU_MS)
    }

    void kiemTra()
    return () => {
      boDieuKhien.abort()
      window.clearTimeout(hen)
    }
  }, [])

  return (
    <main>
      <h1>Quản lý tiêm chủng vắc xin</h1>
      <p role="status" className={`trang-thai ${trangThai}`}>
        {NHAN[trangThai]}
      </p>
    </main>
  )
}
