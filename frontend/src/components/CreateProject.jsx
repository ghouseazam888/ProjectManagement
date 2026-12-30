
import React, { useState } from "react";
import projectService from "../services/projectService";
import "./CreateProject.css";
function CreateProject({ onProjectCreated, onClose }) {

    const [name, setName] = useState("");
    const [description, setDescription] = useState("");
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleSubmit = async (event) => {

        event.preventDefault();

        setError("");
        setLoading(true);

        try {

            const projectData = {
                name,
                description,
                startDate,
                endDate
            };

            const createdProject =
                await projectService.createProject(projectData);

            alert("Project created successfully!");

            onProjectCreated(createdProject);

            onClose();

        } catch (error) {

            console.error("Create project error:", error);

            setError(
                error.response?.data?.message ||
                error.response?.data ||
                "Unable to create project. Please try again."
            );

        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="create-project-modal">

            <div className="create-project-form">

                <h2>Create New Project</h2>

                <p>Enter the details of your new project.</p>

                <form onSubmit={handleSubmit}>

                    <div className="form-group">
                        <label>Project Name *</label>

                        <input
                            type="text"
                            placeholder="Enter project name"
                            value={name}
                            onChange={(event) =>
                                setName(event.target.value)
                            }
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Description</label>

                        <textarea
                            placeholder="Enter project description"
                            value={description}
                            onChange={(event) =>
                                setDescription(event.target.value)
                            }
                            maxLength={1000}
                            rows={4}
                        />
                    </div>

                    <div className="form-group">
                        <label>Start Date *</label>

                        <input
                            type="date"
                            value={startDate}
                            onChange={(event) =>
                                setStartDate(event.target.value)
                            }
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>End Date *</label>

                        <input
                            type="date"
                            value={endDate}
                            min={startDate || undefined}
                            onChange={(event) =>
                                setEndDate(event.target.value)
                            }
                            required
                        />
                    </div>

                    {error && (
                        <p style={{ color: "red" }}>
                            {String(error)}
                        </p>
                    )}

                    <div className="form-actions">

                        <button
                            type="button"
                            onClick={onClose}
                            disabled={loading}
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? "Creating..." : "Create Project"}
                        </button>

                    </div>

                </form>

            </div>

        </div>
    );
}

export default CreateProject;
