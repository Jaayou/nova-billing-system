package com.nova.billing.nova_billing_system.domain.wired;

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
 * [Strategy] '유선' 도메인 파이프라인 로케이터
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WiredPipelineLocator {

    private final List<CalculationPipeline> allPipelines;
    private final Map<PipelineType, CalculationPipeline> wiredPipelineMap = 
        //new EnumMap<>(WiredPipelineType.class);
        //new EnumMap<>(PipelineType.class);
        new HashMap<>();

    @PostConstruct
    public void initializePipelineMap() {
        log.info("Initializing WiredPipelineLocator... Found {} total pipelines.", 
            allPipelines.size());
        
        allPipelines.stream()
            // 이 Locator는 '유선' 타입 파이프라인만 관리
            .filter(pipeline -> pipeline.getPipelineType() instanceof WiredPipelineType)
            .forEach(pipeline -> {
                log.info("  -> Registering Wired Pipeline: [{}] for Type: [{}]",
                    pipeline.getClass().getSimpleName(), pipeline.getPipelineType());
                wiredPipelineMap.put(pipeline.getPipelineType(), pipeline);
            });
    }

    public CalculationPipeline getPipeline(BillingContext context) {
        PipelineType targetType = determinePipelineType(context);
        return Optional.ofNullable(wiredPipelineMap.get(targetType))
            .orElseThrow(() -> new IllegalStateException(
                "No wired pipeline found for type: " + targetType));
    }

    private PipelineType determinePipelineType(BillingContext context) {
        if (context.getParameter().isHotbill()) {
            return WiredPipelineType.HOTBILL; // (데모용: HOTBILL 파이프라인은 미구현)
        } else {
            return WiredPipelineType.REGULAR;
        }
    }
}
