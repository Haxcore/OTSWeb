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

	function resizeIframePageWrap(id1, id2, name, height) {
		console.log('resizeIframePageWrap',id1, id2, name, height);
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
    function resizePage2Pageframe(){
		$("#page2").css("height", (getIframeHeight()- $("#page2").offset().top - 12 )+"px");
	}
    function resizePage3Pageframe(){
		resizeIframePageWrap("page3", "page3Page", "MemberTable", 20)
	}
	function resizePage4Pageframe(){
		resizeIframePageWrap("page4", "page4Page", "projectTable", 20)
	}
	
	function resizePage5Pageframe(){
		$("#page5").css("height", (getIframeHeight()- $("#page5").offset().top - 12 )+"px");
	}	
		

	var configData = {
		"#page1": {
			render: function() {
				if(!$("#page1Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page1Page").attr("src","/mainFrame/organizeWeb/talent/overview.jsp?id="+parentId);
					$("#page1Page").onload = function() {
						resizePage1Pageframe();
						parent.HidenLoading();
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
					$("#page2Page").attr("src","/mainFrame/organizeWeb/talent/basicInfo.jsp?id="+parentId);
					$("#page2Page")[0].onload = function() {
						resizePage2Pageframe();
					}
				}else{
					resizePage2Pageframe();
					document.getElementById('page2Page').contentWindow.basicVue.getInfoDate();

				}
			}
		},
		"#page3": {
			render: function() {
				if(!$("#page3Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page3Page").attr("src","/mainFrame/organizeWeb/talent/memberMgr.jsp?id="+parentId +"&from="+GetRequest()["from"]);
					$("#page3Page")[0].onload = function() {
						resizePage3Pageframe();
					}
				}else{
					resizePage3Pageframe();
					document.getElementById('page3Page').contentWindow.reloadmemberjqgrid();

				}
			}
		},
		"#page4": {
			render: function() {
				if(!$("#page4Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page4Page").attr("src","/mainFrame/organizeWeb/talent/projectMgr.jsp?id="+parentId +"&from="+GetRequest()["from"]);
					$("#page4Page")[0].onload = function() {
						resizePage4Pageframe();
					}
				}else{
					resizePage4Pageframe();
					document.getElementById('page4Page').contentWindow.reloadjqgrid();

				}
			}
		},
		"#page5":{
			render: function() {

				if(!$("#page5Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page5Page").attr("src","/mainFrame/organizeWeb/talent/projectDetail.jsp?id="+parentId);
					$("#page5Page")[0].onload = function() {
						resizePage5Pageframe();
						parent.HidenLoading();
					}
				}else{
					resizePage5Pageframe();
					document.getElementById('page5Page').contentWindow.detailVue.getInfo();

				}
			}
		}
	}

	</script>
	 <div class="tabbable trainClassTabbable" style="padding:10px;padding-bottom: 0px;height: 100%;overflow: hidden" id="tabbable">
		<div class="nav-tabs-wrap">
			<ul class="nav nav-tabs" id="myTab">
				
				<li class="active"  rootid="1">
					<a data-toggle="tab" href="#page1" >
						<spring:message code="z_0828"/>
					</a>
				</li>
                <li rootid="2">
					<a data-toggle="tab" href="#page2"> 
						<spring:message code="auto_2088"/>
					</a>
                </li>
                <li class="dropdown"  rootid="3">
                    <a data-toggle="tab" href="#page3">
                       <spring:message code="auto_2090"/> 
                   </a>
               </li>
				<li class="dropdown"  rootid="4">
					<a data-toggle="tab" href="#page4">
						<spring:message code="z_0825"/>
					</a>
				</li>
				<li class="dropdown" rootid="5">
					 <a data-toggle="tab" href="#page5">
						<spring:message code="z_0829"/>
					</a>
				</li>

				<div class="text-right el-col el-col-11" style="padding-left: 10px; padding-right:24px;  position: absolute;right: 0;">
					<div class="btn-group">
								
					<button  title=" <spring:message code='auto_2099' />" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule_talent">
					    <spring:message code="auto_2099" /></button>
					<button title="<spring:message code='z_0054'/>" type="button" class="btn btn-primary btn-sm fromApply" id="publicModule">
						<spring:message code="z_0054" />
					</button>
					<button title="<spring:message code='auto_2100'/>" type="button" class="btn btn-primary btn-sm fromApply" id="stopModule">
						<spring:message code="auto_2100" />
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

			<div id="page4" class="tab-pane fade">  
                <iframe frameborder="0" id="page4Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
            </div>

            <div id="page3" class="tab-pane fade">  
                <iframe frameborder="0" id="page3Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
            </div>

            <div id="page5" class="tab-pane fade">
                <iframe frameborder="0" id="page5Page"  class="contentframe"  style="height:100%"  width="100%"  ></iframe>
            </div>
                
        </div>
    </div>

	</form>
	<script type="text/javascript">
	var parentId = null;
	var trigger = false;
	var pubState = null

	function resizePageFunc (href) {
        console.log('resizePageFunc',href);
        window.parent.g_RouteVue.addExtendInfo(window.location.href, {tab: href});
        configData[href].render();

        if(href == '#page3' && $('#page3Page').contents().find('.context-menu-list').length){
            hiddenMenu('#page3Page','#addMember')
        }
        function hiddenMenu(pageName,btnID){
            $(pageName).contents().find(btnID).removeClass('context-menu-active')
            $(pageName).contents().find('#context-menu-layer').remove()
            $(pageName).contents().find('.context-menu-list').remove()
            $(pageName).contents().find('.context-menu-root').remove()

        }
	}

	g_docReady = (function(){

		let formPage = GetRequest()["from"]
		parentId  = GetRequest()["id"];
		console.log('GetRequest',formPage,parentId);

		if(	formPage== 'projectPage'){//如果从学习项目管理跳转过来则展示任务管理的tab
			resizePageFunc('#page4')
		}
		if(formPage =='srudyProjectTemp'){
			$("#publicModule").hide();
            $("#stopModule").hide();
		}else{
			PostRequest("/mainFrame/trainWeb/cert/queryTalentTrainInfo",function(res) {	
				if(res.state == 'publish'){
					pubState = true
					$("#publicModule").hide();
					$("#stopModule").show();
				}else if(res.state == 'nopublish'){
					pubState = false
					$("#publicModule").show();
					$("#stopModule").hide();
				}						
			}, {"id": parentId  })
		}
	   
		let currentTabId = ''
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){

			var target=$(this).attr("href");
			resizePageFunc(target)
			currentTabId = target
		});
		$('a[data-toggle="tab"]').on('click', function (e) {
			
            if (currentTabId == '#page2' && !pubState) {
				document.getElementById('page2Page').contentWindow?.basicVue?.submitForm('parent')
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

	$("#returnModule_talent").click(function() {
		backRoutePath(1);
	});
	$("#publicModule").click( function() {
		PostRequest("/mainFrame/trainWeb/cert/publishOrStop",
			function(data) {	
				if (data["result"] == "success") {
					pubState = true
					$("#publicModule").hide();
					$("#stopModule").show();
				} else if(data.result =='Failed' && data.param){
					OpenBigMsgDlg(data.param)

				}else{
                    OpenMsgDlg(getLanguage("z_0830"));
				}										
			}, {"id": parentId  })
	});

	$("#stopModule").click( function() {
		PostRequest("/mainFrame/trainWeb/cert/publishOrStop",
			function(data) {
				if (data["result"] == "success") {
					pubState = false
					$("#publicModule").show();
					$("#stopModule").hide();
				} else if(data.result =='Failed' && data.param){
                        OpenBigMsgDlg(data.param)

                    }else{
						OpenMsgDlg(getLanguage("z_0830"));
                    }			
			}, {"id":parentId  })
	});
        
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
