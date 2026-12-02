package com.bear.studyboard.post.service;

import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.post.dto.PostDetailResponseDTO;
import com.bear.studyboard.post.dto.PostSummaryResponseDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class PostSummaryService {

    private final StudyPostService studyPostService;
    private final ChatClient chatClient;

    


    private final Resource systemPrompt;
    private final Resource userPrompt;

    public PostSummaryService(
            StudyPostService studyPostService,
            ChatClient chatClient,
            @Value("classpath:/prompt/summary/system.st") Resource systemPrompt,
            @Value("classpath:/prompt/summary/user.st") Resource userPrompt) {
        this.studyPostService = studyPostService;
        this.chatClient = chatClient;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
    }

    
    
    public PostSummaryResponseDTO summarize(long postId) {

        
        PostDetailResponseDTO postDto = studyPostService.findPost(postId);

        
        
        String content = "제목 : " + postDto.getTitle() + System.lineSeparator() + postDto.getContent();
        String summary;

        try {
            ChatClient.ChatClientRequestSpec request = chatClient.prompt()
                    .system(systemPrompt)
                    .user(user -> user
                            .text(userPrompt)
                            .param("post", content));

            
            ChatClient.CallResponseSpec response = request.call();

            summary = response.content();
        } catch (RuntimeException exception) {
            
            throw new BusinessException(ErrorCode.AI_REQUEST_FAILED, "잠시후 다시 시도하세요..");
        }

        
        if (summary == null || summary.isBlank()) {
            throw new BusinessException(ErrorCode.AI_RESPONSE_INVALID, "요약결과가 비어있습니다.");
        }

        return new PostSummaryResponseDTO(postDto.getId(), postDto.getTitle(), summary);

    }
}
