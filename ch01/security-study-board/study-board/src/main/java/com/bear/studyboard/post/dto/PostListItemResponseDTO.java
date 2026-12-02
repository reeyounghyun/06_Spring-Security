package com.bear.studyboard.post.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PostListItemResponseDTO {

    private long id;
    private String authorName;
    private long categoryId;
    private String categoryName;
    private String title;
    private LocalDateTime createdAt;

}
