package com.bear.studyboard.post.controller;

import com.bear.studyboard.common.dto.ApiResponse;
import com.bear.studyboard.common.dto.PageResponseDTO;
import com.bear.studyboard.common.security.userdetails.CustomUserDetails;
import com.bear.studyboard.post.dto.CreatePostRequestDTO;
import com.bear.studyboard.post.dto.PostDetailResponseDTO;
import com.bear.studyboard.post.dto.PostListItemResponseDTO;
import com.bear.studyboard.post.dto.UpdatePostRequestDTO;
import com.bear.studyboard.post.service.StudyPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class StudyPostController {

    private final StudyPostService studyPostService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDTO<PostListItemResponseDTO>>> findPosts(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Long categoryId
    ) {
        PageResponseDTO<PostListItemResponseDTO> posts = studyPostService.findPosts(pageable, categoryId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "게시글 목록 조회 완료", posts));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDTO>> findPost(@PathVariable long postId) {
        PostDetailResponseDTO post = studyPostService.findPost(postId);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "게시글 조회 완료", post));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponseDTO>> createPost(
            @RequestBody CreatePostRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails user // JWT필터가 넣어놓은 UserDetails 정보
    ) {
        log.info("요청을 보낸 사람:{}", user.getEmail());
        PostDetailResponseDTO post = studyPostService.createPost(request, user.getMemberId());
        HttpStatus status = HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .body(ApiResponse.of(status, "게시글 등록 완료", post));
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostDetailResponseDTO>> updatePost(
            @PathVariable long postId,
            @RequestBody UpdatePostRequestDTO request
    ) {
        PostDetailResponseDTO post = studyPostService.updatePost(postId, request);
        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "게시글 수정 완료", post));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable long postId) {
        studyPostService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}
