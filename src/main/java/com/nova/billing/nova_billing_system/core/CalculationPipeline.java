package com.nova.billing.nova_billing_system.core;

import lombok.extern.slf4j.Slf4j;
import java.util.List;

/**
 * [Core Abstract Class]
 * 계산 Step들의 '순서'를 정의하는 파이프라인 (추상 클래스).
 * (Pipeline Pattern의 'Pipeline')
 * [OCP] 하위 구현체(예: WirelessRegularPipeline)가 @Component로 등록됩니다.
 */
@Slf4j
public abstract class CalculationPipeline {

    /**
     * 이 파이프라인이 실행할 Step들의 '순서' 리스트
     */
    protected final List<CalculationStep> steps;

    /**
     * [생성자 주입]
     * 하위 구현체(파이프라인)가 생성될 때, Spring이 주입해준
     * Step Bean들을 이 생성자를 통해 전달받아 '순서'를 정의합니다.
     */
    protected CalculationPipeline(List<CalculationStep> steps) {
        this.steps = steps;
    }

    /**
     * 파이프라인을 실행합니다. (Template Method 패턴)
     * 주입된 Step들을 '순서대로' 순차 실행합니다.
     */
    public void execute(BillingContext context) {
        log.info(">>> Executing Pipeline: [{}], Total Steps: {}", 
            this.getPipelineType(), steps.size());
        
        for (CalculationStep step : this.steps) {
            log.debug("  ... processing Step: [{}]", step.getClass().getSimpleName());
            step.process(context);
        }
        
        log.info("<<< Finished Pipeline: [{}]", this.getPipelineType());
    }

    /**
     * [Locator가 사용할 핵심 메소드]
     * 이 파이프라인의 고유 타입을 반환합니다.
     * @return PipelineType (예: WirelessPipelineType.REGULAR_B2C)
     */
    public abstract PipelineType getPipelineType();
}

