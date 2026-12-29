import { useForm } from 'react-hook-form'
import ChonLoai from '@/components/ChonLoai'
import Input from '@/components/Input'
import OTimKiem from '@/components/OTimKiem'
import Select from '@/components/Select'
import { useTatCaNuocSanXuatQuery } from '../api'
import type { BoLocTonKho as BoLoc } from '../types'

interface Props {
  boLoc: BoLoc
  loc: (moi: Partial<Omit<BoLoc, 'page'>>) => void
}

export default function BoLocTonKho({ boLoc, loc }: Props) {
  return (
    <div className="mb-5 grid grid-cols-2 items-start gap-3 md:grid-cols-3">
      <OTimKiem
        className="col-span-full"
        nhan="Tìm theo tên, mã, bệnh hoặc số lô"
        tuKhoa={boLoc.tuKhoa}
        onTim={(tuKhoa) => loc({ tuKhoa })}
      />
      <ChonLoai maLoai={boLoc.maLoai} onChon={(maLoai) => loc({ maLoai })} />
      <ChonNuoc nuoc={boLoc.nuocSanXuat} onChon={(nuocSanXuat) => loc({ nuocSanXuat })} />
      <OTuoi tuoiThang={boLoc.tuoiThang} onLoc={(tuoiThang) => loc({ tuoiThang })} />
    </div>
  )
}

function ChonNuoc({ nuoc, onChon }: { nuoc: string; onChon: (nuoc: string) => void }) {
  const { data, isError } = useTatCaNuocSanXuatQuery(undefined, { refetchOnMountOrArgChange: true })
  return (
    <Select
      kieu="loc"
      nhan="Nơi sản xuất"
      disabled={!data}
      value={data?.includes(nuoc) ? nuoc : ''}
      onChange={(e) => onChon(e.target.value)}
    >
      <option value="">{isError ? 'Không tải được' : 'Tất cả'}</option>
      {data?.map((n) => (
        <option key={n} value={n}>
          {n}
        </option>
      ))}
    </Select>
  )
}

/** Lọc khi nhấn Enter hoặc rời ô, không lọc theo từng phím. */
function OTuoi({ tuoiThang, onLoc }: { tuoiThang: string; onLoc: (tuoiThang: string) => void }) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ values: { tuoiThang } })
  const khiLoc = handleSubmit((v) => {
    const moi = v.tuoiThang.trim()
    if (moi !== tuoiThang) onLoc(moi)
  })
  return (
    <form className="col-span-2 md:col-span-1" noValidate onSubmit={(e) => void khiLoc(e)}>
      <Input
        kieu="loc"
        nhan="Tiêm được ở tuổi (tháng)"
        inputMode="numeric"
        autoComplete="off"
        loi={errors.tuoiThang?.message}
        {...register('tuoiThang', {
          pattern: { value: /^\s*\d{0,4}\s*$/, message: 'Nhập số tháng' },
          onBlur: () => void khiLoc(),
        })}
      />
    </form>
  )
}
