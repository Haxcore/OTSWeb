package com.supcon.otsWeb.Domain;
import java.util.List;

import org.hibernate.query.Query;
import org.hibernate.Session;  

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.otsWeb.Entity.OTSBack;
@Component
public class OTSBackDao extends BaseDaoImpl<OTSBack>{
    @Autowired
	private BaseDaoNoGenericsImp dao;
    public JSONObject getPaginatedData(int page, int rows) {
        // 获取数据库会话
        Session session = dao.getSession();
        
        // 构造 HQL 查询
        String hql = "from OTSBack";
        Query<OTSBack> query = session.createQuery(hql, OTSBack.class);
        
        // 计算分页参数
        int firstResult = (page - 1) * rows;  // 计算结果的起始位置
        
        // 设置分页参数
        query.setFirstResult(firstResult);
        query.setMaxResults(rows);
        
        // 执行查询并获取结果
        List<OTSBack> data = query.getResultList();
        
        // 创建 JSON 对象
        JSONObject refObject = new JSONObject();
        // 将数据放入 JSON 对象
        refObject.put("data", data);
        
        // 此外，如果需要，也可以添加总记录数
        long total = (long) session.createQuery("select count(*) from OTSBack").uniqueResult();
        refObject.put("total", total);
        
        return refObject;
    }
}
