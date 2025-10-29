package com.nova.billing.nova_billing_system.core;

import com.nova.billing.nova_billing_system.data.DomainType;

/**
 * [Core Interface]
 * 도메인(무선, 유선 등)별 계산 절차를 정의하는 전략 인터페이스.
 * (Strategy Pattern 적용)
 * [OCP] CalculationService가 이 인터페이스의 구현체를 모두 주입받습니다.
 */
public interface DomainBillingStrategy {

    /**
     * [전략 맵의 Key]
     * 이 전략이 처리하는 도메인 타입을 반환합니다.
     * (CalculationService가 Map을 구성할 때 Key로 사용)
     */
    DomainType getDomainType();

    /**
     * 해당 도메인의 요금 계산 절차(Pipeline)를 실행합니다.
     */
    void execute(BillingContext context);
}
