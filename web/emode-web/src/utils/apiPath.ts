/**
 * 拼接动态路由
 * path: 路由
 * fieldNames: 对象obj的属性名称, 按拼接路由的属性将对应的属性按顺序放入数组中
 * obj: 参数对象
 * isDel: 删除obj在fieldNames中的属性， 默认为true
 */
export const dynamicPathParams = <T>(
  path: string,
  fieldNames: (keyof T)[],
  obj: T,
  isDel: boolean = true
): [string, T] => {
  if (!path || !fieldNames?.length || !obj) {
    return ['', obj]
  }

  const values: string[] = []
  fieldNames.forEach((filedName) => values.push(String(obj[filedName])))

  const cObj: T = JSON.parse(JSON.stringify(obj))
  if (isDel) {
    fieldNames.forEach((filedName) => delete cObj[filedName])
  }

  return [`${path}${values.join('/')}`, isDel ? cObj : obj]
}
