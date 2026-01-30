package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

@Entity
public class ExaminationPaperSettingNode implements Cloneable{

	public ExaminationPaperSettingNode() {
		//this.id=UUID.randomUUID().toString();
	}
	/**
	 * 主键id
	 */
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	/**
	 * 题目类型
	 */
	@Column
	private String questionType;
	
	/**
	 * 题目类型文本
	 */
	@Column
	private String questionText;
	
	/**
	 * 题目设置数量
	 */
	@Column
	private int number;
	
	/**
	 * 题目设置分数
	 */
	@Column
	private double score;

	/**
	 * 是否自动生成分值
	 */
	@Column
	private boolean scoreAutoGenerate;
	
	/**
	 * 试卷对象
	 */
	@ManyToOne(  fetch = FetchType.LAZY)
    @JoinColumn(name="examinationPaper_id")
	private ExaminationPaper examinationPaper;
	
	@ElementCollection
	@CollectionTable(name="tagTable")
	@MapKeyColumn(name="tagKey")
	@Column(name="tagValue")
	private Map<String,Integer> tag = new HashMap<String,Integer>();
	
	
	public Map<String, Integer> getTag() {
		return tag;
	}

	public void setTag(Map<String, Integer> tag) {
		this.tag = tag;
	}
	@Column
	private boolean toggle=false;
	
	
	public boolean isToggle() {
		return toggle;
	}

	public void setToggle(boolean toggle) {
		this.toggle = toggle;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getQuestionType() {
		return questionType;
	}

	public void setQuestionType(String questionType) {
		this.questionType = questionType;
	}

	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	public String getQuestionText() {
		return questionText;
	}

	public void setQuestionText(String questionText) {
		this.questionText = questionText;
	}

	public boolean isScoreAutoGenerate() {
		return scoreAutoGenerate;
	}

	public void setScoreAutoGenerate(boolean scoreAutoGenerate) {
		this.scoreAutoGenerate = scoreAutoGenerate;
	}
	public boolean getScoreAutoGenerate() {
		return scoreAutoGenerate;
	}
	public ExaminationPaper getExaminationPaper() {
		return examinationPaper;
	}

	public void setExaminationPaper(ExaminationPaper examinationPaper) {
		this.examinationPaper = examinationPaper;
	}
	@Column
	private Boolean overrideful=false;
	
	public boolean isOverrideful() {
		return Optional.ofNullable(overrideful).map(u -> u).orElse(false);
	}

	public void setOverrideful(boolean overrideful) {
		this.overrideful = overrideful;
	}

	@Override
	public ExaminationPaperSettingNode clone() throws CloneNotSupportedException {
		ExaminationPaperSettingNode temp = (ExaminationPaperSettingNode)super.clone();
		
		temp.setTag(new HashMap<String, Integer>());
		 
		
		for (Map.Entry<String, Integer> entry : this.getTag().entrySet()) { 
				temp.getTag().put(entry.getKey(),  entry.getValue()); 
			}
		temp.setId(null);
		
		return temp;
	}
	public void getJsonData(JSONObject obj) {
		
		obj.put("override", isOverrideful());
	}

	public List<Question> getBackList(List<Question> examQuestions,int qNumber) {

		Map<String, Integer> tagMap = this.getTag();
		
		List<Question> tagList = new ArrayList<>();
		
		Set<String> tag_Set = tagMap.keySet();
		
		// 随机数过滤题目，若存在标签则根据标签过滤
		List<Question> backList = new ArrayList<Question>();
		
		Random random = new Random();
		if (tag_Set.size() != 0) {
			// 过滤出该行所有标签题目
			for (Question q : examQuestions) {

				for (DataDictionaryItem d : q.getTags()) {

					boolean isDump = false;
					for (String tagid : tag_Set) {

						if (d.getId().equals(tagid)&&this.getQuestionType().equals(q.getQuestionType())) {

							tagList.add(q);
							isDump = true;
							break;
						}
					}
					if (isDump) {
						break;
					}
				}
			}
			// qList=tagList;
			// 根据所选key随机获取指定数量题目
			int tagQuestNumber = 0;
			for (String tagid : tag_Set) {
				int tagNumber = tagMap.get(tagid);

				List<Question> tagQuestions = new ArrayList<>();
				// 过滤出某一标签题目
				for (Question q : tagList) {

					if (q.getTags().stream().anyMatch(x -> x.getId().equals(tagid))) {
						
						tagQuestions.add(q);
					}
					;
				}
				if (tagQuestions.size() < tagNumber) {

					tagNumber = tagQuestions.size();
				}
				for (int i = 0; i < tagNumber; i++) {
					// 随机数的范围为0-list.size()-1
					// 标签选择题目数量大于题目数量跳出
					tagQuestNumber++;
					if (tagQuestNumber > qNumber) {
						break;
					}
					int target = random.nextInt(tagQuestions.size());

					backList.add(tagQuestions.get(target));

					examQuestions.remove(tagQuestions.get(target));

					tagQuestions.remove(target);

					tagList.remove(target);
				}
			}
			// 返回题目数量少于设置数量，则随机添加
			if (backList.size() < qNumber) {
				int lackCount = qNumber - backList.size();
				for (int i = 0; i < lackCount; i++) {
					if (examQuestions.size() == 0) {
						continue;
					}
					int target = random.nextInt(examQuestions.size());
					backList.add(examQuestions.get(target));
					examQuestions.remove(target);
				}
			}
		}
		return backList;
	}

	 
	
}
