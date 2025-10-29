package com.nova.billing.nova_billing_system.data;

import java.time.LocalDate;

/**
 * [DTO]
 * CalculationService에 계산을 요청하기 위한 표준 파라미터 객체 (불변)
 * (Batch Processor 또는 API Controller가 이 객체를 생성하여 Service를 호출합니다)
 * (Java 17+의 record를 사용하여 불변성, equals, hashCode, toString 자동 구현)
 */
public record CalculationParameter(
    ServiceAccount serviceAccount, // 계산 대상 원장
    LocalDate billingDate,     // 청구 기준일 (Job Parameter로 받음)
    boolean isHotbill          // 핫빌(해지) 여부
) {
}
