package com.supcon.TableObj;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
import sun.reflect.generics.reflectiveObjects.NotImplementedException;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class TableBasic {

	public void init(Session session,BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

	}


	@OneToMany(fetch = FetchType.LAZY )
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ownertable"  )
	@OrderColumn(name="TableBasicIndex") 
	
	private List<WFSignLog> signlist;
	public   String getStateText()
	{
		if(getState() == TableState.applying)
		{
			return LangHelper.getMessage("applying");
		}
		else if(getState() == TableState.NoPass)
		{
			return LangHelper.getMessage("NoPass");
			 
		}
		else if(getState() == TableState.OK)
		{	return LangHelper.getMessage("OK");
		
			 
		}
		else if(getState() == TableState.delete)
		{
			return LangHelper.getMessage("delete");
			 
		}
		 return "";
	}
	public TableBasic() {
		setId(UUID.randomUUID().toString());
		 
		hisOperItemSet = new ArrayList< HistoryOperItem> ();
		setPreandtimelink("_");
		setTimeformat("yyyyMMdd");
		setDatanumber(4);
		setDatastartindex(0);
		this.setSignlist(new ArrayList<WFSignLog>());

	}

	public String getValue(String strValue) {
		  return "";
	}
	
	 public   boolean IsInPendingList( IMediator mediator, String strTableID)
     {

         return mediator.tableIsInEmployeePendingList(GlobalInfo.getUserInfo(),strTableID)  ;
     }
	 
	  public   boolean pendingItemisReInit( IMediator mediator, String strTableID)
      {
		  return mediator.pendingItemisReInit( strTableID)  ;
		  
		  
        
      }
	  
	  
     public   String getCurActionID(IMediator mediator )
     {
         if (getoWFInstaneID() == null || getoWFInstaneID().isEmpty())
         {
             return getEndActonID();
         }
         return mediator.getWFInstanceCurActionID(getoWFInstaneID());

     }
     
	 
	 public   void getTableCommParam(IMediator mediator,BaseDaoNoGenericsImp dao,  JSONObject  dytableInfo)
     {
          


         boolean bInPendingList = IsInPendingList(mediator,   id);
 
         dytableInfo.put("actionid", getCurActionID(mediator)); 
         JSONObject employeeJson =mediator.getEmployeeByID(this.getCreateTableEmployeeID()); 
         dytableInfo.put("createdep", employeeJson.getString("depart"));
         dytableInfo.put("creater",  employeeJson.getString("name"));
        // dytableInfo.put("inittimie", InitTime.ToString("yyyy-MM-dd HH:mm:ss"));
         dytableInfo.put("inittimie",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(this.getInitTime()));
         dytableInfo.put("state", getState());
        
         dytableInfo.put("wfid",getoWFInstaneID());
         dytableInfo.put("ID",id);
          

         dytableInfo.put("inpendinglist", bInPendingList ? "true" : "false");
         dytableInfo.put("pendingopr",  (bInPendingList && pendingItemisReInit(  mediator, this.getId())) ? "true" : "false"   );

 
     }
	public void setActive(Session session,BaseDaoNoGenericsImp dao) throws Exception {
		setState(TableState.OK);
		doCompile(session, dao);
		setActivetime(CommonHelper.getNew());
		setoActionStartID(null);
	}

	public void UndoCompile(Session session,BaseDaoNoGenericsImp dao) {

	}

	// 表单生效
	public void doCompile(Session session,BaseDaoNoGenericsImp dao) throws Exception {

	}
	@Column(name="remarkex")
	@Lob
	private String remark;
	@Column
	private String EndActonID;

	@Column
	private String prexname; // 前缀
	@Column
	private String preandtimelink;// 前缀与日期的连接符
	@Column
	private String timeformat; // 日期格式
	@Column
	private String timeanddatalink;// 日期与序号的连接符
	@Column
	private int datanumber; // 序号位数
	@Column
	private int datastartindex;// 序号的起始序号
	@Column
	private String showname;
	@Column
	private Timestamp activetime;
	@Column
	private Timestamp systemitem;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn
	private TableBasic ownerTableType;

	@Column
	private String oWFInstaneID;

	public TableBasic copy() {
		TableBasic oTable = copyInner();
		oTable.setOwnerTableType(this);
		oTable.setState(TableState.applying);
		oTable.setPrexname(prexname);

		oTable.setShowname(showname);
		oTable.setSystemitem(systemitem);
		oTable.setPreandtimelink(preandtimelink);
		oTable.setTimeformat(timeformat);
		oTable.setTimeanddatalink(timeanddatalink);
		oTable.setDatanumber(datanumber);
		oTable.setDatastartindex(datastartindex);

		// oTable.oActionStart = oActionStart;
		return oTable;

	}

	public TableBasic copyInner() {
		throw new NotImplementedException();
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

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

	@Column
	private TableState state;

	@Column    
	private Timestamp initTime; // 制单日期

	@Column
	private String oActionStartID;

	@Column

	public String oUseActionStartID; // 当前表单所使用的工作流实例对象

	public void nopassnotify(boolean bnopass) // 审批过程中流程条件为false
	{

	}

	public void initID(Session session,BaseDaoNoGenericsImp dao, Map<String, String[]> Param) throws Exception {

		
		
		if (CommonHelper.getParam(Param, "tableno") != null && !CommonHelper.getParam(Param, "tableno").isEmpty())// 用户自定义表单编码
		{

			Object obj = dao.findCountByHQL(session,"select count(*) from TableBasic as T where T.ID=\'"
					+ CommonHelper.getParam(Param, "tableno") + "\'");

			if ((int) obj > 0) {

				throw new Exception(String.format(LangHelper.getMessage("auto_1647") + "%s" + LangHelper.getMessage("auto_1441"),
						CommonHelper.getParam(Param, "tableno")));
			} else {

				id = CommonHelper.getParam(Param, "tableno");
			}

			return;
		}
		//全局维护的表单数量
		int count=GlobleCodeMsg.getInstance().getMaxApplyTableCount(dao,session);
		
		Date obegin = new Date();

		Calendar c = Calendar.getInstance();

		c.setTime(obegin);

		c.add(Calendar.DAY_OF_MONTH, 1);// 今天+1天

		Date oend = c.getTime();

		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");// 设置日期格式
		System.out.println(df.format(new Date()));// new Date()为获取当前系统时间

		String strCmd = "select count(*) from " + getClass().getSimpleName() + " as L where L.class="
				+ getClass().getSimpleName() + " and L.initTime >=\'" + df.format(obegin) + "\' and L.initTime <=\'"
				+ df.format(oend) + "\'";
		int nStartindex = Integer.parseInt( dao.findCountByHQL(session,strCmd).toString());//日表单数
				
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(count));
		map.put("dno",String.valueOf(nStartindex));
		
		RedisStringUtil redisStringUtil = GlobleCodeMsg.getInstance().getRedisStringUtil();
		
		while (true) {
			
			if(getTableCodeType() != null) {
				id =CommonHelper.getCodeFormat(redisStringUtil, getTableCodeType(),map,dao,session);
			}else {
				id = getPrexname() + getPreandtimelink() + df.format(obegin) + String.valueOf(nStartindex)+count;
			}
			
			if (dao.findById(session,id, TableBasic.class) == null) {
				break;
			} else {
				nStartindex++;
				map.put("dno",String.valueOf(nStartindex));
			}
		}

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

		TableBasic other = (TableBasic) obj;
		return (id.equals(other.getId()));

	}

	@Column
	private String createTableEmployeeID;// 制单人

 

	@OneToMany(fetch = FetchType.LAZY )
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ownertable"  )
	@OrderColumn(name="TableBasicIndex") 
	
	private List<HistoryOperItem> hisOperItemSet;

	public JSONObject getTableFieldForNextEmployeeJsonData() {
		// TODO Auto-generated method stub
		return new JSONObject();
	}

	public List<String> getEmployeeByTableField(Session session,BaseDaoNoGenericsImp dao,  List<String> oFieldList) {
		// TODO Auto-generated method stub
		return new ArrayList<String>();
	}
	public List<String> getEmployeeDirectDeal(Session session,BaseDaoNoGenericsImp dao,JSONObject jsonObject) {
		// TODO Auto-generated method stub
		return new ArrayList<String>();
	}

	 public   List<String> getOtherCheckField()
     {
         return new ArrayList<String>();
     }
	 public    String GetCheckFiledByJsonDataBase()
     {
         List<String> oList = new ArrayList<String>();
//         oList.add(LangHelper.getMessage("z_0018"));//CheckField.InitEmployeeQuartery_code
//         oList.add(LangHelper.getMessage("z_0019"));//CheckField.InitEmployeePosition_code
//         oList.add(LangHelper.getMessage("z_0020"));//CheckField.InitEmployeeDirDep_code
//         oList.add(LangHelper.getMessage("z_0021"));//CheckField.InitEmployeeDirDepPath_code

		 oList.add("z_0018");//CheckField.InitEmployeeQuartery_code
		 oList.add("z_0019");//CheckField.InitEmployeePosition_code
		 oList.add("z_0020");//CheckField.InitEmployeeDirDep_code
		 oList.add("z_0021");//CheckField.InitEmployeeDirDepPath_code
 
         String strJsondata = "";

         for (int i = 0; i < oList.size(); ++i)
         {
             strJsondata += "\"" + oList.get(i) + "\"";
             if (i < oList.size() - 1)
             {
                 strJsondata += ",";
             }
         }
         
        // strJsondata = "";//暂时隐藏

         return String.format("{\"group\":\"%s\", \"data\":%s}", LangHelper.getMessage("auto_1648") , "[" + strJsondata + "]");

     }

	 
	public String getCheckFiledByJsonData() {
		// TODO Auto-generated method stub
		
		 List<String> oList = new ArrayList<String>();
//         oList.add(LangHelper.getMessage("z_0012"));//CheckField.TableState_code
//         oList.add(LangHelper.getMessage("z_0013"));//CheckField.LastResult_Agree_code
//         oList.add(LangHelper.getMessage("z_0014"));//CheckField.LastResult_DisAgree_code
//         //oList.add(CheckField.LastResult_Check);
//         //oList.add(CheckField.LastResult_Save);
//         oList.add(LangHelper.getMessage("z_0017"));//CheckField.LastResult_DealCount_code

		oList.add("z_0012");//CheckField.TableState_code
		oList.add("z_0013");//CheckField.LastResult_Agree_code
		oList.add("z_0014");//CheckField.LastResult_DisAgree_code
		//oList.add(CheckField.LastResult_Check);
		//oList.add(CheckField.LastResult_Save);
		oList.add("z_0017");//CheckField.LastResult_DealCount_code

         List<String> oOther = getOtherCheckField();

         for (String  iter : oOther)
         {

             oList.add(iter);
         }


         String strJsondata = "";

         for (int i = 0; i < oList.size(); ++i)
         {
             strJsondata += "\"" + oList.get(i) + "\"";
             if (i < oList.size() - 1)
             {
                 strJsondata += ",";
             }
         }
         
       
         String strResult = "[" + GetCheckFiledByJsonDataBase() + "," + String.format("{\"group\":\"%s\", \"data\":%s}", LangHelper.getMessage("auto_1649"), "[" + strJsondata + "]")  + "]";

         return strResult;
	}

	public JSONObject getTableDetail( IMediator mediator,BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		// TODO Auto-generated method stub
		return new JSONObject();
	}

	public String getCreateTableEmployeeID() {
		return createTableEmployeeID;
	}

	public void setCreateTableEmployeeID(String createTableEmployeeID) {
		this.createTableEmployeeID = createTableEmployeeID;
	}

	public String getShowname() {
		return showname;
	}

	public void setShowname(String showname) {
		this.showname = showname;
	}

	public String getoWFInstaneID() {
		return oWFInstaneID;
	}

	public void setoWFInstaneID(String oWFInstaneID) {
		this.oWFInstaneID = oWFInstaneID;
	}

	public String GetFilter(IMediator mediator, BaseDaoNoGenericsImp dao, HttpServletRequest Request, String asName) throws ParseException {
		// TODO Auto-generated method stub
		 
	            String strtablefilter_creater = "";
	            String strtableinitstart = "";
	            String strtableinitend = "";

	            String strtabledatestart = "";
	            String strtabledatetend = "";

	            String strTableid = "";
	            if ( Request.getParameter("creater") != null&&!Request.getParameter("creater").isEmpty()  )
	            { 
 	            	//strtablefilter_creater = " and " + asName + ".createTableEmployeeID in (:empIdList) ";
	            	
	            	//解决empIdList参数过长，查询失败的问题
	            	String  empHql="";
	            	List<String> empIdList= mediator.getAllEmployeeIDByName(Request.getParameter("creater"));
	            	for(String eid : empIdList){
	            		if(empHql.isEmpty()) {
	            			empHql+="\'" + eid + "\'";
	            		}else {
	            			empHql+=",\'" + eid + "\'";
	            		}	
	            	}
	  			  
	  				strtablefilter_creater =  " and " + asName + ".createTableEmployeeID in ( "+empHql+") ";
	            	
	            }


	            if ( Request.getParameter("tablefilter_tableinitstart") != null && !Request.getParameter("tablefilter_tableinitstart").isEmpty()  )
	            {
	                 
	            	
	            	strtableinitstart = " and " + asName + ".initTime >= \'" + 	 Request.getParameter("tablefilter_tableinitstart")  +"\'" ;
	                
					  
	            }

	            if (Request.getParameter("tablefilter_tableinitend") != null && !Request.getParameter("tablefilter_tableinitend").isEmpty() )
	            { 
	            	//strtableinitstart = " and " + asName + ".initTime <= \'" + 	 Request.getParameter("tablefilter_tableinitend")  +"\'" ;
	            	
	            	java.util.Date data = CommonHelper.getDate(CommonHelper.PaserToTimestammp(	Request.getParameter("tablefilter_tableinitend"), "yyyy-MM-dd"));
					data.setDate(data.getDate() + 1);
					strtableinitstart =  " and " + asName + ".initTime <\'"+ CommonHelper.formatData(data, "yyyy-MM-dd") + "\'";
		               
	                }



	            if (Request.getParameter("tablefilter_tabledatestart") != null && !Request.getParameter("tablefilter_tabledatestart").isEmpty()  )
	            {

	             //   strtabledatestart = " and " + asName + ".TableDate >= \'" + Request.getParameter("tablefilter_tabledatestart") + "\'";
	            }

	            if (Request.getParameter("tablefilter_tabledateend") != null && !Request.getParameter("tablefilter_tabledateend").isEmpty())
	            {
	             //   strtabledatetend = " and " + asName + ".TableDate <= \'" + Convert.ToDateTime(Request["tablefilter_tabledateend")).AddDays(1).ToString("yyyy-MM-dd") + "\'";
	            } 

 
	            if (Request.getParameter("tablefilter_tableid") != null && !Request.getParameter("tablefilter_tableid").isEmpty())
	            {
	                strTableid = " and  " + asName + ".id like \'%" + Request.getParameter("tablefilter_tableid") + "%\' ";
	            }
	            return GetFilterString(  Request, asName) + strTableid + strtableinitend + strtableinitstart + strtablefilter_creater + strtabledatestart + strtabledatetend;
	         
	}

	private String GetFilterString(HttpServletRequest request, String asName) {
		// TODO Auto-generated method stub
		return "";
	}

	public   String GetOrderCmd(String strTableName,HttpServletRequest Request)
    {
        String strOrder = "";

        if ( 
            Request.getParameter("sidx").equals( "id"))
        {
            strOrder = " order by " + strTableName + ".id ";
        }
        else if (Request.getParameter("sidx").equals( "inittime"))
        {

            strOrder = " order by " + strTableName + ".initTime ";
        }
        else if (Request.getParameter("sidx").equals( "name"))
        {
            strOrder = " order by " + strTableName + ".CreateTableEmployee.Name ";
        }
        else if (Request.getParameter("sidx").equals( "departmentname"))
        {
            strOrder = " order by " + strTableName + ".CreateTableEmployee.ParentDep.Name ";
        }
        else if (Request.getParameter("sidx").equals( "state"))
        {
            strOrder = " order by " + strTableName + ".state ";
        }
        else if (Request.getParameter("sidx").equals( "actionname"))
        {
            strOrder = " order by " + strTableName + ".oWFInstane.curActionNode.title ";
        }
        else if (Request.getParameter("sidx").equals( "creater"))
        {

            strOrder = " order by " + strTableName + ".CreateTableEmployee.Name ";
        }

        if (strOrder == "")
        {
            strOrder = GetOrderCmdOther(strTableName, Request);
        }

        return strOrder;
    }

    public   String GetOrderCmdOther(String strTableName, HttpServletRequest Request)
    {
        

        
        return "";
    }

	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
	}

	 

	public void deletetable(Session session) {
		// TODO Auto-generated method stub
		
		  setEndActonID(oWFInstaneID) ;
          
          setState(TableState.delete);
         
          
          
	}

 

	public TableState getState() {
		return state;
	}

	public void setState(TableState state) {
		this.state = state;
	}

	public Timestamp getInitTime() {
		return initTime;
	}

	public void setInitTime(Timestamp initTime) {
		this.initTime = initTime;
	}

	public List<HistoryOperItem> getHisOperItemSet() {
		return hisOperItemSet;
	}

	public void setHisOperItemSet(List<HistoryOperItem> hisOperItemSet) {
		this.hisOperItemSet = hisOperItemSet;
	}

	public String getTableCanEditFieldJsonData(  ) {
		// TODO Auto-generated method stub
		return "[]";
	}

	public String getoActionStartID() {
		return oActionStartID;
	}

	public void setoActionStartID(String oActionStartID) {
		this.oActionStartID = oActionStartID;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getEndActonID() {
		return EndActonID;
	}

	public void setEndActonID(String endActonID) {
		EndActonID = endActonID;
	}

	public String getPrexname() {
		return prexname;
	}

	public void setPrexname(String prexname) {
		this.prexname = prexname;
	}

	public String getPreandtimelink() {
		return preandtimelink;
	}

	public void setPreandtimelink(String preandtimelink) {
		this.preandtimelink = preandtimelink;
	}

	public String getTimeformat() {
		return timeformat;
	}

	public void setTimeformat(String timeformat) {
		this.timeformat = timeformat;
	}

	public String getTimeanddatalink() {
		return timeanddatalink;
	}

	public void setTimeanddatalink(String timeanddatalink) {
		this.timeanddatalink = timeanddatalink;
	}

	public int getDatanumber() {
		return datanumber;
	}

	public void setDatanumber(int datanumber) {
		this.datanumber = datanumber;
	}

	public int getDatastartindex() {
		return datastartindex;
	}

	public void setDatastartindex(int datastartindex) {
		this.datastartindex = datastartindex;
	}

	public Timestamp getActivetime() {
		return activetime;
	}

	public void setActivetime(Timestamp activetime) {
		this.activetime = activetime;
	}

	public Timestamp getSystemitem() {
		return systemitem;
	}

	public void setSystemitem(Timestamp systemitem) {
		this.systemitem = systemitem;
	}

	public TableBasic getOwnerTableType() {
		return ownerTableType;
	}

	public void setOwnerTableType(TableBasic ownerTableType) {
		this.ownerTableType = ownerTableType;
	}

	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao) {
		
		
	}
	public List<WFSignLog> getSignlist() {
		return signlist;
	}
	public void setSignlist(List<WFSignLog> signlist) {
		this.signlist = signlist;
	}
	
	public SystemCodeType_Enum getTableCodeType() {
		return null;
	}
	
}