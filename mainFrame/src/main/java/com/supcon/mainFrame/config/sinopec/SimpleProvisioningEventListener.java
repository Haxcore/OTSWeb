/**
 * 
 */
package com.supcon.mainFrame.config.sinopec;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.transaction.Synchronization;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.apache.log4j.Logger;
import com.sinopec.siam.provisioning.ProvisioningEventSubscriber;
import com.sinopec.siam.provisioning.entity.Attribute;
import com.sinopec.siam.provisioning.entity.EventType;
import com.sinopec.siam.provisioning.entity.ProvisioningEvent;
import com.sinopec.siam.provisioning.entity.ProvisioningEvents;
import com.sinopec.siam.provisioning.entity.TargetEntity;
import com.sinopec.siam.provisioning.entity.TargetSubject;
import com.sinopec.siam.provisioning.listener.ProvisioningEventListener;
import com.sinopec.siam.provisioning.timer.ProvisioningEventSubscriberTimer;
import com.sinopec.siam.utils.StringUtils;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.MQSender;
import com.supcon.organizeWeb.JobTaskReceiver.SinopecOrgSynReceiver;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.JobTaskReceiver.ReportJobTaskReceiver;

/**
 * 默认监听事件处理实现类<br>
 * 接口默认将事件XML转换成ProvisioningEvent对象。
 * 
 * @author chenzhuo
 * @since 2023-9-05 下午1:01:17
 */
public class SimpleProvisioningEventListener implements ProvisioningEventListener {

	private static Logger log = Logger.getLogger(SimpleProvisioningEventListener.class);
	private BaseDaoNoGenericsImp dao;

	/**
	 * @param dao 
	 * 
	 */
	public SimpleProvisioningEventListener(BaseDaoNoGenericsImp dao) {
		super();
		this.dao=dao;
	}

	public MQSender getMqSend() {
		return dao.getMqSend();
	}
	
	@SuppressWarnings("unchecked")
	public void process(ProvisioningEvents events) {

		// TODO Auto-generated method stub
		List<ProvisioningEvent> list = events.getEvent();
 		for (int i = 0; i < list.size(); i++) {
			ProvisioningEvent event = new ProvisioningEvent();
			event = list.get(i);
			SimpleDateFormat time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			log.info(LangHelper.getMessage("z_0917"));
			log.info(LangHelper.getMessage("z_0918") + event.getEventId());
			if (event.getOccuredTimestamp() == null) {
				log.info(LangHelper.getMessage("z_0919")+"null");
			} else {
				log.info(LangHelper.getMessage("z_0919") + time.format(event.getOccuredTimestamp().getTime()));
			}
			log.info(LangHelper.getMessage("z_0920") + event.getEventType());

			/**
			 * 应用账号创建
			 */
			if (EventType.ACCOUNT_CREATED.equals(event.getEventType())) {

				
				TargetEntity targetEntity = event.getTargetEntity();
				if (targetEntity != null) {
					TargetSubject targetSubject = targetEntity.getSubject();
					String account_uid = targetSubject.getSubject();
					log.info(LangHelper.getMessage("z_0921") + account_uid);
  					JSONObject resultObj=getJSONFromAttribute(targetEntity.getAttributes());
  					if(StringUtils.isNotEmpty(account_uid)) {
  						resultObj.put("account_uid", account_uid);
  					}
					log.info(LangHelper.getMessage("z_0922") + resultObj.toJSONString());

					JSONObject param =new JSONObject();
					param.put("event", EventType.ACCOUNT_CREATED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
 
				}
			}
			/**
			 * 应用账号修改
			 */
			if (EventType.ACCOUNT_MODIFIED.equals(event.getEventType())) {

				String uid="";//用户账号
				TargetEntity personEntity = event.getPerson();
				if (personEntity != null) {
					TargetSubject personSubject = personEntity.getSubject();
					uid = personSubject.getSubject();
					log.info(LangHelper.getMessage("z_0923") + uid);
				}
				
				TargetEntity targetEntity = event.getTargetEntity();
				if (targetEntity != null) {
					TargetSubject targetSubject = targetEntity.getSubject();
					String account_uid = targetSubject.getSubject();
					log.info(LangHelper.getMessage("z_0921") + account_uid);
  					JSONObject resultObj=getJSONFromAttribute(targetEntity.getAttributes());
  					if(StringUtils.isNotEmpty(account_uid)) {
  						resultObj.put("account_uid", account_uid);
  					}
					log.info(LangHelper.getMessage("z_0922") + resultObj.toJSONString());

					JSONObject param =new JSONObject();
					param.put("event", EventType.ACCOUNT_MODIFIED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
 
				}
			}
			/**
			 * 应用账号禁用
			 */
			if (EventType.ACCOUNT_DISABLED.equals(event.getEventType())) {
				
				String uid="";//用户账号
				TargetEntity personEntity = event.getPerson();
				if (personEntity != null) {
					TargetSubject personSubject = personEntity.getSubject();
					uid = personSubject.getSubject();
					log.info(LangHelper.getMessage("z_0923") + uid);
				}
				

				TargetEntity targetEntity = event.getTargetEntity();
				if (targetEntity != null) {
					TargetSubject targetSubject = targetEntity.getSubject();
					String account_uid = targetSubject.getSubject();
					log.info(LangHelper.getMessage("z_0921") + account_uid);
					JSONObject resultObj=new JSONObject();
					resultObj.put("account_uid", account_uid);
					JSONObject param =new JSONObject();
					param.put("event", EventType.ACCOUNT_DISABLED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
 
				}
				
			}
			/**
			 * 应用账号启用
			 */
			if (EventType.ACCOUNT_ENABLED.equals(event.getEventType())) {
				
				String uid="";//用户账号
				TargetEntity personEntity = event.getPerson();
				if (personEntity != null) {
					TargetSubject personSubject = personEntity.getSubject();
					uid = personSubject.getSubject();
					log.info(LangHelper.getMessage("z_0923") + uid);
				}
				
				TargetEntity targetEntity = event.getTargetEntity();
				if (targetEntity != null) {
					TargetSubject targetSubject = targetEntity.getSubject();
					String account_uid = targetSubject.getSubject();
					log.info(LangHelper.getMessage("z_0921") + account_uid);
					JSONObject resultObj=new JSONObject();
					resultObj.put("account_uid", account_uid);
					JSONObject param =new JSONObject();
					param.put("event", EventType.ACCOUNT_ENABLED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
 
				}
			}
			/**
			 * 应用账号删除
			 */
			if (EventType.ACCOUNT_DELETED.equals(event.getEventType())) {

				TargetEntity targetEntity = event.getTargetEntity();
				if (targetEntity != null) {
					TargetSubject targetSubject = targetEntity.getSubject();
					String account_uid = targetSubject.getSubject();
					log.info(LangHelper.getMessage("z_0921") + account_uid);
					JSONObject resultObj=new JSONObject();
					resultObj.put("account_uid", account_uid);
					JSONObject param =new JSONObject();
					param.put("event", EventType.ACCOUNT_DELETED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
 
				}
			}
			/**
			 * 组织机构创建
			 */
			if (EventType.ORGUNIT_CREATED.equals(event.getEventType())) {
				
				TargetEntity originalEntity = event.getTargetEntity();
				if (originalEntity != null) {
 				 
					JSONObject resultObj = getJSONFromAttribute(originalEntity.getAttributes());
					log.info(LangHelper.getMessage("z_0924")+resultObj.toJSONString());
					
					JSONObject param =new JSONObject();
					param.put("event", EventType.ORGUNIT_CREATED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
					
				}
			}
			/**
			 * 组织机构修改
			 */
			if (EventType.ORGUNIT_MODIFIED.equals(event.getEventType())) {
				
				TargetEntity originalEntity = event.getTargetEntity();
				if (originalEntity != null) {
 				 
					JSONObject resultObj = getJSONFromAttribute(originalEntity.getAttributes());
					log.info(LangHelper.getMessage("z_0924")+resultObj.toJSONString());
					
					JSONObject param =new JSONObject();
					param.put("event", EventType.ORGUNIT_MODIFIED);
					param.put("param", resultObj.toJSONString());
				    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
					
				}
			}
			/**
			 * 组织机构删除
			 */
			if (EventType.ORGUNIT_DELETED.equals(event.getEventType())) {
				TargetEntity originalEntity = event.getTargetEntity();
				if (originalEntity != null) {
					JSONObject resultObj = getJSONFromAttribute(originalEntity.getAttributes());
					log.info(LangHelper.getMessage("z_0924")+resultObj.toJSONString());
					JSONObject param =new JSONObject();
					param.put("event", EventType.ORGUNIT_DELETED);
					param.put("param", resultObj.toJSONString());
					getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);

				}
			}
		}
	}
	
	public JSONObject getJSONFromAttribute(List<Attribute> attributes) {
		JSONObject result =new JSONObject();
		
		if(attributes != null) {
			for(Attribute at : attributes) {
				result.put(at.getName(), at.getValues() != null && at.getValues().size() > 0 ? at.getValues().get(0) : "");
			}
		}
		return result;		
	}
 

}
