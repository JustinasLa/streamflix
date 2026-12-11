
export function decodeToken(token) {
    if (!token) {
        return null;
    }

    try {
        const payload = token.split('.')[1]
            .replace(/-/g, '+')
            .replace(/_/g, '/');

        return JSON.parse(atob(payload));
    } catch {
        return null;
    }
}

export function isTokenExpired(token) {
    const payload = decodeToken(token);

    if (!payload || !Number.isFinite(payload.exp)) {
        return true;
    }

    return Date.now() >= payload.exp * 1000;
}

export function getUserRole(token) {
    return decodeToken(token)?.role ?? null;
}

export function getUserId(token) {
    return decodeToken(token)?.sub ?? null;
}
