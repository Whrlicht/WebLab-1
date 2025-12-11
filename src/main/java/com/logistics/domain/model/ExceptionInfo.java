package com.logistics.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 异常信息值对象
 */
public class ExceptionInfo {
    private final ExceptionType exceptionType;
    private final String reason;
    private final LocalDateTime occurredAt;
    private LocalDateTime resolvedAt;
    private String resolution;

    public ExceptionInfo(ExceptionType exceptionType, String reason, LocalDateTime occurredAt) {
        this.exceptionType = exceptionType;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }

    public ExceptionType getExceptionType() {
        return exceptionType;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public String getResolution() {
        return resolution;
    }

    public boolean isResolved() {
        return resolvedAt != null;
    }

    public void resolve(String resolution, LocalDateTime resolvedAt) {
        this.resolution = resolution;
        this.resolvedAt = resolvedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExceptionInfo that = (ExceptionInfo) o;
        return exceptionType == that.exceptionType &&
               Objects.equals(reason, that.reason) &&
               Objects.equals(occurredAt, that.occurredAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(exceptionType, reason, occurredAt);
    }
}

