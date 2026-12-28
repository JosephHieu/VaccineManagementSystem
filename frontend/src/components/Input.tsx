import { useId, useState, type ComponentProps } from 'react'
import { cn } from '@/lib/cn'

interface Props extends ComponentProps<'input'> {
  nhan: string
  loi?: string
  /** `loc`: ô tìm và bộ lọc nằm thẳng trên nền trang. */
  kieu?: 'form' | 'loc'
}

/** Ô nhập kèm nhãn và thông báo lỗi. Ô mật khẩu có nút hiện, ẩn. */
export default function Input({ nhan, loi, kieu = 'form', type, className, ...input }: Props) {
  const id = useId()
  const [hienMatKhau, setHienMatKhau] = useState(false)
  const laMatKhau = type === 'password'
  return (
    <div className={className}>
      <label
        htmlFor={id}
        className={cn('block', kieu === 'form' ? 'mb-1 font-semibold' : 'mb-0.5 text-chu-nho text-mo')}
      >
        {nhan}
        {input.required && <span aria-hidden="true"> *</span>}
      </label>
      <div className="relative">
        <input
          id={id}
          type={laMatKhau && hienMatKhau ? 'text' : type}
          aria-invalid={loi ? true : undefined}
          aria-describedby={loi ? `${id}-loi` : undefined}
          className={cn(
            'block w-full border-b-2 border-than px-3 read-only:border-ke read-only:text-mo aria-invalid:border-do aria-invalid:bg-nen-loi',
            kieu === 'form' ? 'h-13 bg-nen' : 'h-11.5 bg-giay',
            laMatKhau && 'pr-18',
          )}
          {...input}
        />
        {laMatKhau && (
          <button
            type="button"
            className="absolute top-1 right-1 h-11 min-w-15 font-semibold text-than"
            aria-label={hienMatKhau ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
            aria-controls={id}
            onClick={() => setHienMatKhau(!hienMatKhau)}
          >
            {hienMatKhau ? 'Ẩn' : 'Hiện'}
          </button>
        )}
      </div>
      {loi && (
        <p id={`${id}-loi`} className="mt-1 font-semibold text-do">
          {loi}
        </p>
      )}
    </div>
  )
}
