<template>
  <div class="comment-page">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="nav-container">
        <div class="logo">
          <div class="logo-icon">F</div>
          <span>FoodSwift</span>
        </div>

        <div class="nav-links">
          <router-link v-if="userRole === 'customer'" to="/order" class="nav-link">
            <span class="nav-icon">🍔</span>点餐
          </router-link>
          <router-link v-if="userRole === 'customer'" to="/cart" class="nav-link">
            <i class="fas fa-shopping-cart cart-icon"></i>购物车
            <span v-if="cartCount > 0" class="cart-count">{{ cartCount }}</span>
          </router-link>
          <router-link v-if="userRole === 'customer'" to="/order-history" class="nav-link">
            <span class="nav-icon">📋</span>我的订单
          </router-link>

          <router-link v-if="userRole === 'business'" to="/manageOrder" class="nav-link">
            <span class="nav-icon">📊</span>订单管理
          </router-link>
          <router-link v-if="userRole === 'business'" to="/managerMenu" class="nav-link">
            <span class="nav-icon">🍽️</span>菜单管理
          </router-link>

          <router-link v-if="userRole === 'deliverman'" to="/GetOrder" class="nav-link">
            <span class="nav-icon">🛵</span>配送订单
          </router-link>
          <router-link v-if="userRole === 'deliverman'" to="/MyOrder" class="nav-link">
            <span class="nav-icon">📝</span>配送历史
          </router-link>

          <router-link to="/comment" class="nav-link active">
            <span class="nav-icon">👥</span>社区
          </router-link>

          <router-link :to="personalCenterLink" class="nav-link">
            <span class="nav-icon">👤</span>个人中心
          </router-link>
        </div>
      </div>
    </div>

    <div class="container">
      <h1 class="page-title">美食社区评论</h1>

      <!-- 评论表单 - 只对顾客显示 -->
      <div v-if="userRole === 'customer'" class="comment-form">
        <h2 class="form-title"><i class="fas fa-edit"></i> 发表你的评论</h2>
        <form @submit.prevent="submitComment">
          <input type="hidden" name="rating" v-model="ratingValue">
          <input type="hidden" name="customerId" :value="customerId">
          <input type="hidden" name="action" value="sb">

          <div class="form-group">
            <label>评分</label>
            <div class="rating-container">
              <div class="rating-stars">
                <span v-for="i in 5" :key="i" class="star"
                      :data-value="i"
                      @click="setRating(i)"
                      :class="{ active: i <= ratingValue }">
                  {{ i <= ratingValue ? '★' : '☆' }}
                </span>
              </div>
              <div class="rating-value">{{ ratingValue }}</div>
            </div>
          </div>

          <div class="form-group">
            <label for="commentContent">评论内容</label>
            <textarea id="commentContent" v-model="commentContent"
                      placeholder="分享你的用餐体验..." required></textarea>
          </div>

          <div class="form-group">
            <label>上传图片（最多4张）</label>
            <div class="image-upload-container">
              <div class="upload-area" id="dropArea"
                   @click="triggerFileInput"
                   @dragover.prevent="highlightDropArea"
                   @dragenter.prevent="highlightDropArea"
                   @dragleave.prevent="unhighlightDropArea"
                   @drop.prevent="handleDrop">
                <div class="upload-icon"><i class="fas fa-cloud-upload-alt"></i></div>
                <div class="upload-text">
                  <h3>拖放图片到此处</h3>
                  <p>支持 JPG, PNG, GIF 格式</p>
                  <button type="button" class="browse-btn" @click.stop="triggerFileInput">选择图片</button>
                </div>
              </div>
              <input type="file" ref="fileInput" class="file-input"
                     multiple accept="image/*" @change="handleFileSelect">
              <div class="preview-container">
                <div v-for="(preview, index) in imagePreviews" :key="index" class="preview-item">
                  <img :src="preview.url" class="preview-img">
                  <button class="remove-btn" @click="removeImage(index)">×</button>
                  <div v-if="imagePreviews.length >= maxImages" class="max-indicator">最多4张图片</div>
                </div>
              </div>
            </div>
          </div>

          <button type="submit" class="submit-btn" :disabled="isSubmitting">
            <i class="fas fa-paper-plane"></i>
            {{ isSubmitting ? '提交中...' : '提交评论' }}
          </button>
        </form>
      </div>

      <div v-else class="comment-form" style="text-align: center; padding: 40px;">
        <h2><i class="fas fa-info-circle"></i>
          <span v-if="userRole === 'business'">商家账号无法发表评论</span>
          <span v-else-if="userRole === 'deliver'">骑手账号无法发表评论</span>
          <span v-else>请登录顾客账号发表评论</span>
        </h2>
        <p style="color: #7f8c8d; margin-top: 15px;">
          只有顾客账号可以发表评论，您可以查看顾客的评论
        </p>
      </div>

      <!-- 评论列表 -->
      <div class="comments-container">
        <div v-if="comments.length > 0">
          <div v-for="comment in comments" :key="comment.id" class="comment-card">
            <!-- 徽章区域 -->
            <div class="comment-badges">
              <div v-if="comment.isMyComment" class="comment-badge badge-my">
                <i class="fas fa-user-circle"></i> 我的评论
              </div>
              <div v-if="comment.isQualityComment" class="comment-badge badge-quality">
                <i class="fas fa-star"></i> 优质评论
              </div>
              <!-- 用户角色徽章 -->
              <div class="comment-badge" :class="'badge-' + comment.role">
                <i class="fas fa-user-tag"></i> {{ roleNames[comment.role] }}
              </div>
            </div>

            <div class="comment-header">
              <div class="user-avatar">{{ comment.initials }}</div>
              <div class="user-info">
                <div class="user-name">{{ comment.customerName }}</div>
                <div class="comment-time">{{ formatDate(comment.time) }}</div>
              </div>
            </div>

            <div class="comment-rating">
              <div class="stars">
                <span v-for="i in 5" :key="i">
                  {{ i <= comment.rating ? '★' : '☆' }}
                </span>
              </div>
            </div>

            <div class="comment-content">
              {{ comment.content }}
            </div>

            <div v-if="comment.images && comment.images.length > 0" class="comment-images">
              <img v-for="(image, idx) in comment.images" :key="idx"
                   :src="image.imageUrl" alt="评论图片" class="comment-img"
                   @click="openImageModal(image.imageUrl)">
            </div>

            <div class="comment-actions">
              <button class="action-btn like"
                      :class="{ 'active-like': comment.liked }"
                      @click="toggleLike(comment)">
                <i class="fas fa-thumbs-up"></i> 赞 (<span class="like-count">{{ comment.likes }}</span>)
              </button>
              <button class="action-btn dislike"
                      :class="{ 'active-dislike': comment.disliked }"
                      @click="toggleDislike(comment)">
                <i class="fas fa-thumbs-down"></i> 踩 (<span class="dislike-count">{{ comment.dislikes }}</span>)
              </button>
            </div>
          </div>
        </div>
        <div v-else class="no-comments">
          <i class="fas fa-comments"></i>
          <h3>暂无评论</h3>
          <p>成为第一个分享用餐体验的人！</p>
        </div>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <div v-if="showImageModal" class="modal" @click="closeImageModal">
      <span class="close" @click="closeImageModal">&times;</span>
      <img class="modal-content" :src="selectedImage">
    </div>

    <!-- 加载指示器 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <div class="loading-text">加载中...</div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import request from '@/api/request';
import { format } from 'date-fns';
import zhCN from 'date-fns/locale/zh-CN';

export default {
  name: 'CommentView',
  setup() {
    // 用户数据 - 初始值设为null，从后端获取
    const userRole = ref(null);
    const customerId = ref(null);
    const cartCount = ref(0);
    const isUserLoading = ref(true); // 添加用户加载状态

    const personalCenterLink = computed(() => {
      switch (userRole.value) {
        case 'customer': return '/customer';
        case 'business': return '/business';
        case 'deliverman': return '/deliverman';
        default: return '/';
      }
    });

    // 角色名称映射
    const roleNames = {
      customer: '顾客',
      business: '商家',
      deliver: '骑手'
    };

    // 评论表单数据
    const ratingValue = ref(0);
    const commentContent = ref('');
    const fileInput = ref(null);
    const imagePreviews = ref([]);
    const maxImages = 4;
    const isSubmitting = ref(false);

    // 评论列表数据
    const comments = ref([]);
    const isLoading = ref(true);

    // 图片预览模态框
    const showImageModal = ref(false);
    const selectedImage = ref('');

    // 方法
    const setRating = (value) => {
      ratingValue.value = value;
    };

    const triggerFileInput = () => {
      fileInput.value.click();
    };

    const highlightDropArea = (e) => {
      e.target.classList.add('active');
    };

    const unhighlightDropArea = (e) => {
      e.target.classList.remove('active');
    };

    const handleDrop = (e) => {
      unhighlightDropArea(e);
      const files = e.dataTransfer.files;
      handleFiles(files);
    };

    const handleFileSelect = (e) => {
      handleFiles(e.target.files);
    };

    const handleFiles = (files) => {
      if (imagePreviews.value.length + files.length > maxImages) {
        alert(`最多只能上传${maxImages}张图片。您已上传${imagePreviews.value.length}张，试图添加${files.length}张`);
        return;
      }

      Array.from(files).forEach(file => {
        if (!file.type.match('image.*')) {
          alert(`文件${file.name}不是图片类型，已跳过`);
          return;
        }

        const reader = new FileReader();
        reader.onload = (e) => {
          imagePreviews.value.push({
            file,
            url: e.target.result
          });
        };
        reader.readAsDataURL(file);
      });
    };

    const removeImage = (index) => {
      imagePreviews.value.splice(index, 1);
    };

    const submitComment = async () => {
      if (!customerId.value) {
        alert('请先登录后再发表评论');
        return;
      }

      if (ratingValue.value === 0) {
        alert('请选择评分');
        return;
      }

      if (!commentContent.value.trim()) {
        alert('请输入评论内容');
        return;
      }

      isSubmitting.value = true;

      try {
        // 创建FormData对象
        const formData = new FormData();
        formData.append('rating', ratingValue.value);

        formData.append('content', commentContent.value);

        // 添加图片文件
        imagePreviews.value.forEach((preview) => {
          formData.append(`images`, preview.file);
        });

        // 发送POST请求
        const response = await request.post('/comment/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        console.log("评论上传", response);
        // 处理响应
        if (response.success) {
          // 添加新评论到列表
          const newComment = {
            ...response.data,
            isMyComment: true,
            isQualityComment: response.data.likes > 50 && response.data.dislikes < 5,
            // 生成首字母
            initials: response.data.customerName ? response.data.customerName.charAt(0) : 'U',
            // 使用当前用户的角色
            role: userRole.value
          };

          comments.value.unshift(newComment);

          // 重置表单
          ratingValue.value = 0;
          commentContent.value = '';
          imagePreviews.value = [];

          alert('评论已成功提交！');
          window.location.reload();//刷新
        } else {
          alert(`提交失败: ${response.message}`);
        }
      } catch (error) {
        console.error('提交评论时出错:', error);
        alert('提交评论时出错，请重试');
      } finally {
        isSubmitting.value = false;
      }
    };

    const formatDate = (date) => {
      return format(new Date(date), 'yyyy-MM-dd HH:mm', { locale: zhCN });
    };

    const toggleLike = async (comment) => {
      if (!customerId.value) {
        alert('请先登录后再操作');
        return;
      }

      try {
        const response = await request.post(`/comment/${comment.id}/like`);

        if (response.success) {
          // 更新前端状态
          comment.liked = !comment.liked;
          comment.likes = response.data.likes;

          // 如果之前点踩了，取消点踩
          if (comment.liked && comment.disliked) {
            comment.disliked = false;
            comment.dislikes = response.data.dislikes;
          }
        }
      } catch (error) {
        console.error('点赞操作出错:', error);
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
    const toggleDislike = async (comment) => {
      if (!customerId.value) {
        alert('请先登录后再操作');
        return;
      }

      try {
        const response = await request.post(`/comment/${comment.id}/dislike`);

        if (response.success) {
          // 更新前端状态
          comment.disliked = !comment.disliked;
          comment.dislikes = response.data.dislikes;

          // 如果之前点赞了，取消点赞
          if (comment.disliked && comment.liked) {
            comment.liked = false;
            comment.likes = response.data.likes;
          }
        }
      } catch (error) {
        console.error('点踩操作出错:', error);
      }
    };

    const openImageModal = (imageUrl) => {
      selectedImage.value = imageUrl;
      showImageModal.value = true;
    };

    const closeImageModal = () => {
      showImageModal.value = false;
    };

    // 加载当前用户信息
    const loadCurrentUser = async () => {
      try {
        isUserLoading.value = true;
        const response = await request.post('/comment/current');
        console.log("用户信息",response)
        if (response.success) {
          userRole.value = response.data;
          customerId.value = response.id;
          // 其他用户信息...
          console.log("userRole",userRole.value);
        } else {
          console.error('获取用户信息失败:', response.message);
        }
      } catch (error) {
        console.error('加载用户信息时出错:', error);
      } finally {
        isUserLoading.value = false;
      }
    };

    // 加载评论列表
    const loadComments = async () => {
      try {
        isLoading.value = true;
        const response = await request.post('/comment/comments');
        console.log("所有评论", response);
        if (response.success) {
          comments.value = response.data.map(comment => ({
            ...comment,
            // 生成首字母
            initials: comment.customerName ? comment.customerName.charAt(0) : 'U',
            isMyComment: comment.customerId === customerId.value,
            isQualityComment: comment.likes > 50 && comment.dislikes < 5,
            // 检查当前用户是否已点赞/点踩
            liked: comment.likedUsers.includes(customerId.value),
            disliked: comment.dislikedUsers.includes(customerId.value),
            // 添加角色信息 - 这里假设后端返回了角色，如果没有则设为顾客
            role: comment.role || 'customer'
          }));
        } else {
          console.error('加载评论失败:', response.message);
        }
      } catch (error) {
        console.error('加载评论时出错:', error);
      } finally {
        isLoading.value = false;
      }
    };

    // 初始化
    onMounted(async () => {
      await fetchCartCount();
      // 先加载用户信息
      await loadCurrentUser();
      // 然后加载评论
      await loadComments();
    });

    return {
      // 数据
      userRole,
      customerId,
      cartCount,
      personalCenterLink,
      roleNames,
      ratingValue,
      commentContent,
      fileInput,
      imagePreviews,
      maxImages,
      comments,
      showImageModal,
      selectedImage,
      isSubmitting,
      isLoading,

      // 方法
      setRating,
      triggerFileInput,
      highlightDropArea,
      unhighlightDropArea,
      handleDrop,
      handleFileSelect,
      removeImage,
      submitComment,
      formatDate,
      toggleLike,
      toggleDislike,
      openImageModal,
      closeImageModal
    };
  }
};
</script>

<style scoped>

/* 此处包含所有之前提供的CSS样式 */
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

/* 基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background-color: #f8f9fa;
  color: #333;
  margin: 0;
  padding: 0;
  padding-top: 80px;
  line-height: 1.6;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 30px;
  position: relative;
}

.page-title:after {
  content: '';
  display: block;
  width: 100px;
  height: 4px;
  background: #3498db;
  margin: 15px auto;
  border-radius: 2px;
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
  display: flex;
  align-items: center;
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

/* 评论表单样式 */
.comment-form {
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.05);
  padding: 25px;
  margin-bottom: 40px;
}

.form-title {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.form-title i {
  margin-right: 10px;
  color: #3498db;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
}

.rating-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rating-stars {
  display: flex;
  gap: 5px;
}

.rating-stars .star {
  font-size: 28px;
  color: #ddd;
  cursor: pointer;
  transition: color 0.2s;
}

.rating-stars .star:hover,
.rating-stars .star.active {
  color: #ffc107;
}

.rating-value {
  font-size: 1.2rem;
  font-weight: bold;
  color: #ff9800;
}

textarea {
  width: 100%;
  height: 120px;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: vertical;
  font-size: 1rem;
  transition: border-color 0.3s;
}

textarea:focus {
  border-color: #3498db;
  outline: none;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

.submit-btn {
  background: #3498db;
  color: white;
  border: none;
  border-radius: 30px;
  padding: 12px 30px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.submit-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

/* 图片上传区域 */
.image-upload-container {
  margin-bottom: 20px;
}

.upload-label {
  display: inline-block;
  padding: 10px 20px;
  background: #f0f7ff;
  color: #3498db;
  border-radius: 30px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
  border: 2px dashed #3498db;
}

.upload-label:hover {
  background: #e1f0ff;
}

.file-input {
  display: none;
}

.preview-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 15px;
}

.preview-item {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 5px;
  right: 5px;
  background: rgba(231, 76, 60, 0.8);
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
}

/* 评论列表样式 */
.comments-container {
  display: grid;
  grid-template-columns: 1fr;
  gap: 25px;
}

.comment-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.05);
  padding: 25px;
  transition: transform 0.3s;
  position: relative;
}

.comment-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.user-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #3498db;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
  margin-right: 15px;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-name {
  font-weight: 600;
  font-size: 1.2rem;
  color: #2c3e50;
  margin-bottom: 3px;
}

.comment-time {
  font-size: 0.9rem;
  color: #7f8c8d;
}

.comment-rating {
  margin-bottom: 15px;
}

.comment-rating .stars {
  color: #ffc107;
  font-size: 1.2rem;
}

.comment-content {
  font-size: 1.1rem;
  line-height: 1.6;
  color: #34495e;
  margin-bottom: 20px;
}

.comment-images {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.comment-img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.comment-img:hover {
  transform: scale(1.05);
}

.comment-actions {
  display: flex;
  gap: 15px;
}

.action-btn {
  background: #f8f9fa;
  border: 1px solid #eee;
  border-radius: 30px;
  padding: 8px 20px;
  font-size: 0.95rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #f0f7ff;
  border-color: #d6eaf8;
}

.action-btn.like:hover {
  color: #3498db;
}

.action-btn.dislike:hover {
  color: #e74c3c;
}

.action-btn.active-like {
  background: #e3f2fd;
  color: #3498db;
  border-color: #bbdefb;
}

.action-btn.active-dislike {
  background: #ffebee;
  color: #e74c3c;
  border-color: #ffcdd2;
}

.no-comments {
  text-align: center;
  padding: 50px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.05);
}

.no-comments i {
  font-size: 4rem;
  color: #bdc3c7;
  margin-bottom: 20px;
}

.no-comments h3 {
  color: #7f8c8d;
  margin-bottom: 15px;
}

/* 徽章样式 */
.comment-badges {
  position: absolute;
  top: 15px;
  right: 20px;
  display: flex;
  gap: 10px;
}

.comment-badge {
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.badge-my {
  background-color: #e3f2fd;
  color: #1976d2;
}

.badge-quality {
  background-color: #e8f5e9;
  color: #388e3c;
}

/* 模态框样式 */
.modal {
  display: block;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0,0,0,0.9);
  z-index: 2000;
  overflow: auto;
}

.modal-content {
  display: block;
  max-width: 90%;
  max-height: 90%;
  margin: 5% auto;
}

.close {
  position: absolute;
  top: 20px;
  right: 35px;
  color: #f1f1f1;
  font-size: 40px;
  font-weight: bold;
  cursor: pointer;
  transition: 0.3s;
}

.close:hover {
  color: #bbb;
}

/* 新增上传区域样式 */
.upload-area {
  border: 2px dashed #3498db;
  border-radius: 10px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f8fafc;
  position: relative;
  margin-bottom: 15px;
}

.upload-area:hover {
  background: #e3f2fd;
  border-color: #2980b9;
}

.upload-area.active {
  background: #d1e7ff;
  border-color: #1e6bc4;
}

.upload-icon {
  font-size: 60px;
  color: #3498db;
  margin-bottom: 15px;
}

.upload-text h3 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 1.4rem;
}

.upload-text p {
  color: #7f8c8d;
  margin-bottom: 15px;
}

.browse-btn {
  background: #3498db;
  color: white;
  border: none;
  padding: 10px 25px;
  border-radius: 6px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.browse-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.3);
}

.preview-container {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-top: 20px;
}

.preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
}

.preview-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0,0,0,0.15);
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  background: #e74c3c;
  color: white;
  border: none;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  opacity: 0.8;
}

.remove-btn:hover {
  opacity: 1;
  transform: scale(1.1);
}

.max-indicator {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.85rem;
}

/* 原有样式保持不变，新增徽章样式 */
.comment-badges {
  position: absolute;
  top: 15px;
  right: 20px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.comment-badge {
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.badge-my {
  background-color: #e3f2fd;
  color: #1976d2;
}

.badge-quality {
  background-color: #e8f5e9;
  color: #388e3c;
}

.badge-customer {
  background-color: #e3f2fd;
  color: #1976d2;
}

.badge-business {
  background-color: #e8f5e9;
  color: #388e3c;
}

.badge-deliver {
  background-color: #fff3e0;
  color: #ef6c00;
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

  .comment-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .user-avatar {
    margin-bottom: 10px;
  }

  .action-btn {
    padding: 6px 15px;
    font-size: 0.85rem;
  }
}
/* 新增加载指示器样式 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 3000;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 5px solid #f3f3f3;
  border-top: 5px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 15px;
  font-size: 1.2rem;
  color: #3498db;
  font-weight: bold;
}
</style>