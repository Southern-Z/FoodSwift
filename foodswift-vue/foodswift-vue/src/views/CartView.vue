<template>
  <div class="cart-view">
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
          <router-link to="/cart" class="nav-link active">
            <i class="fas fa-shopping-cart cart-icon"></i>购物车
            <span v-if="cartItems.length > 0" class="cart-count">{{ cartItems.length }}</span>
          </router-link>
          <router-link to="/order-history" class="nav-link">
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

    <!-- 购物车内容 -->
    <div class="cart-container">
      <div class="cart-header">
        <h1><i class="fas fa-shopping-cart"></i> 我的购物车</h1>
        <p>查看并管理您选择的商品，准备结算享受美食吧！</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loader">
          <div class="spinner"></div>
          <p>正在加载购物车...</p>
        </div>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-container">
        <i class="fas fa-exclamation-triangle"></i>
        <h2>加载购物车失败</h2>
        <p>{{ error }}</p>
        <button class="retry-btn" @click="fetchCartData">
          <i class="fas fa-redo"></i> 重新加载
        </button>
      </div>

      <!-- 空购物车状态 -->
      <div v-else-if="cartItems.length === 0" class="empty-cart">
        <i class="fas fa-shopping-cart"></i>
        <h2>您的购物车是空的</h2>
        <p>快去添加一些美味的商品吧！</p>
        <router-link to="/order">
          <button class="continue-btn">
            <i class="fas fa-utensils"></i> 去点餐
          </button>
        </router-link>
      </div>

      <!-- 购物车商品列表 -->
      <div v-else class="cart-content">
        <div class="cart-items">
          <div v-for="(item) in cartItems" :key="item.id" class="cart-item">
            <img :src="item.product.url || 'https://via.placeholder.com/180'" :alt="item.product.name" class="item-image">
            <div class="item-details">
              <h3 class="item-name">{{ item.product.name }}</h3>
              <div class="item-price">¥{{ item.product.price.toFixed(2) }}</div>
              <div class="item-controls">
                <div class="item-quantity">
                  <button class="quantity-btn minus" @click="updateQuantity(item.product.id, item.quantity - 1)">-</button>
                  <input type="text" class="quantity-input" v-model.number="item.quantity" @change="validateQuantity(item)">
                  <button class="quantity-btn plus" @click="updateQuantity(item.product.id, item.quantity + 1)">+</button>
                </div>
                <div class="item-total">小计: ¥{{ (item.product.price * item.quantity).toFixed(2) }}</div>
              </div>
            </div>
            <button class="remove-btn" @click="removeItem(item.product.id)">
              <i class="fas fa-trash-alt"></i>
            </button>
          </div>
        </div>

        <!-- 订单摘要 -->
        <div class="cart-summary">
          <h2 class="summary-title"><i class="fas fa-receipt"></i> 订单摘要</h2>
          <div class="summary-row">
            <span class="summary-label">商品小计</span>
            <span class="summary-value">¥{{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">配送费</span>
            <span class="summary-value">¥{{ deliveryFee.toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">优惠折扣</span>
            <span class="summary-value">-¥{{ discount.toFixed(2) }}</span>
          </div>

          <div class="summary-row">
            <span class="summary-label">总计</span>
            <span class="summary-value grand-total">¥{{ total.toFixed(2) }}</span>
          </div>

          <div class="discount-section">
            <label class="discount-label">备注</label>
            <input type="text" class="discount-input" placeholder="输入备注" v-model="remark">
          </div>

          <button class="checkout-btn" @click="checkout">
            <i class="fas fa-credit-card"></i> 去结算
          </button>
        </div>
      </div>
    </div>

    <!-- 通知消息 -->
    <div v-if="notification.show" class="notification" :class="notification.type">
      <i :class="notification.icon"></i>
      <span>{{ notification.message }}</span>
    </div>
  </div>
</template>

<script>
import request from '@/api/request';

export default {
  name: 'CartView',
  data() {
    return {
      cartItems: [],
      loading: true,
      error: null,
      deliveryFee: 5.00,
      discount: 0.00,
      remark: '',
      customer: null,
      notification: {
        show: false,
        message: '',
        type: 'success',
        icon: 'fas fa-check-circle'
      }
    };
  },
  computed: {
    subtotal() {
      return this.cartItems.reduce((total, item) => {
        return total + (item.product.price * item.quantity);
      }, 0);
    },
    total() {
      return this.subtotal + this.deliveryFee - this.discount;
    }
  },
  mounted() {
    this.fetchCartData();
    this.fetchCustomerInfo();
  },
  methods: {
    async fetchCartData() {
      this.loading = true;
      this.error = null;

      try {
        const response = await request.post('/cart/get');
        this.cartItems = response.carts || [];
      } catch (err) {
        console.error('获取购物车数据失败:', err);
        this.error = '无法加载购物车数据，请稍后再试';
        this.showNotification('获取购物车失败', 'error');
      } finally {
        this.loading = false;
      }
    },

    async fetchCustomerInfo() {
      try {
        const response = await request.post('/customer/info');
        this.customer = response.data;
      } catch (err) {
        console.error('获取用户信息失败:', err);
        this.showNotification('获取用户信息失败', 'error');
      }
    },

    async updateQuantity(productId, newQuantity) {
      if (newQuantity < 1) return;

      try {
        // 更新本地数据以提供即时反馈
        const item = this.cartItems.find(i => i.product.id === productId);
        if (item) item.quantity = newQuantity;

        // 发送更新请求到后端
        await request.post('/cart/update', {
          productId,
          quantity: newQuantity
        });

        this.showNotification('购物车已更新');
      } catch (err) {
        console.error('更新数量失败:', err);
        this.showNotification('更新购物车失败', 'error');
        // 如果更新失败，重新获取购物车数据
        this.fetchCartData();
      }
    },

    validateQuantity(item) {
      if (isNaN(item.quantity)) {
        item.quantity = 1;
      } else if (item.quantity < 1) {
        item.quantity = 1;
      }

      this.updateQuantity(item.product.id, item.quantity);
    },

    async removeItem(productId) {
      if (!confirm('确定要从购物车中删除这个商品吗？')) return;

      try {
        // 发送删除请求到后端
        await request.post('/cart/delete', { productId });

        // 更新本地购物车数据
        this.cartItems = this.cartItems.filter(item => item.product.id !== productId);
        this.showNotification('商品已从购物车移除');
      } catch (err) {
        console.error('删除商品失败:', err);
        this.showNotification('删除商品失败', 'error');
      }
    },

    async checkout() {
      if (!this.customer) {
        this.showNotification('无法获取用户信息', 'error');
        return;
      }

      if (this.total > this.customer.balance) {
        this.showNotification('余额不足，请充值！', 'warning');
        return;
      }

      try {
        // 发送结算请求
        const response = await request.post('/cart/checkout', {
          remark: this.remark
        });

        if (response.success) {
          this.showNotification('订单提交成功！');

          // 清空购物车
          this.cartItems = [];
          this.remark = '';

          // 更新用户余额
          this.fetchCustomerInfo();
        } else {
          this.showNotification(response.message || '结算失败', 'error');
        }
      } catch (err) {
        console.error('结算失败:', err);
        this.showNotification('结算过程中出错', 'error');
      }
    },

    showNotification(message, type = 'success') {
      this.notification = {
        show: true,
        message,
        type,
        icon: type === 'error' ? 'fas fa-exclamation-circle' :
            type === 'warning' ? 'fas fa-exclamation-triangle' : 'fas fa-check-circle'
      };

      // 3秒后自动隐藏通知
      setTimeout(() => {
        this.notification.show = false;
      }, 3000);
    }
  }
};
</script>

<style scoped>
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
  top: -5px;
  right: -5px;
  background: #e74c3c;
  color: white;
  font-size: 0.7rem;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 主内容区域 */
.cart-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  padding-top: 100px;
}

.cart-header {
  text-align: center;
  margin-bottom: 40px;
  animation: fadeIn 0.6s ease;
}

.cart-header h1 {
  color: #2c3e50;
  font-size: 2.5rem;
  margin-bottom: 15px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
}

.cart-header p {
  color: #7f8c8d;
  font-size: 1.1rem;
  max-width: 600px;
  margin: 0 auto;
}

.cart-content {
  display: flex;
  gap: 30px;
  flex-wrap: wrap;
}

/* 购物车商品区域 */
.cart-items {
  flex: 3;
  min-width: 300px;
}

.cart-item {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  position: relative;
  animation: slideIn 0.4s ease;
  transition: all 0.3s ease;
}

.cart-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.12);
}

.item-image {
  width: 180px;
  height: 180px;
  object-fit: cover;
  transition: all 0.3s ease;
}

.item-details {
  padding: 25px;
  flex-grow: 1;
}

.item-name {
  font-size: 1.4rem;
  font-weight: 700;
  margin-bottom: 12px;
  color: #2c3e50;
}

.item-price {
  font-size: 1.3rem;
  color: #e74c3c;
  font-weight: 700;
  margin-bottom: 20px;
}

.item-controls {
  display: flex;
  align-items: center;
  gap: 20px;
}

.item-quantity {
  display: flex;
  align-items: center;
}

.quantity-btn {
  width: 38px;
  height: 38px;
  background: #f1f2f6;
  border: none;
  border-radius: 8px;
  font-size: 1.3rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: center;
  align-items: center;
}

.quantity-btn:hover {
  background: #3498db;
  color: white;
}

.quantity-input {
  width: 60px;
  height: 38px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 8px;
  margin: 0 10px;
  font-size: 1.1rem;
  font-weight: 600;
}

.item-total {
  font-size: 1.3rem;
  font-weight: 700;
  color: #2c3e50;
  background: rgba(52, 152, 219, 0.08);
  padding: 8px 15px;
  border-radius: 8px;
}

.remove-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  background: none;
  border: none;
  color: #7f8c8d;
  font-size: 1.4rem;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 50%;
}

.remove-btn:hover {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
  transform: rotate(15deg);
}

/* 订单摘要区域 */
.cart-summary {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  height: fit-content;
  position: sticky;
  top: 100px;
  animation: fadeIn 0.8s ease;
}

.summary-title {
  font-size: 1.7rem;
  margin-bottom: 25px;
  color: #2c3e50;
  border-bottom: 2px solid #f1f2f6;
  padding-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 18px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f2f6;
}

.summary-label {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.summary-value {
  font-weight: 600;
  font-size: 1.1rem;
}

.grand-total {
  font-size: 1.5rem;
  color: #e74c3c;
  font-weight: 800;
}

.discount-section {
  margin: 25px 0;
}

.discount-label {
  display: block;
  margin-bottom: 12px;
  color: #7f8c8d;
  font-weight: 600;
}

.discount-input {
  width: 100%;
  padding: 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  margin-bottom: 15px;
}

.apply-btn {
  width: 100%;
  padding: 14px;
  background: #2c3e50;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.apply-btn:hover {
  background: #1a252f;
}

.checkout-btn {
  width: 100%;
  padding: 16px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1.2rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 15px;
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
}

.checkout-btn:hover {
  background: #2980b9;
  transform: translateY(-3px);
  box-shadow: 0 6px 15px rgba(52, 152, 219, 0.4);
}

/* 空购物车样式 */
.empty-cart {
  text-align: center;
  padding: 60px 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  max-width: 600px;
  margin: 0 auto;
  animation: fadeIn 0.8s ease;
}

.empty-cart i {
  font-size: 6rem;
  color: #d1d8e0;
  margin-bottom: 25px;
  animation: bounce 2s infinite;
}

.empty-cart h2 {
  color: #2c3e50;
  margin-bottom: 20px;
  font-size: 2.2rem;
}

.empty-cart p {
  color: #7f8c8d;
  margin-bottom: 30px;
  font-size: 1.2rem;
  line-height: 1.6;
}

.continue-btn {
  padding: 14px 40px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.continue-btn:hover {
  background: #2980b9;
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

/* 加载状态 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

.loader {
  text-align: center;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 5px solid #f3f3f3;
  border-top: 5px solid #3498db;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误状态 */
.error-container {
  text-align: center;
  padding: 60px 30px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  max-width: 600px;
  margin: 0 auto;
}

.error-container i {
  font-size: 4rem;
  color: #e74c3c;
  margin-bottom: 20px;
}

.error-container h2 {
  color: #2c3e50;
  margin-bottom: 15px;
}

.error-container p {
  color: #7f8c8d;
  margin-bottom: 30px;
  font-size: 1.1rem;
}

.retry-btn {
  padding: 12px 30px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.retry-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

/* 通知消息 */
.notification {
  position: fixed;
  top: 20px;
  right: 20px;
  color: white;
  padding: 15px 25px;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
  z-index: 2000;
  display: flex;
  align-items: center;
  gap: 10px;
  animation: slideInRight 0.5s ease, fadeOut 0.5s ease 2.5s forwards;
}

.notification.success {
  background: #2ecc71;
}

.notification.error {
  background: #e74c3c;
}

.notification.warning {
  background: #f39c12;
}

@keyframes slideInRight {
  from { transform: translateX(100%); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

@keyframes fadeOut {
  from { opacity: 1; }
  to { opacity: 0; }
}

/* 动画 */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {transform: translateY(0);}
  40% {transform: translateY(-30px);}
  60% {transform: translateY(-15px);}
}

/* 响应式设计 */
@media (max-width: 900px) {
  .cart-content {
    flex-direction: column;
  }

  .cart-summary {
    position: relative;
    top: 0;
  }
}

@media (max-width: 768px) {
  .top-navbar {
    padding: 10px 0;
  }

  .nav-container {
    flex-direction: column;
    gap: 15px;
  }

  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
  }

  .cart-header h1 {
    font-size: 2.2rem;
  }

  .cart-item {
    flex-direction: column;
  }

  .item-image {
    width: 100%;
    height: 220px;
  }

  .item-controls {
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 480px) {
  .cart-header h1 {
    font-size: 2rem;
  }

  .item-name {
    font-size: 1.3rem;
  }

  .item-price, .item-total {
    font-size: 1.2rem;
  }

  .summary-title {
    font-size: 1.5rem;
  }

  .cart-container {
    padding: 10px;
    padding-top: 100px;
  }
}
</style>