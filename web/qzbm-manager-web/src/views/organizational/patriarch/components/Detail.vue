<template>
  <div class="patriarch-detail">
    <a-form :labelCol="FOMR_ITEM_LABEL_COL" :wrapperCol="FOMR_ITEM_WRAPPER_COL">
      <a-row>
        <a-col :span="12">
          <a-form-item label="头像">
            <UserAvatar
              :default-avatar-url="filePrefix + dataInfo?.patAvatarUrl"
              :readonly="true"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="姓名">
            <span>{{ dataInfo?.patName }}</span>
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="手机号">
            <span>{{ dataInfo?.patPhone }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="微信">
            <span>{{ dataInfo?.patWx }}</span>
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="地址"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <span>{{ dataInfo?.patAddress }}</span>
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { Patriarch } from '@/api/organizational/patriarch/patriarch.d'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import UserAvatar from '@/views/system/user/profile/userAvatar.vue'

interface PropsType {
  dataInfo?: Patriarch
}

withDefaults(defineProps<PropsType>(), {
  dataInfo: undefined,
})
</script>

<style lang="scss" scoped></style>
