
import axiosInstance from "./axiosInstance";

// CREATE PROJECT
const createProject = async (projectData) => {
    const response = await axiosInstance.post(
        "/api/projects",
        projectData
    );
    return response.data;
};

// GET ALL PROJECTS
const getAllProjects = async () => {
    const response = await axiosInstance.get("/api/projects");
    return response.data;
};

// GET PROJECTS WITH PAGINATION AND SORTING
const getProjectsPage = async (page, size, sortBy, direction) => {
    const response = await axiosInstance.get("/api/projects/page", {
        params: { page, size, sortBy, direction }
    });
    return response.data;
};

// GET PROJECT BY ID
const getProjectById = async (projectId) => {
    const response = await axiosInstance.get(
        `/api/projects/${projectId}`
    );
    return response.data;
};

// GET PROJECT MEMBERS
const getProjectMembers = async (projectId) => {
    const response = await axiosInstance.get(
        `/api/projects/${projectId}/members`
    );
    return response.data;
};

// UPDATE PROJECT
const updateProject = async (projectId, projectData) => {
    const response = await axiosInstance.put(
        `/api/projects/${projectId}`,
        projectData
    );
    return response.data;
};

// DELETE PROJECT
const deleteProject = async (projectId) => {
    await axiosInstance.get("/api/projects/csrf");

    const response = await axiosInstance.delete(
        `/api/projects/${projectId}`
    );
    return response.data;
};

// SEARCH PROJECTS WITH PAGINATION
const searchProjects = async (keyword, page = 0, size = 5) => {
    const response = await axiosInstance.get(
        "/api/projects/search",
        {
            params: { keyword, page, size }
        }
    );
    return response.data;
};

// EXPORT ALL METHODS
const projectService = {
    createProject,
    getAllProjects,
    getProjectsPage,
    getProjectById,
    getProjectMembers,
    updateProject,
    deleteProject,
    searchProjects
};

export default projectService;
