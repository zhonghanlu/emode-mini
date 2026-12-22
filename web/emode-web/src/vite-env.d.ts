/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'

  const vueComponent: DefineComponent<object, object, any>
  export default vueComponent
}

// declare module '@/utils/request'
declare module '@/utils/errorCode'
declare module '@/plugins/cache'
declare module '@/utils/util'
declare module '@/utils/request_abk'
declare module '@/components/SvgIcon/svgicon'
declare module '@/components/SvgIcon'
declare module '@/components/DictTag'
declare module '@/layout/index'
declare module '@/components/ParentView'
declare module '@/layout/components/InnerLink'
