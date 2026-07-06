import api from './api';

const mentorLevelService = {
  // Get current mentor level information
  getMyMentorLevel: () => api.get('/mentor-levels/my-level'),

  // Get all features (unlocked and locked)
  getFeatures: () => api.get('/mentor-levels/features'),

  // Check if a specific feature is unlocked
  isFeatureUnlocked: (featureId) => api.get(`/mentor-levels/features/${featureId}/unlocked`),

  // Get mentor activity history
  getActivityHistory: () => api.get('/mentor-levels/activity-history'),
};

export default mentorLevelService;
