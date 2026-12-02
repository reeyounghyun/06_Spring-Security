package com.bear.studyboard.category.repository;

import com.bear.studyboard.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
