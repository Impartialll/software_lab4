package com.example.studentbatch.batch;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

import com.example.studentbatch.model.RawStudent;
import com.example.studentbatch.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.stereotype.Component;

@Component
public class ErrorLogSkipListener implements SkipListener<RawStudent, Student> {

    private static final Logger log = LoggerFactory.getLogger(ErrorLogSkipListener.class);
    private static final Path ERROR_FILE = Path.of("error.log");

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException e) {
            append("READ", "рядок " + e.getLineNumber() + " [" + e.getInput() + "]", e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
        } else {
            append("READ", "-", t.getMessage());
        }
    }

    @Override
    public void onSkipInProcess(RawStudent item, Throwable t) {
        append("PROCESS", String.valueOf(item), t.getMessage());
    }

    @Override
    public void onSkipInWrite(Student item, Throwable t) {
        append("WRITE", String.valueOf(item), t.getMessage());
    }

    private void append(String phase, String record, String reason) {
        String line = LocalDateTime.now() + " | " + phase + " | " + record + " | " + reason + System.lineSeparator();
        log.warn("Пропущено запис ({}): {} -> {}", phase, record, reason);
        try {
            Files.writeString(ERROR_FILE, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
