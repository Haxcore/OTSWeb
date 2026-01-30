package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.InductionEntity.TrainSystemCommonInterface;
import com.supcon.trainWeb.Entity.TrainSystemExecuteLine.calcCon;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

 
 

@Entity
@Table
public class TrainSystemExecuteBase implements 	TrainSystemCommonInterface{
    public static String Start = "start";
    public static String End = "end";
    public static String Action = "action";
    public static String Line = "line";
    
    public TrainSystemExecuteBase(int left, int top, int width, int height) {
		this();
		this.left = left;
		this.top = top;
		this.width = width;
		this.height = height;
	}
	public void executeNode()
    {
    	System.out.println(LangHelper.getMessage("x_0213") + "  executeNode");
    }
    public TrainSystemExecuteBase()
	{	setId(UUID.randomUUID().toString());
		refInShapeSet = new HashSet<TrainSystemExecuteLine>();
		refOutShapeSet = new HashSet<TrainSystemExecuteLine>();
		title = "";
	}
 
    public TrainSystemExecuteBase execute(RedisStringUtil redisStringUtil,Session  session,BaseDaoNoGenericsImp dao,  TrainSystemWorkFlowInstance oWFInstance, JSONObject Param, String strCurUserEmployeeID,IMediator mediator) throws Exception
    {
    	//节点切换前操作
		for(TrainSystemExecuteLine iter :   this.getRefOutShapeSet())
		{
			//条件判断
			if(iter.calc(Param))
			{
				//节点切换前操作--例如人员变更时当前所在节点的培训重置等
				this.preExecute(redisStringUtil,Param,session,dao,strCurUserEmployeeID,oWFInstance);
				TrainSystemExecuteBase temp = iter.getEndrefshape();
				if(null != temp)
				{
					temp=temp.executeNode(  redisStringUtil,session, dao, Param, strCurUserEmployeeID,oWFInstance, mediator);
					if(temp==null||temp.getType().equals(TrainSystemExecuteBase.End))
					{
						return null;
					}
					return temp;
				}
			}
		}
    	return this;
    }
	
    @Override
    public void preExecute(RedisStringUtil redisStringUtil ,JSONObject param, Session session, BaseDaoNoGenericsImp dao, String strCurUserEmployeeID, TrainSystemWorkFlowInstance oWFInstance) {
		
		if(param.get("type")==null){
			return;
		}
		Employee employee=dao.findById(session, strCurUserEmployeeID, Employee.class);
		switch (calcCon.valueOf(param.getString("type"))) {
		case addEmployee:
			
			this.addEmployeeEvent(employee);
			
			break;
		case updateEmployee:
			
			this.updateEmployeeEvent(  redisStringUtil ,session,dao,employee,oWFInstance);
			
			break;
		case publish:
			
			break;
		case validate:
			
			this.trainOutdue(employee);
			
			break;
		case complete:
			
			break;
		default:
			
			break;
		}
		
	}
	public void update(RedisStringUtil redisStringUtil,Session session, BaseDaoNoGenericsImp dao,
			TrainSystemWorkFlowInstance trainSystemWorkFlowInstance, JSONObject p, String id) throws Exception {
		
		this.executeNode(  redisStringUtil, session, dao, p, id,trainSystemWorkFlowInstance,null);
	}
	
	@OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name = "NodeRefInLine")
	private Set<TrainSystemExecuteLine> refInShapeSet;
	
	@OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name = "NodeRefOutLine")
	private Set<TrainSystemExecuteLine> refOutShapeSet;

	public Set<TrainSystemExecuteLine> getRefInShapeSet() {
		return refInShapeSet;
	}

	public void setRefInShapeSet(Set<TrainSystemExecuteLine> refInShapeSet) {
		this.refInShapeSet = refInShapeSet;
	}

	public Set<TrainSystemExecuteLine> getRefOutShapeSet() {
		return refOutShapeSet;
	}

	public void setRefOutShapeSet(Set<TrainSystemExecuteLine> refOutShapeSet) {
		this.refOutShapeSet = refOutShapeSet;
	}
    
    
     
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
    
	@Column
	private String remark ;
	  
	public void getNextNode(  List<TrainSystemExecuteBase> nextlist){
		
	  for(TrainSystemExecuteLine iter : refOutShapeSet){
		  
	  	nextlist.add(iter);
	  }
	  
	}

    @Column
	private   String name ;
    @Column
	private int wfVersion ;
    @Column
 	private   boolean bdelete  ;//标记是否被删除,彻底删除暂时不能实现
    
 
    public   String getType()
    {
        return TrainSystemExecuteBase.Start;
    }
   
    public void getJsonData(JSONObject dyInfo)
    {
    	
    	JSONArray ary = new JSONArray();
    	
    	 for(TrainSystemExecuteLine iter : refOutShapeSet)
		  {
    		 ary.add(iter.getId());
		  }
    	 
    	dyInfo.put("type", getType());
		dyInfo.put("left",       getLeft());
		dyInfo.put("top",        getTop());
		dyInfo.put("width",      getWidth());
		dyInfo.put("height",     getHeight() ); 
		dyInfo.put("outref",     ary.toString());
		dyInfo.put("name",       getName());
		dyInfo.put("title",       getTitle());
		dyInfo.put("id", getId());
    }
    @Version
	private int version; 

	public int getVersion() {
		return version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		TrainSystemExecuteBase other = (TrainSystemExecuteBase) obj;
		 return	 (getId().equals(other.getId()));
		 
	}
	@Column(name="leftex")
	private   int left;
	@Column
	private   int top ;
	@Column
	private   int width ;
	@Column
	private   int height ;
	
	
     /// public virtual Company company { get; set; }
	@Column
	protected   String title ;
	
	public String getTitle() {
		return title!=null?LangHelper.getMessage(title):"";
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public int getLeft() {
		return left;
	}

	public void setLeft(int left) {
		this.left = left;
	}

	public int getTop() {
		return top;
	}

	public void setTop(int top) {
		this.top = top;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	public TrainSystemExecuteBase executeNode(RedisStringUtil redisStringUtil, Session session, BaseDaoNoGenericsImp dao, JSONObject Param, String strCurEmployeeID,
			TrainSystemWorkFlowInstance oWFInstance, IMediator mediator) throws Exception {
		System.out.println("base executeNode");
		return this;
		
	}
	//n叉树向上递归出根节点即 开始节点
	public TrainSystemExecuteBase getRootNode() {
		
		if (getRefInShapeSet() == null||getRefInShapeSet().size()==0) {
			return this;
		}
		TrainSystemExecuteBase train=null;
		for (TrainSystemExecuteLine line : getRefInShapeSet()) {
			train=line.getStartrefshape();
		}
		return train.getRootNode();
	}
	public void getAllChilds(Set<TrainSystemExecuteBase> bas) {
		if(bas.contains(this)) {
			return;
		}
		bas.add(this);
		for (TrainSystemExecuteLine train : this.getRefOutShapeSet()) {
			TrainSystemExecuteBase node=train.getEndrefshape();
			node.getAllChilds(bas);
		}
	}
}
