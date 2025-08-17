<script>
import request from '@/api/request';
import {computed, onMounted, reactive, ref} from "vue";

export default {
  name: "ManageMenuView",
  setup() {

    const businessId = ref(null);
    const searchQuery = ref('');
    const showProductModal = ref(false);
    const showDeleteModal = ref(false);
    const isEditing = ref(false);
    const loading = ref(true);
    const saving = ref(false);
    const deleting = ref(false);
    const showResult = ref(false);
    const resultMessage = ref('');
    const resultClass = ref('');
    const resultIcon = ref('');
    // 添加图片上传相关变量
    const imageFile = ref(null);
    const previewImage = ref('');
    const uploadingImage = ref(false);
    // 当前操作的商品
    const currentProduct = reactive({
      id: null,
      name: '',
      price: 0,
      stock: 0,
      type: '',
      description: '',
      url: ''
    });

    // 商品列表
    const products = ref([]);

    // 过滤后的商品列表
    const filteredProducts = computed(() => {
      if (!searchQuery.value) return products.value;
      const query = searchQuery.value.toLowerCase();
      return products.value.filter(p =>
          p.name.toLowerCase().includes(query) ||
          p.type.toLowerCase().includes(query)
      );
    });

    // 获取库存状态类
    const getStockClass = (stock) => {
      if (stock > 50) return 'stock-high';
      if (stock > 10) return 'stock-medium';
      return 'stock-low';
    };

    // 打开添加商品模态框
    const openAddModal = () => {
      resetCurrentProduct();
      isEditing.value = false;
      showProductModal.value = true;
      imageFile.value = null; // 重置图片文件
      previewImage.value = ''; // 重置预览图
    };

    // 打开编辑商品模态框
    const openEditModal = (product) => {
      Object.assign(currentProduct, {...product});
      isEditing.value = true;
      showProductModal.value = true;
      previewImage.value = product.url; // 设置预览图为当前商品图片
      imageFile.value = null; // 重置新图片文件
    };

    // 确认删除商品
    const confirmDelete = (product) => {
      Object.assign(currentProduct, {...product});
      showDeleteModal.value = true;
    };

    // 关闭模态框
    const closeModal = () => {
      showProductModal.value = false;
      showDeleteModal.value = false;
      resetCurrentProduct();
    };

    // 重置当前商品
    const resetCurrentProduct = () => {
      Object.assign(currentProduct, {
        id: null,
        name: '',
        price: 0,
        stock: 0,
        type: '',
        description: '',
        url: ''
      });
      imageFile.value = null;
      previewImage.value = '';
    };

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
    // 处理图片选择
    const handleImageSelect = (event) => {
      const file = event.target.files[0];
      if (!file) return;

      // 验证文件类型
      if (!file.type.match('image.*')) {
        showResultMessage('请选择图片文件', false);
        return;
      }

      // 验证文件大小 (限制为2MB)
      if (file.size > 2 * 1024 * 1024) {
        showResultMessage('图片大小不能超过2MB', false);
        return;
      }

      imageFile.value = file;

      // 创建预览图
      const reader = new FileReader();
      reader.onload = (e) => {
        previewImage.value = e.target.result;
      };
      reader.readAsDataURL(file);

      // 重置input值以允许重复选择同一文件
      event.target.value = '';
    };
    // 上传图片到服务器
    const uploadImage = async () => {
      if (!imageFile.value) return '';

      uploadingImage.value = true;

      try {
        const formData = new FormData();
        formData.append('file', imageFile.value);

        const response = await request.post('/product/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        if (response.code === 200) {
          return response.data; // 返回图片URL
        } else {
          throw new Error(response.msg || '图片上传失败');
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        showResultMessage('图片上传失败: ' + error.message, false);
        return '';
      } finally {
        uploadingImage.value = false;
      }
    };
    // 保存商品
    const saveProduct = async () => {
      saving.value = true;

      try {
        // 如果有新图片，先上传图片
        if (imageFile.value) {
          const imageUrl = await uploadImage();
          if (imageUrl) {
            currentProduct.url = imageUrl;
          } else {
            // 如果图片上传失败但用户选择了图片，停止保存操作
            if (imageFile.value) {
              throw new Error('图片上传失败');
            }
          }
        }

        const url = isEditing.value
            ? '/product/update'
            : '/product/add';

        const data = {
          ...currentProduct,
          businessId: businessId.value
        };

        // 使用request发送请求
        const response = await request.post(url, data);

        if (response.code === 200) {
          if (isEditing.value) {
            // 更新商品
            const index = products.value.findIndex(p => p.id === currentProduct.id);
            if (index !== -1) {
              products.value[index] = {...currentProduct};
            }
            showResultMessage('商品更新成功！');
          } else {
            // 添加新商品
            const newProduct = {
              ...currentProduct,
              id: response.data.id // 使用后端返回的ID
            };
            products.value.push(newProduct);
            showResultMessage('商品添加成功！');
          }
          closeModal();
        } else {
          throw new Error(response.msg || '操作失败');
        }
      } catch (error) {
        console.error('保存商品失败:', error);
        showResultMessage('保存商品失败: ' + error.message, false);
      } finally {
        saving.value = false;
      }
    };

    // 删除商品
    const deleteProduct = async () => {
      deleting.value = true;

      try {
        // 使用request发送请求
        const response = await request.post('/product/delete', {
          productId: currentProduct.id
        });

        if (response.code === 200) {
          // 从列表中移除
          products.value = products.value.filter(p => p.id !== currentProduct.id);
          showResultMessage('商品已删除！');
          closeModal();
        } else {
          throw new Error(response.msg || '删除失败');
        }
      } catch (error) {
        console.error('删除商品失败:', error);
        showResultMessage('删除商品失败，请重试', false);
      } finally {
        deleting.value = false;
      }
    };

    // 获取商品列表
    const fetchProducts = async () => {
      loading.value = true;

      try {
        // 使用request发送请求
        const response = await request.post('/product/select');
        console.log("获取商品信息",response);
        if (response.code === 200) {
          products.value = response.data;
        } else {
          throw new Error(response.msg || '加载失败');
        }
      } catch (error) {
        console.error('获取商品列表失败:', error);
        showResultMessage('加载商品列表失败，请重试', false);
      } finally {
        loading.value = false;
      }
    };

    // 关闭页面
    const closePage = () => {
      console.log('关闭页面');
    };

    // 组件挂载时获取商品列表
    onMounted(() => {
      fetchProducts();
    });

    return {
      imageFile,
      previewImage,
      uploadingImage,
      handleImageSelect,
      searchQuery,
      products,
      filteredProducts,
      currentProduct,
      showProductModal,
      showDeleteModal,
      isEditing,
      loading,
      saving,
      deleting,
      showResult,
      resultMessage,
      resultClass,
      resultIcon,
      getStockClass,
      openAddModal,
      openEditModal,
      confirmDelete,
      closeModal,
      saveProduct,
      deleteProduct,
      closePage
    };
  }
}
</script>

<template>
  <div class="manage-menu-view">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link to="/manageOrder" class="nav-link">
            <span class="nav-icon">📋</span>订单管理
          </router-link>
          <router-link to="/managerMenu" class="nav-link active">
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
          <h1>商品管理</h1>
          <p class="subtitle">管理您的店铺商品，包括添加、编辑和删除操作</p>
        </header>

        <div class="content">
          <!-- 操作区域 -->
          <div class="action-bar">
            <div class="search-box">
              <i class="fas fa-search"></i>
              <input type="text" placeholder="搜索商品名称..." v-model="searchQuery">
            </div>
            <button class="add-product-btn" @click="openAddModal">
              <i class="fas fa-plus"></i> 添加新商品
            </button>
          </div>

          <!-- 商品列表表格 -->
          <div class="table-container">
            <div v-if="loading" class="loading">
              <div class="loading-spinner"></div>
              <p>正在加载商品数据...</p>
            </div>

            <table v-else class="products-table">
              <thead>
              <tr>
                <th style="width: 100px;">商品图片</th>
                <th>商品名称</th>
                <th>价格</th>
                <th>库存</th>
                <th>类型</th>
                <th>操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="product in filteredProducts" :key="product.id">
                <td>
                  <div class="product-image">
                    <img v-if="product.url" :src="product.url" :alt="product.name">
                    <div v-else>
                      <i class="fas fa-image"></i>
                    </div>
                  </div>
                </td>
                <td>
                  <div class="product-name">{{ product.name }}</div>
                  <div class="product-description">{{ product.description }}</div>
                </td>
                <td class="product-price">¥{{ product.price.toFixed(2) }}</td>
                <td>
                  <span class="product-stock" :class="getStockClass(product.stock)">
                    {{ product.stock }}
                  </span>
                </td>
                <td>{{ product.type }}</td>
                <td>
                  <div class="product-actions">
                    <button class="action-btn edit-btn" @click="openEditModal(product)">
                      <i class="fas fa-edit"></i>
                    </button>
                    <button class="action-btn delete-btn" @click="confirmDelete(product)">
                      <i class="fas fa-trash"></i>
                    </button>
                  </div>
                </td>
              </tr>
              </tbody>
            </table>

            <div v-if="!loading && filteredProducts.length === 0" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-box-open"></i>
              </div>
              <p class="empty-text">暂无商品信息</p>
              <p>点击"添加新商品"按钮开始添加您的第一个商品</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑商品模态框 -->
    <div class="modal" v-if="showProductModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ isEditing ? '编辑商品' : '添加新商品' }}</h2>
          <button class="close-modal" @click="closeModal">&times;</button>
        </div>
        <form @submit.prevent="saveProduct">
          <div class="form-group">
            <label class="form-label">商品名称</label>
            <input type="text" class="form-control" v-model="currentProduct.name" required>
          </div>

          <div class="form-group">
            <label class="form-label">价格 (¥)</label>
            <input type="number" class="form-control" min="0" step="0.01" v-model="currentProduct.price" required>
          </div>

          <div class="form-group">
            <label class="form-label">库存数量</label>
            <input type="number" class="form-control" min="0" v-model="currentProduct.stock" required>
          </div>

          <div class="form-group">
            <label class="form-label">商品类型</label>
            <select class="form-control" v-model="currentProduct.type" required>
              <option value="">请选择类型</option>
              <option value="主餐">主餐</option>
              <option value="小食">小食</option>
              <option value="饮品">饮品</option>
              <option value="沙拉">沙拉</option>
              <option value="甜点">甜点</option>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">商品描述</label>
            <textarea class="form-control" rows="3" v-model="currentProduct.description"></textarea>
          </div>
          <!-- 商品图片上传区域 -->
          <div class="form-group">
            <label class="form-label">商品图片</label>

            <div class="image-upload-container">
              <!-- 图片上传区域 -->
              <div class="upload-area" :class="{ 'has-image': previewImage }">
                <template v-if="previewImage">
                  <img :src="previewImage" alt="商品预览" class="preview-image">
                  <div class="overlay">
                    <label class="change-btn">
                      🍔 更换图片
                      <input type="file" accept="image/*" @change="handleImageSelect" hidden>
                    </label>
                  </div>
                </template>

                <template v-else>
                  <label class="upload-label">
                    <i class="fas fa-cloud-upload-alt upload-icon"></i>
                    <p class="upload-text">点击或拖拽图片到这里</p>
                    <p class="upload-hint">支持 JPG, PNG 格式，最大 2MB</p>
                    <input type="file" accept="image/*" @change="handleImageSelect" hidden>
                  </label>
                </template>
              </div>

              <!-- 上传状态 -->
              <div v-if="uploadingImage" class="upload-status">
                <div class="loading-spinner small"></div>
                <span>图片上传中...</span>
              </div>
            </div>
          </div>
          <div class="form-buttons">
            <button type="button" class="btn cancel-btn" @click="closeModal">取消</button>
            <button type="submit" class="btn save-btn" :disabled="saving">
              <span v-if="saving">保存中...</span>
              <span v-else>保存商品</span>
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 删除确认模态框 -->
    <div class="modal" v-if="showDeleteModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>删除商品</h2>
          <button class="close-modal" @click="showDeleteModal = false">&times;</button>
        </div>
        <div class="delete-confirm">
          <div style="font-size: 1.2rem; margin-bottom: 10px;">确定要删除 "{{ currentProduct.name }}" 吗？</div>
          <p style="color: #7f8c8d;">此操作不可撤销，商品将被永久删除</p>

          <div class="form-buttons" style="margin-top: 20px;">
            <button class="btn cancel-btn" @click="showDeleteModal = false">取消</button>
            <button class="btn save-btn" style="background: #e74c3c;" @click="deleteProduct" :disabled="deleting">
              <span v-if="deleting">删除中...</span>
              <span v-else>确认删除</span>
            </button>
          </div>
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
.manage-menu-view {
  --primary: #3498db;
  --primary-dark: #2980b9;
  --secondary: #2c3e50;
  --accent: #e74c3c;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --success: #2ecc71;
  --shadow: 0 5px 15px rgba(0,0,0,0.1);
  --transition: all 0.3s ease;

  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
  padding: 20px;
}
/* 添加图片上传相关样式 */
.image-upload-container {
  margin-top: 10px;
}

.upload-area {
  border: 2px dashed #3498db;
  border-radius: 10px;
  padding: 25px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background-color: #f8fafc;
  position: relative;
  overflow: hidden;
  min-height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-area:hover {
  border-color: #2980b9;
  background-color: #f0f7ff;
}

.upload-area.has-image {
  padding: 0;
  border: none;
  background: transparent;
}

.upload-label {
  cursor: pointer;
  width: 100%;
}

.upload-icon {
  font-size: 2.5rem;
  color: #3498db;
  margin-bottom: 10px;
}

.upload-text {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.upload-hint {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.preview-image {
  max-width: 100%;
  max-height: 250px;
  display: block;
  border-radius: 8px;
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 8px;
}

.upload-area.has-image:hover .overlay {
  opacity: 1;
}

.change-btn {
  background: white;
  padding: 8px 15px;
  border-radius: 20px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
}

.change-btn:hover {
  background: #f1f2f6;
  transform: translateY(-2px);
}

.upload-status {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
  color: #3498db;
  font-size: 0.9rem;
}

.loading-spinner.small {
  width: 20px;
  height: 20px;
  border-width: 3px;
}

/* 调整模态框内容 */
.modal-content {
  max-height: 95vh;
  overflow-y: auto;
}
.manage-menu-view * {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.manage-menu-view {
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

.add-product-btn {
  background: var(--success);
  color: white;
  border: none;
  padding: 12px 25px;
  border-radius: 50px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.15);
}

.add-product-btn:hover {
  background: #27ae60;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(46, 204, 113, 0.3);
}

/* 商品表格 */
.products-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
  border-radius: 15px;
  overflow: hidden;
}

.products-table thead {
  background: #eef2f7;
}

.products-table th {
  padding: 15px 20px;
  text-align: left;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
}

.products-table td {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  color: #2c3e50;
}

.products-table tbody tr:hover {
  background-color: #f0f7ff;
}

.product-image {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  object-fit: cover;
  background: #e3f2fd;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 1.5rem;
  color: #7f8c8d;
}

.product-image img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
  object-fit: cover;
}

.product-name {
  font-weight: 600;
  margin-bottom: 5px;
}

.product-description {
  color: #7f8c8d;
  font-size: 0.9rem;
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-price {
  font-weight: 600;
  color: #e74c3c;
}

.product-stock {
  display: inline-block;
  padding: 5px 10px;
  border-radius: 15px;
  font-size: 0.9rem;
  font-weight: 500;
}

.stock-high {
  background: rgba(46, 204, 113, 0.15);
  color: #27ae60;
}

.stock-medium {
  background: rgba(241, 196, 15, 0.15);
  color: #f39c12;
}

.stock-low {
  background: rgba(231, 76, 60, 0.15);
  color: #e74c3c;
}

.product-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  background: #f1f2f6;
  color: #2c3e50;
}

.action-btn:hover {
  transform: scale(1.1);
}

.edit-btn:hover {
  background: #3498db;
  color: white;
}

.delete-btn:hover {
  background: #e74c3c;
  color: white;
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

textarea.form-control {
  min-height: 100px;
  resize: vertical;
}

.form-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.btn {
  flex: 1;
  padding: 12px;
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

  .products-table {
    display: block;
    overflow-x: auto;
  }

  h1 {
    font-size: 2.2rem;
  }
}

@media (max-width: 480px) {
  .page-content {
    margin-top: 140px;
  }

  .form-buttons {
    flex-direction: column;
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