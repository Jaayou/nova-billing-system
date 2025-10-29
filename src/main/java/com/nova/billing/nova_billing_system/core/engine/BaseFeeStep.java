package com.nova.billing.nova_billing_system.core.engine;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationStep;
import com.nova.billing.nova_billing_system.core.engine.strategy.BaseFeeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * [V0.14 핵심 Step - "N:1 매니저"]
 * 기본료 계산 Step (Rules Engine Dispatcher 역할)
 * [OCP 만족]
 * Spring에 등록된 모든 BaseFeeCalculator 빈("전체 직원 명부")을 주입받아,
 * 'supports()'가 true인 '모든' 계산기를 '방송(Broadcast)' 방식으로 실행합니다.
 * (예: 'LTE 요금'과 '넷플릭스 요금'이 한 고객에게 동시에 계산될 수 있음)
 */
@Slf4j
@Component // 모든 파이프라인에서 이 Step을 주입받아 사용합니다.
@RequiredArgsConstructor
public class BaseFeeStep implements CalculationStep {

    // [DIP] Spring이 @Component로 등록된 모든 BaseFeeCalculator 구현체를 주입합니다.
    private final List<BaseFeeCalculator> allCalculators;

    @Override
    public void process(BillingContext context) {
        log.debug("  - (BaseFeeStep) Dispatching BaseFee Calculators (V0.14 Rules Engine)...");

        // [V0.14 핵심 로직 - Rules Engine 실행]
        allCalculators.stream()
            // 1. "방송": 이 context 처리할 수 있는 사람? (supports() 호출)
            .filter(calculator -> {
                boolean supported = calculator.supports(context);
                if (supported) {
                    log.debug("    -> Calculator [{}] supports this context.", 
                        calculator.getClass().getSimpleName());
                }
                return supported;
            })
            // 2. "실행": 통과된 작업자들 일 시키기 (calculate() 호출)
            .flatMap(calculator -> calculator.calculate(context).stream())
            // 3. "취합": 결과물을 context에 추가
            .forEach(context::addChargeItem);
    }
}

