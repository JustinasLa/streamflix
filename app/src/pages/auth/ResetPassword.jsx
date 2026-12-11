
import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Eye, EyeOff, CheckCircle } from 'lucide-react';

import authService from '../../services/authService';
import '../../styles/auth.css';

export default function ResetPassword() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get('token');

    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);

    async function handleSubmit(event) {
        event.preventDefault();
        setError('');

        if (!token) {
            setError('The password reset link is invalid.');
            return;
        }

        if (password.length < 8) {
            setError('Password must contain at least 8 characters.');
            return;
        }

        if (password !== confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        setLoading(true);

        try {
            await authService.resetPassword(token, password);
            setSuccess(true);

        } catch (err) {
            if (err.response?.status === 400) {
                setError(
                    'The reset link is invalid or expired, or the password is invalid.'
                );
            } else {
                setError('Something went wrong. Please try again.');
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

                    {success ? (
                        <div className="auth-success">

                            <CheckCircle size={56} />

                            <h1>Password Changed</h1>

                            <p>
                                Your password has been successfully
                                changed. You can now sign in using
                                your new password.
                            </p>

                            <Link
                                to="/login"
                                className="auth-submit"
                            >
                                Sign In
                            </Link>

                        </div>
                    ) : !token ? (
                        <>
                            <h1>Invalid Reset Link</h1>

                            <div className="auth-error">
                                The password reset token is missing.
                            </div>

                            <Link
                                to="/forgot-password"
                                className="auth-forgot"
                            >
                                Request a new reset link
                            </Link>
                        </>
                    ) : (
                        <>
                            <h1>Reset Password</h1>

                            <p className="auth-description">
                                Create a new password for your account.
                            </p>

                            {error && (
                                <div className="auth-error" role="alert">
                                    {error}
                                </div>
                            )}

                            <form
                                className="auth-form"
                                onSubmit={handleSubmit}
                            >
                                <div className="password-field">

                                    <input
                                        type={showPassword
                                            ? 'text'
                                            : 'password'}
                                        placeholder="New password"
                                        aria-label="New password"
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
                                        aria-label={showPassword
                                            ? 'Hide password'
                                            : 'Show password'}
                                        onClick={() =>
                                            setShowPassword(!showPassword)
                                        }
                                    >
                                        {showPassword
                                            ? <EyeOff size={20} />
                                            : <Eye size={20} />}
                                    </button>

                                </div>

                                <p className="auth-hint">
                                    Use at least 8 characters.
                                </p>

                                <div className="password-field">

                                    <input
                                        type={showConfirmPassword
                                            ? 'text'
                                            : 'password'}
                                        placeholder="Confirm password"
                                        aria-label="Confirm password"
                                        autoComplete="new-password"
                                        value={confirmPassword}
                                        onChange={(e) =>
                                            setConfirmPassword(e.target.value)
                                        }
                                        minLength={8}
                                        maxLength={72}
                                        required
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle"
                                        aria-label={showConfirmPassword
                                            ? 'Hide confirmation'
                                            : 'Show confirmation'}
                                        onClick={() =>
                                            setShowConfirmPassword(
                                                !showConfirmPassword
                                            )
                                        }
                                    >
                                        {showConfirmPassword
                                            ? <EyeOff size={20} />
                                            : <Eye size={20} />}
                                    </button>

                                </div>

                                <button
                                    type="submit"
                                    className="auth-submit"
                                    disabled={loading}
                                >
                                    {loading
                                        ? 'Resetting password...'
                                        : 'Reset Password'}
                                </button>
                            </form>

                            <Link
                                to="/forgot-password"
                                className="auth-forgot"
                            >
                                Request a new reset link
                            </Link>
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
