<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>

<head>
	<meta charset="utf-8">
	<title>
		<spring:message code="auto_1990" />
	</title>
</head>

<body>

<link rel="stylesheet" href="../css/global.css" />
<style>
	.active-content{
		padding: 20px;
	}
	.el-progress-bar {
		padding-right: 0;
		margin-right: 0;
		display: block;
	}

	.el-progress-bar__outer {
		height: 6px;
		border-radius: 100px;
		background-color: #ebeef5;
		overflow: hidden;
		position: relative;
		vertical-align: middle;
	}

	.el-progress-bar__inner {
		position: absolute;
		left: 0;
		top: 0;
		height: 100%;
		background-color: #409eff;
		text-align: right;
		border-radius: 100px;
		line-height: 1;
		white-space: nowrap;
	}
	.el-col-3{
		height: 270px !important;
		margin-bottom: 20px !important;
	}
</style>
<form>
	<!-- /.row -->
	<%@ include file="../../commonResource/jsp/head.jsp" %>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

		
	<section class="active-content" id="items" style="display:none ">
		
		<div style="display: flex; justify-content: space-between;">
			<input-wrap>
				<template  v-slot:input-label ><spring:message code="auto_2467" />：</template>
				<template  v-slot:input-info >
					<input type="text" v-model="className" class="col-md-12 filter_cell" style="width: 300px"/>
				</template>
			</input-wrap>
			<div style="display: flex;align-items: center;">
				<button type='button' class="newBtn btn-search" @click="onSearch"><spring:message code="0000_query" /></button>
				<button type='button' class="newBtn btn-reset" @click="onClear"><spring:message code="0000_clear" /></button>
				<button type='button' class="newBtn btn-changeList" @click="changePanel"></button>
			</div>

		</div>
		<!-- 时间轴展示 -->
		<div class="content"  style="width: 1200px; margin: auto" v-show="!showCard">
			<section class="el-step-container steps" >
				<div class="el-steps groups el-steps--vertical no-index" style="margin-left: 0px;">
					<div class="item" style="min-height: 120px;" v-for="(item, i) in data" :key="i">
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
										<img alt="" v-bind:src="item.imgUrl ? item.imgUrl:'../img/default.jpg'"
											style="width:100%;height:100%;" />
									</div>
									<div class="class-container">
										<div class="content">
											<h3 class="title ellipsis">{{item.title}}</h3>
											<!---->
											<div class="info">
												<span class="myprogress">
													<spring:message code="4000_38" />{{item.process}}%
												</span> <span>
												</span>
												<!---->
												<!---->
											</div>

											<div class="count">
												<span>
													<spring:message code="4000_30" /> {{item.classnumber}}
												</span> <span>
													<spring:message code="3000_79" />
													{{item.examnumber}}
												</span>

											</div>
											<div class="count" style="padding-top:10px">


												<span>{{item.start}} {{item.split}} {{item.end}}</span>
											</div>


										</div>
									</div>
									<div class="op">
										<span>
											<div role="tooltip" id="el-popover-1626" aria-hidden="true"
												class="el-popover el-popper learning-class-popover"
												tabindex="0" style="display: none;">
												
												<i class="el-icon-star-off"></i>
											</div> <i class="el-icon-arrow-down el-popover__reference"
												aria-describedby="el-popover-1626" tabindex="0"
												style="cursor: pointer; font-size: 16px;"></i>
										</span>
									</div>
									<div class="mybtn">
										<button type="button"
											class="el-button enter-btn el-button--primary el-button--medium is-plain"
											v-on:click='intoExam' v-bind:memid='item.Memberid'
											v-bind:title='item.title' v-bind:id='item.id'>
											
											<spring:message code="auto_2471" />
										</button>
										
									</div>
								</section>
							</section>
						</div>
					</div>	
			</section>
		</div>

		<!-- 卡片展示 -->
		<div v-show="showCard" style="width:100%;margin-top: 15px;">
			<el-row :gutter="20" >
				<el-col :span="3" v-for="(_e,i) in data" :key="_e.id" >
					<div class="myStudy-card" v-on:click='intoExam(_e)' >
						<img :src="_e.imgUrl ? _e.imgUrl: '../img/default.jpg'" width="100%" height="130px" style="border-radius: 4px;" alt="">
						<div class="myStudy-title">{{_e.title}}</div>
						<div class="myStudy-lowLevel" :style="getStateStyle(_e)"><spring:message code="4000_38" />：{{_e.process}}%</div>
						<div class="myStudy-lowLevel"><spring:message code="4000_30" />：{{_e.classnumber}}</div>
						<div class="myStudy-lowLevel"><spring:message code="3000_79" />：{{_e.examnumber}}</div>
						<div class="myStudy-lowLevel"><span>{{_e.start}} {{_e.split}} {{_e.end}}</span></div>
					</div>
				</el-col>
			</el-row>
		</div>

		<div v-if="hasContent()" style="text-align:center">
			<img src="/mainFrame/commonResource/images/nocontent.jpg" />
		</div>

	</section>

	

	<script type="text/javascript" language="javascript">
		Initpagenav();
	</script>
	<div id="nav">
		<pagenav :data="data" :reloadcallback="reloadcallback" :id="navid" :total="total"> </pagenav>
	</div>
</form>



<script type="text/javascript">
	var vue = null;
	var nav = null;


	$(function () {

		vue = new Vue({
			el: "#items",
			data() {
				return { 
					"data": null,
					showCard:true,
					className:'',
				};
			},
			methods: {
				changePanel(){
					this.showCard = !this.showCard
					nav.reloadcallback(1)
				},
				onSearch(){
					nav.reloadcallback(1)
				},
				onClear(){
					this.className=''
					nav.reloadcallback(1)
				},
				hasContent: function () {
					if (this.data != null && this.data.length == 0) {
						return true;
					}
					return false;
				},

				getStateStyle: function (item) {
					return { "color": item.process == "0" ? "rgb(245, 108, 108)" : "rgb(103, 194, 58)" };
				},

				getScoreStyle: function (item) {
					return { "width": item.lastExaminateScoreaigo + "%", "background-color": item.pass == "0" ? "rgb(245, 108, 108)" : "rgb(103, 194, 58)" };
				},

				intoExam: function (e) {

					var memid = this.showCard ? e.Memberid  : $("#" + e.target.id).attr("memberId")

					var parentId =this.showCard ? e.id  : $("#" + e.target.id).attr("id")

					var title = this.showCard ? e.title  :$("#" + e.target.id).attr("title") 

					var route = [{ "url": "/mainFrame/trainWeb/TrainClass/myclass.jsp", "title": "" + getLanguage("3000_78") + "" }];

					var routeid = guidGenerator();
					sAdd(routeid, JSON.stringify(route));

					parent.AddItem("trainWeb/TrainClass/TrainClassDetail.jsp?parentId=" + parentId
						+ "&memid=" + memid
						+ "&routeid=" + routeid
						+ "&back=myClass", title , false);
				},
				timespan: function (item) {
					if (IsNull(item.start) && !IsNull(item.end)) {
						return "";
					}
					var time = "";
					if (!IsNull(item.start)) {
						time = item.start;
					}
					if (!IsNull(item.end)) {

						time += "" + getLanguage("auto_1800") + " " + item.start;

					}


					return time;
				}
			},
			
		});
		nav = new Vue({
			el: "#nav",
			data() {
				return { "data": nav, 'index': 1, 'total': 0, 'navid': '1' };
			},
			methods: {
				reloadcallback: function (pageIndex) {
					ShowLoading();
					PostRequest("/mainFrame/trainWeb/trainClass/queryMyTrainClass",
						function (data) {
							HidenLoading(); $("#items").show();
							vue.data = data.forStudy.data;
							var navdata = [];
							for (var i = 1; i <= parseInt(data.forStudy["total"]); ++i) {
								navdata.push(i);
							}
							nav.data = navdata;
							nav.total = parseInt(data.forStudy["total"]);
						}, { "page": pageIndex, "rows":vue.showCard?16: 30 ,name:vue.className});
				}
			}
		});
		nav.reloadcallback(1);
	});
</script>
</body>

</html>