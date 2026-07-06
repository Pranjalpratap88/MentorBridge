import React, { useState, useEffect } from 'react';
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useHistory } from '../../context/HistoryContext';
import { useTheme } from '../../context/ThemeContext';
import notificationService from '../../services/notificationService';

const Layout = () => {
    const location = useLocation();
    const navigate = useNavigate();
    const { user, logout } = useAuth();
    const { canGoBack, goBack } = useHistory();
    const { theme, toggleTheme, isDark } = useTheme();
    const [unreadCount, setUnreadCount] = useState(0);
    const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
    const [mobileSidebarOpen, setMobileSidebarOpen] = useState(false);

    const isAdmin = user?.roles?.includes('ADMIN');
    const homePath = isAdmin ? '/admin' : '/dashboard';
    const isOnHomePage = location.pathname === homePath;

    // Close mobile sidebar when route changes
    useEffect(() => {
        setMobileSidebarOpen(false);
    }, [location.pathname]);

    // Back button logic:
    // - On home page (dashboard/admin): dimmed, nowhere to go
    // - On any other page: always enabled — go back in history, or fall back to home
    const backEnabled = !isOnHomePage;

    const handleBack = () => {
        if (canGoBack) {
            goBack(homePath);
        } else {
            // No tracked history but not on home — go home
            navigate(homePath);
        }
    };

    // Poll unread notification count every 30 seconds
    useEffect(() => {
        const fetchCount = async () => {
            try {
                const res = await notificationService.getUnreadCount();
                setUnreadCount(res.data?.count ?? 0);
            } catch {
                // silently ignore — user may not be authenticated yet
            }
        };
        fetchCount();
        const interval = setInterval(fetchCount, 30000);
        return () => clearInterval(interval);
    }, []);

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const menuItems = [
        { name: 'Dashboard',    path: '/dashboard',  icon: 'grid_view' },
        { name: 'Query Feed',   path: '/queries',    icon: 'dynamic_feed' },
        { name: 'Resume',       path: '/resume',     icon: 'description' },
        { name: 'Networking',   path: '/networking', icon: 'hub' },
        { name: 'Messages',     path: '/messages',   icon: 'chat' },
        { name: 'Leaderboard',  path: '/leaderboard',icon: 'insights' },
        { name: 'Profile',      path: '/profile',    icon: 'person' },
        { name: 'Feedback',     path: '/feedback',   icon: 'rate_review' },
    ];

    // Admin-only menu items
    const adminMenuItems = [
        { name: 'Admin Panel',  path: '/admin',      icon: 'admin_panel_settings' },
    ];

    const isActive = (path) => location.pathname === path;

    const getInitials = (name) => {
        if (!name) return '?';
        return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2);
    };

    return (
        <div className="dark min-h-screen bg-[#060e1d] text-[#dee5ff] font-body flex overflow-hidden">

            {/* ── Mobile Overlay ────────────────────────────────────────── */}
            {mobileSidebarOpen && (
                <div 
                    className="fixed inset-0 bg-black/60 backdrop-blur-sm z-40 lg:hidden transition-opacity"
                    onClick={() => setMobileSidebarOpen(false)}
                />
            )}

            {/* ── Sidebar ─────────────────────────────────────────────────── */}
            <aside className={`
                h-screen fixed left-0 top-0 flex flex-col bg-[#0c1427]/95 backdrop-blur-3xl border-r border-white/[0.04] z-50
                transition-all duration-300 ease-in-out
                ${sidebarCollapsed ? 'w-16' : 'w-64'}
                ${mobileSidebarOpen ? 'translate-x-0' : '-translate-x-full'}
                lg:translate-x-0
            `}>
                <div className="flex flex-col h-full px-4 py-5 overflow-y-auto">

                    {/* Brand */}
                    <Link to={isAdmin ? '/admin' : '/dashboard'} className={`flex items-center gap-2.5 mb-6 group ${sidebarCollapsed ? 'justify-center' : ''}`}>
                        <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-primary to-primary-container flex items-center justify-center shadow-lg group-hover:scale-105 transition-transform flex-shrink-0">
                            <span className="material-symbols-outlined text-on-primary text-lg">hub</span>
                        </div>
                        {!sidebarCollapsed && (
                            <div>
                                <h1 className="text-sm font-black text-[#dee5ff] tracking-tight leading-none">MentorBridge</h1>
                                <p className="text-[9px] text-primary tracking-[0.25em] uppercase font-bold mt-0.5">The Nexus</p>
                            </div>
                        )}
                    </Link>

                    {/* Desktop Collapse Button */}
                    <button
                        onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
                        className="hidden lg:flex w-full justify-center items-center py-2 mb-4 text-[#9baad6] hover:text-primary hover:bg-white/[0.04] rounded-lg transition-all"
                        title={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
                    >
                        <span className="material-symbols-outlined text-base">
                            {sidebarCollapsed ? 'menu_open' : 'menu'}
                        </span>
                    </button>

                    {/* Nav */}
                    <nav className="flex-1 flex flex-col gap-0.5">
                        {isAdmin ? (
                            /* ── Admin: only Admin Panel ── */
                            <>
                                {!sidebarCollapsed && (
                                    <p className="text-[9px] font-black text-red-400/40 uppercase tracking-[0.2em] mb-2 ml-2">Admin</p>
                                )}
                                {adminMenuItems.map((item) => (
                                    <Link
                                        key={item.name}
                                        to={item.path}
                                        className={`px-3 py-2.5 flex items-center gap-2.5 rounded-xl text-xs font-semibold transition-all duration-200 relative group ${
                                            sidebarCollapsed ? 'justify-center' : ''
                                        } ${
                                            isActive(item.path)
                                                ? 'bg-red-500/10 text-red-400 border border-red-500/20'
                                                : 'text-red-400/60 hover:text-red-400 hover:bg-red-500/[0.06]'
                                        }`}
                                        title={sidebarCollapsed ? item.name : ''}
                                    >
                                        <span className="material-symbols-outlined text-lg flex-shrink-0">{item.icon}</span>
                                        {!sidebarCollapsed && <span className="truncate">{item.name}</span>}
                                        {isActive(item.path) && (
                                            <div className="absolute left-0 w-1 h-4 bg-red-400 rounded-r-full" />
                                        )}
                                        {sidebarCollapsed && (
                                            <div className="absolute left-full ml-2 px-2 py-1 bg-[#0c1427] border border-white/10 rounded-lg text-xs whitespace-nowrap opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all z-50">
                                                {item.name}
                                            </div>
                                        )}
                                    </Link>
                                ))}
                            </>
                        ) : (
                            /* ── Regular user: full nav ── */
                            <>
                                {!sidebarCollapsed && (
                                    <p className="text-[9px] font-black text-[#9baad6]/40 uppercase tracking-[0.2em] mb-2 ml-2">Navigation</p>
                                )}
                                {menuItems.map((item) => (
                                    <Link
                                        key={item.name}
                                        to={item.path}
                                        className={`px-3 py-2.5 flex items-center gap-2.5 rounded-xl text-xs font-semibold transition-all duration-200 relative group ${
                                            sidebarCollapsed ? 'justify-center' : ''
                                        } ${
                                            isActive(item.path)
                                                ? 'bg-primary/10 text-primary border border-primary/20'
                                                : 'text-[#9baad6] hover:text-[#dee5ff] hover:bg-white/[0.04]'
                                        }`}
                                        title={sidebarCollapsed ? item.name : ''}
                                    >
                                        <span className={`material-symbols-outlined text-lg flex-shrink-0 ${isActive(item.path) ? 'text-primary' : ''}`}>
                                            {item.icon}
                                        </span>
                                        {!sidebarCollapsed && <span className="truncate">{item.name}</span>}
                                        {isActive(item.path) && (
                                            <div className="absolute left-0 w-1 h-4 bg-primary rounded-r-full" />
                                        )}
                                        {sidebarCollapsed && (
                                            <div className="absolute left-full ml-2 px-2 py-1 bg-[#0c1427] border border-white/10 rounded-lg text-xs whitespace-nowrap opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all z-50">
                                                {item.name}
                                            </div>
                                        )}
                                    </Link>
                                ))}
                            </>
                        )}
                    </nav>

                    {/* User footer */}
                    <div className="mt-auto pt-4 border-t border-white/[0.04]">
                        <div className={`flex items-center gap-2.5 mb-3 px-1 ${sidebarCollapsed ? 'justify-center' : ''}`}>
                            <div className={`${sidebarCollapsed ? 'w-9 h-9' : 'w-8 h-8'} rounded-lg flex items-center justify-center text-xs font-bold flex-shrink-0 overflow-hidden ${isAdmin ? 'bg-red-500/20 text-red-400' : 'bg-primary/20 text-primary'}`}>
                                {user?.profilePicture
                                    ? <img src={user.profilePicture} alt="User" className="w-full h-full object-cover" />
                                    : isAdmin
                                    ? <span className="material-symbols-outlined text-base">admin_panel_settings</span>
                                    : getInitials(user?.fullName)
                                }
                            </div>
                            {!sidebarCollapsed && (
                                <div className="flex-1 min-w-0">
                                    <p className="text-xs font-bold text-[#dee5ff] truncate leading-tight">{user?.fullName || 'User'}</p>
                                    <p className={`text-[9px] truncate ${isAdmin ? 'text-red-400/70' : 'text-[#9baad6]'}`}>
                                        {isAdmin ? 'Administrator' : user?.userRole?.replace('_', ' ') || 'Member'}
                                    </p>
                                </div>
                            )}
                        </div>
                        <button
                            onClick={handleLogout}
                            className={`w-full py-2 rounded-lg text-[10px] font-bold uppercase tracking-wider text-red-400/60 hover:text-red-400 hover:bg-red-500/10 transition-all flex items-center justify-center gap-1.5 ${sidebarCollapsed ? '' : ''}`}
                            title={sidebarCollapsed ? 'Sign Out' : ''}
                        >
                            <span className="material-symbols-outlined text-sm">logout</span>
                            {!sidebarCollapsed && 'Sign Out'}
                        </button>
                    </div>
                </div>
            </aside>

            {/* ── Main area ───────────────────────────────────────────────── */}
            <div className={`flex-1 flex flex-col min-h-screen transition-all duration-300 ${sidebarCollapsed ? 'lg:ml-16' : 'lg:ml-64'} ml-0`}>

                {/* Top bar */}
                <header className="sticky top-0 z-40 bg-[#060e1d]/70 backdrop-blur-3xl flex justify-between items-center w-full px-4 sm:px-6 py-3 border-b border-white/[0.04]">
                    <div className="flex items-center gap-2 sm:gap-4 flex-1">
                        {/* Mobile Menu Button */}
                        <button
                            onClick={() => setMobileSidebarOpen(!mobileSidebarOpen)}
                            className="lg:hidden w-9 h-9 flex items-center justify-center rounded-lg border border-white/5 text-[#9baad6] hover:text-[#dee5ff] bg-white/[0.03] hover:bg-white/[0.06] transition-all active:scale-90"
                        >
                            <span className="material-symbols-outlined text-xl">menu</span>
                        </button>

                        <button
                            onClick={handleBack}
                            disabled={!backEnabled}
                            className={`w-9 h-9 flex items-center justify-center rounded-lg border border-white/5 transition-all active:scale-90 ${
                                backEnabled
                                    ? 'text-[#9baad6] hover:text-[#dee5ff] bg-white/[0.03] hover:bg-white/[0.06] cursor-pointer'
                                    : 'text-[#9baad6]/25 bg-white/[0.02] cursor-not-allowed'
                            }`}
                            title={backEnabled ? 'Go back' : "You're on the home page"}
                        >
                            <span className="material-symbols-outlined text-base">arrow_back_ios_new</span>
                        </button>
                    </div>

                    <div className="flex items-center gap-2 sm:gap-3">
                        {/* Theme toggle */}
                        <button
                            onClick={toggleTheme}
                            className="w-9 h-9 flex items-center justify-center rounded-lg border border-white/5 transition-all hover:bg-white/[0.06] active:scale-90"
                            title={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
                            style={{ color: 'var(--text-secondary)' }}
                        >
                            <span className="material-symbols-outlined text-base">
                                {isDark ? 'light_mode' : 'dark_mode'}
                            </span>
                        </button>

                        {!isAdmin && (
                            <Link
                                to="/notifications"
                                className="w-9 h-9 flex items-center justify-center text-[#9baad6] hover:text-primary hover:bg-primary/10 rounded-lg transition-all relative"
                            >
                                <span className="material-symbols-outlined text-base">notifications</span>
                                {unreadCount > 0 && (
                                    <span className="absolute -top-0.5 -right-0.5 min-w-[16px] h-4 bg-primary rounded-full flex items-center justify-center text-[9px] font-black text-on-primary px-0.5 border border-[#060e1d]">
                                        {unreadCount > 99 ? '99+' : unreadCount}
                                    </span>
                                )}
                            </Link>
                        )}

                        {isAdmin ? (
                            /* Admin: just show name + admin badge, no profile link */
                            <div className="flex items-center gap-2">
                                <div className="text-right hidden md:block">
                                    <p className="text-[9px] font-bold text-red-400 uppercase tracking-wider">Administrator</p>
                                    <p className="text-xs font-bold text-[#dee5ff] leading-tight">
                                        {user?.fullName?.split(' ')[0] || 'Admin'}
                                    </p>
                                </div>
                                <div className="w-9 h-9 rounded-xl border border-red-500/30 overflow-hidden bg-red-500/20 flex items-center justify-center text-red-400 text-xs font-bold flex-shrink-0">
                                    <span className="material-symbols-outlined text-base">admin_panel_settings</span>
                                </div>
                            </div>
                        ) : (
                            <Link to="/profile" className="flex items-center gap-2 hover:opacity-80 transition-opacity">
                                <div className="text-right hidden md:block">
                                    <p className="text-[9px] font-bold text-primary uppercase tracking-wider">
                                        {user?.userRole?.replace('_', ' ') || 'Member'}
                                    </p>
                                    <p className="text-xs font-bold text-[#dee5ff] leading-tight">
                                        {user?.fullName?.split(' ')[0] || 'User'}
                                    </p>
                                </div>
                                <div className="w-9 h-9 rounded-xl border border-primary/20 overflow-hidden bg-primary/20 flex items-center justify-center text-primary text-xs font-bold flex-shrink-0">
                                    {user?.profilePicture
                                        ? <img src={user.profilePicture} alt="Profile" className="w-full h-full object-cover" />
                                        : getInitials(user?.fullName)
                                    }
                                </div>
                            </Link>
                        )}
                    </div>
                </header>

                {/* Page content */}
                <main className="flex-1 overflow-x-hidden">
                    <Outlet />
                </main>

                {/* Footer */}
                <footer className="w-full py-4 px-4 sm:px-6 border-t border-white/[0.04] bg-[#060e1d]">
                    <div className="max-w-7xl mx-auto flex flex-col sm:flex-row justify-between items-center gap-3 text-center sm:text-left">
                        <div className="flex items-center gap-4">
                            <span className="text-sm font-black text-[#dee5ff]">MentorBridge</span>
                            <p className="text-[9px] font-bold text-[#9baad6] uppercase tracking-widest">v1.0</p>
                        </div>
                        <div className="flex gap-6">
                            <Link className="text-[9px] font-bold uppercase tracking-widest text-[#9baad6] hover:text-primary transition-all" to="/privacy">Privacy</Link>
                            <Link className="text-[9px] font-bold uppercase tracking-widest text-[#9baad6] hover:text-primary transition-all" to="/terms">Terms</Link>
                        </div>
                    </div>
                </footer>

                {/* Mobile Bottom Navigation (visible on small screens only) */}
                <nav className="lg:hidden fixed bottom-0 left-0 right-0 bg-[#0c1427]/95 backdrop-blur-3xl border-t border-white/[0.04] z-40">
                    <div className="flex justify-around items-center px-2 py-2">
                        {menuItems.slice(0, 5).map((item) => (
                            <Link
                                key={item.name}
                                to={item.path}
                                className={`flex flex-col items-center gap-0.5 px-3 py-2 rounded-lg transition-all ${
                                    isActive(item.path)
                                        ? 'text-primary'
                                        : 'text-[#9baad6] hover:text-[#dee5ff]'
                                }`}
                            >
                                <span className={`material-symbols-outlined text-xl ${isActive(item.path) ? 'text-primary' : ''}`}>
                                    {item.icon}
                                </span>
                                <span className="text-[9px] font-semibold">{item.name}</span>
                            </Link>
                        ))}
                    </div>
                </nav>
            </div>
        </div>
    );
};

export default Layout;
