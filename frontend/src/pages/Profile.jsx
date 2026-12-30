
import React from "react";
import Navbar from "../components/Navbar";
import LogoutButton from "../components/LogoutButton";
import { useAuth } from "../context/AuthContext";

function Profile() {

    const { user, loading } = useAuth();

    if (loading) {
        return (
            <div className="app">
                <Navbar />
                <main className="main-content profile-page">
                    <p>Loading profile...</p>
                </main>
            </div>
        );
    }

    if (!user) {
        return (
            <div className="app">
                <Navbar />
                <main className="main-content profile-page">
                    <p>Unable to load profile. Please log in again.</p>
                </main>
            </div>
        );
    }

    const initials = user.name
        ? user.name
            .split(" ")
            .map(part => part.charAt(0))
            .join("")
            .substring(0, 2)
            .toUpperCase()
        : "U";

    return (
        <div className="app">

            <Navbar />

            <main className="main-content profile-page">

                <div className="profile-header">

                    <div>
                        <h1>My Profile 👤</h1>
                        <p>View your personal and account information.</p>
                    </div>

                    <LogoutButton />

                </div>

                <div className="profile-cover">

                    <div className="profile-user">

                        <div className="profile-avatar">
                            {initials}
                        </div>

                        <div className="profile-user-info">
                            <h2>{user.name}</h2>
                            <p>{user.role}</p>
                        </div>

                    </div>

                </div>

                <div className="profile-content">

                    <section className="profile-card">

                        <h2>Personal Information</h2>

                        <div className="profile-form-grid">

                            <div className="profile-field">
                                <label>Full Name</label>
                                <input
                                    value={user.name || ""}
                                    disabled
                                />
                            </div>

                            <div className="profile-field">
                                <label>Email Address</label>
                                <input
                                    type="email"
                                    value={user.email || ""}
                                    disabled
                                />
                            </div>

                            <div className="profile-field">
                                <label>User ID</label>
                                <input
                                    value={user.userId || user.id || ""}
                                    disabled
                                />
                            </div>

                            <div className="profile-field">
                                <label>Role</label>
                                <input
                                    value={user.role || ""}
                                    disabled
                                />
                            </div>

                        </div>

                    </section>

                    <section className="profile-card account-card">

                        <h2>Account Information</h2>

                        <div className="account-info-row">
                            <span>Account ID</span>
                            <strong>{user.userId || user.id}</strong>
                        </div>

                        <div className="account-info-row">
                            <span>Account Role</span>
                            <strong>{user.role}</strong>
                        </div>

                        <button
                            type="button"
                            className="change-password-btn"
                            onClick={() =>
                                alert("Change password feature will be implemented later.")
                            }
                        >
                            🔒 Change Password
                        </button>

                    </section>

                </div>

            </main>

        </div>
    );
}

export default Profile;
