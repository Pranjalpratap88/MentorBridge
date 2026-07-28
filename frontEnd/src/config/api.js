/**
 * API Configuration
 * Handles API base URL based on environment
 */

// Get API URL from environment variable or fallback to localhost
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

// Log in development mode only
if (import.meta.env.DEV) {
    console.log('API Base URL:', API_BASE_URL);
}

export default API_BASE_URL;
