
import { useDraggable } from "@dnd-kit/core";
import { CSS } from "@dnd-kit/utilities";
import { useNavigate } from "react-router-dom";

function TaskCard({ task }) {

    const navigate = useNavigate();

    const {
        attributes,
        listeners,
        setNodeRef,
        transform,
        isDragging
    } = useDraggable({
        id: task.id
    });

    const style = {
        transform: CSS.Translate.toString(transform),
        opacity: isDragging ? 0.5 : 1
    };

    const handleViewDetails = (event) => {
        event.stopPropagation();

        navigate("/task-details", {
            state: { task }
        });
    };

    return (
        <div
            ref={setNodeRef}
            style={style}
            {...listeners}
            {...attributes}
            className="kanban-task-card"
        >

            <div className="kanban-task-header">

                <span className={`priority ${task.priority?.toLowerCase()}`}>
                    {task.priority}
                </span>

                <span>#{task.id}</span>

            </div>

            <h4>{task.title}</h4>

            <p>
                {task.description || "No description available"}
            </p>

            <div className="kanban-task-footer">

                <span>Project: {task.projectId}</span>

                <span>
                    {task.dueDate
                        ? new Date(task.dueDate).toLocaleDateString()
                        : "No due date"}
                </span>

            </div>

            <button
                type="button"
                className="task-view-details-btn"
                onPointerDown={(event) => event.stopPropagation()}
                onClick={handleViewDetails}
            >
                View Details →
            </button>

        </div>
    );
}

export default TaskCard;
