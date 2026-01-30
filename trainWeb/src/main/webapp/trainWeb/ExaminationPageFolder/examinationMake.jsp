<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>

</head>
<body>
    <div class="container-fluid  form-horizontal createPaper" style="margin-top: 10px;text-align:center;display:none">
		<div class="row-fluid form-group" style="margin-top:200px">
			<button  type='button' class="btn btn-primary" id="createRandom"><spring:message code="auto_2182"/></button>
			<button  type='button' class="btn btn-primary" id="createStatic"><spring:message code="4000_36"/></button>
			<button  type='button' class="btn btn-primary" id="createFromTemplate"><spring:message code="auto_2170"/></button>
		</div>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
</body>
<script type="text/javascript">
	//获取考试id
	var parentId=GetRequest()["id"];
	var type= GetRequest()["type"] || "forexam";
	var paperId='default';
    var needMoreQuestion=false;
	//var pState=parseInt(GetRequest()["pState"]);//考试发布状态
	var default_name;
	//页面加载完成后
	
	function reloadquestionnumber()
	{
		reload();
	}
	$(function(){
		
		//查询考试中是否存在试卷
		PostRequest("selectPaperByExaminationId",function(data){
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			needMoreQuestion=data["needMoreQuestion"];
			paperId=data["paperId"];
			default_name=data["default_name"];
	
			if(data["result"]!="Failed"){
				//存在试卷页面跳转到试卷设置
				isRandom=data["type"];
				location.href="examinationPaperSetting.jsp?parentId="+parentId 
						+"&paperId="+paperId
						+"&pState="+pState
						+"&type="+type
						+"&isRandom="+isRandom
						+"&back=myExamination";
			}else{
				$(".createPaper").show();
			}
		},{"id":parentId,"type":type});//传入考试id，返回paperId
		
		$("#createRandom").click(function(){
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			 if(pState){			
					parent.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
				}
			
			
			//切换到试卷创建窗口-随机试卷
			if(!needMoreQuestion){
				ShowLoading();
				location.href="examinationPaperSetting.jsp?parentId="+parentId 
						+"&pState="+pState
						+"&type="+type
						+"&isRandom="+"0"
						+"&init="+"init"
						+"&default_name="+default_name
						+"&back=myExamination";
			}else{
				parent.OpenMsgDlg(""+getLanguage("auto_2291")+"");
			}

		});
		$("#createStatic").click(function(){
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			 if(pState){			
				 parent.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
				}
			//切换到试卷创建窗口-固定试卷
			if(true){
				
				location.href="examinationPaperSetting.jsp?parentId="+parentId 
						+"&pState="+pState
						+"&type="+type
						+"&isRandom="+"1"
						+"&init="+"init"
						+"&default_name="+default_name
						+"&back=myExamination";
			}else{
				
				parent.OpenMsgDlg(""+getLanguage("auto_2291")+"");
			}

		});
		
		$("#createFromTemplate").click(function(){
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			if(pState){			
				 parent.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
			}
			
			//打开对话框，从试卷模板中选择,添加到考试中,跳转到试卷设置页面（当做固定试卷进行配置）
			 OpenSelectPaperTemplate(function(ret){
				 
				 if(ret.lenght == 0){
					 return;
				 }
					 
				 var param = {
							"paperId" : ret ["id"],
							"parentId":parentId,
							"type":type
						};
				  console.log("param",param);

				  PostRequest("addExaminationPager",function(data){						  
					  
					  if (data["result"] !="Failed") {
						  						  
						  //打开页面设置页面
						  location.href="examinationPaperSetting.jsp?parentId="+param.parentId 
							+"&paperId="+data.paperId
							+"&pState="+pState
							+"&type="+type
							+"&isRandom="+"1"
							+"&back=myExamination";
							
						} else {
							OpenMsgDlg(getLanguage("z_0057"));
						}
					  
				  },param); 
				 
			 },{"isMult":"0"});
			 

		});
		
		if(!IsNull(parent.resizeExaminationMakeframe))
			{
			parent.resizeExaminationMakeframe();
			}
	});
	function reload(){
		//查询考试中是否存在试卷
		SendRequest("selectPaperByExaminationId",function(data){
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			needMoreQuestion=data["needMoreQuestion"];
			paperId=data["paperId"];
			default_name=data["default_name"];
	
			if(data["result"]!="Failed"){
				//存在试卷页面跳转到试卷设置
				isRandom=data["type"];
				location.href="examinationPaperSetting.jsp?parentId="+parentId 
						+"&paperId="+paperId
						+"&pState="+pState
						+"&type="+type
						+"&isRandom="+isRandom
						+"&back=myExamination";
			}else{
				$(".createPaper").show();
			}
		},{"id":parentId,"type":type});//传入考试id，返回paperId
	}
</script>
</html>
