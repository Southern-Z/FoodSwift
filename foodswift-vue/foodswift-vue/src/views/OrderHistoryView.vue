<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'

const router = useRouter()

// 响应式数据
const orders = ref([])
const cartCount = ref(0)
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
    1: "骑手召集中",
    2: "骑手配送中",
    3: "订单已完成",
  }
  return statusMap[status] || "未知状态"
}

const getStatusClass = (status) => {
  const classMap = {
    0: "status-pending",
    1: "status-paid",
    2: "status-delivering",
    3: "status-completed",
    4: "status-cancelled"
  }
  return classMap[status] || ""
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

const fetchOrders = async () => {
  loading.value = true
  error.value = null
  try {
    const orderResponse = await request.post('/order/orders')
    console.log(orderResponse)
    orders.value = orderResponse.data.map(order => ({
      ...order,
      discount: order.discount || 0, // 添加默认值
      products: (order.products || []).map(p => ({
        ...p,
        unitPrice: p.unitPrice || 0 // 确保价格有默认值
      }))
    }))

    const cartResponse = await request.post('/cart/count')
    cartCount.value = cartResponse.count || 0
  } catch (err) {
    error.value = err.response?.data?.message || "无法加载订单数据，请稍后再试"
    console.error("订单加载失败:", err)
  } finally {
    loading.value = false
  }
}

const viewOrderDetails = (order) => {
  router.push(`/order/${order.id}`)
}

const rateOrder = () => {
  router.push('/comment')
}


const goToOrderPage = () => {
  router.push('/order')
}

// 生命周期钩子
onMounted(() => {
  fetchOrders()
})
</script>

<template>
  <div class="order-history">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link to="/order" class="nav-link">
            <span class="nav-icon">🍔</span>点餐
          </router-link>
          <router-link to="/cart" class="nav-link">
            <i class="fas fa-shopping-cart cart-icon"></i>购物车
            <span v-if="cartCount > 0" class="cart-count">{{ cartCount }}</span>
          </router-link>
          <router-link to="/order-history" class="nav-link active">
            <span class="nav-icon">📋</span>我的订单
          </router-link>
          <router-link to="/comment" class="nav-link">
            <span class="nav-icon">👥</span>社区
          </router-link>
          <router-link to="/customer" class="nav-link">
            <span class="nav-icon">👤</span>个人中心
          </router-link>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content">
      <div class="page-header">
        <h1 class="page-title">
          <i class="fas fa-list"></i> 我的订单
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
                :class="{active: filterStatus === '0'}"
                @click="filterStatus = '0'"
            >
              商家制作中
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '1'}"
                @click="filterStatus = '1'"
            >
              骑手召集中
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '2'}"
                @click="filterStatus = '2'"
            >
              骑手配送中
            </button>
            <button
                class="filter-btn"
                :class="{active: filterStatus === '3'}"
                @click="filterStatus = '3'"
            >
              订单已完成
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
          <h2 class="empty-title">您还没有符合条件的订单</h2>
          <p class="empty-desc" v-if="filterStatus === 'all'">去点一份美食吧，我们会尽快为您配送</p>
          <p class="empty-desc" v-else>当前筛选条件下没有订单记录</p>
          <button class="empty-action" @click="goToOrderPage">去点餐</button>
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
                    <span>{{ product.quantity }} × ¥{{ (product.unitPrice || 0).toFixed(2) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="order-summary">
              <div class="summary-item">
                <span class="summary-label">商品总价</span>
                <span class="summary-value">¥{{ (order.totalAmount-5 || 0).toFixed(2) }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">配送费</span>
                <span class="summary-value">¥5.00</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">优惠</span>
                <span class="summary-value">-¥{{ (order.discount || 0).toFixed(2) }}</span>
              </div>
              <div class="summary-item total-amount">
                <span>实付</span>
                <span>¥{{ ((order.totalAmount || 0)  - (order.discount || 0)).toFixed(2) }}</span>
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
            </div>

            <div class="action-buttons">
              <button class="action-btn" @click="viewOrderDetails(order)">查看详情</button>
              <button
                  v-if="order.status === 3"
                  class="action-btn"
                  @click="rateOrder()"
              >
                评价
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 样式保持不变，与原始组件相同 */
</style>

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

.cart-count {
  position: absolute;
  top: -8px;
  right: -8px;
  background: rgba(253, 0, 0, 0.95);
  color: #fffb00;
  font-size: 0.75rem;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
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

.status-paid {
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

.status-cancelled {
  background: #f8d7da;
  color: #721c24;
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
  gap: 25px;
}

.info-item {
  display: flex;
  align-items: center;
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

.empty-action {
  padding: 12px 30px;
  background: #3498db;
  color: white;
  border-radius: 30px;
  text-decoration: none;
  font-weight: 500;
  display: inline-block;
  transition: all 0.3s ease;
  cursor: pointer;
  border: none;
  font-size: 1rem;
}

.empty-action:hover {
  background: #2980b9;
  transform: translateY(-2px);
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