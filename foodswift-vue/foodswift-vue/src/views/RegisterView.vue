<script>
import { ref, reactive, onMounted } from 'vue';
import request from '@/api/request';

export default {
  name: "RegisterView",
  setup() {
    const formData = reactive({
      registerUser: 'choose', // 用户类型选择状态
      userName: '',           // 用户名 (对应后端userName)
      name: '',               // 真实姓名 (对应后端name)
      gender: '',
      telephone: '',
      password: '',           // 密码 (对应后端password)
      confirmPassword: '',    // 确认密码
      address: '',            // 通用地址字段
      birthday: '1999-09-01', // 生日 (对应后端birthday)
      idCard: '',             // 通用身份证字段 (商家/骑手共用)
      shopName: '',           // 店铺名称 (对应后端shopName)
      vType: '',              // 车辆类型
      vBrand: '',              // 车辆品牌
      secondPassword:''
    });

    // 密码可见状态
    const showPassword1 = ref(false);
    const showPassword2 = ref(false);

    // 加载状态
    const loading = ref(false);

    // 日期范围
    const minDate = ref('');
    const maxDate = ref('');

    // 初始化日期范围
    onMounted(() => {
      const today = new Date();
      const minDateObj = new Date(today.getFullYear() - 100, today.getMonth(), today.getDate());
      const maxDateObj = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate());

      minDate.value = minDateObj.toISOString().split('T')[0];
      maxDate.value = maxDateObj.toISOString().split('T')[0];
    });

    // 表单验证
    const validateForm = () => {
      // 检查用户类型是否选择
      if (formData.registerUser === 'choose') {
        alert('请选择用户类型！');
        return false;
      }

      // 检查密码是否一致
      if (formData.password !== formData.secondPassword) {
        alert('两次输入的密码不一致！');
        return false;
      }

      // 检查手机号格式
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(formData.telephone)) {
        alert('请输入有效的手机号码！');
        return false;
      }

      // 根据用户类型验证必填字段
      if (formData.registerUser === 'business') {
        if (!formData.idCard || formData.idCard.length !== 18) {
          alert('请输入有效的18位身份证号码！');
          return false;
        }

        if (!formData.storeName) {
          alert('请输入店铺名称！');
          return false;
        }
      }

      if (formData.registerUser === 'deliverman') {
        if (!formData.delivermanIdCard || formData.delivermanIdCard.length !== 18) {
          alert('请输入有效的18位身份证号码！');
          return false;
        }

        if (!formData.vType) {
          alert('请选择车辆类型！');
          return false;
        }
      }

      return true;
    };

    // 提交表单
    const submitForm = async () => {
      if (!validateForm()) return;

      loading.value = true;
      // 构造符合后端要求的用户对象
      const userData = {
        userType: formData.registerUser, // 映射用户类型
        userName: formData.userName,
        name: formData.name,
        gender: formData.gender,
        telephone: formData.telephone,
        password: formData.password,
        address: formData.address,
        birthday: formData.birthday,
        idCard: formData.idCard,
        shopName: formData.shopName,
        vType: formData.vType,
        vBrand: formData.vBrand
      };

      try {
        console.log("注册",userData.birthday);
        const response = await request.post('/log/register',userData);
        console.log("注册",response);
        alert('注册成功！请返回登录界面进行登录');
      } catch (error) {
        alert('注册失败，请稍后再试');
        console.error('注册失败:', error);
      } finally {
        loading.value = false;
      }
    };

    return {
      formData,
      showPassword1,
      showPassword2,
      loading,
      minDate,
      maxDate,
      submitForm
    };
  }
}
</script>

<template>
  <div class="register-container">
    <div class="container">
      <div class="header">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>
        <p>加入我们，开启便捷外卖服务体验</p>
      </div>

      <form class="form-container" @submit.prevent="submitForm">
        <!-- 用户类型选择 -->
        <div class="user-type">
          <div class="user-type-header">
            <i class="fas fa-user-tag"></i>
            <h3>请选择您的用户类型</h3>
          </div>
          <div class="user-options">
            <div class="user-option"
                 :class="{ active: formData.registerUser === 'customer' }"
                 @click="formData.registerUser = 'customer'">
              <i class="fas fa-user"></i>
              <h3>普通用户</h3>
              <p>点餐、下单、享受美食</p>
            </div>
            <div class="user-option"
                 :class="{ active: formData.registerUser === 'business' }"
                 @click="formData.registerUser = 'business'">
              <i class="fas fa-store"></i>
              <h3>商家</h3>
              <p>管理店铺、发布商品、接单</p>
            </div>
            <div class="user-option"
                 :class="{ active: formData.registerUser === 'deliverman' }"
                 @click="formData.registerUser = 'deliverman'">
              <i class="fas fa-motorcycle"></i>
              <h3>骑手</h3>
              <p>配送订单、赚取收入</p>
            </div>
          </div>
        </div>

        <!-- 基础信息 -->
        <div class="form-group full-width">
          <h3><i class="fas fa-id-card"></i> 基本信息</h3>
        </div>

        <div class="form-group">
          <label for="registerUsername" class="required"><i class="fas fa-user-circle"></i> 用户名</label>
          <input type="text" id="registerUsername"
                 placeholder="请输入用户名" required v-model="formData.userName">
        </div>

        <div class="form-group">
          <label for="trueName" class="required"><i class="fas fa-signature"></i> 姓名</label>
          <input type="text" id="trueName"
                 placeholder="请输入真实姓名" required v-model="formData.name">
        </div>

        <div class="form-group">
          <label for="gender" class="required"><i class="fas fa-venus-mars"></i> 性别</label>
          <select id="gender" required v-model="formData.gender">
            <option value="">请选择性别</option>
            <option value="男">男</option>
            <option value="女">女</option>
            <option value="其他">其他</option>
          </select>
        </div>

        <div class="form-group">
          <label for="telephone" class="required"><i class="fas fa-mobile-alt"></i> 手机号</label>
          <input type="tel" id="telephone"
                 placeholder="请输入手机号" required v-model="formData.telephone">
        </div>

        <div class="form-group password-container">
          <label for="firstPassword" class="required"><i class="fas fa-lock"></i> 密码</label>
          <input :type="showPassword1 ? 'text' : 'password'" id="firstPassword"
                 placeholder="请输入密码" required v-model="formData.password">
          <span class="toggle-password" @click="showPassword1 = !showPassword1">
            <i :class="showPassword1 ? 'far fa-eye-slash' : 'far fa-eye'"></i>
          </span>
        </div>

        <div class="form-group password-container">
          <label for="secondPassword" class="required"><i class="fas fa-lock"></i> 确认密码</label>
          <input :type="showPassword2 ? 'text' : 'password'" id="secondPassword"
                 placeholder="请再次输入密码" required v-model="formData.secondPassword">
          <span class="toggle-password" @click="showPassword2 = !showPassword2">
            <i :class="showPassword2 ? 'far fa-eye-slash' : 'far fa-eye'"></i>
          </span>
        </div>

        <!-- 动态显示区域 -->
        <div v-show="formData.registerUser === 'customer'">
          <div class="form-group">
            <label for="address"><i class="fas fa-home"></i> 收货地址</label>
            <input type="text" id="address"
                   placeholder="请输入收货地址" v-model="formData.address">
          </div>

          <div class="form-group">
            <label for="date"><i class="fas fa-birthday-cake"></i> 出生日期</label>
            <input type="date" id="date"
                   v-model="formData.birthday" :min="minDate" :max="maxDate">
          </div>
        </div>

        <div v-show="formData.registerUser === 'business'">
          <div class="form-group">
            <label for="idCard" class="required"><i class="fas fa-id-card"></i> 身份证号</label>
            <input type="text" id="idCard"
                   placeholder="请输入身份证号" v-model="formData.idCard">
          </div>

          <div class="form-group">
            <label for="storeName" class="required"><i class="fas fa-store"></i> 店铺名称</label>
            <input type="text" id="storeName"
                   placeholder="请输入店铺名称" v-model="formData.shopName">
          </div>

          <div class="form-group">
            <label for="businessAddress" class="required"><i class="fas fa-map-marker-alt"></i> 店铺地址</label>
            <input type="text" id="businessAddress"
                   placeholder="请输入店铺地址" v-model="formData.address">
          </div>
        </div>

        <div v-show="formData.registerUser === 'deliverman'">
          <div class="form-group">
            <label for="delivermanIdCard" class="required"><i class="fas fa-id-card"></i> 身份证号</label>
            <input type="text" id="delivermanIdCard"
                   placeholder="请输入身份证号" v-model="formData.idCard">
          </div>

          <div class="form-group">
            <label for="vType" class="required"><i class="fas fa-bicycle"></i> 车辆类型</label>
            <select id="vType" v-model="formData.vType">
              <option value="">请选择车辆类型</option>
              <option value="电动车">电动车</option>
              <option value="摩托车">摩托车</option>
              <option value="自行车">自行车</option>
              <option value="汽车">汽车</option>
            </select>
          </div>

          <div class="form-group">
            <label for="vBrand" class="required"><i class="fas fa-trademark"></i> 车辆品牌</label>
            <input type="text" id="vBrand"
                   placeholder="请输入车辆品牌" v-model="formData.vBrand">
          </div>
        </div>

        <button type="submit" id="registerBtn" :disabled="loading">
          <i v-if="!loading" class="fas fa-user-plus"></i>
          <i v-else class="fas fa-spinner fa-spin"></i>
          {{ loading ? '注册中...' : '立即注册' }}
        </button>

        <div class="footer">
          已有账号？<router-link to="/" > 立即登录</router-link>
          <p style="margin-top: 10px;">© 2025 欧阳征 版权所有</p>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

body {
  background: linear-gradient(135deg, #dcecef 0%, #7ea8ed 100%);
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  width: 100%;
}

.register-container {
  width: 100%;
  max-width: 900px;
  margin: 0 auto;
  animation: fadeIn 0.6s ease-out;
}

.container {
  width: 100%;
  background: rgba(255, 255, 255, 0.97);
  border-radius: 20px;
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  transform: translateY(0);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.container:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.25);
}

.header {
  background: linear-gradient(to right, #2c3e50, #4a6583);
  color: white;
  padding: 30px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.header::before {
  content: "";
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  transform: rotate(30deg);
}

.logo {
  font-size: 2.2rem;
  font-weight: 700;
  color: white;
  display: flex;
  align-items: center;
  gap: 15px;
  justify-content: center;
  margin-bottom: 10px;
  position: relative;
  z-index: 2;
}

.logo-icon {
  background: linear-gradient(135deg, #3498db, #2ecc71);
  color: white;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 4px 10px rgba(0,0,0,0.2);
}

.header p {
  color: #ecf0f1;
  font-size: 18px;
  max-width: 600px;
  margin: 0 auto;
  position: relative;
  z-index: 2;
  text-shadow: 0 1px 2px rgba(0,0,0,0.2);
}

.form-container {
  padding: 30px 40px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.form-group {
  margin-bottom: 28px;
  position: relative;
  animation: slideUp 0.5s ease-out;
  animation-fill-mode: backwards;
}

.form-group:nth-child(1) { animation-delay: 0.1s; }
.form-group:nth-child(2) { animation-delay: 0.2s; }
.form-group:nth-child(3) { animation-delay: 0.3s; }
.form-group:nth-child(4) { animation-delay: 0.4s; }
.form-group:nth-child(5) { animation-delay: 0.5s; }
.form-group:nth-child(6) { animation-delay: 0.6s; }
.form-group:nth-child(7) { animation-delay: 0.7s; }

.form-group.full-width {
  grid-column: span 2;
}

label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #2c3e50;
  display: flex;
  align-items: center;
  font-size: 16px;
}

label i {
  margin-right: 12px;
  color: #3498db;
  width: 20px;
  text-align: center;
  font-size: 18px;
}

.required::after {
  content: "*";
  color: #e74c3c;
  margin-left: 4px;
}

input, select {
  width: 100%;
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 17px;
  transition: all 0.3s;
  background-color: #fafafa;
  box-shadow: inset 0 2px 4px rgba(0,0,0,0.05);
}

input:focus, select:focus {
  border-color: #3498db;
  box-shadow: 0 0 0 4px rgba(52, 152, 219, 0.2);
  outline: none;
  background-color: white;
}

.user-type {
  background: linear-gradient(to bottom, #f8f9fa, #eef2f6);
  border-radius: 16px;
  padding: 25px;
  grid-column: span 2;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
  border: 1px solid #eaeaea;
  margin-bottom: 10px;
}

.user-type-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  color: #2c3e50;
}

.user-type-header i {
  font-size: 26px;
  margin-right: 15px;
  color: #3498db;
  background: rgba(52, 152, 219, 0.1);
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.user-options {
  display: flex;
  gap: 20px;
}

.user-option {
  flex: 1;
  text-align: center;
  padding: 25px 20px;
  border: 2px solid #e0e0e0;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
  position: relative;
  overflow: hidden;
}

.user-option:hover {
  border-color: #3498db;
  transform: translateY(-8px);
  box-shadow: 0 12px 20px rgba(0,0,0,0.1);
}

.user-option.active {
  border-color: #3498db;
  background: rgba(52, 152, 219, 0.08);
  transform: translateY(-8px);
  box-shadow: 0 12px 25px rgba(52, 152, 219, 0.2);
}

.user-option i {
  font-size: 42px;
  color: #3498db;
  margin-bottom: 15px;
  transition: all 0.3s;
}

.user-option.active i {
  transform: scale(1.1);
  color: #2980b9;
}

.user-option h3 {
  margin-bottom: 12px;
  color: #2c3e50;
  font-size: 20px;
}

.user-option p {
  color: #7f8c8d;
  font-size: 15px;
  line-height: 1.5;
}

button {
  grid-column: span 2;
  background: linear-gradient(to right, #27ae60, #2ecc71);
  color: white;
  border: none;
  padding: 18px;
  border-radius: 12px;
  font-size: 19px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  box-shadow: 0 5px 15px rgba(46, 204, 113, 0.3);
  position: relative;
  overflow: hidden;
}

button::before {
  content: "";
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: 0.5s;
}

button:hover:not(:disabled) {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(46, 204, 113, 0.4);
}

button:hover:not(:disabled)::before {
  left: 100%;
}

button:disabled {
  background: #95a5a6;
  cursor: not-allowed;
  opacity: 0.8;
  transform: none;
  box-shadow: none;
}

.footer {
  text-align: center;
  padding: 25px;
  color: #7f8c8d;
  font-size: 16px;
  border-top: 1px solid #ecf0f1;
  grid-column: span 2;
  margin-top: 15px;
}

.footer a {
  color: #3498db;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s;
  position: relative;
}

.footer a::after {
  content: "";
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: #3498db;
  transition: width 0.3s;
}

.footer a:hover {
  color: #2980b9;
}

.footer a:hover::after {
  width: 100%;
}

.footer p {
  margin-top: 15px;
  font-size: 14px;
}

@media (max-width: 768px) {
  .form-container {
    grid-template-columns: 1fr;
    padding: 25px;
    gap: 20px;
  }

  .form-group.full-width, .user-type, button {
    grid-column: span 1;
  }

  .user-options {
    flex-direction: column;
  }

  .header {
    padding: 25px 20px;
  }

  .logo {
    font-size: 1.8rem;
  }

  .header p {
    font-size: 16px;
  }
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
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s;
}

.toggle-password:hover {
  background: #f0f0f0;
  color: #3498db;
}

/* Animations */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #ecf0f1;
  color: #2c3e50;
  grid-column: span 2;
}

.section-title i {
  margin-right: 15px;
  font-size: 24px;
  color: #3498db;
}

.dynamic-section {
  grid-column: span 2;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  animation: fadeIn 0.5s ease-out;
}

@media (max-width: 768px) {
  .dynamic-section {
    grid-template-columns: 1fr;
  }
}
</style>