import { useForm } from 'react-hook-form'
import { cn } from '@/lib/cn'
import Button from './Button'
import Input from './Input'

interface Props {
  /** Nêu rõ tìm được theo gì, ví dụ "Tìm theo mã, tên hoặc bệnh". */
  nhan: string
  tuKhoa: string
  onTim: (tuKhoa: string) => void
  className?: string
  /** 'off' khi từ khóa là thông tin cá nhân, để trình duyệt không nhớ và gợi ý cho người dùng máy sau. */
  autoComplete?: 'off'
}

export default function OTimKiem({ nhan, tuKhoa, onTim, className, autoComplete }: Props) {
  const { register, handleSubmit } = useForm({ values: { tuKhoa } })
  const khiTim = handleSubmit((v) => onTim(v.tuKhoa.trim()))
  return (
    <form className={cn('flex items-end gap-2', className)} role="search" onSubmit={(e) => void khiTim(e)}>
      <Input
        kieu="loc"
        type="search"
        className="min-w-0 grow"
        nhan={nhan}
        autoComplete={autoComplete}
        {...register('tuKhoa')}
      />
      <Button kieu="phu">Tìm</Button>
    </form>
  )
}
