
import React from "react";

function NotificationCard({
    notification,
    onMarkAsRead,
    onDelete
}) {
    const getIcon = (type) => {
        switch (type) {
            case "TASK_ASSIGNED":
                return "📋";
            case "TASK_UPDATED":
                return "🔄";
            case "TASK_COMPLETED":
                return "✅";
            case "PROJECT_UPDATED":
                return "📁";
            default:
                return "🔔";
        }
    };

    const formatDate = (date) => {
        if (!date) return "";

        return new Date(date).toLocaleString();
    };

    return (
        <div className={`notification-card ${notification.read ? "read" : "unread"}`}>

            <div className="notification-icon">
                {getIcon(notification.type)}
            </div>

            <div className="notification-content">

                <p className="notification-message">
                    {notification.message}
                </p>

                <span className="notification-type">
                    {notification.type?.replaceAll("_", " ")}
                </span>

                <span className="notification-time">
                    {formatDate(notification.createdAt)}
                </span>

                <div className="notification-actions">

                    {!notification.read && (
                        <button
                            onClick={() => onMarkAsRead(notification.id)}
                            className="mark-read-btn"
                        >
                            Mark as read
                        </button>
                    )}

                    <button
                        onClick={() => onDelete(notification.id)}
                        className="delete-notification-btn"
                    >
                        Delete
                    </button>

                </div>
            </div>

            {!notification.read && (
                <span className="unread-dot"></span>
            )}

        </div>
    );
}

export default NotificationCard;
