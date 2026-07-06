import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import mentorLevelService from '../services/mentorLevelService';

const MentorLevelCard = () => {
  const { user } = useAuth();
  const [levelInfo, setLevelInfo] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchMentorLevel();
  }, []);

  const fetchMentorLevel = async () => {
    try {
      const response = await mentorLevelService.getMyMentorLevel();
      if (response.data) {
        setLevelInfo(response.data);
      }
    } catch (error) {
      console.error('Failed to fetch mentor level:', error);
    } finally {
      setLoading(false);
    }
  };

  // Don't show for students
  if (!user || user.userRole === 'STUDENT') {
    return null;
  }

  if (loading) {
    return (
      <div className="bg-gradient-to-br from-indigo-500/10 to-purple-500/10 rounded-2xl p-6 border border-indigo-500/20 animate-pulse">
        <div className="h-20"></div>
      </div>
    );
  }

  if (!levelInfo) {
    return null;
  }

  return (
    <div className="bg-gradient-to-br from-indigo-500/10 to-purple-500/10 rounded-2xl p-6 border border-indigo-500/20 hover:border-indigo-500/40 transition-all">
      <div className="flex items-start justify-between mb-4">
        <div>
          <h3 className="text-lg font-bold text-white mb-1">Mentor Level</h3>
          <p className="text-sm text-gray-400">{levelInfo.currentLevelName}</p>
        </div>
        <div className="flex flex-col items-end">
          <div className="w-16 h-16 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center border-4 border-indigo-500/30">
            <span className="text-2xl font-black text-white">{levelInfo.currentLevel}</span>
          </div>
        </div>
      </div>

      <div className="mb-4">
        <div className="flex justify-between text-sm mb-2">
          <span className="text-gray-400">Points</span>
          <span className="text-white font-semibold">{levelInfo.currentPoints}</span>
        </div>
        
        {!levelInfo.isMaxLevel && (
          <>
            <div className="w-full bg-gray-800 rounded-full h-2.5 mb-2">
              <div 
                className="bg-gradient-to-r from-indigo-500 to-purple-600 h-2.5 rounded-full transition-all duration-300"
                style={{ width: `${levelInfo.progressPercentage}%` }}
              ></div>
            </div>
            <div className="flex justify-between text-xs text-gray-500">
              <span>{levelInfo.progressPercentage.toFixed(1)}% to next level</span>
              <span>{levelInfo.pointsToNextLevel} points needed</span>
            </div>
          </>
        )}
        
        {levelInfo.isMaxLevel && (
          <div className="text-center py-2">
            <span className="text-yellow-500 font-bold text-sm">🏆 Max Level Achieved!</span>
          </div>
        )}
      </div>

      <div className="pt-4 border-t border-indigo-500/20">
        <p className="text-xs text-gray-400 mb-2">Unlocked Features</p>
        <div className="flex flex-wrap gap-1">
          {levelInfo.unlockedFeatures && levelInfo.unlockedFeatures.slice(0, 3).map((feature, index) => (
            <span 
              key={index}
              className="px-2 py-1 bg-indigo-500/20 text-indigo-300 rounded-md text-xs"
            >
              ✓ {feature.replace(/_/g, ' ')}
            </span>
          ))}
          {levelInfo.unlockedFeatures && levelInfo.unlockedFeatures.length > 3 && (
            <span className="px-2 py-1 bg-indigo-500/20 text-indigo-300 rounded-md text-xs">
              +{levelInfo.unlockedFeatures.length - 3} more
            </span>
          )}
        </div>
      </div>
    </div>
  );
};

export default MentorLevelCard;
