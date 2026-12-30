
import React, { useState } from "react";
import projectService from "../services/projectService";
import "./EditProject.css";

function EditProject({ project, onProjectUpdated, onClose }) {

    const [name, setName] = useState(project.name || "");
    const [description, setDescription] = useState(project.description || "");
    const [startDate, setStartDate] = useState(project.startDate || "");
    const [endDate, setEndDate] = useState(project.endDate || "");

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

            const updatedProject = await projectService.updateProject(
                project.id,
                projectData
            );

            alert("Project updated successfully!");

            onProjectUpdated(updatedProject);

            onClose();

        } catch (error) {

            console.error("Update project error:", error);

            setError(
                error.response?.data?.message ||
                "Unable to update project. Please try again."
            );

        } finally {

            setLoading(false);

        }
    };

    return (

        <div className="edit-project-modal">

            <div className="edit-project-form">

                <div className="edit-project-header">
                    <h2>✏️ Edit Project</h2>
                    <p>Update your project information.</p>
                </div>

                <form onSubmit={handleSubmit}>

                    <div className="form-group">
                        <label>Project Name *</label>

                        <input
                            type="text"
                            value={name}
                            onChange={(event) => setName(event.target.value)}
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>Description</label>

                        <textarea
                            value={description}
                            onChange={(event) => setDescription(event.target.value)}
                            maxLength={1000}
                            rows={4}
                        />
                    </div>

                    <div className="form-group">
                        <label>Start Date *</label>

                        <input
                            type="date"
                            value={startDate}
                            onChange={(event) => setStartDate(event.target.value)}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label>End Date *</label>

                        <input
                            type="date"
                            value={endDate}
                            min={startDate || undefined}
                            onChange={(event) => setEndDate(event.target.value)}
                            required
                        />
                    </div>

                    {error && (
                        <p className="edit-project-error">
                            {String(error)}
                        </p>
                    )}

                    <div className="edit-project-actions">

                        <button
                            type="button"
                            className="edit-cancel-btn"
                            onClick={onClose}
                            disabled={loading}
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            className="edit-save-btn"
                            disabled={loading}
                        >
                            {loading ? "Updating..." : "Save Changes"}
                        </button>

                    </div>

                </form>

            </div>

        </div>

    );
}

export default EditProject;
