
import React from "react";
import { useAuth } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";
import "./LogoutButton.css";

const LogoutButton = () => {

    const { logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = async () => {
        try {
            await logout();
        } finally {
            navigate("/login", { replace: true });
        }
    };

    return (
        <button
            className="logout-btn"
            onClick={handleLogout}
        >
            Logout
        </button>
    );
};

export default LogoutButton;
