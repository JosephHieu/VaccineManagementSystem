import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { useTatCaLoaiQuery } from '../api'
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
  const { data, error, refetch } = useTatCaLoaiQuery()
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe={p.tieuDe} tomTat={p.cu && `Mã ${p.cu.maHienThi}`} />
      {data ? (
        data.length > 0 ? (
          <BieuMau {...p} cacLoai={data} />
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

function BieuMau({ nutGui, cu, dangGui, loi, onGui, cacLoai }: Props & { cacLoai: LoaiVacXin[] }) {
  const form = useForm({ resolver: zodResolver(vacXinSchema), defaultValues: giaTriDau(cu) })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const loiMoi = await onGui(v)
    if (loiMoi) {
      ganLoiVaoForm(thanhLoiApi(loiMoi), form, [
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
