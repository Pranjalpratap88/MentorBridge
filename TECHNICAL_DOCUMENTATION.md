# MentorBridge - Complete Technical Documentation

**Generated**: July 3, 2026  
**Version**: 1.0  
**Status**: Comprehensive Codebase Analysis  
**Purpose**: Complete technical documentation for architectural review and development continuation

---

## TABLE OF CONTENTS

1. [Project Overview](#1-project-overview)
2. [Current System Flow](#2-current-system-flow)
3. [Frontend Analysis](#3-frontend-analysis)
4. [Backend Analysis](#4-backend-analysis)
5. [Database Analysis](#5-database-analysis)
6. [API Documentation](#6-api-documentation)
7. [Security Analysis](#7-security-analysis)
8. [Code Architecture](#8-code-architecture)
9. [Implemented Features](#9-implemented-features)
10. [Static vs Dynamic Content](#10-static-vs-dynamic-content)
11. [Deployment Readiness](#11-deployment-readiness)
12. [Technical Debt](#12-technical-debt)
13. [Recommended Refactoring](#13-recommended-refactoring)
14. [Final Project Status](#14-final-project-status)
15. [Project Context](#15-project-context)

---

## 1. PROJECT OVERVIEW

### What is MentorBridge?

MentorBridge is a **full-stack mentorship and knowledge-sharing platform** connecting students, seniors, alumni, and industry professionals. It functions as a Q&A community with networking, resume review, and gamification features.

### Problem It Solves

- **Knowledge Gap**: Students struggle to find relevant career guidance from experienced professionals
- **Network Isolation**: Lack of connection between current students and successful alumni
- **Resume Quality**: Students need expert feedback on resumes but lack access to reviewers
- **Community Fragmentation**: No centralized platform for college-specific mentorship

### Core Workflow

1. **Student** posts a query (public to college or targeted to specific roles)
2. **Seniors/Alumni/Mentors** from the same college respond with answers
3. **Student** marks best answer, **Mentor** earns reputation points
4. **Networking** allows students to connect with mentors for ongoing guidance
5. **Resume Review** enables students to get professional feedback
6. **Leaderboard** gamifies contributions and encourages participation

### User Roles

| Role | Code | Description | Capabilities |
|------|------|-------------|--------------|
| **Student** | `STUDENT` | Current student (not final year) | Ask queries, view leaderboard, connect with mentors, upload resume |
| **Senior Student** | `SENIOR_STUDENT` | Final year student | Answer queries from same college, guide juniors, earn reputation |
| **Alumni** | `ALUMNI` | Graduate/Industry professional | Mentor students, answer queries, review resumes, share experience |
| **Admin** | `ADMIN` | System administrator | Manage users, view/respond to feedback, platform oversight |

**Note**: The `MENTOR` role has been **removed** from the codebase. Alumni now serve the mentor function.

### Technology Stack

#### Backend
- **Framework**: Spring Boot 3.2.4
- **Language**: Java 17
- **ORM**: Spring Data JPA with Hibernate
- **Database**: MySQL 8
- **Security**: Spring Security 6.2.3 + JWT (jjwt 0.11.5)
- **Authentication**: OAuth2 (Google, GitHub) + Email/Password with OTP
- **Email**: Spring Boot Starter Mail (Gmail SMTP)
- **Build Tool**: Maven 3.8+
- **Utilities**: Lombok (reduce boilerplate)

#### Frontend
- **Framework**: React 18
- **Build Tool**: Vite 8.0.9
- **Routing**: React Router v7
- **Styling**: Tailwind CSS (utility-first)
- **Animation**: Framer Motion
- **Icons**: Lucide React, Material Symbols
- **HTTP Client**: Axios
- **State Management**: React Context API (AuthContext, HistoryContext, ThemeContext)

#### Database
- **MySQL 8** with UTF-8MB4 character set
- **Schema Management**: Hibernate auto-update (DDL-auto=update)
- **Connection Pool**: HikariCP (Spring Boot default)

### Overall Architecture

**Pattern**: Traditional **Three-Tier Architecture** (Presentation → Business → Data)

```
┌─────────────────────────────────────────────┐
│         Frontend (React + Vite)             │
│  - Pages (26 route components)              │
│  - Components (Layout, ProtectedRoute)      │
│  - Services (API clients)                   │
│  - Context (Auth, History, Theme)           │
└──────────────┬──────────────────────────────┘
               │ HTTP/REST + JWT
               ↓
┌─────────────────────────────────────────────┐
│      Backend (Spring Boot REST API)         │
│  Controllers (9 REST endpoints)             │
│      ↓                                       │
│  Services (Business Logic)                  │
│      ↓                                       │
│  Repositories (Spring Data JPA)             │
└──────────────┬──────────────────────────────┘
               │ JDBC
               ↓
┌─────────────────────────────────────────────┐
│          Database (MySQL 8)                 │
│  13 Tables + Junction Tables                │
└─────────────────────────────────────────────┘
```

**Communication Flow**:
1. Frontend sends HTTP requests with JWT token in Authorization header
2. Backend validates JWT, processes request through Service layer
3. Service layer executes business logic, calls Repository for data
4. Repository performs database operations via JPA/Hibernate
5. Response wrapped in `ApiResponse<T>` DTO and returned to frontend
6. Frontend unwraps ApiResponse and updates UI

---

## 2. CURRENT SYSTEM FLOW

### 2.1 Landing Page → Registration

```
USER LANDS ON HOMEPAGE (/)
    ↓
[Public LandingPage.jsx]
    - Hero section with CTA buttons
    - Features showcase
    - Testimonials (static)
    - Footer
    ↓
USER CLICKS "Get Started" / "Register"
    ↓
NAVIGATES TO /register
    ↓
[Register.jsx - Step 1: Basic Info]
    - Full Name, Username, Email, Password, Confirm Password
    - Client-side validation (8+ chars, uppercase, lowercase, number, special char)
    ↓
USER CLICKS "Next"
    ↓
[Register.jsx - Step 2: Role & Profile]
    - Select Role (STUDENT, SENIOR_STUDENT, ALUMNI)
    - If STUDENT/SENIOR_STUDENT: College, Graduation Year, Degree, Branch
    - If ALUMNI: College, Graduation Year, Company, Position, Experience
    - Client-side role-specific validation
    ↓
USER SUBMITS FORM
    ↓
POST /api/auth/register
    ↓
[Backend: AuthController.register()]
    ↓
[AuthServiceImpl.register()]
    1. Validates uniqueness (username, email)
    2. Validates role-specific fields
    3. Creates User entity:
       - emailVerified = FALSE
       - accountEnabled = FALSE
       - password = bcrypt hashed
    4. Saves user to database
    5. Generates 6-digit OTP (expires in 5 min)
    6. Sends verification email via EmailService (Gmail SMTP)
    7. Saves OTP to otp_verifications table
    ↓
RESPONSE: "Registration successful! Check your email for verification code"

    ↓
[Register.jsx shows OTP verification screen]
    - User enters 6-digit OTP
    - "Resend Code" button available
    ↓
USER ENTERS OTP AND CLICKS "Verify Email"
    ↓
POST /api/auth/verify-email {email, otp}
    ↓
[AuthServiceImpl.verifyEmail()]
    1. Calls OtpService.verifyOtp()
    2. Checks OTP validity (not expired, not used, attempts < 3)
    3. Marks OTP as used
    4. Updates User:
       - emailVerified = TRUE
       - accountEnabled = TRUE
    5. Saves user
    ↓
RESPONSE: "Email verified successfully! You can now log in."
    ↓
FRONTEND: Redirects to /login after 2 seconds
```

### 2.2 Login Flow

```
USER NAVIGATES TO /login
    ↓
[Login.jsx]
    - Username/Email input
    - Password input
    - "Remember Me" checkbox
    - "Forgot Password?" link
    - OAuth2 buttons (Google, GitHub) [DISABLED]
    ↓
USER ENTERS CREDENTIALS AND CLICKS "Sign In"
    ↓
POST /api/auth/login {usernameOrEmail, password}
    ↓
[AuthServiceImpl.login()]
    1. Finds user by username or email
    2. Checks emailVerified == TRUE (blocks if false)
    3. Checks accountEnabled == TRUE
    4. Checks accountLocked == FALSE
    5. Authenticates via Spring Security AuthenticationManager
    6. Updates lastLoginAt timestamp
    7. Generates JWT token with username and roles
    ↓
RESPONSE: {accessToken: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."}

    ↓
[Frontend: AuthContext.login()]
    1. Stores JWT in localStorage
    2. Fetches user profile (GET /api/users/profile)
    3. Stores user object in AuthContext state
    4. Redirects based on role:
       - ADMIN → /admin
       - Others → /dashboard
```

### 2.3 Dashboard Flow

```
USER LANDS ON /dashboard
    ↓
[ProtectedRoute checks authentication]
    - If no user: redirect to /login
    - If user exists: render Dashboard
    ↓
[Layout.jsx wraps the page]
    - Sidebar navigation (role-based menu items)
    - Header with notifications bell, profile dropdown
    - Main content area (Outlet for nested routes)
    ↓
[Dashboard.jsx renders]
    ↓
MAKES MULTIPLE API CALLS ON MOUNT:
    1. GET /api/users/dashboard-stats → {queriesPosted, queriesAnswered, connections, reputation}
    2. GET /api/queries/my → User's recent queries
    3. GET /api/notifications/unread-count → Badge count
    4. GET /api/users/network → Connection suggestions
    ↓
DISPLAYS:
    - Welcome message with user's name
    - Stats cards (queries, responses, connections, reputation)
    - Recent queries list
    - Quick action buttons (Ask Question, View Queries, Connect)
    - Upcoming features (Resume Review, Knowledge Base)
```

### 2.4 Query Feed Flow (College-Based)

```
USER CLICKS "Queries" IN SIDEBAR
    ↓
NAVIGATES TO /queries
    ↓
[QueryFeed.jsx]
    ↓
ON MOUNT: GET /api/queries/college
    ↓
[QueryController.getCollegeQueries(Authentication)]
    ↓
[QueryServiceImpl.getCollegeQueries(username)]
    1. Finds current user
    2. Gets user's college
    3. Queries database: WHERE query.college = user.college
    4. Maps to QueryDto with response counts, upvote status
    ↓
RESPONSE: List<QueryDto> (college-filtered queries)
    ↓
[Frontend renders]
    - Search bar (calls /api/queries/college/search?q=keyword)
    - Tabs: My College | Trending | Unanswered | Mine | Alumni | Seniors
    - Tag chips (extracted from query tags)
    - Query cards showing:
      * Student name, avatar, time ago
      * Title, content preview
      * Tags
      * Status badge (OPEN, RESOLVED, CLOSED)
      * Upvote count, response count
      * "Trending" badge if isPopular
    ↓
USER CLICKS "Ask a Question"
    ↓
[PostQueryModal - 3 Steps]
    STEP 1: Write
        - Title, Content, Tags
    STEP 2: Target Audience
        - Select roles (SENIOR_STUDENT, ALUMNI)
        - Optional filters: college, company, industry, min reputation
        - Recipient limit slider (1-15)
    STEP 3: Select Recipients
        - Searches for matching users (GET /api/users/experts)
        - Checkbox selection (max 15)
    ↓
POST /api/queries
{
    title, content, tags,
    targetRoles: ["SENIOR_STUDENT", "ALUMNI"],
    assignedToIds: [3, 7, 12],
    isPrivate: false  // All queries now public within college
}

    ↓
[QueryServiceImpl.createQuery()]
    1. Gets current user
    2. Validates user role (STUDENT, SENIOR_STUDENT, ALUMNI can post)
    3. Auto-populates college field from user.college
    4. Creates Query entity (status=OPEN)
    5. If assignedToIds provided: sends notifications
    6. Saves to database
    ↓
RESPONSE: QueryDto
    ↓
FRONTEND: Closes modal, shows success message, refreshes feed
```

### 2.5 Query Detail & Response Flow

```
USER CLICKS A QUERY CARD
    ↓
NAVIGATES TO /query/:id
    ↓
[QueryDetail.jsx]
    ↓
GET /api/queries/:id
    ↓
[QueryServiceImpl.getQueryById(id, username)]
    1. Finds query by ID
    2. Validates access: user must be from same college
    3. Loads query with responses
    4. Checks if current user can respond:
       - User role must be SENIOR_STUDENT or ALUMNI
       - User college must match query college
       - User cannot respond to own query
    5. Maps to QueryDto with canRespond flag
    ↓
RESPONSE: QueryDto with responses[]
    ↓
[Frontend renders]
    - Query details (title, content, tags, status, upvote count)
    - Student info (name, college, role)
    - Response count
    - All responses with:
      * Mentor name, company, role badge
      * Response content
      * "Best Answer" badge if marked
      * Rating (if student marked best)
    ↓
IF USER CAN RESPOND:
    - Show response textarea
    - User writes response
    - Clicks "Submit Response"

    ↓
POST /api/queries/:id/responses {content}
    ↓
[QueryServiceImpl.submitResponse()]
    1. Validates user is SENIOR_STUDENT or ALUMNI
    2. Validates user college matches query college
    3. Validates user != query author
    4. Creates Response entity
    5. Increments query response count
    6. Creates notification for query author
    7. Awards reputation points to responder (+5 points)
    8. Saves response
    ↓
RESPONSE: ResponseDto
    ↓
FRONTEND: Adds response to UI, shows success message
    ↓
IF QUERY AUTHOR:
    - Can mark response as "Best Answer"
    - PUT /api/queries/responses/:id/best
    - Awards bonus reputation (+15 points total)
    - Updates response.isBestAnswer = TRUE
    - Sends notification to responder
```

### 2.6 Networking Flow

```
USER CLICKS "Networking" IN SIDEBAR
    ↓
NAVIGATES TO /networking
    ↓
[Networking.jsx]
    ↓
MAKES MULTIPLE API CALLS:
    1. GET /api/users/network → Connection suggestions
    2. GET /api/users/connections → Existing connections
    3. GET /api/connections/pending → Pending requests
    ↓
DISPLAYS:
    - Tabs: Suggested | Connected | Requests
    - Search/Filter by role, college, company
    - User cards showing:
      * Profile picture, name, role badge
      * College, company, position
      * Reputation points
      * "Connect" button or connection status

    ↓
USER CLICKS "Connect" ON A USER
    ↓
POST /api/connections/request {receiverId}
    ↓
[ConnectionService.sendRequest()]
    1. Validates requester != receiver
    2. Checks if connection already exists
    3. Creates Connection entity (status=PENDING)
    4. Sends notification to receiver
    5. Saves connection
    ↓
RESPONSE: ConnectionDto
    ↓
FRONTEND: Updates button to "Request Sent"
    ↓
RECEIVER GETS NOTIFICATION
    ↓
RECEIVER NAVIGATES TO /connections
    ↓
SEES PENDING REQUEST
    ↓
CLICKS "Accept" OR "Reject"
    ↓
PUT /api/connections/:id/accept OR /reject
    ↓
[ConnectionService.acceptRequest() / rejectRequest()]
    1. Validates receiver is current user
    2. Updates status to ACCEPTED or REJECTED
    3. If accepted: sends notification to requester
    4. Awards reputation (+2 points for new connection)
    ↓
BOTH USERS NOW CONNECTED
```

### 2.7 Notifications Flow

```
USER CLICKS BELL ICON IN HEADER
    ↓
NAVIGATES TO /notifications
    ↓
[Notifications.jsx]
    ↓
GET /api/notifications
    ↓
[NotificationService.getAllNotifications(username)]
    1. Finds all notifications for current user
    2. Sorts by createdAt DESC
    3. Maps to NotificationDto
    ↓
RESPONSE: List<NotificationDto>

    ↓
DISPLAYS:
    - Unread notifications (highlighted)
    - Notification cards showing:
      * Actor avatar and name
      * Notification message
      * Time ago
      * Action button (e.g., "View Query")
    - "Mark All as Read" button
    ↓
USER CLICKS A NOTIFICATION
    ↓
PUT /api/notifications/:id/read
    ↓
[NotificationService.markAsRead()]
    1. Updates isRead = TRUE
    2. Saves notification
    ↓
FRONTEND: Navigates to actionUrl (e.g., /query/42)
```

### 2.8 Profile Management Flow

```
USER CLICKS PROFILE ICON → "Profile"
    ↓
NAVIGATES TO /profile
    ↓
[ProfilePage.jsx]
    ↓
DISPLAYS:
    - Profile picture (upload button)
    - Full name, username, email
    - Role badge
    - College, graduation year
    - Company, position (if alumni)
    - Bio, achievements, LinkedIn
    - Reputation points
    - Stats: Queries posted, responses given, connections
    - "Edit Profile" button
    ↓
USER CLICKS "Edit Profile"
    ↓
FORM OPENS WITH PRE-FILLED DATA
    ↓
USER UPDATES FIELDS AND CLICKS "Save"
    ↓
PUT /api/users/profile {fullName, bio, college, ...}
    ↓
[UserServiceImpl.updateProfile()]
    1. Validates role-specific fields
    2. Updates allowed fields (cannot change email, username)
    3. Saves user
    ↓
RESPONSE: UserDto
    ↓
FRONTEND: Updates profile display, shows success message
```

### 2.9 Leaderboard Flow

```
USER CLICKS "Leaderboard" IN SIDEBAR
    ↓
NAVIGATES TO /leaderboard
    ↓
[Leaderboard.jsx]
    ↓
GET /api/users/leaderboard?limit=50
    ↓
[UserServiceImpl.getLeaderboard()]
    1. Queries users ordered by reputationPoints DESC
    2. Limits to top N users
    3. Maps to UserDto (includes rank)
    ↓
RESPONSE: List<UserDto>
    ↓
DISPLAYS:
    - Ranking list with:
      * Rank number (#1, #2, etc.)
      * Profile picture
      * Name, role badge
      * College, company
      * Reputation points
      * "View Profile" button
    - Current user's rank (if not in top 50)
```

### 2.10 Admin Panel Flow

```
ADMIN USER LOGS IN
    ↓
NAVIGATES TO /admin
    ↓
[AdminPanel.jsx]
    ↓
MAKES MULTIPLE API CALLS:
    1. GET /api/users/admin/stats → Platform statistics
    2. GET /api/users/admin/all → All users list
    3. GET /api/feedback → All feedback submissions
    4. GET /api/feedback/unreviewed → Unreviewed feedback count
    ↓
DISPLAYS TABS:
    - Overview: Stats cards (total users, queries, responses, feedback)
    - Users: Table with user list
      * Name, email, role, college, account status
      * Actions: Lock/Unlock, Enable/Disable, View Profile
    - Feedback: List of user feedback
      * Name, email, category, rating, message
      * Status: Reviewed / Unreviewed
      * "Respond" button
    - Queries: All queries across platform
