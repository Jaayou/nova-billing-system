package com.nova.billing.nova_billing_system.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * [Batch Writer 대상]
 * 최종 요금 계산 결과(청구서) 엔티티입니다.
 * ItemWriter가 이 엔티티를 DB에 저장합니다.
 */
@Entity
@Getter
@NoArgsConstructor
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billId; // 청구 ID (PK)

    private Long serviceManagementNumber; // 서비스관리번호
    private BigDecimal totalAmount; // 최종 청구 금액

    /**
     * [JPA] Bill과 ChargeItem은 1:N 관계입니다.
     * Bill 저장 시 ChargeItem 리스트도 함께 저장(CascadeType.ALL)됩니다.
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id") // ChargeItem 테이블에 'bill_id' FK가 생깁니다.
    private List<ChargeItem> chargeItems = new ArrayList<>();

    /**
     * BillingContext가 toBill() 호출 시 이 생성자를 사용합니다.
     * (Bill 엔티티 생성 시점에 totalAmount를 미리 계산하고, 항목들을 편입시킵니다.)
     */
    public Bill(Long serviceManagementNumber, List<ChargeItem> chargeItems) {
        this.serviceManagementNumber = serviceManagementNumber;
        this.chargeItems.addAll(chargeItems); // 방어적 복사
        
        // 최종 합계 금액 계산
        this.totalAmount = chargeItems.stream()
            .map(ChargeItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
