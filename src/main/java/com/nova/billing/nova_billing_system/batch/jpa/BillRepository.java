package com.nova.billing.nova_billing_system.batch.jpa;

import com.nova.billing.nova_billing_system.data.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Bill 청구서 테이블용 JPA 리포지토리
 * (Spring Batch의 JpaItemWriter가 내부적으로 사용)
 */
@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
}
