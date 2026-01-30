package com.supcon.commonResource.Entity.enumClass;

//系统编号枚举类型
public enum SystemCodeType_Enum {
	CourseCode("z_0350"),/*课程编号*/
	ExaminationCode("z_0351"),/*考试编号*/
	QuestionnaireCode("z_0360"),/*问卷编号*/
	TrainClassCode("z_0352"),/*班级编号*/
	QuestionCode("z_0361"),/*题目编号*/
	TeacherCode("z_0362"),/*讲师编号*/
	TrainPlanCode("z_0358"),/*培训计划编号*/
	DepartmentCode("z_0353"),/*部门编号*/
	EmployeeCode("z_0354"),/*人事编号*/
	PositionCode("z_0363"),/*职务编号*/
	QuartersCode("z_0355"),/*职位编号*/
	VisitorCode("z_0356"),/*访客编号*/
    CompanyCode("z_0357"),/*访客公司编号*/
    CompanyORGCode("1000_2"),/*公司编号*/
    Courseware_library_Code("z_0364"),/*课件库编号*/
    Video_library_Code("z_0365"),/*视频库编号*/
    Resource_library_Code("z_0366"),/*资源库编号*/
    Book_library_Code("z_0367"),/*图书库编号*/
    Level_training_Code("z_0368"),/*等级培训编号*/
    Academic_degree_Code("z_0369"),/*学历学位编号*/
    Training_implementation_plan_Code("z_0370"),/*培训拆解计划编号*/
    Implementation_of_training_plan_Code("z_0371"),/*培训计划实施编号*/
    Change_of_training_plan_Code("z_0372"),/*培训计划变更编号*/
    Change_of_training_implementation_plan_Code("z_0373"),/*培训拆解计划变更编号*/
    Class_application_Code("z_0374"),/*班级申请编号*/
    Course_application_Code("z_0375"),/*课程申请编号*/
    Examination_approval_application_Code("z_0376"),/*考试批阅申请编号*/
    Teaching_application_Code("z_0377"),/*讲师授课申请编号*/
    Video_application_Code("z_0378"),/*案例视频申请编号*/ 
    Train_system_Code("z_0396"),/*培训体系编号*/
    Course_type_Code("z_0397"),/*课程类别编号*/ 
    Score_question_type_Code("z_0398"),/*计分题目类别编号*/ 
    Survey_question_type_Code("z_0399"),/*调查题目类别编号*/
	Examination_paper_Code("z_0441"),/*试卷编号*/ 
	Train_application_Code("Train_application_Code"),/*个人培训申请编号*/ 
	Pano_train_Code("Train_application_Code"),/*个人培训申请编号*/ 
	StudyGroupCode("z_0574"),    /*学习项目编号*/
	SG_application_Code("z_0602"),/*学习项目申请编号*/
    LevelBankCode("x_0062"),    /*等级认定编号*/
    TalentTrain_application_Code("x_0066"),  /*人才培训计划申请单编号*/
    ApplyTalentTrainCertTable_Code("z_0627"),   /*人才库证书申请单编号*/
    Skill_Training_Cert_Code("x_0057"),   /*技能证书编号*/
    Talent_Pool_Code("z_0631"),   /*人才库编号*/
    Talent_Plan_Code("z_0632"),   /*人才规划编号*/
    Lecturer_Professional_Type_Code("x_0085"),   /*讲师专业类型编号*/
    Lecturer_Level_Code("x_0090"),   /*讲师级别编号*/
    ApplyLecturerLevelPromote_Code("x_0099"),   /*讲师级别晋升申请编号*/
    CreditPointCode("x_0124"),    /*积分编码*/
    CreditGoodsCode("x_0108"),    /*积分商品编码*/
    MatchRoomCode("z_0648"),    /*PK答题房间编码*/

    CompetitionCode("x_0157"),    /*竞赛编码*/
    Competition_application_code("x_0159"),    /*竞赛申请编号*/
    ;
    private String code;

    SystemCodeType_Enum(String judge) {
        this.code = (judge);
    }
	
    public String toString()
    {
    	return code.toString();
    }
}
