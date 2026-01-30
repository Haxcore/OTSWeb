package com.supcon.trainWeb.Entity.InductionEntity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.ExaminationMember;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;
import com.supcon.trainWeb.Entity.TrainSystemExecuteLine.calcCon;
import com.supcon.trainWeb.Entity.TrainSystemWorkFlowInstance;
import com.supcon.trainWeb.Server.TrainWebServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**上岗培训任务体系调度，每日零点点进行有效期、培训间隔到期分配等任务
 * @author liyiwei
 *
 */
@Component
public class InductionSystemTimeIntevalTask extends JobTaskBase implements InductionInterface{

	public InductionSystemTimeIntevalTask() {
		super();
	}
	public static final Logger LOGGER = LogManager.getLogger(InductionSystemTimeIntevalTask.class);
	@Autowired
	private BaseDaoNoGenericsImp commonDao;
	
	@Autowired
	private TrainWebServer observer;
	
	@Autowired
	private  RedisStringUtil redisStringUtil;
	
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.zeroschedule;
	}
	
	@Override
	public boolean run() {
		try(Session oSession=commonDao.openSession()){
			
			Transaction transaction = oSession.beginTransaction();
			List<TrainSystemWorkFlowInstance> trainWFs = commonDao.findByHQL(oSession,"from TrainSystemWorkFlowInstance",TrainSystemWorkFlowInstance.class);
			//验证credit
			List<InductionCredit> ics = commonDao.findByHQL(oSession,"from InductionCredit where liveDate>0 and abandoned=0",InductionCredit.class);
			for (InductionCredit ic : ics) {
				if(!ic.validate()) {
					//移除当前人员
					{
						TrainBasic trainBasic=ic.getTrainbasic();
						System.out.println(LangHelper.getMessage("x_0190") + "："+ic.getEmployee().getName()+ LangHelper.getMessage("x_0191") + "："+trainBasic.getName());
						ic.setAbandoned(true);
						trainBasic.adandonRecord(this.getRedisStringUtil(), ic.getEmployee());
						//删除人员
						Optional<MemberBasic> basic=trainBasic.getCourseMemberAllList().stream().filter(x->x.getEmployee().getId().equals(ic.getEmployee().getId())).findFirst();
						if(basic.isPresent()) {
							trainBasic.getCourseMemberAllList().remove(basic.get());
							//抽象不足，待封装
							if(ic.getOwner().getType().equals(Train_type.exam)) {
								ExaminationMember member=commonDao.findById(oSession,basic.get().getId(), ExaminationMember.class);
								if(member!=null) {
									member.setExamination(null);
									commonDao.delete(oSession,member);
								}
							}else {
								CourseMember member=commonDao.findById(oSession,basic.get().getId(), CourseMember.class);
								if(member!=null) {
									member.setOwner(null);
									commonDao.delete(oSession,member);
								}
							}
							commonDao.delete(oSession,basic.get());
						}
					}
					ic.setAbandoned(true);
					ic.getOwner().getTrain().adandonRecord(this.getRedisStringUtil(),ic.getEmployee());
					JSONObject param=new JSONObject();
					param.put("type",calcCon.validate.toString());
					param.put("validate", ic.getOwner().getOwner().getCode());
					param.put("id", ic.getEmployee().getId());
					//添加培训过期事件
					observer.sendDateValidateEvent(oSession,param);
				}
			}
			//全局成员验证
//			for (TrainSystemWorkFlowInstance tw : trainWFs) {
//				
//				JSONObject param=new JSONObject();
//				param.put("type", calcCon.complete.toString());
//				param.put("id",tw.getoEmployee().getId());
//				//内部定时分配任务
//				//添加培训完成事件、匹配间隔时间
//				observer.sendCompleteEvent(oSession, param);
//			}
			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				LOGGER.error(e);
				LOGGER.error(LangHelper.getMessage("x_0192") + "、" + LangHelper.getMessage("x_0193"));
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
}
