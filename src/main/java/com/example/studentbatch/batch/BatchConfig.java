package com.example.studentbatch.batch;

import javax.sql.DataSource;

import com.example.studentbatch.model.RawStudent;
import com.example.studentbatch.model.Student;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    private static final int CHUNK_SIZE = 5;

    @Bean
    public FlatFileItemReader<RawStudent> studentReader(@Value("${app.input-file}") Resource inputFile) {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("firstName", "lastName", "email", "age");

        DefaultLineMapper<RawStudent> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fs -> new RawStudent(
                fs.readString("firstName"),
                fs.readString("lastName"),
                fs.readString("email"),
                fs.readString("age")));

        FlatFileItemReader<RawStudent> reader = new FlatFileItemReader<>();
        reader.setName("studentReader");
        reader.setResource(inputFile);
        reader.setLinesToSkip(1);
        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public JdbcBatchItemWriter<Student> jdbcStudentWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Student>()
                .dataSource(dataSource)
                .sql("MERGE INTO students (first_name, last_name, email, age) KEY (email) "
                        + "VALUES (:firstName, :lastName, :email, :age)")
                .itemSqlParameterSourceProvider(student -> new MapSqlParameterSource()
                        .addValue("firstName", student.firstName())
                        .addValue("lastName", student.lastName())
                        .addValue("email", student.email())
                        .addValue("age", student.age()))
                .build();
    }

    @Bean
    public ItemWriter<Student> studentWriter(JdbcBatchItemWriter<Student> jdbcStudentWriter,
                                             @Value("${app.simulate-db-failure:false}") boolean simulateFailure) {
        return new FlakyWriter(jdbcStudentWriter, simulateFailure);
    }

    @Bean
    public Step importStudentsStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   FlatFileItemReader<RawStudent> studentReader,
                                   StudentProcessor studentProcessor,
                                   @Qualifier("studentWriter") ItemWriter<Student> studentWriter,
                                   ErrorLogSkipListener skipListener,
                                   ChunkLoggingListener chunkListener,
                                   RetryCounter retryCounter) {
        return new StepBuilder("importStudentsStep", jobRepository)
                .<RawStudent, Student>chunk(CHUNK_SIZE, transactionManager)
                .reader(studentReader)
                .processor(studentProcessor)
                .writer(studentWriter)
                .faultTolerant()
                .skip(InvalidRecordException.class)
                .skip(FlatFileParseException.class)
                .skipLimit(100)
                .retry(TransientDataAccessException.class)
                .retryLimit(3)
                .listener(skipListener)
                .listener(chunkListener)
                .listener(retryCounter)
                .build();
    }

    @Bean
    public Job importStudentsJob(JobRepository jobRepository,
                                 Step importStudentsStep,
                                 AuditJobListener auditJobListener) {
        return new JobBuilder("importStudentsJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(auditJobListener)
                .start(importStudentsStep)
                .build();
    }
}
