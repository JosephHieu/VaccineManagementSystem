import { fetchBaseQuery } from '@reduxjs/toolkit/query/react'
import { baseApi } from './baseApi'

export type KetQuaKetNoi = 'DA_KET_NOI' | 'MAT_KET_NOI'

// /api/health do Spring Actuator trả lời: ngoài /api/v1 và không bọc ApiResponse
const goiHealth = fetchBaseQuery({ baseUrl: `${window.location.origin}/api`, timeout: 5000 })

export const { useKiemTraKetNoiQuery } = baseApi.injectEndpoints({
  endpoints: (build) => ({
    /** Backend trả UP chỉ khi cả backend và database đều hoạt động. */
    kiemTraKetNoi: build.query<KetQuaKetNoi, void>({
      async queryFn(_, api, extraOptions) {
        const { data } = await goiHealth('/health', api, extraOptions)
        const hoatDong = typeof data === 'object' && data !== null && 'status' in data && data.status === 'UP'
        return { data: hoatDong ? 'DA_KET_NOI' : 'MAT_KET_NOI' }
      },
    }),
  }),
})
