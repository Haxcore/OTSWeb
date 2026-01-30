package com.supcon.TableObj;

public enum TableFieldRole {
	role_employee("employee"),
	role_jqgrid("jqgrid"),
	role_trainGoal("trainGoal"),
	role_mulinput("mulinput"),
	role_trainClass("trainClass"),
	role_applyCourse("applyCourse"),
	role_listbutton("listbutton"),
	role_singleinput("singleinput"),
	role_videoStyle("videoStyle"),
	role_videoFile("videoFile"),
	role_applyTeacher("applyTeacher"),
	role_applyLecCourse("applyLecCourse"),
	role_applyLecCourseImg("applyLecCourseImg"),
	role_applyLecCourseType("applyLecCourseType"),
	role_applyLecCourseWf("applyLecCourseWf"),
	role_applyLecCoursePlan("applyLecCoursePlan"),
	role_applyDeparment("role_applyDeparment"),
	role_datetime("datetime"),
	role_applyImplePlan("role_applyImplePlan"),
	role_applyProjectPlan("role_applyProjectPlan"),
	role_applyOnlyTrainPlan("role_applyOnlyTrainPlan"),
	role_applyQuestionnaireType("role_applyQuestionnaireType"),
	role_applySGroup("applySGroup"),
	role_applyTalentTrain("role_applyTalentTrain"),
	role_applyTalentTrainType("role_applyTalentTrainType"),
	role_applyPersonalSuggestionType("role_applyPersonalSuggestionType"),
	role_applyLecturerProfessionalType("role_applyLecturerProfessionalType"),
	role_applyLecturerLevelType("role_applyLecturerLevelType"),
	role_applyCompetition("applyCompetition");
    private String state;

    TableFieldRole(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
