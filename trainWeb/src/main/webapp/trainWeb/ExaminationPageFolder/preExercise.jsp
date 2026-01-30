<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
</head>
<body>
	<div class="container-fluid" style="margin-top: 10px;"><!-- container-fluid 100%宽度 -->
		<form id="preSetting" class="form-horizontal"><!-- 表单水平布局，form-group代替row样式 -->
			<div class="form-group">
				<label class="control-label col-md-2"><spring:message code="auto_2185"/>: </label> 
				<div class="col-md-10">
					<input type="number" @keydown="handleInput" v-model="number"></input>
				</div>
			</div>
			<div class="form-group">
				<div class="control-label col-md-2">
					<label><spring:message code="auto_2332"/>: </label> 
				</div>
				<div class="col-md-10">
					  <select v-model="difficult" @click="checkNumber">
					    <option value="3"><spring:message code="auto_1731"/></option>
					    <option value="0"><spring:message code="4000_easy"/></option>
					    <option value="1"><spring:message code="4000_general"/></option>
					    <option value="2"><spring:message code="4000_difficult"/></option>
					  </select>
				</div>
			</div>
			<div class="form-group form-horizontal" >
				<div class="control-label col-md-2">
					<label><spring:message code="auto_2333"/>: </label> 
				</div>
				<div class="col-md-6" style="padding-top: 6px;">
					<div class="col-md-2" v-for="(item,i) in selectItems">
						<!-- 多选框 -->
							<input  v-model="item.toggle"
	  								true-value=true
	  								false-value=false
	  								type="checkbox" 
	  								:id="item.id"
	  								:disabled="item.number>0?false:true"
	  								:value="item.id">{{item.name}}({{item.number}}<spring:message code="auto_2266"/>)</input>
					</div>
				</div>
			</div>
			<div class="form-group" style="text-align:center">
				<div class="col-md-12">
					<button  type='button' v-on:click="save" class="btn btn-primary"><spring:message code="auto_1217"/></button>
					<button  type='button' v-on:click="delet" class="btn btn-default"><spring:message code="0000_title_del"/></button>
				</div>
			</div>
		</form>	
	</div>
</body>
<script type="text/javascript">
	var eId=sessionStorage.getItem("examinationId");
	//var pState=parseInt(GetRequest()["pState"]);//考试发布状态
	var preSettingObj=new Vue({
		el:"#preSetting",
		methods:{
			 save:function(e){
					if(!!parseInt(sessionStorage.getItem("examPubState"))){
						OpenMsgDlg(""+getLanguage("auto_1807")+"");
						return;
					}
				 	if(this.selected=""){
				 		OpenMsgDlg(""+getLanguage("auto_2334")+"");
				 		return;
				 	}
				 	if(this.number<=0){
				 		OpenMsgDlg(""+getLanguage("auto_2335")+"0");
				 		return;
				 	}
				 	debugger;
				 	var count=0;
				 	for(var i=0;i<this.selectItems.length;i++){
				 		
				 		if(JSON.parse(this.selectItems[i].toggle)){
				 			
					 		count=count+this.selectItems[i].number;
				 		}
				 	}
					if(parseInt(this.number)>count){
						OpenMsgDlg(""+getLanguage("auto_2336")+"");
						return;
					}
				 	console.log(this._data);
					PostRequest("saveOrUpdatePreExerciseSetting",
							function(data) {
								if (data["result"] !="success") {
									OpenMsgDlg(data["param"]);
								} else {
									OpenMsgDlg(""+getLanguage("auto_1761")+"");
								}
							}, 
							{"id": eId,"data": JSON.stringify(this._data)});
			 },
			 ichange:function(e){
				 debugger;
			      var qCount=0;
			      for(var i=0;i<this.selectItems.length;i++){
			    	  qCount=qCount+this.selectItems[i].number;
			      }
			      if(parseInt(this.number)>qCount){
			    	  this.number=qCount;
			      }
			 },
			 handleInput:function(e) {
				 debugger;
			      let a = e.key.replace(/[^\d]/g, "");
			      if (!a) {
			        e.preventDefault();
			      }

			 },
			 checkNumber:function(e){
				 reloadQuestionSetting();
			 },
			 delet:function(e){
					 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
								 PostRequest("deletePreExercise",
											function(data) {
												if (data["result"] !="success") {
													OpenMsgDlg(data["param"]);
												} else {
													//刷新界面
													window.location.reload();
												}
											}, 
											{"id": eId});
								 });
			 }
		},
		data:{
			number:0,
			difficult:"3",
 			selectItems:[
 					{"id":"selectquestionexam","name":""+getLanguage("4000_22")+"","toggle":false,"number":0},
 					{"id":"mulselectquestionexam","name":""+getLanguage("4000_23")+"","toggle":false,"number":0},
 					{"id":"judgequestionexam","name":""+getLanguage("4000_judgeQuetion")+"","toggle":false,"number":0},
 					{"id":"fillquestionexam","name":""+getLanguage("4000_35")+"","toggle":false,"number":0},
 					{"id":"essayquestionexam","name":""+getLanguage("4000_essayquestion")+"","toggle":false,"number":0},
 					],

		}
	});
	PostRequest("selectPreExerciseSetting",
		function(data) {
			if (data["result"] != 'Failed') {
				//preSettingObj._data=data;
				preSettingObj.number=data.number;
				preSettingObj.difficult=data.difficult;
				preSettingObj.selectItems=data.selectItems;
				var jsonItem=preSettingObj.selectItems;
				for(var i=0;i<jsonItem.length;i++){//name保存的是原data数据，为国际化name需重构name属性
					var fname="";
					if(jsonItem[i]["id"] == "selectquestionexam"){
						fname=getLanguage("4000_22");
					}else if(jsonItem[i]["id"] == "mulselectquestionexam"){
						fname=getLanguage("4000_23");
					}else if(jsonItem[i]["id"] == "judgequestionexam"){
						fname=getLanguage("4000_judgeQuetion");
					}else if(jsonItem[i]["id"] == "fillquestionexam"){
						fname=getLanguage("4000_35");
					}else if(jsonItem[i]["id"] == "essayquestionexam"){
						fname=getLanguage("4000_essayquestion");
					}
					jsonItem[i]["name"]=fname;			
					 
				}	
			}
			reloadQuestionSetting();
		}, 
		{"id": eId});
	function reloadQuestionSetting(){
		PostRequest("selectExaminationQuestionNumberJsonData",
				function(data) {		
						//根据data更新题目数量
						var jsonItem=preSettingObj.selectItems;
						for(var i=0;i<jsonItem.length;i++){
							jsonItem[i]["number"]=data[jsonItem[i]["id"]]
							
							 
						}		
				}, 
				{"id": eId,"type":"forexam","difficult":preSettingObj.difficult,"ptype":0});
	}
</script>
</html>
