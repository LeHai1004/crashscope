package com.crashscope.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "error_groups")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_id", nullable = false)
    private Application application;

    @Column(name = "group_hash", unique = true, nullable = false, length = 64)
    private String groupHash;

    @Column(name = "exception_type", length = 500)
    private String exceptionType;

    @Column(name = "message_summary", length = 1000)
    private String messageSummary;

    @Column(length = 20)
    private String level;

    @Column(name = "occurrence_count")
    private Integer occurrenceCount;

    @Column(name = "affected_users")
    private Integer affectedUsers;

    @Column(name = "first_seen", updatable = false)
    private LocalDateTime firstSeen;

    @Column(name = "last_seen")
    private LocalDateTime lastSeen;

    @Column(name = "is_resolved")
    private Boolean isResolved;

    @Column(name = "is_ignored")
    private Boolean isIgnored;

    @PrePersist
    protected void onCreate() {
        this.firstSeen = LocalDateTime.now();
        this.lastSeen = LocalDateTime.now();
        if (this.occurrenceCount == null) {
            this.occurrenceCount = 1;
        }
        if (this.affectedUsers == null) {
            this.affectedUsers = 0;
        }
        if (this.isResolved == null) {
            this.isResolved = false;
        }
        if (this.isIgnored == null) {
            this.isIgnored = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastSeen = LocalDateTime.now();
    }
}