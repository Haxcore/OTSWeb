package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

public enum TrainBasicType_Enum {
    Course("4000_30"),//课程
    Examination("z_0009"),//考试
	Questionnaire("4000_00"),//问卷
	TrainClass("3000_78"),//班级
	StudyGroup("z_0572"),//学习项目
	TrainTalent("z_0625"),//人才规划
	Competition("x_0158");//竞赛
	
    private String paperType;

    TrainBasicType_Enum(String paperType) {
        this.setpaperType(paperType);
    }
	
	public String getpaperType() {
		return LangHelper.getMessage(paperType);
	}

	public void setpaperType(String paperType) {
		this.paperType = paperType;
	}
}
