<template>
  <Viewer :value="value" :plugins="plugins" />
</template>

<script setup lang="ts">
import gfm from '@bytemd/plugin-gfm'
import highlight from '@bytemd/plugin-highlight'
import { Viewer } from '@bytemd/vue-next'
import { withDefaults, defineProps } from 'vue'
import type { BytemdPlugin } from 'bytemd'

/**
 * 自定义图片大小和位置插件
 * 支持语法:
 * - ![alt](url =widthxheight) 设置图片宽高
 * - ![alt](url#pic_center) 设置图片居中
 * - ![alt](url#pic_left) 设置图片左对齐
 * - ![alt](url#pic_right) 设置图片右对齐
 * - 可组合使用: ![alt](url "title"#pic_center =200x200)
 */
const imageWidthPlugin = (): BytemdPlugin => {
  return {
    remark: (processor) => {
      return processor.use(() => {
        return (tree) => {
          const visit = (node: any) => {
            if (node.type === 'image') {
              let url = node.url || ''
              let align = ''
              let width = ''
              let height = ''

              // 提取位置信息 (#pic_center, #pic_left, #pic_right)
              const alignMatch = url.match(/#pic_(center|left|right)/)
              if (alignMatch) {
                align = alignMatch[1]
                url = url.replace(/#pic_(center|left|right)/, '')
              }

              // 提取尺寸信息 (=widthxheight 或 =width)
              const sizeMatch = url.match(/\s*=\s*(\d+)(?:x(\d+))?/)
              if (sizeMatch) {
                width = sizeMatch[1]
                height = sizeMatch[2] || sizeMatch[1] // 如果只有宽度,高度等于宽度
                url = url.replace(/\s*=\s*\d+(?:x\d+)?/, '')
              }

              // 清理 URL
              node.url = url.trim()

              // 将样式信息存储在 data 中,供rehype 阶段使用
              if (!node.data) {
                node.data = {}
              }
              if (!node.data.hProperties) {
                node.data.hProperties = {}
              }

              if (width) {
                node.data.hProperties.width = width
              }
              if (height) {
                node.data.hProperties.height = height
              }
              if (align) {
                node.data.hProperties['data-align'] = align
              }
            }

            if (node.children) {
              node.children.forEach(visit)
            }
          }

          visit(tree)
        }
      })
    },
    rehype: (processor) => {
      return processor.use(() => {
        return (tree) => {
          const visit = (node: any) => {
            if (node.type === 'element' && node.tagName === 'img') {
              const align = node.properties?.['data-align']

              if (align) {
                const styleMap: Record<string, string> = {
                  center: 'display: block; margin: 0 auto;',
                  left: 'float: left; margin-right: 10px;',
                  right: 'float: right; margin-left: 10px;',
                }
                const existingStyle = node.properties.style || ''
                node.properties.style = existingStyle
                  ? `${existingStyle} ${styleMap[align]}`
                  : styleMap[align]

                // 删除临时属性
                delete node.properties['data-align']
              }
            }

            if (node.children) {
              node.children.forEach(visit)
            }
          }

          visit(tree)
        }
      })
    },
  }
}

/**
 * 定义组件属性类型
 */
interface Props {
  value: string
}

const plugins = [
  gfm(),
  highlight(),
  imageWidthPlugin(),
  // Add more plugins here
]

/**
 * 给组件指定初始值
 */
withDefaults(defineProps<Props>(), {
  value: () => '',
})
</script>

<style></style>
