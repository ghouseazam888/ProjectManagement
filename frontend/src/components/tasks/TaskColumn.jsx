
import { useDroppable } from "@dnd-kit/core";
import TaskCard from "./TaskCard";

function TaskColumn({ id, title, tasks }) {

    const { setNodeRef, isOver } = useDroppable({
        id
    });

    return (
        <div className="kanban-column">

            <div className="kanban-column-header">
                <h3>{title}</h3>
                <span>{tasks.length}</span>
            </div>

            <div
                ref={setNodeRef}
                className={`kanban-column-content ${
                    isOver ? "drag-over" : ""
                }`}
            >

                {tasks.length === 0 ? (
                    <p className="empty-column">
                        No tasks available
                    </p>
                ) : (

                    tasks.map(task => (
                        <TaskCard
                            key={task.id}
                            task={task}
                        />
                    ))

                )}

            </div>

        </div>
    );
}

export default TaskColumn;
