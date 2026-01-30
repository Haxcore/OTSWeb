package com.supcon.workflow.Entity;

import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import java.util.Queue;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
 
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.Time;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

import net.bytebuddy.utility.JavaConstant.Dynamic;

import java.util.LinkedList;
 
import java.util.ArrayList;
 
@Entity
@Table
public class ActionStart extends ActionBase{

	@Column
    public   boolean defaultwf;//业务流:是否为默认业务流
    public   void UpdateLeave(int i)
    {

        if (getLevel() == 0)
        {
            setLevel(i * 10);
             getRefShape().UpdateLeave(getLevel());
        }
    }
    @Column
	private int wfVersion ;
    @Column
	private   boolean bdelete  ;//标记是否被删除,彻底删除暂时不能实现
    public   boolean bDisable;//使能标记，false时，制定的表单立即失效
    public   ActionStart()
    {
        bDisable = false;
        setBdelete(false);
        setModifyTime(Time.initTime);
       
        defaultwf = false;
        setSystemitem(true);
        setRefTable(new HashSet<TableBasic>());
        setWfVersion(0);
         
    }

    
    @ManyToOne(cascade=CascadeType.ALL,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(nullable=true)
	private   ActionBase refShape ;

  //  public virtual string type { get; set; }
    @Column
    public   boolean state; //状态 1： 有效， 0 无效
    
  
    @Column(name="actiondesc")
	private   String desc;
    @Column
	private   String name ;
    @Column
	private  boolean systemitem ;

    @OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name="ActionStartRefTableBasic")
	private    Set<TableBasic> RefTable ;
    
    @ManyToOne(cascade=CascadeType.ALL,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="oWFClass" ,nullable=true)
	private   WFClass oWFClass ;
    
    @ManyToOne(cascade=CascadeType.ALL,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(nullable=true)
	private   Employee modifyEmployee ;
    @Column
	private   Timestamp modifyTime ;
    
    
    @OneToMany(fetch = FetchType.LAZY) 
 	@JoinColumn(name="ActionStartRefuseTableSet")
	private Set<TableBasic> useTableSet ; //使用该工作流的表单集合
    
    @Override
    public  void getNextNode(  List<ActionBase> nextlist)
    {
        if (getRefShape() != null)
        {
            nextlist.add(getRefShape());
        } 
    }
    
    @Override
    public   void getAllNode( List<ActionBase> AllNodeDic)
    {
        if (getRefShape() != null)
        {
            if (AddNodeToAllNodeList(AllNodeDic, getRefShape()))
            {
                getRefShape().getAllNode(AllNodeDic);
            }
        }
    }

    public   void addRefTable(Session session, BaseDaoNoGenericsImp dao, TableBasic oRefTable)
    {
        getRefTable().add(oRefTable);

        if (getRefShape() instanceof ActionLine)
        {
            ActionNode oNode =(ActionNode)( ((ActionLine )getRefShape()).getEndrefshape()  );
            String strtemp = "";
            String strcanEdit  = oRefTable.getTableCanEditFieldJsonData();
            JSONArray ary = JSONArray.parseArray(strcanEdit);
            
            for(int i=0; i<ary.size(); ++i)
            {
            	if(strtemp.isEmpty())
            	{
            		strtemp = ary.getJSONObject(i).getString("name") +"("+ary.getJSONObject(i).getString("required")+")";
            	}
            	else
            	{   
            			strtemp = strtemp  +","+ ary.getJSONObject(i).getString("name") +"("+ary.getJSONObject(i).getString("required")+")";
        	}

            }
            
            oNode.setCaneditfieldid(strcanEdit);
            oNode.setCaneditfield(strtemp);
        }
        else
        {
       
        	
            ActionNode oNode =(ActionNode)dao.findById( session, 	((ActionLine)dao.findById(session, getRefShape().getId(), ActionLine.class)).getEndrefshape().getId(), ActionNode.class);
            
            String strtemp = "";
            String strcanEdit  = oRefTable.getTableCanEditFieldJsonData();
            JSONArray ary = JSONArray.parseArray(strcanEdit);
            
            for(int i=0; i<ary.size(); ++i)
            {
            	if(strtemp.isEmpty())
            	{
            		strtemp = ary.getJSONObject(i).getString("name") +"("+ary.getJSONObject(i).getString("required")+")";
            	}
            	else
            	{   
            			strtemp = strtemp  +","+ ary.getJSONObject(i).getString("name") +"("+ary.getJSONObject(i).getString("required")+")";
        	}

            }
            
            oNode.setCaneditfieldid(strcanEdit);
            oNode.setCaneditfield(strtemp);

        }
    }

    @Override
    public   ActionBase execute( Session session, BaseDaoNoGenericsImp dao,  WorkFlowInstance oWFInstance, Map<String,String[]> Param, String strCurUserEmployeeID,IMediator mediator) throws Exception
    {


        if (getRefShape() != null)
        {
            oWFInstance.setCurActionNode(this);
            return getRefShape().execute(session, dao, oWFInstance, Param,strCurUserEmployeeID, mediator);
        }

        return this;
    }
    @Override
    public   String GetActionType()
    {
        return ActionType.Start;
    }
    @Override
    public void getJsonData(JSONObject dyInfo)
    {
    	
		dyInfo.put("type", GetActionType());
		dyInfo.put("left",       getLeft());
		dyInfo.put("top",        getTop());
		dyInfo.put("width",      getWidth());
		dyInfo.put("height",     getHeight() ); 
		dyInfo.put("outref",     getRefShape() == null ? "": getRefShape().getId());
		dyInfo.put("title",       getTitle());
		dyInfo.put("id", getId());
		dyInfo.put("needsign", this.getNeedsign()?"1":"0");
       
    }

    //获取整个工作流的JSON
    
 
    public   JSONArray getWFJSON()
    {
        Map<String, ActionBase> oActionMap = new HashMap<String, ActionBase>();

        Queue<ActionBase> oSearchQueue = new LinkedList<ActionBase>();



        oSearchQueue.offer(this);


        while (oSearchQueue.size() != 0)
        {


            ActionBase oAction = oSearchQueue.poll();


            if (oActionMap.containsKey(oAction.getId()))
            {
                continue;
            }

            oActionMap.put(oAction.getId(), oAction);


            List<ActionBase> oListNext = new ArrayList<ActionBase>();
            oAction.getNextNode(oListNext);


            for (int i = 0; i < oListNext.size(); ++i)
            {
                oSearchQueue.offer(oListNext.get(i));
            }

        }
  
        JSONArray dyArray = new JSONArray();

 
        	
        	for (Map.Entry<String, ActionBase> entry : oActionMap.entrySet())  
        {
        		JSONObject dyItem = new JSONObject();
            
           entry.getValue().getJsonData(dyItem);

            dyArray.add(dyItem);
        }




        return dyArray  ;
    }

	public boolean isBdelete() {
		return bdelete;
	}

	public void setBdelete(boolean bdelete) {
		this.bdelete = bdelete;
	}

	public int getWfVersion() {
		return wfVersion;
	}

	public void setWfVersion(int wfVersion) {
		this.wfVersion = wfVersion;
	}

	public ActionBase getRefShape() {
		return refShape;
	}

	public void setRefShape(ActionBase refShape) {
		this.refShape = refShape;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isSystemitem() {
		return systemitem;
	}

	public void setSystemitem(boolean systemitem) {
		this.systemitem = systemitem;
	}

	public Set<TableBasic> getRefTable() {
		return RefTable;
	}

	public void setRefTable(Set<TableBasic> refTable) {
		RefTable = refTable;
	}

	public WFClass getoWFClass() {
		return oWFClass;
	}

	public void setoWFClass(WFClass oWFClass) {
		this.oWFClass = oWFClass;
	}

	public Employee getModifyEmployee() {
		return modifyEmployee;
	}

	public void setModifyEmployee(Employee modifyEmployee) {
		this.modifyEmployee = modifyEmployee;
	}

	public Timestamp getModifyTime() {
		return modifyTime;
	}

	public void setModifyTime(Timestamp modifyTime) {
		this.modifyTime = modifyTime;
	}

	public Set<TableBasic> getUseTableSet() {
		return useTableSet;
	}

	public void setUseTableSet(Set<TableBasic> useTableSet) {
		this.useTableSet = useTableSet;
	}
}
