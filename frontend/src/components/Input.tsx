import { useId, type ComponentProps } from 'react'

interface Props extends ComponentProps<'input'> {
  nhan: string
  loi?: string
}

/** Ô nhập kèm nhãn và thông báo lỗi. */
export default function Input({ nhan, loi, ...input }: Props) {
  const id = useId()
  return (
    <div className="truong">
      <label htmlFor={id}>
        {nhan}
        {input.required && <span aria-hidden="true"> *</span>}
      </label>
      <input id={id} aria-invalid={loi ? true : undefined} aria-describedby={loi ? `${id}-loi` : undefined} {...input} />
      {loi && (
        <p id={`${id}-loi`} className="loi">
          {loi}
        </p>
      )}
    </div>
  )
}
