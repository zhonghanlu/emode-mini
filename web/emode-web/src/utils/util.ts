/**
 * 通用js方法封装处理
 */

import { IntentionTimeEnum } from '@/utils/constants'
import Decimal from 'decimal.js'

/**
 * 参数处理
 * @param {*} params  参数
 */
export const tansParams = (params: object): string => {
  let result = ''
  Object.keys(params).forEach((propName) => {
    const value = params[propName]
    const part = `${encodeURIComponent(propName)}=`
    if (value !== null && value !== '' && typeof value !== 'undefined') {
      if (typeof value === 'object') {
        Object.keys(value).forEach((key) => {
          if (
            value[key] !== null &&
            value[key] !== '' &&
            typeof value[key] !== 'undefined'
          ) {
            const encodeParams = encodeURIComponent(`${propName}[${key}]`)
            const subPart = `${encodeParams}=`
            result += `${subPart}${encodeURIComponent(value[key])}&`
          }
        })
      } else {
        result += `${part}${encodeURIComponent(value)}&`
      }
    }
  })
  return result
}

// 返回项目路径
export const getNormalPath = (p: string): string => {
  if (p.length === 0 || !p || p === 'undefined') {
    return p
  }
  const res = p.replace('//', '/')
  if (res[res.length - 1] === '/') {
    return res.slice(0, res.length - 1)
  }
  return res
}

// 验证是否为blob格式
export const blobValidate = (data: { type: string }): boolean => {
  return data.type !== 'application/json'
}
/** 拆分意向时间 */
export const handleIntentionCurTime = (
  intention: IntentionTimeEnum
): string[] => {
  return intention.replace('y_', 'y-').split('-')
}

export const formatPrice = (num: number | string | null | undefined) => {
  if (!num) {
    return 0
  }
  let _num = 0
  if (typeof num === 'string') {
    _num = Number(num)
  } else if (typeof num === 'number') {
    _num = num
  }

  if (isNaN(_num)) {
    return 0
  }

  return Decimal(_num).dividedBy(Decimal(10000)).toNumber()
}

export const num10000 = (num: number) => {
  if (!num) {
    return 0
  }
  let _num = 0
  if (typeof num === 'string') {
    _num = Number(num)
  } else if (typeof num === 'number') {
    _num = num
  }

  if (isNaN(_num)) {
    return 0
  }

  return Decimal(_num).times(Decimal(10000)).toNumber()
}

/**
 * 时间格式化函数
 * @param date Date对象或时间戳
 * @param format 格式化字符串，如 'YYYY-MM-DD HH:mm:ss'
 * @returns 格式化后的时间字符串
 */
export const formatDate = (
  date: Date | number | string,
  format = 'YYYY-MM-DD HH:mm:ss'
): string => {
  let d: Date

  // 处理不同类型的输入
  if (date instanceof Date) {
    d = date
  } else if (typeof date === 'number') {
    // 如果是数字，假设是时间戳（毫秒）
    d = new Date(date)
  } else if (typeof date === 'string') {
    // 如果是字符串，尝试解析
    d = new Date(date)
  } else {
    return ''
  }

  // 检查日期是否有效
  if (isNaN(d.getTime())) {
    return ''
  }

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace(/YYYY/g, String(year))
    .replace(/MM/g, month)
    .replace(/DD/g, day)
    .replace(/HH/g, hours)
    .replace(/mm/g, minutes)
    .replace(/ss/g, seconds)
}
