
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { MailCheck } from 'lucide-react';

import authService from '../../services/authService';
import '../../styles/auth.css';

export default function ForgotPassword() {
    const [email, setEmail] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);

    async function handleSubmit(event) {
        event.preventDefault();

        setError('');
        setLoading(true);

        try {
            await authService.forgotPassword(email.trim());
            setSuccess(true);
        } catch (err) {
            if (err.response?.status === 400) {
                setError('Please enter a valid email address.');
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

                            <MailCheck size={56} />

                            <h1>Check your email</h1>

                            <p>
                                If an account exists with this email
                                address, you will receive instructions
                                to reset your password.
                            </p>

                            <strong>{email.trim()}</strong>

                            <Link
                                to="/login"
                                className="auth-submit"
                            >
                                Back to Sign In
                            </Link>

                        </div>
                    ) : (
                        <>
                            <h1>Forgot Password</h1>

                            <p className="auth-description">
                                Enter your email address and we'll
                                send you instructions to reset
                                your password.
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

                                <button
                                    type="submit"
                                    className="auth-submit"
                                    disabled={loading}
                                >
                                    {loading
                                        ? 'Sending...'
                                        : 'Send Reset Link'}
                                </button>
                            </form>

                            <Link
                                to="/login"
                                className="auth-forgot"
                            >
                                Back to Sign In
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
