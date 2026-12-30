import { baseApi } from '@/lib/baseApi'
import { boLocTrong } from '@/lib/boLocTrong'
import type { PageResponse } from '@/lib/pageResponse'
import { taiMoiTrang } from '@/lib/taiMoiTrang'
import type {
  BoLocPhieuXuat,
  BoLocTonKho,
  DieuChinhInput,
  DieuChinhTon,
  LoVacXin,
  NhaCungCap,
  NhaCungCapInput,
  NhapLoInput,
  PhieuXuat,
  SuaLoInput,
  TinhTrangLo,
  TonKho,
  VacXinDeChon,
  XuatKhoInput,
  XuatKhoKetQua,
} from './types'

export const {
  useDanhSachNhaCungCapQuery,
  useTatCaNhaCungCapQuery,
  useThemNhaCungCapMutation,
  useSuaNhaCungCapMutation,
  useTonKhoQuery,
  useTatCaNuocSanXuatQuery,
  useVacXinDangDungQuery,
  useLoTheoTinhTrangQuery,
  useLoQuery,
  useNhapLoMutation,
  useSuaLoMutation,
  useLichSuDieuChinhQuery,
  useDieuChinhTonMutation,
  useXuatKhoMutation,
  useLichSuXuatQuery,
  usePhieuTheoYeuCauQuery,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // KHO-02: nhà cung cấp
    danhSachNhaCungCap: build.query<PageResponse<NhaCungCap>, { tuKhoa: string; page: number }>({
      query: (boLoc) => ({ url: '/nha-cung-cap', params: boLocTrong(boLoc) }),
      providesTags: ['NhaCungCap'],
    }),
    tatCaNhaCungCap: build.query<NhaCungCap[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<NhaCungCap>(goi, '/nha-cung-cap'),
      providesTags: ['NhaCungCap'],
    }),
    themNhaCungCap: build.mutation<NhaCungCap, NhaCungCapInput>({
      query: (body) => ({ url: '/nha-cung-cap', method: 'POST', body }),
      invalidatesTags: (kq) => (kq ? ['NhaCungCap'] : []),
    }),
    // Tên nhà cung cấp nằm trong từng lô nên phải tải lại cả hai.
    // Người khác vừa sửa thì tải lại danh sách, để mở lại hộp thoại là thấy bản mới
    suaNhaCungCap: build.mutation<NhaCungCap, { ma: string; body: NhaCungCapInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/nha-cung-cap/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq, loi) =>
        kq ? ['NhaCungCap', 'LoVacXin'] : loi?.code === 'DU_LIEU_DA_THAY_DOI' ? ['NhaCungCap'] : [],
    }),
    // KHO-01
    tonKho: build.query<PageResponse<TonKho>, BoLocTonKho>({
      query: (boLoc) => ({ url: '/ton-kho', params: boLocTrong(boLoc) }),
      providesTags: ['LoVacXin'],
    }),
    tatCaNuocSanXuat: build.query<string[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<string>(goi, '/nuoc-san-xuat'),
      providesTags: ['LoVacXin'],
    }),
    /** 100 lô gần hạn nhất; `totalItems` cho biết còn bao nhiêu. */
    loTheoTinhTrang: build.query<PageResponse<LoVacXin>, TinhTrangLo>({
      query: (tinhTrang) => ({ url: '/lo-vac-xin', params: { tinhTrang, size: 100 } }),
      providesTags: ['LoVacXin'],
    }),
    // KHO-02: lô
    vacXinDangDung: build.query<VacXinDeChon[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<VacXinDeChon>(goi, '/vac-xin'),
      providesTags: ['VacXin'],
    }),
    lo: build.query<LoVacXin, string>({
      query: (ma) => `/lo-vac-xin/${encodeURIComponent(ma)}`,
      providesTags: ['LoVacXin'],
    }),
    nhapLo: build.mutation<LoVacXin, NhapLoInput>({
      query: (body) => ({ url: '/lo-vac-xin', method: 'POST', body }),
      // Vắc xin đang chọn vừa bị ngừng thì tải lại danh sách, để không chọn nhầm lần nữa
      invalidatesTags: (kq, loi) =>
        kq ? ['LoVacXin'] : loi?.code === 'VAC_XIN_NGUNG_SU_DUNG' ? ['VacXin'] : [],
    }),
    suaLo: build.mutation<LoVacXin, { ma: string; body: SuaLoInput & { phienBan: number } }>({
      query: ({ ma, body }) => ({ url: `/lo-vac-xin/${ma}`, method: 'PUT', body }),
      invalidatesTags: (kq) => (kq ? ['LoVacXin'] : []),
    }),
    lichSuDieuChinh: build.query<PageResponse<DieuChinhTon>, { ma: string; page: number }>({
      query: ({ ma, page }) => ({ url: `/lo-vac-xin/${encodeURIComponent(ma)}/dieu-chinh`, params: { page } }),
      providesTags: ['LoVacXin'],
    }),
    dieuChinhTon: build.mutation<LoVacXin, { ma: string; body: DieuChinhInput & { soLuongHienTai: number } }>({
      query: ({ ma, body }) => ({ url: `/lo-vac-xin/${ma}/dieu-chinh`, method: 'POST', body }),
      // Tồn vừa đổi ở nơi khác thì tải lại, để hộp thoại hiện số mới nhất
      invalidatesTags: (kq, loi) => (kq || loi?.code === 'DU_LIEU_DA_THAY_DOI' ? ['LoVacXin'] : []),
    }),
    // KHO-03
    xuatKho: build.mutation<XuatKhoKetQua, XuatKhoInput & { maYeuCau: string; maLo: string; maNhaCungCap: string }>({
      query: (body) => ({ url: '/phieu-xuat', method: 'POST', body }),
      // Lần gửi trước đã thành công cũng là đã trừ tồn.
      // Người khác vừa lấy bớt hoặc vừa sửa lô thì tải lại, để form hiện thông tin mới nhất
      invalidatesTags: (kq, loi) =>
        kq || loi?.code === 'PHIEU_DA_LAP'
          ? ['LoVacXin', 'PhieuXuat']
          : loi?.code === 'KHONG_DU_TON' || loi?.code === 'DU_LIEU_DA_THAY_DOI'
            ? ['LoVacXin']
            : [],
    }),
    phieuTheoYeuCau: build.query<PhieuXuat, string>({
      query: (maYeuCau) => `/phieu-xuat/theo-yeu-cau/${maYeuCau}`,
      providesTags: ['PhieuXuat'],
    }),
    lichSuXuat: build.query<PageResponse<PhieuXuat>, BoLocPhieuXuat>({
      query: (boLoc) => ({ url: '/phieu-xuat', params: boLocTrong(boLoc) }),
      providesTags: ['PhieuXuat'],
    }),
  }),
})
