const tien = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' })

/** Ví dụ "1.500.000 ₫"; 0 là miễn phí (Q15). */
export function dinhDangTien(soDong: number): string {
  return soDong === 0 ? 'Miễn phí' : tien.format(soDong)
}

/** "2026-12-31" hiện là "31/12/2026"; không qua `Date` để khỏi lệch múi giờ. */
export function dinhDangNgay(iso: string): string {
  return iso.split('-').reverse().join('/')
}

/**
 * Đọc ngày người dùng gõ: "31/12/2026", "31-12-2026", "31.12.2026" hoặc "31122026".
 * Không dùng ô ngày của trình duyệt vì nó hiện theo ngôn ngữ trình duyệt, dễ nhập đảo ngày và tháng.
 * @returns dạng "2026-12-31", hoặc null nếu không phải ngày có thật
 */
export function docNgay(s: string): string | null {
  const m = /^(\d{1,2})[/.-](\d{1,2})[/.-](\d{4})$/.exec(s) ?? /^(\d{2})(\d{2})(\d{4})$/.exec(s)
  if (!m) return null
  const [, ngay = '', thang = '', nam = ''] = m
  const iso = `${nam}-${thang.padStart(2, '0')}-${ngay.padStart(2, '0')}`
  const d = new Date(`${iso}T00:00:00Z`)
  // 31/02 bị `Date` đẩy sang tháng 3 nên phải so lại
  return !Number.isNaN(d.getTime()) && d.toISOString().startsWith(iso) ? iso : null
}

/**
 * Đọc giờ người dùng gõ theo 24 giờ: "7:30", "07h30", "7.30" hoặc "0730".
 * Không dùng ô giờ của trình duyệt, cùng lý do với {@link docNgay}.
 * @returns dạng "07:30", hoặc null nếu không phải giờ có thật
 */
export function docGio(s: string): string | null {
  const m = /^(\d{1,2})[:.hH](\d{2})$/.exec(s) ?? /^(\d{2})(\d{2})$/.exec(s)
  if (!m) return null
  const [, gio = '', phut = ''] = m
  return Number(gio) < 24 && Number(phut) < 60 ? `${gio.padStart(2, '0')}:${phut}` : null
}

const thoiDiem = new Intl.DateTimeFormat('vi-VN', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
  timeZone: 'Asia/Ho_Chi_Minh',
})

/** Ví dụ "14:05 31/12/2026", theo giờ Việt Nam. */
export function dinhDangThoiDiem(iso: string): string {
  return thoiDiem.format(new Date(iso))
}

export function dinhDangSo(so: number): string {
  return so.toLocaleString('vi-VN')
}

function tuoi(soThang: number): string {
  const nam = Math.floor(soThang / 12)
  const thang = soThang % 12
  if (nam === 0) return `${thang} tháng`
  return thang === 0 ? `${nam} tuổi` : `${nam} tuổi ${thang} tháng`
}

/** Tuổi của một người: trẻ em ghi cả tháng, người lớn chỉ ghi năm. */
export function dinhDangTuoiHienTai(soThang: number): string {
  if (soThang === 0) return 'Dưới 1 tháng'
  return tuoi(soThang < 18 * 12 ? soThang : soThang - (soThang % 12))
}

/**
 * Ví dụ "Từ 2 tháng đến tròn 5 tuổi".
 * Ghi "tròn" vì "đến 5 tuổi" dễ hiểu nhầm là đến hết năm 5 tuổi.
 * @param den tính cả tháng này; null là không giới hạn
 */
export function dinhDangTuoi(tu: number, den: number | null): string {
  const dau = tu === 0 ? 'Từ sơ sinh' : `Từ ${tuoi(tu)}`
  if (den === null) return tu === 0 ? 'Mọi độ tuổi' : `${dau} trở lên`
  return `${dau} đến ${den % 12 === 0 && den > 0 ? 'tròn ' : ''}${tuoi(den)}`
}
