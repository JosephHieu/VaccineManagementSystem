import { baseApi } from '@/lib/baseApi'
import { boLocTrong } from '@/lib/boLocTrong'
import type { PageResponse } from '@/lib/pageResponse'
import type {
  BenhNhan,
  BenhNhanChiTiet,
  BenhNhanInput,
  BoLocBenhNhan,
  TaiKhoanKhach,
  TaoBenhNhanInput,
} from './types'

const DANH_SACH = { type: 'BenhNhan', id: 'DANH_SACH' } as const

export const {
  useDanhSachBenhNhanQuery,
  useHoSoTrungQuery,
  useBenhNhanQuery,
  useTaoBenhNhanMutation,
  useSuaBenhNhanMutation,
  useGanTaiKhoanMutation,
  useLazyTaiKhoanKhachQuery,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // YT-01
    danhSachBenhNhan: build.query<PageResponse<BenhNhan>, BoLocBenhNhan>({
      query: (boLoc) => ({ url: '/benh-nhan', params: boLocTrong(boLoc) }),
      providesTags: [DANH_SACH],
    }),
    /** Cùng cả họ tên và ngày sinh, đúng như lúc backend từ chối tạo (Q27). */
    hoSoTrung: build.query<PageResponse<BenhNhan>, { tenBenhNhan: string; ngaySinh: string }>({
      query: (params) => ({ url: '/benh-nhan/trung', params }),
      providesTags: [DANH_SACH],
    }),
    benhNhan: build.query<BenhNhanChiTiet, string>({
      query: (ma) => `/benh-nhan/${encodeURIComponent(ma)}`,
      providesTags: (_, __, ma) => [{ type: 'BenhNhan', id: ma }],
    }),
    // YT-02
    taoBenhNhan: build.mutation<BenhNhanChiTiet, TaoBenhNhanInput>({
      query: (body) => ({ url: '/benh-nhan', method: 'POST', body }),
      invalidatesTags: (kq) => (kq ? [DANH_SACH] : []),
    }),
    suaBenhNhan: build.mutation<BenhNhanChiTiet, { ma: string; body: BenhNhanInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/benh-nhan/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq, _, { ma }) => (kq ? [DANH_SACH, { type: 'BenhNhan', id: ma }] : []),
    }),
    /** `maTaiKhoan` null là gỡ. Khi lỗi cũng tải lại, để thấy thay đổi của người khác rồi làm lại được. */
    ganTaiKhoan: build.mutation<
      BenhNhanChiTiet,
      { ma: string; body: { maTaiKhoan: string | null; phienBan: number } }
    >({
      query: ({ ma, body }) => ({ url: `/benh-nhan/${ma}/tai-khoan`, method: 'PUT', body }),
      invalidatesTags: (_, __, { ma }) => [{ type: 'BenhNhan', id: ma }],
    }),
    taiKhoanKhach: build.query<TaiKhoanKhach, string>({
      query: (dinhDanh) => ({ url: '/benh-nhan/tai-khoan-khach', params: { dinhDanh } }),
    }),
  }),
})
