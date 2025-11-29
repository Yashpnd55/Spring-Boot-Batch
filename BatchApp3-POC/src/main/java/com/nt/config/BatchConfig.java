package com.nt.config;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.batch.repeat.policy.SimpleCompletionPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.nt.listener.JobMonitoringListener;
import com.nt.model.ExamResult;
import com.nt.processor.ExamResultProcessor;

@Configuration
public class BatchConfig {
	
	@Autowired
	private DataSource ds;
	
	@Bean
	public JdbcCursorItemReader<ExamResult> createReader() {
		
		return new JdbcCursorItemReaderBuilder<ExamResult>()
				.name("examResultReader")
				.dataSource(ds)
				.sql("SELECT ID,DOB,SEMESTER,PERCENTAGE FROM EXAM_RESULT")
				.beanRowMapper(ExamResult.class)
				.build();				
	}
	
	@Bean
	public FlatFileItemWriter<ExamResult> createWriter() {
		
		FlatFileItemWriter<ExamResult> writer = new FlatFileItemWriter<>();
		
		writer.setName("writer-csv");
		writer.setShouldDeleteIfExists(true); 
		writer.setShouldDeleteIfEmpty(true);  
		writer.setResource(new FileSystemResource("C:\\Users\\Y7335720\\Downloads\\TopBrains.csv"));
		writer.setLineAggregator(new DelimitedLineAggregator<>() {{
			setDelimiter(",");
			setFieldExtractor(new BeanWrapperFieldExtractor<ExamResult>() {{
				setNames(new String[] {"id","dob","semester","percentage"});
			}});
		}});
		
		return writer;
				
	}
	
	@Bean(name="step1")
	public Step createStep1(JobRepository jobRepository,
            				PlatformTransactionManager transactionManager, 
            				ExamResultProcessor examResultProcessor) {
		
		return new StepBuilder("step1", jobRepository)
				.<ExamResult,ExamResult>chunk(new SimpleCompletionPolicy(10), transactionManager)
				.reader(createReader())
				.processor(examResultProcessor)
				.writer(createWriter())
				.build();
	}
	
	@Bean
	public Job createJob(JobRepository jobRepository, Step step1, JobMonitoringListener jobMonitoringListener) {
		return new JobBuilder("job1", jobRepository)
				.listener(jobMonitoringListener)
				.incrementer(new RunIdIncrementer())
				.start(step1)
				.build();
	}

}
