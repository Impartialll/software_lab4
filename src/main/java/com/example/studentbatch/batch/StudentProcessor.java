package com.example.studentbatch.batch;

import java.util.Locale;
import java.util.regex.Pattern;

import com.example.studentbatch.model.RawStudent;
import com.example.studentbatch.model.Student;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class StudentProcessor implements ItemProcessor<RawStudent, Student> {

    private static final Pattern EMAIL = Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$");
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;

    @Override
    public Student process(RawStudent raw) {
        String firstName = normalizeName(raw.firstName());
        String lastName = normalizeName(raw.lastName());
        if (firstName.isEmpty() || lastName.isEmpty()) {
            throw new InvalidRecordException("Порожнє ім'я або прізвище");
        }

        String email = raw.email() == null ? "" : raw.email().trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new InvalidRecordException("Некоректний email: '" + raw.email() + "'");
        }

        int age;
        try {
            age = Integer.parseInt(raw.age().trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidRecordException("Вік не є числом: '" + raw.age() + "'");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new InvalidRecordException("Вік поза допустимим діапазоном " + MIN_AGE + "-" + MAX_AGE + ": " + age);
        }

        return new Student(firstName, lastName, email, age);
    }

    private String normalizeName(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
    }
}
