import { message as Message } from 'ant-design-vue'

const [message, contextHolder] = Message.useMessage()

export { message, contextHolder }

export const messageError = (content: string, duration: number = 5000) => {
  const key = Math.random().toString()

  message.error({
    content,
    duration,
    key,
  })

  let timer: any = setTimeout(() => {
    clearTimeout(timer)
    timer = null

    message.destroy(key)
  }, duration)
}
