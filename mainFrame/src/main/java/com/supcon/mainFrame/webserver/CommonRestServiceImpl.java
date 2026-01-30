package com.supcon.mainFrame.webserver;


import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.supcon.organizeEntity.mainDataSync.TPT.RoleFeignResp;
import com.supcon.organizeEntity.mainDataSync.TPT.TPTRole;
import com.supcon.organizeEntity.mainDataSync.TPT.WsTPTEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.mainFrame.server.MediatorServer;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYDepart;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYEntity;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYOrgnize;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYPost;
import com.supcon.organizeEntity.mainDataSync.SH.WsSHDepart;
import com.supcon.organizeEntity.mainDataSync.SH.WsSHEntity;


@Component
public class CommonRestServiceImpl implements CommonRestService {
 
	@Autowired
	private MediatorServer mediatorServer;
	
	public static final Logger log = LogManager.getLogger(CommonRestServiceImpl.class);
	
	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	/**
	 *参数: {“courseid”:”XXX”, “examid”:”XXXX”, “userID”:”XXXX”, “ispass:”1”, “examtime”:”XXXX”, “score”:”90”},
			Courseid:课程id
			Examid:仿真考试id
			userID:用户id,
			Ispass:是否通过考试 : 通过1, 不通过： 0
			Examtime：考试提交时间
	 */
	@Override
	public String subExamScore(String param) {
		
		//获取考试回调的成绩信息
		JSONObject paramS=JSON.parseObject(param);
		JSONObject backObj=new JSONObject();
		backObj.put("msg", mediatorServer.getTrainWebServer().subExamScore(paramS));

		return backObj.toJSONString();
	}

	/**
	 *提交半实物仿真成绩
	 */
	@Override
	public Boolean subSimVirtualScore(String jsonString) {
		// 获取半实物仿真返回的成绩数据默认为double类型
		JSONObject param=JSON.parseObject(jsonString);
		
		return mediatorServer.getTrainWebServer().subSimVirtualScore(param);
	}

	@Override
	public JSONObject getAllUser() {
		//返回所有人员信息
		return mediatorServer.getTrainWebServer().getAllUser();
	}

	@Override
	public JSONObject getAllTask() {
		//返回所有人员信息

		return mediatorServer.getTrainWebServer().getAllTask();
	}

	@Override
	public JSONObject putTaskScore(String param) {	

		JSONObject params=JSON.parseObject(param);

		return mediatorServer.getTrainWebServer().putTaskScore(params);
	}

	@Override
	public JSONObject getAllRecordInfo(String param) {
		
		return mediatorServer.getTrainWebServer().getAllRecordInfo(param);
	}
	@Override
	public JSONObject getIndicatorRecords(String start,String end,String code) {
		
		return mediatorServer.getTrainWebServer().getIndicatorRecords(start,end,code);
	}

	@Override
	public JSONObject putTrainRecord(String param) {
		
		JSONObject respon=new JSONObject();

		try {
			respon = mediatorServer.getTrainWebServer().importTrainRecordsDetails(param);
		} catch (IOException e) {
			
			return OperResult.onlyCreateResult(OperResult.Failed, "import Record error");
		}
		
		return respon;
	}

    @Override
    public JSONObject checkUsers(String param) {
        
        JSONArray ob=new JSONArray();
        JSONObject respon=new JSONObject();
        
        try {
            ob=JSONArray.parseArray(param);
            
            respon=mediatorServer.checkUsers(ob);
            
        } catch (Exception e) {
            
            return respon;
        }
        
        return respon;
    }

    //主数据同步
    @Override
    public JSONObject syncEmployee(String param) {
       //成员同步
       log.info(param);
       JSONObject respon=new JSONObject();
       try {
           if(param!=null) {
        	   WsSHEntity wse=JSON.parseObject(param,WsSHEntity.class);
               respon=mediatorServer.getOrganizeServer().syncMainEmployee(wse);
           }
       } catch (Exception e) {
           
           log.error(e.getMessage());
       }
       return respon;
    }

    @Override
    public JSONObject syncDepartment(String param) {
        
      log.info(param);
      //部门组织同步
      JSONObject respon=new JSONObject();
      try {
          if(param!=null) {
              WsSHDepart wse=JSON.parseObject(param,WsSHDepart.class);
              respon=mediatorServer.getOrganizeServer().syncMainDepartment(wse);
          }
       } catch (Exception e) {
           
           log.error(e.getMessage());
       }
      
      return respon;
    }
    //主数据同步
    /**{
		    "code":200,
		    "message":"接收成功",
		    "data":[
		        {
		            "uuid":"xxxx-xxxx-xxxx",
		            "thirduuid":"xxx-xxxx-xxxx",
		            "status":"S",
		            "msg":"接收成功"
		        },
		        {
		            "uuid":"xxxx-xxxx-dddd",
		            "thirduuid":"xxx-xxxx-xxxx",
		            "status":"E",
		            "msg":"接收失败,XXXXXXXXX"
		        }
		    ]
		}
     *
     */
    @Override
    public JSONObject syncHSGYEmployee(String param) {
		//成员同步
		synLogDesc("syncHSGYEmployee", param);

		JSONObject respon = new JSONObject();
		JSONArray responary = new JSONArray();
		respon.put("code", 200);
		respon.put("message", LangHelper.getMessage("z_0953"));
		try {
			JSONObject data = JSONObject.parseObject(param);

			List<JSONObject> ob = JSONArray.parseArray(data.getString("datajson"), JSONObject.class);

			for (JSONObject obj : ob) {

				WsHSGYEntity hsgyEntity = JSONObject.parseObject(obj.toJSONString(), WsHSGYEntity.class);
				//合盛硅业人员部门存放在hi_psnjob集合中
				JSONArray jobs = obj.getJSONArray("hi_psnjob");
				//查找最后结束时间为空的值则为当前所属部门
				for (int i = 0; i < jobs.size(); i++) {
					JSONObject job = jobs.getJSONObject(i);
					if (job.get("enddate") == null) {
						if (StringUtils.isBlank(job.getString("deptcode"))) {
							hsgyEntity.setDeptcode(job.getString("orgcode"));
						} else {
							hsgyEntity.setDeptcode(job.getString("deptcode"));
						}

						hsgyEntity.setClerkcode(job.getString("clerkcode"));
						hsgyEntity.setPostcode(job.getString("postcode"));
						hsgyEntity.setStatus(true);
						break;
					}
				}
				JSONObject res = mediatorServer.getOrganizeServer().syncMainEmployee(hsgyEntity);
				responary.add(res);
			}
		} catch (Exception e) {

			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954"));
		}

		//同步完毕后同步权限缓存
		mediatorServer.reBuildAllAuthorityCache();
		respon.put("data", responary);
		return respon;
    }

	/**
	 * 增量同步TPT角色组与成员
	 * @param param
	 * @return
	 */
	@Override
	public JSONObject syncTPTGroupAndUser(String param) {
		//成员同步
		synLogDesc("syncTPTGroupAndUser", param);

		JSONObject respon = new JSONObject();
		respon.put("code", 200);
		try {
			JSONObject st=JSONObject.parseObject(param);

			for (String id:st.keySet()) {
				JSONObject content=st.getJSONObject(id);
				//角色组
				TPTRole TPTRole =content.getObject("group", TPTRole.class);
				String name= TPTRole.getName();
				String roleid= TPTRole.getId();
				//成员列表
				JSONArray jsonArray=content.getJSONArray("users");
				//TODO 同步角色组
				try(Session oSession = dao.openSession()){

					Transaction transaction = oSession.beginTransaction();
					String rootID=mediatorServer.getAuthorityServer().getRoot(oSession,null).getId();
					//更新权限组
					mediatorServer.getAuthorityServer().updateRoleGroup(roleid,rootID,roleid,name,oSession);				
					//更新权限组下的人员
					mediatorServer.getOrganizeServer().updateRoleGroupEmployes(roleid,jsonArray,oSession);

					try {
						transaction.commit();
					} catch (Exception ep) {
						transaction.rollback();
						log.info("SyncTPTEntity:"+ep.getMessage());
					}
				}
			}
		} catch (Exception e) {
			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954"));
		}

		return respon;
	}
	/**
	 * 同步TPT角色组
	 * @param param
	 * @return
	 */
	@Override
	public JSONObject syncTPTGroup(String param) {
		//成员同步
		synLogDesc("syncTPTGroup", param);
		JSONObject respon = new JSONObject();
		respon.put("code", 200);
		try {
			JSONObject st=JSONObject.parseObject(param);

			if(!st.containsKey("type")  ||  !st.getString("type").equals("changeToOTSExam")){
				//全量更新权限组和权限组内的人员
				return syncTPTGroupAndUser(param);
			}else{
				//角色组
				TPTRole TPTRole =st.getObject("role", TPTRole.class);
				String name= TPTRole.getName();
				String roleid= TPTRole.getId();
				//TODO 同步角色组
				try(Session oSession = dao.openSession()){
					Transaction transaction = oSession.beginTransaction();
					//查询并初始化root
					String rootID=mediatorServer.getAuthorityServer().getRoot(oSession,null).getId();
					mediatorServer.getAuthorityServer().updateRoleGroup(roleid,rootID,roleid,name,oSession);
					try {
						transaction.commit();
					} catch (Exception ep) {
						transaction.rollback();
						log.info("SyncTPTEntity:"+ep.getMessage());
					}
				}
			}

		} catch (Exception e) {
			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954"));
		}

		return respon;
	}
	/**
	 * 同步TPT成员
	 * @param param
	 * @return
	 */
	@Override
	public JSONObject syncTPTEmployee(String param) {
		//成员同步
		synLogDesc("syncTPTEmployee", param);

		JSONObject respon = new JSONObject();
		respon.put("code", 200);
		try {
			JSONObject request=JSONObject.parseObject(param);

			WsTPTEntity st=request.getObject("user",WsTPTEntity.class);

			Set<TPTRole> roles=request.getJSONArray("roles").
					stream().map(x->JSONObject.parseObject(x.toString(), TPTRole.class)).collect(Collectors.toSet());
			//TODO 添加成员到角色组中
			mediatorServer.getOrganizeServer().syncMainEmployee(st);
			//TODO 校验角色组存在
			for (TPTRole role:roles) {
				mediatorServer.getOrganizeServer().syncMainRole(role);
			}
			mediatorServer.getOrganizeServer().syncMainEmployeeToRoles(st,roles);

			//TODO 增量同步角色组内对象--成员角色组修改或删除时同步开销过大，改为定时更新
			//mediatorServer.getOrganizeServer().syncEmployeeRoles(st,roles);

		} catch (Exception e) {
			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954"));
		}

		return respon;
	}

    @Override
    public JSONObject syncHSGYDepartment(String param) {
        
    	synLogDesc("syncHSGYDepartment",param);
		JSONObject respon = new JSONObject();

		JSONArray responary = new JSONArray();
		respon.put("code", 200);
		respon.put("message", LangHelper.getMessage("z_0953"));

		try {
			JSONObject data=JSONObject.parseObject(param);
			
			List<WsHSGYDepart> ob=JSONArray.parseArray(data.getString("datajson"),WsHSGYDepart.class);
			
			Comparator<WsHSGYDepart> myComparator = Comparator.comparing(WsHSGYDepart::getFatherorgcode, 
			        Comparator.nullsFirst(Comparator.naturalOrder()));
			Collections.sort(ob, myComparator);
			if (param != null) {
				
				for (WsHSGYDepart obj : ob) {
	
					JSONObject res = mediatorServer.getOrganizeServer().syncMainDepartment(obj);
					
					responary.add(res);
				}
			}
		} catch (Exception e) {

			log.error(e.getMessage());
			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954")+e.getMessage());
		}
		respon.put("data", responary);
		return respon;
    }
    @Override
	public JSONObject syncHSGYOrgs(String param) {
    	synLogDesc("syncHSGYOrgs",param);

		JSONObject respon=new JSONObject();
		JSONArray responary=new JSONArray();
		respon.put("code", 200);
		respon.put("message", LangHelper.getMessage("z_0953"));
		try {
			JSONObject data=JSONObject.parseObject(param);
			List<WsHSGYOrgnize> ob=JSONArray.parseArray(data.getString("datajson"),WsHSGYOrgnize.class);

			for (WsHSGYOrgnize obj : ob) {

				JSONObject res=mediatorServer.getOrganizeServer().syncMainDepartment(obj);
				responary.add(res);
			}
		}catch (Exception e){
			respon.put("code", 500);
			respon.put("message", LangHelper.getMessage("z_0954"));
		}

		respon.put("data", responary);
        return respon;
	}

	@Override
	public JSONObject syncHSGYPost(String param) {

		synLogDesc("syncHSGYPost",param);
		JSONObject respon = new JSONObject();
		JSONArray responary = new JSONArray();
		respon.put("code", 200);
		respon.put("message", LangHelper.getMessage("z_0953"));
		try {
			
			JSONObject data=JSONObject.parseObject(param);
			
			List<WsHSGYPost> ob=JSONArray.parseArray(data.getString("datajson"),WsHSGYPost.class);
			
			if (param != null) {
				
				for (WsHSGYPost obj : ob) {
	
					JSONObject res = mediatorServer.getOrganizeServer().syncMainPost(obj);
					
					responary.add(res);
				}
			}
		} catch (Exception e) {

			log.error(e.getMessage());
			respon.put("code", 500);
			respon.put("error", e.getMessage());
		}
		respon.put("data", responary);
		return respon;
	}
	
	
	//记录同步的操作日志
	public void synLogDesc(String type,String msg) {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
		String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
		String text=LangHelper.getMessage("z_0955")+exportExaminationReportTime+",";
		text +=LangHelper.getMessage("z_0956")+type+LangHelper.getMessage("z_0957")+msg+",";
		
		log.info(text);

	}
	
}