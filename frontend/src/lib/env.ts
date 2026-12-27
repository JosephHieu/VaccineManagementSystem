import { z } from 'zod'

// Biến VITE_* nằm trong file gửi tới trình duyệt: không đặt bí mật ở đây
const envSchema = z.object({
  /** Chỉ nhận đường dẫn cùng địa chỉ với trang web: dev qua proxy của Vite, prod qua reverse proxy. */
  VITE_API_URL: z
    .string()
    .regex(/^(\/[\w-]+)+$/, 'phải là đường dẫn như /api/v1')
    .default('/api/v1'),
})

export function docEnv(bien: unknown) {
  const kq = envSchema.safeParse(bien)
  if (!kq.success) {
    const loi = kq.error.issues.map((i) => `${i.path.join('.')}: ${i.message}`).join('; ')
    throw new Error(`Cấu hình frontend sai. ${loi}`)
  }
  return { apiUrl: kq.data.VITE_API_URL }
}

export const env = docEnv(import.meta.env)
