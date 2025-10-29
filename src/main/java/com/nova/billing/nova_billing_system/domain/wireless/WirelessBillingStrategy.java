package com.nova.billing.nova_billing_system.domain.wireless;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.DomainBillingStrategy;
import com.nova.billing.nova_billing_system.data.DomainType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * [Strategy] '무선 도메인' 전략 구현체 ('총괄 팀장')
 * (CalculationService('사장')에 의해 자동으로 등록됨)
 */
@Slf4j
@Service 
@RequiredArgsConstructor
public class WirelessBillingStrategy implements DomainBillingStrategy {

    // [DIP] '비서'(Locator)에게 의존
    private final WirelessPipelineLocator pipelineLocator; 

    /**
     * [Key] "저는 무선 담당입니다"
     */
    @Override
    public DomainType getDomainType() {
        return DomainType.WIRELESS;
    }

    /**
     * '사장'의 지시(execute)를 받아,
     * '시나리오'를 판단하고 '비서'(Locator)에게 '매뉴얼'을 찾아오게 시켜 실행
     */
    @Override
    public void execute(BillingContext context) {
        log.debug("[WirelessStrategy] Executing strategy...");
        CalculationPipeline pipeline = pipelineLocator.getPipeline(context);
        pipeline.execute(context);
    }
}
