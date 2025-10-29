package com.nova.billing.nova_billing_system.domain.wired.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

/**
 * [V0.14 "작업자"] '기가 인터넷' 요금제 계산기
 * (BaseFeeStep의 'allCalculators' 리스트에 자동으로 등록됨)
 */
@Slf4j
@Component
public class GigaInternetCalculator extends AbstractWiredBaseFeeCalculator {

    @Override
    protected boolean supportsWired(BillingContext context) {
        // [SRP] '상품' 검사만 수행
        return context.getProductHistory().contains("GIGA_INET");
    }

    @Override
    public List<ChargeItem> calculate(BillingContext context) {
        log.debug("    ... (GigaInternetCalculator) calculating...");
        BigDecimal amount = new BigDecimal("44000"); // 기가 인터넷
        return List.of(ChargeItem.newBaseFee("기가 인터넷", amount));
    }
}
