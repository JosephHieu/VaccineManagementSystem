import { baseApi } from './baseApi'
import { taiMoiTrang } from './taiMoiTrang'

export interface LoaiVacXin {
  maLoaiVacXin: string
  tenLoaiVacXin: string
}

/** Danh mục loại cho bộ lọc và ô chọn; thêm, sửa, xóa loại nằm ở features/vacxin. */
export const { useTatCaLoaiQuery } = baseApi.injectEndpoints({
  endpoints: (build) => ({
    tatCaLoai: build.query<LoaiVacXin[], void>({
      queryFn: (_, __, ___, goi) => taiMoiTrang<LoaiVacXin>(goi, '/loai-vac-xin'),
      providesTags: ['LoaiVacXin'],
    }),
  }),
})
