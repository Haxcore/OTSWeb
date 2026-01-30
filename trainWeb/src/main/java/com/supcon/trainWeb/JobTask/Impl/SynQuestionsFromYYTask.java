package com.supcon.trainWeb.JobTask.Impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.trainWeb.Entity.enumClass.HSGYStatusCode_Enum;
import com.supcon.trainWeb.Server.QuestionServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.servlet.http.HttpServletRequestWrapper;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/*
 * 
 * 每天零点自动调用用友平台的题库接口，同步题库中Web平台
 * */
public class SynQuestionsFromYYTask extends JobTaskBase{

	public SynQuestionsFromYYTask(BaseDaoNoGenericsImp dao,QuestionServer questionServer) {
		super(dao);
		this.questionServer=questionServer;
	}
	
	private QuestionServer questionServer;

	public static final Logger LOGGER = LogManager.getLogger(SynQuestionsFromYYTask.class);
	
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}
	
	@Override
	public boolean run() {
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();

			/*
			 * 同步题库的代码
			 *
			 * */
			Map<String, Object> map = new HashMap<>();
			map.put("label", "");
			map.put("id", "");
			map.put("type", "forresource");
			JSONObject paramObj = new JSONObject();
			int siteId = 3;
			int pageSize = 10000;
			int pageNo = 1;
			String postURL = GlobalInfo.getHsgySynQuestionsAddress();    // "/learn/exam/getAllQuestions.action";
			String secretKey = "QUESTION_IM#D^%SS";
			String md5Hex = "pageNo=" + pageNo + "&pageSize=" + pageSize + "&siteId=" + siteId + "&" + secretKey;
			String sign = DigestUtil.md5Hex(md5Hex);    // 摘要加密
			paramObj.put("siteId", siteId);
			paramObj.put("pageNo", pageNo);
			paramObj.put("pageSize", pageSize);
			paramObj.put("sign", sign);

			boolean isHttp = true;
			if (StringUtils.isNotBlank(postURL) && postURL.startsWith("http")) {
				JSONObject resultObj = new JSONObject();
				if (postURL.startsWith("https")) {
					isHttp = false;
					resultObj = HttpRequestUtil.httpsGet(postURL, paramObj, false, false);
				} else {
					resultObj = HttpRequestUtil.httpGet(postURL, paramObj, false, false);
				}
				if (resultObj.isEmpty()) {
					return false;
				}
				// 分页请求同步，每页10000条
				long totalSize;
				long totalPageNum;    // 总页数
				if (resultObj.getIntValue("code") == 200) {
					totalSize = resultObj.getLongValue("totalSize");
					totalPageNum = totalSize / pageSize + 1;
				} else {
					LOGGER.error("SynQuestionsFromYYTask at:" + CommonHelper.currentFormatTime(null) + "failed, error code is " +
							resultObj.getString("code") + ", error message is " + Objects.requireNonNull(HSGYStatusCode_Enum.getHSGYStatusCode_Enum(resultObj.getString("code"))).getMessage());
					return false;
				}
				for (int i = 1; i <= totalPageNum; i++) {
					// 每次请求重新获取签名信息
					pageNo = i;
					md5Hex = "pageNo=" + pageNo + "&pageSize=" + pageSize + "&siteId=" + siteId + "&" + secretKey;
					sign = DigestUtil.md5Hex(md5Hex);
					paramObj.put("pageNo", pageNo);
					paramObj.put("sign", sign);
					if (!isHttp) {
						resultObj = HttpRequestUtil.httpsGet(postURL, paramObj, false, false);
					} else {
						resultObj = HttpRequestUtil.httpGet(postURL, paramObj, false, false);
					}
					if (resultObj.getIntValue("code") == 200 && resultObj.containsKey("data")) {
						map.put("data", resultObj.get("data").toString());
						map.put("from", "forresource");
						HttpServletRequestWrapper request = new ParameterRequestWrapper(new CustomRequest(), map);
						questionServer.synQuestionBank(request, dao, oSession);
					} else {
						LOGGER.error("SynQuestionsFromYYTask at:" + CommonHelper.currentFormatTime(null) + "failed, error code is " +
								resultObj.getString("code") + ", error message is " + Objects.requireNonNull(HSGYStatusCode_Enum.getHSGYStatusCode_Enum(resultObj.getString("code"))).getMessage());
						return false;
					}
				}

				try {
					transaction.commit();
					LOGGER.info("SynQuestionsFromYYTask at:" + CommonHelper.currentFormatTime(null) + " succeed! ");
				} catch (Exception e) {
					transaction.rollback();
					LOGGER.error("SynQuestionsFromYYTask at:" + CommonHelper.currentFormatTime(null) + " failed, exception is " + e.toString());
				}
			}

		} catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;

	}

}
