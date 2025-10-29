package com.nova.billing.nova_billing_system.data;

/**
 * 요금 항목(ChargeItem)의 유형을 구분하는 열거형
 */
public enum ItemType {
    BASE_FEE,         // 기본료 (무선/유선)
    SUBSCRIPTION_FEE, // 구독료 (월정액)
    LATE_FEE,         // 연체 가산금
    DISCOUNT,         // 할인
    VAT               // 부가세
}