package com.supcon.otsWeb.JobTask.impl;
 
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map; 
import javax.servlet.http.HttpServletRequestWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.credentials.utils.StringUtils;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.otsWeb.server.OtsServer;

 /*
 * 每天零点将OTS成绩同步到指定的地址
 * */
public class SynOTSScoreJobTaskZero extends JobTaskBase{

	public SynOTSScoreJobTaskZero(BaseDaoNoGenericsImp dao,OtsServer otsServer) {
		super(dao);
		this.otsServer=otsServer;
	}
	
	public OtsServer otsServer;

	public static final Logger LOGGER = LogManager.getLogger(SynOTSScoreJobTaskZero.class);
	
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}
	
	/**
	 * 
	 * @param oSession
	 * @param needPartData : true只传输上一次更新时间到当前的最新成绩,false表示传输全部OTS成绩
	 */
	public void sysnQueryOTSScore(Session oSession,Boolean needPartData) {
		
		if(StringUtils.isEmpty(GlobalInfo.getDykSynOTSTrainAddress())){
			return;
		}
		
		Map<String, Object> map=new HashMap<>();
		map.put("querycolumn", "['id','start','end','name','code','certNumber','stationNo','project','km','examno','totalScore','score','pecent']");
		map.put("idcolumn", "id");
		map.put("page", "1");
		map.put("rows", Integer.MAX_VALUE);
		map.put("sidx", "start");
		map.put("sord", "desc");
		map.put("authType", "2001_OTSmgr_4");
		map.put("needPartData", needPartData);
		
		Map<String,String> resultMap =new HashMap<String,String>();
		HttpServletRequestWrapper request =new ParameterRequestWrapper(	new CustomRequest(),map);
		otsServer.queryOTSScoreInner(request,resultMap,dao,oSession);
		
		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray =new JSONArray();
		int totalCount=0;
			
		//发送数据
		totalCount=resultMap.get("total") != null ? Integer.valueOf(resultMap.get("total")) : 0;
		oArray= JSONArray.parseArray(resultMap.get("data"));
						
		JSONObject dyAllRet = this.otsServer.getMediator().getAllEmployeeData(oSession);	

		for (int i = 0; i < oArray.size(); ++i) {
			DataRow oRow = oTable.newRow();

			JSONObject oTemp=	oArray.getJSONObject(i);
			if(oTemp.isEmpty()) {
				continue;
			}

			oRow.setValue("id", oTemp.get("id"));
			oRow.setValue("start", new Date(oTemp.getLong("start")).toLocaleString());
			oRow.setValue("end",  new Date(oTemp.getLong("end")).toLocaleString());
			JSONArray oEmployeeIDSAry = JSONArray.parseArray(oTemp.getString("employeeids"));
			String strEmployeeTemp = "";
			String strEmployeeCodeTemp = "";
			String strEmployeeCertNumberTemp = "";
			for (int j = 0; j < oEmployeeIDSAry.size(); ++j) {
				JSONObject dyRet =dyAllRet.getJSONObject(oEmployeeIDSAry.getString(j));
				if (dyRet == null ) {
					continue;
				}
				if (strEmployeeTemp == "") {
					strEmployeeTemp = dyRet.getString("name");
					strEmployeeCodeTemp = dyRet.getString("code");
					strEmployeeCertNumberTemp = dyRet.getString("certNumber");
				} else {
					strEmployeeTemp += "," + dyRet.getString("name");
					strEmployeeCodeTemp += "," + dyRet.getString("code");
					strEmployeeCertNumberTemp  += "," +  dyRet.getString("certNumber");
				}
			}
			oRow.setValue("name", strEmployeeTemp);
			oRow.setValue("code", strEmployeeCodeTemp);
			oRow.setValue("certNumber", strEmployeeCertNumberTemp);
			oRow.setValue("km", oTemp.get("km"));
			oRow.setValue("project", oTemp.get("project"));
			oRow.setValue("totalScore", oTemp.get("totalScore"));
			oRow.setValue("score", oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "");				
			oRow.setValue("stationNo", oTemp.get("stationNo"));
			oRow.setValue("examno",oTemp.get("examno") );
			double scorePacent=0;
			if(oTemp.get("score")!=null&&oTemp.get("totalScore")!=null) {
				if(oTemp.getDouble("totalScore")!=0) {
					scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");
				}
			}
			oRow.setValue("pecent",CommonHelper.roundNoOf(scorePacent*100,2));
			oTable.addRow(oRow);
		}
		JSONObject result= TableHelper.createJsonFromTable(request, oTable, totalCount);
		
		try {

			LOGGER.info("sysnQueryOTSScore at:"+CommonHelper.currentFormatTime(null)+" data:"+result.toString());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		String  address =GlobalInfo.getDykSynOTSTrainAddress();
		if(address != null && !address.isEmpty()) {
			HttpRequestUtil.httpPost(address, result, false);
		}
	}

	@Override
	public boolean run(){

		try (Session oSession = dao.openSession()) {
			sysnQueryOTSScore(oSession,true);
		}catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			LOGGER.error(e.getMessage());
		}
		
		return false;
	}

}
