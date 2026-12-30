
import React from "react";
import {
    BrowserRouter,
    Routes,
    Route,
    Navigate
} from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Projects from "./pages/Projects";
import ProjectDetails from "./pages/ProjectDetails";
import Tasks from "./pages/Tasks";
import Notifications from "./pages/Notifications";
import Team from "./pages/Team";
import Profile from "./pages/Profile";
import TaskDetails from "./pages/TaskDetails";

import { AuthProvider } from "./context/AuthContext";
import ProtectedRoute from "./components/ProtectedRoute";

import "./App.css";

function App() {

    return (
        <AuthProvider>
            <BrowserRouter>

                <Routes>

                    {/* PUBLIC ROUTES */}

                    <Route path="/login" element={<Login />} />
                    <Route path="/register" element={<Register />} />

                    {/* DASHBOARD */}

                    <Route
                        path="/"
                        element={
                            <ProtectedRoute>
                                <Dashboard />
                            </ProtectedRoute>
                        }
                    />

                    {/* PROJECTS */}

                    <Route
                        path="/projects"
                        element={
                            <ProtectedRoute>
                                <Projects />
                            </ProtectedRoute>
                        }
                    />

                    {/* PROJECT DETAILS */}

                    <Route
                        path="/projects/:projectId"
                        element={
                            <ProtectedRoute>
                                <ProjectDetails />
                            </ProtectedRoute>
                        }
                    />

                    {/* PROJECT TEAM */}

                    <Route
                        path="/projects/:projectId/team"
                        element={
                            <ProtectedRoute>
                                <Team />
                            </ProtectedRoute>
                        }
                    />

                    {/* TASK DETAILS */}

                    <Route
                        path="/task-details"
                        element={
                            <ProtectedRoute>
                                <TaskDetails />
                            </ProtectedRoute>
                        }
                    />

                    {/* TASKS */}

                    <Route
                        path="/tasks"
                        element={
                            <ProtectedRoute>
                                <Tasks />
                            </ProtectedRoute>
                        }
                    />

                    {/* NOTIFICATIONS */}

                    <Route
                        path="/notifications"
                        element={
                            <ProtectedRoute>
                                <Notifications />
                            </ProtectedRoute>
                        }
                    />

                    {/* PROFILE */}

                    <Route
                        path="/profile"
                        element={
                            <ProtectedRoute>
                                <Profile />
                            </ProtectedRoute>
                        }
                    />

                    {/* INVALID ROUTES */}

                    <Route
                        path="*"
                        element={<Navigate to="/" replace />}
                    />

                </Routes>

            </BrowserRouter>
        </AuthProvider>
    );
}

export default App;
