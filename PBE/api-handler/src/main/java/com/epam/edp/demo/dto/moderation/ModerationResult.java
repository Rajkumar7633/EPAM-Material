package com.epam.edp.demo.dto.moderation;

public class ModerationResult {
    private boolean approved;
    private String reason;
    private ModerationStatus status;

    public ModerationResult() {
    }

    public ModerationResult(boolean approved, String reason, ModerationStatus status) {
        this.approved = approved;
        this.reason = reason;
        this.status = status;
    }

    public static ModerationResult approved(String reason) {
        return new ModerationResult(true, reason, ModerationStatus.APPROVED);
    }

    public static ModerationResult flagged(String reason) {
        return new ModerationResult(false, reason, ModerationStatus.FLAGGED);
    }

    public static ModerationResult error(String reason) {
        return new ModerationResult(false, reason, ModerationStatus.ERROR);
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ModerationStatus getStatus() {
        return status;
    }

    public void setStatus(ModerationStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ModerationResult{approved=" + approved + ", reason='" + reason + "', status=" + status + "}";
    }
}
