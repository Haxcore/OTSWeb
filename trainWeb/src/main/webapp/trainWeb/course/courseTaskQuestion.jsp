<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2214"/></title>

<link rel="stylesheet" href="../css/train_mini.css" />
<link rel="stylesheet" href="../css/global.css" />
</head>
<body style="background: #f3f5f7;">
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="questionAnswerDlg" style="display: hidden;">

			<div class="form-group">
				<textarea type="text" id="questionAnswerDlg_content"
					style="width: 100%" placeholder="<spring:message code='0000_required'/>" name="questionDlg_content"
					required
					class="from-group questionAnswer_needcheck questionAnwserDlg_cell"></textarea>
				<input type="hidden" id="questionAnswerId" class="questionAnwserDlg_cell"></input>
			</div>

		</div>
		<div>
			<section id="courseTaskQuestionDetail" style="background: #f3f5f7;">
				<div class="content-wap">
					<section class="el-container">
						<main class="el-main" style="flex: 1 1 0%;">
						<section class="detail-header" style="padding-bottom: 5px;">
							<div class="head">
								<div class="title-point">
									<span class="title">{{data.title}}</span>
								</div>
								<div class="answer-time" style="float: right;">
									<div class="name-avatar">
										<span class="pointer"><img class="avatar"
											src="../img/people.png"></span> <span class="name">{{data.creater}} </span>
									</div>
									<div class="time">
										<span>{{data.createtime}}</span>
									</div>
								</div>
							</div>
							<div class="content rich-text">
								<span><p>{{data.content}}</p></span>
							</div>
							<div class="comment-input">
								<p class="title"><spring:message code="auto_2215"/></p>
								<div class="mt-10" style="height: 90px;">
									<div class="el-input el-input--medium">
										<textarea id="postTextarea_content"
											style="width: 100%; height: 77px; vertical-align: top; outline: none; resize: none; overflow: auto;" ></textarea>
									</div>

									<p class="answer-btn" style="float: right;"  v-on:click="postAnswer">
										<button type="button" 
											class="el-button el-button--primary el-button--medium">
											<span><spring:message code="auto_2216"/></span>
										</button>
									</p>
								</div>
							</div>
						</section>

						<section>
							<div class="box">
								<div class="comment-section list-item box-container"
									style="margin-bottom: 0; border-radius: 0; border-top: 1px solid #ebeef5;"
									v-for="(item) in data.answers">
									<coursequestionanswer :data=item> </coursequestionanswer>
								</div>
							</div>
							
						</section>
						</main>
					</section>
			</section>		
		</div>
			<div id="nav" style="margin: 0 200px;">
				<pagenav :data="data" :reloadcallback="reloadcallback" :id="navid"
					ref="navref" :total="total"> </pagenav>
			</div>
		</div>
		<script type="text/javascript">
			InitCourseCompent();
			Initpagenav();
		</script>
		<script type="text/javascript">
			var vue = null;
			var nav=null;
			var g_courseTaskQuestionID = GetRequest()["tqId"];
			$(function() {
		 /*    PostRequest(
						"/mainFrame/trainWeb/Course/querytaskQuestionAnswers?id="+g_courseTaskQuestionID,
						function(data) {
							console.log(data); */
							vue = new Vue(
									{
										el : "#courseTaskQuestionDetail",
										methods : {											
											postAnswer : function(w) {
												if(IsNull($("#postTextarea_content").val())){
													OpenMsgDlg(""+getLanguage("auto_2217")+"");
													return;
												}
												
												var param = {
														 "id":g_courseTaskQuestionID,
														 "content":$("#postTextarea_content").val(),
														};
														
														var url="/mainFrame/trainWeb/Course/postCourseQuestionAnswer"; 	 
														 
														PostRequest(url,function(data) {
															
																	if(data["result"]=="Failed"){
																		OpenMsgDlg(data["param"]);
																		return;
																	}else{
																		$("#postTextarea_content").val('');
																		  reloadPage();																																			 
																		OpenMsgDlg(""+getLanguage("auto_2154")+"");
																	}
														}, param);
											
											}										
										},
										data()
										{
											return {"data":{
												title:"",
												creater:"",
												createtime:"",
												content:""
											}};
										} 
														
									});
							/*	vue.data = data;
						  }, {
							"id" : g_courseTaskQuestionID
						});  */
				  nav = new Vue({
						el:"#nav",
						data()
						{
							return {"data":nav,'index':1,'total':0,'navid':'1'};
						},
						methods:{
							reloadcallback:function(pageIndex)
							{
								 PostRequest(
										 "/mainFrame/trainWeb/Course/querytaskQuestionAnswers",
													function(data) { 
											          if(data != null){
													    vue.data = data; 													
												        var size=data["total"];
														var navdata = [];
														for(var i=1; i<= parseInt(data["total"]) ; ++i)
														{
														navdata.push(i);
														}
														nav.data = navdata;													
														nav.total=parseInt(data["total"] );	
											          }
													}, {"id":g_courseTaskQuestionID,"page":pageIndex,"rows":5 });													
							}					
						
						}
					 
					});			  
				nav.reloadcallback(1);
				
				//问题编辑窗口
				$("#questionAnswerDlg").dialog({
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					width : 800,
					modal : true,
					appendTo : "form",
					resizable : true,
					//show: 'fade',
					////hide: 'fade',
					title : ""+getLanguage("auto_2112")+"",
					buttons : [
							{
								text : "<spring:message code='0000_ok'/>",
								"class" : "btn btn-primary btn-minier",
								click : function() {
									if (!$(".questionAnwserDlg_cell").valid()) {
										
											return;
										}
									var param = {
									 "content":$("#questionAnswerDlg_content").val(),
									 "id":$("#questionAnswerId").val()
									};
									
									var  url="/mainFrame/trainWeb/Course/editCourseQuestionAnswer";
									PostRequest(url,function(data) {
										
												if(data["result"]=="Failed"){
													$(".questionAnwserDlg_cell").val('');
													OpenMsgDlg(data["param"]);
													return;
												}else{
													$(".questionAnwserDlg_cell").val('');
													 reloadPage();
													OpenMsgDlg(""+getLanguage("auto_2154")+"");
												}
												$("#questionAnswerDlg").dialog("close");
									}, param);
								}
							},
							{
								text : "<spring:message code='0000_cancle'/>",
								"class" : "btn btn-default btn-minier",
								click : function() {
									$(this).dialog("close");
								}
							} ],
					close : function() {
					}
				});
				
			});
		   function  reloadPage(){//更新当前分页
			   nav.reloadcallback(IsNull(nav.$refs.navref.cur)? '1': nav.$refs.navref.cur);//解决分页无数据时nav.$refs.navref.cur为undefined的问题
			}
			function deleteQuestionAnswer(id){
				/* if(!!parseInt(sessionStorage.getItem("cPubState"))){
					
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				}; */
				OpenConfirmDlg(""+getLanguage("auto_2218")+"", function(){
					  PostRequest("/mainFrame/trainWeb/Course/deletetaskQuestionAnswer", function(){
						  //局部刷新
						  //判断当前页的数据为空，若为空，则将分页中的cur-1
						  if(vue.data.answers.length == 1){//删除前只有一条数据
							  nav.$refs.navref.cur =nav.$refs.navref.cur >1? nav.$refs.navref.cur-1 : 1;
						  }
						  reloadPage();
					  }, {"answerId":id}
					  );											  
				  });
			}
			function editQuestionAnswer(id,content){			
				/* if(!!parseInt(sessionStorage.getItem("cPubState"))){
					
					OpenMsgDlg(""+getLanguage("auto_2031")+""); 
					return;
				}; */
				 $("#questionAnswerDlg").dialog("option","title",""+getLanguage("auto_2219")+""); 
				 $(".questionAnwserDlg_cell").val('');
				 $("#questionAnswerDlg_content").val(content);
				 $("#questionAnswerId").val(id);
				 $("#questionAnswerDlg").dialog("open");
			}
			
		</script>
	</form>
</body>
</html>
