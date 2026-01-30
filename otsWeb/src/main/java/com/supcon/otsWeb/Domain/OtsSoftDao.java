package com.supcon.otsWeb.Domain;
import java.util.List;

import org.hibernate.query.Query;
import org.hibernate.Session;  

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.otsWeb.Entity.OTSSoftware;
@Component
public class OtsSoftDao extends BaseDaoImpl<OTSSoftware> {
    @Autowired
	private BaseDaoNoGenericsImp dao;
    public JSONObject getPaginatedData() {
        // 获取数据库会话
        Session session = dao.getSession();
        
        // 构造 HQL 查询
        String hql = "from OTSSoftware";
        Query<OTSSoftware> query = session.createQuery(hql, OTSSoftware.class);
        // 执行查询并获取结果
        List<OTSSoftware> data = query.getResultList();
        JSONObject installitem = new JSONObject();
        for(OTSSoftware item : data){
            if(installitem.get(item.getSoftType()) == null){
                List<Object> list = new JSONArray();
                list.add(item);
                installitem.put(item.getSoftType(), list);
            }else{
                ((JSONArray) installitem.get(item.getSoftType())).add(item);
            }
        }
        // 创建 JSON 对象
        JSONObject refObject = new JSONObject();
        // 将数据放入 JSON 对象
        refObject.put("data", installitem);
        
        return refObject;
    }
}
