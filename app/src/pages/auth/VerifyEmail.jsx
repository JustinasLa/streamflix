
import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { CheckCircle, Mail } from 'lucide-react';

import authService from '../../services/authService';
import '../../styles/auth.css';

export default function VerifyEmail() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get('token');

    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);
    const [error, setError] = useState('');

    async function handleVerification() {
        setError('');
        setLoading(true);

        try {
            await authService.verifyEmail(token);
            setSuccess(true);
        } catch (err) {
            if (err.response?.status === 400) {
                setError(
                    'This verification link is invalid, expired or already used.'
                );
            } else {
                setError(
                    'Verification failed. Please try again.'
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

                    {success ? (
                        <div className="auth-success">

                            <CheckCircle size={56} />

                            <h1>Email Verified</h1>

                            <p>
                                Your email address has been
                                successfully verified.
                                Your account is now ready to use.
                            </p>

                            <Link
                                to="/login"
                                className="auth-submit"
                            >
                                Sign In
                            </Link>

                        </div>
                    ) : (
                        <>
                            <div className="auth-page-icon">
                                <Mail size={50} />
                            </div>

                            <h1>Verify Email</h1>

                            <p className="auth-description">
                                Confirm your email address to activate
                                your StreamFlix account.
                            </p>

                            {!token && (
                                <div className="auth-error" role="alert">
                                    The verification token is missing.
                                </div>
                            )}

                            {error && (
                                <div className="auth-error" role="alert">
                                    {error}
                                </div>
                            )}

                            <button
                                type="button"
                                className="auth-submit"
                                onClick={handleVerification}
                                disabled={loading || !token}
                            >
                                {loading
                                    ? 'Verifying...'
                                    : 'Verify Email'}
                            </button>

                            <Link
                                to="/resend-verification"
                                className="auth-forgot"
                            >
                                Request a new verification link
                            </Link>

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
