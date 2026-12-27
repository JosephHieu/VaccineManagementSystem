export type KetQuaKetNoi = 'da-ket-noi' | 'mat-ket-noi'

const THOI_GIAN_CHO_MS = 5000

/** Backend trả UP chỉ khi cả backend và database đều hoạt động. */
export async function kiemTraKetNoi(signal: AbortSignal): Promise<KetQuaKetNoi> {
  try {
    const phanHoi = await fetch('/api/health', {
      signal: AbortSignal.any([signal, AbortSignal.timeout(THOI_GIAN_CHO_MS)]),
    })
    if (!phanHoi.ok) return 'mat-ket-noi'
    const noiDung: unknown = await phanHoi.json()
    const hoatDong =
      typeof noiDung === 'object' &&
      noiDung !== null &&
      'status' in noiDung &&
      noiDung.status === 'UP'
    return hoatDong ? 'da-ket-noi' : 'mat-ket-noi'
  } catch {
    return 'mat-ket-noi'
  }
}
