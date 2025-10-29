package com.nova.billing.nova_billing_system.domain.wired.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.engine.strategy.BaseFeeCalculator;
import com.nova.billing.nova_billing_system.data.DomainType;

/**
 * [V0.14 "팀장"] '유선' 도메인 전용 추상 계산기 (기본료용)
 */
public abstract class AbstractWiredBaseFeeCalculator implements BaseFeeCalculator {

    @Override
    public final boolean supports(BillingContext context) {
        if (context.getServiceAccount().getDomainType() != DomainType.WIRED) {
            return false; // "유선 팀 일이 아닙니다."
        }
        return this.supportsWired(context);
    }
    
    // 유선 도메인 내의 세부 상품(예: 기가인터넷, BIZ인터넷) 검사
    protected abstract boolean supportsWired(BillingContext context);
}
