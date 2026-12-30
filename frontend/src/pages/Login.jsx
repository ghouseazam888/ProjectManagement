
import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function Login() {

    const navigate = useNavigate();
    const { login } = useAuth();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function handleLogin(event) {

        event.preventDefault();

        setError("");
        setLoading(true);

        try {

            // Authenticate user and update AuthContext
            const user = await login({
                email,
                password
            });

            console.log("Login successful:", user);
            console.log("User role:", user.role);

            // Redirect to Dashboard
            navigate("/", { replace: true });

        } catch (error) {

            console.error("Login error:", error);

            setError(
                error.response?.data?.message ||
                error.response?.data ||
                error.message ||
                "Login failed. Please check your email and password."
            );

        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">

            <div className="auth-visual">

                <img
                    src="https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=1200"
                    alt="Team working together"
                />

                <div className="visual-overlay">
                    <h1>Work smarter. Achieve more.</h1>
                    <p>
                        Manage projects, collaborate with your team
                        and track progress.
                    </p>
                </div>

            </div>

            <div className="auth-form-section">

                <div className="auth-card">

                    <h2>Welcome Back 👋</h2>

                    <p>Login to your Project Management account.</p>

                    <form onSubmit={handleLogin}>

                        <div className="form-group">

                            <label>Email Address</label>

                            <input
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(event) =>
                                    setEmail(event.target.value)
                                }
                                required
                            />

                        </div>

                        <div className="form-group">

                            <label>Password</label>

                            <input
                                type="password"
                                placeholder="Enter your password"
                                value={password}
                                onChange={(event) =>
                                    setPassword(event.target.value)
                                }
                                required
                            />

                        </div>

                        {error && (
                            <p style={{
                                color: "red",
                                marginBottom: "15px"
                            }}>
                                {String(error)}
                            </p>
                        )}

                        <button
                            type="submit"
                            className="auth-button"
                            disabled={loading}
                        >
                            {loading ? "Logging in..." : "Login"}
                        </button>

                    </form>

                    <div className="auth-footer">

                        Don't have an account?{" "}

                        <Link to="/register">
                            Create Account
                        </Link>

                    </div>

                </div>

            </div>

        </div>
    );
}

export default Login;
