package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)//建立多张表，通过外键确定父子关系
public class Practice implements PracticeInterface{
	
		
		public Practice() {
			super();
			id=UUID.randomUUID().toString();
			answers=new HashSet<Answer>();
			questionList=new HashSet<Question>();
			showAnswer=false;
			autoStep=false;
			practiceStatus=false;
			
		}
		
		//主键id
		@Id
		@Column
		private String id;
		
		//生成的考试题目
		@ManyToMany(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
		@JoinTable(name="Practices_Questions",joinColumns={@JoinColumn(name="Practices_id")},inverseJoinColumns ={@JoinColumn(name="Questions_id")})
		private Set<Question> questionList;
		
		//练习当前索引
		@Column
		private int currentIndex;
		
		@ManyToOne(fetch=FetchType.LAZY,cascade = CascadeType.PERSIST)
		@JoinColumn(name="currentQuestionid")
		private Question currentQuestion;
		
		//模拟考试等模块题目集合 
		@Lob
		@Column
		private String currentQuestionListJsonData;
		
		//当前练习题目集合
		@Lob
		@Column
		private String currentQuestionJsonData;
		
		//答案集合
		@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
		@JoinColumn(name="practiceid")
		private Set<Answer> answers;
		
		//是否完成练习
		@Column
		private Boolean  practiceStatus;
		
		//答题后是否显示答案
		@Column(nullable = false)
		private Boolean showAnswer;

		
		//答对自动跳转到下一题
		@Column
		private Boolean autoStep;
		
		public String getCurrentQuestionJsonData() {
			return currentQuestionJsonData;
		}

		public void setCurrentQuestionJsonData(String currentQuestionJsonData) {
			this.currentQuestionJsonData = currentQuestionJsonData;
		}
		
		public String getCurrentQuestionListJsonData() {
			return currentQuestionListJsonData;
		}

		public void setCurrentQuestionListJsonData(String currentQuestionListJsonData) {
			this.currentQuestionListJsonData = currentQuestionListJsonData;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public int getCurrentIndex() {
			return currentIndex;
		}

		public void setCurrentIndex(int currentIndex) {
			this.currentIndex = currentIndex;
		}

		public Set<Answer> getAnswers() {
			return answers;
		}

		public void setAnswers(Set<Answer> answers) {
			this.answers = answers;
		}

		public Question getCurrentQuestion() {
			
			if(this.getCurrentQuestionJsonData()!=null) {
				return Question.createFromJsonData(JSON.parseObject(this.getCurrentQuestionJsonData()));
			}
			return currentQuestion;
		}

		public void setCurrentQuestion(Question currentQuestion) {
			if(currentQuestion==null) {
				setCurrentQuestionJsonData(null);
				return;
			}
			setCurrentQuestionJsonData(currentQuestion.getJsonData().toString());
		}
	
		public Boolean getPracticeStatus() {
			return practiceStatus;
		}

		public void setPracticeStatus(Boolean practiceStatus) {
			this.practiceStatus = practiceStatus;
		}

		public Boolean getShowAnswer() {
			return showAnswer;
		}

		public void setShowAnswer(Boolean showAnswer) {
			this.showAnswer = showAnswer;
		}

		public Boolean getAutoStep() {
			return autoStep;
		}

		public void setAutoStep(Boolean autoStep) {
			this.autoStep = autoStep;
		}
		
		public Set<Question> getQuestionList() {
			return questionList;
		}

		public void setQuestionList(Set<Question> questionList) {
			this.questionList = questionList;
		}

		public void clear() {
			
			
		}
		public JSONObject getSettings() {
			JSONObject js=new JSONObject();
			js.put("stepAuto",getAutoStep());
			js.put("answerShow", getShowAnswer());
			return js;
		}

		public void initState() {
			
			setCurrentIndex(0);
			setCurrentQuestion(null);
		}

		public void removeItem(Question q) {
			
			initState();
			getQuestionList().remove(q);
			
		}
		private String currentJSONDate() {
			
			return "";
		}
		
}
