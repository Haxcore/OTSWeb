<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>											
<%@ include file="../commonResource/jsp/head.jsp"%>
<style>
	html,body{
		margin: 0px;
		height: 100%;
	    overflow: hidden;
	}
	.tab-content{
		padding: 0px;
	}
	.tabbable{
	    height: 100%;
	    box-sizing: border-box;
	    display: flex;
	    flex-direction: column;
	}
	.tabbable .tab-content{
		flex: 1;
	}
	.tab-content>div{
		height: 100%;
	}
</style>
</head>
<body>
	<div class="tabbable" style="padding: 10px">
		<ul class="nav nav-tabs" id="myTab">
			<li class="dropdown active" rootid="1"><a data-toggle="tab" href="#Question"><spring:message code="auto_2498"/> </a></li>
			<li class="dropdown" rootid="2"><a data-toggle="tab" href="#InquiryQuestion"><spring:message code="auto_2499"/> </a></li>
			<!-- <li class="dropdown" rootid="7"><a data-toggle="tab" href="#levelBank"><spring:message code="y_0019"/></a></li> -->
			<li class="dropdown" rootid="2"><a data-toggle="tab" href="#Question_Departs"><spring:message code='x_0657'/></a></li>
			<!-- <li class="dropdown"  rootid="3"><a data-toggle="tab" href="#Courseware"><spring:message code="auto_1681"/></a></li> -->
			<li class="dropdown" rootid="4"><a data-toggle="tab" href="#Teacher"> <spring:message code="auto_1659"/> </a></li>
			<li class="dropdown" rootid="5"><a data-toggle="tab" href="#TrainInstitution"><spring:message code="auto_1939"/> </a></li>
			<li class="dropdown" rootid="6"><a data-toggle="tab" href="#TrainSpace"><spring:message code="auto_2344"/> </a></li>
			<li class="dropdown" rootid="8"><a data-toggle="tab" href="#practiceChallenge"><spring:message code="y_0107"/> </a></li>
		</ul>
		<div class="tab-content">
		
			<div id="Question" class="tab-pane fade in active">
				<iframe frameborder="0" id="Questionframe"  class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="InquiryQuestion" class="tab-pane fade">
				<iframe frameborder="0" id="InquiryQuestionframe"   class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<!-- <div id="levelBank" class="tab-pane fade">
				<iframe frameborder="0" id="levelBankframe"   class="contentframe" width="100%" height="100%"></iframe>
			</div> -->
			<div id="Question_Departs" class="tab-pane fade">
				<iframe frameborder="0" id="Question_Departsframe"   class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="Courseware" class="tab-pane fade">
				<iframe frameborder="0" id="Coursewareframe"   class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="Teacher" class="tab-pane fade">
				<iframe frameborder="0" id="Teacherframe"  class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="TrainInstitution" class="tab-pane fade">
				<iframe frameborder="0" id="TrainInstitutionframe"    class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="TrainSpace" class="tab-pane fade">
				<iframe frameborder="0" id="TrainSpaceframe"     class="contentframe" width="100%" height="100%"></iframe>
			</div>
			<div id="practiceChallenge" class="tab-pane fade">
				<iframe frameborder="0" id="practiceChallengeFrame"     class="contentframe" width="100%" height="100%"></iframe>
			</div>
		</div>
	</div>

</body>
<script type="text/javascript">
var parentId = GetRequest()["id"];
var configData = {
	"#InquiryQuestion": {
		render: function() {
			if(!$("#InquiryQuestionframe").attr("src")){
				$("#InquiryQuestionframe").attr("src","./ExaminationPageFolder/questionManagement.jsp?type=forInquiryresource");
				$("#InquiryQuestionframe")[0].onload = function() {
					resizeframe("#InquiryQuestion")
					console.error("onload")
				}
			}else{
				resizeframe("#InquiryQuestion")
			}
		}
	},
	"#Teacher": {
		render: function() {
			if(!$("#Teacherframe").attr("src")){
				$("#Teacherframe").attr("src","trainTeacher.jsp");
				$("#Teacherframe")[0].onload = function() {
					resizeframe("#Teacher");
					console.error("onload")
				}
			}else{
				document.getElementById('Teacherframe').contentWindow.reload();
				resizeframe("#Teacher")
			}
		}
	},
	// "#levelBank": {
	// 	render: function() {
	// 		if(!$("#levelBankframe").attr("src")){
	// 			$("#levelBankframe").attr("src","./ExaminationPageFolder/questionManagement.jsp?type=forlevel");
	// 			$("#levelBankframe")[0].onload = function() {
	// 				resizeframe("#levelBank")
	// 				console.error("onload")
	// 			}
	// 		}else{
	// 			resizeframe("#levelBank")
	// 		}
	// 	}
	// },
	
	"#TrainInstitution": {
		render: function() {
			if(!$("#TrainInstitutionframe").attr("src")) {
				$("#TrainInstitutionframe").attr("src","trainInstitution.jsp");
				$("#TrainInstitutionframe")[0].onload = function() {
					resizeframe("#TrainInstitution")
					console.error("onload")
				}
			}else{
				resizeframe("#TrainInstitution")
			}
		}
	},
	"#TrainSpace": {
		render: function() {
			if(!$("#TrainSpaceframe").attr("src")) {
				$("#TrainSpaceframe").attr("src","trainSpace.jsp");
				$("#TrainSpaceframe")[0].onload = function() {
					resizeframe("#TrainSpace")
					console.error("onload")
				}
			}else{
				resizeframe("#TrainSpace")
			}
		}
	},
	"#practiceChallenge":{
		render: function() {
			if(!$("#practiceChallengeFrame").attr("src")) {
				$("#practiceChallengeFrame").attr("src","practiceChallenge.jsp");
				$("#practiceChallengeFrame")[0].onload = function() {
					resizeframe("#practiceChallenge")
					console.error("onload")
				}
			}else{
				resizeframe("#practiceChallenge")
			}
		}
	},
	"#Courseware": { //课件暂时被注释了
		render: function() {
			if(!$("#Coursewareframe").attr("src")){
				$("#Coursewareframe").attr("src","courseware.jsp");
				$("#Coursewareframe")[0].onload = function() {
					resizeframe("#Courseware")
					console.error("onload")
				}
			}else{
				resizeframe("#Courseware")
			}
		}
	},
	"#Question": {
		render: function() {
			if(!$("#Questionframe").attr("src")){
				$("#Questionframe").attr("src","./ExaminationPageFolder/questionManagement.jsp?type=forresource");
				$("#Questionframe")[0].onload = function() {
					resizeframe()
					console.error("onload")
				}
			}else{
				resizeframe()
			}
		}
	},
	"#Question_Departs": {
		render: function() {
			if(!$("#Question_Departsframe").attr("src")){
				$("#Question_Departsframe").attr("src","./authority/questionRepository_department.jsp");
				$("#Question_Departsframe")[0].onload = function() {
					resizeframe("#Question_Departs")
					console.error("onload")
				}
			}else{
				resizeframe("#Question_Departs")
			}
		}
	},
}
function resizeframe(target){
	if(!target){
		var aDom = $(".tabbable .active").find('a[data-toggle="tab"]');
		var aDomHref = "";
		if(aDom && aDom.length === 1){
			target = aDom.attr("href");
		}
	}
	var heightSet =  getClientHeight()-$(".tab-content").offset().top - 15; 
	var heightSetContent = 2
	switch(target){
		case "#InquiryQuestion": 
			//$(document.getElementById('InquiryQuestionframe')).height(heightSet);
			var resizeGirdHeight = document.getElementById('InquiryQuestionframe').contentWindow.resizeGirdHeight;
			resizeGirdHeight && resizeGirdHeight("question-table", heightSetContent  );
			break;
		case "#Teacher": 
			//$(document.getElementById('Teacherframe')).height(heightSet);
			document.getElementById('Teacherframe').contentWindow.resizeGirdHeight("trainTeacher-table", heightSetContent);
			break;
		// case "#levelBank": 
		// 	let resizeGirdHeight7 = document.getElementById('levelBankframe').contentWindow.resizeGirdHeight;
		// 	resizeGirdHeight7 && resizeGirdHeight7("question-table", heightSetContent  );
		// 	break;
		case "#TrainInstitution": 
			//$(document.getElementById('TrainInstitutionframe')).height(heightSet);
			document.getElementById('TrainInstitutionframe').contentWindow.resizeGirdHeight("trainInstitution-table", heightSetContent );
			break;
		case "#TrainSpace": 
			// $(document.getElementById('TrainSpaceframe')).height(heightSet);
			document.getElementById('TrainSpaceframe').contentWindow.resizeGirdHeight("trainSpace-table", heightSetContent);
			break;
		case "#practiceChallenge": 
			document.getElementById('practiceChallengeFrame').contentWindow.resizeGirdHeight("practiceChallenge-table", heightSetContent);
			break;
		case "#Courseware": 
			// $(document.getElementById('Coursewareframe')).height(heightSet);	
		    document.getElementById('Coursewareframe').contentWindow.resizeGirdHeight("grid-table",heightSetContent  );
		    break;
		case "#Question_Departs": 
			// $(document.getElementById('Coursewareframe')).height(heightSet);	
		    document.getElementById('Question_Departsframe').contentWindow.resizeGirdHeight("repoAuth-table",heightSetContent  );
		    break;
		default: 
			// $(document.getElementById('Questionframe')).height(heightSet);
		 	document.getElementById('Questionframe').contentWindow.resizeGirdHeight("question-table", heightSetContent  );
			break;
	}	 
}
function iframeResizeLoad() {
	var aDom = $(".tabbable .active").find('a[data-toggle="tab"]');
	var aDomHref = "";
	if(aDom && aDom.length === 1){
		aDomHref = aDom.attr("href");
		resizePageFunc(aDomHref);
	}
}
function resizePageFunc(href) {
	window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
	configData[href].render();
}
$(function(){
	$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
		var target=$(this).attr("href");
		resizePageFunc(target);
	});
	if(window.parent.g_RouteVue.extendInfo && window.parent.g_RouteVue.extendInfo[window.location.href]){
		var extendInfo = window.parent.g_RouteVue.extendInfo[window.location.href];
		if(extendInfo.tab){
			configData[extendInfo.tab].render();
			$('a[data-toggle="tab"][href='+extendInfo.tab+']').tab("show");
		}else{
			configData["#Question"].render();
			window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
		}
	}else{
        configData["#Question"].render();
		window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
	}
})

</script>
</html>
