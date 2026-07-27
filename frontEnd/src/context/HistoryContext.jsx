import React, { createContext, useContext, useRef, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

const HistoryContext = createContext(null);

export const HistoryProvider = ({ children }) => {
    const location = useLocation();
    const navigate = useNavigate();
    const stackRef = useRef([]);

    useEffect(() => {
        const path = location.pathname + location.search;
        
        // Don't push duplicate consecutive entries
        if (stackRef.current.length > 0 && stackRef.current[stackRef.current.length - 1] === path) {
            return;
        }
        
        // Add new path to stack
        stackRef.current = [...stackRef.current, path];
        
        // Limit stack size to prevent memory issues (keep last 50 entries)
        if (stackRef.current.length > 50) {
            stackRef.current = stackRef.current.slice(-50);
        }
    }, [location.pathname, location.search]);

    const canGoBack = stackRef.current.length > 1;

    const goBack = (fallback = '/dashboard') => {
        if (canGoBack && stackRef.current.length >= 2) {
            // Remove current path
            stackRef.current = stackRef.current.slice(0, -1);
            // Get the previous path
            const previousPath = stackRef.current[stackRef.current.length - 1];
            // Navigate to the previous path
            navigate(previousPath);
        } else {
            // Fallback to home page if no history
            navigate(fallback, { replace: true });
        }
    };

    return (
        <HistoryContext.Provider value={{ canGoBack, goBack }}>
            {children}
        </HistoryContext.Provider>
    );
};

export const useHistory = () => {
    const context = useContext(HistoryContext);
    if (!context) {
        throw new Error('useHistory must be used within HistoryProvider');
    }
    return context;
};
