<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
	.exminationManagementTabbale{
		padding-bottom: 0px;
	}
   .exminationManagementTabbale .nav-tabs{
   		top: 0px;
   }
   .exminationManagementTabbale .tab-content{
	   	padding: 0;
	   	height: 100%;
	   	overflow: hidden;
	   	border-top: none;
   }
   .tab-pane{
       padding: 16px 12px;
   }
   .tab-pane#QuestionManagement{
   		padding: 0;
   }
</style>
<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript">
		var isLevelBank = null
		var treeType = null
		PostRequest('/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById', function(res){
			isLevelBank = res?.isLevelBank
			treeType = res.isLevelBank ? 'forlevel' : GetRequest()["type"]
		},{id:GetRequest()["id"]});

	function resizeIframePageWrap(pageName, iframeName, tableName, height) {
		height = height || 40;
		if(iframeName && IsNull(document.getElementById(iframeName).contentWindow.resizeGirdHeight)){
			return;
		}
		$("#"+pageName).css("height", (getClientHeight()- 
				$("#"+pageName).offset().top  - 
				parseInt($(".tabbable").css("margin-bottom") )  - 
				parseInt($(".tabbable").css("padding-bottom") )  
				- parseInt($("#tab-content").css("padding-bottom") ) 
				- parseInt($("#tab-content").css("margin-bottom") )   - 2)
				+"px");
		if(iframeName && tableName){
			if( document.getElementById(iframeName).contentWindow.resizeGirdPageHeight){
				var w = getClientWidth();
				 document.getElementById(iframeName).contentWindow.resizeGirdPageHeight(w);
			}else{
				document.getElementById(iframeName).contentWindow.resizeGirdHeight(tableName, height);
			}	
		}
	} 
	function resizeExaminationGeneralSituationframe(){
		if( IsNull(document.getElementById('ExaminationGeneralSituationframe').contentWindow.resizeGirdHeight )){
			return;
		} 
		
		$("#ExaminationGeneralSituation").css("height", (getClientHeight()- 
				$("#ExaminationGeneralSituation").offset().top  - 
				parseInt($("#tabbable").css("margin-bottom") )  - 
				parseInt($("#tabbable").css("padding-bottom") )  
				-  parseInt($("#tab-content").css("padding-bottom") ) 
				- parseInt($("#tab-content").css("margin-bottom") )   -2 )
				+"px");	
		 document.getElementById('ExaminationGeneralSituationframe').contentWindow.resizeGirdHeight("questionStatistic-table", 40);
		 document.getElementById('ExaminationGeneralSituationframe').contentWindow.resizeGirdHeight("studentStatistic-table", 40); 
	}
	function resizePreExerciseframe(){
		resizeIframePageWrap("PreExercise")
	}
	function resizeStudentManagementframe(){
		resizeIframePageWrap("StudentManagement", "StudentManagementframe", "student-table", 40)
	}

	function resizeExaminationMarkingframe(){
		resizeIframePageWrap("ExaminationMarking", "ExaminationMarkingframe", "examinationMarked-table", 40);		 
	}
	function resizeExaminationMakeframe(){
		resizeIframePageWrap("ExaminationMake")
	}
		
	function resizeQuestionManagementframe(){	
		resizeIframePageWrap("QuestionManagement", "QuestionManagementframe", "question-table", 1);	
	}
	function resizeexaminationSetting(){	
		resizeIframePageWrap("ExaminationSetting")
	}
	function resizeBaseInformationframe(){		
		resizeIframePageWrap("BaseInformation")
	}
	function resizeScoreRankManagementframe(){	
		resizeIframePageWrap("ScoreRankManagement", "ScoreRankManagementframe", "scoreRankTable", 20);
	}
	function resizePreExerciseIframe() {
		resizeIframePageWrap("PreExercise")
	}
	function resizeErrorManagementframe(){	
		resizeIframePageWrap("ErrorManagement", "ErrorManagementframe", "mistakeTable",20);
	}
	//渲染的配置
	var configData = {
		"#ExaminationGeneralSituation": {
			render: function() {
				if(!$("#ExaminationGeneralSituationframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					var iclass=IsNull(GetRequest()["iclass"])?"":GetRequest()["iclass"];
					var type = GetRequest()["type"];
					$("#ExaminationGeneralSituationframe").attr("src","examinationGeneralSituation.jsp?id=" + parentId+ "&pState=" + pState+"&iclass=" + iclass+"&type=" + type);
					$("#ExaminationGeneralSituationframe")[0].onload = function() {
					 	resizeExaminationGeneralSituationframe();
					}
				}else{
					resizeExaminationGeneralSituationframe();
					document.getElementById('ExaminationGeneralSituationframe').contentWindow.location.reload();
				}
			}
		},
		"#ExaminationSetting": {
			render: function() {
				if(!$("#ExaminationSettingframe").attr("src")){
					var pState = GetRequest()["pState"];
					$("#ExaminationSettingframe").attr("src","examinationSetting.jsp?" + "&pState=" + pState);
					$("#ExaminationSettingframe")[0].onload = function() {
						resizeexaminationSetting();
					}
				}else{
					resizeexaminationSetting();
				}
			}
		},
		"#BaseInformation": {
			render: function() {
				if(!$("#BaseInformationframe").attr("src")) {
					var pState = GetRequest()["pState"];
					$("#BaseInformationframe").attr("src","baseInformation.jsp?" + "&pState=" + pState);
					$("#BaseInformationframe")[0].onload = function() {
						resizeBaseInformationframe();
					}
				}else{
					resizeBaseInformationframe();
				}
			}
		},
		"#PreExercise": {
			render: function() {
				if(!$("#PreExerciseframe").attr("src")){
					var pState = GetRequest()["pState"];
					$("#PreExerciseframe").attr("src","preExercise.jsp?" + "&pState=" + pState);
					$("#PreExerciseframe")[0].onload = function() {
						resizePreExerciseIframe();
					}
				}else{
					var childWindow = document.getElementById('PreExerciseframe').contentWindow;
					resizePreExerciseIframe();
					childWindow.reloadQuestionSetting();
				}
			}
		},
		"#QuestionManagement": {
			render: function() {
				if(!$("#QuestionManagementframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#QuestionManagementframe").attr("src","questionManagement.jsp?id=" + parentId + "&treeType="+ treeType+ "&type="+ "forexam" + "&pState=" + pState+"&isLevelBank="+isLevelBank);
					$("#QuestionManagementframe").onload = function() {
						resizeQuestionManagementframe();
					}
				}else{
					var childWindow = document.getElementById('QuestionManagementframe').contentWindow;
					// childWindow.location.reload();
					resizeQuestionManagementframe();
				}
			}
		},
		"#ExaminationMake": {
			render: function() {
				if(!$("#ExaminationMakeframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#ExaminationMakeframe").attr("src","examinationMake.jsp?id=" + parentId + "&pState="+ pState);
					$("#ExaminationMakeframe").onload = function() {
						resizeExaminationMakeframe();
					}
				}else{
					resizeExaminationMakeframe();
					document.getElementById('ExaminationMakeframe').contentWindow.reloadquestionnumber();
				}
			}
		},
		"#StudentManagement": {
			render: function() {
				if(!$("#StudentManagementframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#StudentManagementframe").attr("src", "studentManagement.jsp?id=" + parentId + "&pState=" + pState);
					$("#StudentManagementframe").onload = function() {
						resizeStudentManagementframe();
					}
				}else{
					resizeStudentManagementframe();
				}	
			}
		},
		"#ExaminationMarking": {
			render: function() {
				if(!$("#ExaminationMarkingframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#ExaminationMarkingframe").attr("src","examinationMarking.jsp?id=" + parentId + "&type="+ "forExam" + "&pState=" + pState);
					$("#ExaminationMarkingframe").onload = function() {
						resizeExaminationMarkingframe();
					}
				}else{
					resizeExaminationMarkingframe();
				}
			}
		},
		"#ScoreRankManagement": {
			render: function() {
				if(!$("#ScoreRankManagementframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#ScoreRankManagementframe").attr("src","examinationScoreRank.jsp?id=" + parentId + "&type="+ "forExam" + "&pState=" + pState);
					$("#ScoreRankManagementframe").onload = function() {
						resizeScoreRankManagementframe();
					}
				}else{
					var childWindow = document.getElementById('ScoreRankManagementframe').contentWindow;
					childWindow.reload();
					resizeScoreRankManagementframe();
				}
			}
		},
		"#ErrorManagement": {
			render: function() {
				if(!$("#ErrorManagementframe").attr("src")){
					var parentId = GetRequest()["id"];
					var pState = GetRequest()["pState"];
					$("#ErrorManagementframe").attr("src","errorManagement.jsp?id=" + parentId + "&type="+ "forExam" + "&pState=" + pState);
					$("#ErrorManagementframe").onload = function() {
						resizeErrorManagementframe();
					}
				}else{
					var childWindow = document.getElementById('ErrorManagementframe').contentWindow;
					childWindow.reload();
					resizeErrorManagementframe();
				}
			}
		}
	}
	
	</script>
 
	<div   class="tabbable exminationManagementTabbale" id="tabbable" style="padding: 10px;">
		<ul class="nav nav-tabs" id="myExamnationTab">
			<li class="dropdown active" rootid="1"><a data-toggle="tab"
				href="#ExaminationGeneralSituation"><spring:message code="auto_2325"/></a></li>
			<li class="dropdown" rootid="2"><a data-toggle="tab"
				href="#BaseInformation"><spring:message code="auto_2088"/></a></li>
			<li class="dropdown" rootid="3"><a data-toggle="tab"
				href="#ExaminationSetting"><spring:message code="auto_2326"/> </a></li>
			<li  class="forTrainClass" class="dropdown" rootid="4"><a data-toggle="tab"
				href="#StudentManagement"><spring:message code="auto_2327"/> </a></li>
			<li class="dropdown" rootid="5"><a data-toggle="tab"
				href="#ExaminationMake"><spring:message code="auto_2328"/> </a></li>
			<li class="dropdown" rootid="7"><a data-toggle="tab"
				href="#PreExercise"><spring:message code="auto_2329"/> </a></li>
			<li class="dropdown" rootid="6"><a data-toggle="tab"
				href="#ExaminationMarking"><spring:message code="auto_2018"/> </a></li>
			<li class="dropdown" rootid="8"><a data-toggle="tab"
				href="#QuestionManagement"><spring:message code="auto_2330"/> </a></li>
			<li class="dropdown" rootid="9"><a data-toggle="tab"
				href="#ScoreRankManagement"><spring:message code="auto_2331"/> </a></li>
			<li class="dropdown" rootid="10">
				<a data-toggle="tab" href="#ErrorManagement"><spring:message code='auto_2288'/></a>
			</li>
				<div class="text-right el-col el-col-11"
					style="padding-left: 10px; padding-right:24px;">
					<div class="btn-group"">
						<button  title="<spring:message code='auto_2099'/>" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule"><spring:message code="auto_2099"/></button>
						<button  title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm forTrainClass fromApply" id="publicModule"><spring:message code="z_0054"/></button>
						<button  title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm forTrainClass fromApply" id="stopModule"><spring:message code="auto_2100"/></button>
						<button  title="<spring:message code='auto_803'/>" type="button" class="btn btn-primary btn-sm " id="previewModule"><spring:message code="auto_803"/></button>
		    			
					</div>
				</div>
		</ul>
		<div class="tab-content" id="tab-content">
			<div id="ExaminationGeneralSituation" class="tab-pane fade in active">
				<iframe frameborder="0" id="ExaminationGeneralSituationframe" src="" style="height:100%"
					class="contentframe" width="100%"></iframe>
			</div>
			<div id="BaseInformation" class="tab-pane fade ">
				<iframe frameborder="0" id="BaseInformationframe" src="" style="height:100%"
					class="contentframe" width="100%"></iframe>
			</div>
			<div id="ExaminationSetting" class="tab-pane fade">
				<iframe frameborder="0" id="ExaminationSettingframe" style="height:100%"
					class="contentframe" width="100%"></iframe>
			</div>

			<div id="StudentManagement" class="tab-pane fade forTrainClass">
				<iframe frameborder="0" id="StudentManagementframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe> 
			</div>
			<div id="ExaminationMake" class="tab-pane fade">
				<iframe frameborder="0" id="ExaminationMakeframe" style="height:100%"
					class="contentframe" width="100%"></iframe>
			</div>
			<div id="PreExercise" class="tab-pane fade">
				<iframe frameborder="0" id="PreExerciseframe" class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
			<div id="ExaminationMarking" class="tab-pane fade">
				<iframe frameborder="0" id="ExaminationMarkingframe" src=""
				 class="contentframe" 
					style="height: 100%" width="100%"></iframe>
			</div>
			<div id="QuestionManagement" class="tab-pane fade">
				<iframe frameborder="0" id="QuestionManagementframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
			<div id="QuestionManagement" class="tab-pane fade">
				<iframe frameborder="0" id="QuestionManagementframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
			<div id="ScoreRankManagement" class="tab-pane fade">
				<iframe frameborder="0" id="ScoreRankManagementframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
			<div id="ErrorManagement" class="tab-pane fade">
				<iframe frameborder="0" id="ErrorManagementframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
		</div>
	</div>
<script type="text/javascript">

	function resizePageFunc (href) {
		window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
		configData[href].render();
	}

	$(function() {
		let type= GetRequest()["type"]
		var parentId = GetRequest()["id"];
		var pState = GetRequest()["pState"];

		if(type && type == 'forTrainClass' || type =='forStudyProject'){
			$('#returnModule').text(getLanguage('x_0375'));
			$('#returnModule').attr("title", getLanguage('x_0375'))
			$("#publicModule").hide();
			$("#stopModule").hide();
		}else{
			getPublishState()

		}


		//来自于培训计划实施申请，隐藏返回列表，发布，停止按钮
		if (typeof (GetRequest()["from"]) != 'undefined' && GetRequest()["from"] == "ApplyTrainPlanActive") {
		   	$(".fromApply").hide();
		}	
		 
		
		$("#returnModule").click(function() {
			if(type && type == 'forTrainClass'|| type =='forStudyProject'){
				backRoutePath(1,false,'&from=examinationPage')
				return
			}
			backRoutePath(1);
		});
		
		$("#publicModule").click(function() {
			$('#publicModule').attr('disabled',true)
			$('#stopModule').attr('disabled',true)
			PostRequest("publishOrStopExamination",function(data) {
				if (data["result"] == "success") {
					$("#publicModule").hide();
					$("#stopModule").show();
					sessionStorage.setItem("examPubState", '1');
				} else {
					OpenMsgDlg(data["param"]);
				}
				$('#publicModule').attr('disabled',false)
				$('#stopModule').attr('disabled',false)

			}, {"id": parentId  })
		});

		$("#stopModule").click(function() {
			$('#publicModule').attr('disabled',true)
			$('#stopModule').attr('disabled',true)
			PostRequest("publishOrStopExamination", function(data) {
				if (data["result"] == "success") {
					$("#publicModule").show();
					$("#stopModule").hide();
					sessionStorage.setItem("examPubState", '0');
				} else {
					OpenMsgDlg(data["param"]);
				}
				$('#publicModule').attr('disabled',false)
				$('#stopModule').attr('disabled',false)
			}, {"id":parentId })
		});
		$("#previewModule").click(function() {
			///查询考试对应的试卷rootId
			PostRequest("selectExaminationById", function(data) {
				var rootId = data["paperId"];
				if (IsNull(rootId)) {
					OpenMsgDlg(""+getLanguage("auto_2290")+"");
					return;
				}
				var param = {
					"id" : rootId,
					"parentId" : parentId,
					"rootId" : parentId,
					"type" : "forexam"
				};
				window.top.openExaminationView(param);
			}, {
				"id" : parentId
			});
		});
		if (typeof (type) != 'undefined' && (type == "forTrainClass" || type == "forInduction" || type == "forStudyProject")) {
			$(".forTrainClass").hide();
		}
		let currentTabId = ''
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
			var target = $(this).attr("href");
			resizePageFunc(target);
			currentTabId = target
			
		});
		
		$('#myExamnationTab a[data-toggle="tab"]').on('click', function (e) {
			
            if (currentTabId == '#BaseInformation' && !parseInt(sessionStorage.getItem("examPubState"))) {
				document.getElementById('BaseInformationframe').contentWindow.saveBasicInfo('parent')
			}
        });
		$("#back").click(function() {
			if (!IsNull(GetRequest()["backid"])) {
				parent.AddItem(sGet((GetRequest()["backid"])));
			} else {
				parent.AddItem("trainWeb/ExaminationPageFolder/examinationHomePage.jsp");
			}
		});
		$("iframe").each(
			function(i, v) {
				$(v).attr("height",(getClientHeight()- $(".tab-content").offset().top - 50)+ "px");
			}
		);
		if(window.parent.g_RouteVue.extendInfo && window.parent.g_RouteVue.extendInfo[window.location.href]){
			var extendInfo = window.parent.g_RouteVue.extendInfo[window.location.href];
			if(extendInfo.tab){
				$('a[data-toggle="tab"][href='+extendInfo.tab+']').tab("show");
				configData[extendInfo.tab].render();
			}else{
				configData["#ExaminationGeneralSituation"].render();
				window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
			}
		}else{
            configData["#ExaminationGeneralSituation"].render();
			window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
		}	
	})

	function getPublishState() {
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById", function (res) {
			
			let publishState=res.state;
			sessionStorage.setItem("examPubState",publishState);
			
			if(res.state ==1){
				$("#publicModule").hide();
				$("#stopModule").show();
			}else{
				$("#publicModule").show();
				$("#stopModule").hide();
			}
		},{"id":GetRequest()["id"]});
	}

	function iframeResizeLoad() {
		var aDom = $(".tabbable .active").find('a[data-toggle="tab"]');
		var aDomHref = "";
		if(aDom && aDom.length === 1){
			aDomHref = aDom.attr("href");
			resizePageFunc(aDomHref);
		}
	}
</script>
</form>
</body>
</html>
