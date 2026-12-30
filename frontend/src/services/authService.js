
import axiosInstance from "./axiosInstance";

const register = async (userData) => {
  // Get CSRF token before registration
  await axiosInstance.get("/api/auth/csrf");

  const response = await axiosInstance.post(
    "/api/auth/register",
    userData
  );

  return response.data;
};

const login = async (loginData) => {
  await axiosInstance.get("/api/auth/csrf");

  const response = await axiosInstance.post(
    "/api/auth/login",
    loginData
  );

  return response.data;
};

const getProfile = async () => {
  const response = await axiosInstance.get(
    "/api/auth/profile"
  );

  return response.data;
};

const logout = async () => {
  await axiosInstance.get("/api/auth/csrf");

  const response = await axiosInstance.post(
    "/api/auth/logout"
  );

  return response.data;
};

const authService = {
  register,
  login,
  getProfile,
  logout
};

export default authService;
