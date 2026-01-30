package com.supcon.organizeEntity.enumClass;

//人事档案字典相关ID
public enum EmployeePeopleMsgDic_enum {
  
	OrgPeolplemgrID("OrgPeolplemgrID"),/*人事档案*/
	OrgPeolplemgrNationID("OrgPeolplemgrNationID"),/*民族*/ 
	OrgPeolplemgrPoliticsID("OrgPeolplemgrPoliticsID"),/*政治面貌*/
	OrgProfessionalTypeID("OrgProfessionalTypeID"),/*专业类型*/
	OrgEducationTypeID("OrgEducationTypeID"),/*学历类型*/
	OrgDegreeTypeID("OrgDegreeTypeID"),/*学位类型*/
	OrgHonorLevelID("OrgHonorLevelID"),/*获奖级次*/
	OrgCertificateTypeID("OrgCertificateTypeID"),/*证件类型*/
	empTitleTypeID("empTitleTypeID"),/*职称信息*/
	titleEngineerTypeID("titleEngineerTypeID"),/*工程技术人员*/
	titleStatisticsTypeID("titleStatisticsTypeID"),/*统计专业人员*/
	titleSoftwareTypeID("titleSoftwareTypeID"),/*软考类*/
	titleArchivesTypeID("titleArchivesTypeID"),/*档案专业人员*/
	titleResearcherTypeID("titleResearcherTypeID"),/*研究员*/
	titleAuditTypeID("titleAuditTypeID"),/*审计专业人员*/
	titleEcoTypeID("titleEcoTypeID"),/*经济专业人员*/
	titleAccoutTypeID("titleAccoutTypeID"),/*会计专业人员*/
	titleTeacherTypeID("titleTeacherTypeID"),/*高等学校教师*/
	empCareerTypeID("empCareerTypeID"),/*职业资格信息*/
	careerLevelTypeID("careerLevelTypeID"),/*水平评价类*/
	careerAdmissionTypeID("careerAdmissionTypeID"),/*准入类*/
	careerPMPTypeID("careerPMPTypeID"),/*PMP*/
	careerQualificationTypeID("careerQualificationTypeID"),/*资历证书*/
	careerConsultantTypeID("careerConsultantTypeID"),/*咨询类*/
	careerEduTeacherTypeID("careerEduTeacherTypeID"),/*教师类*/
	careerOthersTypeID("careerOthersTypeID"),/*其他证书*/
	TrainingCertTypeID("TrainingCertTypeID");/*人才鉴定证书*/
	
    private String state;

    EmployeePeopleMsgDic_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
