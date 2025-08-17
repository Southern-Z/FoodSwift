import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import customerIndexView   from "@/views/CustomerIndexView.vue";
import OrderView from '../views/OrderView.vue';
import CartView from '../views/CartView.vue';
import OrderHistoryView  from "@/views/OrderHistoryView.vue";
import OrderDetailView from '../views/OrderDetail.vue';
import RegisterView from '../views/RegisterView.vue';
import CommentView from '../views/CommentView.vue';
import BusinessView from '../views/BusinessIndexView.vue';
import AdminView from '../views/AdminIndexView.vue';
import ManagerMenuView from '../views/ManageMenuView.vue';
import ManageOrderView   from "@/views/ManageOrderView.vue";
import DelverManView from '../views/DeliverManIndexView.vue';
import MyOrderView from '../views/MyOrderView.vue';
import GetOrderView  from "@/views/GetOrderView.vue";
import UserManagementView from "@/views/UserManagementView.vue";
import TradeManageView from "@/views/TradeManageView.vue";


const routes = [
  {
    path: '/',
    name: 'Login',
    component: LoginView
  },
  {
    path: '/register',
    name: 'Register',
    component: RegisterView
  },
  {
    path: '/customer',
    name: 'customerIndex',
    component: customerIndexView
  },
  {
    path: '/order',
    name: 'Order',
    component: OrderView
  },
  {
    path: '/cart',
    name: 'Cart',
    component: CartView
  },
  {
    path: '/order-history',
    name: 'OrderHistory',
    component: OrderHistoryView
  },
  {
    path: '/order/:id',
    name: 'OrderDetails',
    component: OrderDetailView
  },
  {
    path: '/comment',
    name: 'CommentView',
    component: CommentView
  },
  {
    path: '/business',
    name: 'BusinessView',
    component: BusinessView
  },
  {
    path: '/admin',
    name: 'AdminView',
    component: AdminView
  },
  {
    path: '/managerMenu',
    name: 'ManagerMenuView',
    component: ManagerMenuView
  },
  {
    path: '/manageOrder',
    name: 'ManageOrderView',
    component: ManageOrderView
  },
  {
    path: '/deliverman',
    name: 'DelverManView',
    component: DelverManView
  },
  {
    path: '/MyOrder',
    name: 'MyOrderView',
    component: MyOrderView
  },
  {
    path: '/GetOrder',
    name: 'GetOrderView',
    component: GetOrderView
  },
  {
    path: '/userManagement',
    name: 'UserManagementView',
    component: UserManagementView
  },
  {
    path: '/TradeManage',
    name: 'TradeManageView',
    component: TradeManageView
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;