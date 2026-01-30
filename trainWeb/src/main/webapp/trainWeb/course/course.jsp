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
	.courseTabbable{
		padding-bottom: 0px;
		display: flex;
		flex-direction: column;
	}
   .courseTabbable .nav-tabs{
   		top: 0px;
   }
   .courseTabbable .tab-content{
	   	padding: 0;
	   	flex: 1;
	   	overflow: hidden;
   }
   .tab-pane{
       padding: 16px 12px;
       padding-bottom: 0px;
   }
   .tab-pane#page10, .tab-pane#page11{
   		padding: 0;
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
	<form style="height: 100%; overflow: hidden">
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	<script>
		function resizePage(id1, id2, name, height) {
			name = name || "grid-table";
			height =  0;
			if( IsNull(document.getElementById(id2).contentWindow.resizeGirdHeight )){	 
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
        function resizeQuestionnaireQuestionManagementframe(){
			resizePage("page11", "page11Page", "", 1);
		}
		function resizeQuestionnaire() {
			resizePage("page12", "page12Page", "", 30);
		}
		function resizeQuestionManagementframe() {
			resizePage("page10", "questionPage", "question-table", 10);
		}
		function resizepaperPageframe() {
			resizePage("page9", "paperPage", "paperTable", 40);
		}
		function resizecourseQuestionMgrframe(){
			resizePage("page8", "page8Page", "questionTable", 30);
		}
		function resizecourseCommentMgrframe() {
			resizePage("page15", "page15Page", "commentTable", 30);
		}
		function resizecourseMarkMgrframe(){
			resizeGirdHeight("markTable", 50+$("#myCourseTab").height());//$(".tab-content").offset().top  );
		}
		function resizePage2Pageframe(){
			$("#page2").css("height", (getIframeHeight()- $("#page2").offset().top - 12 )+"px");	
		}
		function resizePage6Pageframe(){
			resizePage("page6", "page6Page", "markTable", 30);
		}
		function resizePage1Pageframe(){
			resizePage("page1", "page1Page", "studentStatistic-table", 30);
		}
		function resizePage4Pageframe(){
			resizePage("page4", "page4Page", "MemberTable", 30);
		}
		function resizePage3Pageframe(){
			resizePage("page3", "page3Page", "courseTaskTable", 20);
		}
		function resizeReportPageframe(){
			resizePage("page5", "reportPage", "examinationMarked-table", 60);
		}
		function resizeOffline(){
			resizePage("page13", "page13Page", "offlineTable", 30);
		}
		function resizeVirtual() {
			resizePage("page14", "page14Page", "vitualTable", 30);
		}
		function resizeTrainRecords() {
			resizePage("page16", "page16Page", "TrainRecordTable", 30);
		}
		function resizeLectureComments() {
			resizePage("page17", "page17Page", "lectureCommentTable", 30);
		}
		function resizePanoTrainManage() {
			resizePage("page18", "page18Page", "panoManageTable", 30);
		}

		var configData = {
			"#page1": {
				render: function() {
                    if(!$("#page1Page").attr("src")){
                    	var iclass=IsNull(GetRequest()["iclass"])?"":GetRequest()["iclass"]
                        $("#page1Page").attr("src","/mainFrame/trainWeb/course/courseStatistic.jsp?id="+ GetRequest()["id"]+"&iclass="+iclass+"&type="+GetRequest()["type"]);
                        $("#page1Page")[0].onload = function() {
                            resizePage1Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage1Pageframe();
                        document.getElementById('page1Page').contentWindow.reload();
                    }
				},
            },
            "#page6": {
                render: function() {
                    if(!$("#page6Page").attr("src")){
                        $("#page6Page").attr("src","/mainFrame/trainWeb/course/courseMarkMgr.jsp?id="+ GetRequest()["id"]);
                        $("#page6Page")[0].onload = function() {
                            resizePage6Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage6Pageframe();
                    }
                }
            },
            "#page2": {
                render: function() {
                    if(!$("#page2Page").attr("src")){
                        $("#page2Page").attr("src","/mainFrame/trainWeb/course/basicInfo.jsp?id="+ GetRequest()["id"]+"&from="+ GetRequest()["from"]);
                        $("#page2Page")[0].onload = function() {
                            resizePage2Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
						document.getElementById('page2Page').contentWindow.refreshData();
                    	resizePage2Pageframe();
                    }
                }
            },
            "#page3": {
                render: function() {
                    if(!$("#page3Page").attr("src")){
                        $("#page3Page").attr("src","/mainFrame/trainWeb/course/courseTask.jsp?id="+ GetRequest()["id"]);
                        $("#page3Page")[0].onload = function() {
                        	resizePage3Pageframe();
                            parent.HidenLoading(); 
						}                    
					}else{
                   		resizePage3Pageframe();
						document.getElementById('page3Page').contentWindow.refreshData();
                    }
                }
            },
            "#page4": {
                render: function() {
                    if(!$("#page4Page").attr("src")){
                        $("#page4Page").attr("src","/mainFrame/trainWeb/course/courseMemberMgr.jsp?id="+ GetRequest()["id"]);
                        $("#page4Page")[0].onload = function() {
                            resizePage4Pageframe()
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage4Pageframe()
                    }
                }
            },
            "#page5": {
                render: function() {
                    if(!$("#reportPage").attr("src")){
                        $("#reportPage").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/examinationMarking.jsp?id="+ GetRequest()["id"] + "&type=forCourse");
                        $("#reportPage")[0].onload = function() {
                       		resizeReportPageframe()
                       		parent.HidenLoading(); 
                        }
                    }else{
                   		resizeReportPageframe()
                    }
                }
            },
            "#page7": {
                render: function() {
                },
                resize: function() {
                }
            },
            "#page8": {
                render: function() {
                    if(!$("#page8Page").attr("src")){
                        $("#page8Page").attr("src","/mainFrame/trainWeb/course/courseQuestionMgr.jsp?id="+ GetRequest()["id"]);
                        $("#page8Page")[0].onload = function() {
                            resizecourseQuestionMgrframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizecourseQuestionMgrframe();
                    }
                }
            },
            "#page9": {
                render: function() {
                    if(!$("#paperPage").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#paperPage").attr("src","/mainFrame/trainWeb/course/coursePaperMgr.jsp?id="+ parentId + "&type=forCourse");
                        $("#paperPage")[0].onload = function() {
                            resizepaperPageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizepaperPageframe();
                    }
                }
            },
            "#page10": {
                render: function() {
                    if( !$("#questionPage").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#questionPage").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/questionManagement.jsp?id="+ parentId + "&type=forCourse");
                        $("#questionPage")[0].onload = function() {
                            resizeQuestionManagementframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizeQuestionManagementframe();
                    }
                }
            },
            "#page11": {
                render: function() {
                    if(!$("#page11Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page11Page").attr("src","/mainFrame/trainWeb/createQuestionnaire.jsp?id="+ parentId + "&type=forCourse" + "&public="+ sessionStorage.getItem("cPubState"));
                        $("#page11Page")[0].onload = function() {
                            resizeQuestionnaireQuestionManagementframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizeQuestionnaireQuestionManagementframe();
                    }
                }
            },
            "#page12": {
                render: function() {
                    if(!$("#page12Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page12Page").attr("src","/mainFrame/trainWeb/course/courseQuestionnaireMgr.jsp?id="+ parentId + "&type=forCourse&from="+ GetRequest()["from"]);
                        $("#page12Page")[0].onload = function() {
                            resizeQuestionnaire();
                            parent.HidenLoading(); 
						}
                    }else{
                        resizeQuestionnaire();
                    }
                }
            },
            "#page13": {
                render: function() {
                    if(!$("#page13Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page13Page").attr("src","/mainFrame/trainWeb/course/offlineMarking.jsp?id="+ parentId + "&type="+GetRequest()["type"]);
                        $("#page13Page")[0].onload = function() {
                            resizeOffline();
					        document.getElementById('page13Page').contentWindow.reloadofflinejqgrid();
					        parent.HidenLoading(); 
                        }
                    }else{
                        resizeOffline();
					    document.getElementById('page13Page').contentWindow.reloadofflinejqgrid();
                    }
                }
            },
            "#page14": {
                render: function() {
                    if(!$("#page14Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page14Page").attr("src","/mainFrame/trainWeb/course/vitualTaskMarking.jsp?id="+ parentId + "&type=forCourse");
                        $("#page14Page")[0].onload = function() {
                            resizeVirtual();
					        document.getElementById('page14Page').contentWindow.reloadvitualjqgrid();
					        parent.HidenLoading(); 
                        }
                    }else{
                        resizeVirtual();
					    document.getElementById('page14Page').contentWindow.reloadvitualjqgrid();
                    }
                }
            },
            "#page15": {
                render: function() {
                    if(!$("#page15Page").attr("src")){
						// $("#page15Page").attr("src","/mainFrame/trainWeb/course/courseCommentMgr.jsp?id="+ GetRequest()["id"]);
						$("#page15Page").attr("src","/mainFrame/trainWeb/course/courseOverallCommentMgr.jsp?id="+ GetRequest()["id"]);
                        $("#page15Page")[0].onload = function() {
                            resizecourseCommentMgrframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizecourseCommentMgrframe();
                    }
                }
            },
			"#page16": {
                render: function() {
                    if(!$("#page16Page").attr("src")){
                        $("#page16Page").attr("src","/mainFrame/trainWeb/course/trainRecords.jsp?id="+ GetRequest()["id"]);
                        $("#page16Page")[0].onload = function() {
                            resizeTrainRecords();
                            parent.HidenLoading(); 
                        }
                    }else{
						document.getElementById('page16Page').contentWindow.refreshData();
                        resizeTrainRecords();
                    }
                }
			},
			"#page17": {
                render: function() {
                    if(!$("#page17Page").attr("src")){
                        var parentId = GetRequest()["id"];
						$("#page17Page").attr("src","/mainFrame/trainWeb/course/lectureComments.jsp?id="+ parentId + "&type=forCourse");
                        $("#page17Page")[0].onload = function() {
                            resizeLectureComments();
 					        parent.HidenLoading(); 
                        }
                    }else{
                        resizeLectureComments();
                     }
                }
            },
			"#page18": {
                render: function() {
                    if(!$("#page18Page").attr("src")){
                        var parentId = GetRequest()["id"];
						$("#page18Page").attr("src","/mainFrame/trainWeb/course/panoTrainManage.jsp?id="+ parentId + "&type=forCourse");
                        $("#page18Page")[0].onload = function() {
                            resizePanoTrainManage();
 					        parent.HidenLoading(); 
                        }
                    }else{
                        resizePanoTrainManage();
                     }
                }
            },
		}
	</script>
	
	
	<div class="tabbable courseTabbable" style="padding:10px;padding-bottom: 0px;height: 100%;overflow: hidden" id="tabbable">
		<div class="nav-tabs-wrap">
			<ul class="nav nav-tabs" id="myCourseTab" >
				<li class="active" rootid="2">
					<a data-toggle="tab" href="#page1"> <spring:message code="auto_2087"/> </a>
				</li>
				<li rootid="1">
					<a data-toggle="tab" href="#page2"> <spring:message code="auto_2088"/> </a>
				</li>
				<li class="dropdown" rootid="3">
					<a data-toggle="tab" href="#page3"> <spring:message code="auto_2089"/> </a>
				</li>
				<li class="dropdown forTrainClass" rootid="4">
					<a data-toggle="tab" href="#page4"> <spring:message code="auto_2090"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page5"> <spring:message code="auto_2018"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page6"> <spring:message code="auto_2091"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page8"> <spring:message code="auto_2092"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page15"> <spring:message code="auto_2093"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page9"> <spring:message code="auto_2094"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page12"> <spring:message code="3000_119"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page10"> <spring:message code="auto_2095"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page11"> <spring:message code="auto_2096"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page13"> <spring:message code="auto_2097"/> </a></li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page14"><spring:message code="auto_2098"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page16"><spring:message code="l_0016"/> </a>
				</li>
				<li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page17"><spring:message code="z_0269"/> </a>
				</li>
				<!-- <li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page18"><spring:message code="h_panoTrainManage"/> </a>
				</li> -->
				
			</ul>
			<div class="text-right el-col el-col-11" style="padding-left: 10px; padding-right:24px;">
				<div class="btn-group"">
					<button  title="<spring:message code='auto_2099'/>" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule"><spring:message code="auto_2099"/></button>
					<button  title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm forTrainClass forTemplate fromApply" id="publicModule"><spring:message code="z_0054"/></button>
					<button  title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm forTrainClass forTemplate fromApply" id="stopModule"><spring:message code="auto_2100"/></button>
					<button  title="<spring:message code='auto_803'/>" type="button" class="btn btn-primary btn-sm" id="previewModule" style="display: none;"><spring:message code="auto_803"/></button>
				</div>
			</div>
		</div>
		
		<div class="tab-content" id="tab-content" style="border: #ffffff;">
			<div id="page1" class="tab-pane fade in active">
				<iframe frameborder="0" id="page1Page"  class="contentframe"  style="height:100%;" width="100%"  ></iframe>	 
			</div>
			<div id="page2" class="tab-pane fade">
				<iframe frameborder="0" id="page2Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>

			<div id="page3" class="tab-pane fade">  
				<iframe frameborder="0" id="page3Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>

			<div id="page4" class="tab-pane fade forTrainClass">
				<iframe frameborder="0" id="page4Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
												
			<div id="page5" class="tab-pane fade">
				<iframe frameborder="0" id="reportPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
												
			<div id="page6" class="tab-pane fade">
				<iframe frameborder="0" id="page6Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>						 	
			<div id="page7" class="tab-pane fade">			 
			</div>			 	
			<div id="page8" class="tab-pane fade">
				<iframe frameborder="0" id="page8Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div id="page15" class="tab-pane fade">
				<iframe frameborder="0" id="page15Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div id="page9" class="tab-pane fade">
				<iframe frameborder="0" id="paperPage"   class="contentframe"  style="height:100%"  width="100%"  ></iframe>
			</div>
			<div id="page12" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page12Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
			<div id="page10" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="questionPage"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
			<div id="page11" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page11Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
			<div id="page13" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page13Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
				<div id="page14" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page14Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>	
			<div id="page16" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page16Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
			<div id="page17" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page17Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
			<div id="page18" class="tab-pane fade">
				<iframe frameborder="0"  src=""  id="page18Page"  style="height:100%" class="contentframe"  width="100%"  ></iframe>
			</div>
		</div>
	</div>
		
	</form>
	<script type="text/javascript">
	 	parent.ShowLoading(); 
		var pageTarget = "#page1";

	 	function resizePageFunc (href) {
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
	 		configData[href].render();
			if(href == '#page3' && $('#page3Page').contents().find('.context-menu-list').length){
				hiddenMenu('#page3Page','#addQuestion')
			}else if(href == '#page4' && $('#page4Page').contents().find('.context-menu-list').length){
				hiddenMenu('#page4Page','#addMember')
			}else if(href == '#page10' && $('#questionPage').contents().find('.context-menu-list').length){
				hiddenMenu('#questionPage','#addQuestion')
			}else if(href == '#page11' && $('#page11Page').contents().find('.context-menu-list').length){
				hiddenMenu('#page11Page','#addQuestion')
			}
			
			function hiddenMenu(pageName,btnID){
				$(pageName).contents().find(btnID).removeClass('context-menu-active')
				$(pageName).contents().find('#context-menu-layer').remove()
				$(pageName).contents().find('.context-menu-list').remove()
				$(pageName).contents().find('.context-menu-root').remove()

			}
	 		
	 	}
		
		 g_docReady=(function(){

			let type = GetRequest()["type"] 

			if(GetRequest()["from"]=='questionnaire'){//如果从问卷管理页面跳转过来则展示问卷管理的tab
				resizePageFunc('#page12')
			}
			if(type && type =='forTrainClass' || type =='forStudyProject'){
				$('#returnModule').text(getLanguage('x_0375'));
				$('#returnModule').attr("title",getLanguage('x_0375'))
			}
			if(type && type== "template" || type =='forTrainClass' ||type=='forStudyProject'){
				$('#publicModule').hide()
				$('#stopModule').hide()
			}else{
				getPublishState()
			}
			
			$("#returnModule").click(function() {
				if(type && type == 'forTrainClass' ||type=='forStudyProject'){
					backRoutePath(1,false,'&from=coursePage')
					return
				}
				backRoutePath(1);
			});
			$("#publicModule").click(function() {
				PostRequest("/mainFrame/trainWeb/Course/publishOrStop",
					function(data) {	
					   if (data["result"] == "success") {
						$("#publicModule").hide();
						$("#stopModule").show();
						sessionStorage.setItem("cPubState",'1');
						
					   } else {
							if(data.param==="weightError"){
								//提示任务权重分配不正确是否自动归一
								OpenConfirmDlg(
									getLanguage("weightError"),
									function(param) {
										if(param.needCancleBack){
											PostRequest("/mainFrame/trainWeb/autoNormalization",
												function(data) {
													if(data.result&&data.result==="success"){
														$("#publicModule").click();
														//刷新章节任务页面
														configData["#page3"].render();
													}
											}, {"id":GetRequest()["id"]});
										}
									},
									{"needCancleBack":true}, true
								);
								return;
							}
							OpenMsgDlg(data["param"]);
						}										
					}, {"id": GetRequest()["id"]  }
				)
			});

			$("#stopModule").click(function() {
				PostRequest("/mainFrame/trainWeb/Course/publishOrStop",
					function(data) {
                	if (data["result"] == "success") {
						$("#publicModule").show();
						$("#stopModule").hide();
						sessionStorage.setItem("cPubState",'0');

				    } else {
						OpenMsgDlg(data["param"]);
				    }			
					}, {"id":GetRequest()["id"]  }
				)
			});
			//来自于培训计划实施申请，隐藏返回列表，发布，停止按钮
			if (typeof (GetRequest()["from"]) != 'undefined' && GetRequest()["from"] == "ApplyTrainPlanActive") {
			   	$(".fromApply").hide();
	 		}	

			if (typeof (type) != 'undefined' && (type == "forTrainClass" || type == "forStudyProject" ) ) {
				$(".forTrainClass").hide();

			}
			
			if (typeof (type) != 'undefined' && ( type == "template" )) {
				$(".forTemplate").hide();

			}
			//上岗培训 学员管理，停止、返回列表灯按钮
			if (typeof (type) != 'undefined' && ( type == "forInduction")) {

				$(".forTemplate").hide();
				$(".fromApply").hide();
				$(".forTrainClass").hide();
			}
			
			
			$(".tabbable a").click(function() {
				//resizeGirdHeight("markTable", 250);
				//	resizeGirdHeight("questionTable", 250);
			});
			var iclass=IsNull(GetRequest()["iclass"])?"":GetRequest()["iclass"]
			let currentTabId = ''
			$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
				var target = $(this).attr("href");
				resizePageFunc(target);
				currentTabId = target
			});

			$('#myCourseTab a[data-toggle="tab"]').on('click', function (e) {
				
				if (currentTabId == '#page2' && !parseInt(sessionStorage.getItem("cPubState"))) {
					document.getElementById('page2Page').contentWindow.saveBasicInfo('parent')
				}
			});
		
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
			PostRequest("/mainFrame/trainWeb/Course/basicinfo", function (res) {
				
				let publishState=res.state;
	        	sessionStorage.setItem("cPubState",publishState);
				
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
</body>
</html>
