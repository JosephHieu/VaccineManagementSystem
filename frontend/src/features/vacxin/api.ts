import { baseApi } from '@/lib/baseApi'
import type { LoiApi } from '@/lib/loiApi'
import type { PageResponse } from '@/lib/pageResponse'
import type {
  BoLocTraCuu,
  BoLocVacXin,
  LoaiVacXin,
  LoaiVacXinInput,
  VacXin,
  VacXinInput,
  VacXinTraCuu,
} from './types'

const DANH_SACH = { type: 'VacXin', id: 'DANH_SACH' } as const

/** Loại đang chọn đã bị xóa thì tải lại danh sách loại, để không chọn nhầm lần nữa. */
function tagKhiLoi(loi?: LoiApi) {
  return loi?.code === 'LOAI_VAC_XIN_CHUA_DUNG' ? (['LoaiVacXin'] as const) : []
}

/** Bỏ các bộ lọc đang để trống. */
function boTrong(boLoc: BoLocTraCuu | BoLocVacXin) {
  return Object.fromEntries(Object.entries(boLoc).filter(([, v]) => v !== ''))
}

export const {
  useTraCuuVacXinQuery,
  useDanhSachVacXinQuery,
  useVacXinQuery,
  useThemVacXinMutation,
  useSuaVacXinMutation,
  useDoiTrangThaiVacXinMutation,
  useDanhSachLoaiQuery,
  useTatCaLoaiQuery,
  useThemLoaiMutation,
  useDoiTenLoaiMutation,
  useXoaLoaiMutation,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // KH-01
    traCuuVacXin: build.query<PageResponse<VacXinTraCuu>, BoLocTraCuu>({
      query: (boLoc) => ({ url: '/vac-xin', params: boTrong(boLoc) }),
      providesTags: [DANH_SACH],
    }),
    // TC-01: vắc xin
    danhSachVacXin: build.query<PageResponse<VacXin>, BoLocVacXin>({
      query: (boLoc) => ({ url: '/quan-ly/vac-xin', params: boTrong(boLoc) }),
      providesTags: [DANH_SACH],
    }),
    vacXin: build.query<VacXin, string>({
      query: (ma) => `/quan-ly/vac-xin/${encodeURIComponent(ma)}`,
      providesTags: (_, __, ma) => [{ type: 'VacXin', id: ma }],
    }),
    themVacXin: build.mutation<VacXin, VacXinInput>({
      query: (body) => ({ url: '/quan-ly/vac-xin', method: 'POST', body }),
      invalidatesTags: (kq, loi) => (kq ? [DANH_SACH] : tagKhiLoi(loi)),
    }),
    suaVacXin: build.mutation<VacXin, { ma: string; body: VacXinInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/quan-ly/vac-xin/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq, loi, { ma }) => (kq ? [DANH_SACH, { type: 'VacXin', id: ma }] : tagKhiLoi(loi)),
    }),
    doiTrangThaiVacXin: build.mutation<VacXin, { ma: string; trangThai: boolean }>({
      query: ({ ma, trangThai }) => ({ url: `/quan-ly/vac-xin/${ma}/trang-thai`, method: 'PUT', body: { trangThai } }),
      invalidatesTags: (kq, _, { ma }) => (kq ? [DANH_SACH, { type: 'VacXin', id: ma }] : []),
    }),
    // TC-01: loại vắc xin
    danhSachLoai: build.query<PageResponse<LoaiVacXin>, { page: number }>({
      query: (params) => ({ url: '/loai-vac-xin', params }),
      providesTags: ['LoaiVacXin'],
    }),
    /** Cho ô chọn: tải lần lượt mọi trang, để không âm thầm thiếu loại. */
    tatCaLoai: build.query<LoaiVacXin[], void>({
      async queryFn(_, __, ___, goi) {
        const tatCa: LoaiVacXin[] = []
        for (let page = 0; ; page++) {
          const kq = await goi({ url: '/loai-vac-xin', params: { page, size: 100 } })
          if (kq.error) return { error: kq.error }
          const trang = kq.data as PageResponse<LoaiVacXin>
          tatCa.push(...trang.items)
          if (page + 1 >= trang.totalPages) return { data: tatCa }
        }
      },
      providesTags: ['LoaiVacXin'],
    }),
    themLoai: build.mutation<LoaiVacXin, LoaiVacXinInput>({
      query: (body) => ({ url: '/loai-vac-xin', method: 'POST', body }),
      invalidatesTags: (kq) => (kq ? ['LoaiVacXin'] : []),
    }),
    // Tên loại nằm trong từng vắc xin nên phải tải lại cả hai
    doiTenLoai: build.mutation<LoaiVacXin, { ma: string; body: LoaiVacXinInput }>({
      query: ({ ma, body }) => ({ url: `/loai-vac-xin/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq) => (kq ? ['LoaiVacXin', 'VacXin'] : []),
    }),
    xoaLoai: build.mutation<null, string>({
      query: (ma) => ({ url: `/loai-vac-xin/${ma}`, method: 'DELETE' }),
      invalidatesTags: (_, loi) => (loi ? [] : ['LoaiVacXin']),
    }),
  }),
})
