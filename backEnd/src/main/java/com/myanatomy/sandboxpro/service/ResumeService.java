package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.ResumeCommentDto;
import com.myanatomy.sandboxpro.dto.ResumeDto;
import com.myanatomy.sandboxpro.dto.ResumeReviewDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.*;
import com.myanatomy.sandboxpro.model.Resume.ResumeStatus;
import com.myanatomy.sandboxpro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeReviewRepository reviewRepository;
    private final ResumeCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Value("${app.resume.upload-dir:uploads/resumes}")
    private String uploadDir;

    // ── Upload ────────────────────────────────────────────────────────────────

    @Transactional
    public ResumeDto uploadResume(MultipartFile file, String title, String username) throws IOException {
        User owner = findUser(username);

        if (file.isEmpty()) throw new AppException("File is empty", HttpStatus.BAD_REQUEST);
        if (!isPdf(file)) throw new AppException("Only PDF files are supported", HttpStatus.BAD_REQUEST);
        if (file.getSize() > 5 * 1024 * 1024) throw new AppException("File size must be under 5MB", HttpStatus.BAD_REQUEST);

        // Ensure upload directory exists
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        String storedName = UUID.randomUUID() + ".pdf";
        Path filePath = uploadPath.resolve(storedName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        Resume resume = Resume.builder()
                .ownerId(owner.getId())
                .originalFileName(file.getOriginalFilename())
                .storedFileName(storedName)
                .filePath(filePath.toString())
                .fileSizeBytes(file.getSize())
                .title(title != null && !title.isBlank() ? title : file.getOriginalFilename())
                .status(ResumeStatus.ACTIVE)
                .visibleToRoles("ALUMNI,MENTOR")
                .reviewRequestOpen(false)
                .build();

        Resume saved = resumeRepository.save(resume);
        log.info("Resume uploaded by {} — {}", username, storedName);
        return toDto(saved, false);
    }

    // ── My Resumes ────────────────────────────────────────────────────────────

    public List<ResumeDto> getMyResumes(String username) {
        User owner = findUser(username);
        return resumeRepository.findByOwnerIdAndStatusNotOrderByUploadedAtDesc(owner.getId(), ResumeStatus.DELETED)
                .stream().map(r -> toDto(r, false)).collect(Collectors.toList());
    }

    public ResumeDto getResumeById(String id, String username) {
        Resume resume = findResume(id);
        User requester = findUser(username);
        assertCanView(resume, requester);
        return toDto(resume, true);
    }

    // ── Update settings ───────────────────────────────────────────────────────

    @Transactional
    public ResumeDto updateResumeSettings(String id, String title, String visibleToRoles,
                                           String visibleToUserIds, Boolean reviewRequestOpen,
                                           String reviewNote, String username) {
        Resume resume = findResume(id);
        assertOwner(resume, username);

        if (title != null && !title.isBlank()) resume.setTitle(title);
        if (visibleToRoles != null) resume.setVisibleToRoles(visibleToRoles);
        if (visibleToUserIds != null) resume.setVisibleToUserIds(visibleToUserIds);
        if (reviewRequestOpen != null) resume.setReviewRequestOpen(reviewRequestOpen);
        if (reviewNote != null) resume.setReviewNote(reviewNote);

        return toDto(resumeRepository.save(resume), false);
    }

    @Transactional
    public ResumeDto archiveResume(String id, String username) {
        Resume resume = findResume(id);
        assertOwner(resume, username);
        resume.setStatus(ResumeStatus.ARCHIVED);
        resume.setReviewRequestOpen(false);
        return toDto(resumeRepository.save(resume), false);
    }

    @Transactional
    public ResumeDto restoreResume(String id, String username) {
        Resume resume = findResume(id);
        assertOwner(resume, username);
        resume.setStatus(ResumeStatus.ACTIVE);
        return toDto(resumeRepository.save(resume), false);
    }

    @Transactional
    public void deleteResume(String id, String username) throws IOException {
        Resume resume = findResume(id);
        assertOwner(resume, username);
        // Delete file from disk
        try { Files.deleteIfExists(Paths.get(resume.getFilePath())); } catch (IOException ignored) {}
        resume.setStatus(ResumeStatus.DELETED);
        resumeRepository.save(resume);
    }

    // ── Download ──────────────────────────────────────────────────────────────

    public Path getFilePath(String id, String username) {
        Resume resume = findResume(id);
        User requester = findUser(username);
        assertCanView(resume, requester);
        return Paths.get(resume.getFilePath());
    }

    public String getOriginalFileName(String id) {
        return findResume(id).getOriginalFileName();
    }

    // ── Browse (for reviewers) ────────────────────────────────────────────────

    public List<ResumeDto> getResumesOpenForReview(String username) {
        User reviewer = findUser(username);
        String role = reviewer.getUserRole().name();
        return resumeRepository.findOpenForReviewByRole(role)
                .stream()
                .filter(r -> !r.getOwnerId().equals(reviewer.getId()))
                .filter(r -> canView(r, reviewer))
                .map(r -> toDto(r, false))
                .collect(Collectors.toList());
    }

    // ── Reviews ───────────────────────────────────────────────────────────────

    @Transactional
    public ResumeReviewDto submitReview(String resumeId, ResumeReviewDto dto, String reviewerUsername) {
        Resume resume = findResume(resumeId);
        User reviewer = findUser(reviewerUsername);

        if (resume.getOwnerId().equals(reviewer.getId()))
            throw new AppException("You cannot review your own resume", HttpStatus.BAD_REQUEST);
        assertCanView(resume, reviewer);

        // Check if already reviewed — update instead
        ResumeReviewEntity existing = reviewRepository.findByResumeIdAndReviewerId(resumeId, reviewer.getId()).orElse(null);

        ResumeReviewEntity review;
        if (existing != null) {
            existing.setOverallFeedback(dto.getOverallFeedback());
            existing.setStrengthsFeedback(dto.getStrengthsFeedback());
            existing.setImprovementsFeedback(dto.getImprovementsFeedback());
            existing.setFormattingFeedback(dto.getFormattingFeedback());
            existing.setContentFeedback(dto.getContentFeedback());
            existing.setRating(dto.getRating());
            review = reviewRepository.save(existing);
        } else {
            review = ResumeReviewEntity.builder()
                    .resumeId(resumeId)
                    .reviewerId(reviewer.getId())
                    .overallFeedback(dto.getOverallFeedback())
                    .strengthsFeedback(dto.getStrengthsFeedback())
                    .improvementsFeedback(dto.getImprovementsFeedback())
                    .formattingFeedback(dto.getFormattingFeedback())
                    .contentFeedback(dto.getContentFeedback())
                    .rating(dto.getRating())
                    .build();
            review = reviewRepository.save(review);

            // Reward reviewer
            reviewer.setReputationPoints(reviewer.getReputationPoints() + 10);
            userRepository.save(reviewer);

            // Notify resume owner
            notificationService.createResumeReviewNotification(
                    resume.getOwnerId(), reviewer.getId(), resumeId, resume.getTitle());
        }

        return toReviewDto(review, true);
    }

    public List<ResumeReviewDto> getReviewsForResume(String resumeId, String username) {
        Resume resume = findResume(resumeId);
        User requester = findUser(username);
        assertCanView(resume, requester);
        return reviewRepository.findByResumeIdOrderByCreatedAtDesc(resumeId)
                .stream().map(r -> toReviewDto(r, true)).collect(Collectors.toList());
    }

    public List<ResumeReviewDto> getMyReviews(String username) {
        User reviewer = findUser(username);
        return reviewRepository.findByReviewerIdOrderByCreatedAtDesc(reviewer.getId())
                .stream().map(r -> toReviewDto(r, false)).collect(Collectors.toList());
    }

    // ── Comments ──────────────────────────────────────────────────────────────

    @Transactional
    public ResumeCommentDto addComment(String reviewId, String content, String username) {
        ResumeReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException("Review not found", HttpStatus.NOT_FOUND));
        
        Resume resume = resumeRepository.findById(review.getResumeId())
                .orElseThrow(() -> new AppException("Resume not found", HttpStatus.NOT_FOUND));
        
        User author = findUser(username);

        // Only resume owner or reviewer can comment
        boolean isOwner = resume.getOwnerId().equals(author.getId());
        boolean isReviewer = review.getReviewerId().equals(author.getId());
        if (!isOwner && !isReviewer)
            throw new AppException("You cannot comment on this review", HttpStatus.FORBIDDEN);

        ResumeComment comment = ResumeComment.builder()
                .reviewId(reviewId)
                .authorId(author.getId())
                .content(content)
                .build();

        return toCommentDto(commentRepository.save(comment));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }

    private Resume findResume(String id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new AppException("Resume not found", HttpStatus.NOT_FOUND));
    }

    private void assertOwner(Resume resume, String username) {
        User owner = userRepository.findById(resume.getOwnerId())
                .orElseThrow(() -> new AppException("Owner not found", HttpStatus.NOT_FOUND));
        if (!owner.getUsername().equals(username))
            throw new AppException("Access denied", HttpStatus.FORBIDDEN);
    }

    private void assertCanView(Resume resume, User requester) {
        if (!canView(resume, requester))
            throw new AppException("You don't have permission to view this resume", HttpStatus.FORBIDDEN);
    }

    private boolean canView(Resume resume, User requester) {
        // Owner can always view
        if (resume.getOwnerId().equals(requester.getId())) return true;
        // Deleted resumes not visible
        if (resume.getStatus() == ResumeStatus.DELETED) return false;

        String roles = resume.getVisibleToRoles();
        String userIds = resume.getVisibleToUserIds();

        // Check specific user IDs
        if (userIds != null && !userIds.isBlank()) {
            for (String idStr : userIds.split(",")) {
                if (idStr.trim().equals(requester.getId())) return true;
            }
        }

        // Check role visibility
        if (roles != null && !roles.isBlank()) {
            String requesterRole = requester.getUserRole().name();
            for (String role : roles.split(",")) {
                if (role.trim().equalsIgnoreCase(requesterRole)) return true;
            }
        }

        return false;
    }

    private boolean isPdf(MultipartFile file) {
        String ct = file.getContentType();
        String name = file.getOriginalFilename();
        return "application/pdf".equals(ct) || (name != null && name.toLowerCase().endsWith(".pdf"));
    }

    // ── Mappers ───────────────────────────────────────────────────────────────

    private ResumeDto toDto(Resume r, boolean includeReviews) {
        // Fetch owner details
        User owner = userRepository.findById(r.getOwnerId())
                .orElse(null);
        
        // Count reviews from repository
        int reviewCount = (int) reviewRepository.countByResumeId(r.getId());
        
        // Fetch reviews if needed
        List<ResumeReviewEntity> reviews = includeReviews 
                ? reviewRepository.findByResumeIdOrderByCreatedAtDesc(r.getId())
                : null;
        
        return ResumeDto.builder()
                .id(r.getId())
                .ownerId(owner != null ? owner.getId() : null)
                .ownerName(owner != null ? owner.getFullName() : null)
                .ownerRole(owner != null && owner.getUserRole() != null ? owner.getUserRole().name() : null)
                .ownerCollege(owner != null ? owner.getCollege() : null)
                .ownerProfilePicture(owner != null ? owner.getProfilePicture() : null)
                .originalFileName(r.getOriginalFileName())
                .title(r.getTitle())
                .fileSizeBytes(r.getFileSizeBytes())
                .status(r.getStatus())
                .visibleToRoles(r.getVisibleToRoles())
                .visibleToUserIds(r.getVisibleToUserIds())
                .reviewRequestOpen(r.getReviewRequestOpen())
                .reviewNote(r.getReviewNote())
                .uploadedAt(r.getUploadedAt())
                .reviewCount(reviewCount)
                .reviews(reviews != null
                        ? reviews.stream().map(rv -> toReviewDto(rv, true)).collect(Collectors.toList())
                        : null)
                .build();
    }

    private ResumeReviewDto toReviewDto(ResumeReviewEntity rv, boolean includeComments) {
        // Fetch resume details
        Resume resume = resumeRepository.findById(rv.getResumeId())
                .orElse(null);
        
        // Fetch reviewer details
        User reviewer = userRepository.findById(rv.getReviewerId())
                .orElse(null);
        
        // Fetch comments if needed
        List<ResumeComment> comments = includeComments 
                ? commentRepository.findByReviewIdOrderByCreatedAtAsc(rv.getId())
                : null;
        
        return ResumeReviewDto.builder()
                .id(rv.getId())
                .resumeId(resume != null ? resume.getId() : null)
                .resumeTitle(resume != null ? resume.getTitle() : null)
                .reviewerId(reviewer != null ? reviewer.getId() : null)
                .reviewerName(reviewer != null ? reviewer.getFullName() : null)
                .reviewerRole(reviewer != null && reviewer.getUserRole() != null ? reviewer.getUserRole().name() : null)
                .reviewerCompany(reviewer != null ? reviewer.getCurrentCompany() : null)
                .reviewerProfilePicture(reviewer != null ? reviewer.getProfilePicture() : null)
                .overallFeedback(rv.getOverallFeedback())
                .strengthsFeedback(rv.getStrengthsFeedback())
                .improvementsFeedback(rv.getImprovementsFeedback())
                .formattingFeedback(rv.getFormattingFeedback())
                .contentFeedback(rv.getContentFeedback())
                .rating(rv.getRating())
                .status(rv.getStatus())
                .createdAt(rv.getCreatedAt())
                .updatedAt(rv.getUpdatedAt())
                .comments(comments != null
                        ? comments.stream().map(this::toCommentDto).collect(Collectors.toList())
                        : null)
                .build();
    }

    private ResumeCommentDto toCommentDto(ResumeComment c) {
        // Fetch author details
        User author = userRepository.findById(c.getAuthorId())
                .orElse(null);
        
        return ResumeCommentDto.builder()
                .id(c.getId())
                .reviewId(c.getReviewId())
                .authorId(author != null ? author.getId() : null)
                .authorName(author != null ? author.getFullName() : null)
                .authorRole(author != null && author.getUserRole() != null ? author.getUserRole().name() : null)
                .authorProfilePicture(author != null ? author.getProfilePicture() : null)
                .content(c.getContent())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
