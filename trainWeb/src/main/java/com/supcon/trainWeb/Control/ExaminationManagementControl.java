package com.supcon.trainWeb.Control;


import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Server.ExaminationServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.util.Set;

/**考试管理控制层
 * @author liyiwei
 *2019-12-6
 */
@Api(value="考试控制接口",tags="考试管理接口")
@RestController //RequestBody处于默认活动状态，将方法返回值添加到相应中
@RequestMapping(value = "/trainWeb")
public class ExaminationManagementControl {
	@Autowired
	private ExaminationServer trainWebServer;
	
	//####################################################################### TODO 考试管理

	/**TODO 添加考试
	 * @param exam 考试对象
	 * @param request
	 * @param response
	 * @return 添加成功/添加失败
	 */
	@ApiOperation(value="添加考试")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="typeId",value="分类id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="profile",value="备注",required=false,paramType="query"),
			@ApiImplicitParam(name = "isLevelBank", value = "是否为等级认定考试", required = false, paramType = "query"),
			@ApiImplicitParam(name = "employee_ids", value = "简易考试：添加成员——人员id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "quarters_ids", value = "简易考试：添加成员——部门id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "department_ids", value = "简易考试：添加成员——职位id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "paperJson", value = "简易考试：试卷数据，包括试卷类型、题目等", required = false, paramType = "query"),
			@ApiImplicitParam(name = "fixEmployee", value = "简易考试：邮件通知学员", required = false, paramType = "query"),
			@ApiImplicitParam(name = "fixEmpAdmin", value = "简易考试：邮件通知学员上级负责人", required = false, paramType = "query"),
			@ApiImplicitParam(name = "fixAdmin", value = "简易考试：邮件通知管理员", required = false, paramType = "query"),
			@ApiImplicitParam(name = "isOpen", value = "简易考试：是否开放", required = false, paramType = "query"),
			@ApiImplicitParam(name = "startTime", value = "简易考试：考试开始期限", required = false, paramType = "query"),
			@ApiImplicitParam(name = "deadline", value = "简易考试：考试结束期限", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "answerState", value = "简易考试：答题模式，0——整卷作答，1——逐题作答", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "canCheckBack", value = "简易考试：是否允许回头查看", required = false, paramType = "query"),
			@ApiImplicitParam(name = "examinationTime", value = "简易考试：考试时间", required = false, paramType = "query"),
			@ApiImplicitParam(name = "passmark", value = "简易考试：通过率", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "situation", value = "简易考试：工况", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "fixPemission", value = "简易考试：是否允许补考", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "fixTime", value = "简易考试：补考次数", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "snapPemission", value = "简易考试：是否抓拍", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "snapTime", value = "简易考试：抓拍次数", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "switchPemission", value = "简易考试：是否限制切换", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "switchTime", value = "简易考试：切换次数", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "checkOnlinePemission", value = "简易考试：考生在线验证", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "checkOnlineTime", value = "简易考试：在线验证次数", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "checkPermission", value = "简易考试：是否允许成员查看答案", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "paperRandom", value = "简易考试：试卷乱序", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "forbidOper", value = "简易考试：禁止复制、粘贴、剪切", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "canlookscore", value = "简易考试：成员是否可以查看成绩排行", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "canlookscoreDate", value = "简易考试：成绩发布时间", required = false, paramType = "query"),
//			@ApiImplicitParam(name = "directDeal", value = "简易考试：指定批阅人，[{'id': 'id1', 'name': 'name1'}, {'id': 'id2', 'name': 'name2'}]", required = false, paramType = "query")
	})
	@OperationLog(opModule = "3000_79",operType = "auto_2494",operDesc = "")
	@RequestMapping(value="/ExaminationPageFolder/addExamination", method=RequestMethod.POST)  
	public JSONObject addExamination(HttpServletRequest request ,@ApiParam(value = "fromFile", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return trainWebServer.addExamination(request,fromFile); 
	}

	@ApiOperation(value = "简易考试获取各类型题目数量")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "questionTypeIds", value = "题目类型id集合，['id1', 'id2', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "获取各类型题目数量", value = "/ExaminationPageFolder/getQuestionNumber", method = RequestMethod.POST)
	public JSONObject getQuestionNumber(HttpServletRequest request) throws Exception {
		return trainWebServer.getQuestionNumber(request);
	}

	@ApiOperation(value = "添加考试题目")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "考试id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "questionTypeIds", value = "题目类型id集合，['id1', 'id2', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "添加考试题目", value = "/ExaminationPageFolder/addExamQuestion", method = RequestMethod.POST)
	public JSONObject addExamQuestion(HttpServletRequest request) throws Exception {
		return trainWebServer.addExamQuestion(request);
	}

	@ApiOperation(value = "简易考试固定试卷题目管理")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "id", value = "固定试卷id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "questionType", value = "题型", required = false, paramType = "query",
					defaultValue = "单选题：selectquestionexam，多选题：mulselectquestionexam，判断题：judgequestionexam，填空题：fillquestionexam，问答题：essayquestionexam"),
			@ApiImplicitParam(name = "title", value = "标题", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "简易考试固定试卷题目管理", value = "/ExaminationPageFolder/easyExamQuestion", method = RequestMethod.POST)
	public JSONObject easyExamQuestion(HttpServletRequest request) {
		return trainWebServer.easyExamQuestion(request);
	}

	/**TODO 删除考试
	 * @param request 客户端请求对象
	 * @param examid
	 * @return
	 */
	@ApiIgnore
	@OperationLog(opModule = "3000_79",operType = "deleteExam",operDesc = "")
	@RequestMapping(value="/ExaminationPageFolder/deleteExamination", method=RequestMethod.POST)  
	public JSONObject deleteExamination(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.deleteExamination(request,id); 
	}
	/**TODO 修改考试--基本信息
	 * @param request 客户端请求对象
	 * @param examid
	 * @return
	 */
	@ApiOperation(value="修改考试--基本信息")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="typeId",value="分类id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="profile",value="备注",required=false,paramType="query"),
 	    @ApiImplicitParam(name="fixEmployee",value="邮件通知考试学员",required=true,dataType="boolean",paramType="query"),
 	    @ApiImplicitParam(name="fixEmpAdmin",value="邮件通知学员上级负责人",required=true,dataType="boolean",paramType="query"),
 	    @ApiImplicitParam(name="fixAdmin",value="邮件通知考试管理员",required=true,dataType="boolean",paramType="query"),
			@ApiImplicitParam(name = "employee_ids", value = "简易考试：添加成员——人员id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "quarters_ids", value = "简易考试：添加成员——部门id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "department_ids", value = "简易考试：添加成员——职位id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "startTime", value = "简易考试：考试开始期限", required = false, paramType = "query"),
			@ApiImplicitParam(name = "deadline", value = "简易考试：考试结束期限", required = false, paramType = "query"),
			@ApiImplicitParam(name = "examinationTime", value = "简易考试：考试时间", required = false, paramType = "query"),
			@ApiImplicitParam(name = "passmark", value = "简易考试：通过率", required = false, paramType = "query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/updateExamination", method=RequestMethod.POST)  
	public JSONObject updateExamination(HttpServletRequest request,@ApiParam(value = "examid", required = true)@RequestParam String id,@ApiParam(value = "fromFile", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return 	trainWebServer.updateExamination(request,id,fromFile); 
	}
	/**TODO 查询考试或初始化考试列表
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiOperation(value="查询考试列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','type','number','creator','createtime','profile','state','isClose','operation','paperId','typeId','filePath','fileUrl','verssion']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="createtime",required=true,paramType="query"),
	    @ApiImplicitParam(name="selecttype",value="查询类型，查询考试中心的数据填写forcenter",defaultValue="",required=false,paramType="query"),
	    
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExamination", method=RequestMethod.POST)  
	public JSONObject selectExamination(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectExamination(request); 
	}
	@ApiOperation(value="查询考试列表(用于考试对话框列表)")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','version','from','fromName','creator','createtime','profile','paperId']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationforanalyze", method=RequestMethod.POST)  
	public JSONObject selectExaminationforanalyze(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectExaminationforanalyze(request); 
	}
	@ApiOperation(value="修改详细报告中填空题的得分")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="reportid",value="报告id",required=true,paramType="query"),
	    @ApiImplicitParam(name="answerid",value="答案项id",required=true,paramType="query"),
	    @ApiImplicitParam(name="itemid",value="项id",required=true,paramType="query"),
	    @ApiImplicitParam(name="score",value="得分",required=true,paramType="query"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/updateFillQuestionScore", method=RequestMethod.POST)  
	public JSONObject updateFillQuestionScore(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.updateFillQuestionScore(request); 
	}
	
	@ApiOperation(value="查询考试成绩统计")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="examid",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="questiontitleid",value="知识点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryexamanalye2", method=RequestMethod.POST)  
	public JSONObject queryexamanalye2(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryexamanalye2(request); 
	}

	
	/**TODO 根据id查询考试
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试基本信息查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationById", method=RequestMethod.POST)  
	public JSONObject selectExaminationById(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectExaminationById(request,id); 
	}
	//####################################################################### TODO 考试-人员管理
	
	/**TODO 添加人员
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考生管理-添加人员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="employee_ids",value="人员id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/addEmployeeExaminationMember", method=RequestMethod.POST)  
	public JSONObject addEmployeeExaminationMember(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.addEmployeeExaminationMember(request,id); 
	}
	@ApiOperation(value="考生管理-添加职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="datas",value="职位id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/addquartersMember", method=RequestMethod.POST)  
	public JSONObject addquartersMember(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.addquartersMember(request,id); 
	}
	
	/**TODO 添加部门
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考生管理-添加部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="department_ids",value="部门id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/addDepartmentExaminationMember", method=RequestMethod.POST)  
	public JSONObject addDepartmentExaminationMember(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.addDepartmentExaminationMember(request,id); 
	}
	/**TODO 查询成员
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考生管理-查询成员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','type','addtime','score','state','operation']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="addtime",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationMember", method=RequestMethod.POST)  
	public JSONObject selectExaminationMember(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectExaminationMember(request,id); 
	}
	/**TODO 删除成员
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考生管理-删除成员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="成员id,填写格式:['id1','id2','id3',...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/deleteExaminationMember", method=RequestMethod.POST)  
	public JSONObject deleteExaminationMember(HttpServletRequest request,@ApiParam(value = "考试成员idArray", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.deleteExaminationMember(request,id); 
	}
	/**TODO 获取考试报表
	 * @param request 客户端请求对象
	 * @param id examid
	 * @param memberId 考试成员id
	 * @return
	 */
	@ApiOperation(value="获取学员考试详细报告")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试报表id",required=true,paramType="query"),
	    @ApiImplicitParam(name="memberId",value="成员id",required=false,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/getExaminationReport", method=RequestMethod.POST)  
	public JSONObject getExaminationReport(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id,@ApiParam(value = "成员id", required = false)String memberId)
	{  
		return 	trainWebServer.getExaminationReport(request,id,memberId); 
	}
	//####################################################################### TODO 考试-试卷管理
	/**TODO 试卷查询
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-试卷查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",defaultValue="forexam",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/selectPaperByExaminationId", method=RequestMethod.POST)  
	public JSONObject selectPaperByExaminationId(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectPaperByExaminationId(request,id); 
	}
	/**TODO 试卷删除
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-试卷删除")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/deletePaperByExaminationId", method=RequestMethod.POST)  
	public JSONObject deletePaperByExaminationId(HttpServletRequest request,@ApiParam(value = "paperId", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.deletePaperByExaminationId(request,id); 
	}
	/**TODO 保存试卷生成参数
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-添加或编辑试卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id,添加时填-1",required=true,paramType="query"),
	    @ApiImplicitParam(name="data",value="试卷data",required=true,paramType="query",example="{}"),
	    @ApiImplicitParam(name="type",value="类型",required=true,paramType="query",defaultValue="forexam"),
	    @ApiImplicitParam(name="parentId",value="考试id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/addPaperByExaminationId", method=RequestMethod.POST)  
	public JSONObject addPaperByExaminationId(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.addPaperByExaminationId(request,id); 
	}
	@ApiOperation(value="考试管理-考试设置查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/selectPaperSetting", method=RequestMethod.POST)  
	public JSONObject selectPaperSetting(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectPaperSetting(request,id); 
	}
	/**TODO 查询考试题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationQuestion", method=RequestMethod.POST)  
	public JSONObject selectExaminationQuestion(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id)
	{  
		return 	trainWebServer.selectExaminationQuestion(request,id); 
	}
	/**TODO 查询考试题目按类型
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationQuestionByType", method=RequestMethod.POST)  
	public JSONObject selectExaminationQuestionByType(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id,@ApiParam(value = "题目类型", required = false)@RequestParam String type)
	{  
		return 	trainWebServer.selectExaminationQuestionByType(request,id,type); 
	}
	/**TODO 添加考试题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/addExaminationQuestion", method=RequestMethod.POST)  
	public JSONObject addExaminationQuestion(HttpServletRequest request)
	{  
		return 	trainWebServer.addExaminationQuestion(request); 
	}
	
	 
	
	
	/**TODO 删除考试题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/deleteExaminationQuestion", method=RequestMethod.POST)  
	public JSONObject deleteExaminationQuestion(HttpServletRequest request)
	{  
		return 	trainWebServer.deleteExaminationQuestion(request); 
	}
	/**TODO 查询题目数量格式化输出
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-查询题目数量")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forexam",paramType="query"),
	    @ApiImplicitParam(name="ptype",value="类型,0随机考试,1固定考试",required=true,allowableValues="0,1",paramType="query"),
	    @ApiImplicitParam(name="difficult",value="难度",defaultValue="3",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationQuestionNumberJsonData", method=RequestMethod.POST)  
	public JSONObject selectExaminationQuestionNumberJsonData(HttpServletRequest request,@ApiParam(value = "id", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectExaminationQuestionNumberJsonData(request,id); 
	}
	/**TODO 添加试卷题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/addExaminationPaperQuestion", method=RequestMethod.POST)  
	public JSONObject addExaminationPaperQuestion(HttpServletRequest request,@ApiParam(value = "paperId", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.addExaminationPaperQuestion(request,id); 
	}
	/**TODO 删除试卷题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/deleteExaminationPaperQuestion", method=RequestMethod.POST)  
	public JSONObject deleteExaminationPaperQuestion(HttpServletRequest request,@ApiParam(value = "qId", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.deleteExaminationPaperQuestion(request,id); 
	}
	/**TODO 查询指定试卷题目
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-试卷制作题目列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','code','remark','title','type','difficult','score','tag','topic','qtype']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="type",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentType",value="类型",required=true,defaultValue="forexam",paramType="query"),
	    @ApiImplicitParam(name="type",value="题目类型",required=true,defaultValue="q0",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationPaperQuestion", method=RequestMethod.POST)  
	public JSONObject selectExaminationPaperQuestion(HttpServletRequest request,@ApiParam(value = "paperId", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectExaminationPaperQuestion(request,id); 
	}
	/**TODO 发布停止考试
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="考试管理-发布停止考试")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/publishOrStopExamination", method=RequestMethod.POST)  
	public JSONObject publishOrStopExamination(HttpServletRequest request,@RequestParam String id)
	{  
		return 	trainWebServer.publishOrStopExamination(request,id); 
	}
	/**TODO 查询处于发布状态的考试
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws ParseException 
	 */
	@ApiOperation(value="考试管理-查询当前用户参与的发布状态的所有考试")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页面",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,dataType="Long",paramType="query"),
//	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forStudy",paramType="query"),
	    @ApiImplicitParam(name="firstRequest",value="是否为首次请求",required=true,defaultValue="true",dataType="Boolean",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/queryMyExamination", method=RequestMethod.POST)  
	public JSONObject queryMyExamination(HttpServletRequest request) throws ParseException
	{  
		return 	trainWebServer.queryMyExamination(request); 
	}
	/**TODO 获得考试试卷内容
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="获得考试试卷内容",notes="考试预览调用")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="父类型课程或者考试或者竞赛",defaultValue="forexam",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="课程或考试或竞赛id。课程中进行考试则传递课程id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/getExaminationPaperInner", method=RequestMethod.POST)  
	public JSONObject getExaminationPaperInner(HttpServletRequest request,String id)
	{  
		return 	trainWebServer.getExaminationPaperInner(request,id); 
	}	
	/**TODO 提交试卷
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="提交考试")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="data",value="试卷数据",defaultValue="[]",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value=" 课程或考试id。课程中进行考试则传递课程id",required=true,paramType="query"),
	})
	
	@RequestMapping(value="/ExaminationPageFolder/submitExamination", method=RequestMethod.POST)  
	public JSONObject submitExamination(HttpServletRequest request,String id) throws Exception
	{  
		return 	trainWebServer.submitExamination(request,id); 
	}
	/**TODO 修改固定试卷题目分值
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="修改固定试卷题目分值")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="题目id，填写格式：['id']",required=true,defaultValue="[]",paramType="query"),
	    @ApiImplicitParam(name="score",value="试卷数据",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/updateExaminationPaperQuestionScore", method=RequestMethod.POST)  
	public JSONObject updateExaminationPaperQuestionScore(HttpServletRequest request,String id)
	{  
		return 	trainWebServer.updateExaminationPaperQuestionScore(request,id); 
	}
	//####################################################################### TODO 考试-考试设置
	/**TODO 查询考试设置
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="查询考试设置")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationSetting", method=RequestMethod.POST)  
	public JSONObject selectExaminationSetting(HttpServletRequest request,String id)
	{  
		return 	trainWebServer.selectExaminationSetting(request,id); 
	}
	/**TODO 更新考试设置
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws ParseException 
	 */
	@ApiOperation(value="更新考试设置")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="passmark",value="合格率",required=true,paramType="query",dataType="double"),
	    @ApiImplicitParam(name="profile",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="startTime",value="开始时间，格式yyyy-MM-dd",required=false,paramType="query"),
	    @ApiImplicitParam(name="deadline",value="结束时间，格式yyyy-MM-dd",required=false,paramType="query"),
	    @ApiImplicitParam(name="examinationTime",value="考试时长",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="situation",value="工况",required=false,paramType="query"),
	    @ApiImplicitParam(name="answerState",value="答题模式，0：整卷作答，1：逐题作答",required=true,paramType="query",allowableValues="0,1"),
	    @ApiImplicitParam(name="checkPermission",value="是否允许成员查看答案 ",required=true,paramType="query",dataType="boolean"),
	    @ApiImplicitParam(name="fixPemission",value="是否允许补考",required=true,paramType="query",dataType="boolean"),
	    @ApiImplicitParam(name="canlookscore",value="是否允许成员查看成绩",required=true,paramType="query",dataType="boolean"),
	    @ApiImplicitParam(name="fixTime",value="补考次数,允许报考时,此项必填 ",required=false,paramType="query",dataType="Long"),
			@ApiImplicitParam(name = "isEasyExam", value = "简易考试最后一步保存必填，完整考试不填", required = false, paramType = "query", dataType = "boolean")
 	})
	@RequestMapping(value="/ExaminationPageFolder/updateExaminationSetting", method=RequestMethod.POST)  
	public JSONObject updateExaminationSetting(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws ParseException
	{  
		return 	trainWebServer.updateExaminationSetting(request,id); 
	}
	//####################################################################### TODO 考试-试卷批阅
	/**TODO 查询考卷
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="查询未批阅试卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','tableid','wfid','name','examinationName','submitTime']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="submitTime",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="pType",value="类型",required=true,defaultValue="forExam",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationReport", method=RequestMethod.POST)  
	public JSONObject selectExaminationReport(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id)
	{  
		return 	trainWebServer.selectExaminationReport(request,id); 
	}
	/**TODO 查询已批阅考卷
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="查询已批阅试卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','tableid','name','statecode','state','examinationName','submitTime','score']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="submitTime",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="pType",value="类型",required=true,defaultValue="forExam",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationReportMarked", method=RequestMethod.POST)  
	public JSONObject selectExaminationReportMarked(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id)
	{  
		return 	trainWebServer.selectExaminationReportMarked(request,id); 
	}
	/**TODO 查询考卷内容
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="查询考卷内容")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="报告id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationReportJsonById", method=RequestMethod.POST)  
	public JSONObject selectExaminationReportJsonById(HttpServletRequest request,@ApiParam(value = "报告id", required = false)String id)
	{  
		return 	trainWebServer.selectExaminationReportJsonById(request,id); 
	}
	/**TODO 查询考卷内容
	 * @param request 客户端请求对象
	 * @param id 报告id
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/submitMarkingReport", method=RequestMethod.POST)  
	public JSONObject submitMarkingReport(HttpServletRequest request,@ApiParam(value = "报告id", required = false)String id)
	{  
		return 	trainWebServer.submitMarkingReport(request,id); 
	}
	/**TODO 查询考试详情
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value=" 查询考试详情内容")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/queryExaminationDetail", method=RequestMethod.POST)  
	public JSONObject queryExaminationDetail(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id)
	{  
		return 	trainWebServer.queryExaminationDetail(request,id); 
	}	
	/**TODO 查询考试详情
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws Exception 
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/getExaminationPaperInnerRandom", method=RequestMethod.POST)  
	public JSONObject getExaminationPaperInnerRandom(HttpServletRequest request,@ApiParam(value = "paperId", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getExaminationPaperInnerRandom(request,id); 
	}	
	/**TODO 模糊查询查询考试
	 * @param request 客户端请求对象
	 * @param key 查询关键字
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationByKey", method=RequestMethod.POST)  
	public JSONObject selectExaminationByKey(HttpServletRequest request,@ApiParam(value = "examNameKey", required = false)String key)
	{  
		return 	trainWebServer.selectExaminationByKey(request,key); 
	}	
	/**TODO 查询考前练习设置
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 */
	@ApiOperation(value="查询考前练习设置")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectPreExerciseSetting", method=RequestMethod.POST)  
	public JSONObject selectPreExerciseSetting(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id)
	{  
		return 	trainWebServer.selectPreExerciseSetting(request,id); 
	}
	/**TODO 添加考前练习设置
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="添加考前练习设置")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="data",value="考前练习data数据",required=true,defaultValue="{}",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/saveOrUpdatePreExerciseSetting", method=RequestMethod.POST)  
	public JSONObject saveOrUpdatePreExerciseSetting(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.saveOrUpdatePreExerciseSetting(request,id); 
	}
	/**TODO 获取考前练习
	 * @param request 客户端请求对象
	 * @param id examid
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="获取考前练习")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forexam",paramType="query"),
	    @ApiImplicitParam(name="parentId",value="课程或考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/getExaminationPaperPreExercise", method=RequestMethod.POST)  
	public JSONObject getExaminationPaperPreExercise(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getExaminationPaperPreExercise(request,id); 
	}
	
	@ApiOperation(value="判断当前考试是否有考前练习")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentId",value="考试id",required=true,paramType="query")
	})
	@RequestMapping(value="/ExaminationPageFolder/getExaminationhasPreExercise", method=RequestMethod.POST)  
	public JSONObject getExaminationhasPreExercise(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getExaminationhasPreExercise(request,id); 
	}
	
	/**TODO 添加试卷题目
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/addPaperFillQuestion", method=RequestMethod.POST)  
	public JSONObject addPaperFillQuestion(HttpServletRequest request)
	{  
		return 	trainWebServer.addPaperFillQuestion(request); 
	}
	/**TODO 固定考试自动生成题目
	 * @param request 客户端请求对象
	 * @return
	 * @throws Exception 抛出异常给全局异常处理
	 */
	@ApiOperation(value="固定考试自动生成题目")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="generatParam",value="传递参数",required=true,defaultValue="{}",paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",defaultValue="forexam",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或者课程id或者竞赛id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/generatingPaperQuestion", method=RequestMethod.POST)  
	public JSONObject generatingPaperQuestion(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.generatingPaperQuestion(request,id); 
	}
	/**获取考试概括
	 * @param request
	 * @param id examid
	 * @return
	 * @throws Exception 全局错误
	 */
	@ApiOperation(value="查询考试概况")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/getExamGeneral", method=RequestMethod.POST)  
	public JSONObject getExamGeneral(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getExamGeneral(request,id); 
	}
	@ApiOperation(value="考试管理-考生统计")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','depart','time','score','state','examTime','oper']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/getStudentStatistic", method=RequestMethod.POST)  
	public JSONObject getStudentStatistic(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getStudentStatistic(request,id); 
	}

	@ApiOperation(value = "考试概况——考生统计导出")
	@RequestMapping(value="/exportStudentStatistic", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportStudentStatistic(HttpServletRequest request) throws Exception
	{  
		return 	trainWebServer.exportStudentStatistic(request); 
	}
	
	@ApiOperation(value="考试管理-题目统计")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','main','type','answerNumber','trueNumber','correctRate']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/getQuestionStatistic", method=RequestMethod.POST)  
	public JSONObject getQuestionStatistic(HttpServletRequest request,@ApiParam(value = "examid", required = false)String id) throws Exception
	{  
		return 	trainWebServer.getQuestionStatistic(request,id); 
	}
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/vessionUpExamination", method=RequestMethod.POST)  
	public JSONObject vessionUpExamination(HttpServletRequest request) throws Exception
	{  
		return 	trainWebServer.vessionUpExamination(request); 
	}
	/**TODO 查询成员报告
	 * @param request 客户端请求对象
	 * @param id 成员对象
	 * @return
	 */
	@ApiOperation(value="考试管理-查询成员报告")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="成员id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','state','time']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationMemberReport", method=RequestMethod.POST)  
	public JSONObject selectExaminationMemberReport(HttpServletRequest request,@ApiParam(value = "examid", required = false)@RequestParam String id)
	{  
		return 	trainWebServer.selectExaminationMemberReport(request,id); 
	}	
	/**TODO 查询成员报告
	 * @param request 客户端请求对象
	 * @param id 成员对象
	 * @return
	 */
	@ApiOperation(value="试卷制作-查询试卷信息")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id或者课程id或者竞赛id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型，forexam考试，forCourse课程，forCompetition竞赛",required=true,defaultValue="forexam",paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectPaperById", method=RequestMethod.POST)  
	public JSONObject selectPaperById(HttpServletRequest request)
	{  
		return 	trainWebServer.selectPaperById(request); 
	}
	/**查找Tablebasic
	 * @param request
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/selectApplyTable_id", method=RequestMethod.POST)  
	public JSONObject selectApplyTable_id(HttpServletRequest request)
	{  
		return 	trainWebServer.selectApplyTable_id(request); 
	}
	/**复制考试
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="复制考试")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="考试名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="typeId",value="类别id",required=true,paramType="query"),
	    @ApiImplicitParam(name="profile",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="copyMember",value="复制成员时填写checked",defaultValue="checked",required=false,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/copyExamination", method=RequestMethod.POST)  
	public JSONObject copyExamination(HttpServletRequest request,@ApiParam(value = "fromFile", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile) throws Exception
	{  
		return 	trainWebServer.copyExamination(request,fromFile); 
	}
	/**查看成绩排行
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="考试成绩排行查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','ename','estart','eend','eover','stuID','name','depName','isPass','score']",
	    value="查询的列标识",  required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(分数score)",defaultValue="score", required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",defaultValue="forExam",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/selectScoreRank", method=RequestMethod.POST)  
	public JSONObject selectScoreRank(HttpServletRequest request ) throws Exception
	{  
		return 	trainWebServer.selectScoreRank(request); 
	}
	@ApiOperation(value="考试成绩报表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识",
	    defaultValue="['id','name','memberNumber','number','passnumber','avg','passaigo','avgscore','startTime','endTime']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(考试name)",defaultValue="name", required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/queryExamReport", method=RequestMethod.POST)  
	public JSONObject queryExamReport(HttpServletRequest request ) throws Exception
	{  
		return 	trainWebServer.queryExamReport(request); 
	}

	@ApiOperation(value="TPT-OTS考试成绩查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页的数据量", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列(考试名称name)", required = true, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "考试名称", required = false, paramType = "query"),
			@ApiImplicitParam(name = "type", value = "考试类别", required = false, paramType = "query"),
			@ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
			@ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/ExaminationPageFolder/queryAIExamReport", method = RequestMethod.POST)
	public JSONObject queryAIExamReport(@RequestBody JSONObject jsonObject) {
		return trainWebServer.queryAIExamReport(jsonObject);
	}

	/**查看当前试卷状态
	 * @param request
	 * @return
	 */
	@ApiOperation(value="查看当前试卷状态")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",defaultValue="forexam",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或课程id或竞赛id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/checkPaperState", method=RequestMethod.POST)  
	public JSONObject checkPaperState(HttpServletRequest request )
	{  
		return 	trainWebServer.checkPaperState(request); 
	}
	//考试开始前进行过滤等
	@ApiOperation(value="进入考试前判断当前状态")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="类型",allowableValues="forexam,forCourse,forCompetition",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或课程id或任务id",required=true,paramType="query")
	})
	@RequestMapping(value="/ExaminationPageFolder/startupBeforExamination", method=RequestMethod.POST)  
	public JSONObject startupBeforExamination(HttpServletRequest request )
	{  
		return 	trainWebServer.startupBeforExamination(request); 
	}
	/**查询考试异常列表
	 * @param request
	 * @return
	 */
	@ApiOperation(value="查询考试异常列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识",
	    defaultValue="['id','name','dep','errorCode','operation']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列",defaultValue="id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="quartersname", required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id或课程id或任务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",allowableValues="forExam,forCourse,forCompetition",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryExamMistake", method=RequestMethod.POST)  
	public JSONObject queryExamMistake(HttpServletRequest request )
	{  
		return 	trainWebServer.queryExamMistake(request); 
	}
	
	@ApiOperation(value="成绩分布统计")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识",
	    defaultValue="['id','name','number','version','from','fromName','_1','_2','_3','_4']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列",defaultValue="id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="id", required=true,paramType="query"),
	    @ApiImplicitParam(name="examid",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="distances",value="分布",example="['0%-79%','80%-89%','90%-94%','95%-100%']",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryExamScoreAnalyze", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryExamScoreAnalyze(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryExamScoreAnalyze(request); 
	}
	
	@ApiOperation(value="导出成绩分布统计")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="start",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="headNames", value="查询的列标识",
	    defaultValue="['id','考试名称','参考人数','版本','来源类型','来源','0%-79%','80%-89%','90%-94%','95%-100%']",
	    required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="examid",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="distances",value="分布",example="['0%-79%','80%-89%','90%-94%','95%-100%']",required=true,paramType="query"),
	})
	@RequestMapping(value="/exportExamScoreAnalyze", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportExamScoreAnalyze(HttpServletRequest request) throws IOException{
		
		return trainWebServer.exportExamScoreAnalyze(request);
	}
	
	/**考试操作错误处理
	 * @param request
	 * @return
	 */
	@ApiOperation(value="考试操作错误处理")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="人员id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或课程id或任务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",allowableValues="forExam,forCourse,forCompetition",required=true,paramType="query"),
	})
	@RequestMapping(value="/operationMistakeApply", method=RequestMethod.POST)  
	public JSONObject operationMistakeApply(HttpServletRequest request )
	{  
		return 	trainWebServer.operationMistakeApply(request); 
	}
	/**删除考前练习
	 * @param request
	 * @return
	 */
	@ApiOperation(value="删除考前练习")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/deletePreExercise", method=RequestMethod.POST)  
	public JSONObject deletePreExercise(HttpServletRequest request )
	{  
		return 	trainWebServer.deletePreExercise(request); 
	}
	/**TODO 查询考试版本列表
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiIgnore
	@RequestMapping(value="/ExaminationPageFolder/selectExaminationVession", method=RequestMethod.POST)  
	public JSONObject selectExaminationVession(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	null;//trainWebServer.selectExaminationVession(request); 
	}
	/**TODO 查询考试设置状态，确保考试设置正确
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiOperation(value="查询考试设置状态(考试预览时调用)")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或课程id或竞赛id",required=true,paramType="query"),
	})
	@RequestMapping(value="/checkPaperSetState", method=RequestMethod.POST)  
	public JSONObject checkPaperSetState(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.checkPaperSetState(request);//trainWebServer.selectExaminationVession(request); 
	}
	
	/**TODO 将试卷添加到考试或课程中（试卷题目也要添加到题目列表中）
	 * @param request 客户端请求对象
	 * @param id 成员对象
	 * @return
	 */
	@ApiOperation(value="将试卷添加到考试或课程或竞赛中")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="paperId",value="试卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentId",value="考试id或课程id或竞赛id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",allowableValues="forexam,forCourse,forCompetition",required=true,paramType="query"),
	})
	@RequestMapping(value="/ExaminationPageFolder/addExaminationPager", method=RequestMethod.POST)  
	public JSONObject addExaminationPager(HttpServletRequest request)
	{  
		return 	trainWebServer.addExaminationPager(request); 
	}

	/**TODO 查询试卷库列表
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiOperation(value="查询试卷库列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识",
	    defaultValue="['id','name','type','number','score','create','createtime','operation']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列",defaultValue="id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name", required=true,paramType="query"),
	})
	@RequestMapping(value="/queryPapersRepository", method=RequestMethod.POST)  
	public JSONObject queryPapersRepository(HttpServletRequest request)
	{  
		return 	trainWebServer.queryPapersRepository(request);//trainWebServer.selectExaminationVession(request); 
	}
	
	//提交题目记录
	@RequestMapping(value="/ExaminationPageFolder/resultReport", method=RequestMethod.POST)  
	public @ResponseBody void resultReport(HttpServletRequest request ) throws Exception
	{  
		trainWebServer.resultReport(request); 
	}
	
	//导入考试学员
	@ApiOperation(value="导入考试学员")
	@RequestMapping(value="/ExaminationPageFolder/importStudentsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importStudentsDataFile(HttpServletRequest request,Set<Employee> employeeList )
	{  
		return	trainWebServer.importStudentsDataFile(request,employeeList ); 
	}
	//导出学员考试报告（word）
	@ApiOperation(value="导出考生试卷（考试后的成绩试卷word格式）")
	@RequestMapping(value="/exportExaminationReport", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportExaminationReport(HttpServletRequest request) throws Exception
	{  
		return 	trainWebServer.exportExaminationReport(request); 
	}
	
	//批量导出学员考试报告（word）
	@ApiOperation(value="批量导出考生试卷（考试后的成绩试卷word格式）zip格式")
	@RequestMapping(value="/batchExportExaminationReport", method=RequestMethod.POST)  
	public void batchExportExaminationReport(HttpServletRequest request , HttpServletResponse response) throws Exception
	{  
		trainWebServer.batchExportExaminationReport(request, response); 
	}
	
	@ApiOperation(value="上传考试抓拍图片")
	@ApiImplicitParams({
		@ApiImplicitParam(name="rip",value="考试试卷id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/ExaminationPageFolder/uploadSnapPicture", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadSnapPicModel(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="file",required=false) MultipartFile file)
	{  
 		return	trainWebServer.uploadSnapPicture(request,file); 
	}

	@ApiOperation(value = "考试成绩报表缺席考生")
	@RequestMapping(value="/getLackEmoloyee", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  getLackEmoloyee(HttpServletRequest request)
	{  
		return	trainWebServer.getLackEmoloyee(request); 
	}

	@ApiOperation(value = "考试成绩报表——图例生成")
	@RequestMapping(value="/getExamReportChart", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  getExamReportChart(HttpServletRequest request)
	{  
		return	trainWebServer.getExamReportChart(request); 
	}

	@ApiOperation(value = "转化为我的考试")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "examObj", value = "考试对象", required = true, paramType = "body")
	})
	@ResponseBody
	@RequestMapping(value = "/changeToMyExam", method = RequestMethod.POST)
	public JSONObject changeToMyExam(@RequestBody JSONObject jsonObject) {
		return trainWebServer.changeToMyExam(jsonObject);
	}

	@ApiOperation(value = "AI创建题目")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "parentType", value = "需要添加到的位置", required = true, paramType = "query"),
			@ApiImplicitParam(name = "parentId", value = "父类id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "typeId", value = "分类id，添加到题库时需要", required = false, paramType = "query"),
			@ApiImplicitParam(name = "selectQuestionNum", value = "单选题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "judgeQuestionNum", value = "判断题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "fillQuestionNum", value = "填空题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "essayQuestionNum", value = "问答题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "selectQuestionScore", value = "单选题分数", required = true, paramType = "query"),
			@ApiImplicitParam(name = "judgeQuestionScore", value = "判断题分数", required = true, paramType = "query"),
			@ApiImplicitParam(name = "fillQuestionScore", value = "填空题分数", required = true, paramType = "query"),
			@ApiImplicitParam(name = "essayQuestionScore", value = "问答题分数", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/createAIQuestion", method = RequestMethod.POST)
	public JSONObject createAIQuestion(HttpServletRequest request, @RequestParam(value = "fromFile", required = true) MultipartFile[] fromFile) {
		return trainWebServer.createAIQuestion(request, fromFile);
	}
	
	@ApiOperation(value = "AI创建练习")
	@ApiImplicitParams({
 			@ApiImplicitParam(name = "selectQuestionNum", value = "单选题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "judgeQuestionNum", value = "判断题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "fillQuestionNum", value = "填空题数量", required = true, paramType = "query"),
			@ApiImplicitParam(name = "essayQuestionNum", value = "问答题数量", required = true, paramType = "query"),
 			@ApiImplicitParam(name = "fromFileUrls", value = "文件链接地址数组字符串", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/ExaminationPageFolder/fecthCreateAIQuestion", method = RequestMethod.POST)
	public JSONObject fecthCreateAIQuestion(HttpServletRequest request,HttpServletResponse repsonse) {
		return trainWebServer.fecthCreateAIQuestion(request,repsonse);
	}
	
	//导出考试的试题（word）
	@ApiOperation(value="导出考题（word格式）")
	@RequestMapping(value="/exportExamPaper", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportExamPager(HttpServletRequest request) throws Exception
	{  
		return 	trainWebServer.exportExamPager(request); 
	}
	

}
