package com.nova.billing.nova_billing_system.domain.wired;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.DomainBillingStrategy;
import com.nova.billing.nova_billing_system.data.DomainType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * [Strategy] '유선 도메인' 전략 구현체 ('총괄 팀장')
 * (CalculationService('사장')에 의해 자동으로 등록됨)
 */
@Slf4j
@Service 
@RequiredArgsConstructor
public class WiredBillingStrategy implements DomainBillingStrategy {

    private final WiredPipelineLocator pipelineLocator; // 유선 전용 Locator

    @Override
    public DomainType getDomainType() {
        return DomainType.WIRED; // "저는 유선 담당입니다"
    }

    @Override
    public void execute(BillingContext context) {
        log.debug("[WiredStrategy] Executing strategy...");
        CalculationPipeline pipeline = pipelineLocator.getPipeline(context);
        pipeline.execute(context);
    }
}