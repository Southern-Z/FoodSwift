<script>
import request from '@/api/request';

export default {
  name: "TradeManageView",
  data() {
    return {
      transactions: [],
      showTransactionDetailsModal: false,
      selectedTransaction: {},
      searchTerm: '',
      filterType: '',
      filterUserType: '',
      startDate: '',
      endDate: '',
      currentPage: 1,
      pageSize: 10,
      totalTransactions: 0
    };
  },
  computed: {
    filteredTransactions() {
      let result = this.transactions;

      // 搜索过滤
      if (this.searchTerm) {
        const term = this.searchTerm.toLowerCase();
        result = result.filter(trans =>
            trans.tradeNo.toLowerCase().includes(term) ||
            (trans.userId && trans.userId.toString().includes(term)) ||
            (trans.relatedOrder && trans.relatedOrder.toString().includes(term))
        );
      }

      // 交易类型过滤
      if (this.filterType) {
        result = result.filter(trans => trans.type === this.filterType);
      }

      // 用户类型过滤
      if (this.filterUserType) {
        result = result.filter(trans => trans.userType === this.filterUserType);
      }

      // 日期范围过滤
      if (this.startDate || this.endDate) {
        const start = this.startDate ? new Date(this.startDate) : null;
        const end = this.endDate ? new Date(this.endDate) : null;

        result = result.filter(trans => {
          const transDate = new Date(trans.tradeTime);
          return (!start || transDate >= start) && (!end || transDate <= end);
        });
      }

      return result;
    },
    totalPages() {
      return Math.ceil(this.filteredTransactions.length / this.pageSize);
    },
    paginatedTransactions() {
      const start = (this.currentPage - 1) * this.pageSize;
      return this.filteredTransactions.slice(start, start + this.pageSize);
    }
  },
  mounted() {
    this.fetchTransactions();
  },
  methods: {
    fetchTransactions() {
      request.post('/walletFlow/list')
          .then(response => {
            this.transactions = response.data.map(trans => ({
              ...trans,
              // 格式化金额
              amount: trans.amount ? parseFloat(trans.amount) : 0,
              // 确保交易时间格式正确
              tradeTime: trans.tradeTime || new Date().toISOString()
            }));
            this.totalTransactions = this.transactions.length;
          })
          .catch(error => {
            console.error('获取交易数据失败:', error);
            alert('获取交易数据失败');
          });
    },
    formatTransactionType(type) {
      const typeMap = {
        'recharge': '充值',
        'payment': '支付',
        'refund': '退款',
        'income': '收入',
        'withdraw': '提现'
      };
      return typeMap[type] || type;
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
    formatDateTime(dateTime) {
      if (!dateTime) return '';
      const date = new Date(dateTime);
      return date.toLocaleString();
    },
    viewTransactionDetails(transaction) {
      this.selectedTransaction = { ...transaction };
      this.showTransactionDetailsModal = true;
    },
    closeTransactionDetailsModal() {
      this.showTransactionDetailsModal = false;
    },
    resetFilters() {
      this.searchTerm = '';
      this.filterType = '';
      this.filterUserType = '';
      this.startDate = '';
      this.endDate = '';
      this.currentPage = 1;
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

<template>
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
        <router-link to="/TradeManage" class="nav-link active">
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
      <h1 class="page-title">交易流水</h1>
      <div class="action-bar">
        <div class="search-box">
          <input type="text" placeholder="搜索交易单号、用户ID或订单ID..." v-model="searchTerm">
          <button class="search-btn">🔍</button>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="filter-item">
        <label>交易类型：</label>
        <select v-model="filterType">
          <option value="">全部</option>
          <option value="recharge">充值</option>
          <option value="payment">支付</option>
          <option value="refund">退款</option>
          <option value="income">收入</option>
          <option value="withdraw">提现</option>
        </select>
      </div>
      <div class="filter-item">
        <label>用户类型：</label>
        <select v-model="filterUserType">
          <option value="">全部</option>
          <option value="admin">管理员</option>
          <option value="business">商家</option>
          <option value="customer">顾客</option>
          <option value="deliverman">骑手</option>
        </select>
      </div>
      <div class="filter-item">
        <label>起始日期：</label>
        <input type="date" v-model="startDate">
      </div>
      <div class="filter-item">
        <label>结束日期：</label>
        <input type="date" v-model="endDate">
      </div>
      <button class="reset-btn" @click="resetFilters">重置筛选</button>
    </div>

    <div class="table-container">
      <table>
        <thead>
        <tr>
          <th>流水ID</th>
          <th>用户ID</th>
          <th>用户类型</th>
          <th>交易金额</th>
          <th>交易类型</th>
          <th>交易单号</th>
          <th>交易时间</th>
          <th>关联订单</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="trans in paginatedTransactions" :key="trans.id">
          <td>{{ trans.id }}</td>
          <td>{{ trans.userId }}</td>
          <td><span :class="['user-type-badge', trans.userType]">{{ formatUserType(trans.userType) }}</span></td>
          <td :class="['amount-cell',
                         trans.type === 'recharge' || trans.type === 'income' || trans.type === 'refund' ? 'positive' : 'negative']">
            {{ trans.type === 'recharge' || trans.type === 'income' || trans.type === 'refund' ? '+' : '-' }}¥{{ Math.abs(trans.amount).toFixed(2) }}
          </td>
          <td><span :class="['type-badge', trans.type]">{{ formatTransactionType(trans.type) }}</span></td>
          <td>{{ trans.tradeNo }}</td>
          <td>{{ formatDateTime(trans.tradeTime) }}</td>
          <td>{{ trans.relatedOrder || '-' }}</td>
          <td>
            <button class="action-btn view" @click="viewTransactionDetails(trans)">详情</button>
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

  <!-- 模态框：查看交易详情 -->
  <div v-if="showTransactionDetailsModal" class="modal">
    <div class="modal-content">
      <span class="close" @click="closeTransactionDetailsModal">&times;</span>
      <h2>交易详情</h2>
      <div class="transaction-details-grid">
        <div class="detail-item">
          <strong>流水ID:</strong> {{ selectedTransaction.id }}
        </div>
        <div class="detail-item">
          <strong>用户ID:</strong> {{ selectedTransaction.userId }}
        </div>
        <div class="detail-item">
          <strong>用户类型:</strong>
          <span :class="['user-type-badge', selectedTransaction.userType]">
            {{ formatUserType(selectedTransaction.userType) }}
          </span>
        </div>
        <div class="detail-item">
          <strong>交易金额:</strong>
          <span :class="['amount-text',
                         selectedTransaction.type === 'recharge' || selectedTransaction.type === 'income' || selectedTransaction.type === 'refund' ? 'positive' : 'negative']">
            {{ selectedTransaction.type === 'recharge' || selectedTransaction.type === 'income' || selectedTransaction.type === 'refund' ? '+' : '-' }}¥{{ Math.abs(selectedTransaction.amount).toFixed(2) }}
          </span>
        </div>
        <div class="detail-item">
          <strong>交易类型:</strong>
          <span :class="['type-badge', selectedTransaction.type]">
            {{ formatTransactionType(selectedTransaction.type) }}
          </span>
        </div>
        <div class="detail-item">
          <strong>交易单号:</strong> {{ selectedTransaction.tradeNo }}
        </div>
        <div class="detail-item">
          <strong>交易时间:</strong> {{ formatDateTime(selectedTransaction.tradeTime) }}
        </div>
        <div class="detail-item">
          <strong>关联订单:</strong> {{ selectedTransaction.relatedOrder || '无' }}
        </div>
        <div class="detail-item full-width">
          <strong>备注:</strong> {{ selectedTransaction.remark || '无备注信息' }}
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 继承用户管理页面的样式 */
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

.content-container {
  background-color: #d4ddcb;
  padding: 100px 20px 40px;
  max-width: 1200px;
  margin: 0 auto;
}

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

.filter-item select, .filter-item input {
  padding: 8px 15px;
  border-radius: 6px;
  border: 1px solid #ddd;
  background: white;
  outline: none;
  transition: var(--transition);
}

.filter-item select:focus, .filter-item input:focus {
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

/* 交易类型徽章 */
.type-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

.type-badge.recharge {
  background: rgba(46, 204, 113, 0.15);
  color: var(--success);
}

.type-badge.payment {
  background: rgba(231, 76, 60, 0.15);
  color: var(--danger);
}

.type-badge.refund {
  background: rgba(52, 152, 219, 0.15);
  color: var(--info);
}

.type-badge.income {
  background: rgba(243, 156, 18, 0.15);
  color: var(--warning);
}

.type-badge.withdraw {
  background: rgba(155, 89, 182, 0.15);
  color: #9b59b6;
}

/* 金额样式 */
.amount-cell.positive {
  color: var(--success);
  font-weight: 600;
}

.amount-cell.negative {
  color: var(--danger);
  font-weight: 600;
}

.amount-text.positive {
  color: var(--success);
  font-weight: 600;
  font-size: 1.2rem;
}

.amount-text.negative {
  color: var(--danger);
  font-weight: 600;
  font-size: 1.2rem;
}

/* 操作按钮 */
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

/* 交易详情网格 */
.transaction-details-grid {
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

/* 响应式调整 */
@media (max-width: 768px) {
  .transaction-details-grid {
    grid-template-columns: 1fr;
  }

  .detail-item.full-width {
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
}
</style>