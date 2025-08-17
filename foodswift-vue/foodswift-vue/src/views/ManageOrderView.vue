<script>
import request from '@/api/request';
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from 'vue-router';

export default {
  name: "ManageOrderView",
  setup() {
    const router = useRouter();
    const searchQuery = ref('');
    const showDetailModal = ref(false);
    const showResult = ref(false);
    const resultMessage = ref('');
    const resultClass = ref('');
    const resultIcon = ref('');
    const loading = ref(true);
    const processing = ref(false);

    // 当前操作的订单
    const currentOrder = reactive({
      id: null,
      customerId: null,
      createTime: '',
      totalAmount: 0,
      status: 0,
      deliveryAddress: '',
      contactPhone: '',
      remark: '',
      orderProduct: []
    });

    // 订单列表
    const orders = ref([]);

    // 订单状态映射
    const statusMap = {
      0: { text: '制作中', class: 'status-preparing' },
      1: { text: '召集骑手', class: 'status-waiting' },
      2: { text: '配送中', class: 'status-delivering' },
      3: { text: '已完成', class: 'status-completed' }
    };

    // 过滤后的订单列表
    const filteredOrders = computed(() => {
      if (!searchQuery.value) return orders.value;
      const query = searchQuery.value.toLowerCase();
      return orders.value.filter(order =>
          order.id.toString().includes(query) ||
          statusMap[order.status].text.toLowerCase().includes(query) ||
          order.contactPhone.includes(query)
      );
    });

    // 显示操作结果
    const showResultMessage = (message, isSuccess = true) => {
      resultMessage.value = message;
      resultClass.value = isSuccess ? 'success' : 'error';
      resultIcon.value = isSuccess ? 'fas fa-check-circle' : 'fas fa-exclamation-circle';
      showResult.value = true;

      setTimeout(() => {
        showResult.value = false;
      }, 3000);
    };

    // 打开订单详情模态框
    const openDetailModal = (order) => {
      Object.assign(currentOrder, { ...order });
      showDetailModal.value = true;
    };

    // 关闭模态框
    const closeModal = () => {
      showDetailModal.value = false;
    };

    // 完成制作
    const completeOrder = async (orderId) => {
      processing.value = true;

      try {
        const response = await request.post('/order/complete', {
          orderId: orderId
        });

        if (response.code === 200) {
          // 更新订单状态
          const index = orders.value.findIndex(o => o.id === orderId);
          if (index !== -1) {
            orders.value[index].status = 1; // 状态改为配送中
          }
          showResultMessage('订单制作完成！');
        } else {
          throw new Error(response.msg || '操作失败');
        }
      } catch (error) {
        console.error('完成订单失败:', error);
        showResultMessage('完成订单失败: ' + error.message, false);
      } finally {
        processing.value = false;
      }
    };

    // 获取订单列表
    const fetchOrders = async () => {
      loading.value = true;

      try {
        const response = await request.post('/order/selectByBusiness');
        console.log("订单列表",response);
        if (response.code === 200) {
          orders.value = response.data;
        } else {
          throw new Error(response.msg || '加载失败');
        }
      } catch (error) {
        console.error('获取订单列表失败:', error);
        showResultMessage('加载订单列表失败，请重试', false);
      } finally {
        loading.value = false;
      }
    };

    // 关闭页面
    const closePage = () => {
      router.push('/business');
    };

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '';
      const date = new Date(dateTime);
      return date.toLocaleString();
    };

    // 组件挂载时获取订单列表
    onMounted(() => {
      fetchOrders();
    });

    return {
      searchQuery,
      orders,
      filteredOrders,
      currentOrder,
      showDetailModal,
      loading,
      processing,
      showResult,
      resultMessage,
      resultClass,
      resultIcon,
      statusMap,
      openDetailModal,
      closeModal,
      completeOrder,
      closePage,
      formatDateTime
    };
  }
}
</script>

<template>
  <div class="manage-order-view">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link to="/manageOrder" class="nav-link active">
            <span class="nav-icon">📋</span>订单管理
          </router-link>
          <router-link to="/managerMenu" class="nav-link">
            <span class="nav-icon">🍔</span>商品管理
          </router-link>
          <router-link to="/comment" class="nav-link">
            <span class="nav-icon">👥</span>社区
          </router-link>
          <router-link to="/business" class="nav-link">
            <span class="nav-icon">👤</span>商家中心
          </router-link>
        </div>
      </div>
    </div>

    <div class="page-content">
      <div class="container">
        <header>
          <button class="close-btn" @click="closePage">✕</button>
          <h1>订单管理</h1>
          <p class="subtitle">管理您的店铺订单，包括接单、完成制作等操作</p>
        </header>

        <div class="content">
          <!-- 操作区域 -->
          <div class="action-bar">
            <div class="search-box">
              <i class="fas fa-search"></i>
              <input type="text" placeholder="搜索订单号或状态..." v-model="searchQuery">
            </div>
          </div>

          <!-- 订单列表表格 -->
          <div class="table-container">
            <div v-if="loading" class="loading">
              <div class="loading-spinner"></div>
              <p>正在加载订单数据...</p>
            </div>

            <table v-else class="orders-table">
              <thead>
              <tr>
                <th>订单号</th>
                <th>下单时间</th>
                <th>顾客电话</th>
                <th>配送地址</th>
                <th>总金额</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="order in filteredOrders" :key="order.id">
                <td class="order-id">#{{ order.id }}</td>
                <td>{{ formatDateTime(order.createTime) }}</td>
                <td>{{ order.contactPhone }}</td>
                <td class="delivery-address">{{ order.deliveryAddress }}</td>
                <td class="total-amount">¥{{ order.totalAmount.toFixed(2) }}</td>
                <td>
                    <span class="order-status" :class="statusMap[order.status].class">
                      {{ statusMap[order.status].text }}
                    </span>
                </td>
                <td>
                  <div class="order-actions">
                    <button class="action-btn view-btn" @click="openDetailModal(order)">
                      <i class="fas fa-eye"></i> 详情
                    </button>

                    <button
                        v-if="order.status === 0"
                        class="action-btn complete-btn"
                        @click="completeOrder(order.id)"
                        :disabled="processing"
                    >
                      <i class="fas fa-check-circle"></i> 完成制作
                    </button>
                  </div>
                </td>
              </tr>
              </tbody>
            </table>

            <div v-if="!loading && filteredOrders.length === 0" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-clipboard-list"></i>
              </div>
              <p class="empty-text">暂无订单信息</p>
              <p>当前没有需要处理的订单</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 订单详情模态框 -->
    <div class="modal" v-if="showDetailModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>订单详情 #{{ currentOrder.id }}</h2>
          <button class="close-modal" @click="closeModal">&times;</button>
        </div>

        <div class="order-details">
          <div class="detail-row">
            <span class="detail-label">订单状态:</span>
            <span class="detail-value">
              <span class="order-status" :class="statusMap[currentOrder.status].class">
                {{ statusMap[currentOrder.status].text }}
              </span>
            </span>
          </div>

          <div class="detail-row">
            <span class="detail-label">下单时间:</span>
            <span class="detail-value">{{ formatDateTime(currentOrder.createTime) }}</span>
          </div>

          <div class="detail-row">
            <span class="detail-label">顾客电话:</span>
            <span class="detail-value">{{ currentOrder.contactPhone }}</span>
          </div>

          <div class="detail-row">
            <span class="detail-label">配送地址:</span>
            <span class="detail-value">{{ currentOrder.deliveryAddress }}</span>
          </div>

          <div class="detail-row">
            <span class="detail-label">订单备注:</span>
            <span class="detail-value">{{ currentOrder.remark || '无备注' }}</span>
          </div>

          <div class="detail-row">
            <span class="detail-label">总金额:</span>
            <span class="detail-value total-amount">¥{{ currentOrder.totalAmount.toFixed(2) }}</span>
          </div>

          <h3 class="products-title">商品列表</h3>
          <div class="products-list">
            <div v-for="(product, index) in currentOrder.orderProduct" :key="index" class="product-item">
              <div class="product-image">
                <img v-if="product.productUrl" :src="product.productUrl" :alt="product.productName">
                <div v-else class="image-placeholder">
                  <i class="fas fa-image"></i>
                </div>
              </div>
              <div class="product-info">
                <div class="product-name">{{ product.productName }}</div>
                <div class="product-type">{{ product.productType }}</div>
              </div>
              <div class="product-quantity">×{{ product.quantity }}</div>
              <div class="product-price">¥{{ product.unitPrice.toFixed(2) }}</div>
            </div>
          </div>
        </div>

        <div class="form-buttons">
          <button type="button" class="btn cancel-btn" @click="closeModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 操作结果提示 -->
    <div v-if="showResult" class="result-message" :class="resultClass">
      <i :class="resultIcon"></i> {{ resultMessage }}
    </div>
  </div>
</template>

<style scoped>
.search-box i {
  font-family: "Font Awesome 6 Free"; /* 对应引入的版本 */
  font-weight: 900; /* 实心图标必须设置，否则可能显示空白 */
  font-size: 16px; /* 确保可见 */
  color: #333; /* 设置颜色 */
}
.action-btn i {
  font-family: "Font Awesome 6 Free";
  font-weight: 900; /* 实心图标通常需要设置权重 */
  font-size: 16px;
  color: #000;
}
.manage-order-view {
  --primary: #3498db;
  --primary-dark: #2980b9;
  --secondary: #2c3e50;
  --accent: #e74c3c;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --success: #2ecc71;
  --warning: #f39c12;
  --shadow: 0 5px 15px rgba(0,0,0,0.1);
  --transition: all 0.3s ease;

  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
  padding: 20px;
}

.manage-order-view * {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.manage-order-view {
  max-width: 1200px;
  margin: 0 auto;
}

/* 顶部导航栏 */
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

/* 页面内容 */
.page-content {
  margin-top: 80px;
  padding: 20px;
  width: 100%;
  display: flex;
  justify-content: center;
}

.container {
  width: 100%;
  background: white;
  border-radius: 20px;
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

header {
  margin-top: 0;
  text-align: center;
  padding: 40px 20px;
  background: linear-gradient(120deg, #3498db, #8e44ad);
  color: white;
  position: relative;
}

h1 {
  font-size: 2.8rem;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
}

.content {
  padding: 40px;
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  background: none;
  border: none;
  font-size: 1.5rem;
  color: white;
  cursor: pointer;
  opacity: 0.8;
  transition: opacity 0.3s;
}

.close-btn:hover {
  opacity: 1;
}

/* 操作区域 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  background: #f8f9fa;
  padding: 15px 20px;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.search-box {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 30px;
  padding: 8px 15px;
  width: 300px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.search-box input {
  flex: 1;
  border: none;
  outline: none;
  padding: 8px;
  font-size: 1rem;
}

.search-box i {
  color: #7f8c8d;
  margin-right: 5px;
}

/* 订单表格 */
.orders-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
  border-radius: 15px;
  overflow: hidden;
}

.orders-table thead {
  background: #eef2f7;
}

.orders-table th {
  padding: 15px 20px;
  text-align: left;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
}

.orders-table td {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  color: #2c3e50;
}

.orders-table tbody tr:hover {
  background-color: #f0f7ff;
}

.order-id {
  font-weight: 600;
  color: #3498db;
}

.delivery-address {
  max-width: 250px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.total-amount {
  font-weight: 600;
  color: #e74c3c;
}

.order-status {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 0.9rem;
  font-weight: 500;
}

.status-preparing {
  background: rgba(243, 156, 18, 0.15);
  color: #f39c12;
}

.status-waiting {
  background: rgba(52, 152, 219, 0.15);
  color: #3498db;
}

.status-delivering {
  background: rgba(155, 89, 182, 0.15);
  color: #9b59b6;
}

.status-completed {
  background: rgba(46, 204, 113, 0.15);
  color: #27ae60;
}

.order-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-btn {
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
  display: flex;
  align-items: center;
  gap: 5px;
}

.view-btn {
  background: #3498db;
  color: white;
}

.view-btn:hover {
  background: #2980b9;
}

.accept-btn {
  background: #2ecc71;
  color: white;
}

.accept-btn:hover {
  background: #27ae60;
}

.complete-btn {
  background: #9b59b6;
  color: white;
}

.complete-btn:hover {
  background: #8e44ad;
}

.action-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.7);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 700px;
  padding: 30px;
  box-shadow: 0 15px 40px rgba(0,0,0,0.2);
  position: relative;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.modal-header h2 {
  color: #2c3e50;
  font-size: 1.8rem;
}

.close-modal {
  background: none;
  border: none;
  font-size: 1.8rem;
  cursor: pointer;
  color: #7f8c8d;
}

/* 订单详情 */
.order-details {
  padding: 10px 0;
}

.detail-row {
  display: flex;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.detail-label {
  width: 100px;
  font-weight: 600;
  color: #2c3e50;
}

.detail-value {
  flex: 1;
  color: #7f8c8d;
}

.products-title {
  margin: 25px 0 15px;
  color: #2c3e50;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.products-list {
  max-height: 300px;
  overflow-y: auto;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f1f2f6;
}

.product-image {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  overflow: hidden;
  margin-right: 15px;
  background: #f8f9fa;
  display: flex;
  justify-content: center;
  align-items: center;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  color: #bdc3c7;
  font-size: 1.5rem;
}

.product-info {
  flex: 1;
}

.product-name {
  font-weight: 600;
  margin-bottom: 5px;
}

.product-type {
  color: #7f8c8d;
  font-size: 0.85rem;
}

.product-quantity {
  width: 50px;
  text-align: center;
  color: #7f8c8d;
}

.product-price {
  width: 80px;
  text-align: right;
  font-weight: 600;
  color: #e74c3c;
}

.form-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 20px;
}

.btn {
  padding: 12px 25px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.save-btn {
  background: #3498db;
  color: white;
}

.save-btn:hover {
  background: #2980b9;
}

.cancel-btn {
  background: #95a5a6;
  color: white;
}

.cancel-btn:hover {
  background: #7f8c8d;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 50px 20px;
  color: #7f8c8d;
  background: #f8f9fa;
  border-radius: 15px;
  margin-top: 20px;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 20px;
  color: #bdc3c7;
}

.empty-text {
  font-size: 1.2rem;
  margin-bottom: 15px;
}

/* 响应式设计 */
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
  }

  .content {
    padding: 30px 15px;
  }

  .action-bar {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .search-box {
    width: 100%;
  }

  .orders-table {
    display: block;
    overflow-x: auto;
  }

  h1 {
    font-size: 2.2rem;
  }

  .detail-row {
    flex-direction: column;
    gap: 5px;
  }

  .detail-label {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .page-content {
    margin-top: 140px;
  }

  .form-buttons {
    flex-direction: column;
  }

  .product-item {
    flex-wrap: wrap;
  }

  .product-info {
    width: calc(100% - 75px);
  }

  .product-quantity, .product-price {
    margin-left: 75px;
    text-align: left;
  }
}

.loading {
  text-align: center;
  padding: 30px;
  color: #3498db;
}

.loading-spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.result-message {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 15px 20px;
  border-radius: 10px;
  color: white;
  font-weight: bold;
  z-index: 2000;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
  display: flex;
  align-items: center;
  gap: 10px;
}

.result-message.success {
  background: var(--success);
}

.result-message.error {
  background: var(--accent);
}
</style>