
import axiosInstance from "./axiosInstance";

// CREATE TASK
const createTask = async (taskData) => {
    const response = await axiosInstance.post("/api/tasks", taskData);
    return response.data;
};

// GET ALL TASKS OF A PROJECT
const getProjectTasks = async (projectId) => {
    const response = await axiosInstance.get(
        `/api/tasks/project/${projectId}`
    );
    return response.data;
};

// GET TASK BY ID
const getTaskById = async (taskId) => {
    const response = await axiosInstance.get(`/api/tasks/${taskId}`);
    return response.data;
};

// UPDATE TASK
const updateTask = async (taskId, taskData) => {
    const response = await axiosInstance.put(
        `/api/tasks/${taskId}`,
        taskData
    );
    return response.data;
};

// UPDATE TASK STATUS
const updateTaskStatus = async (taskId, status) => {
    const response = await axiosInstance.patch(
        `/api/tasks/${taskId}/status`,
        { status }
    );
    return response.data;
};

// DELETE TASK
const deleteTask = async (taskId) => {
    const response = await axiosInstance.delete(`/api/tasks/${taskId}`);
    return response.data;
};

// GET TASKS ASSIGNED TO LOGGED-IN USER
const getMyTasks = async () => {
    const response = await axiosInstance.get("/api/tasks/my-tasks");
    return response.data;
};

const taskService = {
    createTask,
    getProjectTasks,
    getTaskById,
    updateTask,
    updateTaskStatus,
    deleteTask,
    getMyTasks
};

export default taskService;
