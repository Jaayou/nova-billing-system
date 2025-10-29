package com.nova.billing.nova_billing_system.domain.subscription.steps;

import org.h2.schema.Domain;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.engine.strategy.BaseFeeCalculator;
import com.nova.billing.nova_billing_system.data.DomainType;

/**
 * [V0.14 "팀장"] '구독' 도메인 전용 추상 계산기
 * '구독 도메인'인지 검사하는 책임을 캡슐화합니다.
 */
public abstract class AbstractSubscriptionFeeCalculator implements BaseFeeCalculator {

    @Override
    public final boolean supports(BillingContext context) {
        // 1. '팀장'의 1차 책임: "도메인 검사"
        if (context.getServiceAccount().getDomainType() != DomainType.SUBSCRIPTION) {
            return false; // "우리(구독) 팀 일이 아닙니다."
        }
        // 2. '팀장'의 2차 책임: "팀원(작업자)에게 세부 업무 위임"
        return this.supportsSubscription(context);
    }
    
    // '작업자'(예: NetflixCalculator)가 구현할 세부 조건
    protected abstract boolean supportsSubscription(BillingContext context);
}
