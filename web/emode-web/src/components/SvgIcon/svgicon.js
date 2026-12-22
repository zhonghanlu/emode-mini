import * as components from '@ant-design/icons-vue'

export default {
  install: (app) => {
    const keys = Object.keys(components)
    keys.forEach((item) => {
      const componentConfig = components[item]
      app.component(componentConfig.name, componentConfig)
    })
  },
}
