
import { useDraggable } from "@dnd-kit/core";
import { CSS } from "@dnd-kit/utilities";

function TaskCard({ task }) {
    const {
        attributes,
        listeners,
        setNodeRef,
        transform,
        isDragging
    } = useDraggable({
        id: task.id,
        data: {
            task
        }
    });

    const style = {
        transform: CSS.Translate.toString(transform),
        opacity: isDragging ? 0.4 : 1,
        cursor: "grab"
    };

    return (
        <div
            ref={setNodeRef}
            style={style}
            {...listeners}
            {...attributes}
            className="kanban-task-card"
        >
            <div className="kanban-task-top">
                <span className={`kanban-priority ${task.priority?.toLowerCase()}`}>
                    {task.priority}
                </span>

                <span className="kanban-task-id">
                    #{task.id}
                </span>
            </div>

            <h4>{task.title}</h4>

            <p>
                {task.description || "No description provided"}
            </p>

            <div className="kanban-task-footer">
                <span>
                    {task.assignedToUserId
                        ? `User #${task.assignedToUserId}`
                        : "Unassigned"}
                </span>

                <span>
                    {task.dueDate
                        ? new Date(task.dueDate).toLocaleDateString()
                        : "No due date"}
                </span>
            </div>
        </div>
    );
}

export default TaskCard;
