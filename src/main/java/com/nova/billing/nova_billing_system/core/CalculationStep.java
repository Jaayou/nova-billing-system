package com.nova.billing.nova_billing_system.core;

/**
 * [Core Interface]
 * 요금 계산의 가장 작은 단위(Step)를 정의하는 인터페이스. (SRP 원칙)
 * (예: BaseFeeStep, DiscountStep, VatStep)
 * (Pipeline Pattern의 'Step')
 */
@FunctionalInterface
public interface CalculationStep {
    /**
     * 주어진 컨텍스트를 기반으로 계산을 수행하고,
     * 결과를 컨텍스트(chargeItems)에 추가합니다.
     * (Context Object Pattern 적용)
     */
    void process(BillingContext context);
}

