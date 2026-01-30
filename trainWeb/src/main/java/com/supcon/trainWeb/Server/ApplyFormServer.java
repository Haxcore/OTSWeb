package com.supcon.trainWeb.Server;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableState;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.ApplyTrainRequestTable;
import com.supcon.trainWeb.Entity.ApplyVideoTable;
import com.supcon.trainWeb.Entity.PersonalSuggestion;
import com.supcon.trainWeb.Entity.ResourceItem;

/**申请表单业务逻辑
 * @author liyiwei
 *
 */
@Component
public class ApplyFormServer {

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	/**培训需求申请生效列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryActiveApplyTrainRequestList(HttpServletRequest request) {
		
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * Integer.parseInt(request.getParameter("rows"));
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		List<PersonalSuggestion> itemList = null;

		List<String> oFitlerList = new ArrayList<String>();

		oFitlerList.add("E.table.state  =" +  String.valueOf( TableState.OK.value ));

		CommTree oRoot = dao.findById("4",CommTree.class);//查询视频库的根节点
		
		List<CommTree> oChildList = new ArrayList<CommTree>();
		oRoot.getAllChildrenList(oChildList);

		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.table.id like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("applyname") != null && !request.getParameter("applyname").toString().isEmpty()) {
			oFitlerList.add("E.emoloyee.name like \'%" + request.getParameter("applyname") + "%\'");
		}
		if (request.getParameter("content") != null && !request.getParameter("content").toString().isEmpty()) {
			oFitlerList.add("E.applyContent like \'%" + request.getParameter("content") + "%\'");
		}
		
		String order = "";
		if (request.getParameter("sidx").toString().equals("id")) {
			order = " order by E.table.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by E.table.initTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("ApplyName")) {
			order = " order by E.emoloyee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("content")) {
			order = " order by E.applyContent " + request.getParameter("sord").toString();
		}
		
		itemList = dao.findByHQL(
				"from PersonalSuggestion as E " + TableHelper.buildfilter(oFitlerList, true) + order, PersonalSuggestion.class,
				nStartIndex, nRowsCount);

		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from PersonalSuggestion  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());
		

		for (PersonalSuggestion iter : itemList) {
			
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id", iter.getTable().getId());
			
			Employee creater=dao.findById(iter.getTable().getCreateTableEmployeeID(),Employee.class);
			
			oRow.setValue("creater", creater.getName());
			
			oRow.setValue("createrId", creater.getId());
			
			oRow.setValue("createTime", iter.getTable().getInitTime().toString());
			
			oRow.setValue("itemId", iter.getId());
			
			ApplyTrainRequestTable vTable =dao.findById(iter.getTable().getId(),ApplyTrainRequestTable.class);
			
			if(vTable.getApplyEmployee()!=null) {
				oRow.setValue("ApplyName",vTable.getApplyEmployee().getName());
				
				oRow.setValue("ApplyId", vTable.getApplyEmployee().getId());
			}
			oRow.setValue("typeId", iter.getType().getId());
			
			oRow.setValue("type", iter.getType().getName());
			
			oRow.setValue("content", iter.getApplyContent());	
			
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
}
