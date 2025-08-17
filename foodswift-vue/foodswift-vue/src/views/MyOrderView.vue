<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'

const router = useRouter()

// 响应式数据
const orders = ref([])
const filterStatus = ref('all')
const loading = ref(true)
const error = ref(null)

// 计算属性
const filteredOrders = computed(() => {
  return filterStatus.value === 'all'
      ? orders.value
      : orders.value.filter(order => order.status.toString() === filterStatus.value)
})

// 方法
const getStatusText = (status) => {
  const statusMap = {
    0: "商家制作中",
    1: "待配送",
    2: "配送中",
    3: "已完成",
  }
  return statusMap[status] || "未知状态"
}

const getStatusClass = (status) => {
  const classMap = {
    0: "status-pending",
    1: "status-waiting",
    2: "status-delivering",
    3: "status-completed",
  }
  return classMap[status] || ""
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

// 获取骑手订单
const fetchOrders = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await request.post('/order/deliverer-orders')
    console.log(response)
    orders.value = response.data.map(order => ({
      ...order,
      discount: order.discount || 0,
      products: (order.products || []).map(p => ({
        ...p,
        unitPrice: p.unitPrice || 0
      }))
    }))
  } catch (err) {
    error.value = err.response?.data?.message || "无法加载订单数据，请稍后再试"
    console.error("订单加载失败:", err)
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const viewOrderDetails = (order) => {
  router.push(`/order/${order.id}`)
}

// 开始配送
const startDelivery = async (orderId) => {
  try {
    await request.post(`/order/${orderId}/start-delivery`)
    fetchOrders() // 刷新订单列表
  } catch (err) {
    console.error("开始配送失败:", err)
    alert("操作失败，请稍后再试")
  }
}

// 完成配送
const completeDelivery = async (orderId) => {
  try {
    await request.post(`/order/${orderId}/complete-delivery`)
    fetchOrders() // 刷新订单列表
  } catch (err) {
    console.error("完成配送失败:", err)
    alert("操作失败，请稍后再试")
  }
}

// 生命周期钩子
onMounted(() => {
  fetchOrders()
})
</script>

<template>
  <div class="order-history">
    <!-- 顶部导航栏 - 骑手专用 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link to="/GetOrder" class="nav-link">
            <span class="nav-icon">🛵</span>配送中心
          </router-link>
          <router-link to="/MyOrder" class="nav-link active">
            <span class="nav-icon">📝</span>我的配送
          </router-link>
          <router-link to="/comment" class="nav-link">
            <span class="nav-icon">👥</span>社区
          </router-link>
          <router-link to="/deliverman" class="nav-link">
            <span class="nav-icon">👤</span>骑手中心
          </router-link>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content">
      <div class="page-header">
        <h1 class="page-title">
          <i class="fas fa-motorcycle"></i> 我的配送订单
        </h1>

        <div class="filter-section">
          <h3 class="filter-title">
            <i class="fas fa-filter"></i> 订单状态筛选
          </h3>
          <div class="filter-options">
            <button
                class="filter-btn"
                :class="{active: filterStatus === 'all'}"
                @click="filterStatus = 'all'"
            >
              全部订单
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '1'}"
                @click="filterStatus = '1'"
            >
              待配送
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '2'}"
                @click="filterStatus = '2'"
            >
              配送中
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '3'}"
                @click="filterStatus = '3'"
            >
              已完成
            </button>
          </div>
        </div>
      </div>

      <!-- 错误提示 -->
      <div v-if="error" class="error-state">
        <i class="fas fa-exclamation-triangle"></i>
        <h3>加载订单失败</h3>
        <p>{{ error }}</p>
        <button class="action-btn primary" @click="fetchOrders">重新加载</button>
      </div>

      <!-- 加载状态 -->
      <div v-else-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
      </div>

      <!-- 订单列表 -->
      <div v-else class="order-list">
        <!-- 没有订单时的空状态 -->
        <div v-if="filteredOrders.length === 0" class="empty-state">
          <div class="empty-icon">
            <i class="fas fa-inbox"></i>
          </div>
          <h2 class="empty-title">您还没有配送订单</h2>
          <p class="empty-desc">前往待接订单页面，寻找新的配送任务吧</p>
        </div>

        <!-- 订单卡片 -->
        <div
            v-for="order in filteredOrders"
            :key="order.id"
            class="order-card"
            :data-status="order.status"
        >
          <div class="order-header">
            <div>
              <div class="order-id">订单号：{{ order.id }}</div>
              <div class="order-date">下单时间：{{ formatDate(order.createTime) }}</div>
              <div v-if="order.finishTime" class="order-date">完成时间：{{ formatDate(order.finishTime) }}</div>
            </div>
            <div class="order-status" :class="getStatusClass(order.status)">
              {{ getStatusText(order.status) }}
            </div>
          </div>

          <div class="order-body">
            <div class="order-products">
              <div v-for="(product, index) in order.orderProduct" :key="index" class="product-item">
                <div class="product-image">
                  <img v-if="product.productUrl" :src="product.productUrl" :alt="product.productName">
                  <span v-else>暂无图片</span>
                </div>
                <div class="product-info">
                  <div class="product-name">{{ product.productName }}</div>
                  <div class="product-meta">
                    <span>{{ product.productType }}</span>
                    <span>{{ product.quantity }}份</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="order-summary">
              <div class="summary-item">
                <span class="summary-label">顾客姓名</span>
                <span class="summary-value">{{ order.customerName || '匿名用户' }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">配送费</span>
                <span class="summary-value">¥5.00</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">预计收入</span>
                <span class="summary-value">¥5.00</span>
              </div>
              <div class="summary-item total-amount">
                <span>实付金额</span>
                <span>¥{{ ((order.totalAmount || 0) - (order.discount || 0)).toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="delivery-info">
              <div class="info-item">
                <i class="fas fa-map-marker-alt"></i>
                <span>{{ order.deliveryAddress }}</span>
              </div>
              <div class="info-item">
                <i class="fas fa-phone"></i>
                <span>{{ order.contactPhone }}</span>
              </div>
              <div v-if="order.note" class="info-item">
                <i class="fas fa-comment"></i>
                <span>{{ order.remark }}</span>
              </div>
              <div class="info-item">
                <i class="fas fa-store"></i>
                <span>{{ order.businessName || '商家' }} | {{ order.businessAddress || '商家地址' }}</span>
              </div>
            </div>

            <div class="action-buttons">
              <button class="action-btn" @click="viewOrderDetails(order)">查看详情</button>
              <button
                  v-if="order.status === 1"
                  class="action-btn primary"
                  @click="startDelivery(order.id)"
              >
                开始配送
              </button>
              <button
                  v-if="order.status === 2"
                  class="action-btn primary"
                  @click="completeDelivery(order.id)"
              >
                完成配送
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 基础样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.order-history {
  background-color: #f8f9fa;
  color: #333;
  line-height: 1.6;
}

/* 顶部导航栏样式 */
.top-navbar {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  background: white;
  box-shadow: 0 2px 15px rgba(0,0,0,0.1);
  z-index: 1000;
  display: flex;
  justify-content: center;
  padding: 12px 0;
}

.nav-container {
  width: 100%;
  max-width: 1200px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.logo {
  font-size: 1.8rem;
  font-weight: 700;
  color: #3498db;
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  background: #3498db;
  color: white;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.nav-links {
  display: flex;
  gap: 30px;
}

.nav-link {
  text-decoration: none;
  color: #2c3e50;
  font-weight: 600;
  font-size: 1.1rem;
  padding: 8px 15px;
  border-radius: 30px;
  transition: all 0.3s ease;
  position: relative;
}

.nav-link:hover {
  color: #3498db;
  background: #f0f7ff;
}

.nav-link.active {
  color: white;
  background: #3498db;
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.nav-link.active:hover {
  background: #2980b9;
}

.nav-icon {
  margin-right: 8px;
  font-size: 1.2rem;
}

/* 内容区域 */
.content {
  max-width: 1200px;
  margin: 90px auto 30px;
  padding: 0 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eaeaea;
}

.page-title {
  font-size: 2rem;
  color: #2c3e50;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 25px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.05);
}

.filter-title {
  font-size: 1.1rem;
  margin-bottom: 15px;
  color: #3498db;
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.filter-btn {
  padding: 8px 20px;
  border: 1px solid #ddd;
  border-radius: 30px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.95rem;
}

.filter-btn:hover, .filter-btn.active {
  background: #3498db;
  color: white;
  border-color: #3498db;
}

/* 订单列表 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0,0,0,0.08);
  transition: transform 0.3s ease;
}

.order-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 25px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.order-id {
  font-weight: 600;
  color: #2c3e50;
  font-size: 1.1rem;
}

.order-date {
  color: #7f8c8d;
  font-size: 0.9rem;
  margin-top: 5px;
}

.order-status {
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-waiting {
  background: #cce5ff;
  color: #004085;
}

.status-delivering {
  background: #d4edda;
  color: #155724;
}

.status-completed {
  background: #e2e3e5;
  color: #383d41;
}

.order-body {
  padding: 25px;
  display: flex;
  gap: 30px;
}

.order-products {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  border-radius: 8px;
  background: #f9f9f9;
  width: calc(50% - 8px);
}

.product-image {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  object-fit: cover;
  background: #eaeaea;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 0.8rem;
  text-align: center;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-weight: 600;
  margin-bottom: 5px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  color: #7f8c8d;
  font-size: 0.9rem;
}

.order-summary {
  width: 280px;
  border-left: 1px solid #eee;
  padding-left: 25px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.summary-label {
  color: #7f8c8d;
}

.summary-value {
  font-weight: 500;
}

.total-amount {
  font-size: 1.3rem;
  font-weight: 700;
  color: #e74c3c;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #ddd;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 25px;
  background: #f8f9fa;
  border-top: 1px solid #eee;
}

.delivery-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
  flex: 1;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: #7f8c8d;
  font-size: 0.9rem;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.action-btn {
  padding: 8px 20px;
  border-radius: 30px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ddd;
  background: white;
  min-width: 100px;
}

.action-btn.primary {
  background: #3498db;
  color: white;
  border-color: #3498db;
}

.action-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
}

.action-btn.primary:hover {
  background: #2980b9;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.empty-icon {
  font-size: 5rem;
  color: #e0e0e0;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 1.5rem;
  color: #7f8c8d;
  margin-bottom: 15px;
}

.empty-desc {
  color: #95a5a6;
  margin-bottom: 25px;
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
}

/* 加载状态 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #3498db;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 40px 20px;
  background-color: #f8d7da;
  border-radius: 8px;
  color: #721c24;
  margin: 20px 0;
}

.error-state i {
  font-size: 2rem;
  margin-bottom: 15px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .top-navbar {
    padding: 10px 0;
  }

  .nav-container {
    flex-direction: column;
    gap: 10px;
  }

  .nav-links {
    width: 100%;
    justify-content: center;
    flex-wrap: wrap;
    gap: 10px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .order-body {
    flex-direction: column;
    gap: 20px;
  }

  .order-products {
    width: 100%;
  }

  .order-summary {
    width: 100%;
    border-left: none;
    border-top: 1px solid #eee;
    padding-left: 0;
    padding-top: 20px;
  }

  .product-item {
    width: 100%;
  }

  .order-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .delivery-info {
    flex-direction: column;
    gap: 10px;
  }

  .action-buttons {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>