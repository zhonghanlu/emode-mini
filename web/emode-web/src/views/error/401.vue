<template>
  <div class="errPage-container">
    <a-button icon="arrow-left" class="pan-back-btn" @click="back">
      返回
    </a-button>
    <a-row>
      <a-col :span="12">
        <h1 class="text-jumbo text-ginormous">401错误!</h1>
        <h2>您没有访问权限！</h2>
        <h6>对不起，您没有访问权限，请不要进行非法操作！您可以返回主页面</h6>
        <ul class="list-unstyled">
          <li class="link-type">
            <router-link to="/">回首页</router-link>
          </li>
        </ul>
      </a-col>
      <a-col :span="12">
        <img
          :src="errGif"
          width="313"
          height="428"
          alt="Girl has dropped her ice cream."
        />
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { getCurrentInstance, ref } from 'vue'
import errImage from '@/assets/401_images/401.gif'

const { proxy } = getCurrentInstance()

const errGif = ref(`${errImage}?${+new Date()}`)

function back() {
  if (proxy.$route.query.noGoBack) {
    proxy.$router.push({ path: '/' })
  } else {
    proxy.$router.go(-1)
  }
}
</script>

<style lang="scss" scoped>
.errPage-container {
  margin: 100px auto;
  width: 800px;
  max-width: 100%;

  .pan-back-btn {
    border: none !important;
    background: #008489;
    color: #fff;
  }

  .pan-gif {
    display: block;
    margin: 0 auto;
  }

  .pan-img {
    display: block;
    margin: 0 auto;
    width: 100%;
  }

  .text-jumbo {
    font-size: 60px;
    font-weight: 700;
    color: #484848;
  }

  .list-unstyled {
    font-size: 14px;

    li {
      padding-bottom: 5px;
    }

    a {
      text-decoration: none;
      color: #008489;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}
</style>
