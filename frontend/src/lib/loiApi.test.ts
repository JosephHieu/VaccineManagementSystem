import { expect, test } from 'vitest'
import { docLoiApi, thanhLoiApi } from './loiApi'

test('đọc lỗi từ ApiResponse', () => {
  const loi = docLoiApi(409, {
    success: false,
    code: 'EMAIL_DA_DUNG',
    message: 'Email đã được sử dụng',
    errors: [{ field: 'email', message: 'Email đã được sử dụng' }],
    requestId: 'r1',
  })
  expect(loi).toEqual({
    status: 409,
    code: 'EMAIL_DA_DUNG',
    message: 'Email đã được sử dụng',
    errors: [{ field: 'email', message: 'Email đã được sử dụng' }],
    requestId: 'r1',
  })
  expect(thanhLoiApi(loi)).toEqual(loi)
})

test.each([null, '<html>', { message: 1, errors: 'x' }])('nội dung lạ %j thì dùng thông báo chung', (noiDung) => {
  expect(docLoiApi(502, noiDung)).toMatchObject({ status: 502, code: 'UNKNOWN', errors: [] })
})
