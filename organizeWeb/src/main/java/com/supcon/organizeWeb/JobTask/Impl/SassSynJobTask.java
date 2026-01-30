package com.supcon.organizeWeb.JobTask.Impl;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.transaction.Synchronization;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeCef;
import com.supcon.organizeEntity.ProfessionalQualification;
import com.supcon.organizeWeb.JobTaskReceiver.SaasOrgSynReceiver;
/**
 * Saas人员同步
 * @author chenzhuo
 *
 */
public class SassSynJobTask extends JobTaskBase {
	
	public SassSynJobTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}
	
	// 调度方式
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.one_hour_schedule;
	}
	
 	
	@Override
	public boolean run() {		
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			//发送消息执行sass人员同步
			JSONObject mQparam=new JSONObject();
			
			mQparam.put("event",EventType.ACCOUNT_CREATED);
			mQparam.put("param", new JSONObject().toJSONString());
			dao.getMqSend().send(SaasOrgSynReceiver.exchangeName,"", mQparam);
		}

		return false;
	}
	
	 

}
