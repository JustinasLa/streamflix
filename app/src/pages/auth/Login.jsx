import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff } from 'lucide-react';

import { getUserRole } from '../../utils/jwt';
import { useAuth } from '../../context/AuthContext';
import '../../styles/auth.css';

export default function Login() {
    const navigate = useNavigate();
    const { login } = useAuth();

    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    async function handleSubmit(event) {
        event.preventDefault();

        setError('');
        setLoading(true);

        try {
            const data = await login(email.trim(), password);

            const role = getUserRole(data.token);

            if (role === 'CONTENT_MANAGER') {
                navigate('/admin', { replace: true });
            } else {
                navigate('/', { replace: true });
            }
        } catch (err) {
            const status = err.response?.status;

            switch (status) {
                case 400:
                    setError('Please enter valid credentials.');
                    break;

                case 401:
                    setError('Incorrect email or password.');
                    break;

                case 403:
                    setError(
                        'Your account is disabled or your email is not verified.'
                    );
                    break;

                case 423:
                    setError(
                        'Your account is temporarily locked. Please try again later.'
                    );
                    break;

                default:
                    setError(
                        'Something went wrong. Please try again later.'
                    );
            }
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">

            <header className="auth-header">
                <Link to="/" className="auth-logo">
                    STREAMFLIX
                </Link>
            </header>

            <main className="auth-main">

                <div className="auth-card">

                    <h1>Sign In</h1>

                    {error && (
                        <div className="auth-error" role="alert">
                            {error}
                        </div>
                    )}

                    <form
                        className="auth-form"
                        onSubmit={handleSubmit}
                    >

                        <input
                            type="email"
                            placeholder="Email address"
                            aria-label="Email address"
                            autoComplete="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            maxLength={254}
                            required
                        />

                        <div className="password-field">

                            <input
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Password"
                                aria-label="Password"
                                autoComplete="current-password"
                                value={password}
                                onChange={(e) =>
                                    setPassword(e.target.value)
                                }
                                maxLength={72}
                                required
                            />

                            <button
                                type="button"
                                className="password-toggle"
                                aria-label={
                                    showPassword
                                        ? 'Hide password'
                                        : 'Show password'
                                }
                                onClick={() =>
                                    setShowPassword(!showPassword)
                                }
                            >
                                {showPassword
                                    ? <EyeOff size={20} />
                                    : <Eye size={20} />
                                }
                            </button>

                        </div>

                        <button
                            type="submit"
                            className="auth-submit"
                            disabled={loading}
                        >
                            {loading ? 'Signing in...' : 'Sign In'}
                        </button>

                    </form>

                    <Link
                        to="/forgot-password"
                        className="auth-forgot"
                    >
                        Forgot password?
                    </Link>

                    <Link
                        to="/resend-verification"
                        className="auth-forgot"
                    >
                        Resend verification email
                    </Link>

                    <p className="auth-bottom-text">
                        New to StreamFlix?{' '}
                        <Link to="/register">
                            Sign up now.
                        </Link>
                    </p>

                </div>

            </main>

            <footer className="auth-footer">
                © 2026 StreamFlix
            </footer>

        </div>
    );
}
