
import React, { useEffect, useState } from "react";

import Navbar from "../components/Navbar";
import NotificationCard from "../components/notifications/NotificationCard";

import notificationService from "../services/notificationService";

import "./Notifications.css";

function Notifications() {

    const [notifications, setNotifications] = useState([]);
    const [loading, setLoading] = useState(true);
    const [markingAll, setMarkingAll] = useState(false);
    const [error, setError] = useState("");

    const loadNotifications = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await notificationService.getNotifications();

            setNotifications(data);

        } catch (error) {
            console.error("Fetch notifications error:", error);
            setError("Unable to load notifications.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadNotifications();
    }, []);

    const unreadCount = notifications.filter(
        notification => !notification.read
    ).length;

    const handleMarkAsRead = async (notificationId) => {
        try {
            const updatedNotification =
                await notificationService.markAsRead(notificationId);

            setNotifications(previous =>
                previous.map(notification =>
                    notification.id === notificationId
                        ? updatedNotification
                        : notification
                )
            );

        } catch (error) {
            console.error("Mark as read error:", error);
            alert("Unable to mark notification as read.");
        }
    };

    const handleMarkAllAsRead = async () => {
        try {
            setMarkingAll(true);

            await notificationService.markAllAsRead();

            setNotifications(previous =>
                previous.map(notification => ({
                    ...notification,
                    read: true
                }))
            );

        } catch (error) {
            console.error("Mark all as read error:", error);
            alert("Unable to mark all notifications as read.");

            await loadNotifications();

        } finally {
            setMarkingAll(false);
        }
    };

    const handleDelete = async (notificationId) => {
        try {
            await notificationService.deleteNotification(notificationId);

            setNotifications(previous =>
                previous.filter(
                    notification => notification.id !== notificationId
                )
            );

        } catch (error) {
            console.error("Delete notification error:", error);
            alert("Unable to delete notification.");
        }
    };

    return (
        <div className="app">

            <Navbar />

            <main className="main-content">

                <div className="notifications-page">

                    <div className="notifications-header">

                        <div>
                            <h1>Notifications</h1>
                            <p>Stay updated with your projects and tasks.</p>
                        </div>

                        <div className="notification-header-actions">

                            <div className="unread-count">
                                {unreadCount} Unread
                            </div>

                            {unreadCount > 0 && (
                                <button
                                    className="mark-all-read-btn"
                                    onClick={handleMarkAllAsRead}
                                    disabled={markingAll}
                                >
                                    {markingAll
                                        ? "Updating..."
                                        : "Mark all as read"}
                                </button>
                            )}

                        </div>

                    </div>

                    {loading && (
                        <p className="notification-loading">
                            Loading notifications...
                        </p>
                    )}

                    {error && (
                        <p className="notification-error">
                            {error}
                        </p>
                    )}

                    {!loading && !error && notifications.length === 0 && (
                        <div className="notification-empty">
                            <span>🔔</span>
                            <h3>No notifications yet</h3>
                            <p>You're all caught up!</p>
                        </div>
                    )}

                    {!loading && !error && notifications.length > 0 && (
                        <div className="notification-list">

                            {notifications.map(notification => (
                                <NotificationCard
                                    key={notification.id}
                                    notification={notification}
                                    onMarkAsRead={handleMarkAsRead}
                                    onDelete={handleDelete}
                                />
                            ))}

                        </div>
                    )}

                </div>

            </main>

        </div>
    );
}

export default Notifications;
