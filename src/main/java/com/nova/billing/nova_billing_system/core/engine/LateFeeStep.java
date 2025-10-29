package com.nova.billing.nova_billing_system.core.engine;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationStep;
import com.nova.billing.nova_billing_system.core.engine.strategy.LateFeeCalculator;
import com.nova.billing.nova_billing_system.data.DomainType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * [V0.15 핵심 Step - "1:1 매니저"]
 * 가산금 계산 Step (Strategy Map Pattern)
 * [OCP 만족]
 * Spring에 등록된 모든 LateFeeCalculator 빈("가산금 작업자 명부")을 주입받아,
 * PostConstruct 시점에 Map("전화번호부")을 생성합니다.
 * 도메인에 맞는 '단 하나'의 계산기를 '직접 호출' 방식으로 실행합니다.
 */
@Slf4j
@Component // (이 Step은 'WiredRegularPipeline' 등 필요한 파이프라인에 주입됨)
@RequiredArgsConstructor
public class LateFeeStep implements CalculationStep {

    // 1. [DIP] Spring이 모든 '가산금 작업자' Bean을 주입
    private final List<LateFeeCalculator> allCalculators;

    // 2. [핵심] '전화번호부' (Key: DomainType, Value: 해당 도메인 담당자)
    private final Map<DomainType, LateFeeCalculator> calculatorMap = new EnumMap<>(DomainType.class);

    /**
     * [OCP] '전화번호부(Map)'를 동적으로 완성합니다.
     * 'IotLateFeeCalculator'가 추가되어도 이 코드는 수정되지 않습니다.
     */
    @PostConstruct
    public void initializeCalculatorMap() {
        log.info("Initializing LateFeeStep (V0.15 Strategy Map)... Found {} calculators.", allCalculators.size());
        allCalculators.forEach(calculator -> {
            log.info("  -> Registering LateFee Calculator: [{}] for Domain: [{}]",
                calculator.getClass().getSimpleName(), calculator.getDomainType());
            calculatorMap.put(calculator.getDomainType(), calculator);
        });
    }

    @Override
    public void process(BillingContext context) {
        log.debug("  - (LateFeeStep) Finding calculator for domain (V0.15 Strategy Map): {}", context.getServiceAccount().getDomainType());
        
        // 3. [핵심] '룰 엔진(방송)'이 아닌 'Map.get(직접 호출)' 사용 (O(1))
        LateFeeCalculator calculator = calculatorMap.get(context.getServiceAccount().getDomainType());

        if (calculator != null) {
            log.debug("    -> Found calculator: [{}], executing...", calculator.getClass().getSimpleName());
            // 4. 담당자 1명을 찾아 즉시 실행
            context.addChargeItems(calculator.calculate(context));
        } else {
            // 해당 도메인의 가산금 로직이 없는 경우 (예: 구독 도메인)
            log.debug("    -> No LateFee calculator found for this domain. Skipping.");
        }
    }
}
