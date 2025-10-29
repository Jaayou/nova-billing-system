package com.nova.billing.nova_billing_system.batch;

import com.nova.billing.nova_billing_system.core.CalculationService;
import com.nova.billing.nova_billing_system.data.Bill;
import com.nova.billing.nova_billing_system.data.CalculationParameter;
import com.nova.billing.nova_billing_system.data.ServiceAccount;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * [Spring Batch Processor] ★ Batch와 Core Engine을 연결하는 핵심 브릿지 ★
 * (SoC 원칙 적용)
 * Reader가 읽어온 ServiceAccount 1건을 받아,
 * CalculationService(코어 엔진)를 호출하여 계산을 수행하고,
 * 그 결과인 Bill 엔티티를 Writer에게 반환합니다.
 *
 * (이 클래스는 'Batch' 기술에 의존하지만, 'CalculationService'는 Batch를 모릅니다.)
 */
@Slf4j
@Component
@StepScope // Job Parameter(billingDate)를 주입받기 위해
public class BillingItemProcessor implements ItemProcessor<ServiceAccount, Bill> {

    // [DIP] 코어 엔진 서비스 주입
    private final CalculationService calculationService;

    // Job Parameter로 전달된 청구 기준일
    private final LocalDate billingDate;

    /**
     * @StepScope Bean은 생성자를 통해 Job Parameter를 주입받을 수 있습니다.
     * (Lombok @RequiredArgsConstructor 대신 수동 생성자 사용)
     *
     * @param calculationService 주입될 코어 엔진
     * @param billingDateStr     Job Parameter (예: "2025-10-01")
     */
    public BillingItemProcessor(
            CalculationService calculationService,
            @Value("#{jobParameters['billingDate']}") String billingDateStr
    ) {
        this.calculationService = calculationService;
        this.billingDate = LocalDate.parse(billingDateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        log.info("[Processor] BillingItemProcessor created. billingDate={}", this.billingDate);
    }

    /**
     * Reader가 읽어온 ServiceAccount 1건을 처리합니다.
     */
    @Override
    public Bill process(ServiceAccount account) throws Exception {
        log.debug("[Processor] Processing SVC_MGMT_NUM: {}", account.getSvcMgmtNum());
        
        try {
            // 1. [Validation] (조기 실패) 입력값 검증
            if (account.getDomainType() == null) {
                log.warn("[Processor] Skipping SVC_MGMT_NUM: {}. DomainType is null.", account.getSvcMgmtNum());
                return null; // null 반환 시, 이 항목은 Writer로 전달되지 않음 (Skip)
            }

            // 2. [DTO 변환] Core Engine에 전달할 표준 파라미터(DTO) 생성
            CalculationParameter parameter = new CalculationParameter(
                account,
                this.billingDate,
                false // (정기 청구이므로 isHotbill = false)
            );

            // 3. [SoC] 코어 엔진 호출
            Bill calculatedBill = calculationService.calculate(parameter);

            // 4. Writer에게 Bill 엔티티 반환
            return calculatedBill;

        } catch (Exception e) {
            // (에러 처리) 특정 계정 계산 실패 시, 로깅하고 Skip 처리
            log.error("[Processor] Failed to calculate for SVC_MGMT_NUM: {}. Error: {}", 
                account.getSvcMgmtNum(), e.getMessage(), e);
            return null; // 이 항목은 Writer에서 제외됨
        }
    }
}
