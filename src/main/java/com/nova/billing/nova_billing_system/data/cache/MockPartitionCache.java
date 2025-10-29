package com.nova.billing.nova_billing_system.data.cache;

import com.nova.billing.nova_billing_system.data.ServiceAccount;
import org.springframework.stereotype.Repository;

/**
 * PartitionCache 인터페이스의 Mock 구현체 (테스트/데모용)
 */
@Repository
class MockPartitionCache implements PartitionCache {
    @Override
    public boolean isEligibleForFamilyDiscount(ServiceAccount account) {
        // (가정) VIP 등급 고객은 결합 할인 대상
        return "VIP".equals(account.getCustomerGrade());
    }
}
