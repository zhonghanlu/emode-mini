import { sm2 } from 'sm-crypto'

const { VITE_APP_SM2_PUBLIC_KEY, VITE_APP_SM2_CIPHER_MODE } = import.meta.env

/** sm2 加密 */
export const crypto = (str: string): string => {
  if (!str) {
    return ''
  }
  return sm2.doEncrypt(str, VITE_APP_SM2_PUBLIC_KEY, VITE_APP_SM2_CIPHER_MODE)
}
