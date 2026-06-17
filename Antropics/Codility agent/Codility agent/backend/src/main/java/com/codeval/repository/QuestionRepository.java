package com.codeval.repository;

import com.codeval.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {
    List<Question> findByCreatedBy(UUID createdBy);
    List<Question> findByStatus(Question.QuestionStatus status);
    List<Question> findByDifficulty(Question.Difficulty difficulty);
    List<Question> findByTopic(String topic);
    
    @Query("SELECT q FROM Question q WHERE q.status = :status AND q.isDraft = false")
    List<Question> findPublishedQuestions(@Param("status") Question.QuestionStatus status);
    
    @Query("SELECT q FROM Question q WHERE q.topic = :topic OR q.subtopic = :subtopic")
    List<Question> findByTopicOrSubtopic(@Param("topic") String topic, @Param("subtopic") String subtopic);
}
