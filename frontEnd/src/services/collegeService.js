import axios from 'axios';
import API_BASE_URL from '../config/api';

const API_URL = `${API_BASE_URL}/api/colleges`;

const collegeService = {
  /**
   * Get list of all states
   */
  getStates: async () => {
    try {
      const response = await axios.get(`${API_URL}/states`);
      return response.data;
    } catch (error) {
      console.error('Error fetching states:', error);
      throw error;
    }
  },

  /**
   * Get colleges by state
   */
  getCollegesByState: async (state) => {
    try {
      const response = await axios.get(`${API_URL}/by-state/${encodeURIComponent(state)}`);
      return response.data;
    } catch (error) {
      console.error('Error fetching colleges by state:', error);
      throw error;
    }
  },

  /**
   * Search colleges
   */
  searchColleges: async (query, state = null) => {
    try {
      const params = { query };
      if (state) {
        params.state = state;
      }
      const response = await axios.get(`${API_URL}/search`, { params });
      return response.data;
    } catch (error) {
      console.error('Error searching colleges:', error);
      throw error;
    }
  },

  /**
   * Get all colleges
   */
  getAllColleges: async () => {
    try {
      const response = await axios.get(`${API_URL}/all`);
      return response.data;
    } catch (error) {
      console.error('Error fetching all colleges:', error);
      throw error;
    }
  },
};

export default collegeService;
