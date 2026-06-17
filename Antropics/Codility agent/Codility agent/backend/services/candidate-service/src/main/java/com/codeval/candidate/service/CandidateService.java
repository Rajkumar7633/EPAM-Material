package com.codeval.candidate.service;

import com.codeval.candidate.dto.InviteRequest;
import com.codeval.candidate.entity.CandidateEntity;
import com.codeval.candidate.entity.CandidateSessionEntity;
import com.codeval.candidate.entity.ProctoringEventEntity;
import com.codeval.candidate.policy.ProctoringPolicy;
import com.codeval.candidate.repository.CandidateRepository;
import com.codeval.candidate.repository.CandidateSessionRepository;
import com.codeval.candidate.repository.ProctoringEventRepository;
import com.codeval.candidate.stream.ProctoringStreamService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.Instant;
import java.util.Map;

@Service
public class CandidateService {
  private static final Logger log = LoggerFactory.getLogger(CandidateService.class);

  private final CandidateRepository candidateRepository;
  private final CandidateSessionRepository candidateSessionRepository;
  private final ProctoringEventRepository proctoringEventRepository;
  private final ProctoringPolicy proctoringPolicy;
  private final ProctoringStreamService proctoringStreamService;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;
  private final JavaMailSender mailSender;

  @Value("${app.mail.from:noreply@assessment.platform}")
  private String mailFrom;

  @Value("${app.candidate-ui-base:http://localhost:3000}")
  private String candidateUiBase;

  public CandidateService(
      CandidateRepository candidateRepository,
      CandidateSessionRepository candidateSessionRepository,
      ProctoringEventRepository proctoringEventRepository,
      ProctoringPolicy proctoringPolicy,
      ProctoringStreamService proctoringStreamService,
      KafkaTemplate<String, String> kafkaTemplate,
      ObjectMapper objectMapper,
      JavaMailSender mailSender) {
    this.candidateRepository = candidateRepository;
    this.candidateSessionRepository = candidateSessionRepository;
    this.proctoringEventRepository = proctoringEventRepository;
    this.proctoringPolicy = proctoringPolicy;
    this.proctoringStreamService = proctoringStreamService;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
    this.mailSender = mailSender;
  }

  public List<CandidateEntity> importCsv(MultipartFile file) {
    List<CandidateEntity> created = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
      String line;
      while ((line = reader.readLine()) != null) {
        String[] cols = line.split(",");
        if (cols.length < 2 || cols[0].equalsIgnoreCase("email")) {
          continue;
        }
        CandidateEntity candidate = new CandidateEntity();
        candidate.setEmail(cols[0].trim());
        candidate.setFullName(cols[1].trim());
        created.add(candidateRepository.save(candidate));
      }
    } catch (Exception ex) {
      throw new IllegalArgumentException("Failed to parse CSV", ex);
    }
    return created;
  }

  public String invite(InviteRequest request) {
    String sessionId = "invite-token-" + UUID.randomUUID();
    CandidateSessionEntity session = new CandidateSessionEntity();
    session.setSessionId(sessionId);
    session.setCandidateEmail(request.email());
    session.setQuestionId(request.questionId() == null ? "1" : request.questionId());
    session.setDurationSeconds(request.durationSeconds() == null ? 3600 : request.durationSeconds());
    candidateSessionRepository.save(session);
    sendInviteEmail(request.email(), sessionId, session.getDurationSeconds());
    return sessionId;
  }

  private void sendInviteEmail(String toEmail, String sessionId, int durationSeconds) {
    try {
      String testUrl = candidateUiBase + "/test/" + sessionId;
      int minutes = durationSeconds / 60;

      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(mailFrom);
      helper.setTo(toEmail);
      helper.setSubject("You've been invited to a Coding Assessment");
      helper.setText(buildInviteHtml(toEmail, testUrl, minutes), true);
      mailSender.send(message);
      log.info("Invite email sent to {} for session {}", toEmail, sessionId);
    } catch (Exception e) {
      log.warn("Failed to send invite email to {} (session {}): {}", toEmail, sessionId, e.getMessage());
    }
  }

  private String buildInviteHtml(String email, String testUrl, int minutes) {
    return """
        <!DOCTYPE html>
        <html>
        <body style="font-family:Arial,sans-serif;background:#f4f4f4;margin:0;padding:20px">
          <div style="max-width:560px;margin:0 auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.08)">
            <div style="background:#0f172a;padding:28px 32px">
              <h1 style="color:#38bdf8;margin:0;font-size:22px">CodEval Assessment</h1>
            </div>
            <div style="padding:32px">
              <p style="color:#374151;font-size:15px">Hi <strong>%s</strong>,</p>
              <p style="color:#374151;font-size:15px">You have been invited to complete a coding assessment.</p>
              <table style="width:100%%;margin:20px 0">
                <tr><td style="color:#6b7280;font-size:13px">Duration</td><td style="font-weight:600;font-size:13px">%d minutes</td></tr>
              </table>
              <div style="text-align:center;margin:28px 0">
                <a href="%s" style="background:#0ea5e9;color:#fff;text-decoration:none;padding:14px 32px;border-radius:6px;font-size:15px;font-weight:600;display:inline-block">
                  Start Assessment &rarr;
                </a>
              </div>
              <p style="color:#9ca3af;font-size:12px">Or copy this link: <a href="%s" style="color:#0ea5e9">%s</a></p>
              <hr style="border:none;border-top:1px solid #e5e7eb;margin:24px 0">
              <p style="color:#9ca3af;font-size:11px;text-align:center">
                Do not share this link. It is unique to you and single-use.
              </p>
            </div>
          </div>
        </body>
        </html>
        """.formatted(email, minutes, testUrl, testUrl, testUrl);
  }

  public void autosave(String sessionId, String sourceCode) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    if (session.isSubmitted()) {
      throw new IllegalStateException("Session already submitted");
    }
    session.setSourceCode(sourceCode);
    session.setUpdatedAt(Instant.now());
    candidateSessionRepository.save(session);
  }

  public String loadCode(String sessionId) {
    return getOrCreateSession(sessionId).getSourceCode();
  }

  public void submit(String sessionId, String sourceCode) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    if (session.isSubmitted()) {
      throw new IllegalStateException("Session already submitted");
    }
    session.setSourceCode(sourceCode);
    session.setSubmitted(true);
    session.setSubmitAttempts(session.getSubmitAttempts() + 1);
    session.setCompletedAt(Instant.now());
    session.setUpdatedAt(Instant.now());
    candidateSessionRepository.save(session);
  }

  public boolean isSubmitted(String sessionId) {
    return getOrCreateSession(sessionId).isSubmitted();
  }

  public boolean recordProctoringEvent(String sessionId, String eventType, int riskScore, String details) {
    ProctoringEventEntity event = new ProctoringEventEntity();
    event.setSessionId(sessionId);
    event.setEventType(eventType);
    event.setRiskScore(riskScore);
    event.setDetails(details);
    proctoringEventRepository.save(event);
    proctoringStreamService.publish(event);
    try {
      kafkaTemplate.send("notifications", objectMapper.writeValueAsString(event));
    } catch (Exception ignored) {
      // Non-blocking notification path.
    }
    if (proctoringPolicy.shouldAutoSubmit(riskScore) && !isSubmitted(sessionId)) {
      submit(sessionId, loadCode(sessionId));
      return true;
    }
    return false;
  }

  public List<ProctoringEventEntity> latestProctoringEvents() {
    return proctoringEventRepository.findTop100ByOrderByCreatedAtDesc();
  }

  public List<ProctoringEventEntity> proctoringEventsBySession(String sessionId) {
    return proctoringEventRepository.findBySessionIdOrderByCreatedAtDesc(sessionId);
  }

  public Map<String, Object> sessionContext(String sessionId) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    return Map.of(
        "sessionId", session.getSessionId(),
        "questionId", session.getQuestionId(),
        "candidateEmail", session.getCandidateEmail(),
        "durationSeconds", session.getDurationSeconds(),
        "startedAt", session.getStartedAt() == null ? "" : session.getStartedAt().toString(),
        "runAttempts", session.getRunAttempts(),
        "submitAttempts", session.getSubmitAttempts(),
        "completedAt", session.getCompletedAt() == null ? "" : session.getCompletedAt().toString(),
        "submitted", session.isSubmitted()
    );
  }

  public Map<String, Object> startSession(String sessionId) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    if (session.getStartedAt() == null) {
      session.setStartedAt(Instant.now());
      session.setUpdatedAt(Instant.now());
      candidateSessionRepository.save(session);
    }
    return sessionContext(sessionId);
  }

  public void markRunAttempt(String sessionId) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    session.setRunAttempts(session.getRunAttempts() + 1);
    session.setUpdatedAt(Instant.now());
    candidateSessionRepository.save(session);
  }

  public void forceEnd(String sessionId) {
    CandidateSessionEntity session = getOrCreateSession(sessionId);
    if (!session.isSubmitted()) {
      session.setSubmitted(true);
      session.setCompletedAt(Instant.now());
      session.setUpdatedAt(Instant.now());
      candidateSessionRepository.save(session);
    }
  }

  public List<Map<String, Object>> adminSessions() {
    return candidateSessionRepository.findAll().stream().map(session -> Map.<String, Object>of(
        "sessionId", session.getSessionId(),
        "candidateEmail", session.getCandidateEmail(),
        "questionId", session.getQuestionId(),
        "runAttempts", session.getRunAttempts(),
        "submitAttempts", session.getSubmitAttempts(),
        "submitted", session.isSubmitted(),
        "startedAt", session.getStartedAt() == null ? "" : session.getStartedAt().toString(),
        "completedAt", session.getCompletedAt() == null ? "" : session.getCompletedAt().toString(),
        "durationSeconds", session.getDurationSeconds()
    )).toList();
  }

  private CandidateSessionEntity getOrCreateSession(String sessionId) {
    return candidateSessionRepository.findById(sessionId).orElseGet(() -> {
      CandidateSessionEntity session = new CandidateSessionEntity();
      session.setSessionId(sessionId);
      return candidateSessionRepository.save(session);
    });
  }
}
