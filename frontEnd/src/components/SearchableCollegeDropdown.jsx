import React, { useState, useEffect, useRef } from 'react';
import collegeService from '../services/collegeService';

const SearchableCollegeDropdown = ({ 
  value, 
  onChange, 
  state = null, 
  placeholder = "Search and select your college...",
  required = false,
  error = null 
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [colleges, setColleges] = useState([]);
  const [filteredColleges, setFilteredColleges] = useState([]);
  const [isOpen, setIsOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [selectedCollege, setSelectedCollege] = useState(null);
  const dropdownRef = useRef(null);

  // Load colleges when state changes or component mounts
  useEffect(() => {
    if (state) {
      loadCollegesByState(state);
    }
  }, [state]);

  // Set initial value if provided
  useEffect(() => {
    if (value && !selectedCollege) {
      setSearchTerm(value);
      setSelectedCollege({ name: value });
    }
  }, [value]);

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const loadCollegesByState = async (stateName) => {
    try {
      setLoading(true);
      const data = await collegeService.getCollegesByState(stateName);
      setColleges(data);
      setFilteredColleges(data);
    } catch (error) {
      console.error('Error loading colleges:', error);
      setColleges([]);
      setFilteredColleges([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearchChange = async (e) => {
    const term = e.target.value;
    setSearchTerm(term);
    setIsOpen(true);

    if (term.trim().length < 2) {
      // Show all colleges if search term is too short
      if (state) {
        setFilteredColleges(colleges);
      } else {
        setFilteredColleges([]);
      }
      return;
    }

    try {
      setLoading(true);
      // Search colleges
      const results = await collegeService.searchColleges(term, state);
      setFilteredColleges(results);
    } catch (error) {
      console.error('Error searching colleges:', error);
      setFilteredColleges([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSelectCollege = (college) => {
    setSelectedCollege(college);
    setSearchTerm(college.name);
    onChange(college.name); // Pass college name to parent
    setIsOpen(false);
  };

  const handleFocus = () => {
    setIsOpen(true);
    if (state && colleges.length === 0) {
      loadCollegesByState(state);
    }
  };

  const handleClear = () => {
    setSearchTerm('');
    setSelectedCollege(null);
    onChange('');
    setFilteredColleges([]);
  };

  return (
    <div ref={dropdownRef} className="relative w-full">
      {/* Search Input */}
      <div className="relative">
        <input
          type="text"
          value={searchTerm}
          onChange={handleSearchChange}
          onFocus={handleFocus}
          placeholder={placeholder}
          required={required}
          className={`w-full px-4 py-3 bg-gray-800/50 border ${
            error ? 'border-red-500' : 'border-gray-700'
          } rounded-lg text-gray-200 placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent pr-10`}
        />
        
        {/* Clear Button */}
        {searchTerm && (
          <button
            type="button"
            onClick={handleClear}
            className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-200"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        )}

        {/* Search Icon */}
        {!searchTerm && (
          <div className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </div>
        )}
      </div>

      {/* Error Message */}
      {error && (
        <p className="mt-1 text-sm text-red-400">{error}</p>
      )}

      {/* Dropdown List */}
      {isOpen && (
        <div className="absolute z-50 w-full mt-2 bg-gray-800 border border-gray-700 rounded-lg shadow-2xl max-h-64 overflow-y-auto">
          {loading ? (
            <div className="px-4 py-3 text-center text-gray-400">
              <div className="inline-block animate-spin rounded-full h-5 w-5 border-b-2 border-purple-500"></div>
              <span className="ml-2">Searching...</span>
            </div>
          ) : filteredColleges.length > 0 ? (
            <ul className="py-1">
              {filteredColleges.map((college, index) => (
                <li
                  key={college.id || index}
                  onClick={() => handleSelectCollege(college)}
                  className="px-4 py-3 hover:bg-gray-700 cursor-pointer transition-colors border-b border-gray-700/50 last:border-b-0"
                >
                  <div className="font-medium text-gray-200">{college.name}</div>
                  <div className="text-sm text-gray-400 mt-1">
                    {college.district && <span>{college.district}</span>}
                    {college.type && <span className="ml-2">• {college.type}</span>}
                  </div>
                </li>
              ))}
            </ul>
          ) : searchTerm.trim().length >= 2 ? (
            <div className="px-4 py-8 text-center text-gray-400">
              <svg className="w-12 h-12 mx-auto mb-2 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <p>No colleges found matching "{searchTerm}"</p>
              <p className="text-sm mt-1">Try a different search term</p>
            </div>
          ) : state ? (
            <div className="px-4 py-8 text-center text-gray-400">
              <svg className="w-12 h-12 mx-auto mb-2 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
              <p>Type at least 2 characters to search</p>
            </div>
          ) : (
            <div className="px-4 py-8 text-center text-gray-400">
              <svg className="w-12 h-12 mx-auto mb-2 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
              </svg>
              <p>Select a state first, then search for your college</p>
            </div>
          )}
        </div>
      )}

      {/* Helper Text */}
      {!error && (
        <p className="mt-1 text-sm text-gray-500">
          {state 
            ? 'Start typing to search colleges' 
            : 'Please select a state first to search colleges'}
        </p>
      )}
    </div>
  );
};

export default SearchableCollegeDropdown;
