package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.QueryDto;
import com.myanatomy.sandboxpro.dto.ResponseDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.Query;
import com.myanatomy.sandboxpro.model.QueryStatus;
import com.myanatomy.sandboxpro.model.Response;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.QueryRepository;
import com.myanatomy.sandboxpro.repository.ResponseRepository;
import com.myanatomy.sandboxpro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QueryServiceImpl implements QueryService {

    private static final int POPULAR_THRESHOLD = 10;

    @Autowired
    private QueryRepository queryRepository;

    @Autowired
    private ResponseRepository responseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private MentorLevelService mentorLevelService;

    @Override
    @Transactional
    public QueryDto createQuery(QueryDto queryDto, String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Auto-populate college from student
        String studentCollege = student.getCollege();
        if (studentCollege == null || studentCollege.isBlank()) {
            throw new AppException("Student must have a college assigned to create queries");
        }

        // Resolve targetRoles: frontend sends targetRoleList (List<String>)
        // Store as comma-separated string in targetRoles column
        String resolvedTargetRoles = null;
        if (queryDto.getTargetRoleList() != null && !queryDto.getTargetRoleList().isEmpty()) {
            resolvedTargetRoles = String.join(",", queryDto.getTargetRoleList());
        } else if (queryDto.getTargetRoles() != null && !queryDto.getTargetRoles().isBlank()) {
            resolvedTargetRoles = queryDto.getTargetRoles();
        }

        Query.QueryBuilder builder = Query.builder()
                .title(queryDto.getTitle())
                .content(queryDto.getContent())
                .tags(queryDto.getTags())
                .studentId(student.getId())
                .college(studentCollege) // Auto-set from student's college
                .status(QueryStatus.OPEN)
                .targetRole(queryDto.getTargetRole())
                .targetRoles(resolvedTargetRoles)
                .popularCount(1)
                .isPopular(false)
                .satisfiedWithCommunityAnswer(false);

        // Single assignedToId (legacy) takes priority; otherwise use first of assignedToIds
        String singleAssignedId = queryDto.getAssignedToId();
        if (singleAssignedId == null && queryDto.getAssignedToIds() != null && !queryDto.getAssignedToIds().isEmpty()) {
            singleAssignedId = queryDto.getAssignedToIds().get(0);
        }
        if (singleAssignedId != null) {
            User assignedTo = userRepository.findById(singleAssignedId)
                    .orElseThrow(() -> new AppException("Assigned user not found"));
            builder.assignedToId(assignedTo.getId());
        }

        Query query = builder.build();

        // Popularity check - queries are public within college
        if (queryDto.getTags() != null && !queryDto.getTags().isBlank()) {
            String[] tagArray = queryDto.getTags().split(",");
            for (String tag : tagArray) {
                long count = queryRepository.countByTagsContaining(tag.trim());
                if (count >= POPULAR_THRESHOLD - 1) {
                    query.setIsPopular(true);
                    query.setPopularCount((int) count + 1);
                    break;
                }
            }
        }

        Query savedQuery = queryRepository.save(query);

        // Notify the single assigned user (if any)
        if (savedQuery.getAssignedToId() != null) {
            notificationService.createPrivateQueryNotification(
                    savedQuery.getAssignedToId(), student.getId(),
                    savedQuery.getId(), savedQuery.getTitle());
        }

        // Notify additional recipients (assignedToIds beyond the first)
        if (queryDto.getAssignedToIds() != null && queryDto.getAssignedToIds().size() > 1) {
            for (int i = 1; i < queryDto.getAssignedToIds().size(); i++) {
                String recipientId = queryDto.getAssignedToIds().get(i);
                userRepository.findById(recipientId).ifPresent(recipient ->
                    notificationService.createQueryAssignedNotification(
                            recipientId, student.getId(), savedQuery.getId(), savedQuery.getTitle())
                );
            }
        }

        return mapToQueryDto(savedQuery);
    }

    @Override
    public List<QueryDto> getAllQueries() {
        // Admin only - returns all queries globally
        return queryRepository.findAll().stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getPopularQueries() {
        return queryRepository.findByIsPopularTrueOrderByPopularCountDesc().stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getQueriesByTag(String tag) {
        return queryRepository.findByTagsContainingOrderByCreatedAtDesc(tag).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public QueryDto getQueryById(String id, String username) {
        Query query = queryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        
        // Verify user has access to this query (same college)
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Allow access if: same college, or user is admin, or user is the query author
        if (!query.getCollege().equals(user.getCollege()) && 
            user.getUserRole() != UserRole.ADMIN && 
            !query.getStudentId().equals(user.getId())) {
            throw new AppException("Access denied: Query is from a different college", HttpStatus.FORBIDDEN);
        }
        
        return mapToQueryDto(query);
    }

    @Override
    public List<QueryDto> getMyQueries(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return queryRepository.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getAssignedQueries(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return queryRepository.findByAssignedToIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getQueriesForRole(UserRole role) {
        return queryRepository.findByTargetRoleOrderByCreatedAtDesc(role).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getUnresolvedQueries() {
        // Admin only - returns all unresolved queries globally
        return queryRepository.findByStatusOrderByCreatedAtDesc(QueryStatus.OPEN).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════════
    // COLLEGE-BASED QUERY OPERATIONS (Primary - Microservice Pattern)
    // ═══════════════════════════════════════════════════════════════

    @Override
    public List<QueryDto> getCollegeQueries(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String college = user.getCollege();
        if (college == null || college.isBlank()) {
            throw new AppException("User must have a college assigned");
        }
        
        return queryRepository.findByCollegeOrderByCreatedAtDesc(college).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> searchCollegeQueries(String username, String keyword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String college = user.getCollege();
        if (college == null || college.isBlank()) {
            throw new AppException("User must have a college assigned");
        }
        
        return queryRepository.searchByCollegeAndKeyword(college, keyword).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getPopularCollegeQueries(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String college = user.getCollege();
        if (college == null || college.isBlank()) {
            throw new AppException("User must have a college assigned");
        }
        
        return queryRepository.findByCollegeAndIsPopularTrueOrderByPopularCountDesc(college).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getCollegeQueriesByStatus(String username, String status) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String college = user.getCollege();
        if (college == null || college.isBlank()) {
            throw new AppException("User must have a college assigned");
        }
        
        QueryStatus queryStatus;
        try {
            queryStatus = QueryStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException("Invalid query status: " + status);
        }
        
        return queryRepository.findByCollegeAndStatusOrderByCreatedAtDesc(college, queryStatus).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ResponseDto submitResponse(String queryId, ResponseDto responseDto, String mentorUsername) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));

        User mentor = userRepository.findByUsername(mentorUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // VALIDATION 1: Only SENIOR_STUDENT and ALUMNI can reply to queries
        if (mentor.getUserRole() != UserRole.SENIOR_STUDENT && 
            mentor.getUserRole() != UserRole.ALUMNI && 
            mentor.getUserRole() != UserRole.ADMIN) {
            throw new AppException(
                "Only SENIOR_STUDENT and ALUMNI from the same college can respond to queries", 
                HttpStatus.FORBIDDEN
            );
        }

        // VALIDATION 2: Responder must be from the same college as the query
        if (!query.getCollege().equals(mentor.getCollege()) && mentor.getUserRole() != UserRole.ADMIN) {
            throw new AppException(
                "You can only respond to queries from your own college", 
                HttpStatus.FORBIDDEN
            );
        }

        // VALIDATION 3: Students cannot reply to their own queries (optional but recommended)
        if (query.getStudentId().equals(mentor.getId())) {
            throw new AppException(
                "You cannot respond to your own query", 
                HttpStatus.BAD_REQUEST
            );
        }

        Response response = Response.builder()
                .content(responseDto.getContent())
                .queryId(query.getId())
                .mentorId(mentor.getId())
                .isCommunityResponse(responseDto.getIsCommunityResponse() != null
                        ? responseDto.getIsCommunityResponse() : false)
                .build();

        Response savedResponse = responseRepository.save(response);

        // Award mentor points for answering (+5 points)
        if (mentor.getUserRole() == UserRole.SENIOR_STUDENT || mentor.getUserRole() == UserRole.ALUMNI) {
            mentorLevelService.awardMentorPoints(
                mentor,
                com.myanatomy.sandboxpro.model.MentorActivity.ActivityType.QUERY_ANSWERED,
                5,
                queryId,
                "Answered query: " + query.getTitle()
            );
            
            // Award daily active bonus
            mentorLevelService.awardDailyActiveBonus(mentor);
        }

        // Legacy reputation system (deprecated)
        mentor.setReputationPoints(mentor.getReputationPoints() + 5);
        userRepository.save(mentor);

        // Notify the query author that they got a response
        if (!query.getStudentId().equals(mentor.getId())) {
            notificationService.createResponseNotification(
                    query.getStudentId(), mentor.getId(), query.getId(), query.getTitle());
        }

        return mapToResponseDto(savedResponse);
    }

    @Override
    @Transactional
    public void markAsBestAnswer(String responseId, String studentUsername) {
        Response response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        Query query = queryRepository.findById(response.getQueryId())
                .orElseThrow(() -> new RuntimeException("Query not found"));
        
        User student = userRepository.findById(query.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getUsername().equals(studentUsername)) {
            throw new AppException("Only the student who asked the query can mark the best answer");
        }

        response.setIsBestAnswer(true);
        query.setStatus(QueryStatus.RESOLVED);

        // Award mentor points for best answer (+10 points)
        User mentor = userRepository.findById(response.getMentorId())
                .orElseThrow(() -> new RuntimeException("Mentor not found"));
        
        if (mentor.getUserRole() == UserRole.SENIOR_STUDENT || mentor.getUserRole() == UserRole.ALUMNI) {
            mentorLevelService.awardMentorPoints(
                mentor,
                com.myanatomy.sandboxpro.model.MentorActivity.ActivityType.BEST_ANSWER,
                10,
                query.getId(),
                "Best answer for query: " + query.getTitle()
            );
        }

        // Legacy reputation system (deprecated)
        mentor.setReputationPoints(mentor.getReputationPoints() + 50);

        responseRepository.save(response);
        queryRepository.save(query);
        userRepository.save(mentor);

        // Notify the responder their answer was marked best
        notificationService.createBestAnswerNotification(
                mentor.getId(), student.getId(), query.getId(), query.getTitle());
    }

    @Override
    @Transactional
    public void rateResponse(String responseId, Integer rating) {
        Response response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));
        
        // Award mentor points if student likes the response (rating 4 or 5)
        User mentor = userRepository.findById(response.getMentorId())
                .orElseThrow(() -> new RuntimeException("Mentor not found"));
        
        if (rating >= 4 && (mentor.getUserRole() == UserRole.SENIOR_STUDENT || mentor.getUserRole() == UserRole.ALUMNI)) {
            mentorLevelService.awardMentorPoints(
                mentor,
                com.myanatomy.sandboxpro.model.MentorActivity.ActivityType.RESPONSE_LIKED,
                5,
                response.getQueryId(),
                "Response liked (rating: " + rating + ")"
            );
        }
        
        response.setRating(rating);
        responseRepository.save(response);
    }

    @Override
    @Transactional
    public void markSatisfiedWithCommunityAnswer(String queryId, String studentUsername) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));

        User student = userRepository.findById(query.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getUsername().equals(studentUsername)) {
            throw new AppException("Only the query author can mark satisfaction");
        }

        query.setSatisfiedWithCommunityAnswer(true);
        query.setStatus(QueryStatus.RESOLVED);
        queryRepository.save(query);
    }

    @Override
    @Transactional
    public void resendQueryToExpert(String queryId, String expertId, String studentUsername) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));

        User student = userRepository.findById(query.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getUsername().equals(studentUsername)) {
            throw new AppException("Only the query author can reassign the query");
        }

        User expert = userRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        query.setAssignedToId(expert.getId());
        query.setSatisfiedWithCommunityAnswer(false);
        query.setStatus(QueryStatus.OPEN);
        queryRepository.save(query);

        // Notify the expert
        notificationService.createQueryAssignedNotification(
                expert.getId(), student.getId(), query.getId(), query.getTitle());
    }

    @Override
    @Transactional
    public QueryDto toggleUpvote(String queryId, String username) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String ids = query.getUpvotedByIds() != null ? query.getUpvotedByIds() : "";
        String userId = user.getId(); // Already a String in MongoDB
        boolean alreadyUpvoted = ids.contains("," + userId + ",") ||
                ids.startsWith(userId + ",") ||
                ids.endsWith("," + userId) ||
                ids.equals(userId);

        if (alreadyUpvoted) {
            // Remove upvote
            String updated = java.util.Arrays.stream(ids.split(","))
                    .filter(s -> !s.trim().equals(userId))
                    .collect(java.util.stream.Collectors.joining(","));
            query.setUpvotedByIds(updated.isBlank() ? null : updated);
            query.setUpvoteCount(Math.max(0, (query.getUpvoteCount() != null ? query.getUpvoteCount() : 0) - 1));
        } else {
            // Add upvote
            query.setUpvotedByIds(ids.isBlank() ? userId : ids + "," + userId);
            query.setUpvoteCount((query.getUpvoteCount() != null ? query.getUpvoteCount() : 0) + 1);
        }
        return mapToQueryDtoForUser(queryRepository.save(query), user);
    }

    private QueryDto mapToQueryDto(Query query) {
        return mapToQueryDtoForUser(query, null);
    }

    private QueryDto mapToQueryDtoForUser(Query query, User currentUser) {
        // Count responses from repository
        int responseCount = (int) responseRepository.countByQueryId(query.getId());
        int upvotes = query.getUpvoteCount() != null ? query.getUpvoteCount() : 0;
        boolean hasUpvoted = false;
        if (currentUser != null && query.getUpvotedByIds() != null) {
            String uid = currentUser.getId(); // Already a String in MongoDB
            String ids = query.getUpvotedByIds();
            hasUpvoted = ids.contains("," + uid + ",") ||
                    ids.startsWith(uid + ",") ||
                    ids.endsWith("," + uid) ||
                    ids.equals(uid);
        }
        
        // Fetch student details
        User student = userRepository.findById(query.getStudentId())
                .orElse(null);
        
        // Fetch assignedTo details if present
        User assignedTo = null;
        if (query.getAssignedToId() != null) {
            assignedTo = userRepository.findById(query.getAssignedToId())
                    .orElse(null);
        }
        
        // Fetch responses
        List<Response> responses = responseRepository.findByQueryIdOrderByCreatedAtAsc(query.getId());
        
        return QueryDto.builder()
                .id(query.getId())
                .title(query.getTitle())
                .content(query.getContent())
                .tags(query.getTags())
                .college(query.getCollege())
                .status(query.getStatus())
                .studentId(student != null ? student.getId() : null)
                .studentName(student != null ? student.getFullName() : null)
                .studentProfilePicture(student != null ? student.getProfilePicture() : null)
                .assignedToId(assignedTo != null ? assignedTo.getId() : null)
                .assignedToName(assignedTo != null ? assignedTo.getFullName() : null)
                .targetRole(query.getTargetRole())
                .targetRoles(query.getTargetRoles())
                .popularCount(query.getPopularCount())
                .isPopular(query.getIsPopular())
                .upvoteCount(upvotes)
                .hasUpvoted(hasUpvoted)
                .satisfiedWithCommunityAnswer(query.getSatisfiedWithCommunityAnswer())
                .createdAt(query.getCreatedAt())
                .responseCount(responseCount)
                .responses(responses != null ?
                        responses.stream().map(this::mapToResponseDto).collect(Collectors.toList()) : null)
                .build();
    }

    private ResponseDto mapToResponseDto(Response response) {
        User mentor = userRepository.findById(response.getMentorId())
                .orElse(null);
        
        String mentorRole = mentor != null && mentor.getUserRole() != null ? mentor.getUserRole().name() : null;
        String mentorCompany = mentor != null ? mentor.getCurrentCompany() : null;

        return ResponseDto.builder()
                .id(response.getId())
                .content(response.getContent())
                .queryId(response.getQueryId())
                .mentorId(mentor != null ? mentor.getId() : null)
                .mentorName(mentor != null ? mentor.getFullName() : null)
                .mentorProfilePicture(mentor != null ? mentor.getProfilePicture() : null)
                .mentorRole(mentorRole)
                .mentorCompany(mentorCompany)
                .isBestAnswer(response.getIsBestAnswer())
                .rating(response.getRating())
                .isCommunityResponse(response.getIsCommunityResponse())
                .createdAt(response.getCreatedAt())
                .build();
    }
}
