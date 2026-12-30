
import { useCallback, useEffect, useState } from "react";
import { DndContext, closestCorners } from "@dnd-kit/core";

import taskService from "../../services/taskService";
import TaskColumn from "./TaskColumn";

import "./KanbanBoard.css";

function KanbanBoard({ projectId }) {
    const [tasks, setTasks] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [updating, setUpdating] = useState(false);

    const fetchTasks = useCallback(async () => {
        try {
            setLoading(true);
            setError("");

            const data = await taskService.getProjectTasks(projectId);
            setTasks(data);
        } catch (err) {
            console.error("Failed to fetch tasks:", err);
            setError("Unable to load project tasks.");
        } finally {
            setLoading(false);
        }
    }, [projectId]);

    useEffect(() => {
        if (projectId) {
            fetchTasks();
        }
    }, [projectId, fetchTasks]);

    const handleDragEnd = async (event) => {
        const { active, over } = event;

        if (!over || updating) {
            return;
        }

        const taskId = active.id;
        const newStatus = over.id;

        const task = tasks.find(
            (item) => String(item.id) === String(taskId)
        );

        if (!task || task.status === newStatus) {
            return;
        }

        const validStatuses = ["TODO", "IN_PROGRESS", "DONE"];

        if (!validStatuses.includes(newStatus)) {
            return;
        }

        try {
            setUpdating(true);
            setMessage("");

            const updatedTask = await taskService.updateTaskStatus(
                taskId,
                newStatus
            );

            setTasks((previousTasks) =>
                previousTasks.map((item) =>
                    item.id === taskId ? updatedTask : item
                )
            );

            setMessage("Task status updated successfully.");
        } catch (err) {
            console.error("Failed to update task status:", err);

            setMessage(
                err.response?.data?.message ||
                "Unable to update task status."
            );
        } finally {
            setUpdating(false);
        }
    };

    const todoTasks = tasks.filter(
        (task) => task.status === "TODO"
    );

    const progressTasks = tasks.filter(
        (task) => task.status === "IN_PROGRESS"
    );

    const doneTasks = tasks.filter(
        (task) => task.status === "DONE"
    );

    if (loading) {
        return <div className="kanban-loading">Loading tasks...</div>;
    }

    if (error) {
        return (
            <div className="kanban-error">
                <p>{error}</p>
                <button onClick={fetchTasks}>Retry</button>
            </div>
        );
    }

    return (
        <section className="kanban-board-section">

            <div className="kanban-board-heading">
                <div>
                    <h2>Project Board</h2>
                    <p>Drag and drop tasks to update their status.</p>
                </div>

                <button
                    className="kanban-refresh"
                    onClick={fetchTasks}
                    disabled={updating}
                >
                    Refresh
                </button>
            </div>

            <div className="kanban-summary">
                <span>Total: {tasks.length}</span>
                <span>To Do: {todoTasks.length}</span>
                <span>In Progress: {progressTasks.length}</span>
                <span>Done: {doneTasks.length}</span>
            </div>

            {message && (
                <p className="kanban-message">{message}</p>
            )}

            {updating && (
                <p className="kanban-updating">Updating task status...</p>
            )}

            <DndContext
                collisionDetection={closestCorners}
                onDragEnd={handleDragEnd}
            >
                <div className="kanban-board">

                    <TaskColumn
                        id="TODO"
                        title="To Do"
                        tasks={todoTasks}
                    />

                    <TaskColumn
                        id="IN_PROGRESS"
                        title="In Progress"
                        tasks={progressTasks}
                    />

                    <TaskColumn
                        id="DONE"
                        title="Done"
                        tasks={doneTasks}
                    />

                </div>
            </DndContext>

        </section>
    );
}

export default KanbanBoard;
