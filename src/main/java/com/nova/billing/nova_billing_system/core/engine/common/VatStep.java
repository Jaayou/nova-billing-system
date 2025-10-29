package com.nova.billing.nova_billing_system.core.engine.common;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationStep;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * [Common Step] 부가세 계산
 * (주의: 항상 Pipeline의 마지막 순서로 실행되어야 함)
 */
@Slf4j
@Component
public class VatStep implements CalculationStep {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.1");

    @Override
    public void process(BillingContext context) {
        log.debug("  - (VatStep) Calculating VAT...");
        // Context에서 현재까지의 과세 대상 금액 합계(기본료+구독료-할인 등)를 가져옵니다.
        BigDecimal taxableAmount = context.getTaxableAmount();
        
        if (taxableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("    -> Taxable amount is zero or negative. Skipping VAT.");
            return;
        }

        BigDecimal vatAmount = taxableAmount.multiply(VAT_RATE)
                                    .setScale(0, RoundingMode.HALF_UP);

        if (vatAmount.compareTo(BigDecimal.ZERO) > 0) {
            context.addChargeItem(ChargeItem.newVat(vatAmount));
            log.debug("    -> VAT Applied: {}", vatAmount);
        }
    }
}
