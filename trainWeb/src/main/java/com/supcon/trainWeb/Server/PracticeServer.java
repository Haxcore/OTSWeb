package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisSetUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Dao.PracticeDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.Authority_Question_Repo;
import com.supcon.trainWeb.Entity.ChallengeBank;
import com.supcon.trainWeb.Entity.ChallengeConfig;
import com.supcon.trainWeb.Entity.ChallengeInfo;
import com.supcon.trainWeb.Entity.ChallengePractice;
import com.supcon.trainWeb.Entity.ClassifyPractice;
import com.supcon.trainWeb.Entity.CollectedPractice;
import com.supcon.trainWeb.Entity.DailyPractice;
import com.supcon.trainWeb.Entity.ExaminationPaperSettingNode;
import com.supcon.trainWeb.Entity.FillQuestion;
import com.supcon.trainWeb.Entity.FillQuestionItem;
import com.supcon.trainWeb.Entity.MatchPractice;
import com.supcon.trainWeb.Entity.MatchPracticeMember;
import com.supcon.trainWeb.Entity.MockPractice;
import com.supcon.trainWeb.Entity.Practice;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.QuestionRepository;
import com.supcon.trainWeb.Entity.RandomPractice;
import com.supcon.trainWeb.Entity.SimPractice;
import com.supcon.trainWeb.Entity.enumClass.ChallengeBankType_enum;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.mistakedPractice;
import com.supcon.trainWeb.Entity.orderPractice;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


/**题库练习业务逻辑类
 * @author liyiwei
 * 2021-06-11
 */
@Component
public class PracticeServer {
	
	@Autowired
	private BaseDaoNoGenericsImp dao;

	@Autowired 
	private PracticeDao practiceDao;
	
	@Autowired
	private TrainWebServer trianWebServer;
	
	@Autowired
	private RedisSetUtil redisSetUtil;
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@Autowired
	private RedisListUtil redisListUtil;
	
	//关联 计分类别树 增删改
	public JSONObject queryQuestionTreeList(HttpServletRequest request) {
		
	 
		//设置查询key关联,此处要根据request,创建key
		String queryKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, 
				PracticeServer.class.getName(), 
								GlobalInfo.getUserInfo() + CommonHelper.createParamStr(request)); 
		
		//关联计分类别树
		this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, 
				CommTree.class.getName(), 
				TrainWebServer.ExamQuestionTypeGID), 
				queryKey);
		
		
		//关联收藏取消收藏
	
				
		//关联权限变化
		this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getName() ), 
				queryKey);
		//关联题库中心权限变化
		this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Authority_Question_Repo.class.getName() ), 
				queryKey);
		//关联人员信息变化
		this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, Employee.class.getName() , GlobalInfo.getUserInfo()), 
				queryKey);
		
		
	return JSONObject.parseObject( this.redisStringUtil.get(queryKey, RedisUtilBase.ONEWEEK,  (dao)->{
		
		CommTree oRoot = dao.findById(TrainWebServer.ExamQuestionTypeGID, CommTree.class);
		List<List<CommTree>> nodeTree=oRoot.leafNodeTree();
		//权限范围过滤
		Set<CommTree> nodes=new HashSet<CommTree>();
		Boolean pass=filterNodes(request,nodes);

		if(!pass&&nodes.size()==0) {
			nodeTree.clear();
		}
		if(nodes.size()>0) {
			nodeTree = nodeTree.stream()
					.filter(r ->nodes.contains(r.get(r.size()-1)))
					.collect(Collectors.toList());
		}
		JSONObject treeJson=new JSONObject();
		JSONArray esArray=new JSONArray();
		//名称过滤
		String filterName=request.getParameter("name");
		if (filterName != null && !filterName.isEmpty()) {
			nodeTree = nodeTree.stream()
					.filter(r -> r.get(r.size()-1).getName().contains(filterName))
					.collect(Collectors.toList());
		}
			
		int nStartIndex = request.getParameter("page") != null  && request.getParameter("rows") != null ? ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows")) : 0;
		int nRowsCount = request.getParameter("rows") != null ?  Integer.parseInt(request.getParameter("rows")) : 999;

		//获取叶子节点列表
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< nodeTree.size(); ++i) {//过滤进行分页			
			JSONObject dataJson=new JSONObject();
			CommTree leafNode=nodeTree.get(i).get(nodeTree.get(i).size()-1);
			dataJson.put("id", leafNode.getId());
			dataJson.put("name", leafNode.getName());
			//查询题目数量
			dataJson.put("number", practiceDao.getQuestionCountByComm(leafNode.getId()));
			//获取收藏状态
			dataJson.put("isCollected",practiceDao.getCollectionStatus(leafNode.getId(), GlobalInfo.getUserInfo() ));

			this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, QuestionRepository.class.getName(), 
					 leafNode.getId() + GlobalInfo.getUserInfo()), 
					queryKey);

			this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), 
					"QuestionRepository" + leafNode.getId()), 
					queryKey);
			esArray.add(dataJson);			
		}
		treeJson.put("code", 200);
		treeJson.put("data", esArray);
		treeJson.put("records", nodeTree.size());
		treeJson.put("total", nodeTree.size() / nRowsCount + 1);
		return treeJson.toJSONString();
			
		}));
	}
	@Transactional
	public JSONObject collection(HttpServletRequest request) {
		
		CommTree type=dao.findById(request.getParameter("id"), CommTree.class);
		
		QuestionRepository qr = practiceDao.getQRepositoryByComm(GlobalInfo.getUserInfo(),type.getId());
		if(qr == null){
			 
			qr=new QuestionRepository();
			
			qr.setComm(type);

			qr.setEmployee(dao.findById(GlobalInfo.getUserInfo(),Employee.class));

			qr.setUpdateTime(new Timestamp(System.currentTimeMillis()).getTime());

			dao.save(qr);
		}
		
		JSONObject responseResult=new JSONObject();
		responseResult.put("code",200);
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, QuestionRepository.class.getName(), 
				qr.getComm().getId() +	GlobalInfo.getUserInfo()));
		//操作日志
		JSONArray logArray=new JSONArray();
		logArray.add("4000_16"+":"+qr.getName());
		this.trianWebServer.getMediator().addLog(GlobalInfo.getUserInfo(),"x_0246",logArray.toJSONString());
		return responseResult;
	}
	@Transactional
	public JSONObject disCollection(HttpServletRequest request) {
		JSONObject responseResult=new JSONObject();
		//取消收藏，可能前端传递为comm或questionRepository对象id
		String id=request.getParameter("id");
		QuestionRepository qr=dao.findById(id, QuestionRepository.class);
		if(qr==null) {
			qr=practiceDao.getQRepositoryByComm(GlobalInfo.getUserInfo(),id);
		}
		if(qr != null){

			//删除原来路径下的文件，路径下的文件若存在则删除
			if(qr.getImgServerPath() != null && !qr.getImgServerPath().isEmpty()){
				File sourceFile=new File(DistributionBaseMgr.download("").getPath(),qr.getImgServerPath());
				if(sourceFile.exists()){
					sourceFile.delete();
				}	
			}
			
			dao.delete(qr);
		}
		
		responseResult.put("code",200);
		
		String commid= qr != null ? qr.getComm().getId() : id;
		CommTree type=dao.findById(id, CommTree.class);

		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, 
				QuestionRepository.class.getName(), 
				commid+	GlobalInfo.getUserInfo()));
		//操作日志
		JSONArray logArray=new JSONArray();
		
		String name  =qr != null ? qr.getName() : type.getName();
		
		logArray.add("4000_16"+":"+name);
		this.trianWebServer.getMediator().addLog(GlobalInfo.getUserInfo(),"x_0247",logArray.toJSONString());
		
		return responseResult;
	}
	public JSONObject records(Practice practice) {
		
		JSONObject responseResult=new JSONObject();

		responseResult.put("last",practice.getCurrentIndex());
		responseResult.put("last_id",practice.getCurrentQuestion()!=null?practice.getCurrentQuestion().getId():null);
		responseResult.put("setting",practice.getSettings());
		responseResult.put("data", practiceRecord(practice).getJSONArray("data"));
		responseResult.put("code",200);
		
		return responseResult;
	}
	public JSONObject records(HttpServletRequest request) {
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"),GlobalInfo.getUserInfo());
		
		Practice practice=qr.getCurrentOrderPractice();
		
		String type=request.getParameter("type");
		if(type !=null){
			if(type.equals("forMockExam")){
				 practice=qr.getCurrentPractice();
			}else if(type.equals("forOrderExam")){
				 practice=qr.getCurrentOrderPractice();
			}else if(type.equals("forWrongExam")){
				 practice=qr.getCurrentMistakedPractices();
			}else if(type.equals("forCollectExam")){
				 practice=qr.getCurrentCollectedPractice();
			}else if(type.equals("forRandomExam")){
				 practice=qr.getCurrentRandomPractice();
			} else if (type.equals("forDailyExam")) {
				practice = qr.getCurrentDailyPractice();
			} else if (type.equals("forChallengeExam")) {
				practice = qr.getCurrentChallengePractice();
			} else if(type.equals("forClassifyExam")){
				
				String classifyType=request.getParameter("childrenType");
				ClassifyPractice classifyPractice= (ClassifyPractice)qr.getCurrentClassifyPractice();
				practice=classifyPractice.getCurrentChildPractice(classifyType);
				
			}else{
				 practice=qr.getCurrentOrderPractice();
			}
		}
		JSONObject responseResult=records(practice);
		
		return responseResult;
	}
	public JSONObject allList(HttpServletRequest request) {
		
		JSONObject responseResult=new JSONObject();
		
		String row=request.getParameter("pageSize");
		
		String page=request.getParameter("page");
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		List<Question> qs=practiceDao.getListQuestionByComm(qr.getComm().getId());
		
		Long total=practiceDao.getQuestionCountByComm(qr.getComm().getId());
		//题目与答案集合
		JSONArray data=new JSONArray();
		
		//答题情况
		JSONArray ansAry = new JSONArray();
		Map<String,Answer> ansIDsMap=new HashMap<String,Answer>();//记录答案项中题目的id
		for(Answer as : qr.getCurrentOrderPractice().getAnswers()){
			ansIDsMap.put(as.getQuestion().getId(),as);
			ansAry.add(as.getQuestion().getId());
		}	
		int nIndex=0;
		//需要分页查询
		for (Question q : qs) {
			
			JSONObject item=q.getJsonData();
			
			//顺序练习题目与答案的集合
 			if(ansIDsMap.containsKey(q.getId())){//添加问题的答案信息
				Answer asd=ansIDsMap.get(q.getId());
				asd.setAnswer(item);
				item.put("hasAnswer", true);
			}					
			
 			item.put("no", ++nIndex);
 			item.put("isCollected", qr.judgeQuestionCollectd(q));
			
			data.add(item);
		}
		responseResult.put("data", data);
		responseResult.put("total",total);
		responseResult.put("code",200);
		return responseResult;
	}
	//题目ids查询题目集合
	public JSONObject ids(HttpServletRequest request) {
		
		JSONObject responseResult=new JSONObject();
		//上传题目id进行查询
		JSONArray ids=JSONArray.parseArray(request.getParameter("ids"));
		List<Question> qs=new ArrayList<Question>();
		for (Object e : ids) {
			String id=e.toString();
			Question q=Question.createFromJsonData(
					
				JSON.parseObject(redisStringUtil.get(
				RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" +id),
				(dao)->{
					Question qq=dao.findById(id, Question.class);
					return qq.getJsonData().toString();
			})));
			qs.add(q);
		} 
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		//题目与答案集合
		JSONArray data=new JSONArray();
		//需要分页查询
		for (Question q : qs) {
			
			JSONObject item=q.getJsonData();
			item.put("isCollected", qr.judgeQuestionCollectd(q));
			data.add(item);
		}
		responseResult.put("data", data);
		responseResult.put("code",200);
		return responseResult;
	}
	public JSONObject allListTypeCount(HttpServletRequest request) {
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"),GlobalInfo.getUserInfo());

		List<Question> qs=practiceDao.getListQuestionByComm(qr.getComm().getId());//应放入二级缓存中
		
		JSONObject responseResult=practiceInfo(qs);
		
		responseResult.put("code",200);
		
		return responseResult;
	}
	//模拟考试
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject mockExam(HttpServletRequest request) {

		JSONObject responseResult=new JSONObject();

		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);

		List<ExaminationPaperSettingNode> es_Nodes = new ArrayList<>();

		//根据前台参数获取题目设置
		String paperSetting = request.getParameter("items");
		JSONArray paperItems = JSONObject.parseArray(paperSetting);

		int totolNumer=0;
		double totalScore=0;
		for (Object object : paperItems) {
			JSONObject s_json = (JSONObject) object;

			//数量为空不进行设置
			if(s_json.get("setNumber") == null || s_json.getString("setNumber").isEmpty()){
				continue;
			}
			
			ExaminationPaperSettingNode es_Node = new ExaminationPaperSettingNode();	
			
			int typeNum=s_json.getIntValue("setNumber");
			totolNumer +=typeNum;
			es_Node.setNumber(typeNum);
			es_Node.setQuestionType(s_json.getString("id"));
			es_Node.setQuestionText(s_json.getString("title"));
			if (s_json.getString("score") != null && !s_json.getString("score").isEmpty()) {
				es_Node.setScore(s_json.getDouble("score"));
			}
			es_Nodes.add(es_Node);
		}		

			//生成随机练习--耗时操作使用redis缓存题库总数
			List<Question> questionList=practiceDao.getRedisListQuestionByComm(qr.getComm().getId(),redisListUtil);

			//对练习题目进行分类
			Map<String, List<Question>> qsMap= questionList.stream().collect(Collectors.groupingBy(Question::getQuestionType));

			int questionNumber =  totolNumer;// 需要的题目数量
			
			List<Question> backList = new ArrayList<Question>();// 最终返回的题目集合

			for (ExaminationPaperSettingNode examinationPaperSettingNode : es_Nodes) {

				int typeNumber=examinationPaperSettingNode.getNumber();
				if(typeNumber <= 0){
					continue;
				}
				
				/*List<Question> qList = new ArrayList<Question>();// 满足条件的题目集合
				String qTypeIndex = examinationPaperSettingNode.getQuestionType();
				List<Question> pickedQuestionList = questionList.stream()
						.filter(x -> x.getQuestionType().equals(qTypeIndex))
						.collect(Collectors.toList());
				qList.addAll(pickedQuestionList);*/
				String qTypeIndex = examinationPaperSettingNode.getQuestionType();
				List<Question> qList =qsMap.get(qTypeIndex);
				
						
				//从集合中取出指定数量的集合
				if(typeNumber > qList.size()){//指定的集合数量不足
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1806")+"");
				}
				
				Random random = new Random();

				int backSum = 0;

				if (qList.size() >= typeNumber) {
					backSum = typeNumber;
				} else {
					backSum = qList.size();
				}
				for (int i = 0; i < backSum; i++) {
					//			随机数的范围为0-list.size()-1
					int target = random.nextInt(qList.size());

					Question cloneQuestion;
					try {
						cloneQuestion = qList.get(target).cloneQuestion(null,dao,false);//复制题目
						cloneQuestion.setScore(examinationPaperSettingNode.getScore());
						totalScore+=examinationPaperSettingNode.getScore();
						//填空需要给每个填空项赋值
						if(cloneQuestion.getQuestionType().equals(Question_Enum.FillQuestion.toString())){
						FillQuestion fQuestion=(FillQuestion) cloneQuestion;
							double perScore=fQuestion.getFillQuestionItemList().size() >0 ?
								examinationPaperSettingNode.getScore()/fQuestion.getFillQuestionItemList().size():0;
							for(FillQuestionItem item : fQuestion.getFillQuestionItemList()){
								item.setScore(perScore);
							}
						}
						
						cloneQuestion.setQuestionType_Enum(QuestionType_Enum.general);
						//设置当前题目缓存id为源id
						cloneQuestion.setId(qList.get(target).getId());
						
						//临时题目存放在redis中
						this.redisStringUtil.set(
								RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" +cloneQuestion.getId() ),
								
								cloneQuestion.getJsonData().toJSONString(),
								
								RedisUtilBase.ONEDAY);


						backList.add(cloneQuestion);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}			
					qList.remove(target);
				}
				
			}
			
			if (backList.size() < questionNumber) {

				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1806")+"");
			}			
			Practice proPractice=  qr.getCurrentPractice();
			if(proPractice != null){
				dao.delete(proPractice);
			}
			
			MockPractice mockPractice= new MockPractice();//生成新的模拟考试
			mockPractice.setExamSetting(paperSetting);
			System.out.println(new Timestamp(System.currentTimeMillis()));
			//题目集合放入缓存
			mockPractice.setCurrentQuestionListJsonData(redisListUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,MockPractice.class.getSimpleName(),mockPractice.getId()+ "_queryMockgetQuestionList" ), 
					(dao)->{
						
						List<String> list = new ArrayList<String>();
						
						for(Question iter : backList)
						{
							list.add(iter.getJsonData().toJSONString());
						}
						return list;
					}).toString());

			String time=request.getParameter("examTime");
			if( time != null && !time.isEmpty() ){
				mockPractice.setExamTime(Integer.parseInt(time));
			}
			mockPractice.setTotalScore(totalScore);
			mockPractice.setExamCanPause(Boolean.parseBoolean(request.getParameter("canStop")));
			mockPractice.setExamPass(request.getParameter("examPass")!=null?Float.parseFloat(request.getParameter("examPass")):0);
			mockPractice.setShowAnswer(request.getParameter("answerStatus")!=null?Boolean.parseBoolean(request.getParameter("answerStatus")):false);
			dao.save(mockPractice);
			qr.setCurrentPractice(mockPractice);
			
			responseResult.put("data","success");
			responseResult.put("code",200);
			return responseResult;
	}

	//错题集合
	public JSONObject wrong(HttpServletRequest request) {
		
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);
		Practice pr=qr.getCurrentMistakedPractices();
		JSONObject responseResult=practiceInfo(pr.getQuestionList().stream().collect(Collectors.toList()));
		
		return responseResult;
	}

	//随机练习
	public JSONObject random(HttpServletRequest request) {
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		List<Question> qs=practiceDao.getListQuestionByComm(qr.getComm().getId());
		
		//打乱题目顺序
		Collections.shuffle(qs);
		
		JSONObject responseResult=practiceInfo(qs);
		
		return responseResult;
	}

	public JSONObject collectedInfo(HttpServletRequest request) {
		
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);
		
		Practice pr=qr.getCurrentCollectedPractice();
		
		JSONObject responseResult=practiceInfo(pr.getQuestionList().stream().collect(Collectors.toList()));
		
		return responseResult;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject resultReport(HttpServletRequest request) throws Exception { 
		return  resultReportInner(request, dao.getSession());
	}

	public JSONObject queryRepositoryInfo(HttpServletRequest request) {
		
		JSONObject resultInfo=new JSONObject();
		resultInfo.put("code", 200);
		String nodeId=request.getParameter("id");
		CommTree leafNode= dao.findById(nodeId, CommTree.class);
		QuestionRepository qr=null;
		if(leafNode !=null){
			resultInfo.put("name", leafNode.getName());
			resultInfo.put("collectionNum",practiceDao.getCollectionNum(nodeId));//收藏人数
			//查询题目数量
			qr=practiceDao.getQRepositoryByComm(GlobalInfo.getUserInfo(),nodeId);//获取当前题库
			if(qr == null){//题库未被收藏，需要根据类别查询题目数量
				resultInfo.put("isCollected",practiceDao.getCollectionStatus(leafNode.getId(), GlobalInfo.getUserInfo()));
			}
		}else{//类别节点不存在，判断是否为题库类
			qr=dao.findById(nodeId, QuestionRepository.class);
			resultInfo.put("collectionNum",practiceDao.getCollectionNum(qr.getComm().getId()));//收藏人数
		}		
		resultInfo.put("number", practiceDao.getQuestionCountByComm(qr !=null ? qr.getComm().getId() : nodeId ));

		resultInfo.put("matchCorrentCount", GlobalInfo.getMatchPracticeCorrentCount());
		resultInfo.put("matchMemberCount", GlobalInfo.getMatchPracticeMemberCount());
		resultInfo.put("photo",qr.getEmployee().getPhotoPreviewUrl(request));
		
		if(qr !=null){
			resultInfo.put("repositoryId",qr.getId());
			resultInfo.put("name",qr.getName());//覆盖之前的name
			resultInfo.put("originName",qr.getComm().getName());//原本类型题目
			resultInfo.put("updateTime",qr.getUpdateTimeFormat());
			resultInfo.put("profile",qr.getProfile() != null ? qr.getProfile() : "");
			
			//获取收藏状态
			boolean isCollected=practiceDao.getCollectionStatus(qr.getComm().getId(), GlobalInfo.getUserInfo());
			resultInfo.put("isCollected",isCollected);
			if(isCollected){
				resultInfo.put("username",qr.getEmployee() != null ? qr.getEmployee().getName() : 1);//收藏人名
				
				int  currentIndex=qr.getCurrentOrderPractice() != null ? qr.getCurrentOrderPractice().getCurrentIndex() : 0;
				resultInfo.put("currentIndex",currentIndex);//顺序练习的答题索引
				resultInfo.put("mistakeQuesionNumber",  qr.getCurrentMistakedPractices() != null ? qr.getCurrentMistakedPractices().getQuestionList().size() : 0);//错题数量
				resultInfo.put("collectionQuestionNumber",qr.getCurrentCollectedPractice() != null ? qr.getCurrentCollectedPractice().getQuestionList().size() : 0);//收藏数量
				//练习id
				JSONObject mp=new JSONObject();
				mp.put("order",  qr.getCurrentOrderPractice() != null ? qr.getCurrentOrderPractice().getId() : "");
				mp.put("mistake",  qr.getCurrentMistakedPractices() != null ?qr.getCurrentMistakedPractices().getId(): "");
				mp.put("mockExam", qr.getCurrentPractice() != null ? qr.getCurrentPractice().getId(): "");
				mp.put("collected",  qr.getCurrentCollectedPractice() != null ?qr.getCurrentCollectedPractice().getId(): "");
				mp.put("dailyExam",  qr.getCurrentDailyPractice() != null ?qr.getCurrentDailyPractice().getId(): "");
				mp.put("challengeExam",  qr.getCurrentChallengePractice() != null ?qr.getCurrentChallengePractice().getId(): "");
				resultInfo.put("pids", mp);
				
				if (qr.getImgServerPath() != null && !qr.getImgServerPath().isEmpty()) {
					
//					String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
//			        	    +"://" + request.getServerName()//服务器地址 
//			        	    + ":" + CommonHelper.getServerPort(request) //端口号 
//			        	    + request.getContextPath() //应用名称，如果应用名称为
//			        	  ; //请求参数	       
//					String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+qr.getImgServerPath(); 
					String strTemp = DistributionBaseMgr.getPreViewUrl(request, qr.getImgServerPath()) ;
					resultInfo.put("fileUrl", strTemp);//文件URL地址
					resultInfo.put("filePath", qr.getImgServerPath());//文件相对路径
				}
			}				
			
		}
		
		return resultInfo;
	}

	public JSONObject collectRepository(HttpServletRequest request) {
		
		List<QuestionRepository> qr= new ArrayList<QuestionRepository>();
				
		Integer total  = practiceDao.getCollectQuestionResByUserId(GlobalInfo.getUserInfo(),request,qr);
		
		
//		String filterName=request.getParameter("name");
//		if (filterName != null && !filterName.isEmpty()) {
//			qr = qr.stream()
//					.filter(r -> r.getName().contains(filterName))
//					.collect(Collectors.toList());
//		}
		
//		qr.sort(Comparator.comparing(QuestionRepository::getUpdateTime).reversed());
		
		JSONObject responseResult=new JSONObject();
		JSONArray data=new JSONArray();
		
//		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< qr.size(); ++i) {//过滤ary，进行分页
		for (int i = 0;  i< qr.size(); ++i) {
			QuestionRepository q=qr.get(i);
			JSONObject item=new JSONObject();

			item.put("id", q.getId());
			item.put("name", q.getName());
			item.put("lastUpdate", q.getUpdateTimeFormat());
			item.put("qCount",practiceDao.getQuestionCountByComm(q.getComm().getId()));
			item.put("nodeid", q.getComm().getId());
			
			if (q.getImgServerPath() != null) {
				
				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
		        	    +"://" + request.getServerName()//服务器地址 
		        	    + ":" + CommonHelper.getServerPort(request) //端口号 
		        	    + request.getContextPath() //应用名称，如果应用名称为
		        	  ; //请求参数	       
				String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+q.getImgServerPath(); 
				
				item.put("imgUrl", str);//文件URL地址
				item.put("filePath", q.getImgServerPath());//文件相对路径
				
			}
			
			data.add(item);
		}
		responseResult.put("data",data);
		responseResult.put("total",total);
		responseResult.put("code",200);
		
		return responseResult;
	}
	
	//检查是否有未完成的且设置为可中断的模拟考试
	public JSONObject checkMock(HttpServletRequest request) {
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		JSONObject responseResult=new JSONObject();
		MockPractice practice= (MockPractice) qr.getCurrentPractice();
		boolean containHistory=false;

		if(qr != null &&  practice != null && ( practice.getPracticeStatus() ==null ||  practice.getPracticeStatus() == false ) &&
				 practice.getExamCanPause() !=null && practice.getExamCanPause() == true ){
			containHistory=true;
		}
		responseResult.put("canContinue",containHistory);
		responseResult.put("examTime",practice!=null?practice.getExamTime():0);
		responseResult.put("showAnswer",practice!=null && practice.getShowAnswer()!=null ?practice.getShowAnswer():false);
		responseResult.put("historySetting",practice != null  ? JSONArray.parseArray(practice.getExamSetting()) : null);
		responseResult.put("code",practice != null?200:201);

		return responseResult;
	}
	
	public JSONObject queryMockExam(HttpServletRequest request) {
	
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);

		MockPractice mockPractice=(MockPractice) qr.getCurrentPractice();
				
		JSONObject responseResult = new JSONObject();
		responseResult.put("answers",practiceRecord(mockPractice));
		//从redis中获取题目集合数据
		List<Question> questionList = new ArrayList<Question>();
		List<String> list =redisListUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,MockPractice.class.getSimpleName(),mockPractice.getId()+ "_queryMockgetQuestionList" ), (dao)->{
			if(mockPractice.getCurrentQuestionListJsonData()==null) {
				
				return new ArrayList<String>(); 
			}
			return JSONArray.parse(mockPractice.getCurrentQuestionListJsonData());
		});
		for(String iter : list)
		{
			JSONObject temp = JSON.parseObject(iter);
			questionList.add(  Question.createFromJsonData(temp) );
		}
		responseResult.put("info",practiceInfo(questionList));//题目数量类型等信息

		responseResult.put("passScore",mockPractice.getExamPass());
		responseResult.put("usetime",mockPractice.getUseTime());//单位秒
		responseResult.put("currentIndex", mockPractice.getCurrentIndex());
		responseResult.put("examinationTime", mockPractice.getExamRemainTime());
		responseResult.put("isSubmit", mockPractice.getPracticeStatus());
		responseResult.put("totalScore", mockPractice.getTotalScore());
		responseResult.put("showAnswer", mockPractice.getShowAnswer());
		responseResult.put("code",200);
		return responseResult;
	}

	
	@Transactional
	public JSONObject updateMockExamUseTime(HttpServletRequest request) {
		JSONObject responseResult=new JSONObject();
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);
		String useTimeStr=request.getParameter("time");
		if(qr != null && useTimeStr != null && !useTimeStr.isEmpty()){
			Integer useTime = Integer.parseInt(useTimeStr);
            MockPractice pra= (MockPractice) qr.getCurrentPractice();
            if(pra != null){
            	pra.setUseTime(pra.getUseTime() !=null ? pra.getUseTime()+useTime : useTime);
            }
		}		
 		responseResult.put("code",200);
		return responseResult;
	}


	//查询练习信息--题目分布，题目id集合等
	public JSONObject practiceInfo(List<Question> qs) {
		
		JSONObject responseResult=new JSONObject();
		
		Map<String, List<Question>> qsMap= qs.stream().collect(Collectors.groupingBy(Question::getQuestionType));
		//题目与答案集合
		JSONArray data=new JSONArray();
		JSONObject questionCountObj=new JSONObject();//记录各个题型，题目数量	
		JSONArray questionInfo=new JSONArray();//记录各个题型，题目数量	
		for (String c : qsMap.keySet()) {
			List<Question> quesionList=qsMap.get(c);
 			questionCountObj.put(c, quesionList != null ? quesionList.size() : 0);
			for (Question q : quesionList) {
				JSONObject item=new JSONObject();
				item.put("id",q.getId());
				item.put("type",q.getQuestionType());
				data.add(item);
			}
			questionInfo.add(c);
		}
		responseResult.put("totalScore", questionInfo);
		responseResult.put("questionInfo", questionInfo);
		responseResult.put("questionCountInfo", questionCountObj);
		responseResult.put("data", data);
		return responseResult;
	}
	//查询练习题目集合
	public JSONObject practiceQuestions(HttpServletRequest request) {
		
		return null;
	}
	//查询练习上一次记录
	public JSONObject practiceRecord(Practice ps) {
		
		JSONObject responseResult=new JSONObject();
		
		Set<Answer> answers=ps.getAnswers();
		//题目与答案集合
		JSONArray data=new JSONArray();
		double scoreGet=0;
		for (Answer q : answers) {
			
			JSONObject item=new JSONObject();
			
			item.put("id", q.getQuestion().getId());
			
			JSONObject temp = new JSONObject();
			
			q.setAnswer(temp);
			
			int status=0;
			if(temp.getBoolean("isRight") == true){
				
				status=1;
				if(temp.get("isPartRight") != null && temp.getBoolean("isPartRight") == true){
					
					status=3;
				}
			
			}else {
				status=2;
			}
			item.put("questiontype", q.getQuestion().getQuestionType());
			item.put("status",q.getQuestion().getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())?4:status);
			
			q.setAnswer(item);
			scoreGet+=q.getScore();
			data.add(item);
		}
		responseResult.put("data", data);
		responseResult.put("last_id", ps.getCurrentQuestion()!=null?ps.getCurrentQuestion().getId():null);
		responseResult.put("score", scoreGet);
		return responseResult;
	}
	//收藏题目。题目包含sourceid，这收藏题目sourceid对应的题目
	@Transactional
	public JSONObject collectQuestion(HttpServletRequest request) {
		JSONObject responseResult=new JSONObject();
		responseResult.put("data","success");
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);
		
		//模拟考试收藏时考虑缓存
		//缓存中获取题目
		String qid=request.getParameter("qid");
		Question question=Question.createFromJsonData(
				
				JSON.parseObject(redisStringUtil.get(
				RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" + qid),
				(dao)->{
					Question qq=dao.findById(qid, Question.class);
					return qq.getJsonData().toString();
			})));
		
 		if(qr != null && question != null ){
			Practice practice=qr.getCurrentCollectedPractice();
			if(practice == null){
				practice =new CollectedPractice();
			}		
			
			Set<Question> collectedQuestionList=practice.getQuestionList();
			
			Set<String> questionIdsSet=new HashSet<String>();//记录收藏集合中的题目id集合
			for(Question q:collectedQuestionList){
				questionIdsSet.add(q.getCloneSourceId());
			}
			
			if(question.getCloneSourceId() !=null){//包含sourceid
				Question sourceQuestion=dao.findById(question.getCloneSourceId(), Question.class);
				if(sourceQuestion !=null ){//sourceid存在，则添加sourceid对应的题目
					if(!questionIdsSet.contains(sourceQuestion.getId())){

						Question c_quesQuestion;
						try {
							c_quesQuestion = sourceQuestion.cloneQuestion(dao.getSession(),dao,true);
							c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);

							dao.save(c_quesQuestion);
							collectedQuestionList.add(c_quesQuestion);
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}						
					}else{//包含题库，则取消收藏题目
						for(Question q : collectedQuestionList){
							if(q.getCloneSourceId().equals(sourceQuestion.getId())){
								
								//取消收藏题库中改题目 
								Iterator <Answer> ite=practice.getAnswers().iterator();
								while(ite.hasNext()){
									Answer ans=ite.next();
									if(ans.getQuestion() != null && ans.getQuestion().equals(q)){
										ans.forceDelete();
										ans.setQuestion(null);
										dao.delete(ans);
										ite.remove();
									}
								}	
								
								
								practice.removeItem(q);
								q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
								break;
							}
						}	
					}	
				}else{//sourceid不存在，则添加当前的题目
					if(!questionIdsSet.contains(question.getId())){

						Question c_quesQuestion;
						try {
							c_quesQuestion = question.cloneQuestion(dao.getSession(),dao,true);
							c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);

							dao.save(c_quesQuestion);
							collectedQuestionList.add(c_quesQuestion);
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}	

					}else{//包含题库，则取消收藏题目
						for(Question q : collectedQuestionList){
							if(q.getCloneSourceId().equals(question.getId())){
								 
								//取消收藏题库中改题目 
								Iterator <Answer> ite=practice.getAnswers().iterator();
								while(ite.hasNext()){
									Answer ans=ite.next();
									if(ans.getQuestion() != null && ans.getQuestion().equals(q)){
										ans.forceDelete();
										ans.setQuestion(null);
										dao.delete(ans);
										ite.remove();
									}
								}	
								practice.removeItem(q);
								q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
								break;
							}
						}	
					}
				}
			}else{
				if(!questionIdsSet.contains(question.getId())){
					Question c_quesQuestion;
					try {
						c_quesQuestion = question.cloneQuestion(dao.getSession(),dao,true);
						c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
						dao.save(c_quesQuestion);
						collectedQuestionList.add(c_quesQuestion);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}	
				}else{//包含题库，则取消收藏题目
					for(Question q : collectedQuestionList){
						if(q.getCloneSourceId().equals(question.getId())){
							
							//取消收藏题库中改题目 
							Iterator <Answer> ite=practice.getAnswers().iterator();
							while(ite.hasNext()){
								Answer ans=ite.next();
								if(ans.getQuestion() != null && ans.getQuestion().equals(q)){
									ans.forceDelete();
									ans.setQuestion(null);
									dao.delete(ans);
									ite.remove();
								}
							}	
							practice.removeItem(q);
							q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
							break;
						}
					}	
				}
			}
			dao.saveOrUpdate(practice);
			qr.setCurrentCollectedPractice(practice);
		}else{
			responseResult.put("code","400");
		}		
 		responseResult.put("code",200);
		return responseResult;
	}
	//取消收藏题目。题目包含sourceid，则取消收藏题目sourceid对应的题目
	@Transactional
	public JSONObject discollectQuestion(HttpServletRequest request) {
		JSONObject responseResult=new JSONObject();
		responseResult.put("data","success");
		/*QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
 		Question question=dao.findById(request.getParameter("qid"), Question.class);
		if(qr != null && question != null ){
			
			Practice practice=qr.getCurrentCollectedPractice();
			if(practice == null){
				practice =new CollectedPractice();
			}		
			
			List<Question> collectedQuestionList=practice.getQuestionList();
			Set<String> questionIdsSet=new HashSet<String>();//记录收藏集合中的题目id集合
			for(Question q:collectedQuestionList){
				questionIdsSet.add(q.getCloneSourceId());
			}
			
			if(question.getCloneSourceId() !=null){
				Question sourceQuestion=dao.findById(question.getCloneSourceId(), Question.class);
				if(sourceQuestion !=null){
					if(questionIdsSet.contains(sourceQuestion.getId())){
		
						for(Question q : collectedQuestionList){
							if(q.getCloneSourceId().equals(sourceQuestion.getId())){
								collectedQuestionList.remove(q);
								q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
								break;
							}
						}			
					
					}else{
						
						if(questionIdsSet.contains(question.getId())){
							
							for(Question q : collectedQuestionList){
								if(q.getCloneSourceId().equals(question.getId())){
									collectedQuestionList.remove(q);
									q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
									break;
								}
							}	

						}
						
					}
				}else{
					if(questionIdsSet.contains(question.getId())){
										
						for(Question q : collectedQuestionList){
							if(q.getCloneSourceId().equals(question.getId())){
								collectedQuestionList.remove(q);
								q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
								break;
							}
						}	

					}
				}
			}else{
				if(questionIdsSet.contains(question.getId())){
					
					for(Question q : collectedQuestionList){
						if(q.getCloneSourceId().equals(question.getId())){
							collectedQuestionList.remove(q);
							q.forceDelete(null,dao);//收藏的题目都是复制而来，所以要删除题目
							break;
						}
					}	
				}
			}
			dao.saveOrUpdate(practice);
			qr.setCurrentCollectedPractice(practice);
		}else{
			responseResult.put("data","failed");
		}*/
		
		responseResult.put("code",200);
		return responseResult;
	}
	
	//提交全部题目
	@Transactional
	public JSONObject submitReport(HttpServletRequest request) throws Exception {
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		String type=request.getParameter("type");
		
		Practice practice=null;	
		if(type !=null && type.equals("forMockExam")){
			 practice=qr.getCurrentPractice();
		}else if(type !=null && type.equals("forOrderExam")){
			 practice=qr.getCurrentOrderPractice();
		}else if(type !=null && type.equals("forWrongExam")){
			 practice=qr.getCurrentMistakedPractices();
		}else if(type !=null && type.equals("forCollectExam")){
			 practice=qr.getCurrentCollectedPractice();
		}else if(type !=null && type.equals("forRandomExam")){
			 practice=qr.getCurrentRandomPractice();
		}else if(type !=null && type.equals("forClassifyExam")){
 			String classifyType=request.getParameter("childrenType");
			ClassifyPractice classifyPractice= (ClassifyPractice)qr.getCurrentClassifyPractice();
			practice=classifyPractice.getCurrentChildPractice(classifyType);
		} else if (type != null && type.equals("forDailyExam")) {
			practice = qr.getCurrentDailyPractice();
		} else if (type != null && type.equals("forChallengeExam")) {
			practice = qr.getCurrentChallengePractice();
		} else{
			 practice=qr.getCurrentPractice();
		}
		
		practice.setPracticeStatus(true);
		
		JSONObject responseResult=new JSONObject();
		
		String dataString = request.getParameter("data");

		JSONArray ary = JSONArray.parseArray(dataString);
		Set<Answer> answers=practice.getAnswers();

		String  currentIndexStr=request.getParameter("index");
		int currentIndex=currentIndexStr !=null && ! currentIndexStr.isEmpty() ? Integer.parseInt(currentIndexStr) : -1;
		Question currentQuestion =null;
		
		Practice mistakePractice =qr.getCurrentMistakedPractices();
		Set<Question> mistakeQuestionList=mistakePractice.getQuestionList();
		/*Set<String> questionIdsSet=new HashSet<String>();//记录题目的id集合
		for(Question q : mistakeQuestionList){
			questionIdsSet.add(q.getId());
			if(q.getCloneSourceId() != null && !q.getCloneSourceId().isEmpty()){
				questionIdsSet.add(q.getCloneSourceId());
			}
		}*/
		
		Map<String,Question> questionIdsMap=new HashMap<String,Question>();//记录题目的id集合和题目
		for(Question q : mistakeQuestionList){
			questionIdsMap.put(q.getId(),q);
			if(q.getCloneSourceId() != null && !q.getCloneSourceId().isEmpty()){
				questionIdsMap.put(q.getCloneSourceId(),q);
			}
		}
		
		//获取当前提交题目的最后一个已答的题目作为当前题目
		if(ary.size() > 0){

			JSONObject param= ary.getJSONObject(ary.size() -1);
			String id=param.getString("id");

			//缓存中获取题目
			Question qs=Question.createFromJsonData(
					
					JSON.parseObject(redisStringUtil.get(
					RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" +id),
					(dao)->{
						Question qq=dao.findById(id, Question.class);
						return qq.getJsonData().toString();
				})));
			//Question qs=dao.findById(id, Question.class);
			currentQuestion=qs;
		}
		 
		
 		for(int i=0;i< ary.size();i++){
			
			JSONObject param= ary.getJSONObject(i);
			
			String id=param.getString("id");
			//！从缓存取题目，题目内部克隆错误，重写了id可能导致不一致
			Question qs=Question.createFromJsonData(
					
					JSON.parseObject(redisStringUtil.get(
					RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" +id),
					(dao)->{
						Question qq=dao.findById(id, Question.class);
						return qq.getJsonData().toString();})));
			
//			if( i == currentIndex){
//				currentQuestion=qs;
//			}
 
			Answer answer=null;

			if(param !=null){

				for (Answer aw : answers) {
					if(aw.getQuestion().getId().equals(id)) {
						answer=aw;
					}
				}
				if(answer==null) {//只添加未提交的答案
					
					answer=qs.createAnswer(param, dao);
					
					practice.getAnswers().add(answer);
					
					answer.basicCalculate(dao);
					
					dao.save(answer);
					
					
					JSONObject temp = new JSONObject();
					
					answer.setAnswer(temp);
					
					boolean needAdd=false;//标识是否需要添加到错题集合中	

					//用json字符串代替题目实例
					if(qs!=null) {
						 //题目置空，从新赋值题目字符串
						 answer.setQuestion(null);
						 
						 answer.setQuestionJsonData(qs.getJsonData().toString());
					}
					
					if(needAdd){//添加到错题
						
						boolean needUpdate=false;
						Question targetQuestion=null;//待替换的问题
						Question copyTargetQuestion=null;//待替换的问题

						
						if( currentQuestion.getCloneSourceId() != null ){
							Question sourceQuestion=dao.findById(currentQuestion.getCloneSourceId(), Question.class);
							if(sourceQuestion != null){
								
								Question c_quesQuestion;
								c_quesQuestion = sourceQuestion.cloneQuestion(dao.getSession(),dao,true);
								c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
								dao.save(c_quesQuestion);
								
								if( !questionIdsMap.keySet().contains(sourceQuestion.getId())){						 
									mistakeQuestionList.add(c_quesQuestion);
								}else{//包含则更新问题
									
									if( !questionIdsMap.get(sourceQuestion.getId()).isEquals(sourceQuestion)){
										needUpdate=true;
										targetQuestion=sourceQuestion;
										copyTargetQuestion=c_quesQuestion;
									}						
									
								}					
								
							}else{//原sourceid不存在，则添加当前题目
								Question c_quesQuestion;
								 c_quesQuestion = currentQuestion.cloneQuestion(dao.getSession(),dao,true);
								 c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
								 dao.save(c_quesQuestion);
								
								if( !questionIdsMap.keySet().contains(currentQuestion.getId())){
									 mistakeQuestionList.add(c_quesQuestion);
								 }else{//包含则更新问题
									 if( !questionIdsMap.get(currentQuestion.getId()).isEquals(currentQuestion)){
										 needUpdate=true;
										 targetQuestion=currentQuestion;
										 copyTargetQuestion=c_quesQuestion;
									 }
								}
							}
						}else{
							
							 Question c_quesQuestion;
							 c_quesQuestion = currentQuestion.cloneQuestion(dao.getSession(),dao,true);
							 c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
							 dao.save(c_quesQuestion);
							
							if( !questionIdsMap.keySet().contains(currentQuestion.getId())){
								 mistakeQuestionList.add(c_quesQuestion);
							 }else{//包含则更新问题
								 if( !questionIdsMap.get(currentQuestion.getId()).isEquals(currentQuestion)){
									 needUpdate=true;
									 targetQuestion=currentQuestion;
									 copyTargetQuestion=c_quesQuestion;
								 }
							}
						} 
						
						if(needUpdate ) {//需要更新原始的题目
																	
							for (Answer ans : mistakePractice.getAnswers()) {
								if(ans.getQuestion() != null && (ans.getQuestion().getId() == targetQuestion.getId() || 
										(ans.getQuestion().getCloneSourceId()  != null && ans.getQuestion().getCloneSourceId() .equals(targetQuestion.getId()) ))){
									ans.forceDelete();
		 							ans.setQuestion(null);
									dao.delete(ans);
									mistakePractice.getAnswers().remove(ans);
								}
							}
							
							Question delQuestion=questionIdsMap.get(targetQuestion.getId());
								
							//移出错题集合
							mistakePractice.removeItem(delQuestion);
										
							Map<Question,Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
							map.remove(delQuestion);
														
							dao.delete(delQuestion);
							
							//添加更新的题目
							mistakePractice.getQuestionList().add(copyTargetQuestion);
							
							
						}
					}					
				}
			}
		}
		if(currentIndex != -1 && currentQuestion != null){
			practice.setCurrentIndex(currentIndex);
			practice.setCurrentQuestion(currentQuestion);
			
//			if(currentQuestion.getPracticesSet() == null){
//				currentQuestion.setPracticesSet(new HashSet<Practice>());
//			}
//			currentQuestion.getPracticesSet().add(practice);
//			dao.update(currentQuestion);
		}
		
		dao.update(practice);
		//统计并返回
		responseResult.put("result",practiceRecord(practice));
		responseResult.put("data", "success");
		responseResult.put("code", 200);
		return responseResult;
	}
	
	//清空练习记录
	@Transactional
	public JSONObject clearAnswers(HttpServletRequest request) {

		JSONObject responseResult=new JSONObject();
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		String type=request.getParameter("type");

		Practice practice=null;	
		if(type !=null && type.equals("forMockExam")){
			practice=qr.getCurrentPractice();
			MockPractice mockPractice=(MockPractice)practice;
			mockPractice.setUseTime(null);//重新计时
			//dao.update(mockPractice);
		}else if(type !=null && type.equals("forOrderExam")){
			practice=qr.getCurrentOrderPractice();
		}else if(type !=null && type.equals("forWrongExam")){
			practice=qr.getCurrentMistakedPractices();
		}else if(type !=null && type.equals("forCollectExam")){
			practice=qr.getCurrentCollectedPractice();
		}else if(type !=null && type.equals("forRandomExam")){
			 practice=qr.getCurrentRandomPractice();
		}else if(type !=null && type.equals("forClassifyExam")){
 			String classifyType=request.getParameter("childrenType");
			ClassifyPractice classifyPractice= (ClassifyPractice)qr.getCurrentClassifyPractice();
			practice=classifyPractice.getCurrentChildPractice(classifyType);
		} else if (type != null && type.equals("forDailyExam")) {
			practice = qr.getCurrentDailyPractice();
		} else if (type != null && type.equals("forChallengeExam")) {
			practice = qr.getCurrentChallengePractice();
		} else{
			practice=qr.getCurrentOrderPractice();
		}
		practice.setCurrentIndex(0);
//		if(practice.getCurrentQuestion() != null && practice.getCurrentQuestion().getPracticesSet() != null){
//			practice.getCurrentQuestion().getPracticesSet().remove(practice);
//			//dao.update(practice.getCurrentQuestion());
//		}
		practice.setCurrentQuestion(null);
		for (Answer answer : practice.getAnswers()) {
			
			answer.forceDelete();
			answer.setQuestion(null);
			dao.delete(answer);
		}
		practice.setPracticeStatus(false);
		practice.getAnswers().clear();
		practice.clear();
		//dao.update(practice);
		responseResult.put("data", "success");
		responseResult.put("code", 200);
		return responseResult;
	}
	
	//查询特定的题目列表(错题或收藏题目)
	public JSONObject queryTargetPractice(HttpServletRequest request) {
		JSONObject responseResult=new JSONObject();
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		String type=request.getParameter("type");

		Practice practice=null;	
		if(type !=null && type.equals("forWrongExam")){
			practice=qr.getCurrentMistakedPractices();
		}else if(type !=null && type.equals("forCollectExam")){
			practice=qr.getCurrentCollectedPractice();
		}else{
			practice=qr.getCurrentOrderPractice();
		}
						
		JSONArray ary = new JSONArray();

		int nIndex = 0;
		double totalScore = 0;

		//答题情况
		JSONArray ansAry = new JSONArray();
		Map<String,Answer> ansIDsMap=new HashMap<String,Answer>();//记录答案项中题目的id
		for(Answer as : practice.getAnswers()){
			ansIDsMap.put(as.getQuestion().getId(),as);
			ansAry.add(as.getQuestion().getId());
		}
		responseResult.put("anwersArray", ansAry);

		for (Question question : practice.getQuestionList()) {

			JSONObject temp = question.getJsonData();

			if(ansIDsMap.containsKey(question.getId())){//添加问题的答案信息
				Answer asd=ansIDsMap.get(question.getId());
				asd.setAnswer(temp);
				temp.put("hasAnswer", true);
			}					

			temp.put("no", ++nIndex);
			temp.put("fortype", "Examination");
			temp.put("isCollected", qr.judgeQuestionCollectd(question));

			ary.add(temp);
		}
		
		responseResult.put("currentIndex", practice.getCurrentIndex());
		responseResult.put("last_id", practice.getCurrentQuestion() != null ? practice.getCurrentQuestion().getId() : null);
		responseResult.put("_totalquestion", nIndex);
		responseResult.put("data", ary);
		responseResult.put("total",nIndex);		
		responseResult.put("code", 200);
		return responseResult;
	}
	
	//!仿真实训的增删改查############
	@Transactional
	public String insertSimPractice(HttpServletRequest request) {
		
		SimPractice sp=new SimPractice();
		
		sp.setName(request.getParameter("name"));
		
		sp.setProfile(request.getParameter("profile"));
		
		sp.setTaskId(request.getParameter("tid"));
		
		dao.save(sp);
		
		return "ok";
	}
	@Transactional
	public String delSimPractice(HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));

		for (int i = 0; i < ary.size(); ++i) {
			
			SimPractice sim=dao.findById(ary.getString(i), SimPractice.class);
			
			dao.delete(sim);
		}
		return "ok";
	}
	public JSONObject querySimPractice(HttpServletRequest request) {
		
		JSONObject responseResult=new JSONObject();
		
		JSONArray simArray=new JSONArray();
		
		String nameFilter=request.getParameter("name")!=null?request.getParameter("name"):"";
		
		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);
		
		List<String> oFitlerList = new ArrayList<String>();
		if(StringUtils.isNotBlank(nameFilter)){
			oFitlerList.add(" Q.name like \'%"+nameFilter+"%\' ");
		}
		List<SimPractice> sps=dao.findByHQL(dao.getSession(),"from SimPractice as Q "+ TableHelper.buildfilter(oFitlerList, true),SimPractice.class,nStartIndex,nRowsCount);
		int nTotalCount =  Integer.valueOf( dao.findCountByHQL("select count(*) from  SimPractice as Q "+ TableHelper.buildfilter(oFitlerList, true)).toString());		
		
		for (SimPractice simPractice : sps) {
			
			JSONObject item=new JSONObject();
			
			item.put("id", simPractice.getId());
			
			item.put("name", simPractice.getName());
			
			item.put("taskId", simPractice.getTaskId());
			
			simArray.add(simPractice);
		}
		responseResult.put("code", 200);
		responseResult.put("data", simArray);
		responseResult.put("total", nTotalCount);
		return responseResult;
	}
	public JSONObject openSimPractice(HttpServletRequest request) {
		
		JSONObject publishParam=new JSONObject();
		publishParam.put("courseid","common");
		publishParam.put("taskid",request.getParameter("taskid"));
		publishParam.put("examTime", 24*60*60*1000);
		publishParam.put("passaigo", 60);
		JSONObject responseResult=null;
		try {
			JSONObject result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/publishExamTask", publishParam, false);
			
			publishParam.put("examId", result.get("examid"));
			publishParam.put("type", "0");
			publishParam.put("userID",GlobalInfo.getUserInfo());
			result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/startupApplication", publishParam, false);
			
			responseResult=result;
		} catch (Exception e) {
			
			throw e;
		}
		return responseResult;
	}
	
	public Boolean filterNodes(HttpServletRequest request,Set<CommTree> nodes){
		//权限范围过滤	
		if(request.getParameter("authcode") != null  )
		{			
			JSONObject ret =CommonHelper.createAuthorityFilterByCode(request.getParameter("authcode"),this.trianWebServer.getMediator(), "E");		 	
			if(!ret.containsKey(Authority.isaddmin))
			{ 		
				 Employee emp=dao.findById(GlobalInfo.getUserInfo(), Employee.class);
				 List<Authority_Question_Repo> repo=dao.findByHQL("from Authority_Question_Repo as E where "+ret.getString("cmd"), Authority_Question_Repo.class);
				 	//序列化之后，对象id改变，入参错误
//				 	Set<CommTree> ns=repo.stream().map(x->x.getQuestionRepo()).collect(Collectors.toSet());
//				 	nodes.addAll(ns);
					for (Authority_Question_Repo ar : repo) {
//						if(ar.getExtended()) {
//							//包含子题库
//							List<CommTree> nodeCommTrees=new ArrayList<CommTree>();
//							ar.getQuestionRepo().getAllChildrenList(nodeCommTrees);
//							nodes.addAll(nodeCommTrees);
//						}else{
//							nodes.add(ar.getQuestionRepo());
//						};
						//如果包含职位则进行过滤
						if(ar.getWorkouts()==null||ar.getWorkouts().size()==0||ar.getWorkouts().contains(emp.getQuarters())) {
							nodes.add(ar.getQuestionRepo());
						}

				  }
				return false;
			}
		}
		return true;
	}
	public JSONObject queryPracticeTree(HttpServletRequest request) {
		//todo 未进行分页，内部状态为sql查询性能差劲，若要过滤状态则需要全量查询
		CommTree oRoot = dao.findById(TrainWebServer.ExamQuestionTypeGID, CommTree.class);
		String filterName=request.getParameter("name");
		//权限范围过滤
		Set<CommTree> nodes=new HashSet<CommTree>();
		Boolean pass=filterNodes(request,nodes);

		if(!pass&&nodes.size()==0) {
			return new JSONObject();
		}
		if(nodes.size()>0) {
			//过滤叶子节点
			JSONObject treeNode=oRoot.getTree(false, filterName, dao ,nodes);
			
			return treeNode;
		}
		return oRoot.getTree(false, filterName, dao);
	}
	@Transactional
	public void settingPractice(HttpServletRequest request) {
		QuestionRepository qr=dao.findById(request.getParameter("id"), QuestionRepository.class);
		
		Practice practice=qr.getPracticeByType(request.getParameter("type"));
		practice.setAutoStep(Boolean.parseBoolean(request.getParameter("autoStep")));
		practice.setShowAnswer(Boolean.parseBoolean(request.getParameter("showAnswer")));
		practice.updateSetting(request.getParameterMap());
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject savePracticeBasic(HttpServletRequest request, MultipartFile fromFile) {
				 		
 		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		if(qr == null){
			return OperResult.CreateResult(OperResult.Failed);
		}
		
 		String name=request.getParameter("name");

		if(name != null && !name.isEmpty()){
			qr.setName(name);
		}
		
		String profile=request.getParameter("profile");

		if(profile != null && !profile.isEmpty()){
			qr.setProfile(profile);
		}else{
			qr.setProfile("");
		}
		
		
		if(fromFile!=null) {

			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadQuestionBaseHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(qr.getImgServerPath() != null && !qr.getImgServerPath().isEmpty()){
					File sourceFile=new File(DistributionBaseMgr.download("").getPath(),qr.getImgServerPath());
					if(sourceFile.exists()){
						sourceFile.delete();
					}	
				}	
				qr.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}else{
			
			boolean showImage=request.getParameter("showImage") !=null && !request.getParameter("showImage").isEmpty() ?
					Boolean.parseBoolean(request.getParameter("showImage")) : false;//是否显示图片
						
			//未上传文件，图片无显示则删除原来文件
			if( !showImage &&qr.getImgServerPath() != null && !qr.getImgServerPath().isEmpty()){
				File sourceFile=new File(DistributionBaseMgr.download("").getPath(),qr.getImgServerPath());
				if(sourceFile.exists()){
					sourceFile.delete();
				}	
				qr.setImgServerPath("");
			}	
		}
		
		dao.update(qr);
				
		return OperResult.CreateResult(OperResult.Success);
	}
	
	//删除（错题集或者收藏集中）所有题目
	@Transactional
	public JSONObject clearQuestionsInPractice(HttpServletRequest request) {

		JSONObject responseResult=new JSONObject();
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		String type=request.getParameter("type");

		Practice practice=null;	
		
		if(type !=null && type.equals("forWrongExam")){
			practice=qr.getCurrentMistakedPractices();
		}else if(type !=null && type.equals("forCollectExam")){
			practice=qr.getCurrentCollectedPractice();
		}
		
		if(practice == null){
			responseResult.put("data", "fail");
			responseResult.put("code", 400);
			return responseResult;
		}
		
		
		practice.setCurrentIndex(0);
//		if(practice.getCurrentQuestion() != null && practice.getCurrentQuestion().getPracticesSet() != null){
//			practice.getCurrentQuestion().getPracticesSet().remove(practice);
//			dao.update(practice.getCurrentQuestion());
//		}
		practice.setCurrentQuestion(null);
		
		for (Answer answer : practice.getAnswers()) {
			
			answer.forceDelete();
			answer.setQuestion(null);
			dao.delete(answer);
		}
 		practice.getAnswers().clear();
 		
		practice.clear();	
		
		if(type !=null && type.equals("forWrongExam")){//错题集要删除map的绑定
			Map<Question,Integer> map=((mistakedPractice)practice).getQuestionCount();
			map.clear();
		}
		
		//移除题目
		practice.getQuestionList().clear();
	
		for(Question qs :practice.getQuestionList()){
			dao.delete(qs);
		}
		
		
		dao.update(practice);
		responseResult.put("data", "success");
		responseResult.put("code", 200);
		return responseResult;
	}
	
	//判断题库对应的练习是否存在，不存在则创建该练习
	@Transactional
	public JSONObject isPracticeExist(HttpServletRequest request) {

		JSONObject responseResult=new JSONObject();
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		String type=request.getParameter("type");
		
		if(type !=null){
			if(type.equals("forMockExam")){
				Practice practice=qr.getCurrentPractice();
				if(practice == null){
					qr.setCurrentPractice(new MockPractice());
					dao.update(qr);
				}
				
			}else if(type.equals("forOrderExam")){
				Practice practice=qr.getCurrentOrderPractice();
				if(practice == null){
					qr.setCurrentOrderPractice(new orderPractice());
					dao.update(qr);
				}
				
			}else if(type.equals("forWrongExam")){
				Practice practice=qr.getCurrentMistakedPractices();
				if(practice == null){
					qr.setCurrentMistakedPractices(new mistakedPractice());
					dao.update(qr);
				}
			}else if(type.equals("forCollectExam")){
				Practice practice=qr.getCurrentCollectedPractice();
				if(practice == null){
					qr.setCurrentCollectedPractice(new CollectedPractice());
					dao.update(qr);
				}
			}else if(type.equals("forRandomExam")){
				Practice practice=qr.getCurrentRandomPractice();
				if(practice == null){
					qr.setCurrentRandomPractice(new RandomPractice());
					dao.update(qr);
				}
			}else if(type.equals("forClassifyExam")){
				Practice practice=qr.getCurrentClassifyPractice();
				if(practice == null){
					qr.setCurrentClassifyPractice(new ClassifyPractice());	
					dao.update(qr);
				}
				
 				ClassifyPractice classifyPractice= (ClassifyPractice)qr.getCurrentClassifyPractice();
  				if(classifyPractice.initCurrentChildPractice()){
					dao.update(qr);
				}
				
			} else if (type.equals("forDailyExam")) {
				Practice practice = qr.getCurrentDailyPractice();
				if (practice == null) {
					qr.setCurrentDailyPractice(new DailyPractice());
					dao.update(qr);
				}
			} else if (type.equals("forChallengeExam")) {
				Practice practice = qr.getCurrentChallengePractice();
				if (practice == null) {
					qr.setCurrentChallengePractice(new ChallengePractice());
					dao.update(qr);
				}
			}
		}
		
		responseResult.put("data", "success");
		responseResult.put("code", 200);
		
		return responseResult;
	}
	
	@Transactional
	public JSONObject queryTargetTypeQuestionList(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
 
		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);

		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());		
		
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("Q.questionType_Enum=1");
		oFitlerList.add("Q.questionCommType.id=\'"+qr.getComm().getId()+"\'");
		oFitlerList.add("Q.hasRefOtherQuestion=0");
			
		String filterType=request.getParameter("type");
		if(filterType!=null && !filterType.equals("-1") && !filterType.isEmpty() &&   !filterType.equals("all")) {
			{	 
				oFitlerList.add("Q.class=" + filterType);				
			}
		}
		String name=request.getParameter("name");
		if(name!=null &&	!name.isEmpty()) {
			oFitlerList.add("Q.titleforseach like \'%" + name  +"%\'");
		}
		
		
		String order="";
 
		List<Question> questionList = dao.findByHQL("from Question as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Question.class,nStartIndex , nRowsCount);
		int nTotalCount =  Integer.valueOf( dao.findCountByHQL("select count(*) from  Question as Q  " + TableHelper.buildfilter(oFitlerList, true)).toString());	 
	
		for (	Question question : questionList) {
			DataRow oRow = oTable.newRow();

			if (question == null) {
				continue;
			}
			oRow.setValue("id", question.getId());
			oRow.setValue("type", question.getTypeText());
			oRow.setValue("name", question.getTitleforseach());
			oRow.setValue("code", question.getCode());
			oRow.setValue("data", question.getJsonData());
			
			/*oRow.setValue("topic", question.getTopic());
		 
			oRow.setValue("qttype",  question.getQuestionCommType() != null ? question.getQuestionCommType().getName() :"");
			oRow.setValue("tag",  question.getTagsText());
			oRow.setValue("difficult", question.getDifficult()!=null?question.getDifficult().toString():"");*/
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);	
	}
	
	public JSONObject classify(HttpServletRequest request) {
		QuestionRepository qr=dao.findById(request.getParameter("id"),QuestionRepository.class);
		
 		String classifyType=request.getParameter("childrenType");
 		
 		String questionClassType="";
 		
 		if(classifyType.equals("selectquestionexam")){
 			questionClassType="SingleSelectQuestion";
 		}else if(classifyType.equals("mulselectquestionexam")){
 			questionClassType="MultSelectQuestion";
 		}else if(classifyType.equals("judgequestionexam")){
 			questionClassType="JudgeQuestion";
 		}else if(classifyType.equals("fillquestionexam")){
 			questionClassType="FillQuestion";
 		}else if(classifyType.equals("essayquestionexam")){
 			questionClassType="EssayQuestion";
 		}
  		
		List<Question> questionList=practiceDao.getListTargetTypeQuestionByComm(qr.getComm().getId(), questionClassType);		
		
		JSONObject responseResult=practiceInfo(questionList);
		
		return responseResult;
	}
	
	public JSONObject getOrderPracticeRealIndex(HttpServletRequest request) {
		
		JSONObject resultInfo=new JSONObject();
		resultInfo.put("code", 200);
		String nodeId=request.getParameter("id");
		CommTree leafNode= dao.findById(nodeId, CommTree.class);
		QuestionRepository qr=null;
		if(leafNode !=null){
 			//查询题目数量
			qr=practiceDao.getQRepositoryByComm(GlobalInfo.getUserInfo(),nodeId);//获取当前题库
		}else{//类别节点不存在，判断是否为题库类
			qr=dao.findById(nodeId, QuestionRepository.class);
		}		
		if(qr !=null){
			//获取收藏状态
			boolean isCollected=practiceDao.getCollectionStatus(qr.getComm().getId(), GlobalInfo.getUserInfo());
 			if(isCollected){
				int  currentIndex=qr.getCurrentOrderPractice() != null ? ((orderPractice) (qr.getCurrentOrderPractice())).getCurrentRealIndex(practiceDao,qr.getComm().getId()) : 0;
				resultInfo.put("currentIndex",currentIndex);//顺序练习的答题索引
			}				
			
		}
		
		return resultInfo;
	}

	/**
	 * 随机生成题目
	 * @param questionList
	 * @return
	 */
	public Question generateRandomQuestion(List<Question> questionList) {

		//打乱题目顺序，随机获取第一个题目
		Collections.shuffle(questionList);
		return questionList.get(0);
	}

	/**
	 * 每日一题
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject oneQuestionPerDay(HttpServletRequest request) {
		QuestionRepository questionRepository = practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		List<Question> questionList = practiceDao.getListQuestionByComm(questionRepository.getComm().getId());
		if (questionList.isEmpty()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1806"));
		}
		DailyPractice dailyPractice = (DailyPractice) questionRepository.getCurrentDailyPractice();
		if (dailyPractice == null) {
			// 历史数据
			dailyPractice = new DailyPractice();
			dailyPractice.setPracticeTime(new Date());
			dailyPractice.getQuestionSet().add(generateRandomQuestion(questionList));
			dao.save(dailyPractice);
		}
		if (dailyPractice.getQuestionSet().isEmpty() || !CommonHelper.comparamIsSameDay(dailyPractice.getPracticeTime(), new Date())) {
			// 不是当天时间
			dailyPractice.setPracticeTime(new Date());
			dailyPractice.getQuestionSet().clear();
			dailyPractice.getQuestionSet().add(generateRandomQuestion(questionList));
			dao.update(dailyPractice);
		}

		return practiceInfo(new ArrayList<Question>(dailyPractice.getQuestionSet()));
	}

	/**
	 * 题库添加或编辑关卡
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditChallengeConfig(HttpServletRequest request) {
		//general or specific
		String type = StringUtils.isNotEmpty(request.getParameter("type")) ? request.getParameter("type") : "general";
		ChallengeBank bank = new ChallengeBank();
		if(type.equals("general")){
			List<ChallengeBank> bankList = dao.findByHQL("from ChallengeBank as E where E.type = 0 ", ChallengeBank.class);
			if(bankList == null || bankList.size() == 0){
				bank = new ChallengeBank();
				bank.setType(ChallengeBankType_enum.general);
				bank.setTree(null);
				dao.save(bank);
			}else{
				bank = bankList.get(0);
			}
		}else{
			
			List<ChallengeBank> bankList = dao.findByHQL("from ChallengeBank as E where E.type = 1  and  E.tree.id = \'"+request.getParameter("questionRepositoryId")+"\' ", ChallengeBank.class);
			if(bankList == null || bankList.size() == 0){
				bank = new ChallengeBank();
				bank.setType(ChallengeBankType_enum.special);
				List<CommTree> treeList = dao.findByHQL("from CommTree as E where E.id = \'"+request.getParameter("questionRepositoryId")+"\' ", CommTree.class);
				if(treeList == null || treeList.size() == 0){
					return OperResult.CreateResult(OperResult.Failed); 
				}
				bank.setTree(treeList.get(0));
				dao.save(bank);
			}else{
				bank = bankList.get(0);
			}
			
		}
		
		 ChallengeConfig challengeConfig = null;
		if (StringUtils.isNotBlank(request.getParameter("uid"))) {
			challengeConfig = dao.findById(request.getParameter("uid"), ChallengeConfig.class);
		} else {
			challengeConfig = new ChallengeConfig();
			challengeConfig.setOwner(bank);
			dao.save(challengeConfig);
			bank.getConfigList().add(challengeConfig);
 		}
		challengeConfig.setName(request.getParameter("name"));
		challengeConfig.setLimitTime(Double.parseDouble(request.getParameter("limitTime")));
		challengeConfig.setCorrectNumber(Integer.parseInt(request.getParameter("correctNumber")));
		challengeConfig.setChallengeTime(Integer.parseInt(request.getParameter("challengeTime")));
		if (StringUtils.isNotBlank(request.getParameter("remark"))) {
			challengeConfig.setRemark(request.getParameter("remark"));
		} else {
			challengeConfig.setRemark("");
		}

		return OperResult.CreateResult(OperResult.Success, challengeConfig.getId());
	}

	/**
	 * 查询题库关卡
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryChallengeConfig(HttpServletRequest request) {
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		
		String type = StringUtils.isNotEmpty(request.getParameter("type")) ? request.getParameter("type") : "general";
		List<String> oFillterList = new ArrayList<String>();
		oFillterList.add("(E.isDeleted is null or E.isDeleted = 0)");
		oFillterList.add("E.owner is not null");
		
		if(type.equals("general")){
			oFillterList.add("E.owner.type = 0");
		}else{
			oFillterList.add("E.owner.type = 1");
		}
		
		if(StringUtils.isNotEmpty(request.getParameter("ename")) ){
			oFillterList.add("E.owner.tree.name like \'%"+request.getParameter("ename")+"%\'");
		}
		
		if(StringUtils.isNotEmpty(request.getParameter("cname")) ){
			oFillterList.add("E.name like \'%"+request.getParameter("cname")+"%\'");
		}
		
		String order = "order by E.owner.id  desc , E.createTime  asc";
		
		List<ChallengeConfig> configList = dao.findByHQL("from ChallengeConfig as E "+ TableHelper.buildfilter(oFillterList, true) +order, ChallengeConfig.class,	startIndex, rows);
		Object totalStr = dao.findCountByHQL("select count(*) from ChallengeConfig  as E  " + TableHelper.buildfilter(oFillterList, true) );
		int total = totalStr != null ?  Integer.parseInt(totalStr.toString()) : 0;

		DataTable oTable = TableHelper.CreateTable(request);
		for(ChallengeConfig config : configList){
			
			DataRow dataRow = oTable.newRow();
			ChallengeBank bank = config.getOwner();
			dataRow.setValue("id", config.getId());
			dataRow.setValue("challengeConfigId", config.getId());
			dataRow.setValue("questionRepositoryName",bank.getTree() != null ? bank.getTree().getName() : "");
			dataRow.setValue("questionRepositoryId", bank.getTree() != null ? bank.getTree().getId() : "");
			dataRow.setValue("name", config.getName());
			dataRow.setValue("limitTime", config.getLimitTime());
			dataRow.setValue("correctNumber", config.getCorrectNumber());
			dataRow.setValue("challengeTime", config.getChallengeTime());
			dataRow.setValue("remark",config.getRemark());
			
			oTable.addRow(dataRow);
		}		

		return TableHelper.createJsonFromTable(request, oTable, total);
	}

	/**
	 * 删除题库关卡
	 * @param request
	 * @return
	 */
	public JSONObject deleteChallengeConfig(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			JSONArray ids = JSONArray.parseArray(request.getParameter("id"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				
//				List<ChallengeInfo> challengeInfoList = dao.findByHQL(session, "from ChallengeInfo as E where E.challengeConfig.id = \'"+id+"\'", ChallengeInfo.class);
//				if(challengeInfoList.size() > 0){
//					return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1825"));
//				}
				
				ChallengeConfig challengeConfig = dao.findById(session, id, ChallengeConfig.class);
				if (challengeConfig.getIsDeleted()) {
					return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0830") + ": " + challengeConfig.getName() + LangHelper.getMessage("x_0829"));
				}
				challengeConfig.setIsDeleted(true);
//				if (challengeConfig.getOwner() != null) {
//					challengeConfig.getOwner().getConfigList().remove(challengeConfig);
//					challengeConfig.setOwner(null);
//				}
//				dao.delete(session, challengeConfig);
			}

			try {
				transaction.commit();
			} catch (Exception e) {
				e.printStackTrace();
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_682"));
			}
		}

		return OperResult.onlyCreateResult(OperResult.Success,"");
	}

	/**
	 * 获取闯关信息
	 * @param request
	 * @return
	 */
	public JSONObject getChallengeInfo(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		QuestionRepository questionRepository = practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		ChallengePractice challengePractice = (ChallengePractice) questionRepository.getCurrentChallengePractice();
		Map<String, ChallengeInfo> map = new HashMap<>();
		for (ChallengeInfo challengeInfo : challengePractice.getChallengeInfoList()) {
			map.put(challengeInfo.getChallengeConfig().getId(), challengeInfo);
		}
		JSONArray data = new JSONArray();
		for (ChallengeConfig challengeConfig : questionRepository.getChallengeConfigList(dao,dao.getSession())) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("id", challengeConfig.getId());
			jsonObject.put("name", challengeConfig.getName());
			jsonObject.put("limitTime", challengeConfig.getLimitTime());
			jsonObject.put("correctNumber", challengeConfig.getCorrectNumber());
			jsonObject.put("challengeTime", challengeConfig.getChallengeTime());
			jsonObject.put("remark", challengeConfig.getRemark() != null ? challengeConfig.getRemark() : "");
			if (map.containsKey(challengeConfig.getId())) {
				jsonObject.put("pass", map.get(challengeConfig.getId()).getPass());
				if (challengeConfig.getChallengeTime() != 0) {
					jsonObject.put("remainChallengeTime", challengeConfig.getChallengeTime() - map.get(challengeConfig.getId()).getChallengeTime());
				} else {
					jsonObject.put("remainChallengeTime", 0);
				}
			} else {
				jsonObject.put("pass", false);
				jsonObject.put("remainChallengeTime", challengeConfig.getChallengeTime());
			}
			data.add(jsonObject);
		}
		
		List<Question> questionList=practiceDao.getRedisListQuestionByComm(questionRepository.getComm().getId(),redisListUtil);
		// 过滤问答题
		List<Question> questionSortList = questionList.stream().filter( question -> !question.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())).collect(Collectors.toList());
		resultObj.put("totalQuestionSize", questionSortList.size());
		resultObj.put("data", data);

		return resultObj;
	}

	/**
	 * 从题目集合中随机获取n个不同题目
	 * @param questionList 题目集合
	 * @param n 获取的题目数量
	 * @return
	 */
	public List<Question> getRandomQuestion(List<Question> questionList, int n) {
		List<Question> randomList = new ArrayList<Question>();
		Random random = new Random();
		if(questionList.size() >= n){
			while (randomList.size() < n) {
				int randomIndex = random.nextInt(questionList.size());
				Question randomQuestion = questionList.get(randomIndex);
				if (!randomList.contains(randomQuestion)) {
					randomList.add(randomQuestion);
				}
			}
		}
		return randomList;
	}

	/**
	 * 闯关答题
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject challenge(HttpServletRequest request) {
		QuestionRepository questionRepository = practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		List<Question> questionList = practiceDao.getListQuestionByComm(questionRepository.getComm().getId());
		if (questionList.isEmpty()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1806"));
		}
		ChallengePractice challengePractice = (ChallengePractice) questionRepository.getCurrentChallengePractice();
		// 当前进入关卡
		String configId = request.getParameter("configId");
		ChallengeConfig challengeConfig = dao.findById(configId, ChallengeConfig.class);
		ChallengeInfo challengeInfo;
		//是否需要更新挑战次数
		boolean updateChanllengeTimes = true;
		if (challengePractice.getChallengeInfoList() == null || challengePractice.getChallengeInfoList().isEmpty()) {
			challengeInfo = new ChallengeInfo();
			// 第一关
			challengeInfo.setChallengeConfig(challengeConfig);
			dao.save(challengeInfo);
			challengePractice.getChallengeInfoList().add(challengeInfo);
		} else {
			Map<String, ChallengeInfo> map = new HashMap<>();
			for (ChallengeInfo existInfo : challengePractice.getChallengeInfoList()) {
				map.put(existInfo.getChallengeConfig().getId(), existInfo);
			}
			if (!map.containsKey(configId)) {
				// 没有当前关卡的记录
				challengeInfo = new ChallengeInfo();
				challengeInfo.setChallengeConfig(challengeConfig);
				dao.save(challengeInfo);
				challengePractice.getChallengeInfoList().add(challengeInfo);
			} else {
				// 存在当前关卡记录
				challengeInfo = map.get(configId);				
				if (challengeInfo.getPass()) {//已通关，不再更新挑战次数
					updateChanllengeTimes = false;				
				}
				//情况之前的关卡记录，否则会影响新一次挑战的判断
				challengeInfo.setAnswerList(new ArrayList<Answer>());
				challengeInfo.setIsTimeOut(false);
				dao.update(challengeInfo);
			}
		}
		if(updateChanllengeTimes){
			// 挑战次数+1
			int challengeTime = challengeInfo.getChallengeTime();
			challengeInfo.setChallengeTime(challengeTime + 1);
			dao.update(challengeInfo);
		}
		
		// 获取题库集合的副本，避免影响原集合题目顺序
		// 过滤问答题
		List<Question> questionSortList = questionList.stream().filter(
				question -> !question.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())).collect(Collectors.toList());
		// 打乱题目顺序
		Collections.shuffle(questionSortList);
		
		return practiceInfo(questionSortList);
	}
	 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject resultReportInner(HttpServletRequest request, Session session) throws Exception {

		QuestionRepository qr=practiceDao.findQRepositoryById(session,request.getParameter("id"), GlobalInfo.getUserInfo());

		String type=request.getParameter("type");

		Practice practice=null;
		if(type !=null && type.equals("forMockExam")){
			practice=qr.getCurrentPractice();
		}else if(type !=null && type.equals("forOrderExam")){
			practice=qr.getCurrentOrderPractice();
		}else if(type !=null && type.equals("forWrongExam")){
			practice=qr.getCurrentMistakedPractices();
		}else if(type !=null && type.equals("forCollectExam")){
			practice=qr.getCurrentCollectedPractice();
		}else if(type !=null && type.equals("forRandomExam")){
			practice=qr.getCurrentRandomPractice();
		}else if(type !=null && type.equals("forClassifyExam")){
			String classifyType=request.getParameter("childrenType");
			ClassifyPractice classifyPractice= (ClassifyPractice)qr.getCurrentClassifyPractice();
			practice=classifyPractice.getCurrentChildPractice(classifyType);
		} else if (type != null && type.equals("forDailyExam")) {
			practice = qr.getCurrentDailyPractice();
		} else if (type != null && type.equals("forChallengeExam")) {
			practice = qr.getCurrentChallengePractice();
		} else if (type != null && type.equals("forMatchExam")) {
			practice = qr.getCurrentMatchPractice();
		} else{
			practice=qr.getCurrentOrderPractice();
		}

		Practice mistakePractice =qr.getCurrentMistakedPractices();

		Set<Question> mistakeQuestionList=mistakePractice.getQuestionList();

		Map<String,Question> questionIdsMap=new HashMap<String,Question>();//记录题目的id集合和题目

		for(Question q : mistakeQuestionList){

			questionIdsMap.put(q.getId(),q);

			if(q.getCloneSourceId() != null && !q.getCloneSourceId().isEmpty()){

				questionIdsMap.put(q.getCloneSourceId(),q);
			}
		}

		JSONObject responseResult=new JSONObject();

		String id=request.getParameter("qid");

		//获取已存在的answer,	
		Set<Answer> answers=new HashSet<>();
		
		//获取每次挑战的答案，不然会导致同一个answers对应不同的练习，造成题目正确性判断错误的问题
		if (type != null && !type.equals("forChallengeExam") &&  !type.equals("forMatchExam")) {
			answers=practice.getAnswers();
		}
		

		//改为缓存
		Question qs=Question.createFromJsonData(

				JSON.parseObject(redisStringUtil.get(
						RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "practiceQuestion" +id),
						(dao)->{
							Question qq=dao.findById(session,id, Question.class);
							return qq != null ? qq.getJsonData().toString()  : null ;})));
		//Question qs=dao.findById(request.getParameter("qid"), Question.class);
		if(qs == null) {
			responseResult.put("code", 400);
			return responseResult;
		}

		Answer answer=null;

		JSONObject param=JSONObject.parseObject(request.getParameter("data"));

		if(param !=null){

			for (Answer aw : answers) {

				if(aw.getQuestion().getId().equals(id)) {

					answer=aw;
				}
			}
			if(answer==null) {

				answer=qs.createAnswer(session,param, dao);

				practice.getAnswers().add(answer);

			}else {

				answer.createAnswer(session, param, dao);
			}
			if(qs!=null) {
				//题目置空，从新赋值题目字符串
				answer.setQuestion(null);

				answer.setQuestionJsonData(qs.getJsonData().toString());
			}
			Boolean rs=answer.basicCalculate(dao,session);

			int rightStatus=qs.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())?-1:rs!=null?rs?0:1:2;

			dao.save(session,answer);

			practice.setCurrentIndex(Integer.parseInt(request.getParameter("index")));

			practice.setCurrentQuestion(qs);
			//practice.setCurrentQuestionJsonData(qs.getJsonData().toString());

			dao.update(session,practice);

			responseResult.put("status",rightStatus);

			//返回答案对应的data数据，用于更新前台数据
			Question currentQuestion=answer.getQuestion();

			JSONObject temp = currentQuestion.getJsonData();

			// 通过setAnswer添加正确状态
			answer.setAnswer(temp);	

			// 题目是否显示答案
			temp.put("score", currentQuestion.getScore());

			temp.put("hasAnswer", true);

			temp.put("no", practice.getCurrentIndex()+1);

			responseResult.put("anwsData", temp);

			//错题判断-加入或移出错题集合
			boolean needAdd=false;//标识是否需要添加到错题集合中	

			if(temp.getBoolean("isRight") == true){

				if(temp.get("isPartRight") != null && temp.getBoolean("isPartRight") == true){//部分正确
					needAdd=true;	
				}
				if(!needAdd) {
					//判断正确次数移除错题集合
					if(type !=null && type.equals("forWrongExam")) {
						if(((mistakedPractice)mistakePractice).getCorrectCount()>1) {
							Integer count=Optional.ofNullable(((mistakedPractice)mistakePractice).getQuestionCount().get(qs)).map(u -> u).orElse(0);
							if(count+1>=((mistakedPractice)mistakePractice).getCorrectCount()) {

								Iterator <Answer> ite=mistakePractice.getAnswers().iterator();
								while(ite.hasNext()){
									Answer ans=ite.next();

									if(ans.getQuestion() != null && ans.getQuestion().equals(qs)){
										ans.forceDelete();
										ans.setQuestion(null);
										dao.delete(session,ans);
										ite.remove();
									}
								}

								//移出错题集合
								mistakePractice.removeItem(qs);

								Map<Question,Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
								map.remove(qs);

								//dao.delete(dao.findById(qs.getId(),Question.class));

							}else{//答对次数不足，设置答对次数自加1
								Map<Question, Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
								map.put(qs, count +1);

							}
						}else{//答对之后立刻移除

							Iterator <Answer> ite=mistakePractice.getAnswers().iterator();
							while(ite.hasNext()){
								Answer ans=ite.next();
								if(ans.getQuestion() != null && ans.getQuestion().equals(qs)){
									ans.forceDelete();
									ans.setQuestion(null);
									dao.delete(session,ans);
									ite.remove();
								}
							}								
							//移出错题集合
							mistakePractice.removeItem(qs);

							Map<Question,Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
							map.remove(qs);

							//dao.delete(qs);							

						}
					}
				}
			}else{//答案错误，直接添加进错题集合
				needAdd=true;	

				if(type !=null && type.equals("forWrongExam")) {//将原题目的正确次数置0
					Map<Question, Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
					map.put(qs, 0);
				}
			}

			//添加到错题,错题库不添加错题，问答题不计入错题
			if(!currentQuestion.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString()) && needAdd && (type ==null || !type.equals("forWrongExam"))){

				boolean needUpdate=false;
				Question targetQuestion=null;//待替换的问题
				Question copyTargetQuestion=null;//待替换的问题

				if( currentQuestion.getCloneSourceId() != null ){
					Question sourceQuestion=dao.findById(session,currentQuestion.getCloneSourceId(), Question.class);
					if(sourceQuestion != null){

						Question c_quesQuestion;
						c_quesQuestion = sourceQuestion.cloneQuestion(session,dao,true);
						c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
						dao.save(session,c_quesQuestion);

						if( !questionIdsMap.keySet().contains(sourceQuestion.getId())){						 
							mistakeQuestionList.add(c_quesQuestion);
						}else{//包含则更新问题

							if( !questionIdsMap.get(sourceQuestion.getId()).isEquals(sourceQuestion)){
								needUpdate=true;
								targetQuestion=sourceQuestion;
								copyTargetQuestion=c_quesQuestion;
							}						

						}					

					}else{//原sourceid不存在，则添加当前题目
						Question c_quesQuestion;
						c_quesQuestion = currentQuestion.cloneQuestion(session,dao,true);
						c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
						dao.save(session,c_quesQuestion);

						if( !questionIdsMap.keySet().contains(currentQuestion.getId())){
							mistakeQuestionList.add(c_quesQuestion);
						}else{//包含则更新问题
							if( !questionIdsMap.get(currentQuestion.getId()).isEquals(currentQuestion)){
								needUpdate=true;
								targetQuestion=currentQuestion;
								copyTargetQuestion=c_quesQuestion;
							}
						}
					}
				}else{

					Question c_quesQuestion;
					c_quesQuestion = currentQuestion.cloneQuestion(session,dao,true);
					c_quesQuestion.setQuestionType_Enum(QuestionType_Enum.general);
					dao.save(session,c_quesQuestion);

					if( !questionIdsMap.keySet().contains(currentQuestion.getId())){
						mistakeQuestionList.add(c_quesQuestion);
					}else{//包含则更新问题
						if( !questionIdsMap.get(currentQuestion.getId()).isEquals(currentQuestion)){
							needUpdate=true;
							targetQuestion=currentQuestion;
							copyTargetQuestion=c_quesQuestion;
						}
					}
				} 

				if(needUpdate ) {//需要更新原始的题目


					Iterator <Answer> ite=mistakePractice.getAnswers().iterator();
					while(ite.hasNext()){
						Answer ans=ite.next();

						if(ans.getQuestion() != null && (ans.getQuestion().getId() == targetQuestion.getId() || 
								(ans.getQuestion().getCloneSourceId()  != null && ans.getQuestion().getCloneSourceId() .equals(targetQuestion.getId()) ))){
							ans.forceDelete();
							ans.setQuestion(null);
							dao.delete(session,ans);
							ite.remove();
						}
					}



					Question delQuestion=questionIdsMap.get(targetQuestion.getId());

					//移出错题集合
					mistakePractice.removeItem(delQuestion);

					Map<Question,Integer> map=((mistakedPractice)mistakePractice).getQuestionCount();
					map.remove(delQuestion);

					dao.delete(session,delQuestion);

					//添加更新的题目
					mistakePractice.getQuestionList().add(copyTargetQuestion);


				}
			}

			if (type != null) {
				if( type.equals("forChallengeExam")){
					// 闯关答题
					ChallengePractice challengePractice = (ChallengePractice) practice;
					// 获取当前关卡
					String configId = request.getParameter("configId");
					// 此时challengeInfo一定存在
					ChallengeInfo challengeInfo = null;
					for (ChallengeInfo existInfo : challengePractice.getChallengeInfoList()) {
						if (existInfo.getChallengeConfig().getId().equals(configId)) {
							challengeInfo = existInfo;
							break;
						}
					}
					//判断是否已通过闯关，若通过，则不记录
					if (!challengeInfo.getPass()) {
						// 已通过则不记录
						challengeInfo.getAnswerList().add(answer);
						if (!challengeInfo.getIsTimeOut() && challengeInfo.calculateIsPass()) {
							challengeInfo.setPass(true);
							responseResult.put("pass", true);
						} else {
							responseResult.put("pass", false);
						}
						dao.update(session,challengeInfo);
					}
				}else if (type.equals("forMatchExam")) {

					MatchPractice challengePractice = (MatchPractice) practice;//PK答题
					// 获取当前房间号
					String roomId = request.getParameter("roomid");
					MatchPracticeMember member =challengePractice.getMemberByRoomId(roomId);
					if(member != null){

						member.getAnswers().add(answer);
						if(!needAdd){
							member.setCurrentCorrentNum(member.getCurrentCorrentNum()+1);
						}
						if(member.getCurrentCorrentNum() >= GlobalInfo.getMatchPracticeCorrentCount()){//达到最大个数
							member.setIsChampion(true);
							responseResult.put("pass", true);
						}else{
							responseResult.put("pass", false);
						}
					}

				}
			}
		}
		responseResult.put("code", 200);
		return responseResult;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject challengeTimeOut(HttpServletRequest request) {
		
		QuestionRepository qr=practiceDao.findQRepositoryById(request.getParameter("id"), GlobalInfo.getUserInfo());
		
		if(qr == null){
			return OperResult.CreateResult(OperResult.Failed, "");
		}
		
		// 闯关答题
		ChallengePractice challengePractice = (ChallengePractice)  qr.getCurrentChallengePractice();
		// 获取当前关卡
		String configId = request.getParameter("configId");
		// 此时challengeInfo一定存在
		ChallengeInfo challengeInfo = null;
		for (ChallengeInfo existInfo : challengePractice.getChallengeInfoList()) {
			if (existInfo.getChallengeConfig().getId().equals(configId)) {
				challengeInfo = existInfo;
				break;
			}
		}
		if(challengeInfo == null){
			return OperResult.CreateResult(OperResult.Failed, "");
		}
		
		challengeInfo.setIsTimeOut(true);
		dao.update(challengeInfo);
		
		return OperResult.CreateResult(OperResult.Success, "");
	}

}
