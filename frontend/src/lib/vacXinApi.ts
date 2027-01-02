import { baseApi } from './baseApi'
import { taiMoiTrang } from './taiMoiTrang'

/** Vắc xin đang dùng, cho ô chọn khi nhập lô và khi tạo đợt tiêm. */
export interface VacXinDeChon {
  maVacXin: string
  maHienThi: string
  tenVacXin: string
  hamLuong: string | null
  tuoiToiThieuThang: number
  /** Tính cả tháng này; null là không giới hạn. */
  tuoiToiDaThang: number | null
}

export const { useVacXinDangDungQuery } = baseApi.injectEndpoints({
  endpoints: (build) => ({
    vacXinDangDung: build.query<VacXinDeChon[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<VacXinDeChon>(goi, '/vac-xin'),
      providesTags: ['VacXin'],
    }),
  }),
})
