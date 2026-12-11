
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Dashboard() {
    const { email, role, logout } = useAuth();

    return (
        <main style={{ padding: '40px' }}>

            <h1>Content Manager Dashboard</h1>

            <p style={{ marginTop: '20px' }}>
                Welcome, {email}
            </p>

            <p style={{ marginTop: '10px' }}>
                Role: {role}
            </p>

            <div style={{
                display: 'flex',
                gap: '20px',
                alignItems: 'center',
                marginTop: '30px'
            }}>

                <Link to="/">
                    Back to StreamFlix
                </Link>

                <button
                    className="auth-submit"
                    style={{ width: '150px', margin: 0 }}
                    onClick={logout}
                >
                    Sign Out
                </button>

            </div>

        </main>
    );
}
