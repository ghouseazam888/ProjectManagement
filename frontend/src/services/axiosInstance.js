
import axios from "axios";

const axiosInstance = axios.create({
    baseURL: "http://localhost:8080",
    withCredentials: true,
    withXSRFToken: true,
    xsrfCookieName: "XSRF-TOKEN",
    xsrfHeaderName: "X-XSRF-TOKEN"
});

// Separate instance prevents refresh requests from
// triggering the same interceptor again.
const refreshInstance = axios.create({
    baseURL: "http://localhost:8080",
    withCredentials: true,
    withXSRFToken: true,
    xsrfCookieName: "XSRF-TOKEN",
    xsrfHeaderName: "X-XSRF-TOKEN"
});

let isRefreshing = false;
let failedQueue = [];

const processQueue = (error) => {
    failedQueue.forEach((promise) => {
        if (error) {
            promise.reject(error);
        } else {
            promise.resolve();
        }
    });

    failedQueue = [];
};

axiosInstance.interceptors.response.use(
    (response) => response,

    async (error) => {

        const originalRequest = error.config;

        if (
            error.response?.status === 401 &&
            !originalRequest._retry &&
            !originalRequest.url.includes("/api/auth/refresh") &&
            !originalRequest.url.includes("/api/auth/login")
        ) {

            originalRequest._retry = true;

            if (isRefreshing) {
                return new Promise((resolve, reject) => {
                    failedQueue.push({
                        resolve,
                        reject
                    });
                }).then(() => {
                    return axiosInstance(originalRequest);
                });
            }

            isRefreshing = true;

            try {

                await refreshInstance.post("/api/auth/refresh");

                processQueue(null);

                return axiosInstance(originalRequest);

            } catch (refreshError) {

                processQueue(refreshError);

                // Refresh token is also invalid or expired.
                window.location.href = "/login";

                return Promise.reject(refreshError);

            } finally {
                isRefreshing = false;
            }
        }

        return Promise.reject(error);
    }
);

export default axiosInstance;
