package com.nova.billing.nova_billing_system.data;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [Batch Reader 대상]
 * 계산 대상이 되는 '서비스 계정 원장' 엔티티입니다.
 * Spring Batch ItemReader가 이 엔티티를 DB에서 읽어옵니다.
 */
@Entity
@Getter
@NoArgsConstructor // JPA는 기본 생성자가 필요합니다.
public class ServiceAccount {

    @Id
    private Long svcMgmtNum; // 서비스관리번호 (PK)

    @Enumerated(EnumType.STRING)
    private DomainType domainType; // 무선, 유선, 구독

    private String customerType; // B2C, B2B
    private String customerGrade; // VIP, GOLD

    private boolean isDelinquent; // 연체 여부 (유선 가산금 계산용)

    /**
     * 가입 상품 이력 (예: "...NETFLIX...DISNEY...LTE_5G...")
     * (BillingContextFactory가 이 정보를 조회합니다.)
     */
    private String productHistory; 
}