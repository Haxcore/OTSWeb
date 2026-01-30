package com.supcon.trainWeb.Entity.InductionEntity;

import com.supcon.commonResource.LangHelper;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.TrainSystemWorkFlowInstance;

public interface TrainSystemCommonInterface {
	
	//状态初始化
	public default boolean initState(Session session, BaseDaoNoGenericsImp dao, JSONObject param, String strCurUserEmployeeID, TrainSystemWorkFlowInstance oWFInstance, IMediator mediator) {
		
		System.out.println(LangHelper.getMessage("z_0477") + LangHelper.getMessage("auto_1917"));
		return false;
	}
	//新员工入职
	public default void addEmployeeEvent(Employee employee) {
		
		System.out.println(LangHelper.getMessage("x_0196"));
	}
	//部门转岗
	public default void updateEmployeeEvent(RedisStringUtil redisStringUtil , Session session, BaseDaoNoGenericsImp dao, Employee employee,TrainSystemWorkFlowInstance oWFInstance) {
		
		System.out.println(LangHelper.getMessage("x_0197"));
	}
	//培训过期
	public default void trainOutdue(Employee employee) {
		
		System.out.println(LangHelper.getMessage("x_0198"));
	}
	//无培训内容
	public default void unexistContentEvent(Employee employee) {
		
		System.out.println(LangHelper.getMessage("x_0199"));
	}
	//任务完成事件
	public default void nodeCompelete(Employee employee) {
		
		System.out.println(LangHelper.getMessage("auto_1671") + LangHelper.getMessage("auto_1764"));
	}
	//执行前条件条件判断
	public void preExecute(RedisStringUtil redisStringUtil,JSONObject param, Session session, BaseDaoNoGenericsImp dao, String strCurUserEmployeeID,TrainSystemWorkFlowInstance oWFInstance);
	public default int getWfVersion() {
		return 0;
	}
	
	public default boolean isCompeletion(Session session,BaseDaoNoGenericsImp dao,TrainSystemWorkFlowInstance trainSystemWorkFlowInstance, String emId) {
		return false;
	}
 
}
