import { baseApi } from '@/lib/baseApi'
import type { PageResponse } from '@/lib/pageResponse'
import type { BoLocTaiKhoan, KhachHangInput, MatKhauTam, TaiKhoan, TaiKhoanChiTiet, TaiKhoanInput } from './types'

const DANH_SACH = { type: 'TaiKhoan', id: 'DANH_SACH' } as const

export const {
  useDanhSachTaiKhoanQuery,
  useDanhSachKhachHangQuery,
  useTaiKhoanQuery,
  useTaoTaiKhoanMutation,
  useSuaTaiKhoanMutation,
  useDoiTrangThaiMutation,
  useCapMatKhauTamMutation,
  useTaoKhachHangMutation,
  useCapMatKhauTamChoKhachMutation,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // TK-03
    danhSachTaiKhoan: build.query<PageResponse<TaiKhoan>, BoLocTaiKhoan>({
      query: (params) => ({ url: '/tai-khoan', params }),
      providesTags: [DANH_SACH],
    }),
    taiKhoan: build.query<TaiKhoanChiTiet, string>({
      query: (ma) => `/tai-khoan/${encodeURIComponent(ma)}`,
      providesTags: (_, __, ma) => [{ type: 'TaiKhoan', id: ma }],
    }),
    taoTaiKhoan: build.mutation<MatKhauTam, TaiKhoanInput>({
      query: (body) => ({ url: '/tai-khoan', method: 'POST', body }),
      invalidatesTags: (kq) => (kq ? [DANH_SACH] : []),
    }),
    suaTaiKhoan: build.mutation<TaiKhoanChiTiet, { ma: string; body: TaiKhoanInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/tai-khoan/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq, _, { ma }) => (kq ? [DANH_SACH, { type: 'TaiKhoan', id: ma }] : []),
    }),
    doiTrangThai: build.mutation<TaiKhoanChiTiet, { ma: string; trangThai: boolean }>({
      query: ({ ma, trangThai }) => ({ url: `/tai-khoan/${ma}/trang-thai`, method: 'PUT', body: { trangThai } }),
      invalidatesTags: (kq, _, { ma }) => (kq ? [DANH_SACH, { type: 'TaiKhoan', id: ma }] : []),
    }),
    capMatKhauTam: build.mutation<MatKhauTam, string>({
      query: (ma) => ({ url: `/tai-khoan/${ma}/mat-khau-tam`, method: 'POST' }),
    }),
    // TK-04
    danhSachKhachHang: build.query<PageResponse<TaiKhoan>, BoLocTaiKhoan>({
      query: (params) => ({ url: '/khach-hang/tai-khoan', params }),
      providesTags: [DANH_SACH],
    }),
    taoKhachHang: build.mutation<MatKhauTam, KhachHangInput>({
      query: (body) => ({ url: '/khach-hang/tai-khoan', method: 'POST', body }),
      invalidatesTags: (kq) => (kq ? [DANH_SACH] : []),
    }),
    capMatKhauTamChoKhach: build.mutation<MatKhauTam, string>({
      query: (ma) => ({ url: `/khach-hang/tai-khoan/${ma}/mat-khau-tam`, method: 'POST' }),
    }),
  }),
})
