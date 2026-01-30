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
	.statisticsReportTable{
		padding-bottom: 0px;
	}
   .statisticsReportTable .nav-tabs{
   		top: 0px;
		border-bottom: none !important;
   }
   .statisticsReportTable .tab-content{
	   	padding: 0;
	   	height: 100%;
	   	overflow: hidden;
		border-bottom: none;
   }
   .tab-pane{
       padding: 16px 12px 0 12px;
   }
</style>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div class="tabbable statisticsReportTable" id="tabbable">
			<ul class="nav nav-tabs" id="myTab">
				
				<li class="dropdown active" id="examReportMgr_li" ><a data-toggle="tab"
					href="#page1"> <spring:message code="4000_49_page"/> </a>
				</li>
				<li class="dropdown" id="courseReportMgr_li" ><a data-toggle="tab"
					href="#page2"> <spring:message code="4000_50_page"/> </a>
				</li>
				<li class="dropdown" id="trainHistory_li" ><a data-toggle="tab"
					href="#page3"> <spring:message code="auto_1970"/> </a>
				</li>
				<li class="dropdown" id="summaryStatistic_li" ><a data-toggle="tab"
					href="#page4"> <spring:message code="auto_1975"/> </a>
				</li>
				<li class="dropdown" id="summaryTeacherClassTime_li" ><a data-toggle="tab"
					href="#page5"> <spring:message code="auto_2769"/> </a>
				</li>
				<li class="dropdown" id="trainSystemReport_li" ><a data-toggle="tab"
					href="#page6"> <spring:message code="trainsystemtaskReport"/> </a>
				</li>
				<li class="dropdown" id="trainRecordsReport_li" ><a data-toggle="tab"
					href="#page7"> <spring:message code="trainRecordsReport"/> </a>
				</li>
				<li class="dropdown" id="otsTrainingStatisticsReport_li" ><a data-toggle="tab"
					href="#page8"> <spring:message code="z_0520"/> </a>
				</li>

			</ul>

			<div class="tab-content" id="tab-content">
				<div id="page1" class="tab-pane fade in active page1">
					<iframe frameborder="0" id="page1frame" style="height:100%" src=""
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page2" class="tab-pane fade page2">
					<iframe frameborder="0" id="page2frame" style="height:100%" src=""
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page3" class="tab-pane fade">
					<iframe frameborder="0" id="page3frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page4" class="tab-pane fade">
					<iframe frameborder="0" id="page4frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page5" class="tab-pane fade">
					<iframe frameborder="0" id="page5frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page6" class="tab-pane fade">
					<iframe frameborder="0" id="page6frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page7" class="tab-pane fade">
					<iframe frameborder="0" id="page7frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

				<div id="page8" class="tab-pane fade">
					<iframe frameborder="0" id="page8frame" style="height:100%" src="" 
						class="contentframe" width="100%"></iframe>
				</div>

			</div>
		</div>
		
	</form>
	<script type="text/javascript">

		var urlparam = GetRequest()["type"];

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
	
		function resizePage1frame() {
			resizeIframePageWrap("page1", "page1frame", "dataTable", -10);
		}
		
		function resizePage2frame() {
			resizeIframePageWrap("page2", "page2frame", "dataTable", -10);
		}
		
		function resizePage3frame() {
			resizeIframePageWrap("page3", "page3frame", "grid-table", -10);
		}

		function resizePage4frame() {
			resizeIframePageWrap("page4", "page4frame", "grid-table", -10);
		}

		function resizePage5frame() {
			resizeIframePageWrap("page5", "page5frame", "grid-table", -10);
		}

		function resizePage6frame() {
			resizeIframePageWrap("page6", "page6frame", "grid-table", -10);
		}

		function resizePage7frame() {
			resizeIframePageWrap("page7", "page7frame", "grid-table", -10);
		}

		function resizePage8frame() {
			resizeIframePageWrap("page8", "page8frame", "grid-table", -10);
		}

		var configData = {
			"#page1": {
				render: function() {

					if(!$("#page1frame").attr("src")) {
						$("#page1frame").attr("src","examReportMgr.jsp");
						$("#page1frame")[0].onload = function() {
							resizePage1frame();
						}
					}else{
						resizePage1frame();
					}
				}
			},
			"#page2": {
				render: function() {
					if(!$("#page2frame").attr("src")) {
						$("#page2frame").attr("src","courseReportMgr.jsp");
						$("#page2frame")[0].onload = function() {
							resizePage2frame();
						}
					}else{
						resizePage2frame();
					}
				}
			},
			"#page3": {
				render: function() {
					if(!$("#page3frame").attr("src")) {
						$("#page3frame").attr("src","trainHistory.jsp");
						$("#page3frame")[0].onload = function() {
							resizePage3frame();
						}
					}else{
						resizePage3frame();
					}
				}
			},
			"#page4": {
				render: function() {
					if(!$("#page4frame").attr("src")) {
						$("#page4frame").attr("src","summaryStatistic.jsp");
						$("#page4frame")[0].onload = function() {
							resizePage4frame();
						}
					}else{
						resizePage4frame();
					}
				}
			},
			"#page5": {
				render: function() {
					if(!$("#page5frame").attr("src")) {
						$("#page5frame").attr("src","summaryTeacherClassTime.jsp");
						$("#page5frame")[0].onload = function() {
							resizePage5frame();
						}
					}else{
						resizePage5frame();
					}
				}
			},
			"#page6": {
				render: function() {
					if(!$("#page6frame").attr("src")) {
						$("#page6frame").attr("src","trainSystemReport.jsp");
						$("#page6frame")[0].onload = function() {
							resizePage6frame();
						}
					}else{
						resizePage6frame();
					}
				}
			},
			"#page7": {
				render: function() {
					if(!$("#page7frame").attr("src")) {
						$("#page7frame").attr("src","trainRecordsReport.jsp");
						$("#page7frame")[0].onload = function() {
							resizePage7frame();
						}
					}else{
						resizePage7frame();
					}
				}
			},
			"#page8": {
				render: function() {
					if(!$("#page8frame").attr("src")) {
						$("#page8frame").attr("src","otsTrainingStatisticsReport.jsp");
						$("#page8frame")[0].onload = function() {
							resizePage8frame();
						}
					}else{
						resizePage8frame();
					}
				}
			},

		}
		
		function iframseFunc(target){
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: target});
			configData[target].render();
		}
		
		$(function() {
			let allRights =  ['examReportMgr', 'courseReportMgr', 'trainHistory', 'summaryStatistic', 'summaryTeacherClassTime', 'trainSystemReport', 'trainRecordsReport', 'otsTrainingStatisticsReport']
			let hasRightList = urlparam.split('_')
			allRights.map(el=>{
				let flag = hasRightList.find(r=>{return el == r})
				if(!flag){
					$("#"+el+"_li").hide();
				}
			})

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

			$('a[data-toggle="tab"]').on("shown.bs.tab", function(e) {				
				var target=$(this).attr("href");
				iframseFunc(target)
					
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
