<template>
  <div class="container">
    <div class="header">
      <h1>订单详情</h1>
      <div class="order-id">订单号: #{{ order.id }}</div>
    </div>

    <div class="section">
      <h2 class="section-title">基本信息</h2>
      <div class="info-grid">
        <div class="info-item">
          <div class="info-label">顾客ID:</div>
          <div class="info-value">{{ order.customerId }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">配送员ID:</div>
          <div class="info-value">
            {{ order.delivermanId || '未分配' }}
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">创建时间:</div>
          <div class="info-value">
            {{ formatDate(order.createTime) }}
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">完成时间:</div>
          <div class="info-value">
            {{ order.finishTime ? formatDate(order.finishTime) : '未完成' }}
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">订单状态:</div>
          <div class="info-value">
            <span :class="statusClass">{{ statusText }}</span>
          </div>
        </div>
        <div class="info-item">
          <div class="info-label">配送地址:</div>
          <div class="info-value">{{ order.deliveryAddress }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">联系电话:</div>
          <div class="info-value">{{ order.contactPhone }}</div>
        </div>
        <div class="info-item">
          <div class="info-label">订单备注:</div>
          <div class="info-value">
            {{ order.remark || '无备注' }}
          </div>
        </div>
      </div>
    </div>

    <div class="section">
      <h2 class="section-title">商品清单</h2>
      <template v-if="order.orderProduct && order.orderProduct.length">
        <table class="products-table">
          <thead>
          <tr>
            <th>商品图片</th>
            <th>商品名称</th>
            <th>商品类型</th>
            <th>单价</th>
            <th>数量</th>
            <th>小计</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="product in order.orderProduct" :key="product.id">
            <td>
              <img
                  v-if="product.productUrl"
                  :src="product.productUrl"
                  :alt="product.productName"
                  class="product-img"
              >
              <div v-else>无图片</div>
            </td>
            <td>{{ product.productName }}</td>
            <td>{{ product.productType }}</td>
            <td>¥{{ product.unitPrice.toFixed(2) }}</td>
            <td>{{ product.quantity }}</td>
            <td>¥{{ (product.unitPrice * product.quantity).toFixed(2) }}</td>
          </tr>
          </tbody>
        </table>
        <div class="total-amount">
          订单总额: ¥{{ order.totalAmount.toFixed(2) }}
        </div>
      </template>
      <div v-else class="no-products">
        该订单暂无商品信息
      </div>
    </div>

    <div class="footer">
      <button class="back-btn" @click="goBack">返回订单列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/api/request' // 假设的API函数

const route = useRoute()
const router = useRouter()
const orderId = route.params.id
const order = ref({
  id: 0,
  customerId: '',
  delivermanId: null,
  createTime: null,
  finishTime: null,
  status: 0,
  deliveryAddress: '',
  contactPhone: '',
  remark: '',
  orderProduct: [],
  totalAmount: 0
})

// 计算订单状态
const statusText = computed(() => {
  switch (order.value.status) {
    case 1: return '待接单'
    case 2: return '配送中'
    case 3: return '已完成'
    default: return '未知状态'
  }
})

const statusClass = computed(() => {
  switch (order.value.status) {
    case 1: return 'status-delivering'
    case 2: return 'status-completed'
    case 3: return 'status-cancelled'
    default: return ''
  }
})

// 日期格式化函数
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}:${d.getSeconds().toString().padStart(2, '0')}`
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 获取订单详情
onMounted(async () => {
  try {
    const response = await request.post('/order/getOrder',{
      orderId:orderId
    })
    console.log(response)
    order.value = response.data
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
})
</script>

<style scoped>
body {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background-color: #f5f7fa;
  margin: 0;
  padding: 20px;
  color: #333;
}
.container {
  max-width: 1000px;
  margin: 0 auto;
  background: white;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0,0,0,0.1);
  padding: 30px;
}
.header {
  border-bottom: 2px solid #3498db;
  padding-bottom: 15px;
  margin-bottom: 25px;
}
.header h1 {
  color: #2c3e50;
  margin: 0;
}
.order-id {
  font-size: 1.4rem;
  color: #e74c3c;
  margin-top: 5px;
}
.section {
  margin-bottom: 30px;
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
}
.section-title {
  color: #3498db;
  border-bottom: 1px solid #dee2e6;
  padding-bottom: 10px;
  margin-top: 0;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
  margin-top: 15px;
}
.info-item {
  display: flex;
}
.info-label {
  font-weight: bold;
  min-width: 120px;
  color: #7f8c8d;
}
.info-value {
  flex: 1;
  color: #2c3e50;
}
.status {
  display: inline-block;
  padding: 5px 15px;
  border-radius: 20px;
  font-weight: bold;
}
.status-pending { background: #f39c12; color: white; }
.status-delivering { background: #3498db; color: white; }
.status-completed { background: #2ecc71; color: white; }
.status-cancelled { background: #e74c3c; color: white; }
.products-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
}
.products-table th {
  background: #3498db;
  color: white;
  text-align: left;
  padding: 12px 15px;
}
.products-table td {
  padding: 12px 15px;
  border-bottom: 1px solid #ddd;
}
.products-table tr:nth-child(even) {
  background-color: #f2f2f2;
}
.products-table tr:hover {
  background-color: #e3f2fd;
}
.product-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 5px;
  border: 1px solid #ddd;
}
.total-amount {
  text-align: right;
  font-size: 1.3rem;
  font-weight: bold;
  color: #e74c3c;
  margin-top: 20px;
  padding-right: 20px;
}
.back-btn {
  display: inline-block;
  background: #3498db;
  color: white;
  padding: 10px 20px;
  text-decoration: none;
  border-radius: 5px;
  font-weight: bold;
  transition: background 0.3s;
  border: none;
  cursor: pointer;
  font-size: 16px;
}
.back-btn:hover {
  background: #2980b9;
}
.footer {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}
.no-products {
  text-align: center;
  padding: 20px;
  color: #7f8c8d;
  font-style: italic;
}
</style>