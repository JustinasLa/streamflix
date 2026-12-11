
import {
    createContext,
    useContext,
    useState,
    useEffect,
    useCallback,
} from 'react';

import authService from '../services/authService';

import {
    decodeToken,
    isTokenExpired,
} from '../utils/jwt';

const AuthContext = createContext(null);

function getInitialToken() {
    const token = sessionStorage.getItem('streamflix_token');

    if (!token || isTokenExpired(token)) {
        sessionStorage.removeItem('streamflix_token');
        sessionStorage.removeItem('streamflix_email');

        return null;
    }

    return token;
}

export function AuthProvider({ children }) {
    const [token, setToken] = useState(getInitialToken);

    const [email, setEmail] = useState(
        () => sessionStorage.getItem('streamflix_email')
    );

    const payload = decodeToken(token);

    const role = payload?.role ?? null;
    const userId = payload?.sub ?? null;

    const isAuthenticated =
        Boolean(token) && !isTokenExpired(token);

    const isContentManager =
        isAuthenticated && role === 'CONTENT_MANAGER';

    const logout = useCallback(() => {
        sessionStorage.removeItem('streamflix_token');
        sessionStorage.removeItem('streamflix_email');

        setToken(null);
        setEmail(null);
    }, []);

    async function login(email, password) {
        const data = await authService.login(email, password);

        if (isTokenExpired(data.token)) {
            throw new Error('Invalid or expired token.');
        }

        sessionStorage.setItem('streamflix_token', data.token);
        sessionStorage.setItem('streamflix_email', email);

        setToken(data.token);
        setEmail(email);

        return data;
    }

    useEffect(() => {
        if (!token) {
            return;
        }

        if (isTokenExpired(token)) {
            logout();
            return;
        }

        const expirationTime =
            decodeToken(token).exp * 1000;

        const remainingTime =
            expirationTime - Date.now();

        const timeout = setTimeout(
            logout,
            Math.max(0, remainingTime)
        );

        return () => clearTimeout(timeout);

    }, [token, logout]);

    useEffect(() => {
        window.addEventListener(
            'streamflix:unauthorized',
            logout
        );

        return () => {
            window.removeEventListener(
                'streamflix:unauthorized',
                logout
            );
        };
    }, [logout]);

    return (
        <AuthContext.Provider
            value={{
                token,
                email,
                role,
                userId,
                isAuthenticated,
                isContentManager,
                login,
                logout,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    return useContext(AuthContext);
}
