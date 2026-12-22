import { h } from 'vue'

const colors = [
  '#e6f4ff',
  '#fffbe6',
  '#fff1f0',
  '#e6f4ff',
  '#f0f0f0',
  '#f6ffed',
]

export const labelTags = (list: string[]) => {
  const len = colors.length
  return list.map((label, index) =>
    h(
      'span',
      {
        style: {
          backgroundColor: colors[index % len],
          borderRadius: '4px',
          padding: '2px 4px',
          marginRight: '2px',
        },
      },
      label
    )
  )
}
