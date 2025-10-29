package com.nova.billing.nova_billing_system.domain.subscription;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.DomainBillingStrategy;
import com.nova.billing.nova_billing_system.data.DomainType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * [Strategy] '구독 도메인' 전략 구현체 ('총괄 팀장' - 단순형)
 * (CalculationService('사장')에 의해 자동으로 등록됨)
 *
 * (이 도메인은 시나리오가 1개뿐이라 'Locator' 없이 'Pipeline'을 직접 주입받습니다.)
 */
@Slf4j
@Service 
@RequiredArgsConstructor
public class SubscriptionBillingStrategy implements DomainBillingStrategy {

    // [DIP] 'Locator' 대신, 이 도메인이 사용할 유일한 파이프라인을 직접 주입
    private final SubscriptionRegularPipeline regularPipeline;

    @Override
    public DomainType getDomainType() {
        return DomainType.SUBSCRIPTION; // "저는 구독 담당입니다"
    }

    /**
     * '사장'의 지시(execute)를 받아,
     * (시나리오 판단 없이) 주입받은 '정기 매뉴얼'을 직접 실행
     */
    @Override
    public void execute(BillingContext context) {
        log.debug("[SubscriptionStrategy] Executing strategy...");
        regularPipeline.execute(context);
    }
}
