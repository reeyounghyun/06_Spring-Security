package com.bear.studyboard.comment.repository;

import com.bear.studyboard.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByStudyPostId(long postId, Pageable pageable);

    void deleteByStudyPostId(long postId);
}
