package com.bear.studyboard.post.controller;

import com.bear.studyboard.common.dto.ApiResponse;
import com.bear.studyboard.post.dto.PostSummaryResponseDTO;
import com.bear.studyboard.post.service.PostSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostSummaryController {

    private final PostSummaryService postSummaryService;

    




    @PostMapping("/{postId}/summary")
    public ResponseEntity<ApiResponse<PostSummaryResponseDTO>> summary(@PathVariable long postId) {

        PostSummaryResponseDTO summary = postSummaryService.summarize(postId);

        ApiResponse<PostSummaryResponseDTO> response = ApiResponse.of(HttpStatus.OK ,"게시글 요약완료", summary);

        return ResponseEntity.ok(response);
    }



}
