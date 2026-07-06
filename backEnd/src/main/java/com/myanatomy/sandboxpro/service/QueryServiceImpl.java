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
                .student(student)
                .college(studentCollege) // Auto-set from student's college
                .status(QueryStatus.OPEN)
                .targetRole(queryDto.getTargetRole())
                .targetRoles(resolvedTargetRoles)
                .popularCount(1)
                .isPopular(false)
                .satisfiedWithCommunityAnswer(false);

        // Single assignedToId (legacy) takes priority; otherwise use first of assignedToIds
        Long singleAssignedId = queryDto.getAssignedToId();
        if (singleAssignedId == null && queryDto.getAssignedToIds() != null && !queryDto.getAssignedToIds().isEmpty()) {
            singleAssignedId = queryDto.getAssignedToIds().get(0);
        }
        if (singleAssignedId != null) {
            User assignedTo = userRepository.findById(singleAssignedId)
                    .orElseThrow(() -> new AppException("Assigned user not found"));
            builder.assignedTo(assignedTo);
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
        if (savedQuery.getAssignedTo() != null) {
            notificationService.createPrivateQueryNotification(
                    savedQuery.getAssignedTo(), student,
                    savedQuery.getId(), savedQuery.getTitle());
        }

        // Notify additional recipients (assignedToIds beyond the first)
        if (queryDto.getAssignedToIds() != null && queryDto.getAssignedToIds().size() > 1) {
            for (int i = 1; i < queryDto.getAssignedToIds().size(); i++) {
                Long recipientId = queryDto.getAssignedToIds().get(i);
                userRepository.findById(recipientId).ifPresent(recipient ->
                    notificationService.createQueryAssignedNotification(
                            recipient, student, savedQuery.getId(), savedQuery.getTitle())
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
    public QueryDto getQueryById(Long id, String username) {
        Query query = queryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        
        // Verify user has access to this query (same college)
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Allow access if: same college, or user is admin, or user is the query author
        if (!query.getCollege().equals(user.getCollege()) && 
            user.getUserRole() != UserRole.ADMIN && 
            !query.getStudent().getId().equals(user.getId())) {
            throw new AppException("Access denied: Query is from a different college", HttpStatus.FORBIDDEN);
        }
        
        return mapToQueryDto(query);
    }

    @Override
    public List<QueryDto> getMyQueries(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return queryRepository.findByStudentOrderByCreatedAtDesc(student).stream()
                .map(this::mapToQueryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QueryDto> getAssignedQueries(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return queryRepository.findByAssignedToOrderByCreatedAtDesc(user).stream()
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
    public ResponseDto submitResponse(Long queryId, ResponseDto responseDto, String mentorUsername) {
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
        if (query.getStudent().getId().equals(mentor.getId())) {
            throw new AppException(
                "You cannot respond to your own query", 
                HttpStatus.BAD_REQUEST
            );
        }

        Response response = Response.builder()
                .content(responseDto.getContent())
                .query(query)
                .mentor(mentor)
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
        if (!query.getStudent().getId().equals(mentor.getId())) {
            notificationService.createResponseNotification(
                    query.getStudent(), mentor, query.getId(), query.getTitle());
        }

        return mapToResponseDto(savedResponse);
    }

    @Override
    @Transactional
    public void markAsBestAnswer(Long responseId, String studentUsername) {
        Response response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        if (!response.getQuery().getStudent().getUsername().equals(studentUsername)) {
            throw new AppException("Only the student who asked the query can mark the best answer");
        }

        response.setIsBestAnswer(true);
        response.getQuery().setStatus(QueryStatus.RESOLVED);

        // Award mentor points for best answer (+10 points)
        User mentor = response.getMentor();
        if (mentor.getUserRole() == UserRole.SENIOR_STUDENT || mentor.getUserRole() == UserRole.ALUMNI) {
            mentorLevelService.awardMentorPoints(
                mentor,
                com.myanatomy.sandboxpro.model.MentorActivity.ActivityType.BEST_ANSWER,
                10,
                response.getQuery().getId(),
                "Best answer for query: " + response.getQuery().getTitle()
            );
        }

        // Legacy reputation system (deprecated)
        mentor.setReputationPoints(mentor.getReputationPoints() + 50);

        responseRepository.save(response);
        queryRepository.save(response.getQuery());
        userRepository.save(mentor);

        // Notify the responder their answer was marked best
        User student = response.getQuery().getStudent();
        notificationService.createBestAnswerNotification(
                mentor, student, response.getQuery().getId(), response.getQuery().getTitle());
    }

    @Override
    @Transactional
    public void rateResponse(Long responseId, Integer rating) {
        Response response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));
        
        // Award mentor points if student likes the response (rating 4 or 5)
        User mentor = response.getMentor();
        if (rating >= 4 && (mentor.getUserRole() == UserRole.SENIOR_STUDENT || mentor.getUserRole() == UserRole.ALUMNI)) {
            mentorLevelService.awardMentorPoints(
                mentor,
                com.myanatomy.sandboxpro.model.MentorActivity.ActivityType.RESPONSE_LIKED,
                5,
                response.getQuery().getId(),
                "Response liked (rating: " + rating + ")"
            );
        }
        
        response.setRating(rating);
        responseRepository.save(response);
    }

    @Override
    @Transactional
    public void markSatisfiedWithCommunityAnswer(Long queryId, String studentUsername) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));

        if (!query.getStudent().getUsername().equals(studentUsername)) {
            throw new AppException("Only the query author can mark satisfaction");
        }

        query.setSatisfiedWithCommunityAnswer(true);
        query.setStatus(QueryStatus.RESOLVED);
        queryRepository.save(query);
    }

    @Override
    @Transactional
    public void resendQueryToExpert(Long queryId, Long expertId, String studentUsername) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));

        if (!query.getStudent().getUsername().equals(studentUsername)) {
            throw new AppException("Only the query author can reassign the query");
        }

        User expert = userRepository.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        query.setAssignedTo(expert);
        query.setSatisfiedWithCommunityAnswer(false);
        query.setStatus(QueryStatus.OPEN);
        queryRepository.save(query);

        // Notify the expert
        User student = query.getStudent();
        notificationService.createQueryAssignedNotification(
                expert, student, query.getId(), query.getTitle());
    }

    @Override
    @Transactional
    public QueryDto toggleUpvote(Long queryId, String username) {
        Query query = queryRepository.findById(queryId)
                .orElseThrow(() -> new RuntimeException("Query not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String ids = query.getUpvotedByIds() != null ? query.getUpvotedByIds() : "";
        String userId = String.valueOf(user.getId());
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
        int responseCount = query.getResponses() != null ? query.getResponses().size() : 0;
        int upvotes = query.getUpvoteCount() != null ? query.getUpvoteCount() : 0;
        boolean hasUpvoted = false;
        if (currentUser != null && query.getUpvotedByIds() != null) {
            String uid = String.valueOf(currentUser.getId());
            String ids = query.getUpvotedByIds();
            hasUpvoted = ids.contains("," + uid + ",") ||
                    ids.startsWith(uid + ",") ||
                    ids.endsWith("," + uid) ||
                    ids.equals(uid);
        }
        return QueryDto.builder()
                .id(query.getId())
                .title(query.getTitle())
                .content(query.getContent())
                .tags(query.getTags())
                .college(query.getCollege())
                .status(query.getStatus())
                .studentId(query.getStudent().getId())
                .studentName(query.getStudent().getFullName())
                .studentProfilePicture(query.getStudent().getProfilePicture())
                .assignedToId(query.getAssignedTo() != null ? query.getAssignedTo().getId() : null)
                .assignedToName(query.getAssignedTo() != null ? query.getAssignedTo().getFullName() : null)
                .targetRole(query.getTargetRole())
                .targetRoles(query.getTargetRoles())
                .popularCount(query.getPopularCount())
                .isPopular(query.getIsPopular())
                .upvoteCount(upvotes)
                .hasUpvoted(hasUpvoted)
                .satisfiedWithCommunityAnswer(query.getSatisfiedWithCommunityAnswer())
                .createdAt(query.getCreatedAt())
                .responseCount(responseCount)
                .responses(query.getResponses() != null ?
                        query.getResponses().stream().map(this::mapToResponseDto).collect(Collectors.toList()) : null)
                .build();
    }

    private ResponseDto mapToResponseDto(Response response) {
        User mentor = response.getMentor();
        String mentorRole = mentor.getUserRole() != null ? mentor.getUserRole().name() : null;
        String mentorCompany = mentor.getCurrentCompany();

        return ResponseDto.builder()
                .id(response.getId())
                .content(response.getContent())
                .queryId(response.getQuery().getId())
                .mentorId(mentor.getId())
                .mentorName(mentor.getFullName())
                .mentorProfilePicture(mentor.getProfilePicture())
                .mentorRole(mentorRole)
                .mentorCompany(mentorCompany)
                .isBestAnswer(response.getIsBestAnswer())
                .rating(response.getRating())
                .isCommunityResponse(response.getIsCommunityResponse())
                .createdAt(response.getCreatedAt())
                .build();
    }
}
