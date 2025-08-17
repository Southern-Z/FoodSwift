<template>
  <div class="login-container" style="margin-left: 530px">


    <div class="theme-toggle" @click="toggleTheme">
      <i :class="darkMode ? 'fas fa-sun' : 'fas fa-moon'"></i>
    </div>

    <div class="logo-section">
      <div class="logo-box">
        <div class="logo-icon">F</div>
        <div class="logo-text">FoodSwift</div>
      </div>
      <p class="slogan">美食速达，美好生活</p>
    </div>

    <div class="form-container">
      <!-- 消息提示 -->
      <div class="message-box" :class="{
          'success': loginStatus === 'success',
          'error': loginStatus === 'error'
        }">
        {{ message }}
      </div>

      <form @submit.prevent="handleLogin">
        <!-- 用户类型选择 -->
        <div class="user-type-illustration">
          <div
              class="user-type-card"
              :class="{ active: userType === 'customer' }"
              @click="userType = 'customer'"
              data-value="customer">
            <i class="fas fa-user"></i>
            <span>用户</span>
          </div>
          <div
              class="user-type-card"
              :class="{ active: userType === 'business' }"
              @click="userType = 'business'"
              data-value="business">
            <i class="fas fa-store"></i>
            <span>商家</span>
          </div>
          <div
              class="user-type-card"
              :class="{ active: userType === 'admin' }"
              @click="userType = 'admin'"
              data-value="admin">
            <i class="fas fa-user-cog"></i>
            <span>管理员</span>
          </div>
          <div
              class="user-type-card"
              :class="{ active: userType === 'deliverman' }"
              @click="userType = 'deliverman'"
              data-value="deliverman">
            <i class="fas fa-motorcycle"></i>
            <span>骑手</span>
          </div>
        </div>

        <!-- 用户名 -->
        <div class="form-group">
          <label for="username">
            <i class="fas fa-user icon"></i> 用户名
          </label>
          <div class="input-with-icon">
            <i class="fas fa-user input-icon"></i>
            <input
                type="text"
                id="username"
                v-model="username"
                placeholder="请输入用户名"
                required
                @input="clearError">
          </div>
        </div>

        <!-- 密码 -->
        <div class="form-group">
          <label for="password">
            <i class="fas fa-lock icon"></i> 密码
          </label>
          <div class="input-with-icon password-container">
            <i class="fas fa-lock input-icon"></i>
            <input
                :type="passwordVisible ? 'text' : 'password'"
                id="password"
                v-model="password"
                placeholder="请输入密码"
                required
                @input="clearError">
            <span class="toggle-password" @click="passwordVisible = !passwordVisible">
                <i :class="passwordVisible ? 'far fa-eye-slash' : 'far fa-eye'"></i>
              </span>
          </div>
        </div>

        <!-- 选项 -->
        <div class="options">
          <div class="remember">
            <input type="checkbox" id="remember" v-model="rememberMe">
            <label for="remember">记住我</label>
          </div>
          <router-link to="/" class="forgot-password">忘记密码？</router-link>
        </div>

        <!-- 登录按钮 -->
        <button type="submit" class="btn" :disabled="isLoggingIn">
          <i v-if="!isLoggingIn" class="fas fa-sign-in-alt"></i>
          <i v-else class="fas fa-spinner fa-spin"></i>
          {{ isLoggingIn ? '登录中...' : '登录' }}
        </button>
      </form>



      <!-- 注册链接 -->
      <div class="register-link">
        还没有账号？
        <router-link to="/register" > 立即注册</router-link>
      </div>

    </div>

    <div class="footer">
      © 2025 欧阳征 版权所有
    </div>
  </div>
</template>

<script>
import { ref } from 'vue';

import { useRouter } from 'vue-router'; // 引入路由
import request from '@/api/request';

export default {

  setup() {
    const router = useRouter(); // 初始化路由
    const darkMode = ref(false);
    const userType = ref('customer');
    const username = ref('');
    const password = ref('');
    const rememberMe = ref(false);
    const passwordVisible = ref(false);
    const isLoggingIn = ref(false);
    const loginStatus = ref('');
    const message = ref('');

    const toggleTheme = () => {
      darkMode.value = !darkMode.value;
      document.body.classList.toggle('dark-mode', darkMode.value);
      localStorage.setItem('darkMode', darkMode.value);
    };

    // 检查本地存储的主题设置
    const savedDarkMode = localStorage.getItem('darkMode') === 'true';
    if (savedDarkMode) {
      darkMode.value = true;
      document.body.classList.add('dark-mode');
    }

    const handleLogin = async () => {
      // 防止重复提交
      if (isLoggingIn.value) return;

      // 表单验证
      if (!username.value.trim()) {
        showMessage('请输入用户名', 'error');
        return;
      }

      if (!password.value) {
        showMessage('请输入密码', 'error');
        return;
      }



      isLoggingIn.value = true;
      loginStatus.value = '';



      try {
        // 发送登录请求（使用封装的 request 实例）
        const response = await request.post('/log/login', {
          username: username.value,
          password: password.value,
          userType: userType.value
        });
        console.log("Full response:", response.data);
        // 登录成功处理（保持不变）
        const { token, userInfo } = response.data;
        const userId = userInfo.id;

        // 修改存储方式：sessionStorage + 用户类型前缀 + 用户 id
        const tokenKey = `${userType.value}_${userId}_token`;
        const userInfoKey = `${userType.value}_${userId}_userInfo`;

        sessionStorage.setItem(tokenKey, token);
        sessionStorage.setItem(userInfoKey, JSON.stringify(userInfo));

        // 存储当前用户类型
        sessionStorage.setItem('currentUserType', userType.value);
        // 存储当前用户 id
        sessionStorage.setItem('currentUserId', userId);

        showMessage(`登录成功！欢迎 ${username.value}（${getUserTypeText()}）`, 'success');
        // 记住我功能（保持不变）
        if (rememberMe.value) {
          localStorage.setItem('rememberedUser', username.value);
          localStorage.setItem('rememberedUserType', userType.value);
        } else {
          localStorage.removeItem('rememberedUser');
          localStorage.removeItem('rememberedUserType');
        }

        // 跳转到对应页面（保持不变）
        setTimeout(() => {
          let redirectPath = '/customer';
          switch (userInfo.userType) {
            case 'deliverman':redirectPath = '/deliverman';break;
            case 'business':redirectPath = '/business';break;
            case 'customer':redirectPath = '/customer';break;
            case 'admin':redirectPath = '/admin';break;
          }
          router.push(redirectPath);
        }, 1500);

      } catch (error) {
        console.error("Login error details:", error.response); // 打印详细错误
        // 错误处理（保持不变）
        let errorMessage = '登录失败，请重试';
        if (error.response) {
          errorMessage=error.response.data.message;
        }else if (error.message.includes('Network Error')) {
          errorMessage = '后端服务未响应，请检查是否启动';
        }
        showMessage(`登录失败：${errorMessage}`, 'error');
      } finally {
        isLoggingIn.value = false;
      }
    };

    const showMessage = (msg, type) => {
      message.value = msg;
      loginStatus.value = type;

      // 3秒后清除消息
      setTimeout(() => {
        loginStatus.value = '';
      }, 3000);
    };

    const getUserTypeText = () => {
      const types = {
        customer: '用户',
        business: '商家',
        admin: '管理员',
        deliverman: '骑手'
      };
      return types[userType.value];
    };

    const clearError = () => {
      if (loginStatus.value === 'error') {
        loginStatus.value = '';
      }
    };

    const fillCredentials = (type) => {
      userType.value = type;
      username.value = type === 'customer' ? 'user_demo' :
          type === 'business' ? 'business_demo' :
              type === 'deliverman' ? 'delivery_demo' : 'admin_demo';
      password.value = '123456';
    };

    // 检查记住的用户
    const rememberedUser = localStorage.getItem('rememberedUser');
    if (rememberedUser) {
      username.value = rememberedUser;
      userType.value = localStorage.getItem('rememberedUserType') || 'customer';
      rememberMe.value = true;
    }

    return {
      darkMode,
      userType,
      username,
      password,
      rememberMe,
      passwordVisible,
      isLoggingIn,
      loginStatus,
      message,
      toggleTheme,
      handleLogin,
      getUserTypeText,
      clearError,
      currentUserType: ref(sessionStorage.getItem('currentUserType') || ''),
      fillCredentials
    };
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  transition: background-color 0.3s, color 0.3s;
}

body {
  background: linear-gradient(135deg, #efe2f6 0%, #7ea9f1 100%);
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

body.dark-mode {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.login-container {
  width: 100%;
  max-width: 460px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  position: relative;
  transition: all 0.4s ease;
  animation: fadeIn 0.6s ease-out;
}

body.dark-mode .login-container {
  background: rgba(30, 30, 46, 0.95);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.4);
}

.logo-section {
  text-align: center;
  padding: 40px 0 20px;
  position: relative;
}

.logo-box {
  display: inline-flex;
  align-items: center;
  background: linear-gradient(135deg, #2c3e50, #4a6491);
  padding: 15px 35px;
  border-radius: 50px;
  color: white;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  transform: translateY(0);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  animation: float 4s ease-in-out infinite;
}

.logo-box:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 25px rgba(0, 0, 0, 0.2);
}

body.dark-mode .logo-box {
  background: linear-gradient(135deg, #3498db, #1a5276);
}

.logo-icon {
  background: #3498db;
  color: white;
  width: 55px;
  height: 55px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 28px;
  font-weight: bold;
  margin-right: 15px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
}

body.dark-mode .logo-icon {
  background: #2ecc71;
}

.logo-text {
  font-size: 36px;
  font-weight: 800;
  color: white;
  letter-spacing: 1px;
}

.slogan {
  margin-top: 15px;
  color: #7f8c8d;
  font-size: 16px;
  font-weight: 500;
}

body.dark-mode .slogan {
  color: #b0b3b8;
}

.form-container {
  padding: 20px 40px 30px;
}

.form-group {
  margin-bottom: 25px;
  position: relative;
}

label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 10px;
}

body.dark-mode label {
  color: #e0e0e0;
}

.icon {
  color: #3498db;
  font-size: 18px;
  width: 24px;
  text-align: center;
}

body.dark-mode .icon {
  color: #2ecc71;
}

input {
  width: 100%;
  padding: 16px 20px 16px 50px;
  border: 2px solid #e0e0e0;
  border-radius: 14px;
  font-size: 16px;
  transition: all 0.3s;
  background-color: #f8f9fa;
  color: #2c3e50;
}

body.dark-mode input {
  background-color: #2d3748;
  border-color: #4a5568;
  color: #e2e8f0;
}

input:focus {
  border-color: #3498db;
  box-shadow: 0 0 0 4px rgba(52, 152, 219, 0.2);
  outline: none;
  background-color: white;
}

body.dark-mode input:focus {
  border-color: #2ecc71;
  box-shadow: 0 0 0 4px rgba(46, 204, 113, 0.25);
  background-color: #1a202c;
}

.input-with-icon {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 18px;
  top: 50%;
  transform: translateY(-50%);
  color: #7f8c8d;
  font-size: 18px;
}

body.dark-mode .input-icon {
  color: #a0aec0;
}

.btn {
  width: 100%;
  padding: 17px;
  background: linear-gradient(to right, #27ae60, #2ecc71);
  color: white;
  border: none;
  border-radius: 14px;
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  letter-spacing: 0.5px;
}

.btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.btn:disabled {
  background: #95a5a6;
  transform: none;
  box-shadow: none;
  cursor: not-allowed;
}

.options {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  font-size: 14px;
}

.remember {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #7f8c8d;
}

body.dark-mode .remember {
  color: #a0aec0;
}

.remember input {
  width: auto;
  transform: scale(1.2);
}

.forgot-password {
  color: #3498db;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s;
}

body.dark-mode .forgot-password {
  color: #2ecc71;
}

.forgot-password:hover {
  text-decoration: underline;
}

.register-link {
  text-align: center;
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #ecf0f1;
  color: #7f8c8d;
}

body.dark-mode .register-link {
  border-top: 1px solid #4a5568;
  color: #a0aec0;
}

.register-link a {
  color: #3498db;
  text-decoration: none;
  font-weight: 700;
  transition: all 0.3s;
  margin-left: 5px;
}

body.dark-mode .register-link a {
  color: #2ecc71;
}

.register-link a:hover {
  text-decoration: underline;
}

.user-type-illustration {
  display: flex;
  justify-content: space-around;
  margin: 20px 0 30px;
  gap: 10px;
}

.user-type-card {
  text-align: center;
  width: 80px;
  cursor: pointer;
  transition: all 0.3s;
  opacity: 0.7;
  transform: scale(0.95);
  border-radius: 15px;
  padding: 10px 5px;
}

.user-type-card.active {
  opacity: 1;
  transform: scale(1);
  background: rgba(52, 152, 219, 0.1);
}

body.dark-mode .user-type-card.active {
  background: rgba(46, 204, 113, 0.15);
}

.user-type-card i {
  font-size: 32px;
  background: #f1f2f6;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10px;
  transition: all 0.3s;
  color: #2c3e50;
}

body.dark-mode .user-type-card i {
  background: #2d3748;
  color: #e2e8f0;
}

.user-type-card.active i {
  background: #3498db;
  color: white;
  transform: rotateY(360deg);
}

body.dark-mode .user-type-card.active i {
  background: #2ecc71;
}

.user-type-card span {
  font-size: 13px;
  color: #2c3e50;
  font-weight: 600;
}

body.dark-mode .user-type-card span {
  color: #e2e8f0;
}

.footer {
  text-align: center;
  padding: 20px;
  color: #7f8c8d;
  font-size: 13px;
  background: #f8f9fa;
  margin-top: 20px;
}

body.dark-mode .footer {
  background: #1a202c;
  color: #a0aec0;
}

.footer a {
  color: #3498db;
  text-decoration: none;
  font-weight: 600;
}

body.dark-mode .footer a {
  color: #2ecc71;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes float {
  0% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
  100% { transform: translateY(0px); }
}

.password-container {
  position: relative;
}

.toggle-password {
  position: absolute;
  right: 18px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  color: #7f8c8d;
  font-size: 18px;
}

body.dark-mode .toggle-password {
  color: #a0aec0;
}

/* 响应式设计 */
@media (max-width: 520px) {
  .login-container {
    max-width: 100%;
  }

  .form-container {
    padding: 20px;
  }

  .user-type-illustration {
    margin: 15px 0 20px;
  }

  .logo-box {
    padding: 12px 25px;
  }

  .logo-icon {
    width: 45px;
    height: 45px;
    font-size: 24px;
  }

  .logo-text {
    font-size: 28px;
  }
}

.message-box {
  padding: 15px;
  margin: 15px 0;
  border-radius: 12px;
  text-align: center;
  font-weight: 600;
  display: none;
  animation: fadeIn 0.4s ease;
}

.message-box.success {
  background-color: #d4edda;
  color: #155724;
  display: block;
}

.message-box.error {
  background-color: #f8d7da;
  color: #721c24;
  display: block;
}

body.dark-mode .message-box.success {
  background-color: #22543d;
  color: #c6f6d5;
}

body.dark-mode .message-box.error {
  background-color: #742a2a;
  color: #fed7d7;
}

.theme-toggle {
  position: absolute;
  top: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  width: 45px;
  height: 45px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

body.dark-mode .theme-toggle {
  background: rgba(30, 30, 46, 0.9);
}

.theme-toggle i {
  font-size: 20px;
  color: #2c3e50;
}

body.dark-mode .theme-toggle i {
  color: #e2e8f0;
}

.vue-badge {
  position: absolute;
  top: 20px;
  left: 20px;
  background: #42b883;
  color: white;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 5px;
}

.demo-credentials {
  background: #f1f2f6;
  border-radius: 12px;
  padding: 15px;
  margin: 20px 0 10px;
  font-size: 14px;
  text-align: center;
  color: #2c3e50;
}

body.dark-mode .demo-credentials {
  background: #2d3748;
  color: #e2e8f0;
}

.demo-credentials p {
  margin-bottom: 10px;
  font-weight: 500;
}

.credential-btn {
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 8px 15px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin: 5px;
}

body.dark-mode .credential-btn {
  background: #2ecc71;
}

.credential-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}
</style>