package com.supcon.workflow.Entity;

import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

 

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
 

import javax.persistence.CascadeType;
import javax.persistence.Column;
 
 
import javax.persistence.ManyToOne;
 
 

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.HistoryOperItem;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableOperResult;
import com.supcon.TableObj.TableOperType;
import com.supcon.TableObj.TableState;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.ErrorCode;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeResultItem;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PendingTableItem;
 
import com.supcon.organizeWeb.dao.PendingTableItemDao;

@Entity
@Table
public class ActionDelete extends ActionBase{
	 public ActionDelete()
     {
         setRefShapeSet(new HashSet<ActionLine>());
     }
	 @Override
     public  String GetActionType()
     {
         return ActionType.Delete;
     }
     @OneToMany
 	@JoinColumn(name="ActionDeleteRefActionLine")
	private  Set<ActionLine> RefShapeSet ;
     @Override
     public   void getNextNode(  List<ActionBase> nextlist)
     {
        
     }
     
     @Override
     public   ActionBase execute(Session session,BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance, Map<String, String[]> Param, String strCurUserEmployeeID,IMediator mediator)
     {
         
         oWFInstance.getCurTable().deletetable(session);

        
         return null;
     }

     @Override
     public   void getJsonData(JSONObject dyInfo)
     {
        

          JSONArray dyInRef = new JSONArray();
          
          for (ActionLine iter :   getRefShapeSet() )
          {
              dyInRef.add(iter.getId()); 
          }
          
          
       


        
              dyInfo.put("type","delete");
               dyInfo.put("left",               getLeft());
                  dyInfo.put("top",              getTop());
                 dyInfo.put("width",             getWidth());
                 dyInfo.put("height",           getHeight()  ); 
                    dyInfo.put("inref",             dyInRef);
                dyInfo.put("title",               getTitle());
                   dyInfo.put("id",                getId());
              
                   dyInfo.put("needsign", this.getNeedsign()?"1":"0");
                
                
                
                
                
                
            
     }
	public Set<ActionLine> getRefShapeSet() {
		return RefShapeSet;
	}
	public void setRefShapeSet(Set<ActionLine> refShapeSet) {
		RefShapeSet = refShapeSet;
	}
}
