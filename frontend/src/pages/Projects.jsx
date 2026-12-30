
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import Navbar from "../components/Navbar";
import { useAuth } from "../context/AuthContext";
import projectService from "../services/projectService";
import CreateProject from "../components/CreateProject";

import "./Projects.css";

function Projects() {

    const navigate = useNavigate();

    const { user } = useAuth();

    const isAdmin = user?.role === "ADMIN";

    const [projects, setProjects] = useState([]);

    const [showCreateForm, setShowCreateForm] = useState(false);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // SEARCH
    const [keyword, setKeyword] = useState("");
    const [appliedKeyword, setAppliedKeyword] = useState("");

    // PAGINATION
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize] = useState(5);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [isFirstPage, setIsFirstPage] = useState(true);
    const [isLastPage, setIsLastPage] = useState(true);

    // SORTING
    const [sortBy, setSortBy] = useState("createdAt");
    const [direction, setDirection] = useState("desc");

    // FETCH PROJECTS
    useEffect(() => {

        const fetchProjects = async () => {

            try {

                setLoading(true);
                setError("");

                let data;

                // IF SEARCH IS ACTIVE
                if (appliedKeyword) {

                    data = await projectService.searchProjects(
                        appliedKeyword,
                        currentPage,
                        pageSize
                    );

                } else {

                    // NORMAL PAGINATION AND SORTING
                    data = await projectService.getProjectsPage(
                        currentPage,
                        pageSize,
                        sortBy,
                        direction
                    );
                }

                setProjects(data.projects || []);

                setCurrentPage(data.currentPage);
                setTotalPages(data.totalPages);
                setTotalElements(data.totalElements);

                setIsFirstPage(data.first);
                setIsLastPage(data.last);

            } catch (error) {

                console.error("Fetch projects error:", error);
                setError("Unable to load projects.");

            } finally {

                setLoading(false);

            }
        };

        fetchProjects();

    }, [currentPage, pageSize, sortBy, direction, appliedKeyword]);

    // SEARCH PROJECTS
    const handleSearch = () => {

        setCurrentPage(0);
        setAppliedKeyword(keyword.trim());

    };

    // CLEAR SEARCH
    const handleClearSearch = () => {

        setKeyword("");
        setAppliedKeyword("");
        setCurrentPage(0);

    };

    // CREATE PROJECT CALLBACK
    const handleProjectCreated = (newProject) => {

        if (currentPage === 0 && !appliedKeyword) {

            setProjects((previousProjects) => [
                newProject,
                ...previousProjects
            ].slice(0, pageSize));

            setTotalElements((previousTotal) => previousTotal + 1);

        }

        setShowCreateForm(false);
    };

    // PREVIOUS PAGE
    const handlePreviousPage = () => {

        if (!isFirstPage) {
            setCurrentPage((previousPage) => previousPage - 1);
        }

    };

    // NEXT PAGE
    const handleNextPage = () => {

        if (!isLastPage) {
            setCurrentPage((previousPage) => previousPage + 1);
        }

    };

    // OPEN PROJECT DETAILS
    const openProjectDetails = (projectId) => {

        navigate(`/projects/${projectId}`);

    };

    return (

        <div className="app">

            <Navbar />

            <main className="main-content">

                {/* HEADER */}
                <div className="projects-header">

                    <div>
                        <h1>My Projects 🚀</h1>
                        <p>Manage and track all your team projects.</p>
                    </div>

                    {isAdmin && (
                        <button
                            className="create-project-btn"
                            onClick={() => setShowCreateForm(true)}
                        >
                            + Create Project
                        </button>
                    )}

                </div>

                {/* CREATE PROJECT FORM */}
                {showCreateForm && isAdmin && (
                    <CreateProject
                        onProjectCreated={handleProjectCreated}
                        onClose={() => setShowCreateForm(false)}
                    />
                )}

                {/* SEARCH SECTION */}
                <div className="project-search">

                    <input
                        type="text"
                        placeholder="Search projects by name..."
                        value={keyword}
                        onChange={(event) => setKeyword(event.target.value)}
                        onKeyDown={(event) => {
                            if (event.key === "Enter") {
                                handleSearch();
                            }
                        }}
                    />

                    <button onClick={handleSearch}>
                        Search
                    </button>

                    <button onClick={handleClearSearch}>
                        Clear
                    </button>

                </div>

                {/* SORTING SECTION */}
                <div className="project-sorting">

                    <label>Sort By: </label>

                    <select
                        value={sortBy}
                        onChange={(event) => {
                            setSortBy(event.target.value);
                            setCurrentPage(0);
                        }}
                        disabled={!!appliedKeyword}
                    >
                        <option value="createdAt">Created Date</option>
                        <option value="name">Project Name</option>
                        <option value="startDate">Start Date</option>
                        <option value="endDate">End Date</option>
                    </select>

                    <select
                        value={direction}
                        onChange={(event) => {
                            setDirection(event.target.value);
                            setCurrentPage(0);
                        }}
                        disabled={!!appliedKeyword}
                    >
                        <option value="asc">Ascending</option>
                        <option value="desc">Descending</option>
                    </select>

                </div>

                {appliedKeyword && (
                    <p>
                        Search results for: <strong>{appliedKeyword}</strong>
                    </p>
                )}

                {/* PROJECT SUMMARY */}
                <div className="project-summary">

                    <div>
                        <h3>Total Projects</h3>
                        <h2>{totalElements}</h2>
                    </div>

                    <div>
                        <h3>In Progress (This Page)</h3>
                        <h2>
                            {projects.filter(
                                (project) => project.status === "IN_PROGRESS"
                            ).length}
                        </h2>
                    </div>

                    <div>
                        <h3>Completed (This Page)</h3>
                        <h2>
                            {projects.filter(
                                (project) => project.status === "COMPLETED"
                            ).length}
                        </h2>
                    </div>

                </div>

                {/* LOADING */}
                {loading && <p>Loading projects...</p>}

                {/* ERROR */}
                {error && (
                    <p style={{ color: "red" }}>{error}</p>
                )}

                {/* EMPTY RESULT */}
                {!loading && !error && projects.length === 0 && (
                    <p>No projects found.</p>
                )}

                {/* PROJECT CARDS */}
                <div className="projects-grid">

                    {!loading && projects.map((project) => (

                        <div
                            className="project-card"
                            key={project.id}
                            onClick={() => openProjectDetails(project.id)}
                            role="button"
                            tabIndex={0}
                        >

                            <div className="project-details">

                                <h2>{project.name}</h2>

                                <p>
                                    {project.description ||
                                        "No description available."}
                                </p>

                                <div className="project-status">
                                    {project.status?.replace("_", " ")}
                                </div>

                                <div className="project-footer">

                                    <div>
                                        <p>Start: {project.startDate}</p>
                                        <p>End: {project.endDate}</p>
                                    </div>

                                </div>

                                <div className="project-view-link">
                                    View Project Details →
                                </div>

                            </div>

                        </div>

                    ))}

                </div>

                {/* PAGINATION */}
                {!loading && !error && projects.length > 0 && (

                    <div className="project-pagination">

                        <button
                            onClick={handlePreviousPage}
                            disabled={isFirstPage}
                        >
                            ← Previous
                        </button>

                        <span>
                            Page {currentPage + 1} of {totalPages}
                        </span>

                        <button
                            onClick={handleNextPage}
                            disabled={isLastPage}
                        >
                            Next →
                        </button>

                    </div>

                )}

            </main>

        </div>

    );
}

export default Projects;
