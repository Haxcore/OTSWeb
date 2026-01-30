package com.supcon.organizeEntity;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

//公司类
@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class VisitorCompany  extends Department{
	
	public static String RootId="comRoot";
	
	public VisitorCompany(){
	}
}
