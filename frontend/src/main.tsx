import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import Providers from '@/app/providers'
import AppRoutes from '@/app/router'
import { createStore } from '@/app/store'
import './index.css'

const root = document.getElementById('root')
if (!root) throw new Error('Không tìm thấy phần tử #root')

createRoot(root).render(
  <StrictMode>
    <Providers store={createStore()}>
      <BrowserRouter>
        <AppRoutes />
      </BrowserRouter>
    </Providers>
  </StrictMode>,
)
