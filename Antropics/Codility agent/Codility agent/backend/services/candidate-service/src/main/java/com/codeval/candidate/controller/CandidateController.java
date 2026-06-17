package com.codeval.candidate.controller;

import com.codeval.candidate.dto.InviteRequest;
import com.codeval.candidate.dto.CodeAutosaveRequest;
import com.codeval.candidate.dto.ProctoringEventRequest;
import com.codeval.candidate.dto.SubmissionRequest;
import com.codeval.candidate.entity.CandidateEntity;
import com.codeval.candidate.entity.ProctoringEventEntity;
import com.codeval.candidate.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.codeval.candidate.stream.ProctoringStreamService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidate")
public class CandidateController {
  private final CandidateService candidateService;
  private final ProctoringStreamService proctoringStreamService;

  public CandidateController(CandidateService candidateService, ProctoringStreamService proctoringStreamService) {
    this.candidateService = candidateService;
    this.proctoringStreamService = proctoringStreamService;
  }

  @PostMapping("/bulk-import")
  public ResponseEntity<List<CandidateEntity>> bulkImport(@RequestParam("file") MultipartFile file) {
    return ResponseEntity.ok(candidateService.importCsv(file));
  }

  @PostMapping("/invite")
  public ResponseEntity<Map<String, String>> invite(@Valid @RequestBody InviteRequest request) {
    String token = candidateService.invite(request);
    return ResponseEntity.ok(Map.of("message", "Invite queued", "sessionToken", token));
  }

  @PostMapping("/sessions/{sessionId}/autosave")
  public ResponseEntity<Map<String, String>> autosave(
      @PathVariable String sessionId,
      @Valid @RequestBody CodeAutosaveRequest request) {
    candidateService.autosave(sessionId, request.sourceCode());
    return ResponseEntity.ok(Map.of("message", "Autosaved"));
  }

  @PostMapping("/sessions/{sessionId}/start")
  public ResponseEntity<Map<String, Object>> start(@PathVariable String sessionId) {
    return ResponseEntity.ok(candidateService.startSession(sessionId));
  }

  @GetMapping("/sessions/{sessionId}/context")
  public ResponseEntity<Map<String, Object>> context(@PathVariable String sessionId) {
    return ResponseEntity.ok(candidateService.sessionContext(sessionId));
  }

  @PostMapping("/sessions/{sessionId}/run-attempt")
  public ResponseEntity<Map<String, String>> runAttempt(@PathVariable String sessionId) {
    candidateService.markRunAttempt(sessionId);
    return ResponseEntity.ok(Map.of("message", "Run attempt recorded"));
  }

  @GetMapping("/sessions/{sessionId}/code")
  public ResponseEntity<Map<String, Object>> loadCode(@PathVariable String sessionId) {
    return ResponseEntity.ok(Map.of(
        "sourceCode", candidateService.loadCode(sessionId),
        "submitted", candidateService.isSubmitted(sessionId)
    ));
  }

  @PostMapping("/sessions/{sessionId}/submit")
  public ResponseEntity<Map<String, String>> submit(
      @PathVariable String sessionId,
      @Valid @RequestBody SubmissionRequest request) {
    candidateService.submit(sessionId, request.sourceCode());
    return ResponseEntity.ok(Map.of("message", "Submitted and locked"));
  }

  @PostMapping("/sessions/{sessionId}/proctoring")
  public ResponseEntity<Map<String, Object>> proctoring(
      @PathVariable String sessionId,
      @Valid @RequestBody ProctoringEventRequest request) {
    boolean autoSubmitted = candidateService.recordProctoringEvent(
        sessionId,
        request.eventType(),
        request.riskScore(),
        request.details()
    );
    return ResponseEntity.ok(Map.of("recorded", true, "autoSubmitted", autoSubmitted));
  }

  @GetMapping("/admin/proctoring-events")
  public ResponseEntity<List<ProctoringEventEntity>> proctoringEvents() {
    return ResponseEntity.ok(candidateService.latestProctoringEvents());
  }

  @GetMapping("/admin/proctoring-events/{sessionId}")
  public ResponseEntity<List<ProctoringEventEntity>> proctoringEventsBySession(@PathVariable String sessionId) {
    return ResponseEntity.ok(candidateService.proctoringEventsBySession(sessionId));
  }

  @GetMapping("/admin/sessions")
  public ResponseEntity<List<Map<String, Object>>> adminSessions() {
    return ResponseEntity.ok(candidateService.adminSessions());
  }

  @PostMapping("/admin/sessions/{sessionId}/force-end")
  public ResponseEntity<Map<String, String>> forceEnd(@PathVariable String sessionId) {
    candidateService.forceEnd(sessionId);
    return ResponseEntity.ok(Map.of("status", "ok", "sessionId", sessionId));
  }

  @GetMapping(value = "/admin/proctoring-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter proctoringStream() {
    return proctoringStreamService.subscribe();
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("service", "candidate-service", "status", "UP"));
  }
}
