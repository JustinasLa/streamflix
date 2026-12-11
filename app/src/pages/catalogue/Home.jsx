
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Home() {
    const {
        email,
        role,
        isContentManager,
        logout
    } = useAuth();

    return (
        <main style={{ padding: '40px' }}>

            <h1>StreamFlix</h1>

            <p style={{ marginTop: '20px' }}>
                Welcome, {email}
            </p>

            <p style={{ marginTop: '10px' }}>
                Role: {role}
            </p>

            {isContentManager && (
                <div style={{ marginTop: '25px' }}>
                    <Link to="/admin">
                        Content Manager Dashboard
                    </Link>
                </div>
            )}

            <button
                onClick={logout}
                className="auth-submit"
                style={{
                    width: '150px',
                    marginTop: '20px'
                }}
            >
                Sign Out
            </button>

        </main>
    );
}
