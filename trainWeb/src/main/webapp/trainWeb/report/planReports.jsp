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
	.trainReportTabbable{
		padding-bottom: 0px;
	}
   .trainReportTabbable .nav-tabs{
   		top: 0px;
		border-bottom: none !important;
   }
   .trainReportTabbable .tab-content{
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
		<div class="tabbable trainReportTabbable" id="tabbable">
			<ul class="nav nav-tabs" id="myTab">
				
				<li class="dropdown active" id="trainImpPlanReportMgr_li"><a data-toggle="tab"
					href="#page1"> <spring:message code="z_0184"/> </a>
				</li>
				<li class="dropdown" id="trainPlanReportMgr_li"><a data-toggle="tab"
					href="#page2"> <spring:message code="auto_1968"/> </a>
				</li>
				<li class="dropdown" id="trainPlanWarningReportMgr_li"><a data-toggle="tab"
					href="#page3"> <spring:message code="auto_1969"/> </a>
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
	
		function resizePage1frame() {
			resizeIframePageWrap("page1", "page1frame", "plan-grid-table", -10);
		}
		
		function resizePage2frame() {
			resizeIframePageWrap("page2", "page2frame", "trainplanImp-grid-table", -10);
		}
		
		function resizePage3frame() {
			resizeIframePageWrap("page3", "page3frame", "warning-grid-table", -10);
		}

		
		var configData = {
			"#page1": {
				render: function() {

					if(!$("#page1frame").attr("src")) {
						$("#page1frame").attr("src","trainImpPlanReportMgr.jsp");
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
						$("#page2frame").attr("src","trainPlanReportMgr.jsp");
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
						$("#page3frame").attr("src","trainPlanWarningReportMgr.jsp");
						$("#page3frame")[0].onload = function() {
							resizePage3frame();
						}
					}else{
						resizePage3frame();
					}
				}
			},

		}
        function iframseFunc(target){
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: target});
			configData[target].render();
		}

		var urlparam = GetRequest()["type"];
		
		$(function() {
			let allRights =  ['trainImpPlanReportMgr', 'trainPlanReportMgr', 'trainPlanWarningReportMgr']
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
					let num = allRights.findIndex(el=>{return el == hasRightList[0]})
					if(num!= 0){
						$('#trainImpPlanReportMgr_li').removeClass('active')
						$('#page1').removeClass('in active')

						$('#'+hasRightList[0]+'_li').addClass('active')
						$('#page'+(Number(num)+1)).addClass('in active')
						configData["#page"+(Number(num)+1)].render();
					}else{
						configData["#page1"].render();

					}
					window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
				
				}
			}else{
				let num = allRights.findIndex(el=>{return el == hasRightList[0]})
				if(num!= 0){
					$('#trainImpPlanReportMgr_li').removeClass('active')
					$('#page1').removeClass('in active')

					$('#'+hasRightList[0]+'_li').addClass('active')
					$('#page'+(Number(num)+1)).addClass('in active')
					configData["#page"+(Number(num)+1)].render();
				}else{
					configData["#page1"].render();

				}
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
