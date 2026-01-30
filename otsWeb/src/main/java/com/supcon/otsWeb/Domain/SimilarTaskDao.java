package com.supcon.otsWeb.Domain;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.alibaba.fastjson.JSONArray;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.organizeEntity.Employee;
import org.hibernate.query.Query;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.otsWeb.Entity.OTSObject;
import com.supcon.otsWeb.Entity.OTSTrainTem;
import com.supcon.otsWeb.Entity.SimilarTask;
@Component
public class SimilarTaskDao extends BaseDaoImpl<SimilarTask> {

    @Autowired
    private BaseDaoNoGenericsImp dao;
    public JSONObject getPaginatedData(int page, int rows, String name, String forStudent) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from SimilarTask where name like :name";
        Query<SimilarTask> query = session.createQuery(hql, SimilarTask.class);
        query.setParameter("name", "%" +name + "%");
        // 计算分页参数
//        int firstResult = (page - 1) * rows;  // 计算结果的起始位置

        // 设置分页参数
//        query.setFirstResult(firstResult);
//        query.setMaxResults(rows);

        // 执行查询并获取结果
        Employee employee = null;
        if (forStudent != null && forStudent.length() > 2) {
            employee = dao.findById(session, forStudent, Employee.class);
            System.out.println("查询1"+GlobalInfo.getUserInfo());
        }
        List<SimilarTask> data = query.getResultList();
        List<SimilarTask> newData = new ArrayList<>();
        for (SimilarTask similarTask : data) {
            if (StringUtils.isNotBlank(similarTask.getTemplateId())) {
                OTSTrainTem oTSTrainTem = dao.findById(session, similarTask.getTemplateId(), OTSTrainTem.class);
                if(oTSTrainTem != null){
                    System.out.println("查询名称"+employee);
                    if (forStudent.length() > 2 && !oTSTrainTem.getEmployeeSet().contains(employee)) {
                        System.out.println("用户名"+employee.getUserName());
                        continue;
                    }
                    String otsProjectId = similarTask.getOtsProjectId();
                    String templateName = oTSTrainTem.getName();
                    similarTask.setTemplateName(templateName);
                    if (StringUtils.isNotBlank(otsProjectId)){
                        OTSObject otsObject = dao.findById(session, otsProjectId, OTSObject.class);
                        if (otsObject != null) {
                            similarTask.setOtsProjectName(otsObject.getOtsName());
                            similarTask.setHmiProjectName(otsObject.getHmiName());
                            similarTask.setProjectName(otsObject.getProjectName());
                            if(similarTask.getProjectDesc() == null || similarTask.getProjectDesc().isEmpty()){
                                similarTask.setProjectDesc(otsObject.getProjectDesc());
                            }
                            similarTask.setFactory(otsObject.getFactoryName());
                        }
                    }
                    newData.add(similarTask);
                }
            }
        }
        // 创建 JSON 对象
        JSONObject refObject = new JSONObject();
        refObject.put("total", newData.size());
        List<SimilarTask> pageList = new ArrayList<>();
        for (int i = (page-1) * rows; i < page * rows && i < newData.size(); i++) {
            pageList.add(newData.get(i));
        }

        // 将数据放入 JSON 对象
        refObject.put("data", pageList);

        return refObject;
    }
    public boolean hasData(String name) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from SimilarTask where name like :name";
        Query<SimilarTask> query = session.createQuery(hql, SimilarTask.class);
        query.setParameter("name", name);
        // 执行查询并获取结果
        List<SimilarTask> data = query.getResultList();

        return !data.isEmpty();
    }


}
