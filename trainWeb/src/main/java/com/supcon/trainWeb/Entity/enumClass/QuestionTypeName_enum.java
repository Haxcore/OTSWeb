package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/*
 * 问题类型对应的语言名称
 * */
public enum QuestionTypeName_enum {
	selectquestionName("4000_22"),
	mulselectquestionName("4000_23"),
	fillQuestionName("4000_35"),
	judgequestionName("4000_judgeQuetion"),
	essayquestionName("4000_essayquestion"),
	scalequestionName("4000_scalequestion"),
	simplefillQuestionName("z_0327"),
	simpleselectquestionName("z_0329"),
	simplemulselectquestionName("z_0330"),
 	simplejudgequestionName("z_0331"),
	simpleessayquestionName("z_0332");
 
	private String questionName;

	public String getQuestionName() {
		return LangHelper.getMessage(questionName);
	}

	public void setQuestionName(String questionName) {
		this.questionName = questionName;
	}

	QuestionTypeName_enum(String questionName) {
		this.setQuestionName(questionName);
	}
}
