package com.nova.billing.nova_billing_system.batch;

import com.nova.billing.nova_billing_system.data.Bill;
import com.nova.billing.nova_billing_system.data.ServiceAccount;
import com.nova.billing.nova_billing_system.data.DomainType;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import java.util.Map;

/**
 * [Spring Batch Job 설정]
 * NOVA 정기 청구 배치 Job을 정의합니다. (ZINVBCAL00010 대체)
 * (Job -> Step (Chunk: Reader-Processor-Writer))
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class BillingJobConfig {

    private final JobRepository jobRepository; // Batch 메타데이터 관리
    private final PlatformTransactionManager transactionManager; // 트랜잭션 관리
    private final EntityManagerFactory entityManagerFactory; // JPA Reader/Writer용
    private final BillingItemProcessor billingItemProcessor; // [DIP] Processor 주입

    /**
     * 정기 청구 Job (ZINVBCAL00010)
     */
    @Bean
    public Job regularBillingJob() {
        return new JobBuilder("regularBillingJob", jobRepository)
            .start(billingStep()) // 'billingStep'을 실행
            .build();
    }

    /**
     * 요금 계산 Step (Chunk 기반: Read-Process-Write)
     * [안정성] 1000건씩 '하나의 트랜잭션'으로 묶어 처리합니다.
     * 1000건 처리 중 1건이라도 실패하면 1000건 모두 롤백(Rollback)됩니다.
     */
    @Bean
    public Step billingStep() {
        return new StepBuilder("billingStep", jobRepository)
            // <ServiceAccount, Bill> : ServiceAccount를 읽어서 Bill을 쓴다
            // chunkSize: 1000건씩 읽고, 1000건 처리 후, 1000건을 한 번에 DB에 쓴다
            .<ServiceAccount, Bill>chunk(1000, transactionManager) 
            .reader(serviceAccountReader(null)) // (null은 Spring이 JobParameter 주입)
            .processor(billingItemProcessor)    // (주입받은 Processor 사용)
            .writer(billWriter())
            .build();
    }

    /**
     * [ItemReader]
     * DB의 ServiceAccount 테이블에서 계산 대상 목록을 읽어옵니다.
     * [안정성] (JPA Paging 사용으로 대용량 데이터 OOM(Out Of Memory) 방지)
     */
    @Bean
    @StepScope // Job Parameter를 사용하기 위해 Step 범위로 지정
    public JpaPagingItemReader<ServiceAccount> serviceAccountReader(
        // (예시) Job 실행 시 파라미터 받기 (예: -billingDate=2025-10-01)
        // (BillingItemProcessor는 생성자에서 @Value로 주입받음)
        // (Reader는 Job Parameter를 거의 사용하지 않지만, 예시로 targetDomain 추가)
        @Value("#{jobParameters['targetDomain']}") String targetDomain 
    ) {
        log.info("[Reader] Creating JpaPagingItemReader for targetDomain={}", targetDomain);

        // (예시) "특정 도메인('WIRELESS') 고객만 읽어오기"
        String jpqlQuery = "SELECT sa FROM ServiceAccount sa WHERE sa.domainType = :domain";
        
        return new JpaPagingItemReaderBuilder<ServiceAccount>()
            .name("serviceAccountReader")
            .entityManagerFactory(entityManagerFactory)
            .queryString(jpqlQuery)
            .parameterValues(Map.of("domain", DomainType.valueOf(targetDomain)))
            .pageSize(1000) // Chunk Size와 동일하게 설정
            .build();
    }

    /**
     * [ItemWriter]
     * Processor가 반환한 Bill 엔티티(와 하위 ChargeItem)를 DB에 저장합니다.
     * (chunk(1000) 설정에 따라 1000건을 모아서 1회 트랜잭션으로 DB에 씁니다.)
     */
    @Bean
    public JpaItemWriter<Bill> billWriter() {
        return new JpaItemWriterBuilder<Bill>()
            .entityManagerFactory(entityManagerFactory)
            .build();
        // (참고: BillRepository를 사용하는 RepositoryItemWriter도 가능)
    }
}
