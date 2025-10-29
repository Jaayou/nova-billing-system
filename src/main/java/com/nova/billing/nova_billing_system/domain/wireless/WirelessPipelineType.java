package com.nova.billing.nova_billing_system.domain.wireless;

import com.nova.billing.nova_billing_system.core.PipelineType;

/**
 * '무선' 도메인 내의 파이프라인 유형
 * (WirelessPipelineLocator가 Key로 사용)
 */
public enum WirelessPipelineType implements PipelineType {
    REGULAR_B2C, // 정기
    HOTBILL_B2C  // 해지
}
