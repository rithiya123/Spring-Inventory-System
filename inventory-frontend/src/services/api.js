import axios from 'axios';

const API_URLS = {
    auth: process.env.REACT_APP_API_AUTH_URL,
    inventory: process.env.REACT_APP_API_INVENTORY_URL,
    recovery: process.env.REACT_APP_API_RECOVERY_URL
};

// Create axios instances for each service
const createApiInstance = (baseURL) => {
    const instance = axios.create({
        baseURL,
        headers: {
            'Content-Type': 'application/json',
        },
    });

    // Request interceptor to add token
    instance.interceptors.request.use(
        (config) => {
            const token = localStorage.getItem('token');
            if (token) {
                config.headers.Authorization = `Bearer ${token}`;
            }
            return config;
        },
        (error) => {
            return Promise.reject(error);
        }
    );

    // Response interceptor for error handling
    instance.interceptors.response.use(
        (response) => response,
        (error) => {
            if (error.response?.status === 401) {
                localStorage.removeItem('token');
                localStorage.removeItem('user');
                window.location.href = '/login';
            }
            return Promise.reject(error);
        }
    );

    return instance;
};

export const authApi = createApiInstance(API_URLS.auth);
export const inventoryApi = createApiInstance(API_URLS.inventory);
export const recoveryApi = createApiInstance(API_URLS.recovery);

// Auth Service Methods
export const authService = {
    login: (username, password) =>
        authApi.post('/login', { username, password }),

    register: (userData) =>
        authApi.post('/register', userData),

    validateToken: (token) =>
        authApi.post('/validate', {}, {
            headers: { Authorization: `Bearer ${token}` }
        }),

    refreshToken: (refreshToken) =>
        authApi.post('/refresh', {}, {
            headers: { Authorization: `Bearer ${refreshToken}` }
        }),
};

// Inventory Service Methods
export const inventoryService = {
    getAllItems: () =>
        inventoryApi.get('/'),

    getItemById: (id) =>
        inventoryApi.get(`/${id}`),

    createItem: (itemData) =>
        inventoryApi.post('/', itemData),

    updateItem: (id, itemData) =>
        inventoryApi.put(`/${id}`, itemData),

    deleteItem: (id) =>
        inventoryApi.delete(`/${id}`),

    recoverItem: (recoveryToken) =>
        inventoryApi.post(`/recover/${recoveryToken}`),

    updateQuantity: (id, change) =>
        inventoryApi.patch(`/${id}/quantity?change=${change}`),

    getLowStockItems: (threshold = 10) =>
        inventoryApi.get(`/low-stock?threshold=${threshold}`),

    healthCheck: () =>
        inventoryApi.get('/health'),
};

// Recovery Service Methods
export const recoveryService = {
    logOperation: (recoveryData) =>
        recoveryApi.post('/log', recoveryData),

    recoverOperation: (logId) =>
        recoveryApi.post(`/recover/${logId}`),

    getLogsByEntity: (entityId) =>
        recoveryApi.get(`/logs/entity/${entityId}`),

    getLogsByToken: (recoveryToken) =>
        recoveryApi.get(`/logs/token/${recoveryToken}`),

    getPendingRecoveries: () =>
        recoveryApi.get('/pending'),

    getFailedRecoveries: () =>
        recoveryApi.get('/failed'),

    getLatestLog: (recoveryToken) =>
        recoveryApi.get(`/latest/${recoveryToken}`),

    healthCheck: () =>
        recoveryApi.get('/health'),
};