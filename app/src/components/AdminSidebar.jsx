
import { Link, NavLink } from 'react-router-dom';

import {
    LayoutDashboard,
    Film,
    ArrowLeft,
    LogOut,
} from 'lucide-react';

import { useAuth } from '../context/AuthContext';

export default function AdminSidebar() {
    const { email, logout } = useAuth();

    return (
        <aside className="admin-sidebar">

            <Link to="/admin" className="admin-logo">
                STREAMFLIX
            </Link>

            <span className="admin-sidebar-caption">
                CONTENT MANAGEMENT
            </span>

            <nav className="admin-navigation">

                <NavLink
                    to="/admin"
                    end
                    className="admin-nav-link"
                >
                    <LayoutDashboard size={20} />
                    Dashboard
                </NavLink>

                <NavLink
                    to="/admin/titles"
                    className="admin-nav-link"
                >
                    <Film size={20} />
                    Manage Titles
                </NavLink>

            </nav>

            <div className="admin-sidebar-bottom">

                <div className="admin-user">
                    <span>Content Manager</span>
                    <p>{email}</p>
                </div>

                <Link
                    to="/"
                    className="admin-nav-link"
                >
                    <ArrowLeft size={20} />
                    Back to StreamFlix
                </Link>

                <button
                    className="admin-nav-link"
                    onClick={logout}
                >
                    <LogOut size={20} />
                    Sign Out
                </button>

            </div>

        </aside>
    );
}
