
import axiosInstance from "./axiosInstance";

const getNotifications = async () => {
    const response = await axiosInstance.get("/api/notifications");
    return response.data;
};

const getUnreadNotifications = async () => {
    const response = await axiosInstance.get("/api/notifications/unread");
    return response.data;
};

const markAsRead = async (notificationId) => {
    const response = await axiosInstance.patch(
        `/api/notifications/${notificationId}/read`
    );
    return response.data;
};

const deleteNotification = async (notificationId) => {
    await axiosInstance.delete(`/api/notifications/${notificationId}`);
};

const markAllAsRead = async () => {
    const unreadNotifications = await getUnreadNotifications();

    await Promise.all(
        unreadNotifications.map(notification =>
            markAsRead(notification.id)
        )
    );
};

const notificationService = {
    getNotifications,
    getUnreadNotifications,
    markAsRead,
    markAllAsRead,
    deleteNotification
};

export default notificationService;
