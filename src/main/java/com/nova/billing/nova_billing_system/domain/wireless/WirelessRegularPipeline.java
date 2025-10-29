package com.nova.billing.nova_billing_system.domain.wireless;

import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.PipelineType;
import com.nova.billing.nova_billing_system.core.engine.BaseFeeStep; // [중요] V0.14 공통 디스패처
import com.nova.billing.nova_billing_system.core.engine.common.DiscountStep;
import com.nova.billing.nova_billing_system.core.engine.common.VatStep;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * [Pipeline 구현체] '무선 정기 청구'용 파이프라인
 * (WirelessPipelineLocator에 의해 동적으로 등록됨)
 */
@Component
public class WirelessRegularPipeline extends CalculationPipeline {

    /**
     * [생성자 주입]
     * Spring이 '부품'들을 주입하면, '순서'를 정의하여 부모(CalculationPipeline)에게 전달합니다.
     */
    public WirelessRegularPipeline(
            BaseFeeStep baseFeeStep, // [V0.14] "기본료 매니저"
            DiscountStep discountStep,
            VatStep vatStep) {
        // (순서) 기본료 -> 할인 -> 부가세
        super(List.of(baseFeeStep, discountStep, vatStep));
    }

    /**
     * [Locator Key] "저는 정기 B2C 매뉴얼입니다"
     */
    @Override
    public PipelineType getPipelineType() {
        return WirelessPipelineType.REGULAR_B2C;
    }
}
