/** Bỏ các bộ lọc đang để trống trước khi gửi lên API. */
export function boLocTrong(boLoc: object): Record<string, unknown> {
  return Object.fromEntries(Object.entries(boLoc).filter(([, v]) => v !== ''))
}
