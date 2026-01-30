package com.supcon.workflow.Entity;

import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
 

@Entity
@Table
public class ActionLine extends ActionBase{
	


	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "startrefshape", nullable = true)
	private   ActionBase startrefshape ;
	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "endrefshape", nullable = true)
	private ActionBase endrefshape;
	
	@Column
	private   String rule ;
    public   boolean setStartRef(ActionBase obj)
    {
        setStartrefshape(obj);
        return false;
    }
    @Override
    public   void getNextSpecNode(  List<ActionBase> nextlist )
    {
        getEndrefshape().getNextSpecNode(  nextlist );
    }
    @Override
    public   void getPerSpecNode(  List<ActionBase> nextlist )
    {
        getStartrefshape().getNextSpecNode(  nextlist );
    }
    @Override
    public   void UpdateLeave(int i)
    {

        if (getLevel() == 0)
        {
            setLevel(i * 10);
            getEndrefshape().UpdateLeave(getLevel());
        }
    }

    @Override
    public   String GetActionType()
    {
        return ActionType.Line;
    }
    @Override
    public   ActionBase execute(Session session, BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance, Map<String, String[]> Param, String strCurUserEmployeeID,IMediator mediator) throws Exception
    {
        if (getRule() != null && !(getRule().isEmpty()))
        {
            rulcalc oCalc = new rulcalc();
            oCalc.setoTable(oWFInstance.getCurTable());
            oCalc.setoWFInstance(oWFInstance);
            if (oCalc.calc(getRule(), mediator))
            {
                if (getEndrefshape() != null)
                {
                    return getEndrefshape().execute(session,dao, oWFInstance, Param,strCurUserEmployeeID, mediator);
                }
            }
            else
            {
                return null;
            }
        }
        if (getEndrefshape() != null)
        {
            return getEndrefshape().execute(session,dao, oWFInstance, Param,strCurUserEmployeeID, mediator);
        }

        return this;
    }
    @Override
    public   void getNextNode(  List<ActionBase> nextlist)
    {
        nextlist.add(getEndrefshape());
    }


    @Override
    public  void getAllNode( List<ActionBase> AllNodeDic)
    {
        if (getEndrefshape() != null)
        {
            if (AddNodeToAllNodeList(AllNodeDic, getEndrefshape()))
            {
                getEndrefshape().getAllNode(AllNodeDic);
            }
            
        }
    }
 
    public   boolean setEndRef(ActionBase obj)
    {
        setEndrefshape(obj);
        return false;
    }
    @Override
    public   void getJsonData(JSONObject dyInfo)
    { 
		dyInfo.put("type", GetActionType()); 
		dyInfo.put("startrefid", getStartrefshape().getId());
		dyInfo.put("endrefid",getEndrefshape().getId());
		dyInfo.put("id",getId());
		dyInfo.put("rule",getRule());
		dyInfo.put("title", getTitle() == null ? "" : getTitle()); 
		dyInfo.put("needsign", this.getNeedsign()?"1":"0");
           
    }
	public String getRule() {
		return rule;
	}
	public void setRule(String rule) {
		this.rule = rule;
	}
	public ActionBase getEndrefshape() {
		return endrefshape;
	}
	public void setEndrefshape(ActionBase endrefshape) {
		this.endrefshape = endrefshape;
	}
	public ActionBase getStartrefshape() {
		return startrefshape;
	}
	public void setStartrefshape(ActionBase startrefshape) {
		this.startrefshape = startrefshape;
	}

}
