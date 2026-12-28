const tien = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' })

/** Ví dụ "1.500.000 ₫"; 0 là miễn phí (Q15). */
export function dinhDangTien(soDong: number): string {
  return soDong === 0 ? 'Miễn phí' : tien.format(soDong)
}

function tuoi(soThang: number): string {
  const nam = Math.floor(soThang / 12)
  const thang = soThang % 12
  if (nam === 0) return `${thang} tháng`
  return thang === 0 ? `${nam} tuổi` : `${nam} tuổi ${thang} tháng`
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
