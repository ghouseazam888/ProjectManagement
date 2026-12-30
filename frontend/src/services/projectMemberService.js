
import axiosInstance from "./axiosInstance";

// ADD PROJECT MEMBER
const addMember = async (projectId, memberData) => {
    await axiosInstance.get("/api/projects/csrf");

    const response = await axiosInstance.post(
        `/api/projects/${projectId}/members`,
        memberData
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

// UPDATE MEMBER ROLE
const updateMemberRole = async (projectId, memberId, memberData) => {
    await axiosInstance.get("/api/projects/csrf");

    const response = await axiosInstance.put(
        `/api/projects/${projectId}/members/${memberId}`,
        memberData
    );

    return response.data;
};

// REMOVE PROJECT MEMBER
const removeMember = async (projectId, memberId) => {
    await axiosInstance.get("/api/projects/csrf");

    const response = await axiosInstance.delete(
        `/api/projects/${projectId}/members/${memberId}`
    );

    return response.data;
};

const projectMemberService = {
    addMember,
    getProjectMembers,
    updateMemberRole,
    removeMember
};

export default projectMemberService;
