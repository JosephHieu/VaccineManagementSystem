import { useState } from 'react'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import HopThoai from '@/components/HopThoai'
import OTimKiem from '@/components/OTimKiem'
import { useBoLoc } from '@/hooks/useBoLoc'
import { dinhDangSo } from '@/lib/dinhDang'
import { useDanhSachNhaCungCapQuery } from '../api'
import NhaCungCapForm from '../components/NhaCungCapForm'
import type { NhaCungCap } from '../types'

/** KHO-02, phần nhà cung cấp. */
export default function NhaCungCapPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa')
  const ketQua = useDanhSachNhaCungCapQuery(boLoc, { refetchOnMountOrArgChange: true })
  const [dangSua, setDangSua] = useState<NhaCungCap | 'MOI' | null>(null)

  return (
    <div className="max-w-180">
      <DauTrang
        tieuDe="Nhà cung cấp"
        tomTat={ketQua.data && `${dinhDangSo(ketQua.data.totalItems)} nhà cung cấp`}
      >
        <Button onClick={() => setDangSua('MOI')}>Thêm nhà cung cấp</Button>
      </DauTrang>
      <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong', className: 'mb-3' })}>
        Về tồn kho
      </Link>
      <OTimKiem className="mb-5" nhan="Tìm theo tên" tuKhoa={boLoc.tuKhoa} onTim={(tuKhoa) => loc({ tuKhoa })} />
      <DanhSachTrang
        ketQua={ketQua}
        donVi="nhà cung cấp"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Bấm “Thêm nhà cung cấp” để nhập được lô đầu tiên."
      >
        {(items) => (
          <ul className="grid gap-0.5">
            {items.map((n) => (
              <li
                key={n.maNhaCungCap}
                className="flex flex-wrap items-center justify-between gap-x-5 bg-giay px-4 pt-3 pb-1 md:flex-nowrap md:py-3"
              >
                <div className="min-w-0 wrap-anywhere">
                  <p className="text-chu-dam">{n.tenNhaCungCap}</p>
                  <p className="text-chu-nho text-mo empty:hidden">
                    {[n.sdt, n.email, n.diaChi].filter(Boolean).join(' · ')}
                  </p>
                </div>
                <Button
                  kieu="dong"
                  co="dong"
                  className="shrink-0 max-md:w-full"
                  aria-label={`Sửa ${n.tenNhaCungCap}`}
                  onClick={() => setDangSua(n)}
                >
                  Sửa
                </Button>
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
      <HopThoai
        mo={dangSua !== null}
        onDong={() => setDangSua(null)}
        tieuDe={dangSua === 'MOI' ? 'Thêm nhà cung cấp' : 'Sửa nhà cung cấp'}
      >
        <NhaCungCapForm cu={dangSua === 'MOI' ? undefined : (dangSua ?? undefined)} onDong={() => setDangSua(null)} />
      </HopThoai>
    </div>
  )
}
