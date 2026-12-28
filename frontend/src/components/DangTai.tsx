/** Khối chờ theo hình danh sách. */
export default function DangTai() {
  return (
    <div role="status" className="grid gap-0.5">
      <span className="sr-only">Đang tải…</span>
      {['w-3/5', 'w-2/5', 'w-1/2', 'w-1/3'].map((rong) => (
        <div key={rong} className="bg-giay p-5">
          <div className={`h-5 bg-nen ${rong}`} />
        </div>
      ))}
    </div>
  )
}
