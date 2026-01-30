package com.supcon.trainWeb.JobTask.Impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.Session;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.*;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.ImplementPlan;


public class TrainImplementPlanTask extends JobTaskBase{

	public TrainImplementPlanTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}

	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}

	private static Set<String> implementPlanIdsArray = new HashSet<String>();//记录已经邮件通知的实施计划id集合
	
	@Override
	public boolean run(){
		try (Session oSession = dao.openSession()) {

			Timestamp nowTS=new Timestamp(System.currentTimeMillis());//当前时间

			Map<String,List<JSONObject>> implementerAddressMapArray = new HashMap<String,List<JSONObject>>();//以人员邮箱地址为单位，list记录各个邮箱地址需要放的邮件内容

			//培训实施计划申请的提醒，到达满足条件的调度日期，则提醒实施人
			List<ImplementPlan> implementPlanList = dao.findByHQL(oSession,"from ImplementPlan as Q where Q.applyImplementPlanTable.state = 2 " ,ImplementPlan.class);
			for(ImplementPlan plan : implementPlanList){

				//判断当前时间是否满足实施计划中的调度表达式条件
				if( !implementPlanIdsArray.contains(plan.getId()) &&  CommonHelper.filterWithCronTime(plan.getScheduleExpression(), nowTS) ){

					implementPlanIdsArray.add(plan.getId());

					JSONObject jobj=new JSONObject();								
 					jobj.put("tableCode", plan.getApplyImplementPlanTable() != null ? plan.getApplyImplementPlanTable().getId() : "");
 					jobj.put("project", plan.getProjectPlan() != null ? plan.getProjectPlan().getName() : "");
 					jobj.put("plan", plan.getPlan() != null ? plan.getPlan().getName() : "");
 					jobj.put("item", plan.getName());
 					jobj.put("state", plan.getEffectCourseSet().size() > 0 || plan.getEffectTrainClassSet().size() > 0 ? LangHelper.getLanguageByKey("auto_1724") : LangHelper.getLanguageByKey("auto_1722"));
 					jobj.put("remark", plan.getRemark());
 									 
					for(Employee emp : plan.getImplementersSet()){//实施人
						if(emp.getEmail() != null && !emp.getEmail().isEmpty()){

							if(!implementerAddressMapArray.containsKey(emp.getEmail())){//不包含该地址，则初始化list
								implementerAddressMapArray.put(emp.getEmail(), new ArrayList<JSONObject>());
							}

							implementerAddressMapArray.get(emp.getEmail()).add(jobj);
						}
					}

				}
			}

			//遍历发送邮件
			for(String address: implementerAddressMapArray.keySet()){
				String htmlContent=CommonHelper.setImplementPlanItemsHtmlContent(implementerAddressMapArray.get(address));
				Set<String> targetMailAddress=new HashSet<String>();
				targetMailAddress.add(address);
				CommonHelper.sendMsg2Email(targetMailAddress, LangHelper.getLanguageByKey("z_0177"), htmlContent);
			}

		} catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;

	}
	
}
