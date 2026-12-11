
import axios from 'axios';
import { isTokenExpired } from '../utils/jwt';

const api = axios.create({
    baseURL: '/v1',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
    },
});

api.interceptors.request.use((config) => {
    const token = sessionStorage.getItem('streamflix_token');

    if (token) {
        if (isTokenExpired(token)) {
            window.dispatchEvent(
                new Event('streamflix:unauthorized')
            );
        } else {
            config.headers.Authorization = `Bearer ${token}`;
        }
    }

    return config;
});

api.interceptors.response.use(
    (response) => response,

    (error) => {
        const status = error.response?.status;
        const url = error.config?.url ?? '';

        if (
            status === 401 &&
            !url.startsWith('/auth/')
        ) {
            window.dispatchEvent(
                new Event('streamflix:unauthorized')
            );
        }

        return Promise.reject(error);
    }
);

export default api;
