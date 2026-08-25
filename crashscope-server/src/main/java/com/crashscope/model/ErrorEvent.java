package com.crashscope.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "error_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_id", nullable = false)
    private Application application;

    @Column(name = "exception_type", length = 500)
    private String exceptionType;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    @Column(length = 20)
    private String level;

    @Column(name = "group_hash", length = 64)
    private String groupHash;

    @Column(name = "request_url", length = 1000)
    private String requestUrl;

    @Column(name = "request_method", length = 10)
    private String requestMethod;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "request_headers", columnDefinition = "jsonb")
    private Object requestHeaders;

    @Column(name = "heap_memory_mb")
    private Integer heapMemoryMb;

    @Column(name = "thread_name")
    private String threadName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Object breadcrumbs;

    @Column(name = "server_name")
    private String serverName;

    @Column(name = "app_version", length = 100)
    private String appVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Object tags;

    @Column(name = "is_resolved")
    private Boolean isResolved;

    @Column(name = "is_ignored")
    private Boolean isIgnored;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.level == null) {
            this.level = "ERROR";
        }
        if (this.isResolved == null) {
            this.isResolved = false;
        }
        if (this.isIgnored == null) {
            this.isIgnored = false;
        }
    }
}