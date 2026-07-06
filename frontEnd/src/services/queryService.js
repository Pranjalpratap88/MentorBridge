import api from './api';

const queryService = {
  // ═══════════════════════════════════════════════════════════════
  // COLLEGE-BASED QUERIES (Primary - Use these for main feed)
  // ═══════════════════════════════════════════════════════════════
  
  // Get all queries from user's college (PRIMARY FEED)
  getCollegeQueries: () => api.get('/queries/college'),

  // Search queries within college by keyword
  searchCollegeQueries: (keyword) => api.get(`/queries/college/search?q=${encodeURIComponent(keyword)}`),

  // Get popular queries from user's college
  getPopularCollegeQueries: () => api.get('/queries/college/popular'),

  // Get college queries by status (OPEN, RESOLVED, CLOSED)
  getCollegeQueriesByStatus: (status) => api.get(`/queries/college/status/${status}`),

  // ═══════════════════════════════════════════════════════════════
  // ADMIN/GLOBAL METHODS (Admin only)
  // ═══════════════════════════════════════════════════════════════
  
  // Get all queries (admin only - global view)
  getAllQueries: () => api.get('/queries'),

  // Get popular/community queries (admin only - global view)
  getPopularQueries: () => api.get('/queries/popular'),

  // Get queries by tag (legacy)
  getQueriesByTag: (tag) => api.get(`/queries/tag/${encodeURIComponent(tag)}`),

  // Get a single query with responses (now requires auth, college-verified)
  getQueryById: (id) => api.get(`/queries/${id}`),

  // Get current user's queries
  getMyQueries: () => api.get('/queries/my'),

  // Get queries assigned to current user (for seniors/alumni)
  getAssignedQueries: () => api.get('/queries/assigned'),

  // Get queries targeted at a specific role
  getQueriesForRole: (role) => api.get(`/queries/role/${role}`),

  // Get unresolved queries (status = OPEN)
  getUnresolvedQueries: () => api.get('/queries/unresolved'),

  // Create a new query
  // queryData: { title, content, tags, targetRole?, assignedToId? }
  createQuery: (queryData) => api.post('/queries', queryData),

  // Submit a response to a query
  submitResponse: (queryId, responseData) =>
    api.post(`/queries/${queryId}/responses`, responseData),

  // Mark a response as best answer
  markBestAnswer: (responseId) =>
    api.put(`/queries/responses/${responseId}/best`),

  // Rate a response (1-5)
  rateResponse: (responseId, rating) =>
    api.put(`/queries/responses/${responseId}/rate?rating=${rating}`),

  // Mark satisfied with community answer (no need to send to expert)
  markSatisfied: (queryId) => api.put(`/queries/${queryId}/satisfied`),

  // Resend query to a specific expert after not being satisfied
  resendToExpert: (queryId, expertId) =>
    api.put(`/queries/${queryId}/resend/${expertId}`),

  // Toggle upvote on a query
  upvoteQuery: (queryId) => api.put(`/queries/${queryId}/upvote`),
};

export default queryService;
