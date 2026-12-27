export interface PageResponse<T> {
  items: T[]
  /** Tính từ 0. */
  page: number
  size: number
  totalItems: number
  totalPages: number
}
