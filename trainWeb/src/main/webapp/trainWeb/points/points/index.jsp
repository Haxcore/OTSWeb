<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../../../commonResource/theme/dist/css/AdminLTE.css">
</head>
<style>
	.pointsTabbable{
		padding-bottom: 0px;
		display: flex;
		flex-direction: column;
	}
   .pointsTabbable .nav-tabs{
   		top: 0px;
   }
   .pointsTabbable .tab-content{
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
<body style="height: 100%;">
	<form style="height: 100%; overflow: hidden">
	<%@ include file="../../../commonResource/jsp/asynhead.jsp"%>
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
		
		function resizePage1Pageframe(){
			resizePage("page1", "page1Page", "studentStatistic-table", 30);
        }
        function resizePage2Pageframe(){
            $("#page2").css("height", (getIframeHeight()- $("#page2").offset().top - 12 )+"px");           	
		}
		function resizePage3Pageframe(){
			resizePage("page3", "page3Page", "tasksTable",20);
		}

		var configData = {
			"#page1": {
				render: function() {
                    if(!$("#page1Page").attr("src")){
                        $("#page1Page").attr("src","/mainFrame/trainWeb/points/points/static.jsp?id="+ GetRequest()["id"]);
                        $("#page1Page")[0].onload = function() {
                            resizePage1Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage1Pageframe();
                        // document.getElementById('page1Page').contentWindow.reload();
                    }
				},
            },
            "#page2": {
                render: function() {
                    if(!$("#page2Page").attr("src")){
                        $("#page2Page").attr("src","/mainFrame/trainWeb/points/points/basicInfo.jsp?id="+ GetRequest()["id"]);
                        $("#page2Page")[0].onload = function() {
                            resizePage2Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                    	resizePage2Pageframe();
                    }
                }
            },
            "#page3": {
                render: function() {
                    if(!$("#page3Page").attr("src")){
						$("#page3Page").attr("src","/mainFrame/trainWeb/points/points/tasks.jsp?id="+ GetRequest()["id"]
							+"&isPublic="+GetRequest()["isPublic"]+"&specialtype="+GetRequest()["specialtype"]+"&typeIndex="+GetRequest()["typeIndex"]);
                        $("#page3Page")[0].onload = function() {
                        	resizePage3Pageframe();
                            parent.HidenLoading(); 
						}                    
					}else{
                   		resizePage3Pageframe();
						document.getElementById('page3Page').contentWindow.reloadjqgrid();
                    }
                }
            },
		}
	</script>
	
	
	<div class="tabbable pointsTabbable" style="padding:10px;padding-bottom: 0px;height: 100%;overflow: hidden" id="tabbable">
		<div class="nav-tabs-wrap">
			<ul class="nav nav-tabs" id="myTab" >
				<li class="active" rootid="2">
					<a data-toggle="tab" href="#page1"><spring:message code='y_0152'/> </a>
				</li>
				<li rootid="1">
					<a data-toggle="tab" href="#page2"> <spring:message code="auto_2088"/> </a>
				</li>
				<li class="dropdown" rootid="3">
					<a data-toggle="tab" href="#page3"><spring:message code='y_0153'/> </a>
				</li>
				
			</ul>
			<div class="text-right el-col el-col-11" style="padding-left: 10px; padding-right:24px;">
				<div class="btn-group">
					<button  title="<spring:message code='auto_2099'/>" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule"><spring:message code="auto_2099"/></button>
					<button  title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm forTrainClass forTemplate fromApply" id="publicModule"><spring:message code="z_0054"/></button>
					<button  title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm forTrainClass forTemplate fromApply" id="stopModule"><spring:message code="auto_2100"/></button>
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

		</div>
	</div>
		
	</form>
	<script type="text/javascript">
	 	parent.ShowLoading(); 
		var pageTarget = "#page1";
	 	function resizePageFunc (href) {
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
	 		configData[href].render();
			// if(href == '#page3' && $('#page3Page').contents().find('.context-menu-list').length){
			// 	hiddenMenu('#page3Page','#addQuestion')
			// }
			
			function hiddenMenu(pageName,btnID){
				$(pageName).contents().find(btnID).removeClass('context-menu-active')
				$(pageName).contents().find('#context-menu-layer').remove()
				$(pageName).contents().find('.context-menu-list').remove()
				$(pageName).contents().find('.context-menu-root').remove()

			}
	 		
	 	}
		g_docReady=(function(){

			
			getPublishState()
			
			$("#returnModule").click(function() {
				backRoutePath(1);
            });
            
			$("#publicModule").click(function() {
				PostRequest("/mainFrame/trainWeb/creditPoint/publishOrStop",
					function(data) {	
					   if (data["result"] == "success") {
						$("#publicModule").hide();
						$("#stopModule").show();
						sessionStorage.setItem("pointsPubState",'1');
						
					   } else {
							OpenMsgDlg(data["param"]);
						}										
					}, {"id": GetRequest()["id"] }
				)
			});

			$("#stopModule").click(function() {
				PostRequest("/mainFrame/trainWeb/creditPoint/publishOrStop",
					function(data) {
                	if (data["result"] == "success") {
						$("#publicModule").show();
						$("#stopModule").hide();
						sessionStorage.setItem("pointsPubState",'0');

				    } else {
						OpenMsgDlg(data["param"]);
				    }			
					}, {"id":GetRequest()["id"]  }
				)
			});

			
			$(".tabbable a").click(function() {
				//resizeGirdHeight("markTable", 250);
				//	resizeGirdHeight("questionTable", 250);
			});

			$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
				var target = $(this).attr("href");
				resizePageFunc(target);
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
			PostRequest("/mainFrame/trainWeb/creditPoint/basicInfo", function (res) {
				
				let publishState = res.state ? '1' :'0';
	        	sessionStorage.setItem("pointsPubState",publishState);

				if(res.state == true){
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
