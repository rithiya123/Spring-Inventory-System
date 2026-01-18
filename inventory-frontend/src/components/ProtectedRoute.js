import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const ProtectedRoute = ({ children, requiredRoles = [] }) => {
    const { user, loading } = useAuth();

    if (loading) {
        return <div>Loading...</div>;
    }

    if (!user) {
        return <Navigate to="/login" />;
    }

    if (requiredRoles.length > 0) {
        const hasRequiredRole = user.roles?.some(role => requiredRoles.includes(role));
        if (!hasRequiredRole) {
            return <Navigate to="/unauthorized" />;
        }
    }

    return children;
};

export default ProtectedRoute;