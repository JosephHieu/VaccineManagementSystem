import { configureStore } from '@reduxjs/toolkit'
import { baseApi } from '@/lib/baseApi'
import phienSlice from '@/lib/phienSlice'

export function createStore() {
  const store = configureStore({
    reducer: {
      [phienSlice.reducerPath]: phienSlice.reducer,
      [baseApi.reducerPath]: baseApi.reducer,
    },
    middleware: (getDefault) => getDefault().concat(baseApi.middleware),
  })
  void store.dispatch(baseApi.endpoints.khoiPhucPhien.initiate())
  return store
}

export type AppStore = ReturnType<typeof createStore>
export type RootState = ReturnType<AppStore['getState']>
export type AppDispatch = AppStore['dispatch']
