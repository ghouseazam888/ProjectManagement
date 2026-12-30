
import { useEffect, useState } from "react";
import {
    DndContext,
    closestCorners
} from "@dnd-kit/core";

import Navbar from "../components/Navbar";
import taskService from "../services/taskService";
import TaskColumn from "../components/tasks/TaskColumn";

import "../components/tasks/KanbanBoard.css";

const columns = [
    { id: "TODO", title: "To Do" },
    { id: "IN_PROGRESS", title: "In Progress" },
    { id: "DONE", title: "Completed" }
];

function Tasks() {

    const [tasks, setTasks] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [updating, setUpdating] = useState(false);

    // FETCH MY TASKS
    useEffect(() => {
        loadTasks();
    }, []);

    const loadTasks = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await taskService.getMyTasks();
            setTasks(data);

        } catch (err) {

            console.error("Fetch tasks error:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load tasks."
            );

        } finally {
            setLoading(false);
        }
    };

    // DRAG AND DROP TASK
    const handleDragEnd = async (event) => {

        const { active, over } = event;

        if (!over || updating) return;

        const taskId = active.id;
        const newStatus = over.id;

        const task = tasks.find(
            item => String(item.id) === String(taskId)
        );

        if (!task || task.status === newStatus) return;

        const validStatuses = [
            "TODO",
            "IN_PROGRESS",
            "DONE"
        ];

        if (!validStatuses.includes(newStatus)) return;

        try {

            setUpdating(true);
            setError("");

            await taskService.updateTaskStatus(
                task.id,
                newStatus
            );

            setTasks(previousTasks =>
                previousTasks.map(item =>
                    String(item.id) === String(taskId)
                        ? { ...item, status: newStatus }
                        : item
                )
            );

        } catch (err) {

            console.error("Update task error:", err);

            setError(
                err.response?.data?.message ||
                "Unable to update task status."
            );

        } finally {
            setUpdating(false);
        }
    };

    return (

        <div className="app">

            {/* NAVBAR */}
            <Navbar />

            <main className="main-content">

                <section className="kanban-board-section">

                    {/* PAGE HEADING */}
                    <div className="kanban-board-heading">

                        <div>
                            <h2>My Tasks</h2>
                            <p>Manage your assigned tasks.</p>
                        </div>

                        <button
                            className="kanban-refresh"
                            onClick={loadTasks}
                            disabled={loading || updating}
                        >
                            Refresh
                        </button>

                    </div>

                    {/* TASK SUMMARY */}
                    <div className="kanban-summary">

                        <span>
                            Total: {tasks.length}
                        </span>

                        <span>
                            To Do: {tasks.filter(
                                task => task.status === "TODO"
                            ).length}
                        </span>

                        <span>
                            In Progress: {tasks.filter(
                                task => task.status === "IN_PROGRESS"
                            ).length}
                        </span>

                        <span>
                            Completed: {tasks.filter(
                                task => task.status === "DONE"
                            ).length}
                        </span>

                    </div>

                    {/* ERROR MESSAGE */}
                    {error && (
                        <p className="task-error">
                            {error}
                        </p>
                    )}

                    {/* LOADING */}
                    {loading ? (

                        <p className="kanban-loading">
                            Loading tasks...
                        </p>

                    ) : (

                        <>

                            {updating && (
                                <p className="kanban-updating">
                                    Updating task status...
                                </p>
                            )}

                            {/* KANBAN BOARD */}
                            <DndContext
                                collisionDetection={closestCorners}
                                onDragEnd={handleDragEnd}
                            >

                                <div className="kanban-board">

                                    {columns.map(column => (

                                        <TaskColumn
                                            key={column.id}
                                            id={column.id}
                                            title={column.title}
                                            tasks={tasks.filter(
                                                task => task.status === column.id
                                            )}
                                        />

                                    ))}

                                </div>

                            </DndContext>

                        </>

                    )}

                </section>

            </main>

        </div>
    );
}

export default Tasks;
