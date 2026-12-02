package com.bear.studyboard.quiz.service;

import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.post.dto.PostDetailResponseDTO;
import com.bear.studyboard.post.service.StudyPostService;
import com.bear.studyboard.quiz.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuizAIService {

    private static final int DEFAULT_QUIZ_COUNT = 3; 
    private static final int MAX_QUIZ_COUNT = 5; 

    private final Resource generateQuizSystemPrompt;
    private final Resource generateQuizUserPrompt;
    private final StudyPostService studyPostService;
    private final QuizService quizService;
    private final ChatClient chatClient;
    private final QuizAiClient quizAiClient;

    public QuizAIService(
            @Value("classpath:/prompt/generateQuiz/system.st") Resource generateQuizSystemPrompt,
            @Value("classpath:/prompt/generateQuiz/user.st") Resource generateQuizUserPrompt,
            StudyPostService studyPostService, QuizService quizService,
            ChatClient chatClient,
            QuizAiClient quizAiClient) {
        this.generateQuizSystemPrompt = generateQuizSystemPrompt;
        this.generateQuizUserPrompt = generateQuizUserPrompt;
        this.studyPostService = studyPostService;
        this.quizService = quizService;
        this.chatClient = chatClient;
        this.quizAiClient = quizAiClient;
    }

    public List<QuizResponseDTO> generateQuizzes(long postId, Integer requestCount) {

        
        int count = resolveCount(requestCount);

        
        
        PostDetailResponseDTO post = studyPostService.findPost(postId);
        String title = post.getTitle();
        String body = post.getContent();

        
        GeneratedQuizSetDTO generated = generateQuizzes(title, body, count);

        
        List<GeneratedQuizDTO> validQuizzes = validateGeneratedQuizzes(generated, count);

        
        List<QuizResponseDTO> quizResponseDTOList = quizService.saveQuizzes(post.getId(), validQuizzes);

        

        return quizResponseDTOList;
    }

    
    public GeneratedQuizSetDTO generateQuizzes(String title, String body, int requestCount) {
        try {
            ChatClient.ChatClientRequestSpec request = chatClient.prompt()
                    .system(generateQuizSystemPrompt)
                    .user(u -> u
                            .text(generateQuizUserPrompt)
                            .param("count", String.valueOf(requestCount))
                            .param("title", title)
                            .param("body", body)
                    );
            
            ChatClient.CallResponseSpec response = request.call();

            
            return response.entity(GeneratedQuizSetDTO.class);
        } catch (RuntimeException exception) {
            throw new BusinessException(ErrorCode.AI_REQUEST_FAILED);
        }
    }

    private static List<GeneratedQuizDTO> validateGeneratedQuizzes(GeneratedQuizSetDTO generated, int count) {

        
        if (generated == null || generated.getQuizzes() == null) {
            throw new BusinessException(ErrorCode.AI_RESPONSE_INVALID, "생성된 문제가 없습니다.");
        }

        
        List<GeneratedQuizDTO> generatedQuizzes = generated.getQuizzes();
        List<GeneratedQuizDTO> validQuizzes = new ArrayList<>();

        for (GeneratedQuizDTO quiz : generatedQuizzes) {
            if (quiz == null) {
                continue; 
            }
            String question = quiz.getQuestion();
            String answer = quiz.getAnswer();

            if (question == null || question.isBlank() || question.length() > 500) {
                continue;
            }

            if (answer == null || answer.isBlank() || answer.length() > 200) {
                continue;
            }
            validQuizzes.add(quiz);

            if (validQuizzes.size() == count) {
                break;
            }
        }

        if (validQuizzes.isEmpty()) {
            throw new BusinessException(ErrorCode.AI_RESPONSE_INVALID, "저장할 수 있는 문제가 없습니다.");
        }

        return validQuizzes;
    }

    
    private static int resolveCount(Integer count) {
        if (count == null) {
            return DEFAULT_QUIZ_COUNT;
        }

        if (count < 1 || count > MAX_QUIZ_COUNT) {
            throw new BusinessException(ErrorCode.INVALID_INPUT,
                    "문제수는 1개이상 " + MAX_QUIZ_COUNT + "개 이하여야합니다.");
        }
        return count;
    }

    public QuizGradeResponseDTO gradeQuiz(long quizId, String answer) {
        
        
        if (answer == null || answer.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "답을 입력해주세요.");
        }
        if (answer.length() > 500 || answer.length() < 2) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "답을 제대로 입력해주세요.");
        }

        
        QuizResponseDTO quizResponseDTO = quizService.findQuiz(quizId);

        

        
        String correctAnswer = quizResponseDTO.getAnswer();
        if (answer.equals(correctAnswer)) {
            return new QuizGradeResponseDTO(
                    quizId, true, "정답과 일치합니다", answer, "EXACT_MATCH");
        }

        
        String question = quizResponseDTO.getQuestion();
        AiGradeResultDTO result = quizAiClient.grade(question, correctAnswer, answer);

        String gradingModel = quizAiClient.gradingModel(); 

        
        if (result == null || result.getFeedback() == null || result.getFeedback().isBlank()){
            throw new BusinessException(ErrorCode.AI_RESPONSE_INVALID,"채점 결과가 비어있습니다.");
        }

        return new QuizGradeResponseDTO(
                quizId,
                result.isCorrect(),
                result.getFeedback(),
                correctAnswer,
                gradingModel);
    }
}
