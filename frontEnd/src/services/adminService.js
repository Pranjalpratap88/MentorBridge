import api from './api';

const adminService = {
  // ═══════════════════════════════════════════════════════════════
  // USER MANAGEMENT
  // ═══════════════════════════════════════════════════════════════
  
  // Get all users
  getAllUsers: () => api.get('/admin/users'),

  // Get users by role (STUDENT, SENIOR_STUDENT, ALUMNI, ADMIN)
  getUsersByRole: (role) => api.get(`/admin/users/role/${role}`),

  // Get user by ID
  getUserById: (userId) => api.get(`/admin/users/id/${userId}`),

  // Get user by username
  getUserByUsername: (username) => api.get(`/admin/users/username/${username}`),

  // Get user by email
  getUserByEmail: (email) => api.get(`/admin/users/email/${email}`),

  // ═══════════════════════════════════════════════════════════════
  // ACCOUNT ACTIONS
  // ═══════════════════════════════════════════════════════════════
  
  // Delete a user account
  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),

  // Lock a user account
  lockAccount: (userId) => api.put(`/admin/users/${userId}/lock`),

  // Unlock a user account
  unlockAccount: (userId) => api.put(`/admin/users/${userId}/unlock`),

  // Manually verify user email
  verifyUserEmail: (userId) => api.put(`/admin/users/${userId}/verify-email`),

  // ═══════════════════════════════════════════════════════════════
  // STATISTICS & ANALYTICS
  // ═══════════════════════════════════════════════════════════════
  
  // Get comprehensive system statistics
  getStatistics: () => api.get('/admin/stats'),

  // Get total users count
  getTotalUsers: () => api.get('/admin/stats/total'),

  // Get verified users count
  getVerifiedUsers: () => api.get('/admin/stats/verified'),

  // Get unverified users count
  getUnverifiedUsers: () => api.get('/admin/stats/unverified'),

  // Get locked users count
  getLockedUsers: () => api.get('/admin/stats/locked'),

  // ═══════════════════════════════════════════════════════════════
  // HEALTH CHECK
  // ═══════════════════════════════════════════════════════════════
  
  // Admin panel health check
  healthCheck: () => api.get('/admin/health'),
};

export default adminService;
