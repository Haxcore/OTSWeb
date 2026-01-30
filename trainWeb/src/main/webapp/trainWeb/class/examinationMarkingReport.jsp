<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2018"/></title>

<link rel="stylesheet" href="../css/global.css" />
</head>
<body style="background-color: rgb(138, 138, 138); font-family: Helvetica Neue, Helvetica, PingFang SC, Hiragino Sans GB, Microsoft YaHei, Arial, sans-serif">
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
			<script type="text/javascript">
			InitQuestionExam()
			</script>
		<!-- #section:basics/navbar.layout -->
		<div>
			<div :readonly="readonly" style="width: 1140px; margin: auto" id="report">
				<div class="row questionblock" style="padding: 20px;margin-bottom:20px">
					<h3 class="questionExamName">&nbsp&nbsp{{examinationTitle}}</h3>
				</div>
				<div class="row " style="">
					<div class="col-md-8 " style="padding: 0px">
						<!-- data为返回json中的一个数组array属性 -->
						<div v-for="(item ,i) in data" :key="i" class="row questionblock" 	:style="{'margin': '0px'}">
						
							<component :is=item.questiontype :no=i+1 :data=item></component> <!-- v-bind:is 切换不同组件 -->
						</div> 
						
						<div class="row" style="margin: 0px; margin-top: 20px; padding: 20px">
							
							<div class="col-md-12 text-center">
							
								<button  type='button' class="btn btn-primary" v-on:click='sub'><spring:message code="submit"/></button>
							
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</form>
	<script type="text/javascript">
	 var vue=null;
	 var examinationReportID= GetRequest()["id"];
	 var tableid= GetRequest()["tableid"];
	 var wfid= GetRequest()["wfid"];
 	 var g_readonly=true;
 	 function submitSuccessCallback()
 	 {
			if(GetRequest()["backtype"]  == "function")
			{
			 
			eval("window.parent."+GetRequest()["backfun"]+"()");
			}
		 
		if(GetRequest()["back"] == "examinationMarking") 
			{
 
			 
				parent.AddItem("/mainFrame/trainWeb/ExaminationPageFolder/examinationMarking.jsp");
			}
 	 }
		$(function() {  
				PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationReportJsonById",
						function(data) {
							data["readonly"]=true;//只读
							vue=new Vue({
								el:"#report",
								methods:{
										sub:function(e) {//提交
											OpenConfirmDlg(""+getLanguage("auto_2015")+"?", function(param){
												PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/submitMarkingReport",
														function(data) {			
															if(data["result"] == "success")
																{		
															 
																submitSuccessCallback();
																}
															else
																{
																 if(data["param"] == "neednext")
																	 {
																	 dealworkflowSubResult("/mainFrame/trainWeb/ExaminationPageFolder/submitMarkingReport", param, submitSuccessCallback);
																	 }
																 else
																	 {
																	 OpenMsgDlg(data["param"]);
																	 }
																
																}
														},param);/* PostRequest  */
													}, /* function(param) */
												{
												"id":examinationReportID,	
												"tableid":tableid,
												"wfid":wfid,
												"data":JSON.stringify(vue._data.data)
											});	/* OpenConfirmDlg */
										}
									},/* method */
								data(){
								  	return data;
								  	},
								created:function(){
									
								}
							});/* vue */
						},/* PostRequest*/
				{"id":examinationReportID}		
				);
		});
	</script>
</body>
</html>
