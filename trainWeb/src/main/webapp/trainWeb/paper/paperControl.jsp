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
   .tab-pane#PaperQuestion{
   		padding: 0;
   }
</style>
<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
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
		function resizePaperQuestionframe(){	
			resizeIframePageWrap("PaperQuestion", "PaperQuestionframe", "question-table", 1);	
		}
		
		function resizePaperBasicIframe() {
			resizeIframePageWrap("PaperBasic")
		}
		</script>
 
	<div   class="tabbable" id="tabbable" style="padding: 10px;">
		<ul class="nav nav-tabs" id="myTab">
			<li class="dropdown active" rootid="1"><a data-toggle="tab"
				href="#PaperBasic"><spring:message code="auto_2088"/> </a></li>
			<li class="dropdown" rootid="2"><a data-toggle="tab"
				href="#PaperQuestion"><spring:message code="auto_2330"/> </a></li>
			<div class="text-right el-col el-col-11"
					style="padding-left: 10px; padding-right:24px;">
					<div class="btn-group"">
						<button  title="<spring:message code='auto_2099'/>" type="button" class="btn btn-primary btn-sm" id="returnModule"><spring:message code="auto_2099"/></button>
						<button  title="<spring:message code='auto_803'/>" type="button" class="btn btn-primary btn-sm" id="previewModule"><spring:message code="auto_803"/></button>
		    			
					</div>
			</div>
		</ul>
		<div class="tab-content" id="tab-content">
			<div id="PaperBasic" class="tab-pane fade in active">
				<iframe frameborder="0" id="PaperBasicframe" class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
			<div id="PaperQuestion" class="tab-pane fade">
				<iframe frameborder="0" id="PaperQuestionframe" src=""
					class="contentframe" style="height:100%"
					width="100%"></iframe>
			</div>
		</div>
	</div>
<script type="text/javascript">

	//渲染的配置
	function configData() {
		var postParam = {
			paperId: GetRequest()["paperId"] ? GetRequest()["paperId"] : sessionStorage.getItem("paperBasic_paperId"),
			name: GetRequestDecode()["paperName"],
			autoGroup: GetRequest()["autoGroup"],
			profile: GetRequestDecode()["profile"],
			typeId: GetRequest()["typeId"],
		}


		return {
			"#PaperBasic": {
				render: function () {
					ShowLoading();
					if (!$("#PaperBasicframe").attr("src")) {

						$("#PaperBasicframe").attr("src", "paperBasic.jsp?paperName=" + postParam.name
							+ "&paperId=" + postParam.paperId
							+ "&profile=" + postParam.profile
							+ "&typeId=" + postParam.typeId);
						$("#PaperBasicframe")[0].onload = function () {
							resizePaperBasicIframe();
							HidenLoading();
						}
					} else {
						var childWindow = document.getElementById('PaperBasicframe').contentWindow;
						resizePaperBasicIframe();
						HidenLoading();
					}
				}
			},
			"#PaperQuestion": {
				render: function () {
					ShowLoading();
					if (!$("#PaperQuestionframe").attr("src")) {

						$("#PaperQuestionframe").attr("src", "../ExaminationPageFolder/examinationPaperQuestion.jsp?type=" + "forPaper" + "&id=" + postParam.paperId);
						$("#PaperQuestionframe")[0].onload = function () {
							resizePaperQuestionframe();
							HidenLoading();
						}
					} else {
						var childWindow = document.getElementById('PaperQuestionframe').contentWindow;
						// childWindow.location.reload();
						resizePaperQuestionframe();
						HidenLoading();
					}
				}
			},
			"postParam": postParam


		}
	}

	function getPaperId() {

		return GetRequest().paperId;
	}
	function resizePageFunc(href) {
		window.parent.g_RouteVue.addExtendInfo(window.location.href, { tab: href });
		configData()[href].render();
	}
	
	$(function() {

		$("#returnModule").click(function() {
			backRoutePath(1);
		});
		$("#previewModule").click(function() {
			///查询考试对应的试卷rootId	
			var param = {
				"id" : getPaperId(),
				"parentId" : getPaperId(),
				"rootId" : getPaperId(),
				"type" : "forPaper"
			};
			window.top.openExaminationView(param);

		});
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
			var target = $(this).attr("href");
			resizePageFunc(target);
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
				configData()[extendInfo.tab].render();
			}else{
				configData()["#PaperBasic"].render();
				window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
			}
		}else{
            configData()["#PaperBasic"].render();
			window.parent.g_RouteVue.addExtendInfo(window.location.href, "");
		}	

	})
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
