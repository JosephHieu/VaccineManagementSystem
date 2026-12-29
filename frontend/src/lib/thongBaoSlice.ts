import { createSlice, nanoid, type PayloadAction } from '@reduxjs/toolkit'
import { xoaPhien } from './phienSlice'

interface ThongBao {
  /** Đổi mỗi lần báo, để hai thông báo giống nhau vẫn tính giờ lại. */
  id: string
  noiDung: string
}

const thongBaoSlice = createSlice({
  name: 'thongBao',
  initialState: { hienTai: null as ThongBao | null },
  reducers: {
    /** Báo việc đã xong. Lỗi cần người dùng sửa thì dùng ThongBaoLoi. */
    baoXong: {
      prepare: (noiDung: string) => ({ payload: { id: nanoid(), noiDung } }),
      reducer(state, action: PayloadAction<ThongBao>) {
        state.hienTai = action.payload
      },
    },
    anThongBao(state) {
      state.hienTai = null
    },
  },
  extraReducers: (builder) => {
    // Người đăng nhập sau không thấy thông báo của người trước
    builder.addCase(xoaPhien, (state) => {
      state.hienTai = null
    })
  },
  selectors: { selectThongBao: (state) => state.hienTai },
})

export const { baoXong, anThongBao } = thongBaoSlice.actions
export const { selectThongBao } = thongBaoSlice.selectors
export default thongBaoSlice
