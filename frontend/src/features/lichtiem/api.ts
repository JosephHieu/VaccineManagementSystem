import { baseApi } from '@/lib/baseApi'
import { boLocTrong } from '@/lib/boLocTrong'
import type { PageResponse } from '@/lib/pageResponse'
import { taiMoiTrang } from '@/lib/taiMoiTrang'
import type {
  BoLocLich,
  CanhBao,
  DangKyInput,
  DotTiem,
  HoiCanhBao,
  HoSoDangKy,
  HuyLichInput,
  LichHen,
  LichTiem,
  LichTiemInput,
  NguoiDangKy,
  NhanVienYTe,
  TinhHinhEmail,
} from './types'

// Đợt tiêm có kèm tên vắc xin và số liều trong kho, nên phải tải lại khi những thứ đó đổi
const TAG_LICH = ['LichTiem', 'LoVacXin', 'VacXin'] as const

/** Chỉ tải lại nơi có hiện kết quả gửi email. */
const TAG_EMAIL = { type: 'LichTiem', id: 'EMAIL' } as const

/** Dữ liệu cho ô chọn vừa cũ đi, tải lại để không chọn nhầm lần nữa. */
const tagKhiLoi = (code?: string) =>
  code === 'VAC_XIN_NGUNG_SU_DUNG'
    ? (['VacXin'] as const)
    : code === 'NHAN_VIEN_CHUA_DUNG'
      ? (['TaiKhoan'] as const)
      : []

export const lichTiemApi = baseApi.injectEndpoints({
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
      providesTags: ['LichTiem', TAG_EMAIL, 'BenhNhan'],
    }),
    tinhHinhEmail: build.query<TinhHinhEmail, string>({
      async queryFn(ma, _, __, goi) {
        const url = `/lich-tiem/${encodeURIComponent(ma)}/dang-ky`
        // Hỏi số đang gửi trước: khi số này về 0 thì danh sách lấy ngay sau đó chắc chắn đã đủ
        const dangGui = await goi({ url, params: { dangGui: true, size: 1 } })
        if (dangGui.error) return { error: dangGui.error }
        const chuaBao = await goi({ url, params: { chuaBao: true, size: 100 } })
        if (chuaBao.error) return { error: chuaBao.error }
        return {
          data: {
            soDangGui: (dangGui.data as PageResponse<NguoiDangKy>).totalItems,
            chuaBao: chuaBao.data as PageResponse<NguoiDangKy>,
          },
        }
      },
      // Nhãn ở danh sách người đăng ký phải khớp với số người chưa báo được vừa nhận
      async onQueryStarted(_, goi) {
        const cu = goi.getCacheEntry().data?.chuaBao.totalItems
        const moi = await goi.queryFulfilled.catch(() => null)
        if (moi && cu !== undefined && cu !== moi.data.chuaBao.totalItems)
          goi.dispatch(baseApi.util.invalidateTags([TAG_EMAIL]))
      },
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
    // KH-02: backend chỉ trả hồ sơ và lịch hẹn của tài khoản đang đăng nhập (QT-09)
    dotSapToi: build.query<PageResponse<DotTiem>, { maVacXin: string; page: number }>({
      query: (boLoc) => ({ url: '/dot-tiem', params: boLocTrong(boLoc) }),
      providesTags: ['LichTiem', 'VacXin'],
    }),
    dotTiem: build.query<DotTiem, string>({
      query: (ma) => `/dot-tiem/${encodeURIComponent(ma)}`,
      providesTags: ['LichTiem', 'VacXin'],
    }),
    hoSoChoDot: build.query<HoSoDangKy[], string>({
      queryFn: (ma, _, __, goi) => taiMoiTrang<HoSoDangKy>(goi, `/dot-tiem/${encodeURIComponent(ma)}/ho-so`),
      providesTags: ['LichTiem', 'BenhNhan'],
    }),
    // Bị từ chối thường vì số chỗ, tuổi hay lịch khác vừa đổi, nên lỗi cũng tải lại
    dangKyTiem: build.mutation<LichHen, DangKyInput>({
      query: (body) => ({ url: '/dang-ky-tiem', method: 'POST', body }),
      invalidatesTags: ['LichTiem'],
    }),
    lichHen: build.query<PageResponse<LichHen>, { nhom: string; page: number }>({
      query: (boLoc) => ({ url: '/dang-ky-tiem', params: boLocTrong(boLoc) }),
      providesTags: ['LichTiem', 'BenhNhan'],
    }),
    huyDangKy: build.mutation<LichHen, string>({
      query: (ma) => ({
        url: `/dang-ky-tiem/${encodeURIComponent(ma)}/trang-thai`,
        method: 'PUT',
        body: { trangThai: 'DA_HUY' },
      }),
      invalidatesTags: ['LichTiem'],
    }),
  }),
})

export const {
  useDanhSachLichQuery,
  useLichThieuLieuQuery,
  useLichTiemQuery,
  useNguoiDangKyQuery,
  useTinhHinhEmailQuery,
  useCanhBaoQuery,
  useTatCaNhanVienYTeQuery,
  useTaoLichMutation,
  useSuaLichMutation,
  useHuyLichMutation,
  useDotSapToiQuery,
  useDotTiemQuery,
  useHoSoChoDotQuery,
  useDangKyTiemMutation,
  useLichHenQuery,
  useHuyDangKyMutation,
} = lichTiemApi
