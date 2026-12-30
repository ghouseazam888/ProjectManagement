
import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import "./Team.css";
import Navbar from "../components/Navbar";
import projectMemberService from "../services/projectMemberService";

function Team() {

    const { projectId } = useParams();
    const navigate = useNavigate();

    const [members, setMembers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // FETCH PROJECT TEAM
    useEffect(() => {

        const fetchMembers = async () => {

            try {
                setLoading(true);
                setError("");

                const data =
                    await projectMemberService.getProjectMembers(projectId);

                setMembers(data);

            } catch (error) {

                console.error("Fetch team error:", error);
                setError("Unable to load project team.");

            } finally {
                setLoading(false);
            }
        };

        fetchMembers();

    }, [projectId]);

    const editorCount = members.filter(
        member => member.role === "EDITOR"
    ).length;

    const viewerCount = members.filter(
        member => member.role === "VIEWER"
    ).length;

    return (

        <div className="app">

            <Navbar />

            <main className="main-content">

                <button
                   className="back-to-project-btn"
                    onClick={() => navigate(`/projects/${projectId}`)}
                >
                    ← Back to Project
                </button>

                <div className="team-header">

                    <div>
                        <h1>Project Team 👥</h1>
                        <p>View the members working on this project.</p>
                    </div>

                </div>

                {/* TEAM SUMMARY */}

                <div className="team-summary">

                    <div className="team-summary-card">
                        <h3>Total Members</h3>
                        <h2>{members.length}</h2>
                    </div>

                    <div className="team-summary-card">
                        <h3>Editors</h3>
                        <h2>{editorCount}</h2>
                    </div>

                    <div className="team-summary-card">
                        <h3>Viewers</h3>
                        <h2>{viewerCount}</h2>
                    </div>

                </div>

                {/* LOADING */}

                {loading && <p>Loading team members...</p>}

                {/* ERROR */}

                {error && (
                    <p style={{ color: "red" }}>{error}</p>
                )}

                {/* EMPTY TEAM */}

                {!loading && !error && members.length === 0 && (
                    <p>No members have been added to this project yet.</p>
                )}

                {/* TEAM MEMBERS */}

                {!loading && !error && (

                    <div className="team-grid">

                        {members.map(member => (

                            <div className="team-card" key={member.id}>

                                <div className="team-card-top">
                                    <span className="member-status active">
                                        Project Member
                                    </span>
                                </div>

                                <div className="member-image">
                                    👤
                                </div>

                                <h3>User ID: {member.userId}</h3>

                                <p className="member-role">
                                    {member.role}
                                </p>

                                <p className="member-email">
                                    Member ID: {member.id}
                                </p>

                                <div className="member-department">
                                    Joined: {
                                        member.joinedAt
                                            ? new Date(member.joinedAt).toLocaleDateString()
                                            : "Not available"
                                    }
                                </div>

                            </div>

                        ))}

                    </div>

                )}

            </main>

        </div>
    );
}

export default Team;
