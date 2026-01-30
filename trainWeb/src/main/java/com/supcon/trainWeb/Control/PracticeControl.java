package com.supcon.trainWeb.Control;


import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.PracticeServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;


/**题库练习控制类
 * @author liyiwei
 * 2021-06-11
 */
@Api(value="题库练习接口",tags="题库练习接口")
@RestController
public class PracticeControl {
	
	@Autowired
	PracticeServer practiceServer;
	
	//获取用户收藏题库
	@RequestMapping(value="/practice/collectRepository", method=RequestMethod.POST)  
	public @ResponseBody JSONObject collectRepository(HttpServletRequest request )
	{  
		return	practiceServer.collectRepository(request); 
	}
	//获取题库类型列表（树结构转换、只获取叶子节点）
	@RequestMapping(value="/practice/queryQuestionTreeList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuestionTreeList(HttpServletRequest request )
	{  
		return	practiceServer.queryQuestionTreeList(request); 
	}
	//获取题库信息
	@RequestMapping(value="/practice/repositoryInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryRepositoryInfo(HttpServletRequest request )
	{  
		return	practiceServer.queryRepositoryInfo(request); 
	}
	//收藏题库
	@RequestMapping(value="/practice/collection", method=RequestMethod.POST)  
	public @ResponseBody JSONObject collection(HttpServletRequest request )
	{  
		return	practiceServer.collection(request); 
	}
	//取消收藏
	@RequestMapping(value="/practice/disCollection", method=RequestMethod.POST)  
	public @ResponseBody JSONObject disCollection(HttpServletRequest request )
	{  
		return	practiceServer.disCollection(request); 
	}
	//获取练习记录
	@RequestMapping(value="/practice/records", method=RequestMethod.POST)  
	public @ResponseBody JSONObject records(HttpServletRequest request )
	{  
		return	practiceServer.records(request); 
	}
	//获取题库题目列表
	@RequestMapping(value="/practice/allList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryAllList(HttpServletRequest request )
	{  
		return	practiceServer.allList(request); 
	}
	//获取题库题目列表
	@RequestMapping(value="/practice/allListTypeCount", method=RequestMethod.POST)  
	public @ResponseBody JSONObject allListTypeCount(HttpServletRequest request )
	{  
		return	practiceServer.allListTypeCount(request); 
	}
	//获取顺序练习答案
	@RequestMapping(value="/practice/order", method=RequestMethod.POST)  
	public @ResponseBody JSONObject order(HttpServletRequest request )
	{  
		return	practiceServer.records(request); 
	}
	//获取错题练习
	@RequestMapping(value="/practice/wrong", method=RequestMethod.POST)  
	public @ResponseBody JSONObject wrong(HttpServletRequest request )
	{  
		return	practiceServer.wrong(request); 
	}
	//获取随机练习
	@RequestMapping(value="/practice/random", method=RequestMethod.POST)  
	public @ResponseBody JSONObject random(HttpServletRequest request )
	{  
		return	practiceServer.random(request); 
	}
	//生成模拟考试
	@RequestMapping(value="/practice/mockExam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject mockExam(HttpServletRequest request )
	{  
		return	practiceServer.mockExam(request); 
	}
	//获取收藏题目
	@RequestMapping(value="/practice/collectedInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject collectedInfo(HttpServletRequest request )
	{  
		return	practiceServer.collectedInfo(request); 
	}
	//提交题目（单题目）
	@RequestMapping(value="/practice/resultReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject resultReport(HttpServletRequest request ) throws Exception
	{  
		return	practiceServer.resultReport(request); 
	}
	
	//模拟考试设置前检查已有的模拟考
	@RequestMapping(value="/practice/checkMock", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkMock(HttpServletRequest request )
	{  
		return	practiceServer.checkMock(request); 
	}
	
	//查询模拟考试题目
	@RequestMapping(value="/practice/queryMockExam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMockExam(HttpServletRequest request )
	{  
		return	practiceServer.queryMockExam(request); 
	}
	
	//更新模拟考试的用时时间
	@RequestMapping(value="/practice/updateMockExamUseTime", method=RequestMethod.POST)  
	public @ResponseBody JSONObject updateMockExamUseTime(HttpServletRequest request )
	{  
		return	practiceServer.updateMockExamUseTime(request); 
	}

	//查询模拟考试题目
	@RequestMapping(value="/practice/ids", method=RequestMethod.POST)  
	public @ResponseBody JSONObject ids(HttpServletRequest request )
	{  
		return	practiceServer.ids(request); 
	}
	
	//收藏考试题目
	@RequestMapping(value="/practice/collectQuestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject collectQuestion(HttpServletRequest request )
	{  
		return	practiceServer.collectQuestion(request); 
	}

	//取消收藏考试题目
	@RequestMapping(value="/practice/discollectQuestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject discollectQuestion(HttpServletRequest request )
	{  
		return	practiceServer.discollectQuestion(request); 
	}
	
	//提交题目（全部）
	@RequestMapping(value="/practice/submitReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject submitReport(HttpServletRequest request ) throws Exception
	{  
		return	practiceServer.submitReport(request); 
	}
	
	//清空练习记录
	@RequestMapping(value="/practice/clearAnswers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject clearAnswers(HttpServletRequest request )
	{  
		return	practiceServer.clearAnswers(request); 
	}
	
	//查询错题或收藏题列表
	@RequestMapping(value="/practice/queryTargetPractice", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTargetPractice(HttpServletRequest request )
	{  
		return	practiceServer.queryTargetPractice(request); 
	}

	@RequestMapping(value="/practice/insertSimPractice", method=RequestMethod.POST)  
	public String insertSimPractice(HttpServletRequest request )
	{  
		return	practiceServer.insertSimPractice(request);
	}

	@RequestMapping(value="/practice/delSimPractice", method=RequestMethod.POST)  
	public String delSimPractice(HttpServletRequest request )
	{  
		return	practiceServer.delSimPractice(request); 
	}
	
	@RequestMapping(value="/practice/simPractices", method=RequestMethod.POST)  
	public JSONObject querySimPractices(HttpServletRequest request )
	{  
		return	practiceServer.querySimPractice(request); 
	}
	@RequestMapping(value="/practice/openSimPractice", method=RequestMethod.POST)  
	public JSONObject openSimPractice(HttpServletRequest request )
	{  
		return	practiceServer.openSimPractice(request); 
	}
	
	@RequestMapping(value="/practice/queryPracticeTree", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryPracticeTree(HttpServletRequest request)
	{  
		return 	practiceServer.queryPracticeTree(request); 
	}
	@RequestMapping(value="/practice/settingPractice", method=RequestMethod.POST)  
	public  @ResponseBody  void  settingPractice(HttpServletRequest request)
	{  
		practiceServer.settingPractice(request); 
	}
	
	/**保存题库信息
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="保存题库信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="题库id",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="题库名称",required=true,paramType="query"),
		@ApiImplicitParam(name="profile",value="题库简介",required=true,paramType="query")	 
 	})
	@RequestMapping(value="/practice/savePracticeBasic", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	savePracticeBasic(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile ) throws Exception
	{  
		return	practiceServer.savePracticeBasic(request,fromFile); 
	}
	
	//删除（错题集或者收藏集中）所有题目
	@RequestMapping(value="/practice/clearQuestionsInPractice", method=RequestMethod.POST)  
	public  @ResponseBody  JSONObject  clearQuestionsInPractice(HttpServletRequest request)
	{  
		return practiceServer.clearQuestionsInPractice(request); 
	}
	
	//删除（错题集或者收藏集中）所有题目
	@RequestMapping(value="/practice/isPracticeExist", method=RequestMethod.POST)  
	public  @ResponseBody  JSONObject  isPracticeExist(HttpServletRequest request)
	{  
		return practiceServer.isPracticeExist(request); 
	}
	
	/** 
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="搜索题库中指定类型的题目列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','type','name','code','data']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="题目id",required=true,paramType="query")  
	})
	@RequestMapping(value="/practice/queryTargetTypeQuestionList", method=RequestMethod.POST)  
	public JSONObject queryTargetTypeQuestionList(HttpServletRequest request)
	{  
		return practiceServer.queryTargetTypeQuestionList(request); 
	}	
	
	//获取题型练习
	@RequestMapping(value="/practice/classify", method=RequestMethod.POST)  
	public @ResponseBody JSONObject classify(HttpServletRequest request )
	{  
		return	practiceServer.classify(request); 
	}
	
	//获取顺序练习题库中答题的索引
	@RequestMapping(value="/practice/getOrderPracticeRealIndex", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getOrderPracticeRealIndex(HttpServletRequest request )
	{  
		return	practiceServer.getOrderPracticeRealIndex(request); 
	}

	@ApiOperation(value = "每日一题")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "题库id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/oneQuestionPerDay", method = RequestMethod.POST)
	public JSONObject oneQuestionPerDay(HttpServletRequest request) {
		return practiceServer.oneQuestionPerDay(request);
	}

	@ApiOperation(value = "题库添加或编辑关卡")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ename", value = "题库名称", required = false, paramType = "query"),
		@ApiImplicitParam(name = "cname", value = "关卡名称", required = false, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "关卡类型：general或specific", required = true, paramType = "query"),
		@ApiImplicitParam(name = "questionRepositoryId", value = "题库id，特定题库配置必填", required = false, paramType = "query"),
		@ApiImplicitParam(name = "uid", value = "关卡id，编辑时必填", required = false, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "关卡名称", required = true, paramType = "query"),
		@ApiImplicitParam(name = "limitTime", value = "限制时间(分钟)", required = false, paramType = "query"),
		@ApiImplicitParam(name = "correctNumber", value = "答对题目数", required = false, paramType = "query"),
		@ApiImplicitParam(name = "challengeTime", value = "挑战次数", required = false, paramType = "query"),
		@ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/addOrEditChallengeConfig", method = RequestMethod.POST)
	public JSONObject addOrEditChallengeConfig(HttpServletRequest request) {
		return practiceServer.addOrEditChallengeConfig(request);
	}

	@ApiOperation(value = "查询题库关卡")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
					defaultValue = "通用配置：['id', 'name', 'limitTime', 'correctNumber', 'challengeTime', 'remark']" +
							"特定题库配置：['id', 'challengeConfigId', 'questionRepositoryName', 'questionRepositoryId', 'name', 'limitTime', 'correctNumber', 'challengeTime', 'remark']"),
			@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "type", value = "通用配置：general，特定题库配置：specific", required = true, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "题库名称", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/queryChallengeConfig", method = RequestMethod.POST)
	public JSONObject queryChallengeConfig(HttpServletRequest request) {
		return practiceServer.queryChallengeConfig(request);
	}

	@ApiOperation(value = "删除题库关卡")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "关卡id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/deleteChallengeConfig", method = RequestMethod.POST)
	public JSONObject deleteChallengeConfig(HttpServletRequest request) {
		return practiceServer.deleteChallengeConfig(request);
	}

	@ApiOperation(value = "获取闯关信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "题库id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "practiceId", value = "闯关练习id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/getChallengeInfo", method = RequestMethod.POST)
	public JSONObject getChallengeInfo(HttpServletRequest request) {
		return practiceServer.getChallengeInfo(request);
	}

	@ApiOperation(value = "闯关答题")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "题库id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "configId", value = "关卡id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/practice/challenge", method = RequestMethod.POST)
	public JSONObject challenge(HttpServletRequest request) {
		return practiceServer.challenge(request);
	}
	
	//创建时间超时
	@RequestMapping(value="/practice/challengeTimeOut", method=RequestMethod.POST)  
	public @ResponseBody JSONObject challengeTimeOut(HttpServletRequest request ) throws Exception
	{  
		return	practiceServer.challengeTimeOut(request); 
	}
	
}
