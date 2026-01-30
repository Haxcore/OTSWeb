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
		$("#page4").css("height", (getIframeHeight()- $("#page4").offset().top - 12 )+"px");
	}
	
	function resizePage5Pageframe(){
		$("#page5").css("height", (getIframeHeight()- $("#page5").offset().top - 12 )+"px");
	}	
		
	
	var configData = {
		"#page1": {
			render: function() {
				if(!$("#page1Page").attr("src")){
					let parentId  = GetRequest()["id"];
					let skill  = GetRequest()["iskill"];
					$("#page1Page").attr("src","/mainFrame/trainWeb/studyProject/overview.jsp?id="+parentId+"&iskill="+skill);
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

					let parentId  = GetRequest()["id"];
					let formPage = GetRequest()["from"]

					$("#page2Page").attr("src","/mainFrame/trainWeb/studyProject/basicInfo.jsp?id="+parentId+"&from="+formPage);
					$("#page2Page")[0].onload = function() {
						resizePage2Pageframe();
						parent.HidenLoading();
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

					$("#page3Page").attr("src","/mainFrame/trainWeb/studyProject/memberMgr.jsp?id="+parentId +"&from="+GetRequest()["from"]);
					$("#page3Page")[0].onload = function() {
						resizePage3Pageframe();
						parent.HidenLoading();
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
					$("#page4Page").attr("src","/mainFrame/trainWeb/studyProject/stepConfig.jsp?id="+parentId +"&from="+GetRequest()["from"]);
					$("#page4Page")[0].onload = function() {
						resizePage4Pageframe();
						parent.HidenLoading();
					}
				}else{
					resizePage4Pageframe();
					document.getElementById('page4Page').contentWindow?.stepVue?.getInfoDate();
				}
			}
		},
		"#page5":{
			render: function(fromPage,roundId,userId,user,type) {

				console.log('studyproject 父页面',fromPage,roundId,userId,type,user);

				if(!$("#page5Page").attr("src")){
					var parentId  = GetRequest()["id"];
					$("#page5Page").attr("src","/mainFrame/trainWeb/studyProject/progress.jsp?id="+parentId+"&fromPage="+fromPage +"&roundId="+roundId +"&userId="+userId +"&user="+user +"&type="+type);
					$("#page5Page")[0].onload = function() {
						resizePage5Pageframe();
						parent.HidenLoading();
					}
				}else{
					var parentId  = GetRequest()["id"];
					$("#page5Page").attr("src","/mainFrame/trainWeb/studyProject/progress.jsp?id="+parentId+"&fromPage="+fromPage +"&roundId="+roundId +"&userId="+userId +"&user="+user +"&type="+type);
					$("#page5Page")[0].onload = function() {
						resizePage5Pageframe();
						parent.HidenLoading();
					}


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
						 <spring:message code="z_0584"/>
					</a>
				</li>
                <li rootid="2">
					<a data-toggle="tab" href="#page2"> 
						<spring:message code="auto_2088"/>
					</a>
				</li>
				<li class="dropdown"  rootid="4">
						<a data-toggle="tab" href="#page4">
						<spring:message code="y_0002"/> 
					</a>
				</li>
				<li class="dropdown forTalent"  rootid="3">
					 <a data-toggle="tab" href="#page3">
						<spring:message code="auto_2090"/> 
					</a>
				</li>

				<li class="dropdown" rootid="5">
					 <a data-toggle="tab" href="#page5">
						<spring:message code="auto_2072"/> 
					</a>
				</li>

				<div class="text-right el-col el-col-11" style="padding-left: 10px; padding-right:24px;  position: absolute;right: 0;">
					<div class="btn-group">
								
					<button  title=" <spring:message code='auto_2099' />" type="button" class="btn btn-primary btn-sm fromApply" id="returnModule">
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

            <div id="page3" class="tab-pane fade forTalent">  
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

	function resizePageFunc (href) {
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
		var parentId  = GetRequest()["id"];		
		let type = GetRequest()["type"] 
		console.log('GetRequest',type,formPage,parentId);

		
        if(formPage =='srudyProjectTemp' || type =='forTalent'){
			$("#publicModule").hide();
            $("#stopModule").hide();
		}else{
			getPublishState()
		}
		if(formPage && (formPage =='coursePage' || formPage =='examinationPage' || formPage =='questionnaire')){
			resizePageFunc('#page4')
		}

		if(type && type =='forTalent'){
			$('#returnModule').text(getLanguage('x_0375'));
			$('#returnModule').attr("title", getLanguage('x_0375'))
			resizePageFunc('#page4')
		}

        $("#returnModule").click(function() {
			if(type && type == 'forTalent'){
				backRoutePath(1,false,'&from=projectPage')
				return
			}else{
				backRoutePath(1);
			}
		});
		if (typeof (type) != 'undefined' && (type == "forTalent")) {
			$(".forTalent").hide();
		}

        $("#publicModule").click( function() {
            PostRequest("/mainFrame/trainWeb/studyGroup/publishOrStop",
                function(data) {	
                    if (data["result"] == "success") {
						$("#publicModule").hide();
						$("#stopModule").show();
						sessionStorage.setItem("studyProjectPubState", '1');
                    } else {
                    	OpenMsgDlg(data["param"]);
                    }										
                }, {"id": parentId  })
        });

        $("#stopModule").click( function() {
            PostRequest("/mainFrame/trainWeb/studyGroup/publishOrStop",
                function(data) {
                    if (data["result"] == "success") {
						$("#publicModule").show();
						$("#stopModule").hide();
						sessionStorage.setItem("studyProjectPubState", '0');
                    } else {
                    	OpenMsgDlg(data["param"]);
                    }			
                }, {"id":parentId  })
        });
		
		let currentTabId = ''
		$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
			
			if(trigger){
				trigger = !trigger
				return
			}

			var target=$(this).attr("href");
			resizePageFunc(target)

			let iframe = document.getElementById("page5Page"); // 获取 iframe 元素
			let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
			if(target !=='#page5'){
				childWindow.fromPage = ''
				childWindow.fromRound = ''
				childWindow.fromUser = ''
			}
			currentTabId = target
		});

		$('a[data-toggle="tab"]').on('click', function (e) {
			
            if (currentTabId == '#page2' && !parseInt(sessionStorage.getItem("studyProjectPubState"))) {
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


	function getPublishState(params) {
		PostRequest("/mainFrame/trainWeb/studyGroup/basicInfo", function (res) {
			
			let publishState=res.state == 'publish' ? '1' :'0';
			sessionStorage.setItem("studyProjectPubState", publishState);
			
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
