package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/*
 *积分任务枚举类型
 * */
public enum CreditPointType_enum {
	user_login_task("auto_1358"),/*登录*/
	learning_course_task("y_0082"),/*课程学习*/
	learning_exam_task("y_0083"),/*考试学习*/
	participle_questionnaire_task("x_0132"),/*问卷调查*/
	learning_trainClass_task("x_0133"),/*培训班级*/
	learning_questionBank_task("x_0134"),/*题库练习*/
	special_trainning_task("x_0135"),/*专题专项*/
	daily_exam_task("x_0137"),/*每日答题*/
	multiUsers_PK_task("z_0646"),/*多人PK*/
	level_task("z_0647"),/*闯关答题*/
;
    private String state;
    CreditPointType_enum(String pstate) {
        this.state = (pstate);
    }

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}

	public String toString()
    {
    	return state.toString();
    }
}
