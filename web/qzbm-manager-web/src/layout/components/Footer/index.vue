<template>
  <div class="app-footer">
    {{ `© ${COPYRIGHT.year} ${COPYRIGHT.author} ` }}
    <a href="http://beian.miit.gov.cn/" target="_blank">
      {{ COPYRIGHT.content }}
    </a>
  </div>
</template>

<script lang="ts" setup>
import { COPYRIGHT } from '@/utils/constants'
</script>

<style lang="scss" scoped>
.app-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100vw;
  height: 32px;
  font-size: 12px;
  line-height: 32px;
  text-align: center;
  background-color: #f6f6f6;
  color: gray;
  z-index: 910;

  a {
    &:hover {
      text-decoration: none;
      color: aqua;
    }
  }
}
</style>
