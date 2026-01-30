package com.supcon.trainWeb.Entity.enumClass;

public enum TrainAuthorityCode   {
	//培训目标
	_Train_Goal("_Train_Goal"),
	_Train_Goal_ADD("_Train_Goal_ADD"),
	_Train_Goal_EDIT("_Train_Goal_EDIT"),
	_Train_Goal_DEL("_Train_Goal_DEL")  ,
    //培训资源
	_Train_Resource_SOCRE_IMPORT_QUESITON("_Train_Resource_SOCRE_IMPORT_QUESITON")  ,
	_Train_Resource_SOCRE_EXPORT_QUESITON("_Train_Resource_SOCRE_EXPORT_QUESITON")  ,
	_Train_Resource_INQUIRE_IMPORT_QUESITON("_Train_Resource_INQUIRE_IMPORT_QUESITON")  ,
	_Train_Resource_INQUIRE_EXPORT_QUESITON("_Train_Resource_INQUIRE_EXPORT_QUESITON") ,
	//资源库
	_Train_Knowledge_Resource_ADD_TYPE("_Train_Knowledge_Resource_ADD_TYPE"),
	_Train_Knowledge_Resource_EDIT_TYPE("_Train_Knowledge_Resource_EDIT_TYPE"),
	_Train_Knowledge_Resource_DEL_TYPE("_Train_Knowledge_Resource_DEL_TYPE") ,
	_Train_Knowledge_Resource_SET_ADMINISTRATOR("_Train_Knowledge_Resource_SET_ADMINISTRATOR"),
	_Train_Knowledge_Resource_SET_USERRIGHTS("_Train_Knowledge_Resource_SET_USERRIGHTS") ,
	
	_Train_Knowledge_Courseware_ADD_TYPE("_Train_Knowledge_Courseware_ADD_TYPE"),
	_Train_Knowledge_Courseware_EDIT_TYPE("_Train_Knowledge_Courseware_EDIT_TYPE"),
	_Train_Knowledge_Courseware_DEL_TYPE("_Train_Knowledge_Courseware_DEL_TYPE") ,
	_Train_Knowledge_Courseware_SET_ADMINISTRATOR("_Train_Knowledge_Courseware_SET_ADMINISTRATOR"),
	_Train_Knowledge_Courseware_SET_USERRIGHTS("_Train_Knowledge_Courseware_SET_USERRIGHTS") ,
	
	_Train_Knowledge_LIB_ADD_TYPE("_Train_Knowledge_LIB_ADD_TYPE"),
	_Train_Knowledge_LIB_EDIT_TYPE("_Train_Knowledge_LIB_EDIT_TYPE"),
	_Train_Knowledge_LIB_DEL_TYPE("_Train_Knowledge_LIB_DEL_TYPE") ,
	_Train_Knowledge_LIB_SET_ADMINISTRATOR("_Train_Knowledge_LIB_SET_ADMINISTRATOR"),
	_Train_Knowledge_LIB_SET_USERRIGHTS("_Train_Knowledge_LIB_SET_USERRIGHTS") ,
	
	_Train_Knowledge_Video_ADD_TYPE("_Train_Knowledge_Video_ADD_TYPE"),
	_Train_Knowledge_Video_EDIT_TYPE("_Train_Knowledge_Video_EDIT_TYPE"),
	_Train_Knowledge_Video_DEL_TYPE("_Train_Knowledge_Video_DEL_TYPE") ,
	_Train_Knowledge_Video_SET_ADMINISTRATOR("_Train_Knowledge_Video_SET_ADMINISTRATOR"),
	_Train_Knowledge_Video_SET_USERRIGHTS("_Train_Knowledge_Video_SET_USERRIGHTS") ,
	
	//培训计划申请
	_Train_APPLY_PLAN("_Train_APPLY_PLAN"),
	_Train_APPLY_PLAN_INIT("_Train_APPLY_PLAN_INIT"), 
	_Train_APPLY_PLAN_ACTIVE("_Train_APPLY_PLAN_ACTIVE"),
	_Train_APPLY_PLAN_ACTIVE_INIT("_Train_APPLY_PLAN_ACTIVE_INIT"), 
	
	_Train_APPLY_CHANGE_PLAN("_Train_APPLY_CHANGE_PLAN"),
	_Train_APPLY_CHANGE_PLAN_INIT("_Train_APPLY_CHANGE_PLAN_INIT"), 
	
	_Train_APPLY_CHANGE_IMP_PLAN("_Train_APPLY_CHANGE_IMP_PLAN"),
	_Train_APPLY_CHANGE_IMP_PLAN_INIT("_Train_APPLY_CHANGE_IMP_PLAN_INIT"), 
	
	//培训实施计划申请
	_Train_APPLY_IMPLEMENT_PLAN("_Train_APPLY_IMPLEMENT_PLAN"),
	_Train_APPLY_IMPLEMENT_PLAN_INIT("_Train_APPLY_IMPLEMENT_PLAN_INIT"), 
	
	_Train_IMPLEMENT_PLANList("_Train_IMPLEMENT_PLANList"),
	
	_Train_PLANList("_Train_PLANList"),
	_Train_PLAN_REPORT_MGR("_Train_PLAN_REPORT_MGR"),
	
	_IMP_PLAN_REPORT_MGR("_IMP_PLAN_REPORT_MGR"),
 
	_Study_History_REPORT_MGR("_Study_History_REPORT_MGR"),
	
 
	_Train_ComparaStatistic_REPORT_MGR("_Train_ComparaStatistic_REPORT_MGR"),
	_Train_PaperAnalyze_REPORT_MGR("_Train_ExamAnalyze_REPORT_MGR"),
	
	_Train_SummaryStatistic_REPORT_MGR("_Train_SummaryStatistic_REPORT_MGR"),
	_SCOREANALYZE("_SCOREANALYZE"),
	_Train_SummaryClassTimeStatistic_REPORT_MGR("_Train_SummaryClassTimeStatistic_REPORT_MGR"),
	_SCOREANALYZE2("_SCOREANALYZE2"),
	_Train_PLAN_WARN_REPORT_MGR("_Train_PLAN_WARN_REPORT_MGR"),
	
	_Train_PAPER_MGR("_Train_PAPER_MGR"),
	_Train_MYPRACTICE_MGR("_Train_MYPRACTICE_MGR"),
	_Train_PRACTICE_MGR("_Train_PRACTICE_MGR"),
	_Train_MYPANORAMICPRACTICE_MGR("_Train_MYPANORAMICPRACTICE_MGR"),
	_Train_PANORAMICPRACTICE_MGR("_Train_PANORAMICPRACTICE_MGR"),
	_Train_SIMPRACTICE_MGR("_Train_SIMPRACTICE_MGR"),
	_Train_PANOPRACTICE_MGR("_Train_PANOPRACTICE_MGR"),
	_Train_SYSTEM_MGR("_Train_SYSTEM_MGR"),
	
	_Train_INDUCTION_MGR("_Train_INDUCTION_MGR"), 
	_Train_TrainSystem_REPORT_MGR("_Train_TrainSystem_REPORT_MGR"),
	_Train_TrainRecords_REPORT_MGR("_Train_TrainRecords_REPORT_MGR"),
	_Train_mistakeFeedback_admin_MGR("_Train_mistakeFeedback_admin_MGR"),//管理员错题反馈
	_Train_mistakeFeedback_nomal_MGR("_Train_mistakeFeedback_nomal_MGR"),//成员错题反馈
	_Train_Comment_REPORT_MGR("_Train_Comment_REPORT_MGR"),//培训评估报表
	_OTS_Training_Statistics_Report_MGR("_OTS_Training_Statistics_Report_MGR"),//OTS培训统计报表
	
	_Train_reuqest_MGR("_Train_reuqest_MGR"),//培训需求管理
	
	_Train_project_MGR("_Train_project_MGR"),//培训项目管理
	
	_Train_reuqest_submit("_Train_reuqest_submit"),//培训需求上报
	
	_Safety_Personnel_MGR("_Safety_Personnel_MGR"),    // 安全人员管理
	_Safety_Qualification_MGR("_Safety_Qualification_MGR"),    // 安全资质管理
	_Safety_Qualification_Report_MGR("_Safety_Qualification_Report_MGR"),    // 安全资质统计报表
	
	_OTSmgr_StudyProjectCenter("_OTSmgr_StudyProjectCenter"),//学习项目中心
	_OTSmgr_MyStudyProject("_OTSmgr_MyStudyProject"),//我的学习项目
	_OTSmgr_StudyProject_MGR("_OTSmgr_StudyProject_MGR"),//学习项目管理
	_OTSmgr_StudyProject_Temp_MGR("_OTSmgr_StudyProject_Temp_MGR"),//学习项目模板管理
 	_OTSmgr_TalentPool_Manage("2000TalentMgr"),//人才库管理
	_OTSmgr_TalentPool_Add("2000AddTalent"),//添加人才库
	_OTSmgr_TalentPool_Edit("EditTalent"),//编辑人才库
	_OTSmgr_TalentPool_Delete("DeleteTalent"),//删除人才库	
	
	_OTSmgr_StudyProject_Create_MGR("_OTSmgr_StudyProject_Create_MGR"),//学习项目模板-创建学习项目
	_OTSmgr_StudyProject_Detail_MGR("_OTSmgr_StudyProject_Detail_MGR"),//学习项目模板-管理学习项目
	_OTSmgr_StudyProject_Close_MGR("_OTSmgr_StudyProject_Close_MGR"),//学习项目模板-学习项目结案
	_OTSmgr_StudyProject_Open_MGR("_OTSmgr_StudyProject_Open_MGR"),//学习项目模板-学习项目取消结案
	_OTSmgr_StudyProject_Delete_MGR("_OTSmgr_StudyProject_Delete_MGR"),//学习项目模板-学习项目删除
	_OTSmgr_skill_talent_training_Center("_OTSmgr_skill_talent_training_Center"),//技能人才培训中心
	_OTSmgr_Apply_talent_training_Center("_OTSmgr_Apply_talent_training_Center"),//申请技能人才培训
	_OTSmgr_my_skill_talent_training("_OTSmgr_my_skill_talent_training"),//技能人才培训
	_OTSmgr_TalentTrain_Create_MGR("_OTSmgr_TalentTrain_Create_MGR"),//创建人才培训计划
	_OTSmgr_TalentTrain_Detail_MGR("_OTSmgr_TalentTrain_Detail_MGR"),//人才培训计划管理
	_OTSmgr_TalentTrain_Close_MGR("_OTSmgr_TalentTrain_Close_MGR"),//人才培训计划结案
	_OTSmgr_TalentTrain_Open_MGR("_OTSmgr_TalentTrain_Open_MGR"),//人才培训计划取消结案
	_OTSmgr_TalentTrain_Delete_MGR("_OTSmgr_TalentTrain_Delete_MGR"),//人才培训计划删除
	_OTSmgr_TalentTrain_View_MGR("_OTSmgr_TalentTrain_View_MGR"),//查看人才培训计划
	
	_levelBank_add_question("_levelBank_add_question"),//添加等级认定题目
	_levelBank_edit_question("_levelBank_edit_question"),//编辑等级认定题目
	_levelBank_delete_question("_levelBank_delete_question"),//删除等级认定题目
	_levelBank_import_question("_levelBank_import_question"),//等级认定题库题目导入
	_levelBank_export_question("_levelBank_export_question"),//等级认定题库题目导出
	
	_OTSmgr_TalentTrain_Form_List("_OTSmgr_TalentTrain_Form_List"),//人才培训计划申请表
	_OTSmgr_TalentTrainCert_Form_List("_OTSmgr_TalentTrainCert_Form_List"),//人才库证书申请表
	_OTSmgr_LecturerLevelPromote_List("_OTSmgr_LecturerLevelPromote_List"),    // 讲师级别晋升申请列表
	_OTSmgr_LecturerLevelPromote_Form_List("_OTSmgr_LecturerLevelPromote_Form_List"),    // 讲师级别晋升申请单
	_Train_MyCreditPoint_MGR("_Train_MyCreditPoint_MGR"),    // 我的积分
	_OTSmgr_CreditPoint_MGR("_OTSmgr_CreditPoint_MGR"),    // 积分管理
	_OTSmgr_CreditPoint_Create_MGR("_OTSmgr_CreditPoint_Create_MGR"),    // 创建积分
	_OTSmgr_CreditPoint_Detail_MGR("_OTSmgr_CreditPoint_Detail_MGR"),    // 积分详情
	_OTSmgr_CreditPoint_Close_MGR("_OTSmgr_CreditPoint_Close_MGR"),    // 积分结案
	_OTSmgr_CreditPoint_Open_MGR("_OTSmgr_CreditPoint_Open_MGR"),    // 积分取消结案
	_OTSmgr_CreditPoint_Delete_MGR("_OTSmgr_CreditPoint_Delete_MGR"),    // 删除积分
	_OTSmgr_CreditMall_MGR("_OTSmgr_CreditMall_MGR"),    // 积分商城
	_OTSmgr_CreditGoods_MGR("_OTSmgr_CreditGoods_MGR"),    // 积分商品管理
	_OTSmgr_CreditGoods_Create_MGR("_OTSmgr_CreditGoods_Create_MGR"),    // 添加积分商品
	_OTSmgr_CreditGoods_Edit_MGR("_OTSmgr_CreditGoods_Edit_MGR"),    // 编辑积分商品
	_OTSmgr_CreditGoods_Delete_MGR("_OTSmgr_CreditGoods_Delete_MGR"),    // 删除积分商品
	_OTSmgr_Competition_MGR("_OTSmgr_Competition_MGR"),    // 竞赛管理
	_OTSmgr_Competition_Center("_OTSmgr_Competition_Center"),    // 竞赛中心
	_OTSmgr_MyCompetition_MGR("_OTSmgr_MyCompetition_MGR"),    // 我的竞赛
	_OTSmgr_Competition_Create_MGR("_OTSmgr_Competition_Create_MGR"),    // 创建竞赛
	_OTSmgr_Competition_Detail_MGR("_OTSmgr_Competition_Detail_MGR"),    // 竞赛详情
	_OTSmgr_Competition_Close_MGR("_OTSmgr_Competition_Close_MGR"),    // 竞赛结案
	_OTSmgr_Competition_Open_MGR("_OTSmgr_Competition_Open_MGR"),    // 竞赛取消结案
	_OTSmgr_Competition_Delete_MGR("_OTSmgr_Competition_Delete_MGR"),    // 删除竞赛
	_OTSmgr_Competition_Form_List("_OTSmgr_Competition_Form_List"),    // 竞赛申请单
	_OTSmgr_Competition_List("_OTSmgr_Competition_List"),    // 竞赛申请列表
	;
    private String state;

    TrainAuthorityCode(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
	
}