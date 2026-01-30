<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><spring:message code="auto_803"/></title>
<link rel="stylesheet"   type="text/css" href="/mainFrame/commonResource/js/showLoading/css/showLoading.css"/>
</head>
<style>
	@media print{
	    /*隐藏不打印的元素*/
	    .no-print{
	        display:none;
	    }
	      table { page-break-after:avoid }
		  tr    { page-break-inside:avoid; page-break-after:avoid }
		  td    { page-break-inside:avoid; page-break-after:avoid }
		  thead { display:table-header-group }
		  tfoot { display:table-footer-group }
	    /*其他打印样式*/
 
		}
	@page{     
	     margin: 30px;
	     table{
		        page-break-inside: avoid;
		        page-break-after: avoid;
		    } 
	}
</style>
<body>
		<form>
			<%@ include file="../../commonResource/jsp/head.jsp"%>
			<script type="text/javascript">
					InitQuestionExam()  
			</script>
			<div id="loading-indicator-showloading" class="loading-indicator" style="position: absolute; z-index: 5001; left: 920px; top: 439.5px;"></div>
			<div id="preprint">
				<template id="preprintTemplate">
					<div :readonly="readonly" style="width: 100%; margin: auto" id="exam">
						<div class="text-right" style="padding-left: 10px; padding-right:24px;">
							<button id="print"  title="print" type="button" class="btn btn-primary btn-sm" v-on:click="printPage"><spring:message code="auto_841"/></button>
						</div>
						<div class="row questionblock" style="padding: 20px;margin-bottom:20px; ">
							<div>
								<h3 class="questionExamName">&nbsp&nbsp{{examinationTitle}}</h3>
							</div>
							<div>
								<div  >&nbsp&nbsp{{calcExaminationQuestionDesc}}</div>
								<div v-if="examinationProfile"  style="margin-top:10px;font-family:arial;color:black;font-size:18px;">&nbsp&nbsp{{examinationProfile}}</div>
							</div>
						</div>
		
						<div class="row " style="">
							<div class="col-md-12 " style="padding: 0px">
								<div v-for="(item ,i) in data" :key="i" class="row questionblock"
									 :style="{'margin': '0px'}">
									<!-- 格式化组件 -->
									<component  v-if="initDone || item.questiontype!='questionGroup'" :is=item.questiontype :pre="pre" :group="autoGroup" :groupinfo="groupInfo" :no=item.no :data=item></component>
									<!-- v-bind:is 切换不同组件 -->
								</div>
							</div>
						</div>
					</div>
				</template>
			</div>
		</form>
</body>

<script type="text/javascript" language="javascript">


	var g_readonly=true;
	var loadingMager = null;
	$(function(){
		  loadingMager = new LoadingMager();
		setInterval(function() {
		 
			  loadingMager.execute();
		}, 100)
		var type=GetRequest()["type"];
		var paperId=GetRequest()["paperId"];
		var parentId=GetRequest()["parentId"];
		var rootId=GetRequest()["rootId"];

		var param={"id":paperId,"type":type,"parentId":parentId,"rootId":rootId};
		var g_vue;
		debugger;
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/getExaminationPaperInner",
				function(data) {
					debugger;
  		   			 data.taskSelectOpen=false;
  		   			 data["readonly"]=true;
  		   			 data["pre"] = true;
					//本页Vue实例，所有数据在data这里得到
  		   			// 生成一个groupInfo的参数，用来管理分组component的显示和隐藏
					var groupInfo = {};
					if(data.autoGroup){
						$.each(data.data, function(index, item) {
							if(item.questiontype === "questionGroup"){
								groupInfo[item.groupQuestiontype] = item;
							}
						})
					}
					data.groupInfo = Object.assign({}, groupInfo);
					data.initDone = false;
					g_vue = new Vue({
						el : '#preprint',
						template: $("#preprintTemplate").html(),
						data:function(){  
							
							return	data
					 
						},
						computed : {
							calcExaminationQuestionDesc: function(){
								var title = ""+getLanguage("auto_1787")+"" +this._data._totalquestion +   " "+getLanguage("auto_1788")+""  +parseFloat(this._data._totalScore).toFixed(1) + ""+getLanguage("auto_1790")+"";
								if(!IsNull(this._data._passmark )){
									 title += ","+getLanguage("auto_2012")+""
									   	+ (parseFloat(this._data._totalScore) > 0 ?(parseFloat(this._data._passmark) / 100  * parseFloat(this._data._totalScore)).toFixed(1):0)
									 	+""+getLanguage("auto_1790")+"";
								 }
								 
								 if(!IsNull(this._data._time )){
									 title += ","+getLanguage("auto_1791")+" "+ this._data._time +""+getLanguage("auto_1792")+" ";
								 }
								 return title;	
							} 
						},
						methods : {
							printPage:function(e){
								
								$("#print").hide();
								
								window.print();
								
								$("#print").show();
							},
							changeShow: function(item, showFlag){
								var newGroupInfo = Object.assign({},this.groupInfo);
								if(showFlag){
									newGroupInfo[item.questiontype] && newGroupInfo[item.questiontype].questionnumber++
								}else{
									newGroupInfo[item.questiontype] && newGroupInfo[item.questiontype].questionnumber--
								}
								this.groupInfo = Object.assign({}, newGroupInfo);
							}
						},
						mounted:function(){
							//格式化题目格式，select改为checkbox等
							debugger;
							var obj=$("select");
							//遍历select
							$.each(obj, function(i,val){
								//读取options的值保存到checkbox中
								var checks="";
								$.each(val.options, function(i,oVal){
								//读取options的值保存到checkbox中
									 var tt=oVal.value;
									 if(!IsNull(tt)){
										 var optionItem   =  '<span class="lbl bigger-120">'+tt+'</span><input type="checkbox" disabled style="width: 18px; height: 18px;" checkItem="'+ tt+'"/> '; 
									     checks=checks+ optionItem;
									 }
								});
								 $(val).replaceWith($(checks));
							 });
							this.initDone = true;
							$("#loading-indicator-showloading").hide();
						}

					});
					
				},param	
		
		);
		
	})
</script>
</html>
