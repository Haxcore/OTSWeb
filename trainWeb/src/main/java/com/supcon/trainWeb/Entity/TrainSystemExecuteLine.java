package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Entity.TrainSystemLineCalc; 

import java.util.Map;
import java.util.HashMap;

 
@Entity
@Table
public class TrainSystemExecuteLine extends TrainSystemExecuteBase {
	
	public static final String Employee_CREATE_EVENT="员工入职事件";
	public static final String Employee_CHANGEDEP_EVENT="员工变更部门事件";
	public static final String Employee_CHANGEQUARTER_EVENT="员工变更岗位事件";
	public static final String TrainSystem_PUBLIC="培训发布事件";
	public static final String TrainSystem_TIMEOUT="间隔时间";
	public static final String TrainSystem_LIVETIME="培训过期事件";
	public static final String TrainSystem_VALICONTENT="培训过期节点编号";
	public static final String TrainSystem_ABNORMAL="节点异常事件无培训";
	public static final String TrainSystem_COMPLETE="培训完成事件";
	public static final String TrainSystem_CHANGEDEP_LEVEL2="部门二级变更事件";
	public static final String TrainSystem_CHANGEDEP_LEVEL3="部门三级变更事件";
	public static final String TrainSystem_CHANGEDEP_LEVEL4="部门四级变更事件";
	public static final String TrainSystem_CHANGEDEP_LEVEL5="部门五级变更事件";
	
	public static enum calcCon{
		init,
		addEmployee,
		updateEmployee,
		publish,
		validate,
		complete,
		abnormal
	}
	public boolean calc(JSONObject param)  throws Exception
    {
		if(title.isEmpty())
		{
			return false;
		}
		Map<String, Object> valueMap = new HashMap<String, Object>();
		
		calcCon ca=calcCon.init;
		if(param.get("type")!=null) {
			ca=calcCon.valueOf(param.getString("type"));
		}
		//常量值地址唯一 所以可以用==直接判断，性能有所提高。
		if(ca==calcCon.addEmployee)
		{
			valueMap.put(Employee_CREATE_EVENT, true);
		}
		else if(ca==calcCon.updateEmployee)
		{ 
			valueMap.put(Employee_CHANGEQUARTER_EVENT, param.getBoolean("isChangeQuarters"));
			valueMap.put(Employee_CHANGEDEP_EVENT, param.getBoolean("isChangeDep"));
			valueMap.put(TrainSystem_CHANGEDEP_LEVEL2, param.getBoolean("_2Change"));
			valueMap.put(TrainSystem_CHANGEDEP_LEVEL3, param.getBoolean("_3Change"));
			valueMap.put(TrainSystem_CHANGEDEP_LEVEL4, param.getBoolean("_4Change"));
			valueMap.put(TrainSystem_CHANGEDEP_LEVEL5, param.getBoolean("_5Change"));
 
		}
		else if(ca==calcCon.publish){
			
			valueMap.put(TrainSystem_PUBLIC, param.getBoolean("publish"));
		}
		else if(ca==calcCon.validate){
			valueMap.put(TrainSystem_LIVETIME, true);
			valueMap.put(TrainSystem_VALICONTENT, param.getString("validate"));
		}
		else if(ca==calcCon.abnormal) {
			
			valueMap.put(TrainSystem_ABNORMAL, true);
		}
		else if(ca==calcCon.complete) {
			
			valueMap.put(TrainSystem_COMPLETE, true);
		}
		//传递时间、无论是否存在条件
		valueMap.put(TrainSystem_TIMEOUT, param.get("timeout")!=null?param.getInteger("timeout"):0);

		TrainSystemLineCalc calc = new TrainSystemLineCalc();
		
		return calc.calc(title, valueMap);
    	 
    }
	
	public   String getType()
    {
        return TrainSystemExecuteBase.Line;
    }
	
	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "startrefshape", nullable = true)
	private   TrainSystemExecuteBase startrefshape ;
	
	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "endrefshape", nullable = true)
	private TrainSystemExecuteBase endrefshape;
	
	public TrainSystemExecuteBase getEndrefshape() {
		return endrefshape;
	}
	public void setEndrefshape(TrainSystemExecuteBase endrefshape) {
		this.endrefshape = endrefshape;
	}
	public TrainSystemExecuteBase getStartrefshape() {
		return startrefshape;
	}
	public void setStartrefshape(TrainSystemExecuteBase startrefshape) {
		this.startrefshape = startrefshape;
	}
	public void getJsonData(JSONObject dyInfo){
	    	
    	dyInfo.put("type", getType());
		dyInfo.put("left",       getLeft());
		dyInfo.put("top",        getTop());
		dyInfo.put("width",      getWidth());
		dyInfo.put("height",     getHeight() ); 
		dyInfo.put("startrefid", getStartrefshape().getId());
		dyInfo.put("endrefid",getEndrefshape().getId());
		dyInfo.put("title",       getTitle());
		dyInfo.put("id", getId());
		dyInfo.put("linkPoint", this.getLinkPoint()!=null?JSONArray.parse(this.getLinkPoint()):"");
	}
	@Override
	public  void getNextNode(  List<TrainSystemExecuteBase> nextlist){

		if(endrefshape != null)
 
			 	nextlist.add(endrefshape);
	}
	//保存折线点JSONArray字符串
	@Column
	private String linkPoint;

	public String getLinkPoint() {
		return linkPoint;
	}
	public void setLinkPoint(String linkPoint) {
		this.linkPoint = linkPoint;
	}
}
