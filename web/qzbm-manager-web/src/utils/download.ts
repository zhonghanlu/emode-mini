export const downloadByUrl = (url: string, name?: string) => {
  if (!url) {
    return
  }
  const aEle = document.createElement<'a'>('a')
  const paths = url.split('/')
  aEle.href = url
  aEle.target = '_blank'
  aEle.download = name || paths[paths.length - 1]
  document.body.append(aEle)
  aEle.click()
  aEle.remove()
}

export const downLoadByFetch = (url: string, name?: string) => {
  fetch(url, {
    method: 'get',
    mode: 'cors',
  })
    .then((res: any) => res.blob())
    .then((blob: Blob) => {
      downloadByUrl(window.URL.createObjectURL(blob), name)
    })
}
