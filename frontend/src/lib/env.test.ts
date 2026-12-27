import { expect, test } from 'vitest'
import { docEnv } from './env'

test('mặc định gọi API qua /api/v1', () => {
  expect(docEnv({})).toEqual({ apiUrl: '/api/v1' })
})

test.each(['http://localhost:8080/api/v1', '//may-khac/api', 'api/v1', ''])('từ chối VITE_API_URL "%s"', (url) => {
  expect(() => docEnv({ VITE_API_URL: url })).toThrow('VITE_API_URL: phải là đường dẫn')
})
