package com.nova.billing.nova_billing_system.batch.jpa;

import com.nova.billing.nova_billing_system.data.ServiceAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * ServiceAccount 원장 테이블용 JPA 리포지토리
 * (Spring Batch의 JpaPagingItemReader가 내부적으로 사용)
 */
@Repository
public interface ServiceAccountRepository extends JpaRepository<ServiceAccount, Long> {
}
