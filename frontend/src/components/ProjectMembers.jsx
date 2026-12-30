
import React, { useEffect, useState } from "react";
import projectMemberService from "../services/projectMemberService";
import "./ProjectMembers.css";

function ProjectMembers({ projectId, userId, isOwner }) {

    const [members, setMembers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [newUserId, setNewUserId] = useState("");
    const [newRole, setNewRole] = useState("EDITOR");

    const [adding, setAdding] = useState(false);

    // FETCH MEMBERS
    const fetchMembers = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await projectMemberService.getProjectMembers(projectId);
            setMembers(data);

        } catch (error) {
            console.error("Fetch members error:", error);
            setError("Unable to load project members.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchMembers();
    }, [projectId]);

    // ADD MEMBER
    const handleAddMember = async (event) => {
        event.preventDefault();

        if (!newUserId.trim()) {
            alert("Please enter a user ID.");
            return;
        }

        try {
            setAdding(true);

            await projectMemberService.addMember(projectId, {
                userId: Number(newUserId),
                role: newRole
            });

            alert("Member added successfully!");

            setNewUserId("");
            setNewRole("EDITOR");

            fetchMembers();

        } catch (error) {
            console.error("Add member error:", error);
            alert(error.response?.data?.message || "Unable to add member.");
        } finally {
            setAdding(false);
        }
    };

    // UPDATE MEMBER ROLE
    const handleRoleChange = async (member, role) => {
        try {
            await projectMemberService.updateMemberRole(
                projectId,
                member.id,
                {
                    userId: member.userId,
                    role: role
                }
            );

            alert("Member role updated successfully!");

            fetchMembers();

        } catch (error) {
            console.error("Update role error:", error);
            alert(error.response?.data?.message || "Unable to update role.");
        }
    };

    // REMOVE MEMBER
    const handleRemoveMember = async (memberId) => {

        const confirmed = window.confirm(
            "Are you sure you want to remove this member?"
        );

        if (!confirmed) return;

        try {
            await projectMemberService.removeMember(projectId, memberId);

            alert("Member removed successfully!");

            fetchMembers();

        } catch (error) {
            console.error("Remove member error:", error);
            alert(error.response?.data?.message || "Unable to remove member.");
        }
    };

    return (
        <div className="project-members-section">

            <h3>Project Members 👥</h3>

            {/* ADD MEMBER */}
            {isOwner && (
                <form
                    className="add-member-form"
                    onSubmit={handleAddMember}
                >
                    <input
                        type="number"
                        placeholder="Enter User ID"
                        value={newUserId}
                        onChange={(event) => setNewUserId(event.target.value)}
                        min="1"
                        required
                    />

                    <select
                        value={newRole}
                        onChange={(event) => setNewRole(event.target.value)}
                    >
                        <option value="EDITOR">EDITOR</option>
                        <option value="VIEWER">VIEWER</option>
                    </select>

                    <button type="submit" disabled={adding}>
                        {adding ? "Adding..." : "Add Member"}
                    </button>
                </form>
            )}

            {/* MEMBER LIST */}
            {loading && <p>Loading members...</p>}

            {error && <p className="member-error">{error}</p>}

            {!loading && !error && members.length === 0 && (
                <p>No members have been added yet.</p>
            )}

            {!loading && members.map((member) => (
                <div className="project-member-card" key={member.id}>

                    <div>
                        <h4>User ID: {member.userId}</h4>
                        <p>Role: {member.role}</p>
                        <p>Joined: {member.joinedAt}</p>
                    </div>

                    {isOwner && (
                        <div className="member-actions">

                            <select
                                value={member.role}
                                onChange={(event) =>
                                    handleRoleChange(member, event.target.value)
                                }
                            >
                                <option value="EDITOR">EDITOR</option>
                                <option value="VIEWER">VIEWER</option>
                            </select>

                            <button
                                className="remove-member-btn"
                                onClick={() => handleRemoveMember(member.id)}
                            >
                                Remove
                            </button>

                        </div>
                    )}

                </div>
            ))}

        </div>
    );
}

export default ProjectMembers;
