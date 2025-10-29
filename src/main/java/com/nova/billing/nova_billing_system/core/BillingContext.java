package com.nova.billing.nova_billing_system.core;

import com.nova.billing.nova_billing_system.data.Bill;
import com.nova.billing.nova_billing_system.data.CalculationParameter;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import com.nova.billing.nova_billing_system.data.ServiceAccount;
import com.nova.billing.nova_billing_system.data.cache.PartitionCache;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * [Core]
 * 단일 요금 계산 작업을 위한 모든 정보를 담는 '컨텍스트' 객체 (Mutable)
 * 계산 Pipeline을 거치면서 상태(chargeItems)가 누적됩니다.
 * (Context Object Pattern 적용)
 */
@Getter
public class BillingContext {

    // --- 입력 데이터 (불변) ---
    private final CalculationParameter parameter;
    private final PartitionCache cache;
    private final ServiceAccount serviceAccount;
    private final String productHistory;

    // --- 계산 중 참고 데이터 (불변) ---
    private final boolean isFamilyDiscountTarget;

    // --- 계산 결과 (가변) ---
    private final List<ChargeItem> chargeItems;

    /**
     * BillingContextFactory를 통해서만 생성됩니다.
     */
    protected BillingContext(CalculationParameter parameter, PartitionCache cache) {
        // 1. 불변 입력값 세팅
        this.parameter = parameter;
        this.cache = cache;
        this.serviceAccount = parameter.serviceAccount();
        this.productHistory = serviceAccount.getProductHistory();
        this.chargeItems = new ArrayList<>();

        // 2. [Factory 책임] 생성 시점에 필요한 데이터 Pre-fetching
        this.isFamilyDiscountTarget = cache.isEligibleForFamilyDiscount(serviceAccount);
    }

    // --- Context 기능 메소드들 ---
    
    /**
     * 계산 Step에서 요금 항목을 추가합니다.
     */
    public void addChargeItem(ChargeItem item) {
        this.chargeItems.add(item);
    }

    /**
     * 여러 항목을 동시에 추가합니다.
     */
    public void addChargeItems(List<ChargeItem> items) {
        this.chargeItems.addAll(items);
    }
    
    /**
     * 과세 대상 항목(기본료, 구독료 등 'TAXABLE' 항목)의 합계를 반환합니다.
     * (VatStep에서 사용)
     */
    public BigDecimal getTaxableAmount() {
        return chargeItems.stream()
            .filter(item -> "TAXABLE".equals(item.getTaxType()))
            .map(ChargeItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 계산이 완료된 후, 최종 Bill 엔티티 객체를 생성합니다.
     * (Batch Writer에게 전달됨)
     * @return DB에 저장될 Bill 엔티티
     */
    public Bill toBill() {
        return new Bill(
            this.serviceAccount.getSvcMgmtNum(),
            this.chargeItems
        );
    }
}

