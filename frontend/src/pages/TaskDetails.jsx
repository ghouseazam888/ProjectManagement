
import React from "react";
import { useLocation, useNavigate } from "react-router-dom";
import Navbar from "../components/Navbar";

import "./TaskDetails.css";

function TaskDetails() {

    const location = useLocation();
    const navigate = useNavigate();

    const task = location.state?.task;

    const formatDate = (date) => {
        if (!date) return "Not specified";

        return new Date(date).toLocaleDateString();
    };

    if (!task) {
        return (
            <div className="app">
                <Navbar />

                <main className="main-content">
                    <div className="task-details-empty">
                        <h2>Task details not available</h2>

                        <p>Please open a task from the Tasks page.</p>

                        <button onClick={() => navigate("/tasks")}>
                            Back to Tasks
                        </button>
                    </div>
                </main>
            </div>
        );
    }

    return (

        <div className="app">

            <Navbar />

            <main className="main-content">

                {/* BACK BUTTON */}

                <button
                    className="task-back-btn"
                    onClick={() => navigate("/tasks")}
                >
                    ← Back to Tasks
                </button>

                {/* TASK DETAILS */}

                <section className="task-details-container">

                    <div className="task-details-header">

                        <div>
                            <span className="task-id">
                                TASK-{task.id}
                            </span>

                            <h1>{task.title}</h1>

                            <p>
                                {task.description ||
                                    "No description available."}
                            </p>
                        </div>

                    </div>

                    {/* STATUS AND PRIORITY */}

                    <div className="task-details-badges">

                        <span className={`task-detail-status ${task.status?.toLowerCase()}`}>
                            Status: {task.status}
                        </span>

                        <span className={`task-detail-priority ${task.priority?.toLowerCase()}`}>
                            Priority: {task.priority}
                        </span>

                    </div>

                    <hr />

                    {/* TASK INFORMATION */}

                    <div className="task-information">

                        <h3>Task Information</h3>

                        <div className="task-information-grid">

                            <div className="task-information-item">
                                <label>Task ID</label>
                                <p>{task.id}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Project ID</label>
                                <p>{task.projectId ?? "Not available"}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Assigned User ID</label>
                                <p>{task.assignedToUserId ?? "Unassigned"}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Created By</label>
                                <p>{task.createdBy ?? "Not available"}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Due Date</label>
                                <p>{formatDate(task.dueDate)}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Created At</label>
                                <p>{formatDate(task.createdAt)}</p>
                            </div>

                            <div className="task-information-item">
                                <label>Last Updated</label>
                                <p>{formatDate(task.updatedAt)}</p>
                            </div>

                        </div>

                    </div>

                </section>

            </main>

        </div>
    );
}

export default TaskDetails;
