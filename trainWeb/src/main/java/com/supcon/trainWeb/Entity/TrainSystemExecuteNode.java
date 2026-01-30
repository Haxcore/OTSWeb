package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.InductionEntity.InductSystemNode;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;
import org.hibernate.Session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table
public class TrainSystemExecuteNode extends TrainSystemExecuteBase {
	
	public TrainSystemExecuteNode(int left, int top, int width, int height) {
		super(left, top, width, height);
	}
	public TrainSystemExecuteNode() {
		super();
	}
	@Override
	public boolean isCompeletion(Session session, BaseDaoNoGenericsImp dao,
			TrainSystemWorkFlowInstance oWFInstance,String empId) {
		Set<TrainBasic> contents=getContents(oWFInstance);
		Boolean isComplete=true;
		//所有通过的培训记录
		List<InductionCredit> validateCredits=new ArrayList<InductionCredit>();
		//判断是否所有任务都已完成--该成员所在的培训
		for (TrainBasic train : contents) {
			
			if(!train.getPubState()) {
				continue;
			}
			@SuppressWarnings("unchecked")
			List<InductionCredit> ics=session.createQuery("from InductionCredit where employee.id=?0 and trainbasic.id=?1 and abandoned=0 order by overTime desc").setParameter(0, empId).setParameter(1, train.getId()).list();
			
			if(ics.size()>0) {
				//取最后一次判断
				for (InductionCredit ic : ics) {
					
					isComplete=ic.validate();
					if(isComplete) {
						validateCredits.add(ic);
						break;
					}
				}
			}else {
				isComplete=false;
			}
			if(!isComplete) {
				break;
			}
		}
		return isComplete;
	}
	public TrainSystemExecuteBase executeCalc(RedisStringUtil   redisStringUtil,  Session session, BaseDaoNoGenericsImp dao,
			TrainSystemWorkFlowInstance oWFInstance, JSONObject param, String empId, IMediator mediator) throws Exception{
		
		System.out.println(LangHelper.getMessage("x_0214"));
		Set<TrainBasic> contents=getContents(oWFInstance);
		Boolean isComplete=true;
		Boolean isEmpty=contents.size()==0;
		//所有通过的培训记录
		List<InductionCredit> validateCredits=new ArrayList<InductionCredit>();
		//判断是否所有任务都已完成--该成员所在的培训
		for (TrainBasic train : contents) {
			
			if(!train.getPubState()) {
				continue;
			}
			@SuppressWarnings("unchecked")
			List<InductionCredit> ics=session.createQuery("from InductionCredit where employee.id=?0 and trainbasic.id=?1 and abandoned=0 order by overTime desc").setParameter(0, empId).setParameter(1, train.getId()).list();
			
			if(ics.size()>0) {
				//取最后一次判断
				for (InductionCredit ic : ics) {
					
					isComplete=ic.validate();
					if(isComplete) {
						validateCredits.add(ic);
						break;
					}
				}
			}else {
				isComplete=false;
				break;
			}
		}
		//获取最后完成时间
		InductionCredit lastCredit=null;
		if(validateCredits.size()>0) {
			lastCredit=validateCredits.stream().max(Comparator.comparing(InductionCredit::getOverTime)).get();
		}
		if(getReTrain()&&!isEmpty) {
			System.out.println(LangHelper.getMessage("x_0215"));
			return this;
		}
		//最后确认需要节点变换则调用父类执行方法--传入需要的条件、间隔时间等
		if(isComplete) {
			if(lastCredit!=null) {
				param.put("timeout", lastCredit.periodDays());
			}
			//TODO 默认条件未完成所有任务后才进行状态变迁判断、若存在强制条件进行状态变换时，此处需要重写--再次调用执行函数时将参数初始化--变为节点完成事件，不继承上一节点事件参数 2021-11-25
			//TODO 添加培训完成或无培训状态切换事件
			param.put("type", "complete");
			if(isEmpty) {
				param.put("type", "abnormal");
				System.out.println(LangHelper.getMessage("x_0216"));
			}
			return super.execute(redisStringUtil, session, dao, oWFInstance, param, empId, mediator);
		}
		System.out.println(LangHelper.getMessage("x_0217"));
		return this;
	}
	@Override
	public TrainSystemExecuteBase executeNode( RedisStringUtil redisStringUtil, Session session, BaseDaoNoGenericsImp dao,JSONObject  Param, String strCurEmployeeID,
			TrainSystemWorkFlowInstance oWFInstance,IMediator mediator) throws Exception
    {
		super.executeNode(redisStringUtil, session, dao, Param, strCurEmployeeID, oWFInstance, mediator);
    	//进行任务分配动作
		Employee emp=dao.findById(session,strCurEmployeeID, Employee.class);
			
		System.out.println(LangHelper.getMessage("x_0218") + emp.getName());
		
		//首次进入时初始化
		this.initState(session, dao, Param, strCurEmployeeID,oWFInstance, mediator);
		
		Set<TrainBasic> contents=getContents(oWFInstance);
		
		reTrain(redisStringUtil, session,dao,emp,contents);
		
		for (TrainBasic trainbasic : contents) {
			
			Train_type type=trainbasic.getInductionSystemTrain().getType();
			
			if(trainbasic.getCourseMemberAllList().stream().filter(x->x.getEmployee().equals(emp)).count()==0) {
				
				MemberBasic mb=new MemberBasic();
				
				if(type.equals(Train_type.course)){
					Course course=dao.findById(session, trainbasic.getId(),Course.class);
					mb=new CourseMember();
					mb.setTrainBasic(course);
					dao.saveOrUpdate(session,course);
				}else if(type.equals(Train_type.exam)){
					Examination exam=dao.findById(session, trainbasic.getId(), Examination.class);
					mb=new ExaminationMember();
					mb.setTrainBasic(exam);
					dao.saveOrUpdate(session,exam);
				}
				mb.setEmployee(emp);
				mb.setCreatetime(new Timestamp(System.currentTimeMillis()));
				trainbasic.getCourseMemberAllList().add(mb);
				
				dao.save(session,mb);
				
				try {
					Set<String> address=new HashSet<String>();
					address.add(emp.getEmail());
					CommonHelper.sendMsg2Email(address, LangHelper.getMessage("x_0219"), LangHelper.getMessage("x_0219") + "：" + trainbasic.getName());
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					System.out.println(LangHelper.getMessage("auto_675"));
				}
			}
		}
		//若无当前成员适用培训、若无设置则将卡在当前节点，无法进入 下一节点----1.前端设置无培训则跳转，或内部设置无培训直接跳转到下一节点则 跳转到下一满足条件的节点
		return this.executeCalc(redisStringUtil, session, dao, oWFInstance, Param, strCurEmployeeID, mediator);
		
    }
 
	
	private void reTrain(RedisStringUtil redisStringUtil  , Session session, BaseDaoNoGenericsImp dao,Employee emp,Set<TrainBasic> contents) {
		//有效期内重新培训
		for (TrainBasic trainbasic : contents) {
			//无论是否存在credit对象都无效化当前课程记录
			if(this.getReTrain()) {
				trainbasic.adandonRecord(redisStringUtil,emp);
			}
			List<InductionCredit> credits=dao.findByHQL(session,"from InductionCredit where employee=?0 and trainbasic=?1 and abandoned=0 order by overTime desc", InductionCredit.class, emp,trainbasic);
			if(credits.size()>0) {
				InductionCredit cre=credits.get(0);
				if(cre.validate()) {
					if(this.getReTrain()) {
						cre.setAbandoned(true);
						trainbasic.adandonRecord(redisStringUtil,emp);
					}
				}else {
					cre.setAbandoned(true);
					trainbasic.adandonRecord(redisStringUtil,emp);
				}
			}
		}
	}
	@Override
	public boolean initState(Session session, BaseDaoNoGenericsImp dao, JSONObject param, String emp,
			TrainSystemWorkFlowInstance oWFInstance, IMediator mediator) {
		// TODO Auto-generated method stub
		super.initState(session, dao, param, emp, oWFInstance, mediator);
		//状态初始化
		TrainSystemExecuteNodeContent content=null;
		for (TrainSystemExecuteNodeContent tc : oWFInstance.getContents()) {
			if(tc.getNode().getId().equals(this.getId())) {
				content=tc;
				content.getContents().clear();
				break;
			}
		}
		if(contentNode != null)
		{
		for (InductionSystemTraining it : contentNode.getContents()) {
			//是否发布状态
			if(!it.getPublicState()||it.getDeleteState()||it.getDeprecated()) {
				continue;
			}
			if(it.contain(dao.findById(session, emp, Employee.class))) {
				
				content.getContents().add(it.getTrain());
				dao.saveOrUpdate(session,content);
			}
		}
		}
		return true;
	}
	public String getType()
    {
        return TrainSystemExecuteBase.Action;
    }
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="inductNodeId")
	private InductSystemNode contentNode;
	public InductSystemNode getContentNode() {
		return contentNode;
	}
	//有效期内是否重新培训
	@Column
	public Boolean reTrain;
	
	public Boolean getReTrain() {
		return reTrain!=null?reTrain:false;
	}
	public void setReTrain(Boolean reTrain) {
		this.reTrain = reTrain;
	}
	public void setContentNode(InductSystemNode contentNode) {
		this.contentNode = contentNode;
	}
	@Override
	public void getJsonData(JSONObject dyInfo) {
		
		super.getJsonData(dyInfo);
		if(contentNode!=null) {
			dyInfo.put("contentValue", contentNode.getCode()+":"+contentNode.getName());
			dyInfo.put("contentID", contentNode.getId());
		}
		dyInfo.put("reTrain", getReTrain());
		
	}
	@Override
	public void updateEmployeeEvent(RedisStringUtil redisStringUtil , Session session, BaseDaoNoGenericsImp dao, Employee employee,TrainSystemWorkFlowInstance oWFInstance) {
	
		//切换部门需要重新构造节点培训内容
		super.updateEmployeeEvent(  redisStringUtil, session, dao, employee,oWFInstance);
		for (TrainBasic trainBasic : getContents(oWFInstance)) {
			//移除当前节点成员
			trainBasic.adandonRecord(    redisStringUtil,employee);
			Optional<MemberBasic> basicOption=trainBasic.getCourseMemberAllList().stream().filter(x->x.getEmployee().getId().equals(employee.getId())).findFirst();
			if(!basicOption.isPresent()) {
				continue;
			}
			MemberBasic basic=basicOption.get();
			if(trainBasic.getRealType().equals(Train_type.exam)) {
				ExaminationMember member=dao.findById(session,basic.getId(), ExaminationMember.class);
				if(member!=null) {
					member.setExamination(null);
					dao.delete(session,member);
				}
			}else {
				CourseMember member=dao.findById(session,basic.getId(), CourseMember.class);
				if(member!=null) {
					member.setOwner(null);
					dao.delete(session,member);
				}
			}
			trainBasic.getCourseMemberAllList().remove(basic);
			basic.setTrainBasic(null);
			dao.delete(session,basic);
		}
		//判断是否转岗后清除 
		/*List<InductionCredit> credits=dao.findByHQL(session,"from InductionCredit where employee=?0 and expired=1 and abandoned=0", InductionCredit.class, employee);
		for (InductionCredit inductionCredit : credits) {
			
			TrainBasic trainBasic=inductionCredit.getTrainbasic();
			inductionCredit.setAbandoned(true);
			trainBasic.adandonRecord(employee);
			//删除人员
			Optional<MemberBasic> basicOption=trainBasic.getCourseMemberList().stream().filter(x->x.getEmployee().getId().equals(employee.getId())).findFirst();
			if(!basicOption.isPresent()) {
				continue;
			}
			MemberBasic basic=basicOption.get();
			trainBasic.getCourseMemberList().remove(basic);
			//抽象不足，待封装
			if(inductionCredit.getOwner().getType().equals(Train_type.exam)) {
				ExaminationMember member=dao.findById(session,basic.getId(), ExaminationMember.class);
				if(member!=null) {
					member.setExamination(null);
					dao.delete(session,member);
				}
			}else {
				CourseMember member=dao.findById(session,basic.getId(), CourseMember.class);
				if(member!=null) {
					member.setOwner(null);
					dao.delete(session,member);
				}
			}
			dao.delete(session,basic);
		}*/
	}
	public Set<TrainBasic> getContents(TrainSystemWorkFlowInstance oWFInstance){
		Set<TrainBasic> contents=new HashSet<TrainBasic>();
		for (TrainSystemExecuteNodeContent tc : oWFInstance.getContents()) {
			if(tc.getNode().getId().equals(this.getId())) {
				contents=tc.getContents();
				break;
			}
		}
		return contents;
	}
 

}
