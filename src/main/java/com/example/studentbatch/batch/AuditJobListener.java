package com.example.studentbatch.batch;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuditJobListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(AuditJobListener.class);

    private final JdbcTemplate jdbc;
    private final RetryCounter retryCounter;

    public AuditJobListener(JdbcTemplate jdbc, RetryCounter retryCounter) {
        this.jdbc = jdbc;
        this.retryCounter = retryCounter;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        retryCounter.reset();
        log.info("Job '{}' запущено, executionId={}", jobExecution.getJobInstance().getJobName(), jobExecution.getId());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        long success = 0;
        long skipped = 0;
        long read = 0;
        for (StepExecution step : jobExecution.getStepExecutions()) {
            read += step.getReadCount();
            success += step.getWriteCount();
            skipped += step.getSkipCount();
        }

        String status;
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            status = retryCounter.get() > 0 ? "RETRY" : "SUCCESS";
        } else {
            status = "FAILED";
        }

        Duration duration = Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime() != null
                ? jobExecution.getEndTime() : java.time.LocalDateTime.now());

        jdbc.update("INSERT INTO audit_log (job_execution_id, job_name, start_time, end_time, success_count, skipped_count, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                jobExecution.getId(),
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getStartTime(),
                jobExecution.getEndTime() != null ? jobExecution.getEndTime() : java.time.LocalDateTime.now(),
                success,
                skipped,
                status);

        log.info("Job завершено: статус={}, прочитано={}, записано={}, пропущено={}, повторних спроб={}, тривалість={} мс",
                status, read, success, skipped, retryCounter.get(), duration.toMillis());
    }
}
