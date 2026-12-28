import type { Dispatch } from '@reduxjs/toolkit'
import {
  createApi,
  fetchBaseQuery,
  type BaseQueryApi,
  type BaseQueryFn,
  type FetchArgs,
  type FetchBaseQueryError,
} from '@reduxjs/toolkit/query/react'
import { env } from './env'
import { docLoiApi, type LoiApi } from './loiApi'
import { datPhien, khoiPhucLoi, selectAccessToken, xoaPhien, type Phien } from './phienSlice'

type TrangThaiCoPhien = Parameters<typeof selectAccessToken>[0]

const BASE_URL = `${window.location.origin}${env.apiUrl}`

function tokenHienTai(getState: () => unknown): string | null {
  return selectAccessToken(getState() as TrangThaiCoPhien)
}

const goiKemToken = fetchBaseQuery({
  baseUrl: BASE_URL,
  prepareHeaders(headers, { getState }) {
    const token = tokenHienTai(getState)
    if (token) headers.set('Authorization', `Bearer ${token}`)
  },
})

/** Không gửi access token: token đã hết hạn sẽ khiến backend từ chối trước khi xem cookie. */
const goiKhongToken = fetchBaseQuery({ baseUrl: BASE_URL })

function thanhLoi(e: FetchBaseQueryError): LoiApi {
  if (typeof e.status === 'number') return docLoiApi(e.status, e.data)
  if (e.status === 'PARSING_ERROR') return docLoiApi(e.originalStatus, null)
  return { status: 0, code: 'MAT_KET_NOI', message: 'Không kết nối được máy chủ', errors: [] }
}

function bocData(noiDung: unknown): unknown {
  return typeof noiDung === 'object' && noiDung !== null && 'data' in noiDung ? noiDung.data : null
}

/** Xóa cả dữ liệu đã tải, để người đăng nhập sau không thấy dữ liệu của người trước. */
export function ketThucPhien(dispatch: Dispatch) {
  dispatch(xoaPhien())
  dispatch(baseApi.util.resetApiState())
}

let dangLamMoi: Promise<LoiApi | null> | null = null

/** Nhiều request cùng gặp 401 thì dùng chung một lần làm mới. Trả về null khi thành công. */
function lamMoi(api: BaseQueryApi): Promise<LoiApi | null> {
  dangLamMoi ??= guiLamMoi(api).finally(() => {
    dangLamMoi = null
  })
  return dangLamMoi
}

async function guiLamMoi(api: BaseQueryApi): Promise<LoiApi | null> {
  // Tín hiệu riêng: request khởi xướng bị hủy thì những request đang chờ chung vẫn được làm mới
  const kq = await goiKhongToken(
    { url: '/auth/access-token', method: 'POST' },
    { ...api, signal: new AbortController().signal },
    {},
  )
  if (kq.error) return thanhLoi(kq.error)
  api.dispatch(datPhien(bocData(kq.data) as Phien))
  return null
}

const baseQuery: BaseQueryFn<string | FetchArgs, unknown, LoiApi> = async (args, api, extraOptions) => {
  const tokenDaGui = tokenHienTai(api.getState)
  let kq = await goiKemToken(args, api, extraOptions)
  if (kq.error?.status === 401 && tokenDaGui) {
    // Khác nhau nghĩa là request khác vừa làm mới hoặc vừa kết thúc phiên
    if (tokenHienTai(api.getState) === tokenDaGui) {
      const loi = await lamMoi(api)
      if (loi) {
        // Mất mạng hay máy chủ lỗi tạm thời thì giữ phiên, để người dùng thử lại mà không mất dữ liệu đang nhập
        if (loi.status === 401 && tokenHienTai(api.getState)) ketThucPhien(api.dispatch)
        return { error: loi }
      }
    }
    if (!tokenHienTai(api.getState)) return { error: thanhLoi(kq.error) }
    kq = await goiKemToken(args, api, extraOptions)
  }
  if (kq.error) return { error: thanhLoi(kq.error) }
  return { data: bocData(kq.data) }
}

export const baseApi = createApi({
  baseQuery,
  tagTypes: ['TaiKhoan', 'VacXin', 'LoaiVacXin'],
  endpoints: (build) => ({
    /** Gọi khi mở trang: lấy lại phiên từ cookie. Chưa đăng nhập không phải là lỗi. */
    khoiPhucPhien: build.mutation<null, void>({
      async queryFn(_, api) {
        const loi = await lamMoi(api)
        if (loi?.status === 401) api.dispatch(xoaPhien())
        else if (loi) api.dispatch(khoiPhucLoi())
        return { data: null }
      },
    }),
  }),
})

export const { useKhoiPhucPhienMutation } = baseApi
