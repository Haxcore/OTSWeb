package com.supcon.mainFrame.webserver;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import org.springframework.stereotype.Controller;
import com.alibaba.fastjson.JSONObject;

@Controller
public interface CommonRestService {
	
	/**提交仿真实训成绩
	 * @param param
	 * @return
	 */
	@POST
    @Path("/subExamScore")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	String subExamScore(String param);
	/**获取全部人员信息
	 * @return
	 */
	@POST
    @Path("/getAllUser")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject getAllUser();
	/**获取课程及其半实物仿真任务
	 * @return
	 */
	@POST
    @Path("/getAllTask")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject getAllTask();
	/**提交半实物仿真成绩
	 * @param param
	 * @return
	 */
	@POST
    @Path("/putTaskScore")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject putTaskScore(String param);
    Boolean subSimVirtualScore(String param);
    
	/**获取所有记录
	 * @param param
	 * @return
	 */
	@POST
    @Path("/get/AllRecordInfo")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject getAllRecordInfo(String param);
	
	/**获取教育培训分级记录
	 * @param param
	 * @return
	 */
	@GET
    @Path("/get/IndicatorRecords")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject getIndicatorRecords(@QueryParam("start") String start,@QueryParam("end") String end,@QueryParam("code") String code);
    
	/**提供webservice接口上传员工安全培训总和信息档案--soap消息封装格式，可以用任何协议来发送
	 * @return
	 */
	@POST
    @Path("/putTrainRecord")
	@Consumes(MediaType.APPLICATION_JSON)		   //接收json的数据
    @Produces(MediaType.APPLICATION_JSON)          //返回json格式的数据            
	JSONObject putTrainRecord(String param);
	
    /**工号验证
     * @param param
     * @return
     */
    @POST
    @Path("/checkUsers")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                    
    JSONObject checkUsers(String param);
	/**同步组织架构
	 * @param param
	 * @return
	 */
	@POST
    @Path("/sync/syncEmployee")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                   
    JSONObject syncEmployee(String param);
	
	/**同步部门职位
     * @param param
     * @return
     */
    @POST
    @Path("/sync/syncOrganization")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                    
    JSONObject syncDepartment(String param);
	/**同步组织架构
	 * @param param
	 * @return
	 */
	@POST
    @Path("/sync/syncHSGYEmployee")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                   
    JSONObject syncHSGYEmployee(String param);

	@POST
	@Path("/sync/syncTPTEmployee")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	JSONObject syncTPTEmployee(String param);

	JSONObject syncTPTGroupAndUser(String param);

	@POST
	@Path("/sync/syncTPTGroup")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	JSONObject syncTPTGroup(String param);

	/**同步部门职位
     * @param param
     * @return
     */
    @POST
    @Path("/sync/syncHSGYDepartment")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                    
    JSONObject syncHSGYDepartment(String param);
    
    /**主数据同步组织
     * @param param
     * @return
     */
    @POST
    @Path("/sync/syncHSGYOrgs")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                    
    JSONObject syncHSGYOrgs(String param);
	
    /**主数据岗位
     * @param param
     * @return
     */
    @POST
    @Path("/sync/syncHSGYPost")
    @Consumes(MediaType.APPLICATION_JSON)          
    @Produces(MediaType.APPLICATION_JSON)                    
    JSONObject syncHSGYPost(String param);
    
    /**同步海南人员
	 * @param param
	 * @return
	 */
//	@POST
//    @Path("/sync/syncSinopecEmployee")
//    @Consumes(MediaType.APPLICATION_JSON)          
//    @Produces(MediaType.APPLICATION_JSON)                   
//    JSONObject syncSinopecEmployee(String param);
	
	/**同步海南部门
     * @param param
     * @return
     */
//    @POST
//    @Path("/sync/syncSinopecDepartment")
//    @Consumes(MediaType.APPLICATION_JSON)          
//    @Produces(MediaType.APPLICATION_JSON)                    
//    JSONObject syncSinopecDepartment(String param);
    
}
