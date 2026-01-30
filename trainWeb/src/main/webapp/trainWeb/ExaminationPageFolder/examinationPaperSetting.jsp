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

	</div>
	<div class="createSet">
		<div id="createSetting"></div>
		<div class="form-group" style="text-align:center" id="btn-group">		
			<button  type='button' id="saveBtn" style="display:none"  class="btn btn-primary"><spring:message code="auto_1217"/></button>
			<button  type='button' id="nextBtn" style="display:none" class="btn btn-primary"><spring:message code="auto_2180"/></button>
			<button  type='button' id="back" style="display:none" class="btn btn-normal"><spring:message code="auto_2305"/></button>
			<button  type='button' id="reChoice" style="display:none" class="btn btn-normal"><spring:message code="auto_2305"/></button>
			<button  type='button' id="deleteBtn" style="display:none" class="btn btn-normal"><spring:message code="0000_title_del"/></button>
		</div>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
</body>
<script type="text/javascript">
	//获取考试id
	var type=GetRequest()["type"];
	var parentId = GetRequest()["parentId"];
	var paperId=GetRequest()["paperId"];
	var pState=parseInt(GetRequest()["pState"]);//考试发布状态
	var isRandom=parseInt(GetRequest()["isRandom"]);
	var init=GetRequest()["init"];
	var default_name=GetRequestDecode()["default_name"];
	var fromPageType=GetRequestDecode()["fromPageType"];

	function reloadquestionnumber(){
		if(!IsNull(paperId) && paperId != "-1"){
			updateExistQuestionNumber(g_data);
		}
		else{
			updateExistQuestionNumber();
		}
	}
	var g_data;
	
	//页面加载完成后
	$(function(){
		// 遇到异常情况，重新查询试卷信息， 进行更新
		var refershExamPaper = function(tip) {
			window.top.OpenMsgDlg(tip, function() {
				console.error("1111111")
				// 考试管理
				if(type === "forexam"){
					location.href = "/mainFrame/trainWeb/ExaminationPageFolder/examinationMake.jsp?id=" + parentId
				// 课程管理
				}else if(type === "forCourse"){
					location.href="/mainFrame/trainWeb/course/coursePaperMgr.jsp?id="+parentId +"&type="+type
				}else if(type === 'forCompetition'){
					location.href="/mainFrame/trainWeb/competition/competitionPaperMgr.jsp?id="+parentId +"&type="+type
				}
			})
		}
		if(!IsNull(paperId)){
			var postParm={
					src:"/mainFrame/trainWeb/ExaminationPageFolder/selectPaperById",
					data: { "id":paperId, "type":type},
					callback:function(data) {
						if(data && JSON.stringify(data) === "{}") {
							refershExamPaper(getLanguage("s_exam_0008"));
						}else{
							$.get("createPaper.jsp", function(ret) {
								$("#createSetting").html(ret);
								//根据data属性设置页面
								if(type=="forexam" || type =='forexamfromPageType'){
									$("#deleteBtn").show();	
								}
								initSetting(data);

								setType(isRandom);
								if(!isRandom){
									$("#nextBtn").hide();
								}else{
									$("#nextBtn").show();
								}
								updateExistQuestionNumber(data);
								HidenLoading();
								
								$("#saveBtn").show();
								if(type == "forCourse" || type =='forCompetition'){
									$("#back").show();
								}
							});
						}
					},
					
			};
			PostRequestPlugin(postParm);	
			
		}else{
			paperId="-1";
			$.get("createPaper.jsp",
				function(ret) {
					$("#createSetting").html(ret);
					//根据data属性设置页面
					//$("#deleteBtn").show();
					initPaper({"default_name":default_name});
					setType(isRandom);
					if(!isRandom){
						$("#nextBtn").hide();
					}else{
						$("#nextBtn").show();
					}
					updateExistQuestionNumber();
					HidenLoading();
					$("#saveBtn").show();
					if(type=="forCourse" || type =='forCompetition'){
						$("#back").show();
					}else{
						$("#reChoice").show();
					}					
				}
			);
		}
		$("#saveBtn").click(function(){
			if(GetRequest()["type"] != null){
			    if(GetRequest()["type"] == "forexam" && !!parseInt(sessionStorage.getItem("examPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   	}
			    if(GetRequest()["type"] == "forCourse" && !!parseInt(sessionStorage.getItem("cPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   	}
				if(GetRequest()["type"] == "forCompetition" && !!parseInt(sessionStorage.getItem("competitionPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   	}
			}
			saveSetting(false);
		});
		$("#nextBtn").click(function(){
			//后台查询发布和考试状态
			 ShowLoading();
			PostRequest("../ExaminationPageFolder/checkPaperState",function(data){
				HidenLoading();
				if(data["result"]=="success"){		
					//题目集合重新排列
					reloadArray();
					//保存设置
					saveSetting(true);
					//保存试卷设置信息为缓存
					sessionStorage.setItem("paperSettingData",getData());			
				}else{
						window.location.href="../ExaminationPageFolder/examinationPaperQuestion.jsp?id="+paperId
						+"&parentId="+parentId
						+"&isRandom="+isRandom
						+"&type="+type
						+"&fromPageType="+fromPageType;//本页面跳转
				}
			},{"id":paperId,"type":type,"parentId":parentId});	
			
		});
		$("#back").click(function(){
			if(GetRequest()["type"] == "forCourse"){
				window.location.href="/mainFrame/trainWeb/course/coursePaperMgr.jsp?id="+parentId +"&type="+type+"&fromPageType="+fromPageType;
			}else if(GetRequest()["type"] == "forCompetition"){
				window.location.href="/mainFrame/trainWeb/competition/competitionPaperMgr.jsp?id="+parentId +"&type="+type

			}
		});
		$("#reChoice").click(function() {
			var pState=!!parseInt(sessionStorage.getItem("examPubState"));
			window.location.href="examinationMake.jsp?id="+parentId+"&pState="+pState;
		})
		$("#deleteBtn").click(function(){
			if(GetRequest()["type"] != null){
			    if(GetRequest()["type"] == "forexam" && !!parseInt(sessionStorage.getItem("examPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   }
			    if(GetRequest()["type"] == "forCourse" && !!parseInt(sessionStorage.getItem("cPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   }
			   if(GetRequest()["type"] == "forCompetition" && !!parseInt(sessionStorage.getItem("competitionPubState"))){
			    	window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
			    	return;
			   }
			   
			}
			//判断考试是否发布，判断考试是否存在学员
			window.top.OpenConfirmDlg(""+getLanguage("auto_2289")+"?", function(data){
				ShowLoading();
				PostRequest("../ExaminationPageFolder/deletePaperByExaminationId",function(data){
					HidenLoading();
					
					var pState=!!parseInt(sessionStorage.getItem("examPubState"));
					if(data["result"]=="success"){
						window.location.href="examinationMake.jsp?id="+parentId+"&pState="+pState;
					}else{
						
						window.top.OpenMsgDlg(data["param"]);
					}
				},{"id":paperId,"type":type});
				
			},null);
		
		});
		if(!IsNull(parent.resizePreExerciseframe)){
			parent.resizePreExerciseframe();
		}
	});
	function updateExistQuestionNumber(data){
		var param={"id":parentId,"type":type,"ptype":isRandom};

		if(!IsNull(data)){
			param["difficult"]=data.difficult;
			g_data=JSON.parse(this.getData());
		}else{
			param["difficult"]=paper._data.difficult;
		}
		ShowLoading();	
		PostRequest("../ExaminationPageFolder/selectExaminationQuestionNumberJsonData",function(data){
			HidenLoading();
			updateQuestionNumber(data);
			
		},param);
	}
	function saveSetting(isRef){
		reloadArray();
		//获取vue对象json值
		var data=getData();
		var dataJson=JSON.parse(data);
		if(!$(".e-element").valid()){
			
			
			if (IsNull(dataJson["name"])) {
				window.top.OpenMsgDlg("" + getLanguage("auto_2306") + "");
				return;
			}
			else if(dataJson.name.length>20){
				window.top.OpenMsgDlg(getLanguage('x_0453'));
				return;
			}
			else {
				window.top.OpenMsgDlg("" + getLanguage("auto_2307") + "");
			}
			return;
		}
		var newArr = dataJson["items"].filter(function (obj) {
		    return obj.id=="essayquestionexam";
		});
		if(newArr[0]["setNumber"]>0){
			if(IsNull(dataJson['markerid'])){
			 
			}
		}
		//保存试卷设置saveExaminationPaperSetting selectExaminationQuestionNumberJsonData
		ShowLoading();
		PostRequest("../ExaminationPageFolder/addPaperByExaminationId",function(data){
			HidenLoading();
			if(data["result"]=="success"){
				window.top.OpenMsgDlg(""+getLanguage("auto_1761")+"");
				paperId=data["param"];//返回试卷id
					//根据设置生成题目集合
					if(!!isRandom){
						ShowLoading();
						PostRequest("../ExaminationPageFolder/generatingPaperQuestion",function(data){
							HidenLoading();
							if(data["result"]=="success"){
								if(isRef){
									console.log(parentId);
									window.location.href="../ExaminationPageFolder/examinationPaperQuestion.jsp?id="+paperId
											+"&parentId="+parentId
											+"&isRandom="+isRandom
											+"&type="+type+"&fromPageType="+fromPageType;//本页面跳转
								}
							}else{
								window.top.OpenMsgDlg(data["param"]);
							}
						},{"id":paperId,"generatParam":getData(),"type":type,"parentId":parentId});	
						$("#nextBtn").show();
					}
					if(type=="forexam"){
						$("#deleteBtn").show();
						// 保存成功之后隐藏返回的按钮
						$("#reChoice").hide();
					}
			}else{
				window.top.OpenMsgDlg(data["param"]);
			}
		},{"id":paperId,"data":data,"type":type,"parentId":parentId});
	}
</script>
</html>
