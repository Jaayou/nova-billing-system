package com.nova.billing.nova_billing_system.domain.wireless;

import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.PipelineType;
import com.nova.billing.nova_billing_system.core.engine.BaseFeeStep;
import com.nova.billing.nova_billing_system.core.engine.common.VatStep;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * [Pipeline 구현체] '무선 해지 청구'용 파이프라인 (데모용)
 * (할인(DiscountStep)이 빠지고, 위약금(PenaltyStep)이 들어갈 수 있음)
 */
@Component
public class WirelessHotbillPipeline extends CalculationPipeline {
    
    public WirelessHotbillPipeline(
            BaseFeeStep baseFeeStep,
            // PenaltyStep penaltyStep, // (위약금 Step이 있다면 여기에 주입)
            VatStep vatStep) {
        // (순서) 기본료(일할) -> (위약금) -> 부가세
        super(List.of(baseFeeStep, /* penaltyStep, */ vatStep));
    }

    @Override
    public PipelineType getPipelineType() {
        return WirelessPipelineType.HOTBILL_B2C;
    }
}
