package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

@Entity 
@Table
public class ClassifyPractice  extends Practice{

	public ClassifyPractice() {
		super();
		childrenMap=new HashMap<Question_Enum,Practice>();
	}
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Practice.class)
	@JoinColumn(name="classifyPracticeId") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Map<Question_Enum, Practice> childrenMap;//子类型集合	

	public Map<Question_Enum, Practice> getChildrenMap() {
		return childrenMap;
	}

	public void setChildrenMap(Map<Question_Enum, Practice> childrenMap) {
		this.childrenMap = childrenMap;
	}

	//获取子类型练习
	public Practice getCurrentChildPractice(String classifyType){
		 
		if(classifyType != null && !classifyType.isEmpty()){
			Question_Enum enm= Question_Enum.getEmum(classifyType);
			if(enm != null){
				return this.getChildrenMap().get(enm);
			}
		}		
		return null;
	}
	
	//初始化资料联系
	public boolean  initCurrentChildPractice(){
		 boolean needUpdate=false;
		 
		 for(Question_Enum enm: Question_Enum.values()){
			 if(this.getChildrenMap().get(enm) == null){
				 this.getChildrenMap().put(enm, new Practice());
				 needUpdate=true;
			 }
		 }
		return needUpdate;
 	}
	
	

}
