package com.supportflow.customers.entity;

import com.supportflow.common.model.BaseEntity;
import com.supportflow.customers.enums.CustomerStatus;
import com.supportflow.customers.enums.SupportPlan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String legalName;

    @Column(nullable = false, length = 180)
    private String tradeName;

    @Column(nullable = false, length = 40, unique = true)
    private String rucOrTaxId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CustomerStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SupportPlan supportPlan;
}
