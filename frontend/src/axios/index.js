import axios from 'axios';
import router from '../router'

const axiosInstance = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 20000, // 请求超时时间
});

// 请求拦截器
axiosInstance.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            // 将token添加到请求头部
            config.headers.authorization = token;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

//响应拦截器

axiosInstance.interceptors.response.use(
    response => {
        if (response.headers.authorization) {
            localStorage.setItem('token', response.headers.authorization)
        }
        return response
    },
    error => {
        const status = error.response.status
        if (status === 400 || status === 401) {
            router.push('/hello-world/login')
            // return Promise.resolve(error.response)
            alert("令牌失效，请重新登录！")
        }
        return Promise.reject(error);
    }
)
export default axiosInstance;