package com.example.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.policy.SimpleCompletionPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.listener.JobMonitoringListener;
import com.example.processor.BookDetailsProcessor;
import com.example.reader.BookDetailsReader;
import com.example.writer.BookDetailsWriter;

@Configuration
@EnableBatchProcessing
public class BatchConfig {
	
//	@Autowired
//	private JobBuilder jobBuilder;
//	
//	@Autowired
//	private StepBuilder stepBuilder;
//	
//	@Autowired
//	private BookDetailsWriter bdWriter;
//	
//	@Autowired
//	private BookDetailsProcessor bdProcessor;
//	
//	@Autowired
//	private BookDetailsReader bdReader;
//	
//	@Autowired
//	private JobMonitoringListener jobListener;
//	
//	@Bean(name="step1")
//	public Step createStep1() {
//		System.out.println("BatchConfig.createStep1()");
//		return stepBuilder
//				.<String,String>chunk(new SimpleCompletionPolicy(1))
//				.reader(bdReader)
//				.writer(bdWriter)
//				.processor(bdProcessor)
//				.build();
//	}
//	
//	public Job createJob() {
//		System.out.println("BatchConfig.createJob()");
//		return jobBuilder
//				.incrementer(new RunIdIncrementer())
//				.listener(jobListener)
//				.start(createStep1())
//				.build();
//	}
	
	  @Bean
	  public Step step1(JobRepository jobRepository,
	                      PlatformTransactionManager transactionManager,
	                      BookDetailsReader reader,
	                      BookDetailsProcessor processor,
	                      BookDetailsWriter writer) {

	        return new StepBuilder("step1", jobRepository)
	                .<String, String>chunk(new SimpleCompletionPolicy(2), transactionManager)
	                .reader(reader)
	                .processor(processor)
	                .writer(writer)
	                .build();
	    }

	  @Bean
	  public Job job(JobRepository jobRepository,
	                   Step step1,
	                   JobMonitoringListener listener) {

	        return new JobBuilder("bookJob", jobRepository)
	                .start(step1)
	                .listener(listener)
	                .incrementer(new RunIdIncrementer())
	                .build();
	    }

}
