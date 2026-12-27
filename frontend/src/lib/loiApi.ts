export interface LoiApi {
  /** HTTP status, hoặc 0 khi không gọi được máy chủ. */
  status: number
  code: string
  message: string
  errors: { field: string; message: string }[]
  requestId?: string
}

const LOI_CHUNG = 'Không thực hiện được. Hãy thử lại sau'

function laDoiTuong(x: unknown): x is Record<string, unknown> {
  return typeof x === 'object' && x !== null
}

function chuoi(x: unknown): string | undefined {
  return typeof x === 'string' ? x : undefined
}

/** Đọc lỗi từ nội dung ApiResponse; nội dung lạ (ví dụ lỗi của proxy) thì dùng thông báo chung. */
export function docLoiApi(status: number, noiDung: unknown): LoiApi {
  const o = laDoiTuong(noiDung) ? noiDung : {}
  const errors = Array.isArray(o.errors) ? o.errors : []
  return {
    status,
    code: chuoi(o.code) ?? 'UNKNOWN',
    message: chuoi(o.message) ?? LOI_CHUNG,
    errors: errors.filter(laDoiTuong).map((e) => ({ field: chuoi(e.field) ?? '', message: chuoi(e.message) ?? '' })),
    requestId: chuoi(o.requestId),
  }
}

/** Lỗi mà hook của RTK Query trả về: LoiApi, hoặc SerializedError khi code frontend ném lỗi. */
export function thanhLoiApi(e: unknown): LoiApi {
  if (laDoiTuong(e) && typeof e.status === 'number' && Array.isArray(e.errors)) return docLoiApi(e.status, e)
  return docLoiApi(0, null)
}
