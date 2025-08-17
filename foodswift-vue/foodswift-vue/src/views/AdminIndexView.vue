<script>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/api/request';

export default {
  name: "AdminIndexView",
  setup() {
    const router = useRouter();

    // 管理员用户信息
    const user = reactive({
      id: 0,
      userName: "",
      userType: ""
    });

    // 获取管理员信息
    const fetchAdminInfo = async () => {
      try {
        const response = await request.post('/customer/info');
        Object.assign(user, response.data);
      } catch (error) {
        console.error("获取管理员信息失败:", error);
      }
    };

    // 模态框状态
    const showProfile = ref(false);
    const showEditProfile = ref(false);
    const showLogout = ref(false);

    // 编辑表单
    const editForm = reactive({
      userName: user.userName,
      password: "",
      confirmPassword: ""
    });

    // 组件挂载时加载数据
    onMounted(() => {
      fetchAdminInfo();
    });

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
      showProfile.value = false;
      showEditProfile.value = true;
    };

    // 显示退出登录模态框
    const showLogoutModal = () => {
      showLogout.value = true;
    };

    // 关闭所有模态框
    const closeModals = () => {
      showProfile.value = false;
      showEditProfile.value = false;
      showLogout.value = false;
    };

    // 保存个人资料（修改密码）
    const saveProfile = async () => {
      if (editForm.password !== editForm.confirmPassword) {
        alert('两次输入的密码不一致');
        return;
      }

      try {
        await request.post('/customer/updatepw', {
          password: editForm.password
        });
        closeModals();
        alert('密码修改成功');
      } catch (error) {
        console.error("保存个人信息失败:", error);
        alert('保存失败，请重试');
      }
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

    return {
      user,
      showProfile,
      showEditProfile,
      showLogout,
      editForm,
      closePage,
      showProfileModal,
      showEditProfileModal,
      showLogoutModal,
      closeModals,
      saveProfile,
      logout
    };
  }
};
</script>

<template>
  <div class="admin-index">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link to="/userManagement" class="nav-link">
            <span class="nav-icon">👥</span>用户管理
          </router-link>
          <router-link to="/TradeManage" class="nav-link">
            <span class="nav-icon">📋</span>交易流水
          </router-link>
          <router-link to="/admin" class="nav-link active">
            <span class="nav-icon">👤</span>管理员中心
          </router-link>
        </div>
      </div>
    </div>

    <div class="page-content">
      <div class="container">
        <header>
          <button class="close-btn" @click="closePage">✕</button>
          <h1 style="color: #1e6bc4">管理员中心</h1>
          <p class="subtitle">管理系统用户、订单和商品</p>
        </header>

        <div class="content">
          <div class="user-info">
            <div class="user-icon">👤</div>
            <div class="user-details">
              <div class="user-name">{{ user.userName }}</div>
              <div class="user-type">
                <span>🔑</span>
                <span>用户类型: {{ user.userType }}</span>
              </div>
              <div class="user-id">
                <span>🆔</span>
                <span>管理员ID: {{ user.id }}</span>
              </div>
            </div>
          </div>

          <!-- 功能区 -->
          <div class="function-grid">
            <div class="function-card" @click="showProfileModal">
              <div class="card-icon">🔒</div>
              <h3>账户安全</h3>
              <p>修改登录密码</p>
            </div>


            <div class="function-card logout-card" @click="showLogoutModal">
              <div class="card-icon">🚪</div>
              <h3>退出登录</h3>
              <p>安全退出当前账号</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 账户安全模态框 -->
    <div class="modal" v-show="showProfile" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>账户信息</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">用户名：</div>
          <div class="detail-value">{{ user.userName }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">用户类型：</div>
          <div class="detail-value">{{ user.userType }}</div>
        </div>
        <div class="user-detail-item">
          <div class="detail-label">管理员ID：</div>
          <div class="detail-value">{{ user.id }}</div>
        </div>
        <button class="action-btn" style="margin-top: 20px; width: 100%;" @click="showEditProfileModal">
          修改密码
        </button>
      </div>
    </div>

    <!-- 修改密码模态框 -->
    <div class="modal" v-show="showEditProfile" @click.self="closeModals">
      <div class="modal-content">
        <div class="modal-header">
          <h2>修改密码</h2>
          <button class="close-modal" @click="closeModals">&times;</button>
        </div>
        <div class="edit-form">
          <form>
            <div class="form-group">
              <label class="form-label">用户名</label>
              <input type="text" class="form-control" v-model="editForm.userName" disabled>
            </div>

            <div class="form-group">
              <label class="form-label">新密码</label>
              <input type="password" class="form-control" v-model="editForm.password" placeholder="请输入新密码">
            </div>

            <div class="form-group">
              <label class="form-label">确认密码</label>
              <input type="password" class="form-control" v-model="editForm.confirmPassword" placeholder="请再次输入新密码">
            </div>

            <div class="form-buttons">
              <button type="button" class="cancel-btn" @click="closeModals">取消</button>
              <button type="button" class="save-btn" @click="saveProfile">保存</button>
            </div>
          </form>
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
          <p style="color: #7f8c8d;">退出后需要重新登录才能管理系统</p>

          <div class="logout-buttons">
            <button class="confirm-btn yes-btn" @click="logout">确定退出</button>
            <button class="confirm-btn no-btn" @click="closeModals">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 根变量 */
:root {
  --primary: #4a6fa5;
  --primary-dark: #3a5985;
  --secondary: #2c3e50;
  --accent: #e74c3c;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --success: #2ecc71;
  --shadow: 0 5px 15px rgba(0,0,0,0.1);
  --transition: all 0.3s ease;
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
  color: var(--primary);
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  background: #7ea8ed;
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
  color: #1a5276;
  font-weight: 600;
  font-size: 1.1rem;
  padding: 8px 15px;
  border-radius: 30px;
  transition: var(--transition);
  position: relative;
}

.nav-link:hover {
  color: #7ea8ed;
  background: #f0f7ff;
}

.nav-link.active {
  color: white;
  background: #3db9b1;
  box-shadow: 0 4px 12px rgba(74, 111, 165, 0.3);
}

.nav-link.active:hover {
  background: #004085;
}

.nav-icon {
  margin-right: 8px;
  font-size: 1.2rem;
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
  background: linear-gradient(120deg, var(--primary), #6a5acd);
  color: white;
  position: relative;
}

h1 {
  font-size: 2.8rem;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.subtitle {
  color: #6896ed;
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
  color: var(--primary);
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
  color: var(--secondary);
  margin-bottom: 15px;
}

.user-type, .user-id {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  font-weight: 500;
}

.user-type {
  color: #4a6fa5;
  background: #e3f2fd;
  padding: 8px 15px;
  border-radius: 30px;
  width: fit-content;
}

.user-id {
  color: #7f8c8d;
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
  transition: var(--transition);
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
  border-color: var(--primary);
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
  transition: var(--transition);
}

.function-card:hover .card-icon {
  background: var(--primary);
  color: white;
  transform: scale(1.1);
}

.function-card h3 {
  color: var(--secondary);
  margin-bottom: 10px;
  font-size: 1.4rem;
}

.function-card p {
  color: var(--gray);
  font-size: 1rem;
  line-height: 1.5;
}

.logout-card {
  border-color: #ffebee;
}

.logout-card:hover {
  border-color: var(--accent);
}

.logout-card .card-icon {
  background: #ffebee;
}

.logout-card:hover .card-icon {
  background: var(--accent);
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
  max-width: 500px;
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
  color: var(--secondary);
  font-size: 1.8rem;
}

.close-modal {
  background: none;
  border: none;
  font-size: 1.8rem;
  cursor: pointer;
  color: var(--gray);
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
  color: var(--secondary);
}

.action-btn {
  padding: 12px 25px;
  border-radius: 50px;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 180px;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(0,0,0,0.15);
  background: #1e6bc4;
  color: white;
  margin-top: 20px;
  width: 100%;
}

.action-btn:hover {
  background: #4a6fa5;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(74, 111, 165, 0.3);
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
  color: var(--secondary);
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
  border-color: var(--primary);
  outline: none;
  box-shadow: 0 0 0 3px rgba(74, 111, 165, 0.2);
}

.form-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.save-btn {
  flex: 1;
  background: #1e6bc4;
  color: #ffffff;
  border: none;
  padding: 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
}

.save-btn:hover {
  background: #7ea8ed;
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
  transition: var(--transition);
}

.cancel-btn:hover {
  background: #6c757d;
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
  background: rgba(253, 0, 0, 0.95);
  color: white;
}

.no-btn {
  background: #8f978f;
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

  h1 {
    font-size: 2.2rem;
  }

  .function-grid {
    grid-template-columns: 1fr;
  }

  .action-buttons {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .page-content {
    margin-top: 140px;
  }
}

.admin-index {
  width: 100%;
}
</style>