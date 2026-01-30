package com.supcon.organizeWeb.JobTask.Impl;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeCef;
import com.supcon.organizeEntity.ProfessionalQualification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 职业资格证书到期邮件提醒
 * @author lijiaxin
 *
 */
public class ProCefEmailJobTask extends JobTaskBase {
	
	public ProCefEmailJobTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}
	
	// 调度方式，零点调度
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.zeroschedule;
	}

	private final Logger logger = LoggerFactory.getLogger(ProCefEmailJobTask.class);

	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
	
	@Override
	public boolean run() {
		try (Session session = dao.openSession()) {
			// 获取当前时间
			Date currentDate = new Date();
			String date1 = sdf.format(currentDate);
			Map<String, JSONArray> map = new HashMap<>();
			
			List<Employee> employeeList = dao.findByHQL(session, "from Employee as E where E.nState = 0 and E.Email is not null and E.Email != ''", Employee.class);
			for (Employee employee : employeeList) {
				Set<ProfessionalQualification> professionalQualificationSet = employee.getProfessionalQualificationSet();    // 职业资格集合
				if (!professionalQualificationSet.isEmpty()) {
					JSONArray jsonArray = new JSONArray();
					for (ProfessionalQualification professionalQualification : professionalQualificationSet) {
						Date expirationDate = professionalQualification.getExpirationDate();
//						EmployeeCef professionalQualifyCef = professionalQualification.getProfessionalQualifyCef();
						if (expirationDate != null) {
							String date2 = sdf.format(expirationDate);
							if (date2.equals(date1)) {    // 截止日期等于当前日期
								JSONObject jsonObject = new JSONObject();
								jsonObject.put("name", professionalQualification.getNameDicItem() != null ? LangHelper.getMessage(professionalQualification.getNameDicItem().getName()) : "");
								jsonObject.put("category", professionalQualification.getCategoryDicItem() != null ? LangHelper.getMessage(professionalQualification.getCategoryDicItem().getName()) : "");
								jsonObject.put("grade", professionalQualification.getGrade() != null ? professionalQualification.getGrade().getState() : "");
								jsonObject.put("highestLevel", professionalQualification.getHighestLevel() != null ? (professionalQualification.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
								jsonObject.put("certificateName", professionalQualification.getCertificateName() != null ? professionalQualification.getCertificateName() : "");
								jsonObject.put("issuanceDate", professionalQualification.getIssuanceDate() != null ? sdf.format(professionalQualification.getIssuanceDate()) : "");
								jsonObject.put("issuanceUnit", professionalQualification.getIssuanceUnit() != null ? professionalQualification.getIssuanceUnit() : "");
								jsonObject.put("certificateNumber", professionalQualification.getCertificateNumber() != null ? professionalQualification.getCertificateNumber() : "");
								jsonObject.put("expirationDate", sdf.format(expirationDate));
								jsonArray.add(jsonObject);
							}
						}
					}
					if (!jsonArray.isEmpty()) {
						map.put(employee.getEmail(), jsonArray);
					}
				}
			}
			
			// 发邮件，只在到期当天发送一次
			if (!map.isEmpty()) {
				for (String key : map.keySet()) {
					Set<String> address = new HashSet<>();
					address.add(key);
					String htmlContent = CommonHelper.setProCefEmailHtmlContent(map.get(key));
					CommonHelper.sendMsg2Email(address, LangHelper.getMessage("x_0052"), htmlContent);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("邮件发送失败", e.getMessage());
		}
		
		return false;
	}

}
