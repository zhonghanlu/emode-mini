const { VITE_APP_FILE_PREFIX } = import.meta.env

/** 文件访问路径前缀 */
export const filePrefix = VITE_APP_FILE_PREFIX

/** 根据后缀名判断是否是图片 */
export const isImage = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const suffix = `(bmp|jpg|png|tif|gif|pcx|tga|exif|fpx|svg|psd|cdr|pcd|dxf|ufo|eps|ai|raw|WMF|webp|jpeg)`
  const regular = new RegExp(`.*\.${suffix}$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是PDF */
export const isPdf = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const regular = new RegExp(`.*\.pdf$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是Text */
export const isText = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const regular = new RegExp(`.*\.txt$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是PPT */
export const isPpt = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const suffix = `(ppt|pps|pot|ppa|pptx)`
  const regular = new RegExp(`.*\.${suffix}$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是word */
export const isWord = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const suffix = `(doc|docx)`
  const regular = new RegExp(`.*\.${suffix}$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是excel */
export const isExcel = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const suffix = `(xls|xlsx)`
  const regular = new RegExp(`.*\.${suffix}$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是压缩文件 */
export const isZip = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const suffix = `(zip|rar|7z|tgz)`
  const regular = new RegExp(`.*\.${suffix}$`, 'i')
  return regular.test(fileName)
}

/** 根据后缀名判断是否是Markdown */
export const isMarkdown = (fileName: string | undefined | null) => {
  if (!fileName) {
    return false
  }
  const regular = new RegExp(`.*\.md$`, 'i')
  return regular.test(fileName)
}

export const fillPath = (path: string) => {
  if (!path) {
    return ''
  }

  return path.startsWith('http') ? path : `${filePrefix}${path}`
}
