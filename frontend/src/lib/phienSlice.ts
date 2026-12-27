import { createSlice, type PayloadAction } from '@reduxjs/toolkit'
import type { VaiTro } from './vaiTro'

export interface NguoiDung {
  maTaiKhoan: string
  tenDangNhap: string
  hoTen: string
  email: string
  vaiTro: VaiTro[]
  phaiDoiMatKhau: boolean
}

export interface Phien {
  accessToken: string
  nguoiDung: NguoiDung
}

interface PhienState {
  /** Chỉ ở trong bộ nhớ; tải lại trang thì lấy lại bằng cookie refresh token. */
  phien: Phien | null
  khoiPhuc: 'DANG_TAI' | 'LOI' | 'XONG'
}

const initialState: PhienState = { phien: null, khoiPhuc: 'DANG_TAI' }

/** Nằm ở lib vì baseApi, layout và mọi tính năng đều cần biết người đang đăng nhập. */
const phienSlice = createSlice({
  name: 'phien',
  initialState,
  reducers: {
    datPhien(state, action: PayloadAction<Phien>) {
      state.phien = action.payload
      state.khoiPhuc = 'XONG'
    },
    xoaPhien(state) {
      state.phien = null
      state.khoiPhuc = 'XONG'
    },
    khoiPhucLoi(state) {
      state.khoiPhuc = 'LOI'
    },
  },
  selectors: {
    selectNguoiDung: (state) => state.phien?.nguoiDung ?? null,
    selectAccessToken: (state) => state.phien?.accessToken ?? null,
    selectKhoiPhuc: (state) => state.khoiPhuc,
  },
})

export const { datPhien, xoaPhien, khoiPhucLoi } = phienSlice.actions
export const { selectNguoiDung, selectAccessToken, selectKhoiPhuc } = phienSlice.selectors
export default phienSlice
