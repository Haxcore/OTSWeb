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
	.questionnaireTabbable{
		padding-bottom: 0px;
	}
   .questionnaireTabbable .nav-tabs{
   		top: 0px;
   }
   .questionnaireTabbable .tab-content{
	   	padding: 0;
	   	height: 100%;
	   	overflow: hidden;
	   	border-top: none;
   }
   .tab-pane{
       padding: 16px 12px;
   }
   .tab-pane#page2{
   		padding: 0;
   }
</style>
<body>
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<div class="tabbable questionnaireTabbable" style="padding: 10px;" id="tabbable">
			<ul class="nav nav-tabs" id="myQuestionnaireTab">
				<li class="active page1" rootid="2"><a data-toggle="tab"href="#page1"> <spring:message code="auto_2088"/> </a></li>

				<li rootid="1" class="page2" id="page2header"><a data-toggle="tab" href="#page2"> <spring:message code="auto_2374"/> </a></li>

				<li class="dropdown" rootid="3"><a data-toggle="tab"
					href="#page3"> <spring:message code="auto_2375"/> </a></li>
					
					<li class="dropdown" rootid="5"><a data-toggle="tab"
					href="#page5"> <spring:message code="auto_1967"/> </a></li>
					
				<li class="dropdown page4 forStudyProject" rootid="4"><a data-toggle="tab"
					href="#page4"> <spring:message code="auto_2376"/> </a></li>
                 <div class="text-right el-col el-col-11"
					style="padding-left: 10px; padding-right:24px;">
					<div class="btn-group"">
					
						<button  title="<spring:message code='auto_2099'/>" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule"><spring:message code="auto_2099"/></button>
						<button  title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm forCourse fromApply" id="publicModule"><spring:message code="z_0054"/></button>
						<button  title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm forCourse fromApply" id="stopModule"><spring:message code="auto_2100"/></button>
						<button  title="<spring:message code='auto_803'/>" type="button" class="btn btn-primary btn-sm" id="previewModule"><spring:message code="auto_803"/></button>
		    			
					</div>
				</div>

			</ul>

			<div class="tab-content" id="tab-content">
				<div id="page1" class="tab-pane fade in active page1"></div>

				<div id="page2" class="tab-pane fade page2">

					<iframe frameborder="0" id="QuestionManagementframe" style="height:100%" src=""
						class="contentframe" width="100%"></iframe>

				</div>

				<div id="page3" class="tab-pane fade">
					<iframe frameborder="0" id="page3frame" style="height:100%" src="" class="contentframe"
						width="100%"></iframe>
				</div>
 
 	<div id="page5" class="tab-pane fade">
				<iframe frameborder="0" id="page5frame" style="height:100%" src="" class="contentframe"
						width="100%"></iframe>
				</div>
				
				<div id="page4" class="tab-pane fade page4">
					<iframe frameborder="0" id="page4frame" style="height:100%" src="" class="contentframe"
						width="100%"></iframe>
				</div>


			</div>
		</div>
		
	</form>
	<script type="text/javascript">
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
	
		function resizeQuestionnaireQuestionManagementframe() {
			resizeIframePageWrap("page2", "QuestionManagementframe", "grid-table", 20);
		}
		
		function resizePage3frame() {
			resizeIframePageWrap("page3", "page3frame", "dataTable", 20);
		}
		
		function resizePage5frame() {
			resizeIframePageWrap("page5", "page5frame", "taskStatistic-table", 20);
		}
		function resizeMemberTableframe() {
			resizeIframePageWrap("page4", "page4frame", "MemberTable", 20);
		}
		
		var configData = {
			"#page1": {
				render: function() {
					var pubParam="&public="+GetRequest()["public"]
					if(!$("#page1").html()){
						$.get("qunestionnairePage/basicInfo.jsp?type="+GetRequest()["type"]+pubParam, function(ret) {
							$("#page1").html(ret);
						});
					}
				}
			},
			"#page2": {
				render: function() {
					if(!$("#QuestionManagementframe").attr("src")) {
						var pubParam="&public="+GetRequest()["public"]
						$("#QuestionManagementframe").attr("src","createQuestionnaire.jsp?id=" + GetRequest()["id"] + pubParam + "&ownerid="+GetRequest()["ownerid"] + "&type="+GetRequest()["type"]);
						$("#QuestionManagementframe")[0].onload = function() {
							resizeQuestionnaireQuestionManagementframe();
						}
					}else{
						resizeQuestionnaireQuestionManagementframe();
					}
				}
			},
			"#page3": {
				render: function() {
					if(!$("#page3frame").attr("src")) {
						var pubParam="&public="+GetRequest()["public"]
						$("#page3frame").attr("src","qunestionnairePage/questionnaireData.jsp?id="+ GetRequest()["id"] + "&ownerid="+GetRequest()["ownerid"]  + "&type="+GetRequest()["type"]) ;
						$("#page3frame")[0].onload = function() {
							resizePage3frame();
						}
					}else{
						resizePage3frame();
						if(document.getElementById('page3frame').contentWindow && document.getElementById('page3frame').contentWindow.reCreateGrid){
							document.getElementById('page3frame').contentWindow.reCreateGrid();//刷新列表的数据(包括表头数据)
						}
					}
				}
			},
			"#page4": {
				render: function() {
					if(!$("#page4frame").attr("src")) {
						var pubParam="&public="+GetRequest()["public"]
						$("#page4frame").attr("src","qunestionnairePage/questionnaireEmployeeMgr.jsp?id="+ GetRequest()["id"] +pubParam+ "&ownerid="+GetRequest()["ownerid"] + "&type="+GetRequest()["type"]);
						$("#page4frame")[0].onload = function() {
							resizeMemberTableframe();
						}
					}else{
						resizeMemberTableframe();
					}
				}
			},
			"#page5":{
				render: function() {
					if(!$("#page5frame").attr("src")){
						var pubParam="&public="+GetRequest()["public"]
						$("#page5frame").attr("src","qunestionnairePage/questionnaireReport.jsp?id="+ GetRequest()["id"] + "&ownerid="+GetRequest()["ownerid"]  + "&type="+GetRequest()["type"]) ;
						$("#page5frame")[0].onload = function() {
							resizePage5frame();
						}
					}else{
						resizePage5frame();
						if(document.getElementById('page5frame').contentWindow && document.getElementById('page5frame').contentWindow.reload ){
							document.getElementById('page5frame').contentWindow.reload();
						}
					}
				}
			}
		}
        function iframseFunc(target){
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: target});
			configData[target].render();
        }
		$(function() {
			let type= GetRequest()["type"]

			if(type && type == 'forCourseNaire'){
				$('#returnModule').text(getLanguage('x_0509'));
				$('#returnModule').attr("title", getLanguage('x_0509'))
			}else if( type =='forStudyProject'){
				$('#returnModule').text(getLanguage('x_0510'));
				$('#returnModule').attr("title", getLanguage('x_0510'))
			}
			if(type == 'forStudyProject'){
				$("#publicModule").hide();
		        $("#stopModule").hide();
			}else{
				if(!!parseInt(sessionStorage.getItem("questionnairePubState"))){//问卷已发布
					$("#publicModule").hide();
					$("#stopModule").show();
				}else{
					$("#publicModule").show();
					$("#stopModule").hide();
				}
			}
			
			
			$("#returnModule").click(
				function() {
					if(type && type == 'forCourseNaire' ||type =='forStudyProject'){
						backRoutePath(1,false,'&from=questionnaire')
						return
					}										
					backRoutePath(1);
			});
			$("#publicModule").click(
						function() {
							PostRequest("/mainFrame/trainWeb/publishOrSteopQuestionnaire",
									function(data) {
								     if (data["result"] == "success") {
									$("#publicModule").hide();
									$("#stopModule").show();
									sessionStorage.setItem("questionnairePubState", '1');
								     } else {
									OpenMsgDlg(data["param"]);
								    }
				
									}, {"id":  GetRequest()["id"]  })
						});

			$("#stopModule").click(
						function() {
							PostRequest("/mainFrame/trainWeb/publishOrSteopQuestionnaire",
									function(data) {
								
								   if (data["result"] == "success") {
										$("#publicModule").show();
										$("#stopModule").hide();
										sessionStorage.setItem("questionnairePubState", '0');
									     } else {
										OpenMsgDlg(data["param"]);
									    }
									}, {"id": GetRequest()["id"] })
						});
			
			if (typeof (type) != 'undefined' && (type == "forCourse" || type == "forCourseNaire")) {
				$(".forCourse").hide();
			}else if(type =='forStudyProject'){
				$(".forStudyProject").hide();
			}
			if (typeof (GetRequest()["from"]) != 'undefined' && (GetRequest()["from"] == "ApplyTrainPlanActive"  )) {
				$(".fromApply").hide();
			}

			$("#previewModule").click(function() {
				openQuestionnarieView({"id": GetRequest()["id"]});
			});		
			if(GetRequest()["type"] == "forCourseNaire"){
					 $(".page4").hide();
					 $(".page1").hide();
			 }
			// 特殊的哦
			if(window.parent.g_RouteVue.extendInfo && window.parent.g_RouteVue.extendInfo[window.location.href]){
				var extendInfo = window.parent.g_RouteVue.extendInfo[window.location.href];
				if(extendInfo.tab){
					$('a[data-toggle="tab"][href='+extendInfo.tab+']').tab("show");
					configData[extendInfo.tab].render();
				}else{
					if(GetRequest()["type"] == "forCourseNaire"){
						$('a[data-toggle="tab"][href="#page2"]').tab("show");
					}else{
						configData["#page1"].render();
						window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
					}
				}
			}else{
				if(GetRequest()["type"] == "forCourseNaire"){
					$('a[data-toggle="tab"][href="#page2"]').tab("show");
				}else{
					configData["#page1"].render();
					window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
				}
			}	
			let currentTabId = '#page1'
			$('a[data-toggle="tab"]').on("shown.bs.tab", function(e) {				
				var target=$(this).attr("href");
				iframseFunc(target)
				currentTabId = target
			});
			$('#myQuestionnaireTab a[data-toggle="tab"]').on('click', function (e) {
				
				if (currentTabId == '#page1' && !parseInt(sessionStorage.getItem("questionnairePubState"))) {
					saveBasicInfo('parent')
				}
			});
		
		});
		function iframeResizeLoad() {
			var aDom = $(".tabbable .active").find('a[data-toggle="tab"]');
			var aDomHref = "";
			if(aDom && aDom.length === 1){
				aDomHref = aDom.attr("href");
				iframseFunc(aDomHref);
			}
		}
	</script>
</body>
</html>
