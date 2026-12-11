
import api from './api';

const authService = {
    async login(email, password) {
        const response = await api.post('/auth/login', {
            email,
            password,
        });

        return response.data;
    },

    async register(email, password) {
        const response = await api.post('/auth/register', {
            email,
            password,
        });

        return response.data;
    },

    async verifyEmail(token) {
        const response = await api.post('/auth/verify-email', {
            token,
        });

        return response.data;
    },

    async resendVerification(email) {
        const response = await api.post('/auth/verification-link', {
            email,
        });

        return response.data;
    },

    async forgotPassword(email) {
        const response = await api.post(
            '/auth/password-reset-request',
            { email }
        );

        return response.data;
    },

    async resetPassword(token, newPassword) {
        const response = await api.post('/auth/password-reset', {
            token,
            newPassword,
        });

        return response.data;
    },
};

export default authService;
