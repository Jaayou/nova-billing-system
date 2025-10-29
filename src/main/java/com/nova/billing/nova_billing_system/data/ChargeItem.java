package com.nova.billing.nova_billing_system.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * [Batch Writer 대상]
 * 계산된 개별 요금 항목 엔티티입니다. (Bill에 종속됨)
 */
@Entity
@Getter
@NoArgsConstructor
public class ChargeItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId; // 항목 ID (PK)

    // Bill과의 관계는 Bill 엔티티에서 @OneToMany로 정의됨 (FK: bill_id)

    private String itemName; // 항목명 (예: "LTE 안심 5G")

    @Enumerated(EnumType.STRING)
    private ItemType itemType; // 항목 유형 (예: BASE_FEE)

    private BigDecimal amount; // 금액 (음수 가능, 예: 할인)
    private String taxType; // 과세 유형 (예: "TAXABLE", "TAX_FREE")

    /**
     * ChargeItem을 생성하는 정적 팩토리 메소드 (편의용)
     */
    private ChargeItem(String itemName, ItemType itemType, BigDecimal amount, String taxType) {
        this.itemName = itemName;
        this.itemType = itemType;
        this.amount = amount;
        this.taxType = taxType;
    }

    // (정적 팩토리 메소드들)
    public static ChargeItem newBaseFee(String name, BigDecimal amount) {
        return new ChargeItem(name, ItemType.BASE_FEE, amount, "TAXABLE");
    }

    public static ChargeItem newSubscriptionFee(String name, BigDecimal amount) {
        return new ChargeItem(name, ItemType.SUBSCRIPTION_FEE, amount, "TAXABLE");
    }

    public static ChargeItem newDiscount(String name, BigDecimal amount) {
        // 할인은 음수로 처리
        return new ChargeItem(name, ItemType.DISCOUNT, amount.negate(), "TAXABLE");
    }

    public static ChargeItem newLateFee(BigDecimal amount) {
        // 가산금(연체료)은 비과세 항목(TAX_FREE)이라고 가정
        return new ChargeItem("연체 가산금", ItemType.LATE_FEE, amount, "TAX_FREE");
    }

    public static ChargeItem newVat(BigDecimal amount) {
        return new ChargeItem("부가세", ItemType.VAT, amount, "TAXABLE");
    }
}
