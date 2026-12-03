package com.bear.studyboard.post.service;

import com.bear.studyboard.category.entity.Category;
import com.bear.studyboard.category.repository.CategoryRepository;
import com.bear.studyboard.comment.repository.CommentRepository;
import com.bear.studyboard.common.dto.PageResponseDTO;
import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.member.entity.Member;
import com.bear.studyboard.member.repository.MemberRepository;
import com.bear.studyboard.post.dto.CreatePostRequestDTO;
import com.bear.studyboard.post.dto.PostDetailResponseDTO;
import com.bear.studyboard.post.dto.PostListItemResponseDTO;
import com.bear.studyboard.post.dto.UpdatePostRequestDTO;
import com.bear.studyboard.post.entity.StudyPost;
import com.bear.studyboard.post.repository.StudyPostRepository;
import com.bear.studyboard.quiz.repository.QuizRepository;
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
public class StudyPostService {

    private final StudyPostRepository studyPostRepository;
    private final MemberRepository memberRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;
    private final QuizRepository quizRepository;

    @Transactional(readOnly = true)
    public PageResponseDTO<PostListItemResponseDTO> findPosts(Pageable pageable, Long categoryId) {
        Pageable pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
        Page<PostListItemResponseDTO> posts = studyPostRepository.findPostPage(categoryId, pageRequest);
        return PageResponseDTO.from(posts);
    }

    @Transactional(readOnly = true)
    public PostDetailResponseDTO findPost(long postId) {
        return PostDetailResponseDTO.from(findRequiredPost(postId));
    }

    @Transactional
    public PostDetailResponseDTO createPost(CreatePostRequestDTO request, Long authorId) {
        if (request == null || request.getCategoryId() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "작성자와 카테고리를 입력해주세요.");
        }

        String title = requireValidTitle(request.getTitle());
        String content = requireValidContent(request.getContent());
        String referenceUrl = validateReferenceUrl(request.getReferenceUrl());
        Member author = findRequiredMember(authorId); // 클라이언트가 전달된게 아니라 JWT에서 만든 인증 객체이다.
        Category category = findRequiredCategory(request.getCategoryId());

        StudyPost post = new StudyPost(
                author, category, title, content, referenceUrl, LocalDateTime.now()
        );
        return PostDetailResponseDTO.from(studyPostRepository.save(post));
    }

    @Transactional
    public PostDetailResponseDTO updatePost(long postId, UpdatePostRequestDTO request) {
        if (request == null || (request.getTitle() == null
                && request.getContent() == null
                && request.getCategoryId() == null
                && request.getReferenceUrl() == null)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "수정할 내용을 입력해주세요.");
        }

        StudyPost post = findRequiredPost(postId);
        String title = request.getTitle() == null ? null : requireValidTitle(request.getTitle());
        String content = request.getContent() == null ? null : requireValidContent(request.getContent());
        Category category = request.getCategoryId() == null
                ? null
                : findRequiredCategory(request.getCategoryId());
        String referenceUrl = request.getReferenceUrl() == null
                ? null
                : validateReferenceUrl(request.getReferenceUrl());

        post.update(title, content, category, referenceUrl, LocalDateTime.now());
        return PostDetailResponseDTO.from(post);
    }

    @Transactional
    public void deletePost(long postId) {
        StudyPost post = findRequiredPost(postId);
        commentRepository.deleteByStudyPostId(postId);
        quizRepository.deleteByStudyPostId(postId);
        studyPostRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public StudyPost findRequiredPost(long postId) {
        return studyPostRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }

    private Member findRequiredMember(long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private Category findRequiredCategory(long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private String requireValidTitle(String title) {
        if (title == null || title.isBlank() || title.length() > 200) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "제목은 1자 이상 200자 이하로 입력해주세요.");
        }
        return title;
    }

    private String requireValidContent(String content) {
        if (content == null || content.isBlank() || content.length() > 12000) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "본문은 1자 이상 12000자 이하로 입력해주세요.");
        }
        return content;
    }

    private String validateReferenceUrl(String referenceUrl) {
        if (referenceUrl == null || referenceUrl.isBlank()) {
            return null;
        }
        if (referenceUrl.length() > 2048) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "참고 URL은 2048자 이하여야 합니다.");
        }
        return referenceUrl;
    }
}
