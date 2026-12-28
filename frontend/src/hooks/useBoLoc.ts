import { useSearchParams } from 'react-router-dom'

/**
 * Bộ lọc và số trang nằm trên URL, nên tải lại hay chia sẻ liên kết vẫn giữ nguyên.
 * @param cacKhoa tên các tham số lọc trên URL; tham số không có thì là chuỗi rỗng
 */
export function useBoLoc<K extends string>(...cacKhoa: K[]) {
  const [thamSo, setThamSo] = useSearchParams()
  const giaTri = Object.fromEntries(cacKhoa.map((k) => [k, thamSo.get(k) ?? ''])) as Record<K, string>
  const so = Number(thamSo.get('page'))
  const page = Number.isInteger(so) && so > 0 ? so : 0

  return {
    boLoc: { ...giaTri, page },
    dangLoc: cacKhoa.some((k) => giaTri[k] !== ''),
    /** Đổi bộ lọc thì về trang đầu. */
    loc: (moi: Partial<Record<K, string>>) => setThamSo({ ...giaTri, ...moi }),
    xoaLoc: () => setThamSo({}),
    chuyenTrang: (trang: number) => setThamSo({ ...giaTri, page: String(trang) }),
  }
}
