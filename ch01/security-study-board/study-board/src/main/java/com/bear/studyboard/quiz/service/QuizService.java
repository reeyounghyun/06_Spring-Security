package com.bear.studyboard.quiz.service;

import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.post.entity.StudyPost;
import com.bear.studyboard.post.service.StudyPostService;
import com.bear.studyboard.quiz.dto.GeneratedQuizDTO;
import com.bear.studyboard.quiz.dto.QuizResponseDTO;
import com.bear.studyboard.quiz.entity.Quiz;
import com.bear.studyboard.quiz.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final StudyPostService studyPostService;

    
    @Transactional
    public List<QuizResponseDTO> saveQuizzes(long id, List<GeneratedQuizDTO> validQuizzes) {
        
        StudyPost post = studyPostService.findRequiredPost(id);
        LocalDateTime now = LocalDateTime.now();

        List<Quiz> quizzes = validQuizzes.stream()
                .map(validQuiz -> new Quiz(post, validQuiz.getQuestion(), validQuiz.getAnswer(), now))
                .toList();

        
        List<Quiz> savedQuizzes = quizRepository.saveAll(quizzes);

        
        return savedQuizzes.stream()
                .map(quiz -> QuizResponseDTO.from(quiz, post.getId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizResponseDTO findQuiz(long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException(ErrorCode.QUIZ_NOT_FOUND));

        StudyPost post = quiz.getStudyPost();

        return QuizResponseDTO.from(quiz, post.getId());
    }

    @Transactional(readOnly = true)
    public List<QuizResponseDTO> findQuizzesByPost(long postId) {
        studyPostService.findRequiredPost(postId);
        return quizRepository.findByStudyPostIdOrderByIdAsc(postId).stream()
                .map(quiz -> QuizResponseDTO.from(quiz, postId))
                .toList();
    }
}
