import axios from 'axios';

// 创建 axios 实例
const service = axios.create({
    baseURL: 'http://localhost:8080', // 改为相对路径，让代理生效
    timeout: 5000,
    withCredentials: true,
    // 移除 headers 中的跨域配置
});

// 请求拦截器
service.interceptors.request.use(
    config => {
        // 添加跨域凭证
        config.xhrFields = { withCredentials: true };

        // 从 sessionStorage 获取当前用户类型
        const userType = sessionStorage.getItem('currentUserType') || '';
        const userId = sessionStorage.getItem('currentUserId') || '';
        const tokenKey = `${userType}_${userId}_token`;

        // 获取当前用户类型的 token
        const token = sessionStorage.getItem(tokenKey);
        if (token) {
            // 将 Token 添加到请求头
            config.headers.Authorization = token;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器
service.interceptors.response.use(
    response => {
        if (response.status === 200) {
            return response.data;
        }
        return Promise.reject(response);
    },
    error => {
        // 增强错误处理
        if (error.response) {
            console.error("API Error:", error.response.data);
        } else {
            console.error("Network Error:", error.message);
        }
        return Promise.reject(error);
    }
);

export default service;