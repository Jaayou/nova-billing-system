package com.nova.billing.nova_billing_system.core.engine.strategy;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.data.ChargeItem;
import java.util.List;

/**
 * [V0.14 핵심 인터페이스 - "사규 1"]
 * '1:N' 관계의 기본료/월정액 계산을 위한 단일 전략 인터페이스
 * (Rules Engine의 'Rule')
 * BaseFeeStep('매니저')이 이 인터페이스의 구현체('작업자')들을 동적으로 찾아 실행합니다.
 */
public interface BaseFeeCalculator {

    /**
     * [Rules Engine의 "Rule" 파트]
     * 이 계산기가 현재 BillingContext를 처리할 수 있는지 여부를 반환합니다.
     * (V0.14에서는 '팀장'(Abstract...Calculator)이 이 메소드를 구현합니다)
     */
    boolean supports(BillingContext context);

    /**
     * [Rules Engine의 "Action" 파트]
     * supports()가 true일 때만 '매니저'(BaseFeeStep)에 의해 호출됩니다.
     */
    List<ChargeItem> calculate(BillingContext context);
}
