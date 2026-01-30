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
	.competitionTabbable{
		padding-bottom: 0px;
		display: flex;
		flex-direction: column;
	}
   .competitionTabbable .nav-tabs{
   		top: 0px;
   }
   .competitionTabbable .tab-content{
        padding: 0;
	   	height: 100%;
	   	overflow: hidden;
	   	border-top: none;
	   	flex: 1;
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
	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	<script>

        function resizePage(pageName, iframeName, tableName, height) {
            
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
		
		function resizePage1Pageframe(){
			resizePage("page1", "page1Page", "competitionTask_Table", 20);
        }
        function resizePage2Pageframe(){
            $("#page2").css("height", (getIframeHeight()- $("#page2").offset().top - 12 )+"px");           	
		}
		function resizePage3Pageframe(){
			resizePage("page3", "page3Page", "question-table",40);
        }
        function resizePage4Pageframe(){
			resizePage("page4", "page4Page", "paperTable",40);
        }
        function resizePage5Pageframe(){
			resizePage("page5", "page5Page", "tasksTable",20);
        }
        function resizePage6Pageframe(){
			resizePage("page6", "page6Page", "MemberTable",0);
        }
        function resizePage7Pageframe(){
			resizePage("page7", "page7Page", "examinationMarking-table",70);
        }
        function resizePage8Pageframe(){
			resizePage("page8", "page8Page", "tasksTable",20);
        }
        function resizePage9Pageframe(){
			resizePage("page9", "page9Page", "competitionRank",40);
        }
        function resizePage10Pageframe(){
			resizePage("page10", "page10Page", "mistakeTable",40);
		}

		var configData = {
			"#page1": {
				render: function() {
                    if(!$("#page1Page").attr("src")){
                        $("#page1Page").attr("src","/mainFrame/trainWeb/competition/static.jsp?id="+ GetRequest()["id"]);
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
                        $("#page2Page").attr("src","/mainFrame/trainWeb/competition/basicInfo.jsp?id="+ GetRequest()["id"]);
                        $("#page2Page")[0].onload = function() {
                            resizePage2Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage2Pageframe();
                        document.getElementById('page2Page').contentWindow?.competitionInfoVue?.getInfo();                        
                    }
                }
            },
            "#page3": {
                render: function() {
                    if(!$("#page3Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        var pState = sessionStorage.getItem('competitionPubState');
                        $("#page3Page").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/questionManagement.jsp?id=" + parentId + "&treeType=forCompetition"+ "&type=forCompetition" + "&pState=" + pState+"&isLevelBank=false");
                        $("#page3Page")[0].onload = function() {
                            resizePage3Pageframe()
                        }
                    }else{
                        var childWindow = document.getElementById('page3Page').contentWindow;
                        // childWindow.location.reload();
                        resizePage3Pageframe();
                    }
                }
            },
            "#page4": {
				render: function() {
                    if(!$("#page4Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page4Page").attr("src","competitionPaperMgr.jsp?id=" + parentId+"&fromtype=competitionMgr");
                        $("#page4Page")[0].onload = function() {
                            resizePage4Pageframe();
                        }
                    }else{
                        resizePage4Pageframe();
                        document.getElementById('page4Page').contentWindow.reload();
                    }
				},
            },
            "#page5": {
				render: function() {
                    
                    if(!$("#page5Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page5Page").attr("src","segmentConfig.jsp?id=" + parentId);
                        $("#page5Page")[0].onload = function() {
                            resizePage5Pageframe();
                        }
                    }else{
                        resizePage5Pageframe();
                        document.getElementById('page5Page').contentWindow?.stepVue?.getInfoDate()
                    }
				},
            },
            "#page6": {
				render: function() {
                    if(!$("#page6Page").attr("src")){
                        $("#page6Page").attr("src","memberMgr.jsp?id="+ GetRequest()["id"]);
                        $("#page6Page")[0].onload = function() {
                            resizePage6Pageframe();
                            parent.HidenLoading(); 
                        }
                    }else{
                        resizePage6Pageframe();
                        document.getElementById('page6Page').contentWindow.reloadmemberjqgrid();
                    }
				},
            },
            "#page7": {
                    render: function() {
                        if(!$("#page7Page").attr("src")){
                            var parentId = GetRequest()["id"];
                            var pState = sessionStorage.getItem('competitionPubState');
                            $("#page7Page").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/examinationMarking.jsp?id=" + parentId + "&type=forCompetition" + "&pState=" + pState);
                            $("#page7Page")[0].onload = function() {
                                resizePage7Pageframe();
                            }
                        }else{
                            resizePage7Pageframe();
                        }
                    }
            },
            "#page8": {
				render: function(fromPage,roundId,userId,user,type) {
                    console.log('studyproject 父页面',fromPage,roundId,userId,type,user);

                    if(!$("#page8Page").attr("src")){
                        var parentId  = GetRequest()["id"];
                        $("#page8Page").attr("src","/mainFrame/trainWeb/studyProject/progress.jsp?id="+parentId+"&fromPage="+fromPage +"&roundId="+roundId +"&userId="+userId +"&user="+user +"&type="+type+"&forCompetition=1");
                        $("#page8Page")[0].onload = function() {
                            resizePage8Pageframe();
                            parent.HidenLoading();
                        }
                    }else{
                        var parentId  = GetRequest()["id"];
                        $("#page8Page").attr("src","/mainFrame/trainWeb/studyProject/progress.jsp?id="+parentId+"&fromPage="+fromPage +"&roundId="+roundId +"&userId="+userId +"&user="+user +"&type="+type+"&forCompetition=1");
                        $("#page8Page")[0].onload = function() {
                            resizePage8Pageframe();
                            parent.HidenLoading();
                        }


                    }
				},
            },
            "#page9": {
				render: function() {
                    if(!$("#page9Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        $("#page9Page").attr("src","rankScore.jsp?id=" + parentId);
                        $("#page9Page")[0].onload = function() {
                            resizePage9Pageframe();
                        }
                    }else{
                        var childWindow = document.getElementById('page9Page').contentWindow;
                        childWindow.reload();
                        resizePage9Pageframe();
                    }
				},
            },
            "#page10": {
				render: function() {
                    if(!$("#page10Page").attr("src")){
                        var parentId = GetRequest()["id"];
                        var pState = sessionStorage.getItem('competitionPubState');
                        $("#page10Page").attr("src","errorMgr.jsp?id=" + parentId + "&type="+ "forCompetition" + "&pState=" + pState);
                        $("#page10Page")[0].onload = function() {
                            resizePage10Pageframe();
                        }
                    }else{
                        var childWindow = document.getElementById('page10Page').contentWindow;
                        childWindow?.reload_mistake();
                        resizePage10Pageframe();
                    }
				},
            }


		}
	</script>
	
	
	<div class="tabbable competitionTabbable" style="padding:10px;padding-bottom: 0px;height: 100%;overflow: hidden" id="tabbable">
		<div class="nav-tabs-wrap">
			<ul class="nav nav-tabs" id="myTab" >
				<li class="active" rootid="1">
					<a data-toggle="tab" href="#page1"><spring:message code='y_0167'/> </a>
				</li>
				<li rootid="2">
					<a data-toggle="tab" href="#page2"> <spring:message code="auto_2088"/> </a>
				</li>
				<li class="dropdown" rootid="3">
					<a data-toggle="tab" href="#page3"><spring:message code='auto_2330'/> </a>
                </li>
                <li class="dropdown" rootid="4">
					<a data-toggle="tab" href="#page4"><spring:message code='auto_2328'/> </a>
                </li>
                <li class="dropdown" rootid="5">
					<a data-toggle="tab" href="#page5"><spring:message code='y_0002'/> </a>
                </li>
                <li class="dropdown" rootid="6">
					<a data-toggle="tab" href="#page6"><spring:message code='auto_2327'/> </a>
                </li>
                <li class="dropdown" rootid="7">
					<a data-toggle="tab" href="#page7"><spring:message code='auto_2018'/> </a>
                </li>
                <li class="dropdown" rootid="8">
					<a data-toggle="tab" href="#page8"><spring:message code='x_0061'/> </a>
                </li>
                <li class="dropdown" rootid="9">
					<a data-toggle="tab" href="#page9"><spring:message code='auto_2331'/> </a>
                </li>
                <li class="dropdown" rootid="10">
					<a data-toggle="tab" href="#page10"><spring:message code='auto_2288'/> </a>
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
            <div id="page4" class="tab-pane fade">  
				<iframe frameborder="0" id="page4Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page5" class="tab-pane fade">  
				<iframe frameborder="0" id="page5Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page6" class="tab-pane fade">  
				<iframe frameborder="0" id="page6Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page7" class="tab-pane fade">  
				<iframe frameborder="0" id="page7Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page8" class="tab-pane fade">  
				<iframe frameborder="0" id="page8Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page9" class="tab-pane fade">  
				<iframe frameborder="0" id="page9Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            <div id="page10" class="tab-pane fade">  
				<iframe frameborder="0" id="page10Page"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
            </div>
            

		</div>
	</div>
		
	</form>
	<script type="text/javascript">

        var pageTarget = "#page1";
        var trigger = false;

	 	function resizePageFunc (href) {
			window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
	 		configData[href].render();			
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
				PostRequest("/mainFrame/trainWeb/competition/publishOrStop",
					function(data) {	
					    if(data["result"] == "success") {
                            $("#publicModule").hide();
                            $("#stopModule").show();
                            sessionStorage.setItem("competitionPubState",'1');
						
					    }else {
                            if(data.param==="weightError"){
                                //提示任务权重分配不正确是否自动归一
                                OpenConfirmDlg( getLanguage("weightError"),function(param) {
                                    if(param.needCancleBack){
                                        PostRequest("/mainFrame/trainWeb/competition/autoNormalization",
                                            function(data) {
                                                if(data.result && data.result==="success"){
                                                    $("#publicModule").click();
                                                    configData["#page5"].render();
                                                }

                                        }, {"id":GetRequest()["id"]});
                                    }
                                },{"needCancleBack":true}, true);
                                return;
                            }
							OpenMsgDlg(data["param"]);
					    }										
					}, {"id": GetRequest()["id"] }
				)
			});

			$("#stopModule").click(function() {
				PostRequest("/mainFrame/trainWeb/competition/publishOrStop",
					function(data) {
                	if (data["result"] == "success") {
						$("#publicModule").show();
						$("#stopModule").hide();
						sessionStorage.setItem("competitionPubState",'0');

				    } else {
						OpenMsgDlg(data["param"]);
				    }			
					}, {"id":GetRequest()["id"]  }
				)
            });
            
			$('a[data-toggle="tab"]').on('click', function (e) {
			
                if (currentTabId == '#page2' && !parseInt(sessionStorage.getItem("competitionPubState"))) {
                    document.getElementById('page2Page').contentWindow?.competitionInfoVue?.onSave('parent')
                }
            });

            let currentTabId = ''
			$('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {
                if(trigger){
                    trigger = !trigger
                    return
                }
				var target = $(this).attr("href");
                resizePageFunc(target);
                

                let iframe = document.getElementById("page8Page"); // 获取 iframe 元素
                let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
                if(target !=='#page8'){
                    childWindow.fromPage = ''
                    childWindow.fromRound = ''
                    childWindow.fromUser = ''
                }
                currentTabId = target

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
			PostRequest("/mainFrame/trainWeb/competition/basicInfo", function (res) {
				
				let publishState = res.state==='nopublish' ? '0' :'1';
	        	sessionStorage.setItem("competitionPubState",publishState);

				if(res.state == 'publish'){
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
