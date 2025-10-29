package com.nova.billing.nova_billing_system.core;

import com.nova.billing.nova_billing_system.data.Bill;
import com.nova.billing.nova_billing_system.data.CalculationParameter;
import com.nova.billing.nova_billing_system.data.DomainType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * [Core Service] ★ 요금 계산 코어 엔진의 메인 Facade Service ★
 * [OCP의 정점] & [SoC]
 * Batch/API 등 '실행 환경'과 '도메인 로직'을 분리하는 관문입니다.
 * Spring에 등록된 모든 DomainBillingStrategy 빈을 주입받아 Map을 동적으로 구성합니다.
 * (SoC: 'IoT' 도메인이 추가되어도 이 코드는 수정되지 않습니다.)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CalculationService {

    private final BillingContextFactory contextFactory;
    
    // 1. [DIP] Spring이 @Service로 등록된 모든 Strategy 구현체를 주입 (무선, 유선, 구독 등)
    private final List<DomainBillingStrategy> allStrategies;

    // 2. 동적으로 구성될 전략 맵 (Key: DomainType) (Strategy Map Pattern)
    private final Map<DomainType, DomainBillingStrategy> strategyMap = new EnumMap<>(DomainType.class);

    /**
     * [OCP] 빈 생성 및 주입이 완료된 후, strategyMap을 동적으로 완성합니다.
     * 'IoT' 전략이 추가되어도 이 코드는 수정되지 않고,
     * 'allStrategies' 리스트에 포함되어 'strategyMap'에 자동 등록됩니다.
     */
    @PostConstruct
    public void initializeStrategyMap() {
        log.info("Initializing CalculationService... Found {} strategies.", allStrategies.size());
        allStrategies.forEach(strategy -> {
            log.info("  -> Registering Strategy: [{}] for Domain: [{}]", 
                strategy.getClass().getSimpleName(), strategy.getDomainType());
            strategyMap.put(strategy.getDomainType(), strategy);
        });
    }

    /**
     * 요금 계산 실행 (메인 진입점)
     * (Batch Processor 또는 API Controller가 이 메소드를 호출합니다)
     */
    public Bill calculate(CalculationParameter parameter) {
        long startTime = System.currentTimeMillis();
        log.info("[CalculationService] Start calculation for SVC_MGMT_NUM={}", 
            parameter.serviceAccount().getSvcMgmtNum());

        // 1. [Factory] 컨텍스트 생성 위임
        BillingContext context = contextFactory.createFrom(parameter);

        // 2. [Strategy Map] 도메인에 맞는 전략(Strategy) 조회 (O(1))
        DomainType domain = parameter.serviceAccount().getDomainType();
        DomainBillingStrategy strategy = Optional.ofNullable(strategyMap.get(domain))
            .orElseThrow(() -> new IllegalStateException("No billing strategy found for domain: " + domain));

        log.debug("Using Strategy: [{}] for Domain: [{}]", 
            strategy.getClass().getSimpleName(), domain);

        // 3. [DIP] 전략 실행 (전략이 내부적으로 Pipeline 선택 및 실행)
        strategy.execute(context);

        // 4. 최종 결과(Bill) 생성
        Bill finalBill = context.toBill();

        log.info("[CalculationService] Finished calculation. Total Amount: {}, Elapsed: {}ms", 
            finalBill.getTotalAmount(), (System.currentTimeMillis() - startTime));

        // 5. DB 저장을 위해 Bill 엔티티 반환 (Processor -> Writer)
        return finalBill;
    }
}

