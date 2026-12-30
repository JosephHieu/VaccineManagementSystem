export const CAC_LY_DO_XUAT = ['CHUYEN_DI', 'TRA_NHA_CUNG_CAP', 'HUY'] as const

export type LyDoXuat = (typeof CAC_LY_DO_XUAT)[number]

export const TEN_LY_DO_XUAT: Record<LyDoXuat, string> = {
  CHUYEN_DI: 'Chuyển đi',
  TRA_NHA_CUNG_CAP: 'Trả nhà cung cấp',
  HUY: 'Hủy',
}
