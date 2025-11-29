package com.example.model;

import lombok.Data;

@Data
public class Employee {
	
	private Integer empno;
	private String ename;
	private String eadd;
	private Float salary;
	private Float grossSalary;
	private Float netSalary;

}
