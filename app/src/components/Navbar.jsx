
import { useState } from 'react';
import { Link } from 'react-router-dom';

import {
    Search,
    User,
    ChevronDown,
    LogOut,
    Shield,
} from 'lucide-react';

import { useAuth } from '../context/AuthContext';

export default function Navbar({
    search,
    setSearch,
    category,
    setCategory,
}) {
    const { email, isContentManager, logout } = useAuth();

    const [menuOpen, setMenuOpen] = useState(false);

    return (
        <header className="navbar">

            <Link to="/" className="navbar-logo">
                STREAMFLIX
            </Link>

            <nav className="navbar-links">

                <button
                    className={category === 'ALL' ? 'active' : ''}
                    onClick={() => setCategory('ALL')}
                >
                    Home
                </button>

                <button
                    className={category === 'SERIES' ? 'active' : ''}
                    onClick={() => setCategory('SERIES')}
                >
                    TV Shows
                </button>

                <button
                    className={category === 'FILM' ? 'active' : ''}
                    onClick={() => setCategory('FILM')}
                >
                    Movies
                </button>

            </nav>

            <div className="navbar-actions">

                <div className="navbar-search">

                    <Search size={20} />

                    <input
                        type="search"
                        placeholder="Search titles..."
                        aria-label="Search titles"
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />

                </div>

                <div className="navbar-profile">

                    <button
                        className="profile-button"
                        onClick={() => setMenuOpen(!menuOpen)}
                        aria-label="Account menu"
                        aria-expanded={menuOpen}
                    >
                        <div className="profile-avatar">
                            <User size={22} />
                        </div>

                        <ChevronDown size={16} />
                    </button>

                    {menuOpen && (
                        <div className="profile-dropdown">

                            <p className="profile-email">
                                {email}
                            </p>

                            {isContentManager && (
                                <Link
                                    to="/admin"
                                    className="profile-menu-item"
                                >
                                    <Shield size={18} />
                                    Content Manager
                                </Link>
                            )}

                            <button
                                className="profile-menu-item"
                                onClick={logout}
                            >
                                <LogOut size={18} />
                                Sign Out
                            </button>

                        </div>
                    )}

                </div>

            </div>

        </header>
    );
}
