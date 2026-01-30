<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
</head>
<body>
	<div class="createSet">
		<div id="createSetting"></div>
		<div class="form-group" style="text-align:center" id="btn-group">		
			<button  type='button' id="saveBtn" class="btn btn-primary"><spring:message code="auto_1217"/></button>
			<button  type='button' id="back" class="btn btn-primary"><spring:message code="auto_2181"/></button>
		</div>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
</body>
<script type="text/javascript">
	//获取考试id
	var type="forPaper";
	//固定考试，随机考试标志位
	var isRandom=false;
	var vueData;
	var paperId=GetRequest()["paperId"];
	var paperName=GetRequestDecode()["paperName"];
	var paperProfile=GetRequestDecode()["profile"];
	var typeId=GetRequest()["typeId"];
	//页面加载完成后
	$(function(){
		//查询考试中是否存在试卷
		
		if(IsNull(paperId)){
			paperId="-1";
			initPaperSetting(1);
			
		}else{
			PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectPaperByExaminationId",function(data){
				
				vueData=data;
				if(data["result"]!="Failed"){
					//试卷初始化
					$.get("/mainFrame/trainWeb/ExaminationPageFolder/createPaper.jsp",
							function(ret) {
								$("#createSetting").html(ret);
								//根据data属性设置页面
								initSetting(vueData);
								var pt1=data["type"];
								setType(pt1);
								setTemplate(true);
					});
				}
				},{"id":paperId,"type":type});
		}
		$("#saveBtn").click(function(){
			if (!$(".need_check").valid()) {
			return;
			}
			saveSetting(false);
		});
		$("#back").click(function(){
			backRoutePath(1);
		});
	});
	function initPaperSetting(type){
		//试卷初始化
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/createPaper.jsp",
				function(ret) {
					$("#createSetting").html(ret);
					initPaper({"default_name":paperName});
					//后台获取data赋值vue实例
					setType(type);
					setProfile(paperProfile);
					setTemplate(true);
					saveSetting(true)
		});
	};
	function saveSetting(isRef){
		//获取vue对象json值
		var data=getData();
		//保存试卷设置saveExaminationPaperSetting selectExaminationQuestionNumberJsonData
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addPaperByExaminationId",function(data){
			if(data["result"]=="success"){
				OpenMsgDlg(""+getLanguage("auto_1761")+"");
				paperId=data["param"];//返回试卷id
				sessionStorage.setItem("paperBasic_paperId", paperId);
			}
		},{"id":paperId,"data":data,"type":type,"typeId":IsNull(typeId)?null:typeId});
	}
</script>
</html>
