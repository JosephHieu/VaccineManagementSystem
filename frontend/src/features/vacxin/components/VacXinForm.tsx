import { zodResolver } from '@hookform/resolvers/zod'
import { TriangleAlert } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { cn } from '@/lib/cn'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { useTatCaLoaiQuery } from '@/lib/loaiVacXinApi'
import { thanhLoiApi } from '@/lib/loiApi'
import { vacXinSchema } from '../schemas'
import type { LoaiVacXin, VacXin, VacXinFormValues, VacXinInput } from '../types'

interface Props {
  tieuDe: string
  nutGui: string
  /** Có khi sửa. */
  cu?: VacXin
  dangGui: boolean
  loi: unknown
  /** Trả về lỗi nếu có, để gắn vào từng ô. */
  onGui: (v: VacXinInput) => Promise<unknown>
}

function giaTriDau(cu?: VacXin): VacXinFormValues {
  return {
    tenVacXin: cu?.tenVacXin ?? '',
    maLoaiVacXin: cu?.loaiVacXin.maLoaiVacXin ?? '',
    phongNguaBenh: cu?.phongNguaBenh ?? '',
    hamLuong: cu?.hamLuong ?? '',
    tuoiToiThieuThang: cu?.tuoiToiThieuThang.toString() ?? '',
    tuoiToiDaThang: cu?.tuoiToiDaThang?.toString() ?? '',
    doTuoiTiemChung: cu?.doTuoiTiemChung ?? '',
    dieuKienBaoQuan: cu?.dieuKienBaoQuan ?? '',
    donGia: cu?.donGia.toLocaleString('vi-VN') ?? '',
  }
}

/** TC-01: dùng cho cả thêm và sửa. Chờ có danh sách loại rồi mới hiện form. */
export default function VacXinForm(p: Props) {
  const [luc] = useState(() => Date.now())
  const { data, error, refetch, fulfilledTimeStamp = 0 } = useTatCaLoaiQuery(undefined, {
    refetchOnMountOrArgChange: true,
  })
  // Chờ danh sách tải từ lúc mở form, không dùng bản cũ trong cache. Các lần tải lại sau đó thì không gỡ form ra
  const daMoi = fulfilledTimeStamp >= luc
  // Form đã hiện thì không gỡ ra nữa, kể cả khi hết loại, để không mất dữ liệu đang nhập
  const [daHienForm, setDaHienForm] = useState(false)
  if (!daHienForm && daMoi && data && data.length > 0) setDaHienForm(true)
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe={p.tieuDe} tomTat={p.cu && `Mã ${p.cu.maHienThi}`} />
      {data && daMoi ? (
        daHienForm || data.length > 0 ? (
          <BieuMau {...p} cacLoai={data} thieuLoai={<ThieuLoai taiLai={() => void refetch()} loi={error} />} />
        ) : (
          <Phieu>
            <h2 className="text-muc-lon">Chưa có loại vắc xin nào</h2>
            <p>Mỗi vắc xin phải thuộc một loại. Hãy thêm loại trước.</p>
            <Link to="/tai-chinh/vac-xin/loai" className={kieuNut({ className: 'justify-self-start' })}>
              Đến trang loại vắc xin
            </Link>
          </Phieu>
        )
      ) : error ? (
        <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
      ) : (
        <DangTai />
      )}
    </div>
  )
}

/** Mở trang loại ở tab mới, vì rời trang này là mất dữ liệu đang nhập. */
function ThieuLoai({ taiLai, loi }: { taiLai: () => void; loi: unknown }) {
  return (
    <div role="status" className="flex gap-3 bg-lien-vang px-4 py-3">
      <TriangleAlert aria-hidden="true" className="mt-0.5 size-5 shrink-0" />
      <div className="min-w-0">
        <p className="font-semibold">Chưa có loại vắc xin</p>
        <p>Thêm một loại ở tab mới, rồi quay lại đây và tải lại danh sách. Dữ liệu bạn đã nhập vẫn còn.</p>
        <div className="my-2 flex flex-wrap items-center gap-x-5 gap-y-2">
          <Link
            to="/tai-chinh/vac-xin/loai"
            target="_blank"
            className={cn(kieuNut({ kieu: 'dong', co: 'dong' }), 'text-muc not-disabled:hover:text-muc')}
          >
            Đến trang loại vắc xin (tab mới)
          </Link>
          <Button type="button" kieu="phuTrenGiayMau" onClick={taiLai}>
            Tải lại danh sách loại
          </Button>
        </div>
        <ThongBaoLoi loi={loi} />
      </div>
    </div>
  )
}

interface BieuMauProps extends Props {
  cacLoai: LoaiVacXin[]
  /** Hiện thay danh sách loại khi không còn loại nào. */
  thieuLoai: ReactNode
}

function BieuMau({ nutGui, cu, dangGui, loi, onGui, cacLoai, thieuLoai }: BieuMauProps) {
  const form = useForm({ resolver: zodResolver(vacXinSchema), defaultValues: giaTriDau(cu) })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) {
      const loiApi = thanhLoiApi(loiMoi)
      // Loại này sắp biến khỏi danh sách; bỏ chọn để không gửi lại
      if (loiApi.code === 'LOAI_VAC_XIN_CHUA_DUNG') form.setValue('maLoaiVacXin', '')
      ganLoiVaoForm(loiApi, form, [
        'tenVacXin',
        'maLoaiVacXin',
        'phongNguaBenh',
        'hamLuong',
        'tuoiToiThieuThang',
        'tuoiToiDaThang',
        'doTuoiTiemChung',
        'dieuKienBaoQuan',
        'donGia',
      ])
    }
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Phieu
        chan={
          <>
            <Button disabled={dangGui}>{nutGui}</Button>
            <Link to="/tai-chinh/vac-xin" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Hủy
            </Link>
          </>
        }
      >
        <ThongBaoLoi loi={loi} />
        <Input nhan="Tên vắc xin" required loi={errors.tenVacXin?.message} {...register('tenVacXin')} />
        {cacLoai.length === 0 && thieuLoai}
        <Select nhan="Loại vắc xin" required loi={errors.maLoaiVacXin?.message} {...register('maLoaiVacXin')}>
          <option value="">Chọn loại</option>
          {cacLoai.map((l) => (
            <option key={l.maLoaiVacXin} value={l.maLoaiVacXin}>
              {l.tenLoaiVacXin}
            </option>
          ))}
        </Select>
        <Input nhan="Bệnh phòng ngừa" required loi={errors.phongNguaBenh?.message} {...register('phongNguaBenh')} />
        <Input nhan="Hàm lượng" loi={errors.hamLuong?.message} {...register('hamLuong')} />
        <Input
          nhan="Giá một liều (đồng, 0 là miễn phí)"
          inputMode="numeric"
          required
          loi={errors.donGia?.message}
          {...register('donGia')}
        />
        <fieldset className="grid gap-5 border-t-2 border-dashed border-ke pt-5 md:grid-cols-2">
          <legend className="float-left font-tieu-de text-muc-lon font-semibold md:col-span-2">Độ tuổi tiêm</legend>
          <p className="text-chu-nho text-mo md:col-span-2">
            Tính theo số tháng tuổi, gồm cả tháng đầu và tháng cuối. Bỏ trống tuổi tối đa nếu không giới hạn.
          </p>
          <Input
            nhan="Tối thiểu (tháng)"
            inputMode="numeric"
            required
            loi={errors.tuoiToiThieuThang?.message}
            {...register('tuoiToiThieuThang')}
          />
          <Input
            nhan="Tối đa (tháng)"
            inputMode="numeric"
            loi={errors.tuoiToiDaThang?.message}
            {...register('tuoiToiDaThang')}
          />
          <Input
            className="md:col-span-2"
            nhan="Cách ghi cho khách (bỏ trống thì tự ghi)"
            loi={errors.doTuoiTiemChung?.message}
            {...register('doTuoiTiemChung')}
          />
        </fieldset>
        <Input
          nhan="Điều kiện bảo quản"
          loi={errors.dieuKienBaoQuan?.message}
          {...register('dieuKienBaoQuan')}
        />
      </Phieu>
    </form>
  )
}
