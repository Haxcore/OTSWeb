package com.supcon.trainWeb.Entity;

import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.LecturerType_Enum;

@Entity
@Table
public class ApplyVideoTable extends TableBasic {
	public static String tableName = "ApplyVideoTable";

	public TableBasic copyInner() {
		return new ApplyVideoTable();
	}

	public ApplyVideoTable(){
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "resourceItem", nullable = true)
	private ResourceItem resourceItem;
	
	@Lob
	private	String  storageJSON; //存储json数据
	

	public String getStorageJSON() {
		return storageJSON;
	}

	public void setStorageJSON(String storageJSON) {
		this.storageJSON = storageJSON;
	}

	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}

	public ResourceItem getResourceItem() {
		return resourceItem;
	}

	public void setResourceItem(ResourceItem resourceItem) {
		this.resourceItem = resourceItem;
	}

	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();		

		JSONObject temp = new JSONObject();
		temp.put("role", TableFieldRole.role_employee.toString());
		temp.put("ctrlid", "editApplyName");
		temp.put("name", "auto_1518" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		JSONObject param = new JSONObject();
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		temp.put("param", param);
		ret.add(temp);


		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_videoStyle.toString());
		temp.put("ctrlid", "editStyle");
		temp.put("name",  "auto_1667" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_singleinput.toString());
		temp.put("ctrlid", "editCode");
		temp.put("name", "auto_638" );
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433" );
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_singleinput.toString());
		temp.put("ctrlid", "editName");
		temp.put("name",  "4000_42" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "editType");
		temp.put("name",  "0000_root" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_videoFile.toString());
		temp.put("ctrlid", "p_fileupload");
		temp.put("name",  "auto_1668" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "editQuerydesc");
		temp.put("name",  "auto_1669" );
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433" );
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "ApplyVideo_TextBox_Reason");
		temp.put("name",  "4000_44" );
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433" );
		ret.add(temp);



		return ret.toString();
	}
	
	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
	}


	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
		if(storageJSON != null && !storageJSON.isEmpty()){

			try {
				JSONObject object=  JSONArray.parseObject(storageJSON);
				setResourceItem(new ResourceItem());
				dao.save(session, getResourceItem());
				getResourceItem().setTable(this);
				
				if(object.getString("fileUrl")  != null && !object.getString("fileUrl").isEmpty())
				{
					getResourceItem().setFilePath(object.getString("fileUrl"));
					getResourceItem().setFileName(object.getString("fileName"));
					getResourceItem().setPerViewfilePath(object.getString("fileUrl"));
				}
            			
				if(object.getString("styleId") != null && !object.getString("styleId").isEmpty())
				{
					ResourceNode resource = dao.findById(session,object.getString("styleId"), ResourceNode.class);
					getResourceItem().setOwner(resource);
					resource.getResourceItemList().add(getResourceItem());
				}

				getResourceItem().setCode(object.getString("code"));
				if( object.getString("code") == null || object.getString("code").isEmpty())
				{

					RedisStringUtil redisStringUtil = GlobleCodeMsg.getInstance().getRedisStringUtil();
					getResourceItem().UpdateCode(session,dao,redisStringUtil,"9");
				}
				getResourceItem().setName(object.getString("name"));
				getResourceItem().setResourceType(object.getString("type"));

				getResourceItem().setEmployee(getApplyEmployee());//申请人

				getResourceItem().setRemark(object.getString("remark"));

				getResourceItem().setUpdateTime(CommonHelper.getNew());

			} catch (IllegalStateException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();	
			}
		}
	  }

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		setApplyEmployee(null);
		if (CommonHelper.getParam(param, "applyId") != null) {
			setApplyEmployee(dao.findById(session, CommonHelper.getParam(param, "applyId"), Employee.class));
		}

		JSONObject object = JSONObject.parseObject(CommonHelper.getParam(param, "items"));

		
		if(storageJSON != null){
			JSONObject storageObject= JSONObject.parseObject(storageJSON);
			
			if(storageObject.getString("fileUrl") != null  && !storageObject.getString("fileUrl").isEmpty() ){
				if( object.getString("fileUrl") !=null && !object.getString("fileUrl").isEmpty() && !storageObject.getString("fileUrl").equals(object.getString("fileUrl") )){//删除文件路径与传递过来的路径不相同，则删除文件路径对应的文件
					File sourceFile=new File(DistributionBaseMgr.download("").getPath(),storageObject.getString("fileUrl"));
					if(sourceFile.exists()){
						sourceFile.delete();
					}	
				}	
			}
		}
		storageJSON="";
		//storageJSON=JSONObject.toJSONString(object);
		storageJSON= CommonHelper.getParam(param, "items");

	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();

		JSONObject object= JSONObject.parseObject(storageJSON);
		ret.put("items", object);
		ret.put("remark", getRemark());

		getTableCommParam(mediator, dao, ret);
		return ret;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Video_application_Code;
	}

}
