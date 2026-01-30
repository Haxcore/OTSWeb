package com.supcon.trainWeb.Dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.enumClass.QuestionRepositoryType_Enum;
 

 
@Repository
public class QuestionDao extends BaseDaoImpl<Question>{

	public List<Question> findExaminationQuestion() {
		// TODO Auto-generated method stub
		List<Question> questions=findByHQL("from Question where questionRepositoryType="+QuestionRepositoryType_Enum.考试.ordinal());
		return questions;
	}
}