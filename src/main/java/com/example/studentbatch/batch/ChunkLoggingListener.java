package com.example.studentbatch.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.stereotype.Component;

@Component
public class ChunkLoggingListener implements ChunkListener {

    private static final Logger log = LoggerFactory.getLogger(ChunkLoggingListener.class);

    @Override
    public void afterChunk(ChunkContext context) {
        StepExecution step = context.getStepContext().getStepExecution();
        log.info("Чанк оброблено: прочитано={}, записано={}, пропущено={}, відфільтровано={}",
                step.getReadCount(), step.getWriteCount(), step.getSkipCount(), step.getFilterCount());
    }
}
