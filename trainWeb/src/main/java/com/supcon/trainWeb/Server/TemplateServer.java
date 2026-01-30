package com.supcon.trainWeb.Server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;

import freemarker.template.TemplateException;

/**模板服务
 * @author liyiwei1
 *
 */
@Component
public class TemplateServer {
    
    @Autowired
    private CourseServer courseServer;
    @Autowired
    private BaseDaoNoGenericsImp dao;
    /**培训记录模板预览
     * @param request
     * @return
     * @throws IOException
     * @throws TemplateException
     */
    public JSONObject recordTemplate(HttpServletRequest request){
        
        JSONObject data=courseServer.trainRecordsDatas(request,request.getParameter("taskId"));
        
        return data;
    }
    
    /**培训记录总览
     * @param request
     * @return
     */
    public JSONObject recordTemplateView(HttpServletRequest request){
        
        JSONObject respon=new JSONObject();
        
        JSONArray responArray=new JSONArray();
        
        List<String> tids=new ArrayList<String>();

        if(request.getParameter("taskId")!=null&&!request.getParameter("taskId").isEmpty()) {
            
            tids.add(request.getParameter("taskId"));
        }else {
            
            Course course=dao.findById(request.getParameter("id"), Course.class);
            
     		List<CourseTaskBase> tasks=course.getCourseTaskRecordList(null,null);            
            
    		for(CourseTaskBase task : tasks) {
				tids.add(task.getId());
			}
    		
        }
        for (String id : tids) {
            
            JSONObject data=courseServer.trainRecordsDatas(request,id);
            
            responArray.add(data);
        }
        respon.put("res", responArray);
        
        return respon;
    }
}
