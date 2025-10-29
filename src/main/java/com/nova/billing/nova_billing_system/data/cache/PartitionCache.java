package com.nova.billing.nova_billing_system.data.cache;

import com.nova.billing.nova_billing_system.data.ServiceAccount;
//import org.springframework.stereotype.Repository;

/**
 * 요금 계산에 필요한 데이터를 조회하는 저장소 인터페이스 (Mock)
 * (BillingContextFactory가 사용)
 * 실제 구현체는 DB Repository 또는 Redis 캐시 구현체가 됩니다.
 */
public interface PartitionCache {
    /**
     * (예시) 할인 대상 여부 조회
     */
    boolean isEligibleForFamilyDiscount(ServiceAccount account);
}
