
import React from "react";
import { Link } from "react-router-dom";

function Navbar() {

    return (
        <nav className="navbar">

            <Link to="/" className="logo">
                ✦ ProjectHub
            </Link>

            <div className="nav-links">

                <Link to="/">Dashboard</Link>

                <Link to="/projects">Projects</Link>

                <Link to="/tasks">Tasks</Link>

                <Link to="/notifications">Notifications</Link>

                <Link to="/login">Login</Link>

                <Link to="/profile">My Profile</Link>

            </div>

        </nav>
    );
}

export default Navbar;
