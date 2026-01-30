package com.supcon.organizeWeb.server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeWeb.dao.EmployeeDao;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TalentTrainCertServer {

    @Autowired
    public BaseDaoNoGenericsImp dao;

    @Autowired
    private EmployeeDao employeeDao;

    @Autowired
    private RedisStringUtil redisStringUtil;

    private final Logger logger = LoggerFactory.getLogger(TalentTrainCertServer.class);

    /**
     * 添加或编辑人才鉴定证书
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addOrEditTrainingCert(HttpServletRequest request) {
        Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());

        try {
            TrainingCert trainingCert = null;
            boolean needUpdate = false;
            if (StringUtils.isNotBlank(request.getParameter("id"))) {
                trainingCert = dao.findById(request.getParameter("id"), TrainingCert.class);
                if (trainingCert != null) {
                    trainingCert.setUpdateBy(employee);
                    trainingCert.setUpdateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss"));
                    needUpdate = true;
                }
            } else {
                trainingCert = new TrainingCert();
                trainingCert.setCreateBy(employee);
                trainingCert.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss"));
                trainingCert.setDelete(false);
                // 编码自动生成
                int count = Integer.parseInt(dao.findCountByHQL("select count(*) from TrainingCert as E where E.class = TrainingCert").toString());
                String strNewCode = "";
                String hql = "";
                while (true) {
                    Map<String, String> map = new HashMap<>();
                    map.put("no", String.valueOf(count));
                    strNewCode = CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.Skill_Training_Cert_Code, map, dao, dao.getSession());
                    hql = "select count(*) from TrainingCert as E where E.class = TrainingCert and E.code = \'" + strNewCode + "\' and E.id != \'" + trainingCert.getId() + "\'";
                    if (Integer.parseInt(dao.findCountByHQL(hql).toString()) == 0) {
                        break;
                    } else {
                        count++;
                    }
                }
                trainingCert.setCode(strNewCode);
            }

            if (StringUtils.isNotBlank(request.getParameter("name"))) {
                trainingCert.setName(request.getParameter("name"));
            }
            if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
                DataDictionaryItem typeDicItem = dao.findById(request.getParameter("typeid"), DataDictionaryItem.class);
                trainingCert.setTypeDicItem(typeDicItem);
                trainingCert.setType(LangHelper.getMessage(typeDicItem.getName()));
            } else {
                trainingCert.setTypeDicItem(null);
                trainingCert.setType("");
            }
            if (StringUtils.isNotBlank(request.getParameter("effectType"))) {
                if (request.getParameter("effectType").equals("0") || request.getParameter("effectType").equals(LangHelper.getMessage("auto_1731"))) {
                    trainingCert.setEffectType("0");
                } else if (request.getParameter("effectType").equals("1") || request.getParameter("effectType").equals(LangHelper.getMessage("z_0782"))) {
                    trainingCert.setEffectType("1");
                }
            } else {
                trainingCert.setEffectType("");
            }
//            trainingCert.setEffectType(request.getParameter("effectType") != null ? request.getParameter("effectType") : "0");
            if (trainingCert.getEffectType().equals("0")) {
                trainingCert.setEffectEndTime(null);
            } else if (StringUtils.isNotBlank(request.getParameter("effectEndTime"))) {
                trainingCert.setEffectEndTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(request.getParameter("effectEndTime")));
            }
            if (StringUtils.isNotBlank(request.getParameter("certOrg"))) {
                trainingCert.setCertOrg(request.getParameter("certOrg"));
            } else {
                // 系统参数——工作单位
                SystemSetting setting = dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
                trainingCert.setCertOrg(setting.getComanyName());
            }
            if (StringUtils.isNotBlank(request.getParameter("profile"))) {
                trainingCert.setProfile(request.getParameter("profile"));
            }

            dao.saveOrUpdate(trainingCert);
        } catch (Exception e) {
            e.printStackTrace();
            return OperResult.CreateResult(OperResult.Failed);
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 人才鉴定证书查询
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryTrainingCert(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);

        List<String> filterList = new ArrayList<>();
        filterList.add("E.class = TrainingCert");
        filterList.add("(E.isDelete is null or E.isDelete = 0)");
        filterList.add("E.talentType is null ");
//        filterList.add("E.typeDicItem is not null ");
        if (StringUtils.isNotBlank(request.getParameter("selectType")) && request.getParameter("selectType").equals("forStudyGroup")) {
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            filterList.add("(E.effectType = '0' or E.effectEndTime >= \'" + dateStr + "\')");
        }
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            filterList.add("E.typeDicItem = \'" + request.getParameter("typeid") + "\'");
        }
        String order = "";
        if (StringUtils.isBlank(request.getParameter("sidx"))) {
            order = " order by E.createTime desc";
        } else {
            if (request.getParameter("sidx").equals("code")) {
                order = " order by E.code " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("name")) {
                order = " order by E.name " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("type")) {
                order = " order by E.type " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("effectType")) {
                order = " order by E.effectType " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("effectEndTime")) {
                order = " order by E.effectEndTime " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("certOrg")) {
                order = " order by E.certOrg " + request.getParameter("sord");
            }else if (request.getParameter("sidx").equals("createtime")) {
                order = " order by E.createTime " + request.getParameter("sord");
            }
        }
        List<TrainingCert> trainingCertList = dao.findByHQL("from TrainingCert as E" + TableHelper.buildfilter(filterList, true) + order, TrainingCert.class);
        int total = trainingCertList.size();

        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            DataRow dataRow = dataTable.newRow();
            TrainingCert trainingCert = trainingCertList.get(i);
            if (trainingCert == null) {
                continue;
            }
            dataRow.setValue("id", trainingCert.getId());
            dataRow.setValue("code", trainingCert.getCode() != null ? trainingCert.getCode() : "");
            dataRow.setValue("name", trainingCert.getName() != null ? trainingCert.getName() : "");
            dataRow.setValue("typeid", trainingCert.getTypeDicItem() != null ? trainingCert.getTypeDicItem().getId() : "");
            dataRow.setValue("type", trainingCert.getTypeDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, trainingCert.getTypeDicItem().getId()) : "");
            dataRow.setValue("effectType", trainingCert.getEffectType().equals("0") ? LangHelper.getMessage("auto_1731") : LangHelper.getMessage("z_0782"));
            dataRow.setValue("effectEndTime", trainingCert.getEffectEndTime() != null ? new SimpleDateFormat("yyyy-MM-dd").format(trainingCert.getEffectEndTime()) : "");
            dataRow.setValue("certOrg", trainingCert.getCertOrg() != null ? trainingCert.getCertOrg() : "");
            dataRow.setValue("profile", trainingCert.getProfile() != null ? trainingCert.getProfile() : "");
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

}
