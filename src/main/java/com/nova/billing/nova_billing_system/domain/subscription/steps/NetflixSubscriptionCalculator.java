package com.nova.billing.nova_billing_system.domain.subscription.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Collections;

/**
 * [V0.14 "작업자"] '넷플릭스' 월정액 계산기
 * (BaseFeeStep의 'allCalculators' 리스트에 자동으로 등록됨)
 */
@Slf4j
@Component
public class NetflixSubscriptionCalculator extends AbstractSubscriptionFeeCalculator {

    @Override
    protected boolean supportsSubscription(BillingContext context) {
        // [SRP] '상품' 검사만 수행
        return context.getProductHistory().contains("NETFLIX");
    }

    @Override
    public List<ChargeItem> calculate(BillingContext context) {
        log.debug("    ... (NetflixSubscriptionCalculator) (V0.14) calculating...");
        BigDecimal amount = new BigDecimal("14900");
        return List.of(ChargeItem.newSubscriptionFee("넷플릭스 프리미엄", amount));
    }
}
