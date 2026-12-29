import type { FetchArgs } from '@reduxjs/toolkit/query/react'
import type { LoiApi } from './loiApi'
import type { PageResponse } from './pageResponse'

type KetQua = { data?: unknown; error?: LoiApi }
type Goi = (args: FetchArgs) => KetQua | PromiseLike<KetQua>

/** Cho ô chọn: tải lần lượt mọi trang, để không âm thầm thiếu lựa chọn. */
export async function taiMoiTrang<T>(goi: Goi, url: string): Promise<{ data: T[] } | { error: LoiApi }> {
  const tatCa: T[] = []
  for (let page = 0; ; page++) {
    const kq = await goi({ url, params: { page, size: 100 } })
    if (kq.error) return { error: kq.error }
    const trang = kq.data as PageResponse<T>
    tatCa.push(...trang.items)
    if (page + 1 >= trang.totalPages) return { data: tatCa }
  }
}
