package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.QuestionnaireServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
@Api(value="问卷管理接口",tags="问卷管理接口")
@Controller
public class QuestionnaireControl {

	@Autowired
	private QuestionnaireServer questionnaireServer;
	
	
	
	@ApiIgnore
	@RequestMapping(value="/trainWeb/addorEditQuestionBlock", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addorEditQuestionBlock(HttpServletRequest request )
	{  
		return	questionnaireServer.addorEditQuestionBlock(request); 
	}
	@ApiIgnore
	@RequestMapping(value="/trainWeb/queryQuestionnaire_question", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_question(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaire_question(request); 
	}
	
	@ApiOperation(value="问卷管理-查询目标用户")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','type','name','createtime','state','oper','questionnaireid','canlookanswer']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="0",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryQuestionnaire_member", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_member(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaire_member(request); 
	}
	@ApiOperation(value="问卷管理-查询报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','title','item','process','aigo','count']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",required=true,defaultValue="title",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryQuestionnaireCount", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaireCount(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaireCount(request); 
	}
	
	@ApiOperation(value="添加或编辑问卷单选题",notes="data数据以实际为准填写")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="题目的data数据",required=true,paramType="query",example=" {\"title\":\"1212\",\"difficult\":\"0\",\"fortype\":\"forQuestionnaire\",\"items\":[{\"no\":\"A\",\"title\":\"1\",\"id\":\"3d4db09d7a4fbe1eadc93c3c5a01ff14\"},{\"no\":\"B\",\"title\":\"1\",\"id\":\"870c1223968cdc862b33267f51719002\"},{\"no\":\"C\",\"title\":\"2\",\"id\":\"a587762130e1406d9e4321ce005c7adf\"},{\"no\":\"D\",\"title\":\"2\",\"id\":\"2ac18b171651ea3b89d7627687e62d59\"}],\"pageTag\":\"exam\",\"qtype\":\"\",\"qtypeid\":\"\",\"tag\":{\"values\":[\"trainTag_1\"],\"options\":[{\"label\":\"化学\",\"value\":\"trainTag_1\"},{\"label\":\"力学\",\"value\":\"trainTag_2\"},{\"label\":\"电学\",\"value\":\"trainTag_3\"}]},\"complexAnswer\":\"\",\"answertype\":\"0\",\"questiondesc\":\"121\",\"topic\":\"12\",\"type\":\"selectquestionexam\"}"),
	    @ApiImplicitParam(name="ownerid",value="问卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forNaire",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/addOrEditQuestionSingleForQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditQuestionSingleForQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.addOrEditQuestionSingleForQuestionnaire(request); 
	}
	
	@ApiOperation(value="添加或编辑问卷问答题",notes="data数据以实际为准填写")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="题目的data数据",required=true,paramType="query",example="{\"fortype\":\"forQuestionnaire\",\"content\":\"\",\"pageTag\":\"exam\",\"qtype\":\"\",\"qtypeid\":\"\",\"tag\":{\"values\":[\"trainTag_1\"],\"options\":[{\"label\":\"化学\",\"value\":\"trainTag_1\"},{\"label\":\"力学\",\"value\":\"trainTag_2\"},{\"label\":\"电学\",\"value\":\"trainTag_3\"}]},\"topic\":\"a\",\"analyze\":\"s\",\"questiondesc\":\"sds\",\"title\":\"<p>sds</p>\",\"answer\":[],\"filterTagText\":\"sds\"}"),
	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forNaire",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/addOrEditEssayQuestionForQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditEssayQuestionForQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.addOrEditEssayQuestionForQuestionnaire(request); 
	}
	@ApiOperation(value="添加或编辑问卷多选题",notes="data数据以实际为准填写")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="题目的data数据",required=true,paramType="query",example="{\"title\":\"sds\",\"fortype\":\"forQuestionnaire\",\"pickAnswers\":[],\"items\":[{\"no\":\"A\",\"title\":\"s\",\"id\":\"f24f38bc737a407df17a68e8a87c7366\"},{\"no\":\"B\",\"title\":\"d\",\"id\":\"d4ce2efda9dce377df1051784882dc5d\"},{\"no\":\"C\",\"title\":\"s\",\"id\":\"b8932b794406f03b133c5e928195ee55\"},{\"no\":\"D\",\"title\":\"d\",\"id\":\"5579da485cf781a579c9375612c6b11b\"}],\"minitems\":\"1\",\"maxitems\":\"4\",\"pageTag\":\"exam\",\"qtype\":\"\",\"qtypeid\":\"\",\"tag\":{\"values\":[\"trainTag_1\"],\"options\":[{\"label\":\"化学\",\"value\":\"trainTag_1\"},{\"label\":\"力学\",\"value\":\"trainTag_2\"},{\"label\":\"电学\",\"value\":\"trainTag_3\"}]},\"complexAnswer\":\"\",\"answertype\":\"0\",\"questiondesc\":\"sds\",\"topic\":\"s\"}"),
	    @ApiImplicitParam(name="ownerid",value="问卷id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=true,defaultValue="forNaire",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/addOrEditQuestionMultSelectForQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditQuestionMultSelectForQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.addOrEditQuestionMultSelectForQuestionnaire(request); 
	}
	@ApiOperation(value="删除问卷题目")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="问卷id,填写格式:['id1','id2','id3',...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="ownerid",value="问卷id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/deleteQuestionForQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteQuestionForQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.deleteQuestionForQuestionnaire(request); 
	}
	@ApiOperation(value="查询当前用户问卷")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页数据",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="type",value="类型",required=false,paramType="query"),
	    @ApiImplicitParam(name="firstRequest",value="是否为首次请求",dataType="Boolean",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryMyQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMyQuestionnaire(HttpServletRequest request ) throws ParseException
	{  
		return	questionnaireServer.queryMyQuestionnaire(request);
	}
	@ApiOperation(value="删除问卷目标用户")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="用户id,填写格式:['id1','id2','id3',...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="ownerid",value="问卷id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/deleteQuestionMemberForQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteQuestionMemberForQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.deleteQuestionMemberForQuestionnaire(request); 
	}
	
	@ApiOperation(value="编辑问卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="form"),
	    @ApiImplicitParam(name="name",value="问卷名称",required=true,paramType="form"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="form"),
	    @ApiImplicitParam(name="typeid",value="类别id",required=true,paramType="form"),
 	    @ApiImplicitParam(name="starttime",value="开始时间yyyy-mm-dd",required=false,paramType="form"),
	    @ApiImplicitParam(name="endtime",value="结束时间yyyy-mm-dd",required=false,paramType="form"),
 	    @ApiImplicitParam(name="isAnonymous",value="是否匿名(1:是，0:否)",required=true,paramType="form"),
 	    @ApiImplicitParam(name="fixEmployee",value="邮件提醒问卷学员",dataType="boolean",required=true,paramType="form"),
 	    @ApiImplicitParam(name="fixEmpAdmin",value="邮件提醒上级负责人",dataType="boolean",required=true,paramType="form"),
 	    @ApiImplicitParam(name="fixAdmin",value="邮件提醒问卷管理员",dataType="boolean",required=true,paramType="form"),
	})
	@RequestMapping(value="/trainWeb/editQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject editQuestionnaire(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	questionnaireServer.editQuestionnaire(request,fromFile); 
	}
	
	@ApiOperation(value="获取题目json数据")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="题目id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/getQuestionJsonData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getQuestionJsonData(HttpServletRequest request )
	{  
		return	questionnaireServer.getQuestionJsonData(request); 
	}
	@ApiOperation(value="获取问卷基本信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/queryQuestionnaire_basicinfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_basicinfo(HttpServletRequest request ) throws ParseException
	{  
		return	questionnaireServer.queryQuestionnaire_basicinfo(request); 
	}
	
	@ApiOperation(value="添加问卷的员工类型用户")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="datas",value="用户id，填写格式:[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/queryQuestionnaire_addEmployeeMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_addEmployeeMember(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaire_addEmployeeMember(request); 
	}
	
	@ApiOperation(value="添加问卷的部门类型用户")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="datas",value="部门id，填写格式:[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/queryQuestionnaire_addDepartmentMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_addDepartmentMember(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaire_addDepartmentMember(request); 
	}
	
	@ApiOperation(value="查看问卷用户的答题情况列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','state','time','oper']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="time",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="用户id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryQuestionnaire_memberAnswer", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaire_memberAnswer(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaire_memberAnswer(request); 
	}
	
	@ApiOperation(value="获取问卷的数据表列标签")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/queryQuestionnaireColumn", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaireColumn(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaireColumn(request); 
	}
	
	@ApiOperation(value="查看问卷数据列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['code','name']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列",defaultValue="code",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryQuestionnaireData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionnaireData(HttpServletRequest request )
	{  
		return	questionnaireServer.queryQuestionnaireData(request); 
	}
	
	
	
	public QuestionnaireServer getQuestionnaireServer() {
		return questionnaireServer;
	}
	public void setQuestionnaireServer(QuestionnaireServer questionnaireServer) {
		this.questionnaireServer = questionnaireServer;
	}
	
	@ApiOperation(value="获取用户的问卷答题")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="answerid",value="成员id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/getQuestionnaireExam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getQuestionnaireExam(HttpServletRequest request )
	{  
		return	questionnaireServer.getQuestionnaireExam(request); 
	}
	
	@ApiOperation(value="提交问卷",notes="问卷数据以实际为准")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="memid",value="成员id",required=true,paramType="query"),
  	    @ApiImplicitParam(name="data",value="问卷数据",required=true,paramType="query",defaultValue="[]"),
  	})
	@RequestMapping(value="/trainWeb/subQuestionnaireExam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject subQuestionnaireExam(HttpServletRequest request )
	{  
		return	questionnaireServer.subQuestionnaireExam(request); 
	}
	
	@ApiOperation(value="发布或停止问卷")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/publishOrSteopQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOrSteopQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.publishOrSteopQuestionnaire(request); 
	}
	
	@ApiOperation(value="删除问卷")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="ids",value="['id1','id2','id3',...]",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/deleteQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteQuestionnaire(HttpServletRequest request )
	{  
		return	questionnaireServer.deleteQuestionnaire(request); 
	}
	
	/**查看当前问卷的状态是否已被提交
	 * @param request
	 * @return
	 */
	@ApiOperation(value="查看当前问卷的状态是否已被提交")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
  	    @ApiImplicitParam(name="type",value="类型",required=false,paramType="query"),
  	    @ApiImplicitParam(name="parentId",value="所属父类id",required=false,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/checkQuesionnaireState", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkQuesionnaireState(HttpServletRequest request )
	{  
		return 	questionnaireServer.checkQuesionnaireState(request); 
	}
	/*
	 * 问卷题目的上下移动
	 * */
	@ApiOperation(value=" 问卷题目的上下移动")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
  	    @ApiImplicitParam(name="type",value="类型",required=false,paramType="query"),
  	    @ApiImplicitParam(name="dir",value="移动方向",required=true,allowableValues="up,down",paramType="query"),
  	    @ApiImplicitParam(name="questionids",value="题目id，填写格式:['id1','id2','id3',...]",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/moveQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject moveQuestion(HttpServletRequest request)
	{  
		return questionnaireServer.moveQuestionnaire(request); 
	}
	@ApiOperation(value="个人需求、建议上报")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="type",value="问卷类型id",required=false,paramType="query"),
  	    @ApiImplicitParam(name="content",value="上报内容",required=true,paramType="query"),
  	    @ApiImplicitParam(name="hidenName",value="是否匿名boolean",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/putPersonSuggestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject putPersonSuggestion(HttpServletRequest request)
	{  
		//获取参数传入
		JSONObject param=new JSONObject();
		param.put("type", request.getParameter("type"));
		param.put("hidenName", request.getParameter("hidenName"));
		param.put("content", request.getParameter("content"));
		return questionnaireServer.putPersonSuggestion(param); 
	}
	@RequestMapping(value="/trainWeb/checkManualExist", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkManualExist(HttpServletRequest request)
	{  
		return questionnaireServer.checkManualExist(request); 
	}
}
