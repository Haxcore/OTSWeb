package com.supcon.workflow.Entity;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.CheckField;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableOperResult;
import com.supcon.TableObj.TableOperType;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeResultItem;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PendingTableItem;
import com.supcon.organizeWeb.dao.EmployeeResultItemDao;


@Entity 
@Table
public class WorkFlowInstance {
 
	
	public WorkFlowInstance() {
		 
		setDealEmployeSet(new HashSet<EmployeeResultItem>());
	}

	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")

	private String id;
	@Version
	private int version;
	
	@ManyToOne(fetch = FetchType.LAZY)  // 删除时撤销所有的外键关联
	@JoinColumn(name = "curActionNode", nullable = true)
	private ActionBase curActionNode;

	@ManyToOne(fetch = FetchType.LAZY)  // 删除时撤销所有的外键关联
	@JoinColumn(name = "curTable", nullable = true) 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	private TableBasic curTable;
	
	@Column
	private int LastAgreeCount;
	@Column
	private int LastDisAgreeCount;
	@Column
	private int LastSaveCount;
	@Column
	private int LastCheckCount;
	
	@OneToMany(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="WorkFlowInstanceID")
	private Set<EmployeeResultItem> dealEmployeSet;

	public boolean AddDealEmployee(EmployeeResultItem Item) {
		for (EmployeeResultItem iter : getDealEmployeSet()) {
			if (iter.getoEmployee().getnState() == EmployeeState.LEAVE) {
				continue;
			}
			if (iter.getoEmployee().getId().equals(Item.getId())) {
				return false;
			}
		}

		getDealEmployeSet().add(Item);
		return true;
	}

	public   void ClearNextEmployeeItem( Session session, BaseDaoNoGenericsImp dao)
     {

          
           for(EmployeeResultItem temp : getDealEmployeSet())
           {
               if (temp.getResult().equals("")) //未处理,转移为传送
               {

                   if (!temp.getoEmployee().getPendingSet(dao,session).containsKey(getCurTable().getId()))
                   {
                       continue;
                   }
                     PendingTableItem oPendItem =  temp.getoEmployee().getPendingSet(dao,session).get(getCurTable().getId());
                   
                   if(oPendItem != null)
                   {
                	   temp.getoEmployee().getPendingSet(dao,session).remove(getCurTable().getId());
                       oPendItem.setTableNeedType(TableOperType.NOTIFYTYPE);
                	   
                	   dao.delete(session, oPendItem);
                	   dao.saveOrUpdate(session, temp.getoEmployee().getEmployeePendingSet(dao, session));
                   }
                    
               }
           }
           for(EmployeeResultItem temp : getDealEmployeSet())
           {
               dao.delete(session, temp);

           }
           getDealEmployeSet().clear();

     }

 
	
	public String GetValue(String strValue, IMediator mediator) {
		if (strValue.equals(CheckField.LastResult_Agree)||
				strValue.equals(CheckField.LastResult_Agree_code)) {
			return Integer.toString(getLastAgreeCount());
		} else if (strValue.equals(CheckField.LastResult_DisAgree)||
				strValue.equals(CheckField.LastResult_DisAgree_code)) {
			return Integer.toString(getLastDisAgreeCount());
		}  else if (strValue.equals(CheckField.LastResult_DealCount)||
				strValue.equals(CheckField.LastResult_DealCount_code)) {
			return Integer
					.toString(getLastAgreeCount() + getLastDisAgreeCount() + getLastSaveCount() + getLastCheckCount());
		}   else if (strValue.equals(CheckField.InitEmployeeQuartery)||
				strValue.equals(CheckField.InitEmployeeQuartery_code)) {

			JSONObject dy = mediator.getEmployeeByID(this.getCurTable().getCreateTableEmployeeID());

			return dy.getString("quarters");
		} else if (strValue.equals(CheckField.InitEmployeePosition)||
				strValue.equals(CheckField.InitEmployeePosition_code)) {

			JSONObject dy = mediator.getEmployeeByID(this.getCurTable().getCreateTableEmployeeID());

			return dy.getString("position");
		} else if (strValue.equals(CheckField.InitEmployeeDirDep)||
				strValue.equals(CheckField.InitEmployeeDirDep_code)) {

			JSONObject dy = mediator.getEmployeeByID(this.getCurTable().getCreateTableEmployeeID());

			return dy.getString("depart");
		} else if (strValue.equals(CheckField.InitEmployeeDirDepPath)||
				strValue.equals(CheckField.InitEmployeeDirDepPath_code)) {

			JSONObject dy = mediator.getEmployeeByID(this.getCurTable().getCreateTableEmployeeID());

			return dy.getString("departpath");
		}
		return null;
	}

	public void IncrCount(String strResult) {

		if (strResult.equals(TableOperResult.disagree)) {
			IncrDisAgree();
			return;
		} else if (strResult.equals(TableOperResult.agree)) {
			IncrAgree();
			return;
		} else if (strResult.equals(TableOperResult.check)) {
			IncrCheck();
			return;
		} else if (strResult.equals(TableOperResult.save)) {
			IncrSave();
			return;
		}

	}

	public void IncrAgree() {
		setLastAgreeCount(getLastAgreeCount() + 1);
	}

	public void IncrDisAgree() {
		setLastDisAgreeCount(getLastDisAgreeCount() + 1);
	}

	public void IncrSave() {
		setLastSaveCount(getLastSaveCount() + 1);
	}

	public void IncrCheck() {
		setLastCheckCount(getLastCheckCount() + 1);
	}

	public void InitCount() {
		setLastAgreeCount(0);
		setLastDisAgreeCount(0);
		setLastSaveCount(0);
		setLastCheckCount(0);
	}

	public   EmployeeResultItem GetByEmployee(Employee oEmployee)
     {
        

         for  (EmployeeResultItem oTemp : getDealEmployeSet())
         {
             if (oTemp.getoEmployee().getId().equals(oEmployee.getId()))
             {
                 return oTemp;
             }
         }
         return null;
     }

	public   boolean isAllDeal()
     {
     

         for(EmployeeResultItem oTemp : getDealEmployeSet())
         {
             if (oTemp.getResult().equals(""))
             {
                 return false;
             }
         }

         return true;
     }

	public boolean execute(Session session, BaseDaoNoGenericsImp dao,Map<String,String[]> Param, String strCurEmployeeID,
			IMediator mediator) throws Exception {
		if (getCurActionNode() == null) {
			return false;
		}
		ActionBase oNext = null;

		oNext = getCurActionNode().execute(session,dao, this, Param, strCurEmployeeID,mediator);

		if (oNext == null) {
			setCurActionNode(null);
			// 流程已经结束
			return true;
		} else {
			if (oNext != getCurActionNode()) {
				setCurActionNode(oNext);
				return true;
			}
		}

		return false;
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		WorkFlowInstance other = (WorkFlowInstance) obj;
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

	public int getLastAgreeCount() {
		return LastAgreeCount;
	}

	public void setLastAgreeCount(int lastAgreeCount) {
		LastAgreeCount = lastAgreeCount;
	}

	public int getLastDisAgreeCount() {
		return LastDisAgreeCount;
	}

	public void setLastDisAgreeCount(int lastDisAgreeCount) {
		LastDisAgreeCount = lastDisAgreeCount;
	}

	public int getLastSaveCount() {
		return LastSaveCount;
	}

	public void setLastSaveCount(int lastSaveCount) {
		LastSaveCount = lastSaveCount;
	}

	public int getLastCheckCount() {
		return LastCheckCount;
	}

	public void setLastCheckCount(int lastCheckCount) {
		LastCheckCount = lastCheckCount;
	}

 

	public boolean addDealEmployee(EmployeeResultItem employeeResultItem) {
		// TODO Auto-generated method stub
		 for (EmployeeResultItem iter : getDealEmployeSet())
         {
             if (iter.getoEmployee().getnState() == EmployeeState.LEAVE)
             {
                 continue;
             }
             if (iter.getoEmployee().getId() == employeeResultItem.getoEmployee().getId())
             {
                 return false;
             }
         }

         getDealEmployeSet().add(employeeResultItem);
         return true;
	}

	public ActionBase getCurActionNode() {
		return curActionNode;
	}

	public void setCurActionNode(ActionBase curActionNode) {
		this.curActionNode = curActionNode;
	}

	public Set<EmployeeResultItem> getDealEmployeSet() {
		return dealEmployeSet;
	}

	public void setDealEmployeSet(Set<EmployeeResultItem> dealEmployeSet) {
		this.dealEmployeSet = dealEmployeSet;
	}

	public TableBasic getCurTable() {
		return curTable;
	}

	public void setCurTable(TableBasic curTable) {
		this.curTable = curTable;
	}
}
