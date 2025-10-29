package com.nova.billing.nova_billing_system.domain.wired;

import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.PipelineType;
import com.nova.billing.nova_billing_system.core.engine.BaseFeeStep; // [V0.14] N:1 기본료 매니저
import com.nova.billing.nova_billing_system.core.engine.LateFeeStep; // [V0.15] 1:1 가산금 매니저
import com.nova.billing.nova_billing_system.core.engine.common.DiscountStep;
import com.nova.billing.nova_billing_system.core.engine.common.VatStep;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * [Pipeline 구현체] '유선 정기 청구'용 파이프라인
 * (V0.14와 V0.15의 Step을 모두 사용)
 */
@Component
public class WiredRegularPipeline extends CalculationPipeline {
    
    public WiredRegularPipeline(
            BaseFeeStep baseFeeStep,      // [V0.14] 공통 기본료 매니저
            LateFeeStep lateFeeStep,      // [V0.15] 공통 가산금 매니저
            DiscountStep discountStep,    // 공통 할인
            VatStep vatStep               // 공통 부가세
    ) {
        // (순서) 기본료(V0.14) -> 가산금(V0.15) -> 할인 -> 부가세
        super(List.of(baseFeeStep, lateFeeStep, discountStep, vatStep));
    }

    @Override
    public PipelineType getPipelineType() {
        return WiredPipelineType.REGULAR;
    }
}
