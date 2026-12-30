
import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";

import Navbar from "../components/Navbar";
import { useAuth } from "../context/AuthContext";
import projectService from "../services/projectService";
import EditProject from "./EditProject";
import ProjectMembers from "../components/ProjectMembers";
import KanbanBoard from "../components/tasks/KanbanBoard";

import "./ProjectDetails.css";

function ProjectDetails() {

    const { projectId } = useParams();
    const navigate = useNavigate();

    const { user } = useAuth();

    const [project, setProject] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [showEditForm, setShowEditForm] = useState(false);
    const [deleting, setDeleting] = useState(false);

    const loggedInUserId = Number(user?.id ?? user?.userId);

    const isOwner =
        project && loggedInUserId === Number(project.createdBy);

    // FETCH PROJECT DETAILS
    useEffect(() => {

        const fetchProject = async () => {

            try {
                setLoading(true);
                setError("");

                const data = await projectService.getProjectById(projectId);

                setProject(data);

            } catch (error) {

                console.error("Fetch project error:", error);
                setError("Unable to load project details.");

            } finally {
                setLoading(false);
            }
        };

        fetchProject();

    }, [projectId]);

    // DELETE PROJECT
    const handleDeleteProject = async () => {

        const confirmDelete = window.confirm(
            "Are you sure you want to delete this project?"
        );

        if (!confirmDelete) return;

        try {

            setDeleting(true);

            await projectService.deleteProject(projectId);

            alert("Project deleted successfully!");

            navigate("/projects");

        } catch (error) {

            console.error("Delete project error:", error);

            alert(
                error.response?.data?.message ||
                "Unable to delete project."
            );

        } finally {
            setDeleting(false);
        }
    };

    if (loading) {
        return <h3>Loading project details...</h3>;
    }

    if (error) {
        return (
            <div>
                <p style={{ color: "red" }}>{error}</p>

                <button onClick={() => navigate("/projects")}>
                    Back to Projects
                </button>
            </div>
        );
    }

    if (!project) {
        return <h3>Project not found.</h3>;
    }

    return (

        <div className="app">

            <Navbar />

            <main className="main-content">

                <button
                    className="project-details-back-btn"
                    onClick={() => navigate("/projects")}
                >
                    ← Back to Projects
                </button>

                <div className="project-details-page">

                    {/* PROJECT HEADER */}

                    <h1>{project.name}</h1>

                    <p>
                        {project.description || "No description available."}
                    </p>

                    {/* OWNER ACTION BUTTONS */}

                    {isOwner && (

                        <div className="project-action-buttons">

                            <button
                                className="edit-save-btn"
                                onClick={() => setShowEditForm(true)}
                            >
                                ✏️ Edit Project
                            </button>

                            <button
                                className="delete-project-btn"
                                onClick={handleDeleteProject}
                                disabled={deleting}
                            >
                                {deleting
                                    ? "Deleting..."
                                    : "🗑️ Delete Project"}
                            </button>

                        </div>

                    )}

                    {/* PROJECT INFORMATION */}

                    <div className="project-detail-card">

                        <h3>Project Information</h3>

                        <p>
                            <strong>Project ID:</strong> {project.id}
                        </p>

                        <p>
                            <strong>Status:</strong> {project.status}
                        </p>

                        <p>
                            <strong>Start Date:</strong> {project.startDate}
                        </p>

                        <p>
                            <strong>End Date:</strong> {project.endDate}
                        </p>

                        <p>
                            <strong>Created By:</strong> {project.createdBy}
                        </p>

                        <p>
                            <strong>Created At:</strong> {project.createdAt}
                        </p>

                    </div>

                    {/* VIEW FULL TEAM BUTTON */}

                    <button
                        className="view-team-btn"
                        onClick={() => navigate(`/projects/${projectId}/team`)}
                    >
                        👥 View Full Team
                    </button>

                    {/* PROJECT MEMBERS */}

                    <ProjectMembers
                        projectId={projectId}
                        userId={loggedInUserId}
                        isOwner={isOwner}
                    />

                    {/* PROJECT KANBAN BOARD */}

                    <KanbanBoard
                        projectId={projectId}
                    />

                </div>

            </main>

            {/* EDIT PROJECT FORM */}

            {showEditForm && (

                <EditProject
                    project={project}
                    onProjectUpdated={(updatedProject) => {
                        setProject(updatedProject);
                    }}
                    onClose={() => setShowEditForm(false)}
                />

            )}

        </div>
    );
}

export default ProjectDetails;
