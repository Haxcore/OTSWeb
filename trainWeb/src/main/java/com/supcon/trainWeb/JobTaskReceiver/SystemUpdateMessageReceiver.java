package com.supcon.trainWeb.JobTaskReceiver;

import java.util.List;
import java.util.Map;

import org.codehaus.plexus.util.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.amqp.core.Message;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisMapUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.TrainHistoryReportItem;

/*
 * 系统升级的过程可能耗时很长，放在消息队列中进行处理
 * */
@Component
public class SystemUpdateMessageReceiver {
	
	public static String systemUpdateMessageReceiver = "systemUpdateMessageReceiver";
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private RedisMapUtil redisMapUtil;
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory", bindings = @QueueBinding(value = @Queue(name = "systemUpdateMessageReceiver", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "systemUpdateMessageReceiver", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) throws Exception {
		
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			
			SystemSetting setting = dao.findById(session,CommonHelper.systemSettingId, SystemSetting.class);
			if(setting==null) {
				setting=new SystemSetting();
				dao.save(session,setting);
			}
			
			if (setting.getQuestionTitleInit() == null || !setting.getQuestionTitleInit()) {
				List<Question> questionList = dao.findByHQL(session," from Question as Q", Question.class);
				for (Question question : questionList) {
					if (StringUtils.isNotBlank(question.getTitleforseach())) {
						question.setTitleforseach(CommonHelper.extractTagValuesFromHTML(question.getTitleforseach()));
					} else if (StringUtils.isNotBlank(question.getTitle())) {
						question.setTitleforseach(CommonHelper.extractTagValuesFromHTML(question.getTitle()));
					}
				}
				setting.setQuestionTitleInit(true);
				dao.update(session,setting);
			}
			
			if (setting.getUpdaExamInComp() == null || !setting.getUpdaExamInComp()) {

				List<StudyGRTask> taskList = dao.findByHQL(session," from StudyGRTask as S where S.examination is not null and  S.examination.type is null", StudyGRTask.class);

				CommTree rootType = dao.findById(session,"3",CommTree.class);
				for (StudyGRTask task : taskList) {
					Examination examination = task.getExamination();
					examination.setType(rootType);  
				}
				setting.setUpdaExamInComp(true);
				dao.update(session,setting);
			}
			
			if (setting.getUpdateMenuInit() == null || !setting.getUpdateMenuInit()) {

				this.redisMapUtil.deleteByPrex(RedisKeyFactory.AUTHORITY, Authority.class.getSimpleName() + "_LeftMenu*");
				//清楚缓存完成标记
				String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,Authority.class.getSimpleName() + RedisKeyEnum._completeSignal_);
				this.redisStringUtil.set(strKey, "");
				
				setting.setUpdateMenuInit(true);
				dao.update(session,setting);
			}
			
			//更新学习履历中的来源类型
			if (setting.getUpdateTrainHistorySource() == null || !setting.getUpdateTrainHistorySource()) {
				List<TrainHistoryReportItem> allHistoryItems=dao.findByHQL(session,"from TrainHistoryReportItem", TrainHistoryReportItem.class);
				for(TrainHistoryReportItem iter : allHistoryItems)
				{
					if(StringUtils.isBlank(iter.getSourceFromJSONStr()) && iter.getTrainBasic() != null) {
						JSONObject json = iter.getTrainBasic().getSourceJSON();
						if(json != null) {
							iter.setSourceFromJSONStr(json.toJSONString());
							Float t = iter.getAssessScore();
							//解决旧版本数据库这两个属性不为空，被赋值为空报错的问题
							if(t == null || Float.isNaN(t) || Float.isFinite(t)){
								iter.setAssessScore(0f);
							}
							t = iter.getHourTime();
							if(t == null || Float.isNaN(t) || Float.isFinite(t)){
								iter.setHourTime(0f);
							}
						}

					}

				}
				setting.setUpdateTrainHistorySource(true);
				dao.update(session,setting);
			}
			
			//更新学习履历中的来源类型
			if (setting.getUpdateExamReportSource() == null || !setting.getUpdateExamReportSource()) {
				List<ExaminationReport> allHistoryItems=dao.findByHQL(session,"from ExaminationReport", ExaminationReport.class);
				for(ExaminationReport iter : allHistoryItems){
					if(StringUtils.isBlank(iter.getSourceFromJSONStr())) {

						JSONObject json =  null;
						if(iter.getExamination() != null){
							json = iter.getExamination().getSourceJSON();
						}else if(iter.getCourse() != null){
							json = iter.getCourse().getSourceJSON();
						}
						if(json != null) {
							iter.setSourceFromJSONStr(json.toJSONString());
						}
					}
					iter.updateHasWrong(dao,session);
				}
				setting.setUpdateExamReportSource(true);
				dao.update(session,setting);
			}
			
			
			//更新Answer中的题目
			if (setting.getUpdateAnswerQuestion() == null || !setting.getUpdateAnswerQuestion()) {
				List<Answer> allHistoryItems=dao.findByHQL(session,"from Answer", Answer.class);
				for(Answer iter : allHistoryItems){
					Question question = iter.getQuestion();
					if(question != null){
						iter.setQuestionTitleForsearch(	CommonHelper.extractTagValuesFromHTML(question.getTitle()));
						iter.setQuestionCode(question.getCode());
						JSONObject questionJSON = question.getJsonData();
						if(iter.getQuestionJsonData() == null && questionJSON != null){
							iter.setQuestionJsonData(questionJSON.toString());
						}
						iter.setQuestion(null);
					}
					
				}
				setting.setUpdateAnswerQuestion(true);
				dao.update(session,setting);
			}
			 
			try{
				transaction.commit();	
			} catch (Exception e) {
				transaction.rollback();
	 			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
	 			e.printStackTrace();
				return ;
			}

		} catch (Exception e) {			
			// 重新投递
 			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
 			e.printStackTrace();
			return;
		}
		// 消费
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}
	
	
	
}
