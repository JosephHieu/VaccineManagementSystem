import type { ReactNode } from 'react'
import { Provider } from 'react-redux'
import KhoiPhucPhien from './KhoiPhucPhien'
import type { AppStore } from './store'

export default function Providers({ store, children }: { store: AppStore; children: ReactNode }) {
  return (
    <Provider store={store}>
      <KhoiPhucPhien>{children}</KhoiPhucPhien>
    </Provider>
  )
}
