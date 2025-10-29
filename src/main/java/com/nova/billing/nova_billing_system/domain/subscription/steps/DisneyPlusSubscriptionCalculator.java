package com.nova.billing.nova_billing_system.domain.subscription.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Collections;

/**
 * [V0.14 "작업자"] '디즈니+' 월정액 계산기
 * (BaseFeeStep은 이 계산기와 Netflix 계산기를 '동시에' 실행합니다)
 */
@Slf4j
@Component
public class DisneyPlusSubscriptionCalculator extends AbstractSubscriptionFeeCalculator {

    @Override
    protected boolean supportsSubscription(BillingContext context) {
        // [SRP] '상품' 검사만 수행
        return context.getProductHistory().contains("DISNEY");
    }

    @Override
    public List<ChargeItem> calculate(BillingContext context) {
        log.debug("    ... (DisneyPlusSubscriptionCalculator) (V0.14) calculating...");
        BigDecimal amount = new BigDecimal("9900");
        return List.of(ChargeItem.newSubscriptionFee("디즈니+ 월 구독료", amount));
    }
}