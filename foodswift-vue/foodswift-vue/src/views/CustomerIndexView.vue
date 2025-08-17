<template>
  <div class="customer-index">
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
          <router-link to="/order-history" class="nav-link">
            <span class="nav-icon">📋</span>我的订单
          </router-link>
          <router-link to="/comment" class="nav-link">
            <span class="nav-icon">👥</span>社区
          </router-link>
          <router-link to="/customer" class="nav-link active">
            <span class="nav-icon">👤</span>个人中心
          </router-link>
        </div>
      </div>
    </div>

    <div class="page-content">
      <div class="container">
        <header>
          <button class="close-btn" @click="closePage">✕</button>
          <h1>个人中心</h1>
          <p class="subtitle">管理您的账户信息、钱包和订单</p>
        </header>

        <div class="content">
          <div class="user-info">
            <div v-if="!user.url" class="user-icon">👤</div>
            <img v-if="user.url" :src="user.url" class="user-icon" alt="用户头像">
            <div class="user-details">
              <div class="user-name">{{ user.userName }}</div>
              <div class="user-wallet">
                <span>💰</span>
                <span>钱包余额: ¥{{ formatCurrency(user.balance) }}</span>
              </div>
            </div>
          </div>

          <div class="avatar-section">
            <div
                class="avatar-container"
                :class="{ active: avatarActive }"
                @click="toggleAvatarActions"
            >
              <div class="avatar-display">
                <img v-if="user.url" :src="user.url" alt="用户头像">
                <div v-else class="avatar-placeholder">👤</div>
              </div>

              <div class="avatar-overlay">
                <div class="avatar-overlay-text">点击管理头像</div>
              </div>

              <div class="avatar-actions">
                <button class="action-btn upload-btn" @click.stop="triggerFileInput">
                  <span>📤</span> 上传新头像
                </button>
                <button class="action-btn view-btn" @click.stop="viewAvatar">
                  <span>👁️</span> 查看当前头像
                </button>
              </div>
            </div>
          </div>

          <!-- 功能区 -->
          <div class="function-grid">
            <div class="function-card" @click="showProfileModal">
              <div class="card-icon">👤</div>
              <h3>个人信息</h3>
              <p>查看和编辑您的个人资料</p>
            </div>

            <div class="function-card" @click="showWalletModal">
              <div class="card-icon">💰</div>
              <h3>我的钱包</h3>
              <p>管理余额、充值和提现</p>
            </div>

            <div class="function-card logout-card" @click="showLogoutModal">
              <div class="card-icon">🚪</div>
              <h3>退出登录</h3>
              <p>安全退出当前账号</p>
            </div>
          </div>

          <input
              type="file"
              ref="fileInput"
              accept="image/*"
              style="display: none"
              @change="uploadAvatar"
          >

          <div class="result-section" v-if="uploadResult" :style="{ display: uploadResult ? 'block' : 'none' }">
            <div v-if="uploadStatus === 'uploading'" class="message">上传中，请稍候...</div>
            <div v-else-if="uploadStatus === 'success'" class="message success">头像上传成功！</div>
            <div v-else-if="uploadStatus === 'error'" class="message error">上传失败，请重试</div>
            <img v-if="previewAvatar" :src="previewAvatar" class="avatar-preview" alt="头像">
          </div>
        </div>
      </div>
    </div>

    <!-- 个人信息模态框 -->
    <div class="modal" v-show="showProfile" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>个人信息</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">姓名：</div>
          <div class="detail-value">{{ user.name }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">性别：</div>
          <div class="detail-value">{{ user.gender }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">手机号：</div>
          <div class="detail-value">{{ user.telephone }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">出生日期：</div>
          <div class="detail-value">{{ formatDate(user.birthday) }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">收货地址：</div>
          <div class="detail-value">{{ user.address }}</div>
        </div>
        <button class="action-btn" style="margin-top: 20px; width: 100%;" @click="showEditProfileModal">
          编辑个人信息
        </button>
      </div>
    </div>

    <!-- 编辑个人信息模态框 -->
    <div class="modal" v-show="showEditProfile" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>编辑个人信息</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>
        <div class="edit-form">
          <form>
            <div class="form-group">
              <label class="form-label">姓名</label>
              <input type="text" class="form-control" v-model="editForm.name" >
            </div>

            <div class="form-group">
              <label class="form-label">性别</label>
              <div class="radio-group">
                <label class="radio-option">
                  <input type="radio" name="gender" value="男" v-model="editForm.gender"> 男
                </label>
                <label class="radio-option">
                  <input type="radio" name="gender" value="女" v-model="editForm.gender"> 女
                </label>
                <label class="radio-option">
                  <input type="radio" name="gender" value="其他" v-model="editForm.gender"> 其他
                </label>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">手机号</label>
              <input type="tel" class="form-control" v-model="editForm.telephone">
            </div>

            <div class="form-group">
              <label class="form-label">出生日期</label>
              <input type="date" class="form-control" v-model="editForm.birthday">
            </div>

            <div class="form-group">
              <label class="form-label">收货地址</label>
              <input type="text" class="form-control" v-model="editForm.address">
            </div>

            <div class="form-buttons">
              <button type="button" class="cancel-btn" @click="closeModals">取消</button>
              <button type="button" class="save-btn" @click="saveProfile">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 钱包模态框 -->
    <div class="modal" v-show="showWallet" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>我的钱包</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>

        <div class="wallet-balance">{{ formatCurrency(user.balance) }}</div>
        <div class="balance-label">当前可用余额</div>

        <form @submit.prevent="processWalletAction">
          <div class="amount-input">
            <span class="currency-symbol">¥</span>
            <input
                type="number"
                v-model.number="walletForm.amount"
                placeholder="0.00"
                min="0"
                step="0.01"
                @focus="selectAmount"
            >
          </div>

          <div class="payment-methods">
            <h3>选择支付方式</h3>
            <div class="payment-options">
              <div
                  class="payment-option"
                  :class="{ selected: walletForm.paymentMethod === 'alipay' }"
                  @click="walletForm.paymentMethod = 'alipay'"
              >
                <i class="payment-icon fab fa-alipay"></i>
                <span class="payment-name">支付宝</span>
              </div>
              <div
                  class="payment-option"
                  :class="{ selected: walletForm.paymentMethod === 'wechat' }"
                  @click="walletForm.paymentMethod = 'wechat'"
              >
                <i class="payment-icon fab fa-weixin"></i>
                <span class="payment-name">微信支付</span>
              </div>
              <div
                  class="payment-option"
                  :class="{ selected: walletForm.paymentMethod === 'bank' }"
                  @click="walletForm.paymentMethod = 'bank'"
              >
                <i class="payment-icon fas fa-credit-card"></i>
                <span class="payment-name">银行卡</span>
              </div>
              <div
                  class="payment-option"
                  :class="{ selected: walletForm.paymentMethod === 'paypal' }"
                  @click="walletForm.paymentMethod = 'paypal'"
              >
                <i class="payment-icon fab fa-paypal"></i>
                <span class="payment-name">PayPal</span>
              </div>
            </div>
          </div>

          <div class="action-buttons">
            <button
                type="submit"
                class="action-btn recharge-btn"
                @click="walletForm.actionType = 'recharge'"
            >
              <i class="fas fa-plus-circle"></i> 充值
            </button>
            <button
                type="submit"
                class="action-btn withdraw-btn"
                @click="walletForm.actionType = 'withdraw'"
            >
              <i class="fas fa-minus-circle"></i> 提现
            </button>
          </div>
        </form>

        <div class="transactions">
          <div class="transaction-header">
            <div>交易信息</div>
            <div>交易类型</div>
            <div>交易时间</div>
            <div>金额</div>
          </div>
          <div class="transaction-list">
            <template v-if="transactions.length">
              <div
                  class="transaction-item"
                  v-for="(transaction, index) in transactions"
                  :key="index"
              >
                <div class="transaction-details">
                  <div class="transaction-title">
                    {{ getTransactionTypeText(transaction.type) }}
                    <span v-if="transaction.type === 'payment'">#{{ transaction.relatedOrder }}</span>
                  </div>
                  <div class="transaction-subtitle">交易号: {{ transaction.tradeNo }}</div>
                </div>
                <div>
                  <span :class="['transaction-type', getTypeClass(transaction.type)]">
                    {{ getTransactionTypeText(transaction.type) }}
                  </span>
                </div>
                <div>
                  <div class="transaction-subtitle">{{ transaction.tradeTime }}</div>
                </div>
                <div :class="['transaction-amount', transaction.amount >= 0 ? 'positive' : 'negative']">
                  {{ transaction.amount >= 0 ? '+' : '' }}¥{{ Math.abs(transaction.amount).toFixed(2) }}
                </div>
              </div>
            </template>
            <div v-else class="empty-state">
              <div class="empty-icon">
                <i class="far fa-file-alt"></i>
              </div>
              <p class="empty-text">暂无交易记录</p>
              <p>您还没有任何交易记录，请进行充值或消费</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 退出登录模态框 -->
    <div class="modal" v-show="showLogout" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>退出登录</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>
        <div class="logout-confirm">
          <div style="font-size: 1.2rem; margin-bottom: 10px;">确定要退出登录吗？</div>
          <p style="color: #7f8c8d;">退出后需要重新登录才能访问FoodSwift</p>

          <div class="logout-buttons">
            <button class="confirm-btn yes-btn" @click="logout">确定退出</button>
            <button class="confirm-btn no-btn" @click="closeModals">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request  from '@/api/request';// 导入封装好的请求实例

export default {
  name: 'CustomerIndexView',
  setup() {
    const router = useRouter();

    // 用户信息
    const user = reactive({
      id:0,
      userName: "",
      balance: 0,
      name: "",
      gender: "",
      telephone: "",
      birthday: "",
      address: "",
      url: null
    });
    // 获取用户信息
    const fetchUserInfo = async () => {
      try {
        const response = await request.post('/customer/info');
        Object.assign(user, response.data);
        console.log("个人信息",response);
      } catch (error) {
        console.error("获取用户信息失败:", error);
      }
    };

    // 购物车数量
    const cartCount = ref(0);

    // 交易记录
    const transactions = ref([]);

    // 模态框状态
    const showProfile = ref(false);
    const showEditProfile = ref(false);
    const showWallet = ref(false);
    const showLogout = ref(false);
    const avatarActive = ref(false);
    const uploadResult = ref(false);
    const uploadStatus = ref(null);
    const previewAvatar = ref(null);
    const fileInput = ref(null);

    // 编辑表单
    const editForm = reactive({
      name: user.name,
      gender: user.gender,
      telephone: user.telephone,
      birthday: user.birthday,
      address: user.address
    });

    // 钱包表单
    const walletForm = reactive({
      amount: null,
      paymentMethod: "alipay",
      actionType: "recharge"
    });

    // 格式化货币
    const formatCurrency = (value) => {
      return value.toFixed(2);
    };

    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return "未设置";
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN');
    };

    // 获取钱包信息
    const fetchWalletInfo = async () => {
      console.log(user)
      try {
        const response = await request.post('/customer/wallet');
        console.log(response);
        transactions.value = response.transactions || [];
      } catch (error) {
        console.error("获取钱包信息失败:", error);
      }
    };

    // 获取购物车数量
    const fetchCartCount = async () => {
      try {
        const response = await request.post('/cart/count');
        console.log(response);
        cartCount.value = response.count;
      } catch (error) {
        console.error("获取购物车数量失败:", error);
      }
    };

    // 组件挂载时加载数据
    onMounted(() => {
      fetchUserInfo();
      fetchWalletInfo();
      fetchCartCount();
    });

    // 切换头像操作
    const toggleAvatarActions = () => {
      if (!user.url) {
        fileInput.value.click();
      } else {
        avatarActive.value = !avatarActive.value;
      }
    };

    // 触发文件选择
    const triggerFileInput = () => {
      fileInput.value.click();
      avatarActive.value = false;
    };

    // 查看头像
    const viewAvatar = () => {
      if (user.url) {
        window.open(user.url, '_blank');
      }
      avatarActive.value = false;
    };

    // 上传头像
    const uploadAvatar = async (event) => {
      const file = event.target.files[0];
      if (!file) return;

      uploadResult.value = true;
      uploadStatus.value = "uploading";

      const formData = new FormData();
      formData.append('file', file);
      try {
        const response = await request.post('/customer/avatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        console.log(response);
        // 预览图片
        const reader = new FileReader();
        reader.onload = (e) => {
          previewAvatar.value = e.target.result;
          user.url = response.avatarUrl;
          uploadStatus.value = "success";
        };
        reader.readAsDataURL(file);
      } catch (error) {
        console.error("上传头像失败:", error);
        uploadStatus.value = "error";
      } finally {
        // 重置文件输入
        event.target.value = '';
      }
    };

    // 关闭页面
    const closePage = () => {
      router.back();
    };

    // 显示个人资料模态框
    const showProfileModal = () => {
      showProfile.value = true;
    };

    // 显示编辑资料模态框
    const showEditProfileModal = () => {
      // 将当前用户信息复制到编辑表单
      editForm.name = user.name;
      editForm.gender = user.gender;
      editForm.telephone = user.telephone;
      editForm.address = user.address;

      // 转换生日格式为 YYYY-MM-DD
      if (user.birthday) {
        const date = new Date(user.birthday);
        editForm.birthday = date.toISOString().split('T')[0];
      } else {
        editForm.birthday = '';
      }
      showProfile.value = false;
      showEditProfile.value = true;

    };

    // 显示钱包模态框
    const showWalletModal = () => {
      showWallet.value = true;
    };

    // 显示退出登录模态框
    const showLogoutModal = () => {
      showLogout.value = true;
    };

    // 关闭所有模态框
    const closeModals = () => {
      showProfile.value = false;
      showEditProfile.value = false;
      showWallet.value = false;
      showLogout.value = false;
    };

    // 保存个人资料
    const saveProfile = async () => {
      try {
        await request.post('/customer/update', editForm);
        Object.assign(user, editForm);
        closeModals();
      } catch (error) {
        console.error("保存个人信息失败:", error);
        alert('保存失败，请重试');
      }

    };

    // 处理钱包操作
    const processWalletAction = async () => {
      if (!walletForm.amount || walletForm.amount <= 0) {
        alert('请输入有效的金额（正数）');
        return;
      }

      try {
        const response = await request.post('/customer/transaction', {
          amount: walletForm.amount,
          type: walletForm.actionType,
          paymentMethod: walletForm.paymentMethod
        });
        console.log(response)
        // 更新钱包余额
        user.balance = response.data.balance;

        // 添加交易记录
        transactions.value.unshift(response.data.transaction);

        // 重置表单
        walletForm.amount = null;
      } catch (error) {
        console.error("钱包操作失败:", error);
        let errorMessage = '操作失败，请重试';
        if (error.response) {
          switch (error.response.status) {
            case 400: errorMessage = '金额无效'; break;
            case 402: errorMessage = '余额不足'; break;
            case 500: errorMessage = '服务器错误'; break;
          }
        }
        alert(errorMessage);
      }
      window.location.reload();//刷新
    };
    // 选择金额输入
    const selectAmount = (event) => {
      event.target.select();
    };

    // 退出登录
    const logout = async () => {
      try {

        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        router.push('/');
      } catch (error) {
        console.error("退出登录失败:", error);
      }
    };


    // 获取交易类型文本
    const getTransactionTypeText = (type) => {
      switch(type) {
        case "recharge": return "充值";
        case "withdraw": return "提现";
        case "payment": return "订单支付";
        default: return "其他";
      }
    };

    // 获取交易类型样式类
    const getTypeClass = (type) => {
      switch(type) {
        case "recharge": return "type-recharge";
        case "withdraw": return "type-withdraw";
        case "payment": return "type-payment";
        default: return "";
      }
    };

    return {
      user,
      cartCount,
      transactions,
      showProfile,
      showEditProfile,
      showWallet,
      showLogout,
      avatarActive,
      uploadResult,
      uploadStatus,
      previewAvatar,
      fileInput,
      editForm,
      walletForm,
      formatCurrency,
      formatDate,
      toggleAvatarActions,
      triggerFileInput,
      viewAvatar,
      uploadAvatar,
      closePage,
      showProfileModal,
      showEditProfileModal,
      showWalletModal,
      showLogoutModal,
      closeModals,
      saveProfile,
      processWalletAction,
      selectAmount,
      logout,
      getTransactionTypeText,
      getTypeClass
    };
  }
};
</script>

<style scoped>
/* 根变量 */
:root {
  --primary: #3498db;
  --primary-dark: #2980b9;
  --secondary: #2c3e50;
  --accent: #fffb00;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --success: #2ecc71;
  --shadow: 0 5px 15px rgba(0,0,0,0.1);
  --transition: all 0.3s ease;
}

/* 重置样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

body {
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.customer-index {
  width: 100%;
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

.user-name {
  font-weight: 600;
  color: #2c3e50;
}

/* 调整容器位置 */
.page-content {
  margin-top: 80px; /* 为导航栏留出空间 */
  padding: 20px;
  width: 100%;
  display: flex;
  justify-content: center;
}

.container {
  width: 100%;
  max-width: 1200px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

/* 调整头部位置 */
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
  display: flex;
  flex-direction: column;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 40px;
  background: #f8f9fa;
  padding: 20px;
  border-radius: 15px;
  width: 100%;
  max-width: 800px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.user-icon {
  font-size: 3rem;
  color: #3498db;
  background: #e3f2fd;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 1.8rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.user-wallet {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #e8f5e9;
  padding: 8px 15px;
  border-radius: 30px;
  font-weight: 500;
  color: #2e7d32;
  width: fit-content;
}

.avatar-section {
  position: relative;
  margin-bottom: 40px;
}

.avatar-container {
  position: relative;
  width: 220px;
  height: 220px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-container:hover {
  transform: scale(1.05);
}

.avatar-display {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  overflow: hidden;
  border: 5px solid white;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  background: linear-gradient(45deg, #e0e0e0, #f5f5f5);
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
}

.avatar-display img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 5rem;
  color: #95a5a6;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay-text {
  color: white;
  font-size: 1.2rem;
  font-weight: 500;
  text-align: center;
  margin-bottom: 15px;
}

.avatar-actions {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  gap: 15px;
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
  z-index: 10;
}

.avatar-container.active .avatar-actions {
  opacity: 1;
  pointer-events: all;
}

.avatar-container.active .avatar-overlay {
  opacity: 1;
}

.action-btn {
  padding: 12px 25px;
  border-radius: 50px;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 180px;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(0,0,0,0.15);
}

.upload-btn {
  background: #3498db;
  color: white;
}

.view-btn {
  background: #2ecc71;
  color: white;
}

.upload-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(52, 152, 219, 0.3);
}

.view-btn:hover {
  background: #27ae60;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(46, 204, 113, 0.3);
}

.file-input-wrapper {
  display: none;
}

.result-section {
  width: 100%;
  max-width: 600px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 15px;
  margin-top: 20px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
  text-align: center;
  display: none;
}

.message {
  font-size: 1.2rem;
  font-weight: 500;
  margin-bottom: 15px;
  padding: 15px;
  border-radius: 10px;
}

.avatar-preview {
  max-width: 150px;
  max-height: 150px;
  border-radius: 50%;
  margin: 20px auto;
  display: none;
  border: 3px solid #3498db;
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

/* 功能区样式 */
.function-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 25px;
  width: 100%;
  max-width: 900px;
  margin: 30px 0;
}

.function-card {
  background: white;
  border-radius: 15px;
  padding: 25px 20px;
  text-align: center;
  box-shadow: 0 5px 20px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  text-decoration: none;
  color: inherit;
  border: 2px solid transparent;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.function-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.12);
  border-color: #3498db;
}

.card-icon {
  font-size: 2.8rem;
  margin-bottom: 15px;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f0f7ff;
  transition: all 0.3s ease;
}

.function-card:hover .card-icon {
  background: #3498db;
  color: white;
  transform: scale(1.1);
}

.function-card h3 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 1.4rem;
}

.function-card p {
  color: #7f8c8d;
  font-size: 1rem;
  line-height: 1.5;
}

.logout-card {
  border-color: #ffebee;
}

.logout-card:hover {
  border-color: #e53935;
}

.logout-card .card-icon {
  background: #ffebee;
}

.logout-card:hover .card-icon {
  background: #e53935;
}

/* 模态框样式 */
.modal {
  display: none;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.7);
  z-index: 1000;
  justify-content: center;
  align-items: center;
}

.modal {
  display: flex;
}

.modal-content {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 600px;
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

.user-detail-item {
  display: flex;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-label {
  width: 120px;
  font-weight: 600;
  color: #34495e;
}

.detail-value {
  flex: 1;
  color: #2c3e50;
}

/* 钱包样式 */
.wallet-balance {
  font-size: 2.5rem;
  text-align: center;
  margin: 20px 0;
  color: #27ae60;
  font-weight: 700;
}

.balance-label {
  text-align: center;
  color: #7f8c8d;
  font-size: 1.1rem;
  margin-bottom: 20px;
}

/* 金额输入 */
.amount-input {
  position: relative;
  margin-bottom: 25px;
}

.amount-input input {
  width: 100%;
  padding: 15px 20px 15px 50px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 1.5rem;
  font-weight: 600;
  text-align: right;
  transition: all 0.3s;
}

.amount-input input:focus {
  border-color: #3498db;
  outline: none;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

.currency-symbol {
  position: absolute;
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 1.8rem;
  font-weight: bold;
  color: #3498db;
}

/* 支付方式 */
.payment-methods {
  margin-bottom: 25px;
}

.payment-methods h3 {
  color: #2c3e50;
  margin-bottom: 15px;
  font-size: 1.2rem;
}

.payment-options {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 15px;
}

.payment-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-option:hover {
  border-color: #3498db;
  background: #f0f7ff;
}

.payment-option.selected {
  border-color: #3498db;
  background: #e3f2fd;
  box-shadow: 0 4px 10px rgba(52, 152, 219, 0.15);
}

.payment-icon {
  font-size: 2rem;
  margin-bottom: 10px;
  color: #3498db;
}

.payment-name {
  font-weight: 500;
  color: #2c3e50;
}

/* 操作按钮 */
.action-buttons {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-top: 25px;
}

.action-btn {
  padding: 15px;
  border-radius: 12px;
  border: none;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.action-btn:active {
  transform: translateY(1px);
}

.recharge-btn {
  background: #27ae60;
  color: white;
}

.withdraw-btn {
  background: #3498db;
  color: white;
}

.cancel-btn {
  background: #95a5a6;
  color: white;
}

/* 交易记录 */
.transactions {
  margin-top: 20px;
  background: #f8f9fa;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.transaction-header {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 1fr;
  padding: 15px 20px;
  background: #eef2f7;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
}

.transaction-list {
  max-height: 500px;
  overflow-y: auto;
}

.transaction-item {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 1fr;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  transition: background-color 0.3s;
}

.transaction-item:hover {
  background-color: #f0f7ff;
}

.transaction-details {
  display: flex;
  flex-direction: column;
}

.transaction-title {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.transaction-subtitle {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.transaction-amount {
  font-weight: 600;
  font-size: 1.1rem;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.positive {
  color: #27ae60;
}

.negative {
  color: #e74c3c;
}

.transaction-type {
  display: inline-block;
  padding: 5px 10px;
  border-radius: 15px;
  font-size: 0.9rem;
  font-weight: 500;
}

.type-recharge {
  background: rgba(46, 204, 113, 0.15);
  color: #27ae60;
}

.type-withdraw {
  background: rgba(231, 76, 60, 0.15);
  color: #e74c3c;
}

.type-payment {
  background: rgba(52, 152, 219, 0.15);
  color: #2980b9;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 50px 20px;
  color: #7f8c8d;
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

/* 编辑表单 */
.edit-form {
  padding: 20px 0;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
}

.form-control {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-control:focus {
  border-color: #3498db;
  outline: none;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

.radio-group {
  display: flex;
  gap: 15px;
  margin-top: 5px;
}

.radio-option {
  display: flex;
  align-items: center;
  gap: 5px;
}

.form-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.save-btn {
  flex: 1;
  background: #3498db;
  color: white;
  border: none;
  padding: 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.save-btn:hover {
  background: #2980b9;
}

.cancel-btn {
  flex: 1;
  background: #95a5a6;
  color: white;
  border: none;
  padding: 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  background: #7f8c8d;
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

/* 关闭按钮 */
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

/* 退出确认 */
.logout-confirm {
  text-align: center;
  padding: 20px 0;
}

.logout-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.confirm-btn {
  flex: 1;
  padding: 12px;
  border-radius: 10px;
  border: none;
  font-weight: 600;
  cursor: pointer;
}

.yes-btn {
  background: #e74c3c;
  color: white;
}

.no-btn {
  background: #7f8c8d;
  color: white;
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
  }

  .content {
    padding: 30px 15px;
  }

  .user-info {
    flex-direction: column;
    text-align: center;
  }

  .user-wallet {
    margin: 0 auto;
  }

  h1 {
    font-size: 2.2rem;
  }

  .function-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    grid-template-columns: 1fr;
  }

  .transaction-header,
  .transaction-item {
    grid-template-columns: 1fr 1fr;
    grid-template-rows: auto auto;
  }

  .transaction-details {
    grid-column: span 2;
  }

  .transaction-amount {
    grid-column: 2;
    grid-row: 2;
    justify-content: flex-start;
  }
}

@media (max-width: 480px) {
  .page-content {
    margin-top: 140px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .transaction-header,
  .transaction-item {
    grid-template-columns: 1fr;
  }

  .transaction-details {
    grid-column: span 1;
  }

  .transaction-amount {
    grid-column: 1;
    grid-row: auto;
    justify-content: flex-start;
    margin-top: 10px;
  }
}
</style>