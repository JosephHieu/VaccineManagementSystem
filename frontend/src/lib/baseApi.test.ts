import { waitFor } from '@testing-library/react'
import { expect, test } from 'vitest'
import { createStore } from '@/app/store'
import { giaLap, LAM_MOI, loi, nguoi, phien, ok, type XuLy } from '@/test/giaLap'
import { baseApi } from './baseApi'

const api = baseApi.injectEndpoints({
  endpoints: (build) => ({ thu: build.query<string, string>({ query: (ten) => `/thu/${ten}` }) }),
})

const canTokenMoi: XuLy = ({ token }) =>
  token === 'Bearer token-2' ? ok('được') : loi(401, 'UNAUTHORIZED', 'Bạn chưa đăng nhập')

/** Lần gọi đầu (khi mở trang) cấp token-1; các lần sau theo `lanSau`. */
async function moPhien(lanSau: XuLy) {
  let lan = 0
  const lanGoi = giaLap({
    [LAM_MOI]: (g) => (lan++ === 0 ? phien(nguoi(['KHO']), 'token-1') : lanSau(g)),
    'GET /api/v1/thu/a': canTokenMoi,
    'GET /api/v1/thu/b': canTokenMoi,
  })
  const store = createStore()
  await waitFor(() => expect(store.getState().phien.phien?.accessToken).toBe('token-1'))
  return { store, soLanLamMoi: () => lanGoi.filter((l) => l.khoa === LAM_MOI).length - 1, lanGoi }
}

test('TK-01: nhiều request cùng gặp 401 chỉ làm mới một lần rồi gửi lại', async () => {
  const { store, soLanLamMoi, lanGoi } = await moPhien(() => phien(nguoi(['KHO']), 'token-2'))
  const kq = await Promise.all([
    store.dispatch(api.endpoints.thu.initiate('a')),
    store.dispatch(api.endpoints.thu.initiate('b')),
  ])
  expect(kq.map((k) => k.data)).toEqual(['được', 'được'])
  expect(soLanLamMoi()).toBe(1)
  expect(lanGoi.filter((l) => l.khoa === LAM_MOI).every((l) => l.token === null)).toBe(true)
})

test('TK-01: refresh token hết hạn thì xóa phiên', async () => {
  const { store, soLanLamMoi } = await moPhien(() => loi(401, 'PHIEN_HET_HAN', 'Phiên đăng nhập đã hết hạn'))
  await store.dispatch(api.endpoints.thu.initiate('a'))
  expect(store.getState().phien.phien).toBeNull()
  expect(soLanLamMoi()).toBe(1)
})

test('TK-01: mất mạng lúc làm mới thì giữ phiên để thử lại', async () => {
  const { store } = await moPhien(() => Promise.reject(new TypeError('Failed to fetch')))
  const kq = await store.dispatch(api.endpoints.thu.initiate('a'))
  expect(kq.error).toMatchObject({ code: 'MAT_KET_NOI' })
  expect(store.getState().phien.phien).not.toBeNull()
})

test('TK-01: tab khác đã đăng nhập người khác thì không gửi lại và xóa dữ liệu của người trước', async () => {
  const nguoiMoi = { ...nguoi(['KHO']), maTaiKhoan: 'm2', hoTen: 'Người Mới' }
  const { store, lanGoi, soLanLamMoi } = await moPhien(() => phien(nguoiMoi, 'token-2'))
  const kq = await Promise.all([
    store.dispatch(api.endpoints.thu.initiate('a')),
    store.dispatch(api.endpoints.thu.initiate('b')),
  ])
  expect(kq.map((k) => k.data)).toEqual([undefined, undefined])
  expect(soLanLamMoi()).toBe(1)
  expect(lanGoi.filter((l) => l.khoa.includes('/thu/')).map((l) => l.token)).toEqual(['Bearer token-1', 'Bearer token-1'])
  expect(store.getState().phien.phien?.nguoiDung.maTaiKhoan).toBe('m2')
  expect(store.getState().thongBao.hienTai?.noiDung).toContain('Người Mới')
})
