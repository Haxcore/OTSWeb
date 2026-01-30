package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Employee;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;import java.util.stream.Collector;
import java.util.stream.Collectors;

/**题库类
 * @author liyiwei
 *
 */
@Entity 
@Table
public class QuestionRepository {
	
	public QuestionRepository() {
		super();
		id=UUID.randomUUID().toString();
		currentOrderPractice=new orderPractice();
		currentMistakedPractices=new mistakedPractice();
		currentCollectedPractice=new CollectedPractice();
		currentPractice=new MockPractice();
		currentRandomPractice=new RandomPractice();
		currentClassifyPractice= new ClassifyPractice();
		currentDailyPractice = new DailyPractice();
		currentChallengePractice = new ChallengePractice();
		currentMatchPractice = new MatchPractice();
	}

	//主键id
	@Id
	@Column
	private String id;

	//题库名称
	@Column
	private String name;
	
	//更新时间
	@Column
	private long updateTime;
	
	//简介
	@Lob
	@Column(name="profileex" ) //大字段问题
	private String profile;
	
	//用户
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="userId")
	private Employee employee;
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree comm;
	//错题集合
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@OrderColumn(name="repIndex")
	private List<Question> mistakedQuestions;
	
	//收藏集合
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@OrderColumn(name="repCollectIndex")
	private List<Question> collectionQuestions;
	
	//模拟考试集合
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	private Set<Practice> mockPractices;
	
	//当前模拟考
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentPractice;
	
	//当前顺序练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentOrderPractice;
	
	//当前错题练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentMistakedPractices;
	
	//当前收藏练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentCollectedPractice;
	
	//当前随机练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentRandomPractice;
	
	//当前题型练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentClassifyPractice;

	// 当前每日一题练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentDailyPractice;

	// 当前闯关答题练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentChallengePractice;
	

	// 当前PK答题练习
	@OneToOne(cascade = CascadeType.ALL)
	private Practice currentMatchPractice;
		
	//顺序练习集合
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	private Set<Practice> orderPractices;
	
	//错题练习集合
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	private Set<Practice> mistakedPractices;
	
	@Column
	private	String imgServerPath;//图片保存在服务器的相对路径
	
	public String getId() {
		return id;
	}



	public void setId(String id) {
		this.id = id;
	}



	public String getName() {
		return name==null||name.isEmpty()?this.comm.getName():this.name;
	}



	public void setName(String name) {
		this.name = name;
	}



	public long getUpdateTime() {
		return updateTime;
	}



	public void setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
	}



	public String getProfile() {
		return profile;
	}



	public void setProfile(String profile) {
		this.profile = profile;
	}



	public Employee getEmployee() {
		return employee;
	}



	public void setEmployee(Employee employee) {
		this.employee = employee;
	}


	public List<Question> getCollectionQuestions() {
		return collectionQuestions;
	}



	public void setCollectionQuestions(List<Question> collectionQuestions) {
		this.collectionQuestions = collectionQuestions;
	}



	public Set<Practice> getMockPractices() {
		return mockPractices;
	}



	public void setMockPractices(Set<Practice> mockPractices) {
		this.mockPractices = mockPractices;
	}



	public Practice getCurrentPractice() {
		return currentPractice;
	}



	public void setCurrentPractice(Practice currentPractice) {
		this.currentPractice = currentPractice;
	}



	public Practice getCurrentOrderPractice() {
		return currentOrderPractice;
	}



	public void setCurrentOrderPractice(Practice currentOrderPractice) {
		this.currentOrderPractice = currentOrderPractice;
	}



	public Practice getCurrentMistakedPractices() {
		return currentMistakedPractices;
	}



	public void setCurrentMistakedPractices(Practice currentMistakedPractices) {
		this.currentMistakedPractices = currentMistakedPractices;
	}



	public Set<Practice> getOrderPractices() {
		return orderPractices;
	}



	public void setOrderPractices(Set<Practice> orderPractices) {
		this.orderPractices = orderPractices;
	}



	public Set<Practice> getMistakedPractices() {
		return mistakedPractices;
	}



	public void setMistakedPractices(Set<Practice> mistakedPractices) {
		this.mistakedPractices = mistakedPractices;
	}



	public List<Question> getMistakedQuestions() {
		return mistakedQuestions;
	}

	public void setMistakedQuestions(List<Question> mistakedQuestions) {
		this.mistakedQuestions = mistakedQuestions;
	}
	
	public Practice getCurrentRandomPractice() {
		return currentRandomPractice;
	}

	public void setCurrentRandomPractice(Practice currentRandomPractice) {
		this.currentRandomPractice = currentRandomPractice;
	}


	public CommTree getComm() {
		return comm;
	}



	public void setComm(CommTree comm) {
		this.comm = comm;
	}

	public Practice getCurrentCollectedPractice() {
		return currentCollectedPractice;
	}

	public void setCurrentCollectedPractice(Practice currentCollectedPractices) {
		this.currentCollectedPractice = currentCollectedPractices;
	}

	public String getImgServerPath() {
		return imgServerPath;
	}

	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}

	public Practice getCurrentClassifyPractice() {
		return currentClassifyPractice;
	}

	public void setCurrentClassifyPractice(Practice currentClassifyPractice) {
		this.currentClassifyPractice = currentClassifyPractice;
	}

	public Practice getCurrentDailyPractice() {
		return currentDailyPractice;
	}

	public void setCurrentDailyPractice(Practice currentDailyPractice) {
		this.currentDailyPractice = currentDailyPractice;
	}

	public Practice getCurrentChallengePractice() {
		return currentChallengePractice;
	}

	public void setCurrentChallengePractice(Practice currentChallengePractice) {
		this.currentChallengePractice = currentChallengePractice;
	}
	

	public Practice getCurrentMatchPractice() {
		return currentMatchPractice;
	}

	public void setCurrentMatchPractice(Practice currentMatchPractice) {
		this.currentMatchPractice = currentMatchPractice;
	}



	//清空考试记录
	public void clearRecords() {
		
	}
	public List<Question> allQuestion() {
		
		return null;
	}
	
	//获取更新时间的String 类型 
	public String getUpdateTimeFormat(){
		SimpleDateFormat dFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return dFormat.format(updateTime) ;
	}
	
	//判断题目是否已收藏
	public boolean judgeQuestionCollectd(Question question){
		Practice practice= this.getCurrentCollectedPractice();
		if(practice == null){
			return false;
		}

		Set<Question> collectedQuestionList=practice.getQuestionList();
		Set<String> questionIdsSet=new HashSet<String>();//记录收藏集合中的题目id集合
		for(Question q:collectedQuestionList){
			questionIdsSet.add(q.getId());
			if(q.getCloneSourceId() != null && !q.getCloneSourceId().isEmpty()){
				questionIdsSet.add(q.getCloneSourceId());
			}
		}
		return questionIdsSet.contains(question.getCloneSourceId()) || questionIdsSet.contains(question.getId()) ;
	}



	public Practice getPracticeByType(String parameter) {
		Practice pra=getCurrentOrderPractice();
		switch (Optional.ofNullable(parameter).map(u -> u).orElse("")) {
		case "forMockExam":
			pra=getCurrentPractice();
			break;
		case "forRandomExam":
			pra=getCurrentOrderPractice();
			break;
		case "forCollectExam":
			pra=getCurrentCollectedPractice();
			break;
		case "forWrongExam":
			pra=getCurrentMistakedPractices();
			break;
		case "forDailyExam":
			pra = getCurrentDailyPractice();
			break;
		case "forChallengeExam":
			pra = getCurrentChallengePractice();
			break;
		case "forMatchExam":
			pra = getCurrentMatchPractice();
			break;
		default:
			pra=getCurrentOrderPractice();
			break;
		}
		return pra;
	}
	
	//获取题库的闯关信息
	public List<ChallengeConfig> getChallengeConfigList(BaseDaoNoGenericsImp dao,Session session){

		List<ChallengeConfig>  challengeConfigs = new ArrayList<ChallengeConfig>();

		List<ChallengeBank> bankList = dao.findByHQL(session, "from ChallengeBank as E where E.tree.id = \'"+this.getComm().getId()+"\' ", ChallengeBank.class);
		if(bankList.size() > 0){
			challengeConfigs = bankList.get(0).getConfigListEx();	
		}
		
		if(challengeConfigs.size() == 0){
			List<ChallengeBank> genernalBankList = dao.findByHQL(session, "from ChallengeBank as E where E.tree is null ", ChallengeBank.class);
			if(genernalBankList.size() > 0){
				challengeConfigs =  genernalBankList.get(0).getConfigListEx();
			}
		}

		Comparator<ChallengeConfig> qComparator=new Comparator<ChallengeConfig>() {
			@Override
			public int compare(ChallengeConfig o1, ChallengeConfig o2) {//升序排列
				return o1.getCreateTime().compareTo(o2.getCreateTime());
			}
		};		
		List<ChallengeConfig>  challengeSortConfigs = challengeConfigs.stream().sorted(qComparator).collect(Collectors.toList());

		return challengeSortConfigs;
	}
		
	
}
