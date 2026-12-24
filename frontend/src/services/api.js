
// ==========================================
// Axios Base Configuration
// Intelligent Financial Planning System
// Production Deployment Configuration
// ==========================================

import axios from 'axios';

// ==========================================
// BASE URLs - DEPLOYED SERVICES
// ==========================================

const SPRING_BOOT_URL =
    'https://finance-backend-98y5.onrender.com';

const FLASK_ML_URL =
    'https://finance-ml-service-ukjl.onrender.com';

// ==========================================
// SPRING BOOT API INSTANCE
// ==========================================

const api = axios.create({
    baseURL: SPRING_BOOT_URL,
    headers: {
        'Content-Type': 'application/json',
    },
    timeout: 10000,
});

// ==========================================
// FLASK ML API INSTANCE
// ==========================================

export const mlApi = axios.create({
    baseURL: FLASK_ML_URL,
    headers: {
        'Content-Type': 'application/json',
    },
    timeout: 15000,
});

// ==========================================
// REQUEST INTERCEPTOR
// Attach JWT token to every request
// ==========================================

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');

        if (token) {
            config.headers.Authorization =
                `Bearer ${token}`;
        }

        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// ==========================================
// RESPONSE INTERCEPTOR
// Handle token expiry and errors globally
// ==========================================

api.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        const url = error.config?.url || '';
        const status = error.response?.status;

        // Handle unauthorized requests
        if (status === 401) {
            const isAngelOneRoute =
                url.includes('/api/angelone/');

            if (!isAngelOneRoute) {
                localStorage.removeItem('token');
                localStorage.removeItem('user');

                window.location.href = '/login';
            }
        }

        // Server error
        if (status === 500) {
            console.error(
                'Server error:',
                error.response.data
            );
        }

        // Network error
        if (!error.response) {
            console.error(
                'Network error — check deployed backend availability.'
            );
        }

        return Promise.reject(error);
    }
);

// ==========================================
// AUTH HELPERS
// ==========================================

export const setAuthToken = (token) => {
    if (token) {
        localStorage.setItem('token', token);

        api.defaults.headers.common[
            'Authorization'
        ] = `Bearer ${token}`;
    }
};

export const removeAuthToken = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    delete api.defaults.headers.common[
        'Authorization'
    ];
};

export const getStoredUser = () => {
    try {
        const user = localStorage.getItem('user');

        return user ? JSON.parse(user) : null;
    } catch {
        return null;
    }
};

export const setStoredUser = (user) => {
    localStorage.setItem(
        'user',
        JSON.stringify(user)
    );
};

export const isAuthenticated = () => {
    return !!localStorage.getItem('token');
};

// ==========================================
// EXPORT API INSTANCE
// ==========================================

export default api;
