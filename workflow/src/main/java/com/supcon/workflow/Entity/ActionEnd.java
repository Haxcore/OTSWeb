package com.supcon.workflow.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
 
import com.supcon.TableObj.TableOperType;
import com.supcon.TableObj.TableState;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Time;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PendingTableItem;
 

@Entity
@Table
public class ActionEnd  extends ActionBase{
	
	@Override
    public  void UpdateLeave(int i)
    {

        if (getLevel() == 0)
        {
            setLevel(i * 10);
            if (getRefOutShape() != null)
            {
                getRefOutShape().UpdateLeave(getLevel());
            }
        }
    }
	
    public   boolean addOutShape(ActionLine line)
    {

        if (getRefOutShape() != null)
        {
            return false;
        }
        setRefOutShape(line);

        return true;
    }
	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "RefOutShape", nullable = true)
	private   ActionBase RefOutShape ;
    public ActionEnd()
    {
        setNote_CreaterEmployee(false);
        setNote_employee(new HashSet<Employee>());
       
    
      
        setRefOutShape(null);
        RefShapeSet = new HashSet<ActionLine>();
    }
    @Override
    public   String GetActionType()
    {
        return ActionType.End;
    }
    @Override
    public   void getAllNode( List<ActionBase> AllNodeDic)
    {
    }
    
    @OneToMany
	@JoinColumn(name="ActionEndRefEmployeeID")
	private  Set<Employee> note_employee ; //指定知会人员 
    
    @Column
	private   boolean note_CreaterEmployee;//工作流流转到人员处理里是否通知制单人
    @Column
    private  String note_TableField ;//知会表单字段


    @Override
    public   void getPerSpecNode(  List<ActionBase> nextlist)
    {
        for   (ActionLine iter : RefShapeSet)
        {

            iter.getPerSpecNode(  nextlist );
       }
    }
 
    @OneToMany
   	@JoinColumn(name="ActionEndRefActionLine") 
    public   Set<ActionLine> RefShapeSet ;
    
    
    public   void BeforReAgree(BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance,Map<String, String[]> Param)  //反审核执行前调用
    {
        oWFInstance.getCurTable().setState(TableState.applying);
        oWFInstance.getCurTable().setActivetime(Time.initTime) ;
        oWFInstance.getCurTable().setEndActonID(null);
    }
    @Override
    public   ActionBase execute(Session session,BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance, Map<String, String[]> Param, String strCurUserEmployeeID,IMediator mediator) throws Exception
    {
       
   
        {

          //  NoteOtherEmployee(session,dao, this, oWFInstance.curTable, Param); //先发送知会任务,后面如果有审批任务,才会替换知会任务
            oWFInstance.getCurTable().setEndActonID(getId());
            oWFInstance.getCurTable().setActive(session,dao);

        }

    

        return null;
    }

    public   void NoteOtherEmployee(Session session,BaseDaoNoGenericsImp dao, ActionEnd curNode, 
        TableBasic curTable,Map<String, String[]> Param)
    {
        ActionEnd oNode = curNode;

        if (oNode == null)
        {
            return;
        }




        Map<String, Employee> oEmployeeDic = new HashMap<String, Employee>();


        if (oNode.isNote_CreaterEmployee())
        {
        	oEmployeeDic.put(curTable.getCreateTableEmployeeID(),  dao.findById(session, curTable.getCreateTableEmployeeID(), Employee.class) );
        	
            

        }
  

        for (Employee oTemp : oNode.getNote_employee())
        {
            if (!oEmployeeDic.containsKey(oTemp.getId()))
            {
                oEmployeeDic.put( oTemp.getId(), oTemp) ;
            }
        }

 



         
        List<String> oList = new ArrayList<String>();
        

      
        for  (Employee oTemp : oEmployeeDic.values())
        {
            if (oTemp.getnState() == EmployeeState.LEAVE)
            {
                continue;
            }
            PendingTableItem oItem = new PendingTableItem();
            oItem.setAchieveTime(CommonHelper.getNew());
            oItem.setTable(curTable);
            oItem.setTableNeedType(TableOperType.NOTIFYTYPE);
            oItem.setPendingEmployee(oTemp);
            oItem.setPendingOperType(curNode.getTitle());
           dao.save(session, oItem);
            oItem.getPendingEmployee().addPendingItem(oItem,dao,session);

        }

    }
  

    @Override
    public  void getNextNode(  List<ActionBase> nextlist)
    {
        if (getRefOutShape() != null)
        {
            nextlist.add(getRefOutShape());
        }

    }

    @Override
    public   void getJsonData(JSONObject dyInfo)
    {
        

    	JSONArray dyInRef = new JSONArray(); 

        for (ActionLine iter :   RefShapeSet )
        {
            dyInRef.add(iter.getId()); 
        }


        String strNote_employee = "";
        String strNote_employeeid = "";

        {
        	int i = 0;
             
            for (Employee iter : getNote_employee() )
            {
                strNote_employee += iter.getName();
                strNote_employeeid += iter.getId();

                if (i < getNote_employee().size()- 1)
                {
                    strNote_employee += ",";
                    strNote_employeeid += ",";
                }
                i++;
            }
        }

        


     

        dyInfo.put("type", GetActionType());
        dyInfo.put("left",                               getLeft());
        dyInfo.put("top",                               getTop());
        dyInfo.put("width",                              getWidth());
        dyInfo.put("height",                             getHeight() );
        dyInfo.put("inref",                              dyInRef);
        dyInfo.put("title",                              getTitle());
        dyInfo.put("needsign", this.getNeedsign()?"1":"0");
        dyInfo.put("id",                                 getId() );
        dyInfo.put("outref",                             getRefOutShape() == null ? "" : getRefOutShape().getId()); 
        dyInfo.put("note_employee",                      strNote_employee);
        dyInfo.put("note_employeeid",                    strNote_employeeid);
        
        dyInfo.put("note_TableField",                    getNote_TableField()); 
        dyInfo.put("note_CreaterEmployee",               isNote_CreaterEmployee() ? "true" : "false"); 
    }

	public ActionBase getRefOutShape() {
		return RefOutShape;
	}

	public void setRefOutShape(ActionBase refOutShape) {
		RefOutShape = refOutShape;
	}

	public Set<Employee> getNote_employee() {
		return note_employee;
	}

	public void setNote_employee(Set<Employee> note_employee) {
		this.note_employee = note_employee;
	}

	public boolean isNote_CreaterEmployee() {
		return note_CreaterEmployee;
	}

	public void setNote_CreaterEmployee(boolean note_CreaterEmployee) {
		this.note_CreaterEmployee = note_CreaterEmployee;
	}

	public String getNote_TableField() {
		return note_TableField;
	}

	public void setNote_TableField(String note_TableField) {
		this.note_TableField = note_TableField;
	}

}
