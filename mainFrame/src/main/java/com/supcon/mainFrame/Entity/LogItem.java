package com.supcon.mainFrame.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Employee;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import java.text.ParseException;

@Entity 
@Table
public class LogItem {

	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version; 
	
	public int getVersion() {
		return version;
	}
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		LogItem other = (LogItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	
	public void setVersion(int version) {
		this.version = version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	public LogItem()
	{
		setCreatetime(CommonHelper.getNew()); 
	}
	
	@ManyToOne(fetch = FetchType.LAZY)
	 
    @JoinColumn(name="employee",nullable=true)
	private Employee employee;

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	
	public String getLogDesc() {
		return logDesc;
	}

	public void setLogDesc(String logDesc) {
		this.logDesc = logDesc;
	}
	
	public java.sql.Timestamp getCreatetime() {
		return createtime;
	}

	public void setCreatetime(java.sql.Timestamp createtime) {
		this.createtime = createtime;
	}
	
	/**
	 * 描述
	 */
	@Column
	private String logDesc;
	
	@Column
	private java.sql.Timestamp createtime;
	
	/**
	 * 详情 JSON字符串形式
	 */
	@Lob
	private String jsonDataStr;

	public String getJsonDataStr() {
		return jsonDataStr;
	}

	public void setJsonDataStr(String jsonDataStr) {
		this.jsonDataStr = jsonDataStr;
	}
	
	public String ipAddress;

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	
	
	public String toJSONString() {
		JSONObject logJSON = new JSONObject();
		logJSON.put("id", this.getId());
		logJSON.put("eId",this.getEmployee() != null ? this.getEmployee().getId() : "--");
		logJSON.put("eUserName",this.getEmployee() != null ? this.getEmployee().getUserName() : "--");
		logJSON.put("ename",this.getEmployee() != null ? this.getEmployee().getName() : "--");
		logJSON.put("eCode",this.getEmployee() != null ? this.getEmployee().getCode() : "--");
		logJSON.put("ipAddress",this.getIpAddress());
 		try {
			logJSON.put("createtime", CommonHelper.formatTimestamp(this.getCreatetime(), "") );
		} catch (ParseException e) {
			e.printStackTrace();
		}
		// 兼容旧数据
		// 解析国际化
		String[] str1 = this.getLogDesc().split(",");    // 按照","分隔，["key1:[value1]", "key2:[value2]", "key3:[value3]"]
		String[] key = new String[str1.length];
		String[] value = new String[str1.length];
		for (int i = 0; i < str1.length; i++) {
			String[] str2 = str1[i].split(":");    // 按照":"分隔，["key1", "[value1]"]
			key[i] = str2[0];
			value[i] = str2.length > 1 ? str2[1].substring(1, str2[1].length() - 1) : "";
		}
		String LogDesc = "";
		for (int i = 0; i < str1.length; i++) {
			boolean existNull = false;
			if (value.length == 1 && StringUtils.isBlank(value[0])) {
				existNull = true;
			} else {
				for (String element : value) {
					if (element == null) {
						existNull = true;
						break;
					}
				}
			}
			if (!existNull) {
				LogDesc += LangHelper.getMessage(key[i]) + ":[" + LangHelper.getMessage(value[i]) + "],";
			} else {
				LogDesc += LangHelper.getMessage(key[i]) + ",";
			}
		}
		if (StringUtils.isNotBlank(logDesc)) {
			LogDesc = LogDesc.substring(0, LogDesc.length() - 1);
		}
		logJSON.put("logDesc", LogDesc);
		// 在这里做国际化
		logJSON.put("jsonDataStr", StringUtils.isBlank(this.getJsonDataStr()) ? "" :
				this.getJsonDataStr().replaceAll("z_0693", LangHelper.getMessage("z_0693")).replaceAll("z_0945", LangHelper.getMessage("z_0945"))
						.replaceAll("z_0559", LangHelper.getMessage("z_0559")).replaceAll("z_0946", LangHelper.getMessage("z_0946"))
						.replaceAll("remark", LangHelper.getMessage("remark")).replaceAll("z_0947", LangHelper.getMessage("z_0947"))
						.replaceAll("z_0948", LangHelper.getMessage("z_0948")).replaceAll("auto_676", LangHelper.getMessage("auto_676"))
						.replaceAll("z_0949", LangHelper.getMessage("z_0949")).replaceAll("z_0950", LangHelper.getMessage("z_0950"))
						.replaceAll("2001_16", LangHelper.getMessage("2001_16")).replaceAll("2001_10", LangHelper.getMessage("2001_10"))
						.replaceAll("3000_38", LangHelper.getMessage("3000_38")).replaceAll("z_0560", LangHelper.getMessage("z_0560"))
						.replaceAll("z_0667", LangHelper.getMessage("z_0667")).replaceAll("z_0668", LangHelper.getMessage("z_0668"))
						.replaceAll("z_0669", LangHelper.getMessage("z_0669")).replaceAll("z_0559", LangHelper.getMessage("z_0559"))
						.replaceAll("1000_editEmployeeDlg_userName", LangHelper.getMessage("1000_editEmployeeDlg_userName")).replaceAll("1000_editEmployeeDlg_password", LangHelper.getMessage("1000_editEmployeeDlg_password"))
						.replaceAll("auto_615", LangHelper.getMessage("auto_615")).replaceAll("4000_16", LangHelper.getMessage("4000_16"))
						.replaceAll("z_0775", LangHelper.getMessage("z_0775")).replaceAll("z_0776", LangHelper.getMessage("z_0776"))
						.replaceAll("z_0777", LangHelper.getMessage("z_0777")).replaceAll("z_0778", LangHelper.getMessage("z_0778"))
						.replaceAll("z_0779", LangHelper.getMessage("z_0779")).replaceAll("auto_1465", LangHelper.getMessage("auto_1465"))
						.replaceAll("1000_incumbency", LangHelper.getMessage("1000_incumbency")).replaceAll("1000_dimission", LangHelper.getMessage("1000_dimission"))
						.replaceAll("2001_10", LangHelper.getMessage("2001_10")).replaceAll("auto_1458", LangHelper.getMessage("auto_1458"))
						.replaceAll("auto_1459", LangHelper.getMessage("auto_1459")).replaceAll("3000_58", LangHelper.getMessage("3000_58"))
						.replaceAll("3000_14", LangHelper.getMessage("3000_14")).replaceAll("z_0532", LangHelper.getMessage("z_0532"))
						.replaceAll("4000_43", LangHelper.getMessage("4000_43")).replaceAll("auto_2028", LangHelper.getMessage("auto_2028"))
						.replaceAll("auto_2089", LangHelper.getMessage("auto_2089")).replaceAll("auto_2078", LangHelper.getMessage("auto_2078"))
						.replaceAll("auto_1409", LangHelper.getMessage("auto_1409")).replaceAll("y_0165", LangHelper.getMessage("y_0165"))
						.replaceAll("x_0760", LangHelper.getMessage("x_0760")).replaceAll("x_0158", LangHelper.getMessage("x_0158"))
						.replaceAll("auto_2386", LangHelper.getMessage("auto_2386")).replaceAll("auto_1659", LangHelper.getMessage("auto_1659"))
						.replaceAll("auto_2517", LangHelper.getMessage("auto_2517")).replaceAll("auto_1409", LangHelper.getMessage("auto_1409"))
						.replaceAll("3000_157", LangHelper.getMessage("3000_157")).replaceAll("x_0113", LangHelper.getMessage("x_0113"))
						.replaceAll("x_0125", LangHelper.getMessage("x_0125")).replaceAll("4000_01", LangHelper.getMessage("4000_01"))
						.replaceAll("auto_1667", LangHelper.getMessage("auto_1667")).replaceAll("auto_1808", LangHelper.getMessage("auto_1808"))
						.replaceAll("z_0573", LangHelper.getMessage("z_0573")).replaceAll("z_0577", LangHelper.getMessage("z_0577"))
						.replaceAll("z_0572", LangHelper.getMessage("z_0572")).replaceAll("x_0671", LangHelper.getMessage("x_0671"))
						.replaceAll("x_0758", LangHelper.getMessage("x_0758")).replaceAll("y_0020", LangHelper.getMessage("y_0020"))
						.replaceAll("auto_2467", LangHelper.getMessage("auto_2467")).replaceAll("auto_652", LangHelper.getMessage("auto_652"))
						.replaceAll("0000_starttime", LangHelper.getMessage("0000_starttime")).replaceAll("0000_endtime", LangHelper.getMessage("0000_endtime"))
						.replaceAll("z_0404", LangHelper.getMessage("z_0404")).replaceAll("x_0825", LangHelper.getMessage("x_0825"))
		);
 				
		return logJSON.toJSONString();
	}
	
	
	public JSONObject getJSONFromStr(String param){
		JSONObject  objList = new JSONObject();
		if(StringUtils.isNotEmpty(param)){
			return JSONObject.parseObject(param);	
		}
		
		return objList;
	}
	
}
