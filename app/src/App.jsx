import ResendVerification from './pages/auth/ResendVerification';
import { Routes, Route, Navigate } from 'react-router-dom';
import AdminRoute from './components/AdminRoute';
import Dashboard from './pages/admin/Dashboard';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import ForgotPassword from './pages/auth/ForgotPassword';
import ResetPassword from './pages/auth/ResetPassword';
import VerifyEmail from './pages/auth/VerifyEmail';
import Home from './pages/catalogue/Home';
import AdminLayout from './layouts/AdminLayout';
import ManageTitles from './pages/admin/ManageTitles';
import ManageSeries from './pages/admin/ManageSeries';
import ManageTitleSettings from './pages/admin/ManageTitleSettings';

import ProtectedRoute from './components/ProtectedRoute';
import GuestRoute from './components/GuestRoute';

export default function App() {
    return (
        <Routes>

            <Route
                path="/resend-verification"
                element={<ResendVerification />}
            />
            
            <Route
                path="/"
                element={
                    <ProtectedRoute>
                        <Home />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/login"
                element={
                    <GuestRoute>
                        <Login />
                    </GuestRoute>
                }
            />

            <Route
                path="/register"
                element={
                    <GuestRoute>
                        <Register />
                    </GuestRoute>
                }
            />

            <Route
                path="/forgot-password"
                element={<ForgotPassword />}
            />

            <Route
                path="/reset-password"
                element={<ResetPassword />}
            />

            <Route
                path="/verify-email"
                element={<VerifyEmail />}
            />
            
            <Route
                path="/admin"
                element={
                    <AdminRoute>
                        <AdminLayout />
                    </AdminRoute>
                }
            >
                <Route
                    index
                    element={<Dashboard />}
                />

                <Route
                    path="titles"
                    element={<ManageTitles />}
                />

                <Route
                    path="titles/:titleId/series"
                    element={<ManageSeries />}
                />

                <Route
                    path="titles/:titleId/settings"
                    element={<ManageTitleSettings />}
                />

            </Route>




            <Route
                path="*"
                element={<Navigate to="/" replace />}
            />

        </Routes>
    );
}
