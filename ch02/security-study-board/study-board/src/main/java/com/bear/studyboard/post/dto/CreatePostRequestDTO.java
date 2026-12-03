package com.bear.studyboard.post.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CreatePostRequestDTO {

    private String title;
    @JsonAlias("body")
    private String content;
    private Long categoryId;
   // private Long authorId; // 작성자 id
    private String referenceUrl;
}
