import { useId, type ComponentProps } from 'react'
import { cn } from '@/lib/cn'

interface Props extends ComponentProps<'select'> {
  nhan: string
  loi?: string
  /** `loc`: bộ lọc nằm thẳng trên nền trang. */
  kieu?: 'form' | 'loc'
}

/** Ô chọn, cùng hình thức với `Input`. */
export default function Select({ nhan, loi, kieu = 'form', className, ...select }: Props) {
  const id = useId()
  return (
    <div className={className}>
      <label
        htmlFor={id}
        className={cn('block', kieu === 'form' ? 'mb-1 font-semibold' : 'mb-0.5 text-chu-nho text-mo')}
      >
        {nhan}
        {select.required && <span aria-hidden="true"> *</span>}
      </label>
      <select
        id={id}
        aria-invalid={loi ? true : undefined}
        aria-describedby={loi ? `${id}-loi` : undefined}
        className={cn(
          'block w-full border-b-2 border-than px-3 aria-invalid:border-do aria-invalid:bg-nen-loi',
          kieu === 'form' ? 'h-13 bg-nen' : 'h-11.5 bg-giay',
        )}
        {...select}
      />
      {loi && (
        <p id={`${id}-loi`} className="mt-1 font-semibold text-do">
          {loi}
        </p>
      )}
    </div>
  )
}
