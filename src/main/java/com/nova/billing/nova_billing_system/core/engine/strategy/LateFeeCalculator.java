package com.nova.billing.nova_billing_system.core.engine.strategy;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import com.nova.billing.nova_billing_system.data.DomainType;
import java.util.List;

/**
 * [V0.15 핵심 인터페이스 - "사규 2"]
 * '1:1' 관계의 가산금 계산기 인터페이스
 * LateFeeStep('매니저')이 이 인터페이스를 구현한 '작업자'들을 Map으로 관리합니다.
 */
public interface LateFeeCalculator {

    /**
     * [전략 맵의 Key]
     * 이 계산기가 담당하는 도메인 타입을 반환합니다.
     */
    DomainType getDomainType();

    /**
     * 실제 가산금 계산 로직
     */
    List<ChargeItem> calculate(BillingContext context);
}
