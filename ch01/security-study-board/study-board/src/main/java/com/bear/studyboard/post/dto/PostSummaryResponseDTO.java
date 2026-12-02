package com.bear.studyboard.post.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PostSummaryResponseDTO {

    private long postId;
    private String title;
    private String summary; 
}
