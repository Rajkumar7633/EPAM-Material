package com.codeval.controller;

import com.codeval.dto.QuestionDTO;
import com.codeval.dto.TestCaseDTO;
import com.codeval.entity.Question;
import com.codeval.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {
    
    private final QuestionService questionService;
    
    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody QuestionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(questionService.createQuestion(dto.getTitle(), dto.getDescription(), 
                   dto.getDifficulty(), dto.getTemplateCode()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestion(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getQuestion(id));
    }
    
    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(questionService.getAllQuestions());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @RequestBody QuestionDTO dto) {
        return ResponseEntity.ok(questionService.updateQuestion(id, dto.getTitle(), 
               dto.getDescription(), dto.getDifficulty()));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/test-cases")
    public ResponseEntity<?> addTestCase(@PathVariable Long id, @RequestBody TestCaseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(questionService.addTestCase(id, dto.getInput(), dto.getExpectedOutput(), dto.isVisible()));
    }
    
    @GetMapping("/{id}/test-cases")
    public ResponseEntity<?> getTestCases(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getTestCases(id));
    }
    
    @PostMapping("/generate")
    public ResponseEntity<?> generateQuestion(@RequestParam String topic, 
                                             @RequestParam String difficulty,
                                             @RequestParam int testCaseCount) {
        return ResponseEntity.ok(questionService.generateWithAI(topic, difficulty, testCaseCount));
    }
}
