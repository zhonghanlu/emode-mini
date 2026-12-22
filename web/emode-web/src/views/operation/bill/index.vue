<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="时间范围">
          <a-range-picker
            v-model:value="searchForm.datetime"
            show-time
            format="YYYY-MM-DD HH:mm:ss"
            :placeholder="['开始时间', '结束时间']"
            @change="handleDatetimeChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft></template>
    <div class="bill-page">
      <div class="data-box">
        <div ref="billLef tRef" class="bill-left">
          <a-table
            :columns="orderBillColumns"
            :row-key="(record) => record.id"
            :data-source="orderBillData"
            :loading="loading"
            :pagination="false"
            :scroll="{ y: 570 }"
            :row-class-name="rowClassName"
            :custom-row="customRow"
          ></a-table>
        </div>
        <div ref="billRightRef" class="bill-right">
          <a-table
            :columns="wxBillColumns"
            :row-key="(record) => record.transactionId"
            :data-source="wxBillData"
            :loading="loading"
            :pagination="false"
            :scroll="{ y: 570 }"
            :row-class-name="rowRightClassName"
            :custom-row="customRowRight"
          ></a-table>
        </div>
      </div>
      <div v-if="total > 0" class="pagenation-box">
        <a-pagination
          v-model:current="current"
          v-model:pageSize="pageSize"
          show-size-changer
          :total="0"
        />
      </div>
    </div>
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { getBillPageListApi } from '@/api/operation/bill/bill'
import { BillReq, OrderBill, WxBill } from '@/api/operation/bill/bill.d'
// import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { getOrderStatusByText, getTradeStateText } from '@/utils/typeDataText'
import { formatPrice } from '@/utils/util'
import { messageError } from '@/utils/message'

import PageWithSearch from '@/components/PageWithSearch/index.vue'

const billLeftRef = ref()
const billRightRef = ref()

type SearchFormType = Partial<Omit<BillReq, 'pageNum' | 'pageSize'>> & {
  datetime: dayjs.Dayjs[]
}

const getDefaultDatetime = () => {
  return [
    dayjs(dayjs().add(-60, 'day').format('YYYY-MM-DD 00:00:00')),
    dayjs(dayjs().format('YYYY-MM-DD 23:59:59')),
  ]
}

const searchFormInitData: SearchFormType = {
  startTime: '',
  endTime: '',
  datetime: getDefaultDatetime(),
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const pageSize = ref(10)

const current = ref(1)

const total = ref(0)

const loading = ref(true)

const orderBillData = ref<OrderBill[]>([])

const orderBillColumns = ref(
  [
    {
      title: '系统交易号',
      dataIndex: 'id',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '微信订单号',
      dataIndex: 'payNo',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '下单手机号',
      dataIndex: 'orderPhone',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '135px',
            width: '135px',
            maxWidth: '135px',
          },
        }
      },
    },
    {
      title: '交易时间',
      dataIndex: 'orderCreateTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '订单总金额',
      dataIndex: 'orderPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => formatPrice(record.orderPrice),
    },
    {
      title: '实际支付',
      dataIndex: 'orderActualPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => formatPrice(record.orderActualPrice),
    },
    {
      title: '订单商品',
      dataIndex: 'orderProductName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '订单状态',
      dataIndex: 'orderStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => getOrderStatusByText(record.orderStatus),
    },
  ].filter((item) => Boolean(item))
)

const wxBillData = ref<WxBill[]>([])

const wxBillColumns = ref(
  [
    // {
    //   title: '序号',
    //   customRender: ({ index }) => `${index + 1}`,
    //   customHeaderCell: () => {
    //     return {
    //       style: {
    //         width: '80px',
    //         minWidth: '80px',
    //         maxWidth: '80px',
    //       },
    //     }
    //   },
    // },
    {
      title: '商户订单号',
      dataIndex: 'outTradeNo',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '微信订单号',
      dataIndex: 'transactionId',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '交易时间',
      dataIndex: 'tradeTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '商品名称',
      dataIndex: 'productName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '订单金额',
      dataIndex: 'totalAmount',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '退款金额',
      dataIndex: 'refundAmount',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '交易状态',
      dataIndex: 'tradeState',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => getTradeStateText(record.tradeState),
    },
  ].filter((item) => Boolean(item))
)

const getList = async () => {
  if (searchForm.datetime?.length != 2) {
    messageError('请选择时间范围')
    return
  }
  const [startTimeDayjs, endTimeDayjs] = searchForm.datetime

  if (endTimeDayjs.diff(startTimeDayjs, 'day') > 365) {
    messageError('时间范围不能超过365天')
    return
  }

  loading.value = true

  try {
    const res = await getBillPageListApi({
      startTime: startTimeDayjs.format('YYYY-MM-DD HH:mm:ss'),
      endTime: endTimeDayjs.format('YYYY-MM-DD HH:mm:ss'),
      pageNum: 1,
      pageSize: 10,
    })
    wxBillData.value = res.data?.data?.bmWxBillVoList || []
    orderBillData.value = res.data?.data?.bmOrderBillVoList || []
    console.log(res)
  } catch (error) {
    console.log(error)
  } finally {
    loading.value = false
  }
}

getList()

const handleSearch = () => {
  getList()
}

const handleReset = () => {
  searchForm.datetime = getDefaultDatetime()
  current.value = 1
  handleSearch()
}

const handleDatetimeChange = () => handleSearch()

watch(
  () => current.value,
  () => {
    handleSearch()
  }
)

watch(
  () => pageSize.value,
  () => {
    current.value = 1
    handleSearch()
  }
)

const rowClassName = (record: OrderBill) => {
  return `out-pay-no-${record.payNo}`
}

const customRow = (record: OrderBill) => {
  const bgColor = wxBillData.value.some(
    (item) => item.transactionId === record.payNo
  )
    ? '#ffffff'
    : '#faad14'

  return {
    style: {
      backgroundColor: `${bgColor} !important`,
    },
    onClick: () => {
      billRightRef.value
        ?.querySelector(`.out-transaction-id-${record.payNo}`)
        ?.scrollIntoView({
          behavior: 'smooth', // 平滑滚动
          block: 'center', // 垂直方向居中
          inline: 'nearest', // 水平方向最近
        })
    },
  }
}

const rowRightClassName = (record: WxBill) => {
  return `out-transaction-id-${record.transactionId}`
}

const customRowRight = (record: WxBill) => {
  const bgColor = orderBillData.value.some(
    (item) => item.payNo === record.transactionId
  )
    ? '#ffffff'
    : '#faad14'

  return {
    style: {
      backgroundColor: `${bgColor} !important`,
    },
    onClick: () => {
      billLeftRef.value
        ?.querySelector(`.out-pay-no-${record.transactionId}`)
        ?.scrollIntoView({
          behavior: 'smooth', // 平滑滚动
          block: 'center', // 垂直方向居中
          inline: 'nearest', // 水平方向最近
        })
    },
  }
}
</script>

<style scoped lang="scss">
.data-box {
  position: relative;
  padding-bottom: 30px;

  > div {
    display: inline-block;
    width: 50%;
    height: 300px;
    vertical-align: top;
  }
}
</style>

<style lang="scss">
.bill-page {
  .data-box {
    .no-match {
      background-color: #faad14;
    }
  }

  table tbody tr:hover > td {
    background: transparent !important;
  }

  .ant-table-wrapper .ant-table {
    .ant-table-tbody > tr > td.ant-table-cell-row-hover {
      background: transparent !important;
      transition: none !important;
    }

    .ant-table-tbody > tr > td.ant-table-cell-row-hover:hover {
      transition: none !important;
    }
  }
}
</style>
