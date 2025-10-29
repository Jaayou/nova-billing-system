package com.nova.billing.nova_billing_system.domain.wireless;

import com.nova.billing.nova_billing_system.core.BillingContext;
import com.nova.billing.nova_billing_system.core.CalculationPipeline;
import com.nova.billing.nova_billing_system.core.PipelineType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * [Strategy] '무선' 도메인 파이프라인 로케이터(Locator/Factory)
 * [OCP] Spring에 등록된 '모든' CalculationPipeline 빈을 주입받아
 * '무선' 타입인 것들만 필터링하여 맵을 동적으로 구성합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WirelessPipelineLocator {

    // [DIP] '모든' 파이프라인 Bean 주입 (유선, 구독 파이프라인도 포함됨)
    private final List<CalculationPipeline> allPipelines;

    // '무선' 도메인 전용 '매뉴얼 목록(Map)'
    private final Map<PipelineType, CalculationPipeline> wirelessPipelineMap = 
        new HashMap<>();

    /**
     * [OCP] '매뉴얼 목록(Map)'을 동적으로 완성합니다.
     */
    @PostConstruct
    public void initializePipelineMap() {
        log.info("Initializing WirelessPipelineLocator... Found {} total pipelines.", 
            allPipelines.size());
        
        allPipelines.stream()
            // 이 Locator는 '무선' 타입 파이프라인만 관리합니다.
            .filter(pipeline -> pipeline.getPipelineType() instanceof WirelessPipelineType)
            .forEach(pipeline -> {
                log.info("  -> Registering Wireless Pipeline: [{}] for Type: [{}]",
                    pipeline.getClass().getSimpleName(), pipeline.getPipelineType());
                wirelessPipelineMap.put(pipeline.getPipelineType(), pipeline);
            });
    }
    
    /**
     * '총괄 팀장'(Strategy)의 요청을 받아, Context를 보고 실행할 파이프라인을 찾아 반환
     */
    public CalculationPipeline getPipeline(BillingContext context) {
        PipelineType targetType = determinePipelineType(context);
        return Optional.ofNullable(wirelessPipelineMap.get(targetType))
            .orElseThrow(() -> new IllegalStateException(
                "No wireless pipeline found for type: " + targetType));
    }

    // 비즈니스 분기 로직 (핫빌/정기)
    private PipelineType determinePipelineType(BillingContext context) {
        if (context.getParameter().isHotbill()) {
            return WirelessPipelineType.HOTBILL_B2C;
        } else {
            return WirelessPipelineType.REGULAR_B2C;
        }
    }
}
