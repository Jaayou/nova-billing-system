package com.nova.billing.nova_billing_system.core;

import com.nova.billing.nova_billing_system.data.CalculationParameter;
import com.nova.billing.nova_billing_system.data.cache.PartitionCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * [Core]
 * BillingContext를 생성하는 팩토리 클래스. (Factory Pattern 적용)
 * '생성'의 책임(DB/캐시 조회)을 '사용'의 책임(CalculationService)과 분리합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillingContextFactory {

    private final PartitionCache partitionCache; // 실제 캐시 구현체 주입
    
    /**
     * 계산 요청 파라미터를 기반으로 BillingContext를 생성합니다.
     */
    public BillingContext createFrom(CalculationParameter parameter) {
        log.info("[ContextFactory] Creating context for SVC_MGMT_NUM={}", 
            parameter.serviceAccount().getSvcMgmtNum());

        // 생성자 내부에서 필요한 데이터를 Pre-fetching 합니다.
        // (예: isFamilyDiscountTarget 조회)
        return new BillingContext(parameter, partitionCache);
    }
}

