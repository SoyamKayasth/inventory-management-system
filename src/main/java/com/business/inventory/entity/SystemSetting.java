package com.business.inventory.entity;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import com.business.inventory.enums.*;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name="system_settings")
public class SystemSetting {
    @Id private Long id;
    @Column(name="key")
    private String key;
    @Column(name="value")
    private String value;
    @Column(name="updated_by")
    private Long updatedBy;
    @Column(name="updated_at")
    private Instant updatedAt;

}
