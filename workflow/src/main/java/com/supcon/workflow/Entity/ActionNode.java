package com.supcon.workflow.Entity;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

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
import com.supcon.TableObj.WFSignLog;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.ErrorCode;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeePendingSet;
import com.supcon.organizeEntity.EmployeeResultItem;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PendingTableItem;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeWeb.dao.PendingTableItemDao;

@Entity
@Table
public class ActionNode extends ActionBase {
	public enum ACTIONTYPE {
		init(0), // 制单
		apply(1); // 审批

		public final int value;

		ACTIONTYPE(int value) {
			this.value = value;
		}

		public int getValue() {
			return value;
		}

	}

	public enum NOTETYPE {
		NONE, // 无
		EMAIL // 邮件
	}

	public enum DEALTYPE {

		ASSIGNER(0), // 指定人
		INITEMPLOYEE(1), // 制单人
		TABLEFIELD(2), // 表单字段
		NOEMPLOYEE(3), // 无处理人
		DEPPRIMARY(4), // 部门负责人
		UPDEPPRIMARY(5), // 上级部门负责人
		UPUPDEPPRIMARY(6), // 上上级部门负责人
		DYNAMIC(7), // 运行时指定

		ASSIGNDEPOWNER(8), 
		ASSIGNDQUARTERS(9),
		INNERHANDLER(10);//培训项目内部指定批阅人--若未指定则 指定人 

		public final int value;

		DEALTYPE(int value) {
			this.value = value;
		}

		public int getValue() {
			return value;
		}
	}

	public ActionNode() {
		setRefInShapeSet(new HashSet<ActionLine>());
		setNote_employee(new HashSet<Employee>());

		setRefOutShape(null);
		setCaneditfieldid("[]");
		setNote_CreaterEmployee(true);
		setDealtype(DEALTYPE.DYNAMIC);
		setActionType(ACTIONTYPE.init);
	}

	static public String ERROR_NOAPPLY = "ERROR_NOAPPLY";

	@Column
	private ACTIONTYPE actionType;
	@Column
	private double dealmaxtime;// 最大处理时限
	@Column
	private DEALTYPE dealtype; // 活动办理人类型
	@Column(name = "paramIDex")
	@Lob
	private String paramID;// 参数ID
	@Column(name = "paramValuex")
	@Lob
	private String paramValue;// 参数描述

	@Column
	private boolean needalldeal;

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "ActionNodeRefActionLine")
	private Set<ActionLine> RefInShapeSet;

	@Column
	private boolean oper_argee; // true为 同意 可见

	@Column
	private boolean oper_disagree; // true为 不同意 可见

	@Column
	private boolean oper_save; // true为 保留意见 可见

	@Column
	private boolean oper_check;// true为 签收 可见

	@Column
	private boolean oper_change; // true为委托可见
	@Column
	private boolean oper_sub;// true为 签收 可见
	@Column
	private boolean oper_delete; // true为委托可见

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "ActionNodeRefEmployee")
	private Set<Employee> note_employee;// 指定知会人员

	@Column
	private boolean note_CreaterEmployee;// 工作流流转到人员处理里是否通知制单人
	@Column
	private String note_TableField; // 知会表单字段

	@Column
	private NOTETYPE notetype;
	@Column(name = "caneditfieldex")
	@Lob
	private String caneditfield;
	@Column(name = "caneditfieldidex")
	@Lob
	private String caneditfieldid;

	@ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY) // 删除时撤销所有的外键关联
	private ActionBase RefOutShape;

	public static TableBasic Create(Session session, BaseDaoNoGenericsImp dao, String TableTypeID) {
		TableBasic oTemp = dao.findById(session, TableTypeID, TableBasic.class);
		TableBasic oRet = oTemp.copy();
		oRet.oUseActionStartID = oTemp.getoActionStartID();
		return oRet;

	}

	public static TableBasic CreateTable(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> Param,
			String strCurUserEmployeeID) throws Exception {
		TableBasic Table = null;

		if (CommonHelper.getParam(Param, "typeid") != null) {
			if (CommonHelper.getParam(Param, "typeid").equals("ffff")) {

				Table = Create(session, dao, CommonHelper.getParam(Param, "TableType"));

				if ((CommonHelper.getParam(Param, "_creater")) == null
						|| (CommonHelper.getParam(Param, "_creater")).isEmpty()) {
					Table.setCreateTableEmployeeID(strCurUserEmployeeID); // 制单人

				} else {
					Table.setCreateTableEmployeeID(CommonHelper.getParam(Param, "_creater")); // 制单人

				}
				Table.setInitTime(CommonHelper.getNew());
				Table.setRemark(CommonHelper.getParam(Param, "remark"));
			} else {
				Table = dao.findById(session, CommonHelper.getParam(Param, "typeid"), TableBasic.class);

				dao.delete(session, dao.findById(session, Table.getCreateTableEmployeeID(), Employee.class)
						.pickAndRemovePendingItem(Table.getId(), dao, session));

				// oSession.Delete(Table.CreateTableEmployee.PickAndRemovePendingItem(Table.ID));
			}

			// Table.custompartdata = Param["data"];
			if (CommonHelper.getParam(Param, "typeid").equals("ffff")) {

				Table.initID(session, dao, Param);
				dao.save(session, Table);
			} else {
				dao.update(session, Table);
			}
			// if (Param["oper"] != TableOperResult.presub)
			{
				Table.init(session, dao, Param);
			}
		}
		return Table;

	}

	public void noteOtherEmployee(Session session, BaseDaoNoGenericsImp dao, ActionNode curNode, TableBasic curTable,
			Map<String, String[]> Param) {
		ActionNode oNode = curNode;

		if (oNode == null) {
			return;
		}

		Map<String, Employee> oEmployeeDic = new HashMap<String, Employee>();

		/*
		 * if (oNode.note_CreaterEmployee) {
		 * oEmployeeDic.put(curTable.getCreateTableEmployeeID(),
		 * dao.findById(session,curTable.getCreateTableEmployeeID(),Employee.class) );
		 * 
		 * 
		 * 
		 * }
		 */

		for (Employee oTemp : oNode.getNote_employee()) {
			if (!oEmployeeDic.containsKey(oTemp.getId())) {
				oEmployeeDic.put(oTemp.getId(), oTemp);
			}
		}

		List<String> oList = new ArrayList<String>();

		for (Employee oTemp : oEmployeeDic.values()) {

			if (oTemp.getnState() == EmployeeState.LEAVE) {
				continue;
			}

			if (oTemp.getPendingSet(dao, session).containsKey(curTable.getId())) {
				continue;
			}

			PendingTableItem oItem = new PendingTableItem();
			oItem.setAchieveTime(CommonHelper.getNew());

			oItem.setTable(curTable);
			oItem.setTableNeedType(TableOperType.NOTIFYTYPE);
			oItem.setPendingEmployee(oTemp);
			oItem.setPendingOperType(curNode.getTitle());
			dao.save(session, oItem);
			oItem.getPendingEmployee().addPendingItem(oItem, dao, session);

		}

	}

	public static void sendToEmployeeForPendingDeal(Session session, BaseDaoNoGenericsImp dao,
			WorkFlowInstance oWFInstance, TableOperType oType, Employee oTemp, Map<String, String[]> Param) {

		{
			EmployeeResultItem temp = new EmployeeResultItem(oTemp, "");
			dao.save(session, temp);
			if (oWFInstance.addDealEmployee(temp))
				;

			{

				if (!oTemp.getPendingSet(dao, session).containsKey(oWFInstance.getCurTable().getId())) {
					PendingTableItem oItem = new PendingTableItem();
					oItem.setAchieveTime(CommonHelper.getNew());
					oItem.setTableNeedType(oType);
					oItem.setTable(oWFInstance.getCurTable());
					oItem.setPendingEmployee(oTemp);
					dao.save(session, oItem);
					oItem.setPendingOperType(oWFInstance.getCurActionNode().getTitle());
					oItem.getPendingEmployee().addPendingItem(oItem, dao, session);

					dao.saveOrUpdate(session, oTemp);

					// 发送邮件通知到待办人员
					if (oItem.getPendingEmployee().getEmail() != null
							&& CommonHelper.isEmail(oItem.getPendingEmployee().getEmail())) {
						List<JSONObject> descArr = new ArrayList<JSONObject>();

						JSONObject jobj = new JSONObject();
						jobj.put("workflowName", LangHelper.getMessage(oItem.getTable().getShowname()));// 待办名称
						jobj.put("tableId", oItem.getTable().getId());// 表单编号

						// jobj.put("pendingEmployee",oItem.getPendingEmployee().getName());//处理人
						String wtyle = "";
						switch (oItem.getTableNeedType().getValue()) {
						case 1: {
							wtyle = "" + LangHelper.getMessage("auto_2612") + "";
							break;
						}
						case 2: {
							wtyle = "" + LangHelper.getMessage("auto_2613") + "";
							break;
						}
						case 3: {
							wtyle = "" + LangHelper.getMessage("auto_2614") + "";
							break;
						}
						case 4: {
							wtyle = "" + LangHelper.getMessage("auto_2615") + "";
							break;
						}
						case 5: {
							wtyle = "" + LangHelper.getMessage("auto_1183") + "";
							break;
						}
						}
						jobj.put("type", wtyle);// 代办类型
						jobj.put("achieveTime",
								oItem.getAchieveTime() != null
										? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(oItem.getAchieveTime())
										: "");

						descArr.add(jobj);

						String htmlContent = CommonHelper.setWorkFlowPendingHtmlContent(descArr);
						Set<String> targetMailAddress = new HashSet<String>();
						targetMailAddress.add(oItem.getPendingEmployee().getEmail());
						try {
							CommonHelper.sendMsg2Email(targetMailAddress, "" + LangHelper.getMessage("auto_2616") + "",
									htmlContent);
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				}
			}
		}

	}

	@Override

	public ActionBase execute(Session session, BaseDaoNoGenericsImp dao, WorkFlowInstance oWFInstance,
			Map<String, String[]> Param, String strCurUserEmployeeID, IMediator mediator) throws Exception {
		// if (Param["otherparam"] == "True")
		// {
		// if(oWFInstance.curTable != null)
		// {
		// oWFInstance.curTable.SetOtherParam(oSession, Param);
		// }
		// }
		HistoryOperItem oHisItem = null;
		oWFInstance.setCurActionNode(this);
		
		if (getActionType() == ACTIONTYPE.init) {
			if (CommonHelper.getParam(Param, "oper").equals(TableOperResult.presub)) {
				TableBasic oTTable = CreateTable(session, dao, Param, strCurUserEmployeeID);

				oHisItem = new HistoryOperItem();
				oHisItem.setDealTime(CommonHelper.getNew());
				oHisItem.setTableNeedType(TableOperType.APPLYTYPE);
				oHisItem.setTable(oTTable);
				oHisItem.operType = getTitle();
				oHisItem.setDealEmployeeID((strCurUserEmployeeID));
				oHisItem.setDealResult(TableOperResult.applyto);
				oTTable.getHisOperItemSet().add(oHisItem);
				oWFInstance.setCurTable(oTTable);
				oTTable.setoWFInstaneID(oWFInstance.getId());
				oTTable.setState(TableState.needSub);
				sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.REINIT, (Employee) dao
						.findById(session, oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class),
						Param);
				return this;
			}
			if (!CommonHelper.getParam(Param, "oper").equals(TableOperResult.sub)) // 重新进入制单活动
			{
				sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.REINIT, (Employee) dao
						.findById(session, oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class),
						Param);
				return this;

			}

			TableBasic oTable = CreateTable(session, dao, Param, strCurUserEmployeeID);

			oHisItem = new HistoryOperItem();
			oHisItem.setDealTime(CommonHelper.getNew());

			oHisItem.setTableNeedType(TableOperType.APPLYTYPE);
			oHisItem.setTable(oTable);
			oHisItem.operType = getTitle();
			oHisItem.setDealEmployeeID(strCurUserEmployeeID);
			oHisItem.setDealResult(TableOperResult.applyto);
			dao.save(session, oHisItem);
			oTable.getHisOperItemSet().add(oHisItem);
			oWFInstance.setCurTable(oTable);
			oTable.setoWFInstaneID(oWFInstance.getId());
			PendingTableItem oPendItem = ((Employee) (dao.findById(session,
					oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class)))
							.pickAndRemovePendingItem(oWFInstance.getCurTable().getId(), dao, session);
			if (oPendItem != null) {
				dao.delete(session, oPendItem);
			}

			oWFInstance.ClearNextEmployeeItem(session, dao);

			if (CommonHelper.getParam(Param, "signUrl") != null) {
				WFSignLog log = new WFSignLog();
				log.setSignEmployeeId(GlobalInfo.getUserInfo());
				log.setSignUrl(CommonHelper.getParam(Param, "signUrl"));
				log.setActionNodeTitle(this.getTitle());
				log.setDealResult(TableOperResult.applyto);
				oTable.getSignlist().add(log);
			}
			session.flush();

		} else if (getActionType() == ACTIONTYPE.apply) {

			if (oWFInstance.getDealEmployeSet().size() == 0) {// 首次进入该活动

				noteOtherEmployee(session, dao, this, oWFInstance.getCurTable(), Param); // 先发送知会任务,后面如果有审批任务,才会替换知会任务

				oWFInstance.InitCount();

				// 放在首位判断
				if (CommonHelper.getParam(Param, "NOEMPLOYEE") != null
						&& CommonHelper.getParam(Param, "NOEMPLOYEE").equals("true")) {// 无需审批的类型
					return getRefOutShape().execute(session, dao, oWFInstance, Param, strCurUserEmployeeID, mediator);
				}

				if (DEALTYPE.TABLEFIELD == getDealtype()) {
					List<String> oFieldList = null;

					oFieldList = CommonHelper.splitToArry(getParamID(), ",");

					List<String> oEmployeeList = oWFInstance.getCurTable().getEmployeeByTableField(session, dao,
							oFieldList);

					boolean bfind = false;
					for (String oTemp : oEmployeeList) {
						Employee employeeTemp = dao.findById(session, oTemp, Employee.class);

						if (employeeTemp.getnState() == EmployeeState.WORK) {

							bfind = true;
							sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.APPLYTYPE,
									employeeTemp, Param);
						}

					}
					if (!bfind) {
						throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
					}

				}

				else if (DEALTYPE.ASSIGNER == getDealtype() || // 指定人
						DEALTYPE.DYNAMIC == getDealtype())// 执行时指定
				{
					List<String> oIDList = null;
					if (DEALTYPE.ASSIGNER == getDealtype()) {
						oIDList = CommonHelper.splitToArry(getParamID(), ",");
					} else if (DEALTYPE.DYNAMIC == getDealtype()) {
						if (CommonHelper.getParam(Param, "nextdeal") == null
								|| CommonHelper.getParam(Param, "nextdeal").equals("")) {
							throw new Exception(ErrorCode.neednext);
						}

						oIDList = CommonHelper.splitToArry(CommonHelper.getParam(Param, "nextdeal"), ",");

					}
					boolean bFindNext = false;

					for (int i = 0; i < oIDList.size(); ++i) {
						Employee oTemp = dao.findById(session, oIDList.get(i), Employee.class);
						if (oTemp.getnState() == EmployeeState.LEAVE) {
							continue;
						}

						bFindNext = true;
						sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.APPLYTYPE, oTemp, Param);

					}

					if (!bFindNext) {
						throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
					}
				} 
				
				else if (DEALTYPE.INITEMPLOYEE == getDealtype()) // 制单人
				{
					if (dao.findById(session, oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class)
							.getnState() == EmployeeState.LEAVE) {
						throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
					}
					sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.APPLYTYPE,
							dao.findById(session, oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class),
							Param);

				}

				else if (	DEALTYPE.DEPPRIMARY == getDealtype() 
						|| DEALTYPE.UPDEPPRIMARY == getDealtype()
						|| DEALTYPE.UPUPDEPPRIMARY == getDealtype() 
						|| DEALTYPE.ASSIGNDEPOWNER == getDealtype()
						|| DEALTYPE.ASSIGNDQUARTERS == getDealtype()
				) {
					List<Employee> oActiveEmployeeList = null;
					if (DEALTYPE.DEPPRIMARY == getDealtype() || DEALTYPE.UPDEPPRIMARY == getDealtype()
							|| DEALTYPE.UPUPDEPPRIMARY == getDealtype()) {

						Department oParentDep = null;//
						if (DEALTYPE.DEPPRIMARY == getDealtype()) {
							oParentDep = ((Employee) dao.findById(session,
									oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class))
											.getDepartment();
						} else if (DEALTYPE.UPDEPPRIMARY == getDealtype()) {
							oParentDep = ((Employee) dao.findById(session,
									oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class))
											.getDepartment();

							if (oParentDep.getParent() == null) {
								throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
							}
							oParentDep = oParentDep.getParent();
						} else if (DEALTYPE.UPUPDEPPRIMARY == getDealtype()) {

							oParentDep = ((Employee) dao.findById(session,
									oWFInstance.getCurTable().getCreateTableEmployeeID(), Employee.class))
											.getDepartment();

							if (oParentDep.getParent() == null) {
								throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
							}
							oParentDep = oParentDep.getParent();

							if (oParentDep.getParent() == null) {
								throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
							}
							oParentDep = oParentDep.getParent();

						}

						oActiveEmployeeList = oParentDep.getPrimaryEmployee(session, dao);

					} else if (DEALTYPE.ASSIGNDQUARTERS == getDealtype()) {
						List<String> oDepIDlist = CommonHelper.splitToArry(this.getParamID(), ",");

						Map<String, Employee> employeeMap = new HashMap<String, Employee>();

						for (String iter : oDepIDlist) {

							for (Employee Titer : dao.findById(session, iter, Quarters.class).getEmployeeMapEx()) {
								if (Titer.getnState().equals(EmployeeState.WORK)) {
									employeeMap.put(Titer.getId(), Titer);
								}
							}
						}
						oActiveEmployeeList = new ArrayList<Employee>(employeeMap.values());

					}

					else if (DEALTYPE.ASSIGNDEPOWNER == getDealtype()) {

						List<String> oDepIDlist = CommonHelper.splitToArry(this.getParamID(), ",");

						Map<String, Employee> employeeMap = new HashMap<String, Employee>();

						for (String iter : oDepIDlist) {
							List<Employee> tempList = dao.findById(session, iter, Department.class)
									.getPrimaryEmployee(session, dao);

							for (Employee Titer : tempList) {
								employeeMap.put(Titer.getId(), Titer);
							}
						}
						oActiveEmployeeList = new ArrayList<Employee>(employeeMap.values());

					}
					

					boolean bFindNext = false;
					for (Employee temp : oActiveEmployeeList) {
						if (temp.getnState() == EmployeeState.WORK) {

							bFindNext = true;

							sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.APPLYTYPE, temp,
									Param);

						}
					}

					if (!bFindNext) {
						throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
					}

				}

				else if (DEALTYPE.INNERHANDLER == getDealtype()) {

						List<String> oEmployeeList = oWFInstance.getCurTable().getEmployeeDirectDeal(session, dao, new JSONObject());

						if(oEmployeeList.size()==0) {
							//子项目中指定为null
							throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
						}
						boolean bfind = false;
						for (String oTemp : oEmployeeList) {
							Employee employeeTemp = dao.findById(session, oTemp, Employee.class);

							if (employeeTemp.getnState() == EmployeeState.WORK) {

								bfind = true;
								sendToEmployeeForPendingDeal(session, dao, oWFInstance, TableOperType.APPLYTYPE, employeeTemp, Param);
							}

						}
						if (!bfind) {
							throw new Exception(LangHelper.getMessage("ERROR_NOAPPLY"));
						}

				}
				else if (DEALTYPE.NOEMPLOYEE == getDealtype()) {

					return getRefOutShape().execute(session, dao, oWFInstance, Param, strCurUserEmployeeID, mediator);
				}

				return this;
			} else {

				// 在审批过程中会修改表内容的重载这个方法

				oWFInstance.getCurTable().init(session, dao, Param);

				Employee oEmployee = (Employee) dao.findById(session, strCurUserEmployeeID, Employee.class);

				if (CommonHelper.getParam(Param, "signUrl") != null) {
					WFSignLog log = new WFSignLog();
					log.setSignEmployeeId(strCurUserEmployeeID);
					log.setSignUrl(CommonHelper.getParam(Param, "signUrl"));
					log.setActionNodeTitle(this.getTitle());
					log.setDealResult(CommonHelper.getParam(Param, "oper"));
					oWFInstance.getCurTable().getSignlist().add(log);
				}

				if (oEmployee != null) {
					EmployeeResultItem oPendingEmployee = oWFInstance.GetByEmployee(oEmployee);
					if (oPendingEmployee != null) {
						if (!isNeedalldeal()) // 非并行，只需一人处理即可
						{
							HistoryOperItem oItem = new HistoryOperItem();
							oItem.setTableNeedType(TableOperType.APPLYTYPE);
							oItem.setDealTime(CommonHelper.getNew());

							oItem.setTable(oWFInstance.getCurTable());
							oItem.operType = getTitle();
							oItem.setDealEmployeeID((strCurUserEmployeeID));
							oItem.setDealResult(CommonHelper.getParam(Param, "oper"));
							oItem.setDealDes(CommonHelper.getParam(Param, "operdesc"));
							dao.save(session, oItem);
							oWFInstance.getCurTable().getHisOperItemSet().add(oItem);
							oPendingEmployee.setResult(CommonHelper.getParam(Param, "oper"));

							oWFInstance.IncrCount(CommonHelper.getParam(Param, "oper"));

							dao.delete(session,
									((Employee) dao.findById(session, oItem.getDealEmployeeID(), Employee.class))
											.pickAndRemovePendingItem(oWFInstance.getCurTable().getId(), dao, session));

							if (getRefOutShape() != null) {
								oWFInstance.ClearNextEmployeeItem(session, dao);
								oWFInstance.getCurTable().setState(TableState.applying);

								return getRefOutShape().execute(session, dao, oWFInstance, Param, strCurUserEmployeeID,
										mediator);
							} else {
								return this;
							}
						} else {

							HistoryOperItem oItem = new HistoryOperItem();
							oItem.setTableNeedType(TableOperType.APPLYTYPE);
							oItem.setDealTime(CommonHelper.getNew());
							oItem.setTable(oWFInstance.getCurTable());
							oItem.operType = getTitle();
							oItem.setDealEmployeeID((strCurUserEmployeeID));
							oItem.setDealResult(CommonHelper.getParam(Param, "oper"));
							oItem.setDealDes(CommonHelper.getParam(Param, "operdesc"));

							dao.save(session, oItem);
							oWFInstance.getCurTable().getHisOperItemSet().add(oItem);

							oPendingEmployee.setResult(CommonHelper.getParam(Param, "oper"));

							oWFInstance.IncrCount(CommonHelper.getParam(Param, "oper"));
							dao.delete(session,
									((Employee) dao.findById(session, oItem.getDealEmployeeID(), Employee.class))
											.pickAndRemovePendingItem(oWFInstance.getCurTable().getId(), dao, session));

							if (oWFInstance.isAllDeal()) {
								if (getRefOutShape() != null) {
									oWFInstance.ClearNextEmployeeItem(session, dao);
									oWFInstance.getCurTable().setState(TableState.applying);

									return getRefOutShape().execute(session, dao, oWFInstance, Param,
											strCurUserEmployeeID, mediator);
								} else {
									return this;
								}
							} else {
								return this;
							}

						}
					}
				}
			}

		}

		if (getRefOutShape() != null) {
			oWFInstance.getCurTable().setState(TableState.applying);

			return getRefOutShape().execute(session, dao, oWFInstance, Param, strCurUserEmployeeID, mediator);
		}
		return this;
	}

	@Override
	public void getNextNode(List<ActionBase> nextlist) {
		if (getRefOutShape() != null) {
			nextlist.add(getRefOutShape());
		}

	}

	@Override
	public void getAllNode(List<ActionBase> AllNodeDic) {
		if (getRefOutShape() != null) {
			if (AddNodeToAllNodeList(AllNodeDic, getRefOutShape())) {
				getRefOutShape().getAllNode(AllNodeDic);
			}
		}

	}

	@Override
	public void getJsonData(JSONObject dyInfo) {

		JSONArray dyInRef = new JSONArray();

		for (ActionLine iter : getRefInShapeSet()) {
			dyInRef.add(iter.getId());

		}

		String strNote_employee = "";
		String strNote_employeeid = "";

		{
			int i = 0;

			for (Employee iter : getNote_employee()) {
				strNote_employee += iter.getName();
				strNote_employeeid += iter.getId();
				i++;
				if (i < getNote_employee().size() - 1) {
					strNote_employee += ",";
					strNote_employeeid += ",";
				}
			}
		}

		dyInfo.put("type", ActionType.Action);
		dyInfo.put("left", getLeft());
		dyInfo.put("top", getTop());
		dyInfo.put("width", getWidth());
		dyInfo.put("height", getHeight());
		dyInfo.put("outref", getRefOutShape() == null ? "" : getRefOutShape().getId());
		dyInfo.put("title", getTitle());
		dyInfo.put("needsign", this.getNeedsign() ? "1" : "0");
		dyInfo.put("id", getId());
		dyInfo.put("dealmaxtime", getDealmaxtime());
		dyInfo.put("needalldeal", isNeedalldeal())/* ? "true" : "false" */;
		dyInfo.put("dealtype", getDealtype() == null ? 0 : getDealtype().value);
		dyInfo.put("paramID", getParamID());
		dyInfo.put("paramValue", getParamValue());
		dyInfo.put("actionType", getActionType() == null ? 0 : getActionType().value);
		dyInfo.put("oper_argee", isOper_argee()) /* ? "true" : "false" */;
		dyInfo.put("oper_disagree", isOper_disagree());
		dyInfo.put("oper_save", isOper_save());
		dyInfo.put("oper_check", isOper_check());
		dyInfo.put("oper_change", isOper_change());
		dyInfo.put("note_employee", strNote_employee);
		dyInfo.put("note_employeeid", strNote_employeeid);

		dyInfo.put("oper_sub", isOper_sub());
		dyInfo.put("oper_delete", isOper_delete());

		dyInfo.put("caneditfield", (getCaneditfield() == null || getCaneditfield().isEmpty()) ? "" : getCaneditfield());
		dyInfo.put("caneditfieldid",
				(getCaneditfieldid() == null || getCaneditfieldid().isEmpty()) ? "[]" : getCaneditfieldid());

		dyInfo.put("note_TableField", getNote_TableField());
		dyInfo.put("note_CreaterEmployee", isNote_CreaterEmployee());

	}

	public boolean addInShape(ActionLine oline) {
		return getRefInShapeSet().add(oline);
	}

	public boolean addOutShape(ActionLine line) {

		if (getRefOutShape() != null) {
			return false;
		}
		setRefOutShape(line);

		return true;
	}

	public boolean isOper_disagree() {
		return oper_disagree;
	}

	public void setOper_disagree(boolean oper_disagree) {
		this.oper_disagree = oper_disagree;
	}

	public String getCaneditfield() {
		return caneditfield;
	}

	public void setCaneditfield(String caneditfield) {
		this.caneditfield = caneditfield;
	}

	public String getCaneditfieldid() {
		return caneditfieldid;
	}

	public void setCaneditfieldid(String caneditfieldid) {
		this.caneditfieldid = caneditfieldid;
	}

	public NOTETYPE getNotetype() {
		return notetype;
	}

	public void setNotetype(NOTETYPE notetype) {
		this.notetype = notetype;
	}

	public String getNote_TableField() {
		return note_TableField;
	}

	public void setNote_TableField(String note_TableField) {
		this.note_TableField = note_TableField;
	}

	public ActionBase getRefOutShape() {
		return RefOutShape;
	}

	public void setRefOutShape(ActionBase refOutShape) {
		RefOutShape = refOutShape;
	}

	public boolean isOper_delete() {
		return oper_delete;
	}

	public void setOper_delete(boolean oper_delete) {
		this.oper_delete = oper_delete;
	}

	public boolean isOper_sub() {
		return oper_sub;
	}

	public void setOper_sub(boolean oper_sub) {
		this.oper_sub = oper_sub;
	}

	public boolean isOper_change() {
		return oper_change;
	}

	public void setOper_change(boolean oper_change) {
		this.oper_change = oper_change;
	}

	public boolean isOper_check() {
		return oper_check;
	}

	public void setOper_check(boolean oper_check) {
		this.oper_check = oper_check;
	}

	public boolean isOper_save() {
		return oper_save;
	}

	public void setOper_save(boolean oper_save) {
		this.oper_save = oper_save;
	}

	public String getParamID() {
		return paramID;
	}

	public void setParamID(String paramID) {
		this.paramID = paramID;
	}

	public String getParamValue() {
		return paramValue;
	}

	public void setParamValue(String paramValue) {
		this.paramValue = paramValue;
	}

	public DEALTYPE getDealtype() {
		return dealtype;
	}

	public void setDealtype(DEALTYPE dealtype) {
		this.dealtype = dealtype;
	}

	public double getDealmaxtime() {
		return dealmaxtime;
	}

	public void setDealmaxtime(double dealmaxtime) {
		this.dealmaxtime = dealmaxtime;
	}

	public ACTIONTYPE getActionType() {
		return actionType;
	}

	public void setActionType(ACTIONTYPE actionType) {
		this.actionType = actionType;
	}

	public boolean isNeedalldeal() {
		return needalldeal;
	}

	public void setNeedalldeal(boolean needalldeal) {
		this.needalldeal = needalldeal;
	}

	public Set<ActionLine> getRefInShapeSet() {
		return RefInShapeSet;
	}

	public void setRefInShapeSet(Set<ActionLine> refInShapeSet) {
		RefInShapeSet = refInShapeSet;
	}

	public boolean isOper_argee() {
		return oper_argee;
	}

	public void setOper_argee(boolean oper_argee) {
		this.oper_argee = oper_argee;
	}

	public boolean isNote_CreaterEmployee() {
		return note_CreaterEmployee;
	}

	public void setNote_CreaterEmployee(boolean note_CreaterEmployee) {
		this.note_CreaterEmployee = note_CreaterEmployee;
	}

	public Set<Employee> getNote_employee() {
		return note_employee;
	}

	public void setNote_employee(Set<Employee> note_employee) {
		this.note_employee = note_employee;
	}
}
