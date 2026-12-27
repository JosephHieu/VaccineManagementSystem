import type { FieldValues, Path, UseFormReturn } from 'react-hook-form'
import type { LoiApi } from './loiApi'

/** Gắn lỗi backend vào đúng ô nhập. Lỗi của ô không có trong form vẫn nằm ở thông báo chung. */
export function ganLoiVaoForm<T extends FieldValues, C, O>(loi: LoiApi, form: UseFormReturn<T, C, O>, cacO: Path<T>[]) {
  for (const { field, message } of loi.errors) {
    const o = cacO.find((ten) => ten === field)
    if (o) form.setError(o, { type: 'server', message })
  }
}
