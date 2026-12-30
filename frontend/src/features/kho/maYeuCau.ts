// Mã yêu cầu của lần xuất đã gửi mà có thể chưa nhận được kết quả. Giữ qua F5 và khi rời trang rồi quay lại,
// để nhập lại cùng một lần xuất thì backend nhận ra. Chỉ là UUID, không chứa nội dung phiếu.
const khoa = (maNguoi: string, maLo: string) => `xuat-kho:${maNguoi}:${maLo}`

export function docMaDaGui(maNguoi: string, maLo: string): string | null {
  return sessionStorage.getItem(khoa(maNguoi, maLo))
}

export function nhoMaDaGui(maNguoi: string, maLo: string, maYeuCau: string) {
  sessionStorage.setItem(khoa(maNguoi, maLo), maYeuCau)
}

export function quenMaDaGui(maNguoi: string, maLo: string) {
  sessionStorage.removeItem(khoa(maNguoi, maLo))
}
