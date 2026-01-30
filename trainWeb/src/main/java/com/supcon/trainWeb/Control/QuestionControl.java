package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.trainWeb.Server.QuestionServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**题目控制类
 * @author liyiwei
 * 2020-1-10
 */
@Api(value="题目管理接口",tags="题目管理接口")
@RestController
@RequestMapping(value = "/trainWeb")
public class QuestionControl {
	
	@Autowired
	QuestionServer questionServer;
	
	@ApiOperation(value="获取题目")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','code','remark','name','type','difficult','score','tag','qttype','topic']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="type",value="查找类型 forresource培训资源",defaultValue = "forresource",required=true,paramType="query"),
	})
	@RequestMapping(value="/selectRepositoryQuestion", method=RequestMethod.POST)  
	public JSONObject selectRepositoryQuestion(HttpServletRequest request)
	{  
		return questionServer.selectRepositoryQuestion(request); 
	}
	@ApiOperation(value="题目上移-试卷内题目")
	@ApiImplicitParams({
		@ApiImplicitParam(name="questionids",value="课程id数组",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="试卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="dir",value="down、up",defaultValue = "down",required=true,paramType="query"),
	})
	@RequestMapping(value="/moveQuestion", method=RequestMethod.POST)  
	public JSONObject moveQuestion(HttpServletRequest request)
	{  
		return questionServer.moveQuestion(request); 
	}
	@ApiOperation(value="添加多选题")
	@ApiImplicitParams({
		@ApiImplicitParam(name="data",value="题目数据数组",required=true,paramType="query",example = "[{'topic':'','title':'1','seen':true,'difficult':'0','pickedAnswers':['A'],'needpicked':'1','type':1,'questiontype':'mulselectquestionexam','items':[{'no':'A','title':'1','id':'eced23bc97b4a6904529256f85eaafa9'},{'no':'B','title':'1','id':'10a5df347a77c7ae3a0d5914419b8e3c'},{'no':'C','title':'1','id':'2a8572cc77870e22165fa2d761af5e6e'},{'no':'D','title':'1','id':'c19c95eeb28e287f34943d935b9cf40a'}],'qtype':'E1:科学','qtypeid':'fc3a0022-e5da-4681-ae97-2a05a3cacf25','tag':{'values':[],'options':[]},'complexAnswer':'','answertype':'0','questiondesc':'1','score':'1'}]"),
		@ApiImplicitParam(name="parentId",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@RequestMapping(value="/addRepositoryMultipleQuestion", method=RequestMethod.POST)  
	public JSONObject addRepositoryMultipleQuestion(HttpServletRequest request)
	{  
		return questionServer.addRepositoryMultipleQuestion(request); 
	}
	@ApiOperation(value="添加单选题")
	@ApiImplicitParams({
		@ApiImplicitParam(name="data",value="题目数组",required=true,paramType="query",example = "[{'topic':'','title':'题干内容','seen':true,'picked':'A','needpicked':'1','type':'selectquestionexam','difficult':'0','questiontype':'selectquestionexam','items':[{'no':'A','title':'a','id':'3c8abeced6d6cc7c27777ce790c533f0'},{'no':'B','title':'b','id':'33d325ed0101b9fb1ad9801cbd486b55'},{'no':'C','title':'c','id':'b19ed3eedd3d28bfa55251a743793e0e'},{'no':'D','title':'d','id':'108e1355d6769c5bc42b3a777e5b063f'}],'qtype':'E1:科学','qtypeid':'fc3a0022-e5da-4681-ae97-2a05a3cacf25','tag':{'values':[],'options':[]},'complexAnswer':'','answertype':'0','questiondesc':'标题','score':'1'}]"),
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@RequestMapping(value="/addRepositorySingleQuestion", method=RequestMethod.POST)  
	public JSONObject addRepositorySingleQuestion(HttpServletRequest request)
	{  
		return questionServer.addRepositorySingleQuestion(request); 
	}
	@ApiOperation(value="添加填空题")
	@ApiImplicitParams({
		@ApiImplicitParam(name="data",value="题目数据数组-title为填空项等内容",required=true,paramType="query",example = "[{'topic':'1','content':'','answer':[{'id':'0921968fcab0e5849f24c689b7aa7d08','type':'1','answer':'1','no':'1','score':'1','code':'11','defaultshow':'1','peranswer':'1'}],'difficult':'0','qtype':'E1:科学','qtypeid':'fc3a0022-e5da-4681-ae97-2a05a3cacf25','tag':{'values':[],'options':[]},'questiondesc':'1','analyze':'1','title':'','refShowList':[],'filterTagText':''}]"),
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@RequestMapping(value="/addRepositoryFillQuestion", method=RequestMethod.POST)  
	public JSONObject addRepositoryFillQuestion(HttpServletRequest request)
	{  
		return questionServer.addRepositoryFillQuestion(request); 
	}
	@ApiOperation(value="添加问答题")
	@ApiImplicitParams({
		@ApiImplicitParam(name="data",value="题目数据数组",required=true,paramType="query",example = "[{'topic':'1','isright':'1','difficult':'0','qtype':'E1:科学','qtypeid':'fc3a0022-e5da-4681-ae97-2a05a3cacf25','tag':{'values':[],'options':[]},'score':'1','analyze':'1','questiondesc':'1','title':'<p>1</p>','answer':[],'filterTagText':'1'}]"),
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@RequestMapping(value="/addRepositoryEssayQuestion", method=RequestMethod.POST)  
	public JSONObject  addRepositoryEssayQuestion(HttpServletRequest request)
	{  
		return 	questionServer.addRepositoryEssayQuestion(request); 
	}
	@ApiOperation(value="添加判断题")
	@ApiImplicitParams({
		@ApiImplicitParam(name="data",value="题目数据数组",required=true,paramType="query",example = "[{'topic':'1','isright':'1','difficult':'0','qtype':'E1:科学','qtypeid':'fc3a0022-e5da-4681-ae97-2a05a3cacf25','tag':{'values':[],'options':[]},'complexAnswer':'','answertype':'0','questiondesc':'1','title':'1','score':'1','perAnswer':'','analyze':'1'}]"),
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@RequestMapping(value="/addRepositoryJudgeQuestion", method=RequestMethod.POST)  
	public JSONObject  addRepositoryJudgeQuestion(HttpServletRequest request)
	{  
		return 	questionServer.addRepositoryJudgeQuestion(request); 
	}
	@ApiOperation(value="删除题目")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ids",value="题目id数组",required=true,paramType="query",example = "[]"),
		@ApiImplicitParam(name="parentId",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）、forCompetition(竞赛)",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0800",operDesc = "")
	@RequestMapping(value="/deleteQuestion", method=RequestMethod.POST)  
	public JSONObject  deleteQuestion(HttpServletRequest request)
	{  
		return 	questionServer.deleteRepositoryQuestion(request); 
	}
	@ApiOperation(value="多选题目添加到培训对象（课程、考试、问卷）中")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）、forCompetition(竞赛)",required=true,paramType="query"),
		@ApiImplicitParam(name="data",value="题目数组",required=true,paramType="query",example = "[{'id':'6f15a896-f9fc-4e24-a5a2-0adb1930b6fd','code':'Q214','name':'1+1=?','type':'单选题','difficult':'Easy','score':'1','sourse':'','dumplicate':'false','qttype':'Root'}]"),
	})
	@RequestMapping(value="/addQuestion_parentType", method=RequestMethod.POST)  
	public JSONObject  addQuestion_parentType(HttpServletRequest request) throws Exception
	{  
		return 	questionServer.addQuestion_parentType(request); 
	}
	@ApiOperation(value="下载题目导入模板")
	@ApiImplicitParams({
		@ApiImplicitParam(name="type",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）、forCompetition(竞赛)",required=true,paramType="query"),
	})
	@RequestMapping(value="/downloadModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException
	{  
		return	questionServer.downloadModule(request); 
	}	
	@ApiOperation(value="导入题目")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="培训对象id-在培训资源中导入题目时不填",required=true,paramType="query"),
		@ApiImplicitParam(name="parentType",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0801",operDesc = "")
	@RequestMapping(value="/importQuestionsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importQuestionsDataFile(@ApiParam(value = "file", required = false)@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	questionServer.importQuestionsDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出题目")
	@ApiImplicitParams({
		@ApiImplicitParam(name="parentId",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="parentType",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）、forCompetition(竞赛)",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="start",value="开始页",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="type",value="导出类型all range",defaultValue ="all",required=true,dataType="Long",paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0802",operDesc = "")
	@RequestMapping(value="/exportQuestionsDataFile", method=RequestMethod.POST)  
	public @ResponseBody ResponseEntity<byte[]> exportQuestionsDataFile(HttpServletRequest request) throws IOException
	{  
		return	questionServer.exportQuestionsDataFile(request); 
	}		
	/**查找题目标签数据
	 * @param request
	 * @return
	 */
	@ApiOperation(value="查找题目标签数据")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="培训对象id",required=true,paramType="query"),
		@ApiImplicitParam(name="parentType",value="培训对象类型 forexam（考试内）、forCourse（课程内）、forCourseInquiryresource（课程调查题）、forNaire（问卷内）、forresource（培训资源）、forInquiryresource（培训资源调查题）、forCompetition(竞赛)",required=true,paramType="query"),
		@ApiImplicitParam(name="difficult",value="难度 0、1、2、3 3为全部查询",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryTagData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTagData(HttpServletRequest request )
	{  
		return	questionServer.queryTagData(request); 
	}
	@RequestMapping(value="/updateRepository_Departs", method=RequestMethod.POST)  
	public JSONObject  updateRepository_Departs(HttpServletRequest request)
	{  
		return 	questionServer.updateRepository_Departs(request); 
	}
	@RequestMapping(value="/selRepository_Departs", method=RequestMethod.POST)  
	public JSONObject  selRepository_Departs(HttpServletRequest request)
	{  
		return 	questionServer.selRepository_Departs(request); 
	}
	@RequestMapping(value="/selRepository_DepartInfo", method=RequestMethod.POST)  
	public JSONObject  selRepository_DepartInfo(HttpServletRequest request)
	{  
		return 	questionServer.selRepository_DepartInfo(request); 
	}
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0803",operDesc = "")
	@RequestMapping(value="/delRepository_Departs", method=RequestMethod.POST)  
	public JSONObject  delRepository_Departs(HttpServletRequest request)
	{  
		return 	questionServer.delRepository_Departs(request);
	}
	@RequestMapping(value="/getQuestionAnswerPreview", method=RequestMethod.POST)  
	public JSONObject  getQuestionAnswerPreview(HttpServletRequest request)
	{  
		return 	questionServer.getQuestionAnswerPreview(request.getParameter("id"));
	}
}
