import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import mentorLevelService from '../services/mentorLevelService';
import { Navigate } from 'react-router-dom';

const MentorLevelProgress = () => {
  const { user } = useAuth();
  const [levelInfo, setLevelInfo] = useState(null);
  const [features, setFeatures] = useState([]);
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('overview');

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [levelRes, featuresRes, activitiesRes] = await Promise.all([
        mentorLevelService.getMyMentorLevel(),
        mentorLevelService.getFeatures(),
        mentorLevelService.getActivityHistory()
      ]);
      
      setLevelInfo(levelRes.data);
      setFeatures(featuresRes.data || []);
      setActivities(activitiesRes.data || []);
    } catch (error) {
      console.error('Failed to fetch mentor data:', error);
    } finally {
      setLoading(false);
    }
  };

  // Redirect students
  if (user && user.userRole === 'STUDENT') {
    return <Navigate to="/dashboard" replace />;
  }

  if (loading) {
    return (
      <div className="min-h-screen bg-[#060e1d] flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (!levelInfo) {
    return (
      <div className="min-h-screen bg-[#060e1d] flex items-center justify-center">
        <p className="text-gray-400">Unable to load mentor level information</p>
      </div>
    );
  }

  const unlockedFeatures = features.filter(f => f.isUnlocked);
  const lockedFeatures = features.filter(f => !f.isUnlocked);

  return (
    <div className="min-h-screen bg-[#060e1d] p-6">
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-black text-white mb-2">Mentor Level Progress</h1>
          <p className="text-gray-400">Track your mentorship journey and unlock new features</p>
        </div>

        {/* Level Overview Card */}
        <div className="bg-gradient-to-br from-indigo-600 via-purple-600 to-pink-500 rounded-2xl p-8 mb-6 relative overflow-hidden">
          <div className="absolute top-0 right-0 w-64 h-64 bg-white/10 rounded-full blur-3xl"></div>
          
          <div className="relative z-10">
            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-4xl font-black text-white mb-2">{levelInfo.currentLevelName}</h2>
                <p className="text-indigo-100">{levelInfo.levelDescription}</p>
              </div>
              <div className="w-24 h-24 rounded-full bg-white/20 backdrop-blur-sm flex items-center justify-center border-4 border-white/30">
                <span className="text-5xl font-black text-white">{levelInfo.currentLevel}</span>
              </div>
            </div>

            <div className="grid grid-cols-3 gap-4 mb-6">
              <div className="bg-white/10 backdrop-blur-sm rounded-xl p-4">
                <p className="text-indigo-200 text-sm mb-1">Current Points</p>
                <p className="text-3xl font-black text-white">{levelInfo.currentPoints}</p>
              </div>
              <div className="bg-white/10 backdrop-blur-sm rounded-xl p-4">
                <p className="text-indigo-200 text-sm mb-1">Next Level</p>
                <p className="text-3xl font-black text-white">
                  {levelInfo.isMaxLevel ? 'MAX' : levelInfo.currentLevel + 1}
                </p>
              </div>
              <div className="bg-white/10 backdrop-blur-sm rounded-xl p-4">
                <p className="text-indigo-200 text-sm mb-1">Points Needed</p>
                <p className="text-3xl font-black text-white">
                  {levelInfo.isMaxLevel ? '-' : levelInfo.pointsToNextLevel}
                </p>
              </div>
            </div>

            {!levelInfo.isMaxLevel && (
              <div>
                <div className="flex justify-between text-sm text-indigo-100 mb-2">
                  <span>Progress to Level {levelInfo.currentLevel + 1}</span>
                  <span className="font-bold">{levelInfo.progressPercentage.toFixed(1)}%</span>
                </div>
                <div className="w-full bg-white/20 rounded-full h-3">
                  <div 
                    className="bg-white h-3 rounded-full transition-all duration-300"
                    style={{ width: `${levelInfo.progressPercentage}%` }}
                  ></div>
                </div>
              </div>
            )}

            {levelInfo.isMaxLevel && (
              <div className="text-center py-3">
                <span className="text-2xl">🏆</span>
                <p className="text-white font-bold mt-2">Maximum Level Achieved!</p>
                <p className="text-indigo-100 text-sm">You've reached the pinnacle of mentorship</p>
              </div>
            )}
          </div>
        </div>

        {/* Tabs */}
        <div className="flex gap-2 mb-6">
          <button
            onClick={() => setActiveTab('overview')}
            className={`px-4 py-2 rounded-lg font-semibold transition-all ${
              activeTab === 'overview'
                ? 'bg-indigo-500 text-white'
                : 'bg-gray-800 text-gray-400 hover:bg-gray-700'
            }`}
          >
            Overview
          </button>
          <button
            onClick={() => setActiveTab('features')}
            className={`px-4 py-2 rounded-lg font-semibold transition-all ${
              activeTab === 'features'
                ? 'bg-indigo-500 text-white'
                : 'bg-gray-800 text-gray-400 hover:bg-gray-700'
            }`}
          >
            Features ({unlockedFeatures.length}/{features.length})
          </button>
          <button
            onClick={() => setActiveTab('activity')}
            className={`px-4 py-2 rounded-lg font-semibold transition-all ${
              activeTab === 'activity'
                ? 'bg-indigo-500 text-white'
                : 'bg-gray-800 text-gray-400 hover:bg-gray-700'
            }`}
          >
            Activity History
          </button>
        </div>

        {/* Content */}
        {activeTab === 'overview' && (
          <div className="grid md:grid-cols-2 gap-6">
            <div className="bg-[#0c1427] rounded-2xl p-6 border border-gray-800">
              <h3 className="text-xl font-bold text-white mb-4">How to Earn Points</h3>
              <div className="space-y-3">
                {[
                  { action: 'Answer a query', points: '+5' },
                  { action: 'Get response liked (4-5 stars)', points: '+5' },
                  { action: 'Best answer marked', points: '+10' },
                  { action: 'Complete resume review', points: '+10' },
                  { action: 'Helpful resume feedback', points: '+5' },
                  { action: 'Daily active bonus', points: '+2' },
                ].map((item, index) => (
                  <div key={index} className="flex justify-between items-center p-3 bg-gray-800/50 rounded-lg">
                    <span className="text-gray-300">{item.action}</span>
                    <span className="text-indigo-400 font-bold">{item.points}</span>
                  </div>
                ))}
              </div>
              <div className="mt-4 p-3 bg-yellow-500/10 border border-yellow-500/20 rounded-lg">
                <p className="text-yellow-400 text-sm">
                  <strong>Note:</strong> Maximum 20 points per query
                </p>
              </div>
            </div>

            <div className="bg-[#0c1427] rounded-2xl p-6 border border-gray-800">
              <h3 className="text-xl font-bold text-white mb-4">Next Level Unlocks</h3>
              {!levelInfo.isMaxLevel ? (
                <div className="space-y-3">
                  {levelInfo.nextLevelFeatures && levelInfo.nextLevelFeatures.map((feature, index) => (
                    <div key={index} className="flex items-center gap-3 p-3 bg-indigo-500/10 border border-indigo-500/20 rounded-lg">
                      <span className="text-2xl">🔓</span>
                      <span className="text-indigo-300">{feature.replace(/_/g, ' ')}</span>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-400 text-center py-8">All features unlocked!</p>
              )}
            </div>
          </div>
        )}

        {activeTab === 'features' && (
          <div className="space-y-6">
            <div>
              <h3 className="text-xl font-bold text-green-400 mb-4">✓ Unlocked Features</h3>
              <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                {unlockedFeatures.map((feature) => (
                  <div key={feature.featureId} className="bg-green-500/10 border border-green-500/20 rounded-xl p-4">
                    <div className="flex items-start justify-between mb-2">
                      <span className="text-2xl">✅</span>
                      <span className="text-xs text-green-400 font-bold">Level {feature.requiredLevel}</span>
                    </div>
                    <h4 className="text-white font-semibold mb-1">{feature.featureName}</h4>
                  </div>
                ))}
              </div>
            </div>

            <div>
              <h3 className="text-xl font-bold text-gray-400 mb-4">🔒 Locked Features</h3>
              <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                {lockedFeatures.map((feature) => (
                  <div key={feature.featureId} className="bg-gray-800/50 border border-gray-700 rounded-xl p-4 opacity-60">
                    <div className="flex items-start justify-between mb-2">
                      <span className="text-2xl">🔒</span>
                      <span className="text-xs text-gray-500 font-bold">Level {feature.requiredLevel}</span>
                    </div>
                    <h4 className="text-gray-300 font-semibold mb-1">{feature.featureName}</h4>
                    <p className="text-xs text-gray-500">
                      {feature.requiredLevel - levelInfo.currentLevel} level{feature.requiredLevel - levelInfo.currentLevel !== 1 ? 's' : ''} to unlock
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {activeTab === 'activity' && (
          <div className="bg-[#0c1427] rounded-2xl p-6 border border-gray-800">
            <h3 className="text-xl font-bold text-white mb-4">Recent Activity</h3>
            {activities.length === 0 ? (
              <p className="text-gray-400 text-center py-8">No activity yet. Start mentoring to earn points!</p>
            ) : (
              <div className="space-y-3">
                {activities.map((activity) => (
                  <div key={activity.id} className="flex items-center justify-between p-4 bg-gray-800/50 rounded-lg hover:bg-gray-800 transition-all">
                    <div>
                      <p className="text-white font-semibold">{activity.activityType.replace(/_/g, ' ')}</p>
                      <p className="text-gray-400 text-sm">{activity.description}</p>
                      <p className="text-gray-500 text-xs mt-1">
                        {new Date(activity.createdAt).toLocaleDateString('en-US', { 
                          month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit' 
                        })}
                      </p>
                    </div>
                    <div className="text-right">
                      <span className="text-2xl font-bold text-indigo-400">+{activity.pointsEarned}</span>
                      <p className="text-gray-500 text-xs">points</p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default MentorLevelProgress;
