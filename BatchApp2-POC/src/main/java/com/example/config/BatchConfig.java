package com.example.config;


import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.repeat.policy.SimpleCompletionPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.listener.JobMonitoringListener;
import com.example.model.Employee;
import com.example.processor.EmployeeInfoItemProcessor;

@Configuration
@EnableBatchProcessing
public class BatchConfig {
	
	@Autowired
	private DataSource ds;
	
	@Bean(name="ffiReader")
	public FlatFileItemReader<Employee> createFFIReader() {
//		FlatFileItemReader<Employee> reader = new FlatFileItemReader<Employee>();
//		
//		reader.setResource(new ClassPathResource("Employees_Info.csv"));
//		
//		reader.setStrict(false);
//		
//		reader.setLinesToSkip(1);
		
//		DefaultLineMapper<Employee> lineMapper = new DefaultLineMapper<Employee>();
		
//		DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
//		tokenizer.setDelimiter(",");
//		tokenizer.setNames("empno","ename","eadd","salary");
//		
//		BeanWrapperFieldSetMapper<Employee> fieldSetMapper = new BeanWrapperFieldSetMapper<Employee>();
//		fieldSetMapper.setTargetType(Employee.class);
//		
//		lineMapper.setFieldSetMapper(fieldSetMapper);
//		lineMapper.setLineTokenizer(tokenizer);
	
// 		way to do it using anonymous class and instace block
		
//		reader.setLineMapper(new DefaultLineMapper<Employee>() {{
//			
//			setLineTokenizer(new DelimitedLineTokenizer() {{
//				setDelimiter(",");
//				setNames("empno","ename","eadd","salary");
//			}});
//			
//			setFieldSetMapper(new BeanWrapperFieldSetMapper<Employee>() {{
//				setTargetType(Employee.class);
//			}});
//			
//		}});

		// way to do it using builder pattern
		
		return new FlatFileItemReaderBuilder()
				.name("file-reader")
				.resource(new ClassPathResource("Employees_Info.csv"))
				.strict(false)
				.linesToSkip(1)
				.delimited()
				.names("empno","ename","eadd","salary")
				.targetType(Employee.class)
				.build();
	}
	
	@Bean(name="jbiw")
	public JdbcBatchItemWriter<Employee> createJBIWrite() {
		JdbcBatchItemWriter<Employee> writer = new JdbcBatchItemWriter<Employee>();
		writer.setDataSource(ds);
		writer.setSql("INSERT INTO BATCH_EMPLOYEEINFO VALUES(:empno,:ename,:eadd,:salary,:grossSalary,:netSalary)");
		BeanPropertyItemSqlParameterSourceProvider<Employee> sourceProvider = new BeanPropertyItemSqlParameterSourceProvider<Employee>();
		writer.setItemSqlParameterSourceProvider(sourceProvider);
		return writer;
	}
	
	@Bean(name="step1")
	public Step createStep1(JobRepository jobRepository,
            				PlatformTransactionManager transactionManager, 
            				EmployeeInfoItemProcessor employeeInfoItemProcessor) {
		
		return new StepBuilder("step1", jobRepository)
				.<Employee,Employee>chunk(new SimpleCompletionPolicy(5), transactionManager)
				.reader(createFFIReader())
				.processor(employeeInfoItemProcessor)
				.writer(createJBIWrite())
				.build();
	}
	
	@Bean(name="job1")
	public Job createJob(JobRepository jobRepository,
            			 Step step1,
            			 JobMonitoringListener listener) {
		
		return new JobBuilder("job1", jobRepository)
				.listener(listener)
				.incrementer(new RunIdIncrementer())
				.start(step1)
				.build();
				
	}
}
