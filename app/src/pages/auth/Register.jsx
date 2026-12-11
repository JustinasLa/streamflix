
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, EyeOff, MailCheck } from 'lucide-react';

import authService from '../../services/authService';
import '../../styles/auth.css';

export default function Register() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [registered, setRegistered] = useState(false);

    async function handleSubmit(event) {
        event.preventDefault();
        setError('');

        if (password.length < 8) {
            setError(
                'Password must contain at least 8 characters.'
            );
            return;
        }

        if (password !== confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        setLoading(true);

        try {
            await authService.register(
                email.trim(),
                password
            );

            setRegistered(true);

        } catch (err) {
            const status = err.response?.status;

            switch (status) {
                case 400:
                    setError(
                        'Please enter a valid email and password.'
                    );
                    break;

                case 409:
                    setError(
                        'This email address is already registered.'
                    );
                    break;

                default:
                    setError(
                        'Registration failed. Please try again later.'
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

                    {registered ? (

                        <div className="auth-success">

                            <MailCheck size={56} />

                            <h1>Check your email</h1>

                            <p>
                                Your account has been created.
                                A verification email has been
                                requested for:
                            </p>

                            <strong>{email.trim()}</strong>

                            <p>
                                Verify your email address
                                before signing in.
                            </p>
                            
                            <Link
                                to="/resend-verification"
                                className="auth-forgot"
                            >
                                Didn't receive an email?
                            </Link>

                            <Link
                                to="/login"
                                className="auth-submit"
                            >
                                Back to Sign In
                            </Link>

                        </div>

                    ) : (

                        <>

                            <h1>Sign Up</h1>

                            <p className="auth-description">
                                Create your account and start watching.
                            </p>

                            {error && (
                                <div
                                    className="auth-error"
                                    role="alert"
                                >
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
                                    onChange={(e) =>
                                        setEmail(e.target.value)
                                    }
                                    maxLength={254}
                                    required
                                />

                                <div className="password-field">

                                    <input
                                        type={
                                            showPassword
                                                ? 'text'
                                                : 'password'
                                        }
                                        placeholder="Password"
                                        aria-label="Password"
                                        autoComplete="new-password"
                                        value={password}
                                        onChange={(e) =>
                                            setPassword(e.target.value)
                                        }
                                        minLength={8}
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

                                <p className="auth-hint">
                                    Use at least 8 characters.
                                </p>

                                <div className="password-field">

                                    <input
                                        type={
                                            showConfirmPassword
                                                ? 'text'
                                                : 'password'
                                        }
                                        placeholder="Confirm password"
                                        aria-label="Confirm password"
                                        autoComplete="new-password"
                                        value={confirmPassword}
                                        onChange={(e) =>
                                            setConfirmPassword(
                                                e.target.value
                                            )
                                        }
                                        minLength={8}
                                        maxLength={72}
                                        required
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle"
                                        aria-label={
                                            showConfirmPassword
                                                ? 'Hide confirmation'
                                                : 'Show confirmation'
                                        }
                                        onClick={() =>
                                            setShowConfirmPassword(
                                                !showConfirmPassword
                                            )
                                        }
                                    >
                                        {showConfirmPassword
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
                                    {loading
                                        ? 'Creating account...'
                                        : 'Create Account'
                                    }
                                </button>

                            </form>

                            <p className="auth-bottom-text">
                                Already have an account?{' '}
                                <Link to="/login">
                                    Sign in.
                                </Link>
                            </p>

                        </>

                    )}

                </div>

            </main>

            <footer className="auth-footer">
                © 2026 StreamFlix
            </footer>

        </div>
    );
}
