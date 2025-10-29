package com.nova.billing.nova_billing_system.domain.wired.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.engine.strategy.LateFeeCalculator;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import com.nova.billing.nova_billing_system.data.DomainType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * [V0.15 "1:1 작업자"] '유선' 도메인 전용 '가산금' 계산기
 * (LateFeeStep의 'allCalculators' 리스트(및 Map)에 자동으로 등록됨)
 */
@Slf4j
@Component
public class WiredLateFeeCalculator implements LateFeeCalculator {

    /**
     * [Key] "저는 유선(WIRED) 가산금 담당자입니다"
     */
    @Override
    public DomainType getDomainType() {
        return DomainType.WIRED;
    }

    @Override
    public List<ChargeItem> calculate(BillingContext context) {
        log.debug("    ... (WiredLateFeeCalculator) (V0.15) calculating...");
        
        // 유선 도메인의 가산금 로직 (예: 연체 여부 확인)
        if (context.getServiceAccount().isDelinquent()) {
            BigDecimal lateFeeAmount = new BigDecimal("5000"); // 데모용 정액
            return List.of(ChargeItem.newLateFee(lateFeeAmount));
        }
        
        return Collections.emptyList(); // 가산금 없음 (null이 아닌 빈 리스트 반환)
    }
}
