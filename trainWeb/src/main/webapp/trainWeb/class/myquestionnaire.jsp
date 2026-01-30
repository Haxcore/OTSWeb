<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
	<link rel="stylesheet" href="../css/global.css" />


	<form>

		<section class="active-content" style="width: 1200px; margin: auto">
			<div class="content" id="items"  style="display:none">
			<div v-if="hasContent()" style="text-align:center">
			<img  src="/mainFrame/commonResource/images/nocontent.jpg"/>
			</div>
			
				<section class="el-step-container steps">
					<div class="el-steps groups el-steps--vertical no-index"
						style="margin-left: 0px;">
						<div class="item" style="min-height: 120px;"
							v-for="(item, i) in data" :key="i">
							<div class="content-left mr-10" style="width: auto;">
								<section class="left">
									<div class="year">{{item.year}}</div>
									<div class="month">{{item.month}}</div>
								</section>
							</div>
							<div class="el-step is-vertical" style="flex-basis: 50%;">
								<div class="el-step__head is-wait">
									<div class="el-step__line" style="margin-right: 0px;">
										<i class="el-step__line-inner"
											style="transition-delay: 0ms; border-width: 0px; height: 0%;"></i>
									</div>
									<div class="el-step__icon is-text">
										<!---->
										<div class="el-step__icon-inner">1</div>
									</div>
								</div>
								<div class="el-step__main">
									<div class="el-step__title is-wait"></div>
									<div class="el-step__description is-wait"></div>
								</div>
							</div>
							<div class="content-right ml-10" style="width: 1000px">
								<section class="right">
									<section class="active-item">
										<div class="cover">
											<img alt=""  v-bind:src="item.imgUrl"  style="width:100%;height:100%;" />
										</div>
										<div class="class-container">
											<div class="content">
												<h3 class="title ellipsis">{{item.title}}
												<span class="el-tag  " v-if="item.isclose" style="color: red"> (<spring:message code="auto_1998"/>)</span>
												</h3>
												<!---->
												<div class="info">
												{{item.start}} - {{item.end}} 
												</div>
												<div class="count">
													<span class="el-tag  " v-if="item.hasAnswer==1"> <spring:message code="auto_1729"/></span>
													<span class="el-tag  " v-if="0 == item.hasAnswer"
													style="color: #909399"> <spring:message code="unSubmit"/></span>
												</div>
												
												<!---->
												<!---->
											</div>
											<!---->
											<div class="count"></div>
											<!---->
											<!---->
										</div>

										<div class="op">
											<span>
												<div role="tooltip" id="el-popover-1626" aria-hidden="true"
													class="el-popover el-popper learning-class-popover"
													tabindex="0" style="display: none;">
													<!---->
													<i class="el-icon-star-off"></i>
												</div> <i class="el-icon-arrow-down el-popover__reference"
												aria-describedby="el-popover-1626" tabindex="0"
												style="cursor: pointer; font-size: 16px;"></i>
											</span>
										</div>

										<div class="mybtn" v-if="item.isclose &&  (item.hasAnswer==1 ?false:true)">

											<button type="button"
											class="el-button enter-btn el-button--primary el-button--medium"
											v-if="(item.isclose)" 
											v-bind:memid='item.QuestionnaireMemberid'
											v-bind:title='item.title'
												v-bind:isNotStart='item.isNotStart'
												v-bind:isEnd='item.isEnd'
											v-bind:id='item.id' style="min-width: 100px;width:auto;"><spring:message code="auto_1998"/></button>
 
										</div>
										<div class="mybtn" else-if> 

											<button type="button"
												class="el-button enter-btn el-button--primary el-button--medium is-plain"
												v-if="(!item.isclose) && (item.hasAnswer==1 ?false:true)" v-on:click='function(e){intoExam(e, item)}'
												v-bind:memid='item.QuestionnaireMemberid'
												v-bind:title='item.title'
													v-bind:isNotStart='item.isNotStart'
													v-bind:isEnd='item.isEnd'
												v-bind:id='item.id' style="min-width: 100px;width:auto;"><spring:message code="4000_41"/></button>

											<button type="button"
												class="el-button enter-btn el-button--primary el-button--medium is-plain"
												v-if="item.hasAnswer!=1?false:true" v-on:click='lookExam'
												v-bind:memid='item.QuestionnaireMemberid'
													v-bind:title='item.title'
												v-bind:answerid='item.answerid' v-bind:id='item.id'
												style="min-width: 100px;width:auto;"><spring:message code="auto_1204"/></button>
											<!---->
										</div>
									</section>
								</section>
							</div>
						</div>


						<!---->
				</section>

			</div>

		</section>

		<!-- /.row -->

		<%@ include file="../../commonResource/jsp/head.jsp"%>

		<script type="text/javascript" language="javascript">
	 
Initpagenav();
	
	</script>
		<div id="nav">
			<pagenav :data="data" :reloadcallback="reloadcallback" :id="navid"
				:total="total"> </pagenav>
		</div>

	</form>
	<script type="text/javascript">
	 var vue=null;
	 var nav=null;
	 
	 
		$(function() {
			
			  
			vue= new Vue({
				el:"#items",
				methods:{
					hasContent:function()
					{
						
						if(this.data != null && this.data.length == 0)
							{
							return true;
							}
						return false;
					},
					
					lookExam:function(e)
					{
						openQuestionnarieView({"id" : e.target.id ,"answerid":  $("#"+e.target.id).attr("answerid")});
					},
					intoExam:function(e, item){
						console.error(""+getLanguage("auto_2026")+"", item);
						if(item.isclose){
							OpenMsgDlg(""+getLanguage("auto_2027")+"");
							return;
						}
						var memid = $("#"+e.target.id).attr("memid");
						if($("#"+e.target.id).attr("isNotStart") == "1")
							{
							OpenMsgDlg(""+getLanguage("auto_725")+"");
							return;
							}
						if($("#"+e.target.id).attr("isEnd") == "1")
						{
							OpenMsgDlg(""+getLanguage("auto_726")+"");
						 return;
								}
								
						parent.AddItem("trainWeb/class/questionnaireExam.jsp?id="+e.target.id  +"&memid="+memid +"&back=myquestionnaire",
								 $("#"+e.target.id).attr("title"),false
						);
					}
					
				},
				data()
				{
					return {"data":null};
				}
			});
			
			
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
									"/mainFrame/trainWeb/queryMyQuestionnaire",
									function(data) { 
										$("#items").show();
										vue.data = data["data"];
								 
										var navdata = [];
										for(var i=1; i<= parseInt( data["total"]) ; ++i)
											{
											navdata.push(i);
											}
										
										nav.data = navdata;
										nav.total=parseInt( data["total"]);
										 
									}, {"page":pageIndex,"rows":30 });
					}
				}
			 
			});
			
			
			
			nav.reloadcallback(1);
			
			 
		});
	</script>
</body>
</html>
