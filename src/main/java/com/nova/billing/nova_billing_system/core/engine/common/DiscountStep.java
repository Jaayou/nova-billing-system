package com.nova.billing.nova_billing_system.core.engine.common;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationStep;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * [Common Step] 공통 할인 계산
 * (모든 도메인 파이프라인에서 공용으로 사용 가능)
 * (데모용: VIP 등급이면 10,000원 할인)
 */
@Slf4j
@Component
public class DiscountStep implements CalculationStep {
    @Override
    public void process(BillingContext context) {
        log.debug("  - (DiscountStep) Checking common discounts...");
        // BillingContextFactory가 미리 조회해 둔 'isFamilyDiscountTarget' 사용
        // (예시: VIP 등급 할인)
        if ("VIP".equals(context.getServiceAccount().getCustomerGrade())) {
            log.debug("    -> Applying VIP discount.");
            context.addChargeItem(
                ChargeItem.newDiscount("VIP 등급 할인", new BigDecimal("10000"))
            );
        }
    }
}
