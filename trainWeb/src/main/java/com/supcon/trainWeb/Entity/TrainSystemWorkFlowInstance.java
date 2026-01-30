package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.HashSet;
import java.util.Set;

 
@Entity 
@Table
public class TrainSystemWorkFlowInstance {
	
	public TrainSystemWorkFlowInstance() {
		
	}
	//状态初始化构造函数
	public TrainSystemWorkFlowInstance(TrainSystemExecuteStart start, Employee employee) {
		contents=new HashSet<TrainSystemExecuteNodeContent>();
		setStartNode(start);
		setoEmployee(employee);
		setCurNode(start);
	}
	
	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return id.hashCode();
	}
	
	public boolean execute(RedisStringUtil redisStringUtil, Session session, BaseDaoNoGenericsImp dao,JSONObject  Param, String strCurEmployeeID,
			IMediator mediator) throws Exception {
		if (getCurNode() == null) {
			return false;
		}
		TrainSystemExecuteBase oNext = null;

		oNext = getCurNode().execute(redisStringUtil, session,dao, this, Param, strCurEmployeeID,mediator);

		if (oNext == null) {
			setCurNode(null);
			// 流程已经结束
			System.out.println(LangHelper.getMessage("x_0229"));
			return true;
		} else {
			if (oNext != getCurNode()) {
				setCurNode(oNext);
				return true;
			}
		}

		return false;
	}
	
		
	public boolean update(RedisStringUtil redisStringUtil, Session session, BaseDaoNoGenericsImp dao, JSONObject p, String id) throws Exception {
		
		if (getCurNode() == null) {
			return false;
		}
		getCurNode().update(  redisStringUtil, session,dao, this, p, id);
		return true;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		TrainSystemWorkFlowInstance other = (TrainSystemWorkFlowInstance) obj;
		return (id.equals(other.getId()));

	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public int getVersion() {
		return version;
	}
	
	public void setVersion(int version) {
		this.version = version;
	}
	
	public TrainSystemExecuteBase getCurNode() {
		return curNode;
	}
	
	public void setCurNode(TrainSystemExecuteBase curNode) {
		this.curNode = curNode;
	}
	
	public Employee getoEmployee() {
		return oEmployee;
	}
	
	public void setoEmployee(Employee oEmployee) {
		this.oEmployee = oEmployee;
	}
	
	public TrainSystemExecuteBase getStartNode() {
		return startNode;
	}
	public void setStartNode(TrainSystemExecuteBase startNode) {
		this.startNode = startNode;
	}

	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@Version
	private int version;
	
	@ManyToOne(fetch = FetchType.LAZY) 
	@JoinColumn(name = "curNode", nullable = true)
	private TrainSystemExecuteBase curNode;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employeeID", nullable = true)
	private Employee oEmployee;
	
	@ManyToOne(fetch = FetchType.LAZY) 
	@JoinColumn(name = "startNode", nullable = true)
	private TrainSystemExecuteBase startNode;

	public JSONObject getJSONData() {
		JSONObject o=new JSONObject();
		
		getCurNode().getJsonData(o);
		o.put("version", this.getStartNode().getWfVersion());
		return o;
	}
	//初始化节点瞬时状态
	public void initState(Employee employee,Session session, BaseDaoNoGenericsImp dao) {
		Set<TrainSystemExecuteBase> bas=new HashSet<TrainSystemExecuteBase>();
		getStartNode().getAllChilds(bas);
		for (TrainSystemExecuteBase train : bas) {
			if(train.getType().equals(TrainSystemExecuteBase.Action)) {
				//新建类
				TrainSystemExecuteNodeContent content=new TrainSystemExecuteNodeContent();
				content.setNode(((TrainSystemExecuteNode)train));
				content.setOwner(this);
				dao.save(session,content);
				this.getContents().add(content);
			};
		}
		dao.saveOrUpdate(session, this);		
	}
	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name="wfid")
	public Set<TrainSystemExecuteNodeContent> contents;
	
	public Set<TrainSystemExecuteNodeContent> getContents() {
		return contents;
	}
	public void setContents(Set<TrainSystemExecuteNodeContent> contents) {
		this.contents = contents;
	}
	public boolean forceOverWF() {
		
		return true;
	}
	public boolean isCompletion(Session session,BaseDaoNoGenericsImp dao,String emId) {
		
		return getCurNode().isCompeletion(session, dao, this, emId);

	}
	
}
