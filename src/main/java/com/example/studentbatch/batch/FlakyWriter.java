package com.example.studentbatch.batch;

import com.example.studentbatch.model.Student;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.dao.QueryTimeoutException;

public class FlakyWriter implements ItemWriter<Student> {

    private final ItemWriter<Student> delegate;
    private final boolean enabled;
    private boolean alreadyFailed;

    public FlakyWriter(ItemWriter<Student> delegate, boolean enabled) {
        this.delegate = delegate;
        this.enabled = enabled;
    }

    @Override
    public void write(Chunk<? extends Student> chunk) throws Exception {
        if (enabled && !alreadyFailed) {
            alreadyFailed = true;
            throw new QueryTimeoutException("Імітація тимчасової недоступності БД");
        }
        delegate.write(chunk);
    }
}
