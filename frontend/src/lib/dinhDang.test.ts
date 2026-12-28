import { expect, test } from 'vitest'
import { dinhDangTien, dinhDangTuoi } from './dinhDang'

test.each([
  [0, 'Miễn phí'],
  [500, '500 ₫'],
  [1500000, '1.500.000 ₫'],
])('tiền %d hiện "%s"', (so, chu) => {
  // Intl đặt dấu cách không ngắt dòng trước ₫
  expect(dinhDangTien(so).replace(/\s/g, ' ')).toBe(chu)
})

test.each([
  [0, null, 'Mọi độ tuổi'],
  [2, null, 'Từ 2 tháng trở lên'],
  [0, 11, 'Từ sơ sinh đến 11 tháng'],
  [2, 60, 'Từ 2 tháng đến tròn 5 tuổi'],
  [24, 30, 'Từ 2 tuổi đến 2 tuổi 6 tháng'],
])('tuổi từ %s đến %s tháng hiện "%s"', (tu, den, chu) => {
  expect(dinhDangTuoi(tu, den)).toBe(chu)
})
