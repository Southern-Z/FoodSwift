<template>
  <!-- 顶部导航栏 -->
  <div class="top-navbar">
    <div class="nav-container">
      <div class="logo">
        <div class="logo-icon">F</div>
        <span>FoodSwift</span>
      </div>

      <div class="nav-links">
        <router-link to="/userManagement" class="nav-link active">
          <span class="nav-icon">👥</span>用户管理
        </router-link>
        <router-link to="/TradeManage" class="nav-link">
          <span class="nav-icon">📋</span>交易流水
        </router-link>
        <router-link to="/admin" class="nav-link">
          <span class="nav-icon">👤</span>管理员中心
        </router-link>
      </div>
    </div>
  </div>

  <div class="content-container">
    <div class="header-section">
      <h1 class="page-title">用户管理</h1>
      <div class="action-bar">
        <div class="search-box">
          <input type="text" placeholder="搜索用户名或姓名..." v-model="searchTerm">
          <button class="search-btn">🔍</button>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="filter-item">
        <label>用户类型：</label>
        <select v-model="filterType">
          <option value="">全部</option>
          <option value="admin">管理员</option>
          <option value="business">商家</option>
          <option value="customer">顾客</option>
          <option value="deliverman">骑手</option>
        </select>
      </div>
      <div class="filter-item">
        <label>状态：</label>
        <select v-model="filterStatus">
          <option value="">全部</option>
          <option value="1">正常</option>
          <option value="0">禁用</option>
        </select>
      </div>
      <button class="reset-btn" @click="resetFilters">重置筛选</button>
    </div>

    <div class="table-container">
      <table>
        <thead>
        <tr>
          <th>头像</th>
          <th>ID</th>
          <th>用户名</th>
          <th>用户类型</th>
          <th>姓名</th>
          <th>状态</th>
          <th>余额</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="user in filteredUsers" :key="user.id">
          <td>
            <img :src="user.url || 'default-avatar.png'" alt="Avatar" class="avatar">
          </td>
          <td>{{ user.id }}</td>
          <td>{{ user.userName }}</td>
          <td><span :class="['user-type-badge', user.userType]">{{ formatUserType(user.userType) }}</span></td>
          <td>{{ user.name }}</td>
          <td>
            <span :class="['status-badge', user.status === 1 ? 'active' : 'inactive']">
              {{ user.status === 1 ? '正常' : '禁用' }}
            </span>
          </td>
          <td>¥{{ (user.balance ).toFixed(2) }}</td>
          <td>
            <div class="action-buttons">
              <button class="action-btn view" @click="viewUserDetails(user)">详情</button>
              <button
                  class="action-btn toggle-status"
                  @click="toggleUserStatus(user)"
                  :class="user.status === 1 ? 'disable' : 'enable'"
              >
                {{ user.status === 1 ? '禁用' : '启用' }}
              </button>
            </div>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <button class="pagination-btn" @click="prevPage" :disabled="currentPage === 1">上一页</button>
      <span>第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</span>
      <button class="pagination-btn" @click="nextPage" :disabled="currentPage === totalPages">下一页</button>
    </div>
  </div>

  <!-- 模态框：查看用户详情 -->
  <div v-if="showUserDetailsModal" class="modal">
    <div class="modal-content">
      <span class="close" @click="closeUserDetailsModal">&times;</span>
      <h2>用户详情</h2>
      <div class="user-details-grid">
        <div class="detail-item">
          <strong>ID:</strong> {{ selectedUser.id }}
        </div>
        <div class="detail-item">
          <strong>用户名:</strong> {{ selectedUser.userName }}
        </div>
        <div class="detail-item">
          <strong>用户类型:</strong>
          <span :class="['user-type-badge', selectedUser.userType]">
            {{ formatUserType(selectedUser.userType) }}
          </span>
        </div>
        <div class="detail-item">
          <strong>姓名:</strong> {{ selectedUser.name }}
        </div>
        <div class="detail-item">
          <strong>性别:</strong> {{ selectedUser.gender }}
        </div>
        <div class="detail-item">
          <strong>电话:</strong> {{ selectedUser.telephone }}
        </div>
        <div class="detail-item">
          <strong>状态:</strong>
          <span :class="['status-badge', selectedUser.status === 1 ? 'active' : 'inactive']">
            {{ selectedUser.status === 1 ? '正常' : '禁用' }}
          </span>
        </div>
        <div class="detail-item">
          <strong>余额:</strong> ¥{{ (selectedUser.balance ).toFixed(2) }}
        </div>
        <div class="detail-item" v-if="selectedUser.userType === 'business'">
          <strong>店铺名称:</strong> {{ selectedUser.shopName }}
        </div>
        <div class="detail-item" v-if="selectedUser.userType === 'business' || selectedUser.userType === 'deliverman'">
          <strong>身份证号:</strong> {{ selectedUser.idCard }}
        </div>
        <div class="detail-item" v-if="selectedUser.userType === 'customer'">
          <strong>生日:</strong> {{ selectedUser.birthday }}
        </div>
        <div class="detail-item" v-if="selectedUser.userType === 'deliverman'">
          <strong>交通工具:</strong> {{ selectedUser.vBrand }} ({{ selectedUser.vType }})
        </div>
        <div class="detail-item full-width">
          <strong>地址:</strong> {{ selectedUser.address }}
        </div>
        <div class="detail-item full-width">
          <strong>头像:</strong>
          <img :src="selectedUser.url || 'default-avatar.png'" alt="Avatar" class="avatar-large">
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/api/request';

export default {
  name: "UserManagementView",
  data() {
    return {
      users: [],
      showUserDetailsModal: false,
      selectedUser: {},
      showEditUserModal: false,
      editedUser: {},
      isEditing: false,
      searchTerm: '',
      filterType: '',
      filterStatus: '',
      currentPage: 1,
      pageSize: 10,
      totalUsers: 0
    };
  },
  computed: {
    filteredUsers() {
      let result = this.users;

      if (this.searchTerm) {
        const term = this.searchTerm.toLowerCase();
        result = result.filter(user =>
            user.userName.toLowerCase().includes(term) ||
            user.name.toLowerCase().includes(term) ||
            user.telephone.includes(term)
        );
      }

      if (this.filterType) {
        result = result.filter(user => user.userType === this.filterType);
      }

      if (this.filterStatus !== '') {
        result = result.filter(user => user.status === parseInt(this.filterStatus));
      }

      return result;
    },
    totalPages() {
      return Math.ceil(this.filteredUsers.length / this.pageSize);
    },
    paginatedUsers() {
      const start = (this.currentPage - 1) * this.pageSize;
      return this.filteredUsers.slice(start, start + this.pageSize);
    }
  },
  mounted() {
    this.fetchUsers();
  },
  methods: {
    fetchUsers() {
      request.post('/customer/selectAll')
          .then(response => {
            this.users = response.data.map(user => ({
              ...user,
              // 添加默认值以匹配数据库结构
              status: user.status !== undefined ? user.status : 1,
              balance: user.balance !== undefined ? user.balance : 0,
              address: user.address || '',
              idCard: user.idCard || '',
              shopName: user.shopName || '',
              birthday: user.birthday || '',
              vType: user.vType || '',
              vBrand: user.vBrand || ''
            }));
            this.totalUsers = this.users.length;
          })
          .catch(error => {
            console.error('获取用户数据失败:', error);
          });
    },
    formatUserType(type) {
      const typeMap = {
        'admin': '管理员',
        'business': '商家',
        'customer': '顾客',
        'deliverman': '骑手'
      };
      return typeMap[type] || type;
    },
    viewUserDetails(user) {
      this.selectedUser = { ...user };
      this.showUserDetailsModal = true;
    },
    closeUserDetailsModal() {
      this.showUserDetailsModal = false;
    },
    toggleUserStatus(user) {
      const newStatus = user.status === 1 ? 0 : 1;
      const confirmMessage = newStatus === 0
          ? `确定要禁用用户 ${user.userName} 吗？`
          : `确定要启用用户 ${user.userName} 吗？`;

      if (confirm(confirmMessage)) {
        request.post('/customer/updateStatus', {
          id: user.id,
          status: newStatus
        })
            .then(() => {
              user.status = newStatus;
              alert('状态更新成功');
            })
            .catch(error => {
              console.error('更新用户状态失败:', error);
              alert('状态更新失败');
            });
      }
    },
    resetFilters() {
      this.searchTerm = '';
      this.filterType = '';
      this.filterStatus = '';
    },
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
      }
    },
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
      }
    }
  }
};
</script>

<style scoped>
/* 根变量 */
:root {
  --primary: #4a6fa5;
  --primary-dark: #3a5985;
  --secondary: #2c3e50;
  --accent: #fffb00;
  --light: #f8f9fa;
  --dark: #2c3e50;
  --gray: #7f8c8d;
  --light-gray: #f1f2f6;
  --lighter-gray: #f8f9fc;
  --success: #2ecc71;
  --warning: #f39c12;
  --info: #3498db;
  --danger: #e74c3c;
  --shadow: 0 5px 15px rgba(0,0,0,0.08);
  --transition: all 0.3s ease;
}

/* 顶部导航栏 */
.top-navbar {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  background: white;
  box-shadow: var(--shadow);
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

/* 内容容器 */
.content-container {
  background-color: #d4ddcb;
  padding: 100px 20px 40px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面标题和操作栏 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
}

.page-title {
  color: var(--dark);
  font-size: 2.2rem;
  margin: 0;
  font-weight: 700;
}

.action-bar {
  display: flex;
  gap: 15px;
  align-items: center;
}

.search-box {
  display: flex;
  background: white;
  border-radius: 30px;
  overflow: hidden;
  box-shadow: var(--shadow);
}

.search-box input {
  border: none;
  padding: 10px 20px;
  width: 250px;
  outline: none;
  font-size: 1rem;
}

.search-btn {
  background: var(--primary);
  color: white;
  border: none;
  padding: 10px 20px;
  cursor: pointer;
  transition: var(--transition);
}

.search-btn:hover {
  background: var(--primary-dark);
}

.add-user-btn {
  background: var(--success);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 30px;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: var(--shadow);
}

.add-user-btn:hover {
  background: #27ae60;
  transform: translateY(-2px);
}

/* 筛选栏 */
.filter-bar {
  background: white;
  border-radius: 10px;
  padding: 15px 20px;
  margin-bottom: 25px;
  display: flex;
  gap: 20px;
  align-items: center;
  flex-wrap: wrap;
  box-shadow: var(--shadow);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-item label {
  font-weight: 500;
  color: var(--dark);
}

.filter-item select {
  padding: 8px 15px;
  border-radius: 6px;
  border: 1px solid #ddd;
  background: white;
  outline: none;
  transition: var(--transition);
}

.filter-item select:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(74, 111, 165, 0.2);
}

.reset-btn {
  background: var(--light-gray);
  color: var(--dark);
  border: none;
  padding: 8px 15px;
  border-radius: 6px;
  cursor: pointer;
  transition: var(--transition);
  margin-left: auto;
}

.reset-btn:hover {
  background: #e0e0e0;
}

/* 表格容器 */
.table-container {
  background-color: white;
  border-radius: 10px;
  box-shadow: var(--shadow);
  overflow: hidden;
  margin-bottom: 30px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 16px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

th {
  background-color: var(--lighter-gray);
  color: var(--dark);
  font-weight: 600;
  position: sticky;
  top: 0;
}

tr:hover {
  background-color: #f9f9ff;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f1f1f1;
}

.avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f1f1f1;
  margin-top: 10px;
}

/* 用户类型徽章 */
.user-type-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.user-type-badge.admin {
  background: rgba(231, 76, 60, 0.15);
  color: var(--danger);
}

.user-type-badge.business {
  background: rgba(52, 152, 219, 0.15);
  color: var(--info);
}

.user-type-badge.customer {
  background: rgba(46, 204, 113, 0.15);
  color: var(--success);
}

.user-type-badge.deliverman {
  background: rgba(243, 156, 18, 0.15);
  color: var(--warning);
}

/* 状态徽章 */
.status-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(46, 204, 113, 0.15);
  color: var(--success);
}

.status-badge.inactive {
  background: rgba(231, 76, 60, 0.15);
  color: var(--danger);
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  font-size: 0.9rem;
  transition: var(--transition);
}

.action-btn.view {
  background: rgba(52, 152, 219, 0.1);
  color: var(--info);
}

.action-btn.view:hover {
  background: rgba(52, 152, 219, 0.2);
}

.action-btn.edit {
  background: rgba(46, 204, 113, 0.1);
  color: var(--success);
}

.action-btn.edit:hover {
  background: rgba(46, 204, 113, 0.2);
}

.action-btn.toggle-status {
  background: rgba(243, 156, 18, 0.1);
  color: var(--warning);
}

.action-btn.disable {
  background: rgba(231, 76, 60, 0.1);
  color: var(--danger);
}

.action-btn.toggle-status:hover {
  opacity: 0.9;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 20px;
}

.pagination-btn {
  background: var(--primary);
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 6px;
  cursor: pointer;
  transition: var(--transition);
}

.pagination-btn:disabled {
  background: var(--light-gray);
  color: var(--gray);
  cursor: not-allowed;
}

.pagination-btn:not(:disabled):hover {
  background: var(--primary-dark);
  transform: translateY(-2px);
}

/* 模态框 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
}

.modal-content {
  background-color: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 700px;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
}

.close {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 28px;
  font-weight: bold;
  cursor: pointer;
  color: var(--gray);
  transition: var(--transition);
}

.close:hover {
  color: var(--accent);
}

/* 用户详情网格 */
.user-details-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-top: 20px;
}

.detail-item {
  padding: 12px 0;
  border-bottom: 1px solid #eee;
}

.detail-item.full-width {
  grid-column: span 2;
}

/* 表单样式 */
.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin: 20px 0;
}

.form-group {
  margin-bottom: 15px;
}

.form-group.full-width {
  grid-column: span 2;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-weight: 500;
  color: var(--dark);
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 1rem;
  transition: var(--transition);
}

.form-group input:focus,
.form-group select:focus {
  border-color: var(--primary);
  outline: none;
  box-shadow: 0 0 0 2px rgba(74, 111, 165, 0.2);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 20px;
}

.cancel-btn, .save-btn {
  padding: 10px 25px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 600;
  transition: var(--transition);
}

.cancel-btn {
  background: var(--light-gray);
  color: var(--dark);
}

.cancel-btn:hover {
  background: #e0e0e0;
}

.save-btn {
  background: var(--primary);
  color: white;
}

.save-btn:hover {
  background: var(--primary-dark);
  transform: translateY(-2px);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .form-grid, .user-details-grid {
    grid-template-columns: 1fr;
  }

  .detail-item.full-width, .form-group.full-width {
    grid-column: span 1;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .action-bar {
    width: 100%;
    justify-content: space-between;
  }

  .search-box input {
    width: 100%;
  }

  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .reset-btn {
    margin-left: 0;
  }

  .action-buttons {
    flex-wrap: wrap;
  }
}
</style>