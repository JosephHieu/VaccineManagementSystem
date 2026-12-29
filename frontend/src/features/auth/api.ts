import { baseApi, ketThucPhien } from '@/lib/baseApi'
import { datPhien, type Phien } from '@/lib/phienSlice'
import type { DangNhapInput, DatLaiMatKhauInput, DoiMatKhauInput, QuenMatKhauInput } from './types'

const CONG_KHAI = { congKhai: true }

export const {
  useDangNhapMutation,
  useDangXuatMutation,
  useDoiMatKhauMutation,
  useQuenMatKhauMutation,
  useDatLaiMatKhauMutation,
} = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // Hai endpoint trả access token đưa thẳng phiên vào slice và trả null, để token không nằm thêm trong cache
    dangNhap: build.mutation<null, DangNhapInput>({
      extraOptions: CONG_KHAI,
      async queryFn(body, api, _, baseQuery) {
        const kq = await baseQuery({ url: '/auth/phien', method: 'POST', body })
        if (kq.error) return { error: kq.error }
        api.dispatch(datPhien(kq.data as Phien))
        return { data: null }
      },
    }),
    doiMatKhau: build.mutation<null, DoiMatKhauInput>({
      async queryFn(body, api, _, baseQuery) {
        const kq = await baseQuery({ url: '/auth/mat-khau', method: 'PUT', body })
        if (kq.error) return { error: kq.error }
        api.dispatch(datPhien(kq.data as Phien))
        return { data: null }
      },
    }),
    dangXuat: build.mutation<null, void>({
      query: () => ({ url: '/auth/phien', method: 'DELETE' }),
      async onQueryStarted(_, { dispatch, queryFulfilled }) {
        await queryFulfilled.then(
          () => ketThucPhien(dispatch),
          () => undefined, // Lỗi được hiện qua `error` của hook
        )
      },
    }),
    quenMatKhau: build.mutation<null, QuenMatKhauInput>({
      extraOptions: CONG_KHAI,
      query: (body) => ({ url: '/auth/yeu-cau-dat-lai-mat-khau', method: 'POST', body }),
    }),
    datLaiMatKhau: build.mutation<null, DatLaiMatKhauInput>({
      extraOptions: CONG_KHAI,
      query: (body) => ({ url: '/auth/mat-khau-moi', method: 'POST', body }),
    }),
  }),
})
