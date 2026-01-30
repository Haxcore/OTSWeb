<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../../commonResource/theme/dist/css/AdminLTE.css">
</head>
<style>
	.trainClassTabbable{
		padding-bottom: 0px;
		display: flex;
		flex-direction: column;
	}
   .trainClassTabbable .nav-tabs{
   		top: 0px;
   }
   .trainClassTabbable .tab-content{
	   	padding: 0;
	   	flex: 1;
	   	overflow: hidden;
   }
   .tab-pane{
       padding: 16px 12px;
       padding-bottom: 0px;
   }
   .nav-tabs-wrap{
   		display: flex;
	    border-bottom: 1px solid #C5D0DC;
	    position: relative;
        align-items: center;
   }
   .nav-tabs-wrap .nav-tabs{
   		display: flex;
   		border-bottom: none;
   		top: -1px;
   		flex: 1;
   }
    .nav-tabs-wrap .nav-tabs>li{
   	    max-width: 130px;
    }
    .nav-tabs-wrap .nav-tabs>li a{
    	border-bottom: none;
    	height: 100%;
    }
    .nav-tabs-wrap .nav-tabs>li.active{
    	border-bottom: 1px solid #fff;
   	    margin-bottom: -5px;
    }
   
</style>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	<script type="text/javascript">
	// function resizeIframePageWrap(pageName, iframeName, tableName, height) {
	// 	height = height || 40;
	// 	if(iframeName && IsNull(document.getElementById(iframeName).contentWindow.resizeGirdHeight)){
	// 		return;
	// 	}
	// 	$("#"+pageName).css("height", (getClientHeight()- 
	// 			$("#"+pageName).offset().top  - 
	// 			parseInt($(".tabbable").css("margin-bottom") )  - 
	// 			parseInt($(".tabbable").css("padding-bottom") )  
	// 			- parseInt($("#tab-content").css("padding-bottom") ) 
	// 			- parseInt($("#tab-content").css("margin-bottom") )   - 2)
	// 			+"px");
	// 	if(iframeName && tableName){
	// 		if( document.getElementById(iframeName).contentWindow.resizeGirdPageHeight){
	// 			var w = getClientWidth();
	// 			 document.getElementById(iframeName).contentWindow.resizeGirdPageHeight(w);
	// 		}else{
	// 			document.getElementById(iframeName).contentWindow.resizeGirdHeight(tableName, height);
	// 		}	
	// 	}
	// }


	function resizeIframePageWrap(id1, id2, name, height) {
			name = name || "grid-table";
			height =  0;
			if( IsNull(id2)  ||  IsNull(document.getElementById(id2).contentWindow.resizeGirdHeight )){	 
				return;
			} 
			$("#"+id1).css("height", (getIframeHeight()- $("#"+id1).offset().top -2 ) +"px");	
			if( document.getElementById(id2).contentWindow.resizeGirdPageHeight){
				 var w = getIframeWidth();
				 document.getElementById(id2).contentWindow.resizeGirdPageHeight(w);
			}else{
				document.getElementById(id2).contentWindow.resizeGirdHeight(name, height);
			}		
        }



	function resizePage1Pageframe(){
		resizeIframePageWrap("page1", "page1Page", "studentStatistic-table", 30)
	}	
	
	function resizePage6Pageframe(){
		resizeIframePageWrap("page6", "page6Page", "markTable", 20)
	}	
	

	function resizePage4Pageframe(){
		resizeIframePageWrap("page4", "page4Page", "MemberTable", 20)
	}	
	function resizePage3Pageframe(){
		resizeIframePageWrap("page3", "page3Page", "courseTaskTable", 20)
	}	
	function resizePage2Pageframe(){
		//resizeIframePageWrap("page2","page2Page");
		$("#page2").css("height", (getIframeHeight()- $("#page2").offset().top - 12 )+"px");	

	}
	
	function resizecourseQuestionMgrframe(){
		resizeIframePageWrap("page8", "page8Page", "questionTable", 20)
	}
	function resizepaperPageframe(){
		resizeIframePageWrap("page9", "paperPage", "paperTable", 40)
	}
	function resizecommentPageframe(){
		resizeIframePageWrap("page10", "page10Page", "classCommentTable", 20)
	}
	 
	function resizecourseMarkMgrframe(){
		resizeGirdHeight("markTable", 50+$("#myTrainClassTab").height());//$(".tab-content").offset().top  );
	}
	function resizeReportPageframe(){
		console.error("debugger")
		resizeIframePageWrap("page5", "reportPage", "examinationMarked-table", 40);
		document.getElementById("reportPage").contentWindow.resizeGirdHeight("examinationMarking-table", 40);
	}
	var configData = {
		"#page1": {
			render: function() {
				if(!$("#page1Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page1Page").attr("src","/mainFrame/trainWeb/TrainClass/TrainClassStatistic.jsp?id="+parentId);
					$("#page1Page").onload = function() {
						resizePage1Pageframe();
					}
				}else{
					resizePage1Pageframe();
					document.getElementById('page1Page').contentWindow.reload();
				}
			}
		},
		"#page2":{
			render: function() {
				if(!$("#page2Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page2Page").attr("src","/mainFrame/trainWeb/TrainClass/basicInfo.jsp?id="+parentId);
					$("#page2Page")[0].onload = function() {
						resizePage2Pageframe();
					}
				}else{
					resizePage2Pageframe();
				}
			}
		},
		"#page3": {
			render: function() {
				if(!$("#page3Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page3Page").attr("src","/mainFrame/trainWeb/TrainClass/TrainTask.jsp?id="+parentId +"&from="+GetRequest()["from"]);
					$("#page3Page")[0].onload = function() {
						resizePage3Pageframe();
					}
				}else{
					resizePage3Pageframe();
				}
			}
		},
		"#page4": {
			render: function() {
				if(!$("#page4Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page4Page").attr("src","/mainFrame/trainWeb/TrainClass/memberMgr.jsp?id="+parentId);
					$("#page4Page")[0].onload = function() {
						resizePage4Pageframe();
					}
				}else{
					resizePage4Pageframe();
				}
			}
		},
		"#page5": {
			render: function() {
				if(!$("#reportPage").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#reportPage").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/examinationMarking.jsp?id="+GetRequest()["id"] +"&type=forTrainClass");
					$("#reportPage")[0].onload = function() {
						resizeReportPageframe();
					}
				}else{
					resizeReportPageframe();
				}
			}
		},
		"#page6": {
			render: function() {
				if(!$("#page6Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page6Page").attr("src","/mainFrame/trainWeb/TrainClass/TrainCourseMark.jsp?id="+parentId);
					$("#page6Page")[0].onload = function() {
						resizePage6Pageframe();
					}
				}else{
					resizePage6Pageframe();
				}
			}
		},
		"#page7": {
			render: function() {
				
			}
		},
		"#page8":{
			render: function() {
				if(!$("#page8Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page8Page").attr("src","/mainFrame/trainWeb/TrainClass/TaskQuestionAnswerMgr.jsp?id="+parentId);
					$("#page8Page")[0].onload = function() {
						resizecourseQuestionMgrframe();
					}
				}else{
					resizecourseQuestionMgrframe();
				}
			}
		},
		"#page9":{
			render: function() {
				if(!$("#paperPage").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#paperPage").attr("src","/mainFrame/trainWeb/course/coursePaperMgr.jsp?id="+parentId +"&type=forCourse");
					$("#paperPage")[0].onload= function()  {
						resizepaperPageframe();
					}
				}else{
					resizepaperPageframe();
				}
			}
		},
		"#page10":{
			render: function() {
				if(!$("#page10Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page10Page").attr("src","/mainFrame/trainWeb/TrainClass/TrainClassCommentMgr.jsp?id="+parentId);
					$("#page10Page")[0].onload = function() {
						resizecommentPageframe();
					}
				}else{
					resizecommentPageframe();
				}
			}
		}
	}

	</script>
	 <div class="tabbable trainClassTabbable" style="padding:10px;padding-bottom: 0px;height: 100%;overflow: hidden" id="tabbable">
		<div class="nav-tabs-wrap">
			<ul class="nav nav-tabs" id="myTrainClassTab">
				<li class="active" rootid="2">
					<a data-toggle="tab" href="#page1"> 
						<spring:message code="auto_2472"/>
					</a>
				</li>

				<li  rootid="1">
					<a data-toggle="tab" href="#page2" >
					 
						 <spring:message code="auto_2088"/>
					</a>
				</li>

				<li class="dropdown"  rootid="3">
					 <a data-toggle="tab" href="#page3">
						<spring:message code="auto_2473"/> 
					</a>
				</li>

				<li class="dropdown" rootid="4">
					 <a data-toggle="tab" href="#page4">
						<spring:message code="auto_2090"/> 
					</a>
				</li>
				 
				<li class="dropdown" rootid="4">
					 <a data-toggle="tab" href="#page5">
						<spring:message code="auto_2018"/> 
					</a>
				</li>
				<li class="dropdown" rootid="4">
					 <a data-toggle="tab" href="#page6">
						<spring:message code="auto_2091"/> 
					</a>
				</li>
				
				<li class="dropdown" rootid="4" style="display:none">
					 <a data-toggle="tab" href="#page7">
						<spring:message code="auto_2474"/> 
					</a>
				</li>
				
				<li class="dropdown" rootid="4">
					 <a data-toggle="tab" href="#page8">
						<spring:message code="auto_2092"/> 
					</a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page10">
					   <spring:message code="auto_2093"/> 
				   </a>
			   </li>

				<div class="text-right el-col el-col-11" style="padding-left: 10px; padding-right:24px;  position: absolute;right: 0;">
					<div class="btn-group"">
								
					<button  title=" <spring:message code='auto_2099' />" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule">
					<spring:message code="auto_2099" /></button>
					<button title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm fromApply"
						id="publicModule">
						<spring:message code="z_0054" />
					</button>
					<button title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm fromApply"
						id="stopModule">
						<spring:message code="auto_2100" />
					</button>
					<button title="<spring:message code='auto_803'/>" type="button" class="btn btn-primary btn-sm" id="previewModule"
						style="display: none;">
						<spring:message code="auto_803" />
					</button>
				</div>
				</div>
				
			</ul>
		</div>

			<div class="tab-content" id="tab-content">
				<div id="page1" class="tab-pane fade in active">
						<iframe frameborder="0" id="page1Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				
				</div>

				<div id="page2" class="tab-pane fade">
					<iframe frameborder="0" id="page2Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				
				</div>

				<div id="page3" class="tab-pane fade">  
					 	<iframe frameborder="0" id="page3Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				</div>
				<div id="page4" class="tab-pane fade">
				 	<iframe frameborder="0" id="page4Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				
				 	</div>
				 	
				  <div id="page5" class="tab-pane fade">
				 		<iframe frameborder="0" id="reportPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
				 	</div>
				 	
				 	<div id="page6" class="tab-pane fade">
				 	<iframe frameborder="0" id="page6Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				
				 	</div>
				 	
				 	<div id="page7" class="tab-pane fade">
				 
				 	</div>
				 	
				 	<div id="page8" class="tab-pane fade">
				  			<iframe frameborder="0" id="page8Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
				
					</div>
					<div id="page10" class="tab-pane fade">
						<iframe frameborder="0" id="page10Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
		  
			   		</div> 	
			</div>
		</div>

	</form>
	<script type="text/javascript">
	var parentId = null;
	function resizePageFunc (href) {
		window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
 		configData[href].render();
	}
	g_docReady = (function(){
		let formPage = GetRequest()["from"]
		if(formPage=='examinationPage' ||formPage== 'coursePage'){//如果从考试管理/课程管理页面跳转过来则展示任务管理的tab
			resizePageFunc('#page3')
		}
		var parentId  = GetRequest()["id"];

		getPublishState()
			
		$("#returnModule").click(
				function() {
					backRoutePath(1);
				});
		$("#publicModule").click(
					function() {
						PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",
								function(data) {	
								if (data["result"] == "success") {
								$("#publicModule").hide();
								$("#stopModule").show();
								sessionStorage.setItem("classPubState", '1');
								} else {
								OpenMsgDlg(data["param"]);
								}										
								}, {"id": parentId  })
					});

		$("#stopModule").click(
					function() {
						PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",
								function(data) {
								if (data["result"] == "success") {
								$("#publicModule").show();
								$("#stopModule").hide();
								sessionStorage.setItem("classPubState", '0');
								} else {
								OpenMsgDlg(data["param"]);
								}			
								}, {"id":parentId  })
					});
		$(".tabbable a").click(function(){
			//resizeGirdHeight("markTable", 250);
		//	resizeGirdHeight("questionTable", 250);
		});

		let currentTabId = ''
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			var target=$(this).attr("href");
			resizePageFunc(target)
			currentTabId = target
		});
		$('#myTrainClassTab a[data-toggle="tab"]').on('click', function (e) {
			if (currentTabId == '#page2' && !parseInt(sessionStorage.getItem("classPubState"))) {
				document.getElementById('page2Page').contentWindow.saveBasicInfo('parent')
			}
		});

		//来自于培训计划实施申请，隐藏返回列表，发布，停止按钮
		if (typeof (GetRequest()["from"]) != 'undefined' && GetRequest()["from"] == "ApplyTrainPlanActive") {
		   	$(".fromApply").hide();
	 	}	
		
		if(window.parent.g_RouteVue.extendInfo && window.parent.g_RouteVue.extendInfo[window.location.href]){
			var extendInfo = window.parent.g_RouteVue.extendInfo[window.location.href];
			if(extendInfo.tab){
				$('a[data-toggle="tab"][href='+extendInfo.tab+']').tab("show");
				configData[extendInfo.tab].render();
			}else{
				configData["#page1"].render();
				window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
			}
		}else{
            configData["#page1"].render();
			window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
		}	

	});

	function getPublishState(params) {
		PostRequest("/mainFrame/trainWeb/trainClass/basicinfo", function (res) {
			
			let publishState=res.state == ''+getLanguage('auto_1670') ? '1' : '0';
			sessionStorage.setItem("classPubState",publishState);
			
			if(publishState ==1){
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
</body>
</html>
