import { useState } from 'react'
import { thanhLoiApi } from '@/lib/loiApi'
import { useLazyTaiKhoanKhachQuery } from './api'
import type { TaiKhoanKhach } from './types'

/** Chọn tài khoản khách: gõ đúng tên đăng nhập hoặc email, kiểm tra, rồi mới dùng được (Q25). */
export function useChonTaiKhoan() {
  const [dinhDanh, setDinhDanh] = useState('')
  const [khach, setKhach] = useState<TaiKhoanKhach | null>(null)
  const [loi, setLoi] = useState<string>()
  const [tim, { isFetching }] = useLazyTaiKhoanKhachQuery()

  return {
    dinhDanh,
    khach,
    loi,
    dangTim: isFetching,
    go: (s: string) => {
      setDinhDanh(s)
      setLoi(undefined)
    },
    boChon: () => {
      setKhach(null)
      setDinhDanh('')
    },
    kiemTra: async () => {
      if (dinhDanh.trim() === '') {
        setLoi('Nhập tên đăng nhập hoặc email')
        return
      }
      setLoi(undefined)
      const kq = await tim(dinhDanh.trim())
      // Xem lỗi trước: khi kiểm tra lại mà hỏng, RTK Query vẫn giữ `data` của lần trước
      if (kq.error || !kq.data) setLoi(thanhLoiApi(kq.error).message)
      else setKhach(kq.data)
    },
    /** Đã gõ mà chưa kiểm tra thì báo lại, để không lặng lẽ bỏ qua tài khoản. */
    sanSang: () => {
      if (khach || dinhDanh.trim() === '') return true
      setLoi('Bấm “Kiểm tra” để xem đúng người chưa, hoặc xóa ô này')
      return false
    },
  }
}

export type ChonTaiKhoanState = ReturnType<typeof useChonTaiKhoan>
