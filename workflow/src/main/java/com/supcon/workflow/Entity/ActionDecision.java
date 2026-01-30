package com.supcon.workflow.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableState;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import org.hibernate.Session;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Entity
@Table
public class ActionDecision extends ActionBase {

	public ActionDecision() {

		RefInShapeSet = new HashSet<ActionLine>();
	}

	public static String  lastNoAgreeNumber = "@上一步审批不同意人数=0";
	public static String  lastNoAgreeNumber_en = "@LastDisAgree=0";	
    @Override
	public String GetActionType() {
		return ActionType.Decision;
	}

	@OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name = "ActionDecisionRefActionLine")
	public Set<ActionLine> RefInShapeSet;

	@ManyToOne(cascade = CascadeType.DETACH,fetch = FetchType.LAZY) // 删除时撤销所有的外键关联
	@JoinColumn(name = "refTrueShape", nullable = true)

	public ActionBase refTrueShape;

	@ManyToOne(cascade = CascadeType.DETACH,fetch = FetchType.LAZY) // 删除时撤销所有的外键关联
	@JoinColumn(name = "refFalseShape", nullable = true)

	public ActionBase refFalseShape;
	@Column
	private String TrueTitle;
	@Column
	private String FalseTitle;
	@Column
	private String TrueRule;
	@Column
	private boolean falseisnopass; // 假代表驳回

	@Override
	public ActionBase execute(Session session,  BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance, Map<String, String[]> Param,
			String strCurUserEmployeeID,IMediator mediator) throws Exception {

		rulcalc oCalc = new rulcalc();
		oCalc.setoTable(oWFInstance.getCurTable());
		oCalc.setoWFInstance(oWFInstance);
		if (oCalc.calc(getTrueRule(), mediator)) {
			oWFInstance.getCurTable().setState(TableState.applying);
			return refTrueShape.execute(session,dao, oWFInstance, Param, strCurUserEmployeeID, mediator);
		}
		if (isFalseisnopass()) {
			oWFInstance.getCurTable().setState(TableState.NoPass);
		}

		oWFInstance.getCurTable().nopassnotify(isFalseisnopass());
		return refFalseShape.execute(session,dao, oWFInstance, Param, strCurUserEmployeeID, mediator);

	}

	@Override
	public void getNextNode(List<ActionBase> nextlist) {
		if (refTrueShape != null) {
			nextlist.add(refTrueShape);
		}

		if (refFalseShape != null) {
			nextlist.add(refFalseShape);
		}
	}

	@Override
	public void getAllNode(List<ActionBase> AllNodeDic) {
		if (refTrueShape != null) {
			if (AddNodeToAllNodeList(AllNodeDic, refTrueShape)) {
				refTrueShape.getAllNode(AllNodeDic);
			}
		}

		if (refFalseShape != null) {
			if (AddNodeToAllNodeList(AllNodeDic, refFalseShape)) {
				refFalseShape.getAllNode(AllNodeDic);
			}

		}
	}

	@Override
	public void getJsonData(JSONObject dyInfo) {

		JSONArray dyInRef = new JSONArray();
		for (ActionLine iter : RefInShapeSet) {
			dyInRef.add(iter.getId());

		}

		dyInfo.put("type", ActionType.Decision);
		dyInfo.put("left", getLeft());
		dyInfo.put("top", getTop());
		dyInfo.put("width", getWidth());
		dyInfo.put("height", getHeight());
		dyInfo.put("Trueref", refTrueShape == null ? "" : refTrueShape.getId());
		dyInfo.put("Falseref", refFalseShape == null ? "" : refFalseShape.getId());
		dyInfo.put("inref", dyInRef);
		dyInfo.put("refTrueTitle", getInnerLanguage(getTrueTitle()));
		dyInfo.put("refFalseTitle", getInnerLanguage(getFalseTitle()));
		dyInfo.put("title", getTitle());
		dyInfo.put("needsign", this.getNeedsign()?"1":"0");
		
		dyInfo.put("id", getId());
		dyInfo.put("TrueRule", getTrueRule());
		dyInfo.put("falseisnopass", isFalseisnopass());

	}

	public String getTrueTitle() {
		return TrueTitle;
	}

	public void setTrueTitle(String trueTitle) {
		TrueTitle = trueTitle;
	}

	public String getFalseTitle() {
		return FalseTitle;
	}

	public void setFalseTitle(String falseTitle) {
		FalseTitle = falseTitle;
	}

	public String getTrueRule() {
		return TrueRule;
	}

	public void setTrueRule(String trueRule) {
		TrueRule = trueRule;
	}

	public boolean isFalseisnopass() {
		return falseisnopass;
	}

	public void setFalseisnopass(boolean falseisnopass) {
		this.falseisnopass = falseisnopass;
	}

}
