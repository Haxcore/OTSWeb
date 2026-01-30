package com.supcon.trainWeb.Entity.InductionEntity;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Dao.InductiontTrainDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**上岗培训任务调度，每日零点点进行有效期校验
 * @author liyiwei
 *
 */
@Component
public class InductionTimeIntevalTask extends JobTaskBase implements InductionInterface{

	public InductionTimeIntevalTask() {
		super();
	}
	 public static final Logger LOGGER = LogManager.getLogger(InductionTimeIntevalTask.class);
	@Autowired
	private InductiontTrainDao itDao;
	
	@Autowired
	private BaseDaoNoGenericsImp commonDao;
	
	@Autowired
	private InductionObserverTask ob;
	
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.zeroschedule;
	}
	
	@Override
	public boolean run() {
		try(Session oSession=commonDao.openSession()){
			
			Transaction transaction = oSession.beginTransaction();
			//全局成员验证
			List<InductionTraining> its=itDao.findAllPublicInductions(oSession);
			Set<String> empIds=new HashSet<String>();
			for (InductionTraining it : its) {
			
				for (InductionCredit credit : it.getCredits()) {
					System.out.println(LangHelper.getMessage("x_0194"));
					if(!credit.validate()||credit.getAbandoned()) {
						ob.redistribute(credit.getEmployee().getId(),credit.getId(),oSession);
						empIds.add(credit.getEmployee().getId());
					}
				}
			}
			try {
				transaction.commit();
				ob.addStacks(empIds);
			} catch (Exception e) {
				transaction.rollback();
				LOGGER.error(e);
				LOGGER.error(LangHelper.getMessage("x_0195"));
			}
			
		}catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
}
