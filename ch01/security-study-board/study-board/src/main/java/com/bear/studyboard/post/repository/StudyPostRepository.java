package com.bear.studyboard.post.repository;


import com.bear.studyboard.post.dto.PostListItemResponseDTO;
import com.bear.studyboard.post.entity.StudyPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudyPostRepository extends JpaRepository<StudyPost, Long> {

    



    @Query(value = """
            select new com.bear.studyboard.post.dto.PostListItemResponseDTO(
                post.id, author.nickname, category.id, category.name, post.title, post.createdAt
            )
            from StudyPost post
            join post.author author
            join post.category category
            where (:categoryId is null or category.id = :categoryId)
            """, countQuery = """
            select count(post)
            from StudyPost post
            where (:categoryId is null or post.category.id = :categoryId)
            """)
    Page<PostListItemResponseDTO> findPostPage(@Param("categoryId") Long categoryId, Pageable pageRequest);
}
