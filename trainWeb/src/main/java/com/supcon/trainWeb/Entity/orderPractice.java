package com.supcon.trainWeb.Entity;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.supcon.trainWeb.Dao.PracticeDao;

@Entity 
@Table
public class orderPractice extends Practice{

	public orderPractice() {
		super();
	}
	
	public int getCurrentRealIndex(PracticeDao practiceDao,String cid){
		Question question =getCurrentQuestion();
		if(question != null){
			List<Question> qs=practiceDao.getListQuestionByComm(cid);
			Map<String, List<Question>> qsMap= qs.stream().collect(Collectors.groupingBy(Question::getQuestionType));
 			
			int currentIndex=0;
			for(String key : qsMap.keySet()){
				
				 List<Question> cQuestionList=qsMap.get(key);
				 for(Question q : cQuestionList){
				
					 if(q.getId().equals(question.getId())){
						 return currentIndex+1;
					 }
					 currentIndex++;
				 }		
			}
		}
		return 0;
	}
}
