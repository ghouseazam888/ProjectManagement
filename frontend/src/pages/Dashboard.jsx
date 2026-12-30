
import React, { useEffect, useState } from "react";

import Navbar from "../components/Navbar";
import LogoutButton from "../components/LogoutButton";

import { useAuth } from "../context/AuthContext";

import projectService from "../services/projectService";
import taskService from "../services/taskService";

import "./Dashboard.css";

function Dashboard() {

    const { user } = useAuth();

    const [projects, setProjects] = useState([]);
    const [tasks, setTasks] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {

        const fetchDashboardData = async () => {

            try {

                setLoading(true);
                setError("");

                const [projectData, taskData] = await Promise.all([
                    projectService.getAllProjects(),
                    taskService.getMyTasks()
                ]);

                setProjects(Array.isArray(projectData) ? projectData : []);
                setTasks(Array.isArray(taskData) ? taskData : []);

            } catch (error) {

                console.error("Dashboard loading error:", error);
                setError("Unable to load dashboard data.");

            } finally {

                setLoading(false);

            }
        };

        fetchDashboardData();

    }, []);

    const totalProjects = projects.length;

    const totalTasks = tasks.length;

    const completedTasks = tasks.filter(
        task => task.status === "DONE"
    ).length;

    const pendingTasks = totalTasks - completedTasks;

    return (

        <div className="app">

            <Navbar />

            <main className="main-content dashboard-page">

                <section className="welcome-section">

                    <div>
                        <h1>
                            Hello, {user?.name || "Welcome Back"}! 👋
                        </h1>

                        <p>
                            Manage your projects, organize tasks
                            and collaborate with your team.
                        </p>
                    </div>

                    <LogoutButton />

                </section>

                {loading ? (

                    <div className="dashboard-message">
                        Loading dashboard...
                    </div>

                ) : error ? (

                    <div className="dashboard-error">
                        {error}
                    </div>

                ) : (

                    <>

                        <section className="dashboard-cards">

                            <div className="dashboard-card">
                                <h3>📁 My Projects</h3>
                                <h2>{totalProjects}</h2>
                                <p>Projects available to you</p>
                            </div>

                            <div className="dashboard-card">
                                <h3>📋 My Tasks</h3>
                                <h2>{totalTasks}</h2>
                                <p>Tasks assigned to you</p>
                            </div>

                            <div className="dashboard-card">
                                <h3>✅ Completed Tasks</h3>
                                <h2>{completedTasks}</h2>
                                <p>Tasks marked as done</p>
                            </div>

                            <div className="dashboard-card">
                                <h3>⏳ Pending Tasks</h3>
                                <h2>{pendingTasks}</h2>
                                <p>Tasks not yet completed</p>
                            </div>

                        </section>

                    </>

                )}

            </main>

        </div>

    );
}

export default Dashboard;
