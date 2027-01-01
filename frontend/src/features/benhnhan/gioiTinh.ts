export const CAC_GIOI_TINH = ['NAM', 'NU'] as const

export type GioiTinh = (typeof CAC_GIOI_TINH)[number]

export const TEN_GIOI_TINH: Record<GioiTinh, string> = { NAM: 'Nam', NU: 'Nữ' }
