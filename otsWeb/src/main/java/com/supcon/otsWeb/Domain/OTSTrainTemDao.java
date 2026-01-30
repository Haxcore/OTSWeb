package com.supcon.otsWeb.Domain;

import java.util.List;

import com.alibaba.fastjson.JSONArray;
import com.supcon.otsWeb.Entity.SimilarTask;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.otsWeb.Entity.OTSObject;
import com.supcon.otsWeb.Entity.OTSTrainTem;
import org.springframework.stereotype.Component;

@Component
public class OTSTrainTemDao extends BaseDaoImpl<OTSTrainTem> {
    @Autowired
    private BaseDaoNoGenericsImp dao;
    public JSONObject getPaginatedData(int page, int rows, String name) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from OTSTrainTem where  name like :name";
        Query<OTSTrainTem> query = session.createQuery(hql, OTSTrainTem.class);
        query.setParameter("name", "%" +name + "%");
        // 计算分页参数
        int firstResult = (page - 1) * rows;  // 计算结果的起始位置

        // 设置分页参数
        query.setFirstResult(firstResult);
        query.setMaxResults(rows);

        // 执行查询并获取结果
        List<OTSTrainTem> data = query.getResultList();
        JSONArray jsonArray = new JSONArray();
        for (OTSTrainTem otsTrainTem : data) {
            if (StringUtils.isNotBlank(otsTrainTem.getOtsProject())) {
                OTSObject otsObject = dao.findById(otsTrainTem.getOtsProject(), OTSObject.class);
                if (otsObject != null) {
                    JSONObject jsonObject = otsTrainTem.getJSONObject();
                    jsonObject.put("otsFileId", otsObject.getFileId());
                    jsonObject.put("projectName", otsObject.getProjectName());
                    jsonObject.put("otsProjectName", otsObject.getOtsName());
                    jsonObject.put("hmiProjectName", otsObject.getHmiName());
                    jsonObject.put("projectDesc", otsObject.getProjectDesc());
                    jsonObject.put("factory", otsObject.getFactoryName());
                    jsonArray.add(jsonObject);
                }
            }
        }

        // 创建 JSON 对象
        JSONObject refObject = new JSONObject();
        // 将数据放入 JSON 对象
        refObject.put("rows", jsonArray);
        refObject.put("page", page);
        // 此外，如果需要，也可以添加总记录数
        String countHql = "select count(*) from OTSTrainTem where name like :name";
        Query<Long> countQuery = session.createQuery(countHql, Long.class);
        countQuery.setParameter("name", "%" + name + "%");
        long total = countQuery.uniqueResult();
        refObject.put("records", total);
        //总页数
        refObject.put("total", Math.floor(total/rows)+1);
        return refObject;
    }
    public boolean hasData(String name) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from OTSTrainTem where name like :name";
        Query<OTSTrainTem> query = session.createQuery(hql, OTSTrainTem.class);
        query.setParameter("name", name);
        // 执行查询并获取结果
        List<OTSTrainTem> data = query.getResultList();

        return !data.isEmpty();
    }
    public void updateHasUsed(String id, String type){
        Session session = dao.getSession();
//        Transaction tx = session.beginTransaction();
        try {
            String hql = "from OTSTrainTem where id = :id"; // 主键匹配用 =
            Query<OTSTrainTem> query = session.createQuery(hql, OTSTrainTem.class);
            query.setParameter("id", id);
            List<OTSTrainTem> data = query.getResultList();
            if (!data.isEmpty()) {
                OTSTrainTem obj = data.get(0);
                if ("add".equals(type)) {
                    obj.setHasUsed(obj.getHasUsed() + 1);
                } else {
                    obj.setHasUsed(obj.getHasUsed() - 1);
                }
                // 如果实体是持久态，无需显式调用 update()
                session.update(obj);
            }
//            tx.commit();
        } catch (Exception e) {
//            tx.rollback();
            throw e;
        }
    }
}
