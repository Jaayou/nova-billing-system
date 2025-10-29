package com.nova.billing.nova_billing_system.domain.wireless.steps;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

/**
 * [V0.14 "작업자"] 'LTE' 요금제 계산기
 * (BaseFeeStep의 'allCalculators' 리스트에 자동으로 등록됨)
 */
@Slf4j
@Component
public class LteBaseFeeCalculator extends AbstractWirelessBaseFeeCalculator {

    /**
     * [SRP] '팀장'이 도메인 검사는 끝냈으므로, '상품' 검사만 수행
     */
    @Override
    protected boolean supportsWireless(BillingContext context) {
        return context.getProductHistory().contains("LTE_5G");
    }

    @Override
    public List<ChargeItem> calculate(BillingContext context) {
        log.debug("    ... (LteBaseFeeCalculator) calculating...");
        BigDecimal amount = new BigDecimal("55000"); // 5G 요금제
        return List.of(ChargeItem.newBaseFee("LTE 안심 5G", amount));
    }
}
