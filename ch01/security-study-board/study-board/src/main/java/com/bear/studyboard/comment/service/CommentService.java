package com.bear.studyboard.comment.service;

import com.bear.studyboard.comment.dto.CommentResponseDTO;
import com.bear.studyboard.comment.dto.CreateCommentRequestDTO;
import com.bear.studyboard.comment.entity.Comment;
import com.bear.studyboard.comment.repository.CommentRepository;
import com.bear.studyboard.common.dto.PageResponseDTO;
import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.member.entity.Member;
import com.bear.studyboard.member.repository.MemberRepository;
import com.bear.studyboard.post.entity.StudyPost;
import com.bear.studyboard.post.service.StudyPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;
    private final StudyPostService studyPostService;

    @Transactional
    public CommentResponseDTO createComment(long postId, CreateCommentRequestDTO request) {
        if (request == null || request.getAuthorId() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "작성자 ID를 입력해주세요.");
        }

        String body = requireValidBody(request.getBody());
        StudyPost post = studyPostService.findRequiredPost(postId);
        Member author = memberRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Comment comment = new Comment(post, author, body, LocalDateTime.now());
        Comment savedComment = commentRepository.save(comment);
        return CommentResponseDTO.from(savedComment, postId);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<CommentResponseDTO> findComments(long postId, Pageable pageable) {
        studyPostService.findRequiredPost(postId);
        Pageable pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "createdAt", "id")
        );
        Page<CommentResponseDTO> comments = commentRepository.findByStudyPostId(postId, pageRequest)
                .map(comment -> CommentResponseDTO.from(comment, postId));
        return PageResponseDTO.from(comments);
    }

    @Transactional
    public CommentResponseDTO updateComment(long commentId, String body) {
        Comment comment = findRequiredComment(commentId);
        comment.updateBody(requireValidBody(body), LocalDateTime.now());
        return CommentResponseDTO.from(comment, comment.getStudyPost().getId());
    }

    @Transactional
    public void deleteComment(long commentId) {
        commentRepository.delete(findRequiredComment(commentId));
    }

    private Comment findRequiredComment(long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
    }

    private String requireValidBody(String body) {
        if (body == null || body.isBlank() || body.length() > 1000) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "댓글은 1자 이상 1000자 이하로 입력해주세요.");
        }
        return body;
    }
}
