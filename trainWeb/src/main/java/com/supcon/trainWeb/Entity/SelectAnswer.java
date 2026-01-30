package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

 

@Entity 
@Table
public class SelectAnswer extends Answer {
 


	@Override
	public void report(BaseDaoNoGenericsImp dao, JSONArray jsonAry) {
		// TODO Auto-generated method stub
		
		 
		
	}
	
}
