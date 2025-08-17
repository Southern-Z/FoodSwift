<script>
import { ref, reactive, onMounted, computed } from 'vue';
import request from '@/api/request';



export default {
  name: "OrderView",
  setup() {
    // 状态管理
    const products = ref([]);
    const cartCount = ref(0);
    const selectedCategory = ref('all');
    const toastMessage = ref('');
    const showToast = ref(false);
    const searchQuery = ref(''); // 添加搜索查询状态
    // 购物车数据
    const cart = reactive({
      total: 0
    });

    // 获取商品数据
    const fetchProducts = async () => {
      try {
        const response = await request.post('/product/get');
        // 为每个商品添加初始数量
        products.value = response.data.map(product => ({
          ...product,
          quantity: 1
        }));
        console.log(response);
      } catch (error) {
        console.error('获取商品失败:', error);
      }
    };

    // 获取购物车数据
    const fetchCart = async () => {
      try {
        const response = await request.post('/cart/getMoney');
        console.log(response);
        cart.total=response.total;
        cartCount.value = response.count;
        console.log("购物车数量",cartCount.value);
      } catch (error) {
        console.error('获取购物车失败:', error);
      }
    };

    // 加入购物车
    const addToCart = async (product) => {
      try {
        const response = await request.post('/cart/add', {
          productId: product.id,
          quantity: product.quantity
        });

        if (response.success) {
          // 更新购物车数据
          fetchCart();
          // 显示提示信息
          showToastMessage(`已添加${product.quantity}份${product.name}`);
        }
      } catch (error) {
        console.error('添加到购物车失败:', error);
      }
    };

    // 清空购物车
    const clearCart = async () => {
      try {
        const response = await request.post('/cart/clear');
        if (response.success) {
          cart.total = 0;
          cartCount.value = 0;
          showToastMessage('购物车已清空');
        }
      } catch (error) {
        console.error('清空购物车失败:', error);
      }
    };

    // 显示提示信息
    const showToastMessage = (message) => {
      toastMessage.value = message;
      showToast.value = true;
      setTimeout(() => {
        showToast.value = false;
      }, 2500);
    };

    // 商品分类过滤
    const filteredProducts = computed(() => {
      let filtered = products.value;

      // 应用分类过滤
      if (selectedCategory.value !== 'all') {
        filtered = filtered.filter(product => product.type === selectedCategory.value);
      }

      // 应用搜索过滤
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase();
        filtered = filtered.filter(product =>
            product.name.toLowerCase().includes(query)
        );
      }

      return filtered;
    });

    // 是否有商品
    const hasProducts = computed(() => products.value.length > 0);

    // 是否有过滤后的商品
    const hasFilteredProducts = computed(() => filteredProducts.value.length > 0);

    // 库存状态
    const getStockStatus = (stock) => {
      if (stock <= 0) return { class: 'out-stock', text: '已售罄' };
      if (stock <= 50) return { class: 'low-stock', text: `仅剩${stock}份` };
      return { class: 'in-stock', text: '库存充足' };
    };

    // 初始化数据
    onMounted(() => {
      fetchProducts();
      fetchCart();
    });

    return {
      products,
      cartCount,
      selectedCategory,
      toastMessage,
      showToast,
      cart,
      filteredProducts,
      hasProducts,
      hasFilteredProducts,
      fetchProducts,
      fetchCart,
      addToCart,
      clearCart,
      showToastMessage,
      getStockStatus,
      searchQuery
    };
  }
};
</script>

<template>
  <!-- 顶部导航栏 -->
  <div class="top-navbar">
    <div class="nav-container">
      <div class="logo">
        <div class="logo-icon">F</div>
        <span>FoodSwift</span>
      </div>

      <div class="nav-links">
        <router-link to="/order" class="nav-link active">
          <span class="nav-icon">🍔</span>点餐
        </router-link>
        <router-link to="/cart" class="nav-link">
          <i class="fas fa-shopping-cart cart-icon"></i>购物车
          <span v-if="cartCount > 0" class="cart-count">{{ cartCount }}</span>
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

  <!-- 页面主要内容 -->
  <div class="page-content" style="margin-top: 100px;">
    <div class="welcome-section">
      <h1>欢迎来到美食点餐系统</h1>
      <p>精选美味佳肴，即刻享用，让美食与快乐同行</p>
      <!-- 添加搜索框 -->
      <div class="search-container">
        <div class="search-box">
          <i class="fas fa-search search-icon"></i>
          <input
              type="text"
              v-model="searchQuery"
              placeholder="搜索美食..."
              class="search-input"
          >
          <button
              v-if="searchQuery"
              @click="searchQuery = ''"
              class="clear-search-btn"
          >
            <i class="fas fa-times"></i>
          </button>
        </div>
      </div>

      <div class="category-tabs">
        <button
            class="category-btn"
            :class="{ active: selectedCategory === 'all' }"
            @click="selectedCategory = 'all'"
            data-category="all"
        >
          全部美食
        </button>
        <button
            class="category-btn"
            :class="{ active: selectedCategory === '主食' }"
            @click="selectedCategory = '主食'"
            data-category="主食"
        >
          主食
        </button>
        <button
            class="category-btn"
            :class="{ active: selectedCategory === '甜品' }"
            @click="selectedCategory = '甜品'"
            data-category="甜品"
        >
          甜品
        </button>
        <button
            class="category-btn"
            :class="{ active: selectedCategory === '饮品' }"
            @click="selectedCategory = '饮品'"
            data-category="饮品"
        >
          饮品
        </button>
        <button
            class="category-btn"
            :class="{ active: selectedCategory === '小食' }"
            @click="selectedCategory = '小食'"
            data-category="小食"
        >
          小食
        </button>
      </div>
    </div>

    <div class="filter-empty" v-if="hasProducts && !hasFilteredProducts">
      <h3>该分类暂无商品</h3>
      <p>请选择其他分类或稍后再来查看</p>
    </div>

    <div class="products-grid">
      <!-- 无商品状态 -->
      <div v-if="!hasProducts" class="empty-state">
        <h3>暂无商品信息</h3>
        <p>请稍后再来查看，或联系管理员添加商品</p>
      </div>

      <!-- 商品列表 -->
      <div
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-card"
          :data-category="product.type"
      >
        <div class="product-image">
          <img v-if="product.url" :src="product.url" :alt="product.name">
          <div v-else style="display: flex; align-items: center; justify-content: center; height: 100%; color: #888; font-weight: 600;">
            暂无图片
          </div>
          <div class="product-badge">{{ product.type }}</div>
        </div>
        <div class="product-info">
          <h3 class="product-title">{{ product.name }}</h3>
          <p class="product-desc">{{ product.description }}</p>
          <div class="product-meta">
            <div class="product-price">¥{{ product.price.toFixed(2) }}</div>
            <div class="product-stock" :class="getStockStatus(product.stock).class">
              {{ getStockStatus(product.stock).text }}
            </div>
          </div>
          <div class="product-actions">
            <div class="quantity-control">
              <button
                  class="quantity-btn minus"
                  @click="product.quantity > 1 ? product.quantity-- : null"
                  :disabled="product.stock <= 0"
              >
                -
              </button>
              <input
                  type="number"
                  class="quantity-input"
                  v-model.number="product.quantity"
                  min="1"
                  :max="product.stock"
              >
              <button
                  class="quantity-btn plus"
                  @click="product.quantity < product.stock ? product.quantity++ : null"
                  :disabled="product.stock <= 0"
              >
                +
              </button>
            </div>
            <button
                class="add-to-cart-btn"
                @click="addToCart(product)"
                :disabled="product.stock <= 0"
            >
              <svg class="cart-icon" xmlns="http://www.w3.org/2000/svg" width="18" height="18" fill="currentColor" viewBox="0 0 16 16">
                <path d="M0 1.5A.5.5 0 0 1 .5 1H2a.5.5 0 0 1 .485.379L2.89 3H14.5a.5.5 0 0 1 .491.592l-1.5 8A.5.5 0 0 1 13 12H4a.5.5 0 0 1-.491-.408L2.01 3.607 1.61 2H.5a.5.5 0 0 1-.5-.5zM5 12a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm7 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm-7 1a1 1 0 1 1 0 2 1 1 0 0 1 0-2zm7 0a1 1 0 1 1 0 2 1 1 0 0 1 0-2z"/>
              </svg>
              加入购物车
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 购物车摘要 -->
  <div class="cart-summary">
    <div class="cart-info">
      <span class="cart-label">总金额:</span>
      <span class="cart-total">¥{{ cart.total.toFixed(2) }}</span>
    </div>
    <div class="cart-actions">
      <button class="cart-btn clear-btn" @click="clearCart">清空购物车</button>
      <router-link to="/cart">
        <button class="cart-btn checkout-btn" :disabled="cartCount === 0">去结算</button>
      </router-link>
    </div>
  </div>

  <!-- 提示信息 -->
  <div v-if="showToast" class="toast">
    {{ toastMessage }}
  </div>
</template>

<style scoped>
/* 添加搜索框样式 */
.search-container {
  max-width: 600px;
  margin: 20px auto 30px;
  position: relative;
}

.search-box {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 40px;
  padding: 10px 20px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
}

.search-box:focus-within {
  box-shadow: 0 5px 20px rgba(52, 152, 219, 0.3);
  border-color: #3498db;
}

.search-icon {
  color: #7f8c8d;
  font-size: 1.2rem;
  margin-right: 12px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 1.1rem;
  padding: 8px 0;
  background: transparent;
}

.clear-search-btn {
  background: none;
  border: none;
  color: #7f8c8d;
  cursor: pointer;
  font-size: 1rem;
  padding: 5px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.clear-search-btn:hover {
  color: #e74c3c;
  background: #f9f9f9;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .search-container {
    margin: 15px auto 20px;
    max-width: 90%;
  }

  .search-box {
    padding: 8px 15px;
  }

  .search-input {
    font-size: 1rem;
  }
}
:root {
  --primary: #3498db;
  --primary-dark: #2980b9;
  --secondary: #2c3e50;
  --accent: #fffa00;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --success: #2ecc71;
  --shadow: 0 5px 15px rgba(0,0,0,0.1);
  --transition: all 0.3s ease;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

body {
  background: #f8f9fa;
  color: #333;
  min-height: 100vh;
  padding-top: var(--nav-height);
}

.cart-count {
  position: absolute;
  top: -5px;
  right: -5px;
  background: rgba(253, 0, 0, 0.95);
  color: #fffb00;
  font-size: 0.7rem;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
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
  height: var(--nav-height);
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
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-section h1 {
  font-size: 2.8rem;
  margin-bottom: 15px;
  color: #2c3e50;
  font-weight: 800;
}

.welcome-section p {
  font-size: 1.2rem;
  color: #7f8c8d;
  max-width: 700px;
  margin: 0 auto 30px;
  line-height: 1.6;
}

.category-tabs {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 30px;
}

.category-btn {
  background: white;
  border: 2px solid #e0e0e0;
  padding: 10px 25px;
  margin: 0;
  font-size: 1.05rem;
  cursor: pointer;
  border-radius: 30px;
  transition: all 0.3s ease;
  font-weight: 600;
  color: #555;
}

.category-btn:hover, .category-btn.active {
  background: linear-gradient(135deg, var(--primary), var(--secondary));
  color: #6393ea;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
}

.product-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  position: relative;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.15);
}

.product-image {
  height: 200px;
  width: 100%;
  background: linear-gradient(45deg, #f1f1f1, #e0e0e0);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background: #fffb00;
  color: var(--dark);
  padding: 6px 15px;
  border-radius: 30px;
  font-size: 0.9rem;
  font-weight: 700;
  box-shadow: 0 3px 8px rgba(0,0,0,0.1);
}

.product-info {
  padding: 20px;
}

.product-title {
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 10px;
  color: #2c3e50;
}

.product-desc {
  color: #7f8c8d;
  font-size: 0.95rem;
  margin-bottom: 15px;
  line-height: 1.5;
  min-height: 50px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.product-price {
  font-size: 1.4rem;
  font-weight: 800;
  color: var(--primary);
}

.product-stock {
  font-size: 0.9rem;
  padding: 5px 12px;
  border-radius: 20px;
  font-weight: 600;
}

.product-stock.in-stock {
  background: #e8f5e9;
  color: #2e7d32;
}

.product-stock.low-stock {
  background: #ffebee;
  color: #c62828;
}

.product-stock.out-stock {
  background: #f5f5f5;
  color: #9e9e9e;
}

.product-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.quantity-control {
  display: flex;
  align-items: center;
  border: 1px solid #e0e0e0;
  border-radius: 40px;
  overflow: hidden;
  box-shadow: 0 2px 5px rgba(0,0,0,0.05);
  flex: 1;
}

.quantity-btn {
  width: 36px;
  height: 36px;
  background: #f9f9f9;
  border: none;
  font-size: 1.3rem;
  cursor: pointer;
  transition: background 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quantity-btn:hover {
  background: #f0f0f0;
}

.quantity-input {
  width: 40px;
  height: 36px;
  border: none;
  text-align: center;
  font-size: 1.1rem;
  outline: none;
  font-weight: 600;
}

.add-to-cart-btn {
  background: linear-gradient(135deg, var(--primary), #ff5252);
  color: #3f453f;
  border: none;
  padding: 10px 20px;
  border-radius: 40px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
  flex: 2;
  justify-content: center;
}

.add-to-cart-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(255, 107, 107, 0.4);
}

.add-to-cart-btn:disabled {
  background: #8f978f;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.cart-summary {
  opacity: 0.7;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.97);
  padding: 5px 20px;
  box-shadow: 0 -5px 25px rgba(0,0,0,0.12);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
  border-top: 2px solid #f0f0f0;
}

.cart-info {
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  gap: 8px;
}

.cart-label {
  font-weight: 600;
  color: #555;
}

.cart-total {
  color: var(--primary);
  font-weight: 800;
  font-size: 1.4rem;
}

.cart-actions {
  display: flex;
  gap: 15px;
}

.cart-btn {
  padding: 12px 25px;
  border-radius: 40px;
  font-weight: 600;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s ease;
  border: none;
}

.clear-btn {
  background: #efe2f6;
  color: #666;
  border: 1px solid #e0e0e0;
}

.clear-btn:hover {
  background: #e9e9e9;
  box-shadow: 0 3px 8px rgba(0,0,0,0.08);
}

.checkout-btn {
  background: #8e44ad;
  color: #ffffff;
  box-shadow: 0 4px 15px rgba(78, 205, 196, 0.35);
}

.checkout-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(78, 205, 196, 0.45);
}

.checkout-btn:disabled {
  background: #cccccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.toast {
  position: fixed;
  bottom: 100px;
  right: 25px;
  background: #3db9b1;
  color: white;
  padding: 16px 24px;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0,0,0,0.2);
  animation: fadeIn 0.4s, fadeOut 0.4s 2.6s forwards;
  z-index: 1000;
  font-size: 1rem;
  font-weight: 500;
  max-width: 350px;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeOut {
  from { opacity: 1; }
  to { opacity: 0; }
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 50px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.05);
}

.empty-state h3 {
  color: #666;
  margin-bottom: 15px;
  font-size: 1.6rem;
}

.empty-state p {
  color: #888;
  font-size: 1.1rem;
  max-width: 500px;
  margin: 0 auto;
}

.cart-icon {
  color: #2c3e50;
  margin-right: 6px;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .products-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }

  .welcome-section h1 {
    font-size: 2.2rem;
  }
}

@media (max-width: 768px) {
  .top-navbar {
    padding: 10px 0;
    height: auto;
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

  .nav-link {
    padding: 6px 12px;
    font-size: 1rem;
  }

  body {
    padding-top: 120px;
  }

  .cart-summary {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
    padding: 15px;
  }

  .cart-actions {
    justify-content: space-between;
  }

  .cart-btn {
    padding: 10px 15px;
    font-size: 0.95rem;
    flex: 1;
  }

  .product-actions {
    flex-direction: column;
  }

  .quantity-control {
    width: 100%;
  }

  .add-to-cart-btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .products-grid {
    grid-template-columns: 1fr;
  }

  .category-tabs {
    flex-direction: column;
    align-items: stretch;
  }

  .category-btn {
    width: 100%;
  }
}

/* 添加空状态提示样式 */
.filter-empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 30px;
  background: #f8f9fa;
  border-radius: 16px;
  margin: 20px 0;
}

.filter-empty h3 {
  color: #666;
  margin-bottom: 10px;
}
</style>