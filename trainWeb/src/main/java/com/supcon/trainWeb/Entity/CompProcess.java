package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 
 * 竞赛流程表
 * */
@Entity
@Table
public class CompProcess extends StudyGroup {
	
	public CompProcess()
	{
		super();
		setQuestionList(new ArrayList<Question>());
		setExaminationPapers(new ArrayList<ExaminationPaper>());
		setCourseMemberList(new ArrayList<>());
		setCompMemberAnswerList(new ArrayList<CompProcessMemberAnswer>());
	}

	
	/*
	 * 邮件通知学员
	 * */
	@Column( nullable = true)
	private	Boolean fixEmployee; 
	
	/*
	 * 邮件通知学员上级负责人 
	 * */
	@Column( nullable = true)
	private	Boolean fixEmpAdmin; 
	
	
	/*
	 * 邮件通知管理员
	 * */
	@Column( nullable = true)
	private	Boolean fixAdmin; 
	
	
	/*
	 * 题库
	 * */
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="CompProcess_id")
	@OrderColumn(name="CompProcessIndex") 
	private List<Question> questionList;
	
	/*
	 * 试卷集合 
	 * */
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="CompProcess_id")
	@OrderColumn(name="CompProcessIndex")
	private List<ExaminationPaper> examinationPapers;

//	/**
//	 *指派学员集合
//	 * */
//	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//	@JoinColumn(name = "CompProcess_ID")
//	private List<CompMember> compMemberList;

	/*
	 * 成员学习记录集合
	 * */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CompProcess_id")
	private List<CompProcessMemberAnswer>  compMemberAnswerList;
	
	
	@Version
	private int version;
	

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		StudyGroup other = (StudyGroup) obj;
		return (getId().equals(other.getId()));
		 
	}



	public Boolean getFixEmployee() {
		return fixEmployee;
	}



	public void setFixEmployee(Boolean fixEmployee) {
		this.fixEmployee = fixEmployee;
	}



	public Boolean getFixEmpAdmin() {
		return fixEmpAdmin;
	}



	public void setFixEmpAdmin(Boolean fixEmpAdmin) {
		this.fixEmpAdmin = fixEmpAdmin;
	}



	public Boolean getFixAdmin() {
		return fixAdmin;
	}



	public void setFixAdmin(Boolean fixAdmin) {
		this.fixAdmin = fixAdmin;
	}


	@Override
	public List<Question> getQuestionList() {
		return questionList;
	}



	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}



	public List<ExaminationPaper> getExaminationPapers() {
		return examinationPapers;
	}



	public void setExaminationPapers(List<ExaminationPaper> examinationPapers) {
		this.examinationPapers = examinationPapers;
	}

	public List<MemberBasic> getCompMemberList() {
		return super.getCourseMemberAllList();
	}

	public void setCompMemberList(List<MemberBasic> compMemberList) {
		super.setCourseMemberList(compMemberList);
	}

	public List<CompProcessMemberAnswer> getCompMemberAnswerList() {
		return compMemberAnswerList;
	}



	public void setCompMemberAnswerList(List<CompProcessMemberAnswer> compMemberAnswerList) {
		this.compMemberAnswerList = compMemberAnswerList;
	}



	public int getVersion() {
		return version;
	}



	public void setVersion(int version) {
		this.version = version;
	}

	@Override
	public void forceDelete(Session session, BaseDaoNoGenericsImp dao, IMediator iMediator) {
		super.forceDelete(session, dao, iMediator);
		for (ExaminationPaper examinationPaper : this.getExaminationPapers()) {
			examinationPaper.setExamination(null);
			dao.delete(session, examinationPaper);
		}
		for (CompProcessMemberAnswer memberAnswer : this.getCompMemberAnswerList()) {
			memberAnswer.setEmployee(null);
			memberAnswer.setCompProcess(null);
			Iterator iterator = memberAnswer.getAnswerSet().iterator();
			while (iterator.hasNext()) {
				SGRTaskRecord taskRecord = (SGRTaskRecord) iterator.next();
				iterator.remove();
				taskRecord.setEmployee(null);
				taskRecord.setStudyGRTask(null);
				dao.delete(session, taskRecord);
			}
			memberAnswer.setAnswerSet(null);
			dao.delete(session, memberAnswer);
		}
		
		List<ApplyAddCompetitionTable> apply=dao.findByHQL(session,"from ApplyAddCompetitionTable where compProcess.id=?0", ApplyAddCompetitionTable.class, this.getId());
		for (ApplyAddCompetitionTable applyAddCourseTable : apply) {
			iMediator.deleteWorkFlow(session,applyAddCourseTable.getId());
			applyAddCourseTable.setCompProcess(null);
			dao.delete(session, applyAddCourseTable);
		}

		dao.delete(session, this);
	}

	public CompProcess getClone(Session session, BaseDaoNoGenerics dao) throws Exception {
		CompProcess compProcess = (CompProcess) super.clone();
		compProcess.setId(UUID.randomUUID().toString());
		compProcess.setAdminSet(new HashSet<>());
		compProcess.setExaminationPapers(new ArrayList<>());
		compProcess.setQuestionList(new ArrayList<>());
		compProcess.setStudyGroupsRoundList(new ArrayList<>());
		compProcess.setCourseMemberList(new ArrayList<>());
		compProcess.setCompMemberList(new ArrayList<>());
		compProcess.setHandlers(new HashSet<Employee>());
		compProcess.setParticipantSet(new HashSet<>());
		compProcess.setSgWfFlowInstances(new HashSet<>());
		compProcess.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		compProcess.setMedalSet(new HashSet<TrainingMedal>());
		compProcess.setCertSet(new HashSet<TrainingCert>());
		compProcess.setCompMemberAnswerList(new ArrayList<>());
		dao.save(session, compProcess);

		return compProcess;
	}

//	@Override
//	public CompProcess copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
//		CompProcess c_compProcess = getClone(session, dao);
//		c_compProcess.setSourceId(this.getSourceId() != null ? this.getSourceId() : this.getId());
//		c_compProcess.setCode(GlobleCodeMsg.getInstance().getMaxCompetitionStr(dao, session));
//		c_compProcess.setIsClose(false);
//		c_compProcess.setPubState(false);
//		c_compProcess.setCreateBy(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));
//		c_compProcess.setCreateTime(CommonHelper.getNew());
//		dao.save(session, c_compProcess);
//		// 复制题目
//		Map<String, String> questionIdsMap = new HashMap<>();    // <原始题目id, 克隆题目id>
//		for (Question question : this.getQuestionList()) {
//			Question copyQuestion = question.cloneQuestion(session, dao, true);
//			questionIdsMap.put(question.getId(), copyQuestion.getId());
//			dao.save(session, copyQuestion);
//			c_compProcess.getQuestionList().add(copyQuestion);
//		}
//		// 复制竞赛试卷集合
//		Map<String, String> paperIdMap = new HashMap<>();    // <id, cloneId>
//		if (!this.getExaminationPapers().isEmpty()) {
//			for (ExaminationPaper paper : this.getExaminationPapers()) {
//				// 复制试卷配置和试卷题目
//				ExaminationPaper c_paper = paper.getClone(session, dao);
//				c_paper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, session));
//				c_paper.setCompProcess(c_compProcess);
//				c_compProcess.getExaminationPapers().add(c_paper);
//				for (Question question : paper.getQuestions()) {
//					Question c_paperQuestion;
//					try {
//						c_paperQuestion = question.cloneQuestion(session, dao, true);
//						c_paperQuestion.setCloneSourceId(questionIdsMap.get(question.getCloneSourceId()));
//						dao.save(session, c_paperQuestion);
//						c_paper.getQuestions().add(c_paperQuestion);
//					} catch (Exception e1) {
//						// TODO Auto-generated catch block
//						e1.printStackTrace();
//					}
//				}
//				paperIdMap.put(paper.getId(), c_paper.getId());
//			}
//		}
//		// 复制图像
//		if (StringUtils.isNotBlank(c_compProcess.getImgServerPath())) {
//			String newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_compProcess.getImgServerPath()));
//			if (!newPath.isEmpty()){
//				c_compProcess.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
//				File file = new File(newPath);
//				DistributionBaseMgr.upload(file, c_compProcess.getImgServerPath());
//			} else {
//				c_compProcess.setImgServerPath(null);
//			}
//		}
//		// 复制成员
//		if (copyMember) {
//			for (MemberBasic compMember : this.getCompMemberList()) {
//				if (compMember == null) {
//					continue;
//				}
//				CompMember member = (CompMember) compMember.getCopy();
//				member.setOwner(c_compProcess);
//				member.setCreatetime(CommonHelper.getNew());
//				c_compProcess.getCompMemberList().add(member);
//				dao.save(session, member);
//			}
//		}
//		// 复制培训环节
//		for (StudyGroupsRound round : this.getStudyGroupsRoundList()) {
//			StudyGroupsRound c_round = round.clone(session, dao);
//			dao.save(session, c_round);
//			for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
//				if (task == null) {
//					continue;
//				}
//				StudyGRTask c_task = task.clone(session, dao);
//				c_task.setStudyGroupsRound(c_round);
//				Examination c_examination = task.getExamination().copyForCompetition(session, dao, copyMember, paperIdMap);
//				c_examination.setOwnerTrainClass(c_round);
//				c_examination.setPart(true);
//				c_examination.setStudyGRTask(c_task);
//				c_task.setExamination(c_examination);
//				dao.save(session, c_task);
//				c_round.getStudyGRTasks().add(c_task);
//			}
//			c_round.setStudyGroup(c_compProcess);
//			c_compProcess.getStudyGroupsRoundList().add(c_round);
//		}
//
//		return c_compProcess;
//	}

	@Override
	public void Update(HttpServletRequest request, MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		CompProcess compProcess = this;
		compProcess.setName(request.getParameter("name"));
		compProcess.setType(dao.findById(request.getParameter("typeid"), CommTree.class));
		compProcess.setState(TrainState.nopublish);
		compProcess.setIsOpen(request.getParameter("isOpen").equals("1"));
		compProcess.setWfid(request.getParameter("wfid"));
		compProcess.setIntruction(request.getParameter("intruction"));
		compProcess.setVisible(request.getParameter("visible") != null && request.getParameter("visible").equals("1"));
		if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
			try {
				compProcess.setStartTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			compProcess.setStartTimeTamp(null);
		}
		if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
			try {
				compProcess.setEndTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			compProcess.setEndTimeTamp(null);
		}
		if (fromFile != null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			// 设置文件上传路径
			String filePath = "/" + FileDirectory_Enum.uploadTrainHeadPath + "/" + UUID.randomUUID().toString() + fileSuffix;    // 相对路径
			try {
				DistributionBaseMgr.upload(fromFile, filePath);    // 写入到文件
				// 删除源文件
				if (StringUtils.isNotBlank(compProcess.getImgServerPath())) {
					DistributionBaseMgr.deleteFile(compProcess.getImgServerPath());
				}
				compProcess.setImgServerPath(filePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	// 是否有学员参与竞赛
	public boolean hasStudyRecords(Employee employee) {
		for (CompProcessMemberAnswer memberAnswer : this.getCompMemberAnswerList()) {
			if (memberAnswer.getEmployee().getId().equals(employee.getId())) {
				return true;
			}
		}

		return false;
	}

	/**
	 * 题目管理添加题目
	 * @param question
	 * @param canCovered
	 * @param dao
	 * @return
	 */
	public int addQuestionForQuestionList(Question question, Boolean canCovered, BaseDaoNoGenericsImp dao) {
		for (Question item : this.getQuestionList()) {
			if (item.getCode().equals(question.getCode())) {
				if (canCovered == null) {
					return 1;
				} else if (canCovered) {    // 不覆盖
					item.forceDelete(null, dao);
					this.getQuestionList().remove(item);
					dao.delete(item);
					break;
				} else {    // 覆盖
					return 0;
				}
			}
		}
		this.getQuestionList().add(question);

		return 0;
	}

	/**
	 * 克隆试卷到竞赛中（试卷中的题目也要添加到题目列表下）
	 * @param session
	 * @param dao
	 * @param examinationPaper
	 * @return
	 */
	public String clonePager2Competition(Session session, BaseDaoNoGenericsImp dao, ExaminationPaper examinationPaper) {
		String paperId = "";
		if (examinationPaper != null) {
			ExaminationPaper c_paper;
			try {
				c_paper = examinationPaper.getClone(session, dao);
				c_paper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, session));
				c_paper.setCompProcess(this);
				c_paper.setTemplateFlag(false);
				c_paper.setPaperCommType(null);
//				dao.save(session, c_paper);
				this.getExaminationPapers().add(c_paper);    // 添加试卷到试卷列表
				paperId = c_paper.getId();

				// 复制试卷题目到题目列表中,复制试卷题目
				for (Question question : examinationPaper.getQuestions()) {
					String ncode = GlobleCodeMsg.getInstance().getMaxCodeStr(dao, session);
					Question c_quesQuestion = question.cloneQuestion(session, dao, true);    // 复制题目
					c_quesQuestion.setCode(ncode);    // 重新设置编码
					dao.save(session, c_quesQuestion);
					this.getQuestionList().add(c_quesQuestion);

					Question copyPaperQuestion = question.cloneQuestion(session, dao, true);    // 复制试卷题目
					copyPaperQuestion.setCode(ncode);
					copyPaperQuestion.setCloneSourceId(c_quesQuestion.getId());
					dao.save(session, copyPaperQuestion);
					c_paper.getQuestions().add(copyPaperQuestion);
				}
				dao.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), getId() + "_getQuestionList"));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return paperId;
	}

	public List<String> getQuestionList(RedisListUtil redisListUtil) {
		String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(),
				this.getId() + "_querygetQuestionList");
		redisListUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(),
				this.getId() + "_getQuestionList"), key);
		return redisListUtil.get(key, (dao) -> {
			List<String> list = new ArrayList<String>();
			for (Question iter : questionList) {
				list.add(iter.getJsonData().toJSONString());
			}
			return list;
		});
	}

	public List<Question> getQuestionTempList(RedisListUtil redisListUtil) {
		List<String> strQuestionList = getQuestionList(redisListUtil);
		List<Question> questionList = new ArrayList<Question>();
		for (String iter : strQuestionList) {
			JSONObject temp = JSON.parseObject(iter);
			questionList.add(Question.createFromJsonData(temp));
		}

		return questionList;
	}

	/**
	 * 获取指定员工最后一次已批阅考试的报告
	 * @param employee
	 * @return
	 */
	public ExaminationReport lastExaminateReport(Employee employee) {
		List<CompProcessMemberAnswer> memberAnswerList = this.getCompMemberAnswerList().stream().filter(
				x -> x.getEmployee().getId().equals(employee.getId())
		).collect(Collectors.toList());
		List<ExaminationReport> examinationReportList = new ArrayList<>();
		for (CompProcessMemberAnswer memberAnswer : memberAnswerList) {
			Set<SGRTaskRecord> answerSet = memberAnswer.getAnswerSet();
			for (SGRTaskRecord taskRecord : answerSet) {
				StudyGRTask task = taskRecord.getStudyGRTask();
				List<ExaminationReport> reportList = task.getExamination().getEmployeeReportList(employee);
				examinationReportList.addAll(reportList);
			}
		}
		if (!examinationReportList.isEmpty()) {
			examinationReportList = examinationReportList.stream().filter(x -> x.isMarkingState()).collect(Collectors.toList());
			if (!examinationReportList.isEmpty()) {
				return examinationReportList.stream().max(Comparator.comparing(ExaminationReport::getNowScore)).get();
			}
		}
		return null;
	}

	/**
	 * 成绩分布统计
	 * @param dao
	 * @param dyInfo
	 * @param paperId
	 * @param distances
	 */
	public void reportScoreDistribution(BaseDaoNoGenericsImp dao, JSONObject dyInfo, String paperId, JSONArray distances) {
		int nSize = 0;
		int nCount = 0;
		int _1 = 0;
		int _2 = 0;
		int _3 = 0;
		int _4 = 0;
		int _5 = 0;

		//解析分数区间
		List<Integer[]> distanceList = new ArrayList<>();
		for (Object e : distances) {
			String obj = (String)e;
			String[] sp = obj.split("-");
			Integer[] dis = new Integer[2];
			for (int i = 0; i < sp.length; i++) {
				dis[i] = Integer.parseInt(sp[i].replace("%", ""));
			}
			distanceList.add(dis);
		}
		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
			for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
				if (task == null) {
					continue;
				}
				Examination examination = task.getExamination();
				if (examination.getPaper().getId().equals(paperId)) {
					for (Employee employee : getEmployeeMemberList(dao, true)) {
						if (!examination.hasExaminate(employee)) {
							continue;
						}
						nCount++;
						ExaminationReport examinationReport = examination.lastExaminateReport(employee);
						if(examinationReport == null) {
							continue;
						}
						nSize++;
						double aigo = examinationReport.getAllScore() != 0 ? examinationReport.getNowScore() / examinationReport.getAllScore() * 100 : 100;
						if(aigo >= distanceList.get(0)[0] && aigo <= distanceList.get(0)[1]) {
							_1++;
						}
						if(aigo > distanceList.get(1)[0] && aigo <= distanceList.get(1)[1]) {
							_2++;
						}
						if(aigo > distanceList.get(2)[0] && aigo <= distanceList.get(2)[1]) {
							_3++;
						}
						if(aigo > distanceList.get(3)[0] && aigo <= distanceList.get(3)[1]) {
							_4++;
						}
					}
				}
			}
		}
		dyInfo.put("number", nCount);
		if (nSize > 0) {
			dyInfo.put("_1", String.format("%.1f", _1 * 100.0 / nSize));
			dyInfo.put("_2", String.format("%.1f", _2 * 100.0 / nSize));
			dyInfo.put("_3", String.format("%.1f", _3 * 100.0 / nSize));
			dyInfo.put("_4", String.format("%.1f", _4 * 100.0 / nSize));
			dyInfo.put("_5", String.format("%.1f", _5 * 100.0 / nSize));
		}
	}

	/**
	 * 查询考试成绩统计
	 * @param dao
	 * @param dyAry
	 * @param paperId
	 */
	public void reportScoreDistribution2(BaseDaoNoGenericsImp dao, JSONArray dyAry, String paperId) {
		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
			for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
				if (task == null) {
					continue;
				}
				Examination examination = task.getExamination();
				if (examination.getPaper().getId().equals(paperId)) {
					List<ExaminationReport> examinationReportList = new ArrayList<>();
					Set<String> employeeSet = new HashSet<>();
					List<Employee> emps = getEmployeeMemberList(dao, true);
					for (Employee employee : emps) {
						if (examination.lastExaminateReport(employee) != null) {
							examinationReportList.add(examination.lastExaminateReport(employee));
						}
					}
					for (int i = examinationReportList.size() - 1; i >= 0; i--) {
						Employee employee = examinationReportList.get(i).getEmployee();
						if (employeeSet.contains(employee.getId())) {
							continue;
						} else {
							employeeSet.add(employee.getId());
						}
						for (int j = 0; j < examinationReportList.get(i).getAnswerList().size(); ++j) {
							for (DataDictionaryItem item : examinationReportList.get(i).getAnswerList().get(j).getQuestion().getTags()) {
								JSONObject jsonObject = new JSONObject();
								jsonObject.put("depid", employee.getDepartment().getId());
								jsonObject.put("dep", employee.getDepartment().getName());
								jsonObject.put("titleid", item.getId());
								jsonObject.put("title", item.getName());
								jsonObject.put("score", examinationReportList.get(i).getAnswerList().get(j).getScore());
								jsonObject.put("employeid", employee.getId());
								dyAry.add(jsonObject);
							}
						}
					}
				}
			}
		}
	}

	public HashMap<Department, List<Employee>> getDepartmentMemberMap(BaseDaoNoGenericsImp dao, Boolean isLeave) {
		// 返回该竞赛相同部门的人员集合
		List<Department> outDepartments = new ArrayList<>();
		HashMap<Department, List<Employee>> deMap = new HashMap<Department, List<Employee>>();
		for (Employee employee : this.getEmployeeMemberList(dao, isLeave)) {
			if (outDepartments.contains(employee.getDepartment())) {
				deMap.get(employee.getDepartment()).add(employee);
			} else {
				List<Employee> emp = new ArrayList<Employee>();
				emp.add(employee);
				deMap.put(employee.getDepartment(), emp);
				outDepartments.add(employee.getDepartment());
			}
		}

		return deMap;
	}

	public List<Employee> getEmployeeList(BaseDaoNoGenerics dao, Boolean onlyWork) { 
		return super.getEmployeeMemberList(dao.getSession(), dao, onlyWork);
	}

	/**
	 * 获取完成人数
	 * @param dao
	 * @return
	 */
	public Set<Employee> getCompleteMemberSet(BaseDaoNoGenerics dao) {
		List<Employee> employeeList = this.getEmployeeList(dao, true);
		Set<Employee> employeeSet = employeeList.stream().filter(u -> this.completed(dao, u)).collect(Collectors.toSet());
		return employeeSet != null ? employeeSet : new HashSet<>();
	}

	/**
	 * 学员是否完成
	 * @param dao
	 * @param employee
	 * @return
	 */
	public boolean completed(BaseDaoNoGenerics dao, Employee employee) {
		if (!getStudyGroupsRoundListInOrder().isEmpty()) {
			for (StudyGroupsRound round : getStudyGroupsRoundListInOrder()) {
				if (!round.isComplete(dao, employee)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * 发布时检查权重
	 * @return weightError
	 */
	public String checkWeight() {
		String weightError = "";
		Double totalWeight = getTotalTaskWeight();
		Set<StudyGRTask> taskSet = getTaskSet();
		if ((totalWeight == 0 && !taskSet.isEmpty()) || (totalWeight != 100 && totalWeight != 0 && !totalWeight.isNaN())) {
			weightError = "weightError";
		}

		return weightError;
	}

	/**
	 * 获取所有任务的set集合
	 * @return
	 */
	public Set<StudyGRTask> getTaskSet() {
		Set<StudyGRTask> taskSet = new HashSet<>();
		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
			for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
				if (task == null) {
					continue;
				}
				taskSet.add(task);
			}
		}

		return taskSet;
	}

	/**
	 * 获取任务权重之和
	 * @return
	 */
	private Double getTotalTaskWeight() {
		Double totalWeight = 0d;
		for (StudyGRTask task : this.getTaskSet()) {
			totalWeight += task.getWeight();
		}

		return totalWeight;
	}

	/**
	 * 权重均为0
	 */
	public void autoEmptyNormalization() {
		Double totalWeight = this.getTotalTaskWeight();
		if (totalWeight != 0 || totalWeight.isNaN()) {
			return;
		}
		Set<StudyGRTask> taskSet = this.getTaskSet();
		if (taskSet.isEmpty()) {
			return;
		}
		// 每个任务应分配的权重
		Integer perWeight = (int) (100d / taskSet.size());
		for (StudyGRTask task : this.getTaskSet()) {
			task.setWeight(perWeight + 0d);
		}

		// 权重和不一定为100
		Double diff = this.getTotalTaskWeight() - 100;
		if (diff != 0) {
			for (StudyGRTask task : this.getTaskSet()) {
				Double curWeight = task.getWeight();
				if (curWeight - diff > 0) {
					// 权重过大的任务设置为超过100的部分
					task.setWeight(curWeight - diff);
					break;
				}
			}
		}
	}

	/**
	 * 自动归一化
	 */
	public void autoNormalization() {
		Double totalWeight = this.getTotalTaskWeight();
		if (totalWeight == 0) {    // 权重之和为0
			autoEmptyNormalization();
			return;
		}
		if (totalWeight.isNaN()) {
			return;
		}
		for (StudyGRTask task : this.getTaskSet()) {
			Double curWeight = task.getWeight();
			// 当前任务权重在权重之和的占比
			int proportion = (int) (curWeight * 100 / totalWeight);
			task.setWeight(proportion + 0d);
		}

		// 权重和不一定为100
		Double diff = this.getTotalTaskWeight() - 100;
		if (diff != 0) {
			for (StudyGRTask task : this.getTaskSet()) {
				Double curWeight = task.getWeight();
				if (curWeight - diff > 0) {
					// 权重过大的任务设置为超过100的部分
					task.setWeight(curWeight - diff);
					break;
				}
			}
		}
	}
	
	@Override
	public JSONObject getSourceJSON(){
		
		if(this.getTrainPlanTask() != null && this.getTrainPlanTask().getOwner() != null) {
				return this.getTrainPlanTask().getOwner().getSourceJSON();
		}else {
			
			JSONObject ret = new JSONObject();
			ret.put("sourceType", "6");
			ret.put("sourceId", this.getId());
			ret.put("sourceName", this.getName());
			ret.put("sourceCode", this.getCode());
			return ret;
			 
		}	 
	}

	// 获取学员总体学习进度
	public double getProcess(Employee employee) {
		if (this.getTaskSet().isEmpty()) {
			return 0;
		}
		double process = 0;
		int total = 0;
		for (StudyGRTask task : this.getTaskSet()) {
			process += task.getProcess(employee);
			total++;
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return process != 0 && total != 0 ? Double.parseDouble(df.format(process / total)) : 0;
	}

	// 获取学员总体完成进度
	public double getCompleteProcess(BaseDaoNoGenericsImp dao, Employee employee) {
		if (this.getStudyGroupsRoundListInOrder().isEmpty()) {
			return 0;
		}
		int completeNum = 0;
		int total = this.getStudyGroupsRoundListInOrder().size();
		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
			if (round.isComplete(dao, employee)) {
				completeNum++;
			}
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return Double.parseDouble(df.format((double) completeNum / total * 100));
	}
	
	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.Competition;
	}
	
	
	//获取学员学习记录
	public CompProcessMemberAnswer getAnswer(Employee oEmployee) {
		for(int i=0; i<this.getCompMemberAnswerList().size(); ++i)
		{
			CompProcessMemberAnswer answer = this.getCompMemberAnswerList().get(i);

			if(answer.getEmployee() != null 	&& answer.getEmployee().equals(oEmployee))
			{
				return answer;
			}
		}
		return null;
	}

	public JSONObject getJSONData() {
		JSONObject json = new JSONObject();
		json.put("code", this.getCode());
		json.put("name", this.getName());
		json.put("commonName", this.getCommonName());
		json.put("typeid", this.getType() != null ? this.getType().getId() : "");
		json.put("type", this.getType() != null ? this.getType().getName() : "");
		json.put("startTime", this.getStartTimeTamp() != null ? this.getStartTimeTamp() : "");
		json.put("endTime", this.getEndTimeTamp() != null ? this.getEndTimeTamp() : "");

		return json;
	}

}
