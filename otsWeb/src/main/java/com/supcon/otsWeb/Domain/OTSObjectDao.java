package com.supcon.otsWeb.Domain;
import java.util.List;

import org.hibernate.query.Query;
import org.hibernate.Session;  

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.otsWeb.Entity.OTSObject;
@Component
public class OTSObjectDao extends BaseDaoImpl<OTSObject> {

    @Autowired
	private BaseDaoNoGenericsImp dao;
    public JSONObject getPaginatedData(int page, int rows, String projectName) {
        // 获取数据库会话
        Session session = dao.getSession();
        
        // 构造 HQL 查询
        String hql = "from OTSObject where projectName like :projectName";

        Query<OTSObject> query = session.createQuery(hql, OTSObject.class);
        query.setParameter("projectName", "%" +projectName + "%");
        // 计算分页参数
        int firstResult = (page - 1) * rows;  // 计算结果的起始位置
        
        // 设置分页参数
        query.setFirstResult(firstResult);
        query.setMaxResults(rows);
        
        // 执行查询并获取结果
        List<OTSObject> data = query.getResultList();
        
        // 创建 JSON 对象
        JSONObject refObject = new JSONObject();
        // 将数据放入 JSON 对象
        refObject.put("rows", data);
        refObject.put("page", page);

        // 此外，如果需要，也可以添加总记录数
        String countHql = "select count(*) from OTSObject where projectName like :projectName";
        Query<Long> countQuery = session.createQuery(countHql, Long.class);
        countQuery.setParameter("projectName", "%" + projectName + "%");
        long total = countQuery.uniqueResult();
        refObject.put("records", total);

        //总页数
        refObject.put("total", Math.floor(total/rows)+1);
        return refObject;
    }
    //查询指定工程的科目
    public JSONObject getPaginatedData(String projectName) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from OTSObject where projectName = :projectName";

        Query<OTSObject> query = session.createQuery(hql, OTSObject.class);
        query.setParameter("projectName", "%" +projectName + "%");
        // 执行查询并获取结果
        List<OTSObject> data = query.getResultList();
        // 创建 JSON 对象
        JSONObject objRef = new JSONObject();
        objRef.put("rows", data);
        return objRef;
    }

    public boolean hasData(String projectName) {
        // 获取数据库会话
        Session session = dao.getSession();

        // 构造 HQL 查询
        String hql = "from OTSObject where projectName like :projectName";

        Query<OTSObject> query = session.createQuery(hql, OTSObject.class);
        query.setParameter("projectName", projectName);
        // 执行查询并获取结果
        List<OTSObject> data = query.getResultList();
        return !data.isEmpty();
    }

    //修改hasUsed
    public void updateHasUsed(String id, String type){
        Session session = dao.getSession();
//        Transaction tx = session.beginTransaction();
        try {
            String hql = "from OTSObject where id = :id"; // 主键匹配用 =
            Query<OTSObject> query = session.createQuery(hql, OTSObject.class);
            query.setParameter("id", id);
            List<OTSObject> data = query.getResultList();
            if (!data.isEmpty()) {
                OTSObject obj = data.get(0);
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
