import { baseApi } from '@/lib/baseApi'
import { boLocTrong } from '@/lib/boLocTrong'
import type { PageResponse } from '@/lib/pageResponse'
import { taiMoiTrang } from '@/lib/taiMoiTrang'
import type {
  BoLocLich,
  CanhBao,
  HoiCanhBao,
  HuyLichInput,
  LichTiem,
  LichTiemInput,
  NguoiDangKy,
  NhanVienYTe,
} from './types'

// Đợt tiêm có kèm tên vắc xin và số liều trong kho, nên phải tải lại khi những thứ đó đổi
const TAG_LICH = ['LichTiem', 'LoVacXin', 'VacXin'] as const

/** Dữ liệu cho ô chọn vừa cũ đi, tải lại để không chọn nhầm lần nữa. */
const tagKhiLoi = (code?: string) =>
  code === 'VAC_XIN_NGUNG_SU_DUNG'
    ? (['VacXin'] as const)
    : code === 'NHAN_VIEN_CHUA_DUNG'
      ? (['TaiKhoan'] as const)
      : []

export const {
  useDanhSachLichQuery,
  useLichThieuLieuQuery,
  useLichTiemQuery,
  useNguoiDangKyQuery,
  useCanhBaoQuery,
  useTatCaNhanVienYTeQuery,
  useTaoLichMutation,
  useSuaLichMutation,
  useHuyLichMutation,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    danhSachLich: build.query<PageResponse<LichTiem>, BoLocLich>({
      query: (boLoc) => ({ url: '/lich-tiem', params: boLocTrong(boLoc) }),
      providesTags: TAG_LICH,
    }),
    /** 100 đợt gần nhất; `totalItems` cho biết còn bao nhiêu. */
    lichThieuLieu: build.query<PageResponse<LichTiem>, void>({
      query: () => ({ url: '/lich-tiem', params: { thieuLieu: true, size: 100 } }),
      providesTags: TAG_LICH,
    }),
    lichTiem: build.query<LichTiem, string>({
      query: (ma) => `/lich-tiem/${encodeURIComponent(ma)}`,
      providesTags: TAG_LICH,
    }),
    // LT-02
    nguoiDangKy: build.query<PageResponse<NguoiDangKy>, { ma: string; page: number }>({
      query: ({ ma, page }) => ({ url: `/lich-tiem/${encodeURIComponent(ma)}/dang-ky`, params: { page } }),
      providesTags: ['LichTiem', 'BenhNhan'],
    }),
    canhBao: build.query<CanhBao, HoiCanhBao>({
      query: ({ maNhanVien, ...hoi }) => {
        const thamSo = new URLSearchParams(Object.entries(hoi).filter(([, v]) => v))
        maNhanVien.forEach((ma) => thamSo.append('maNhanVien', ma))
        return `/lich-tiem/canh-bao?${thamSo.toString()}`
      },
      providesTags: TAG_LICH,
    }),
    tatCaNhanVienYTe: build.query<NhanVienYTe[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<NhanVienYTe>(goi, '/nhan-vien-y-te'),
      providesTags: ['TaiKhoan'],
    }),
    taoLich: build.mutation<LichTiem, LichTiemInput>({
      query: (body) => ({ url: '/lich-tiem', method: 'POST', body }),
      invalidatesTags: (kq, loi) => (kq ? ['LichTiem'] : tagKhiLoi(loi?.code)),
    }),
    suaLich: build.mutation<LichTiem, { ma: string; body: LichTiemInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/lich-tiem/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq, loi) => (kq ? ['LichTiem'] : tagKhiLoi(loi?.code)),
    }),
    huyLich: build.mutation<LichTiem, { ma: string; body: HuyLichInput & { phienBan: number; soDangKy: number } }>({
      query: ({ ma, body }) => ({ url: `/lich-tiem/${ma}/trang-thai`, method: 'PUT', body }),
      // Bị từ chối vì đợt vừa đổi, vừa hủy hay vừa bắt đầu thì tải lại, để trang hiện đúng hiện trạng
      invalidatesTags: (kq, loi) => (kq || loi?.status === 409 ? ['LichTiem'] : []),
    }),
  }),
})
