package com.nova.billing.nova_billing_system.domain.wireless.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.engine.strategy.BaseFeeCalculator;
import com.nova.billing.nova_billing_system.data.DomainType;

/**
 * [V0.14 "팀장"] '무선' 도메인 전용 추상 계산기
 * '무선 도메인'인지 검사하는 책임을 캡슐화합니다. (SRP, DRY)
 * (BaseFeeStep의 'allCalculators' 리스트에 포함됨)
 */
public abstract class AbstractWirelessBaseFeeCalculator implements BaseFeeCalculator {

    /**
     * [Template Method]
     * 1. '팀장'의 1차 책임: "도메인 검사"
     * 2. '팀장'의 2차 책임: "팀원(작업자)에게 세부 업무 위임"
     */
    @Override
    public final boolean supports(BillingContext context) {
        if (context.getServiceAccount().getDomainType() != DomainType.WIRELESS) {
            return false; // "우리(무선) 팀 일이 아닙니다."
        }
        return this.supportsWireless(context);
    }

    /**
     * '작업자'(예: LteCalculator)가 구현할 세부 조건
     * (이 메소드가 호출될 땐 이미 '무선' 도메인임이 보장됨)
     */
    protected abstract boolean supportsWireless(BillingContext context);
}
