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
			<button  type='button' style="display:none" id="nextBtn" class="btn btn-primary"><spring:message code="auto_2180"/></button>
			<button  type='button' id="back" class="btn btn-primary"><spring:message code="auto_2181"/></button>
		</div>
	</div>
</body>
<script type="text/javascript">
	//获取考试id
	var type="forCourse";
	var parentId = GetRequest()["id"];
	var paperId=GetRequest()["pId"];
	//固定考试，随机考试标志位
	var isRandom=false;
	var paperType=GetRequest()["pType"];
	if(paperType=="random"){
			isRandom=true;
	}else{
			isRandom=false;
	}
	var vueData;
	//页面加载完成后
	g_docReady = (function(){
		
		  type="forCourse";
		  parentId = GetRequest()["id"];
		  paperId=GetRequest()["pId"];
		//固定考试，随机考试标志位
		  isRandom=false;
		  paperType=GetRequest()["pType"];
		if(paperType=="random"){
				isRandom=true;
		}else{
				isRandom=false;
		}
		
		
		//查询考试中是否存在试卷
		if(IsNull(paperId)){
			paperId="";
			if(isRandom){
				initPaperSetting(1);
			}else{
				initPaperSetting(0);
			}
		}else{
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectPaperByExaminationId",function(data){
			
			vueData=data;
			if(data["result"]!="Failed"){
				//试卷初始化
				$.get("/mainFrame/trainWeb/ExaminationPageFolder/createPaper.jsp",
						function(ret) {
							$("#createSetting").html(ret);
							//根据data属性设置页面
							var pt1=data["type"];
							if(pt1==0){
								isRandom=true;
								$("#nextBtn").hide();
							}else{
								$("#nextBtn").show();
							}
							setType(pt1);
							initSetting(vueData);
							updateExistQuestionNumber(data);
				});
			}
			},{"id":paperId,"type":type});
		}
		$("#saveBtn").click(function(){
			saveSetting(false);
		});
		$("#back").click(function(){
			window.location.href="/mainFrame/trainWeb/course/coursePaperMgr.jsp?id="+parentId +"&type=forCourse";
		});
		$("#nextBtn").click(function(){
			//题目集合重新排列
			reloadArray();
			//保存设置
			saveSetting(true);
			//保存试卷设置信息为缓存
			sessionStorage.setItem("paperSettingData",getData());
			//如果为固定试卷则,跳转到题目列表
		});
		
		
	});
	function initPaperSetting(type){
		//试卷初始化
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/createPaper.jsp",
				function(ret) {
					$("#createSetting").html(ret);
					//后台获取data赋值vue实例
					setType(type);
					if(type==1){
						$("#nextBtn").show();
					}else{
						$("#nextBtn").hide();
					}
					updateExistQuestionNumber();
		});
	};
	function updateExistQuestionNumber(data){
		var param={"id":parentId,"type":type};
		if(!IsNull(data)){
			param["difficult"]=data["difficult"];
		}else{
			param["difficult"]="3";
		}
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationQuestionNumberJsonData",function(data){
			
			
			updateQuestionNumber(data);
			
		},param);
	}
	function saveSetting(isRef){
		reloadArray();
		//获取vue对象json值
		var data=getData();
		//保存试卷设置saveExaminationPaperSetting selectExaminationQuestionNumberJsonData
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addPaperByExaminationId",function(data){
			if(data["result"]=="success"){

				paperId=data["param"];//返回试卷id
				if(isRef){
					//根据设置生成题目集合
					PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/generatingPaperQuestion",function(data){
						
						if(data["result"]=="success"){
							
							window.location.href="/mainFrame/trainWeb/ExaminationPageFolder/examinationPaperQuestion.jsp?id="+paperId+"&parentId="+parentId+"&type="+type;//本页面跳转
							
						}else{
							OpenMsgDlg(data["parma"]);
						}
					},{"id":paperId,"generatParam":getData(),"type":type,"parentId":parentId});	
				}
			}
		},{"id":paperId,"data":data,"type":type,"parentId":parentId});
	}
</script>
</html>
