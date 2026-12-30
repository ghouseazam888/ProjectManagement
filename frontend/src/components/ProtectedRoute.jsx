
import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const ProtectedRoute = ({ children }) => {

    const { isAuthenticated, loading } = useAuth();

    // Wait until backend authentication check completes
    if (loading) {
        return <h3>Checking authentication...</h3>;
    }

    // If user is not logged in, redirect to login
    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    // If authenticated, display the requested page
    return children;
};

export default ProtectedRoute;
