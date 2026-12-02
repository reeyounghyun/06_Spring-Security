package com.bear.studyboard.quiz.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AiGradeResultDTO { 

    private boolean correct;
    private String feedback;
}
