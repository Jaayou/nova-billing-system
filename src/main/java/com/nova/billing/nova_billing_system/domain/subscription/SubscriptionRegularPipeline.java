package com.nova.billing.nova_billing_system.domain.subscription;

import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.PipelineType;
import com.nova.billing.nova_billing_system.core.engine.BaseFeeStep; // [V0.14] 공통 디스패처
import com.nova.billing.nova_billing_system.core.engine.common.VatStep;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * [Pipeline 구현체] '구독 정기 청구'용 파이프라인
 * (SubscriptionBillingStrategy가 직접 주입받아 사용)
 */
@Component
public class SubscriptionRegularPipeline extends CalculationPipeline {
    
    public SubscriptionRegularPipeline(
            BaseFeeStep baseFeeStep, // [V0.14] "기본료 매니저"
            VatStep vatStep) {
        // (순서) 기본료(V0.14: 넷플릭스, 디즈니 동시 처리) -> 부가세
        super(List.of(baseFeeStep, vatStep));
    }

    @Override
    public PipelineType getPipelineType() {
        return SubscriptionPipelineType.MONTHLY_FLAT_RATE;
    }
}
