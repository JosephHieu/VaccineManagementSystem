import { expect, test } from 'vitest'
import { dinhDangNgay, dinhDangThoiDiem, dinhDangTien, dinhDangTuoi, dinhDangTuoiHienTai, docGio, docNgay } from './dinhDang'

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

test.each([
  [0, 'Dưới 1 tháng'],
  [11, '11 tháng'],
  [215, '17 tuổi 11 tháng'],
  [221, '18 tuổi'],
])('người %d tháng hiện "%s"', (thang, chu) => {
  expect(dinhDangTuoiHienTai(thang)).toBe(chu)
})

test.each([
  ['7:30', '07:30'],
  ['07h05', '07:05'],
  ['7.30', '07:30'],
  ['0730', '07:30'],
  ['23:59', '23:59'],
  ['24:00', null],
  ['7:60', null],
  ['7:3', null],
  ['730', null],
  ['', null],
])('giờ gõ "%s" đọc là %s', (chu, gio) => {
  expect(docGio(chu)).toBe(gio)
})

test('ngày và thời điểm theo giờ Việt Nam', () => {
  expect(dinhDangNgay('2026-12-31')).toBe('31/12/2026')
  expect(dinhDangThoiDiem('2026-12-31T18:05:00Z')).toMatch(/01:05.*01\/01\/2027/)
})

test.each([
  ['31/12/2026', '2026-12-31'],
  ['1.2.2026', '2026-02-01'],
  ['29022028', '2028-02-29'],
  ['29/02/2027', null],
  ['12/31/2026', null],
  ['31/12/26', null],
])('đọc ngày "%s" thành %s', (chu, iso) => {
  expect(docNgay(chu)).toBe(iso)
})
