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

	.class-container {
		width: 66%;
	}

	html body .active-item .class-container .content .count>span,
	html body .active-item .exam-container .content .count>span {
		padding-right: 70px;
	}

	.active-content {
		padding: 20px;
	}

	.el-col-3 {
		height: 270px !important;
		margin-bottom: 20px !important;
	}
</style>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<section class="active-content" id="items" style="display:none">
			<div style="display: flex; justify-content: space-between;align-items: flex-start;">
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code='4000_16'/>：
					</template>
					<template v-slot:input-info>
						<input type="text" v-model="examName" class="col-md-12 filter_cell" style="width: 250px" />
					</template>
				</input-wrap>
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code='h_code'/>：
					</template>
					<template v-slot:input-info>
						<input type="text" v-model="examCode" class="col-md-12 filter_cell" style="width: 250px" />
					</template>
				</input-wrap>
				<!-- <input-wrap>
					<template v-slot:input-label>
						<spring:message code='4000_18'/>：
					</template>
					<template v-slot:input-info>
						<input type="text" v-model="common" class="col-md-12 filter_cell" style="width: 250px" />
					</template>
				</input-wrap> -->
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code='auto_1991'/>：
					</template>
					<template v-slot:input-info>

						<select  class="col-md-12 filter_cell" v-model="sourceType">
							<option value="-1"><spring:message code="4000_08" /></option>								
							<option value="0"><spring:message code="4000_30"/></option>
							<option value="1"><spring:message code="z_0009"/></option>
							<option value="2"><spring:message code="4000_00"/></option>
							<option value="5"><spring:message code="3000_78"/></option>
							<option value="6"><spring:message code="x_0158"/></option>
							<option value="3"><spring:message code="z_0572"/></option>
							<option value="4"><spring:message code="y_0072"/></option>
						</select>					
					</template>
				</input-wrap>
				<input-wrap>
					<template v-slot:input-label>
						
					</template>
					<template v-slot:input-info>
						<el-radio-group v-model="radio"  style="margin: 7px 10px;">
							<el-radio :label="1"><spring:message code='3000_79'/></el-radio>
							<el-radio :label="0"><spring:message code='4000_30'/></el-radio>
						</el-radio-group>
					</template>
				</input-wrap>
				<div style="display: flex;align-items: center;">
					<button type='button' class="newBtn btn-search" @click="onSearch">
						<spring:message code="0000_query" />
					</button>
					<button type='button' class="newBtn btn-reset" @click="onClear">
						<spring:message code="0000_clear" />
					</button>
					<!-- <button hidden type='button' class="newBtn btn-changeList" @click="changePanel"></button> -->
				</div>
			</div>
			<!-- 卡片展示 -->
			<div v-show="showCard" style="width:100%;margin-top: 15px;">
				<ul v-infinite-scroll="load" class="tabList" style="overflow:auto;overflow-x: hidden; height:calc(100vh - 125px);">
					<el-row :gutter="20" v-if="data.length>0">
						<el-col :span="3" v-for="(_e,i) in data" :key="_e.id">
							<div class="myStudy-card" v-on:click='intoExam(_e)'>
								<img :src="_e.imgUrl ? _e.imgUrl: '../img/default.jpg'" width="100%"
									height="130px" style="border-radius: 4px;" alt="">
								<div class="myStudy-title">
									{{_e.code}}:{{_e.name}}
								</div>
								<div class="myStudy-lowLevel">
									<spring:message code='4000_18'/>:{{_e.type}}
								</div>
								<div class="myStudy-lowLevel">
									<spring:message code='auto_1991'/>:{{sourceTypeText(_e)}}
								</div>
								<div class="myStudy-lowLevel">
									<spring:message code='auto_2553'/>:{{_e.sourceCode}}{{_e.sourceCode && _e.sourceName ? ':' :''}}{{_e.sourceName}}
								</div>
							</div>
						</el-col>
					</el-row>
					<div  v-else style="display: flex;justify-content: center;margin-top: 50px;">
						<div>
							<img src="/mainFrame/commonResource/images/kong.svg" alt="">
							<div style="text-align: center; font-size: 16px;"><spring:message code='x_0438'/></div>
						</div>
					</div>
				</ul> 
			</div>
			<div v-if="hasContent()" style="text-align:center">
				<img src="/mainFrame/commonResource/images/nocontent.jpg" />
			</div>
		</section>



</form>
<script type="text/javascript">
	var vue = null;

	$(function () {
		vue = new Vue({
			el: "#items",
			data() {
				return {
					data: [],
					showCard: true,
					examName: '',
					examCode:"",
					radio:1,
					common:"",
					sourceType:"-1",
					pageIndex:1,
					pageSize:24,
				};
			},
			mounted() {
				this.reloadcallback();
			},
			methods:{
				sourceTypeText(_e) {
					let cellvalue =_e.sourceType;

					if(cellvalue==="0"){
							return getLanguage("4000_30");
						}else if(cellvalue==="1"){
							return getLanguage("c_0007");
						}else if(cellvalue==="2"){
							return getLanguage("4000_00");
						}else if(cellvalue==="3"){
							return getLanguage("z_0572");
						}else if(cellvalue==="4"){
							return getLanguage("y_0072");
						}else if(cellvalue==="5"){
							return getLanguage("3000_78");											
						}else if(cellvalue==="6"){
							return getLanguage("x_0158");											
						}
						return "";
				},
				changePanel() {
					this.showCard = !this.showCard
					this.reloadcallback()
				},
				onSearch() {
					this.reloadcallback()
				},
				onClear() {
					this.examName = ''
					this.common = ''
					this.examCode = ''
					this.sourceType="-1"
					this.reloadcallback()
				},
				hasContent: function () {

					if (this.data != null && this.data.length == 0) {
						return true;
					}
					return false;
				},
				getStateStyle: function (item) {
					return { "color": item.ExaminateState != getLanguage('z_0507') && item.pass == "0" ? "rgb(245, 108, 108)" : "rgb(103, 194, 58)" };

				},

				getScoreStyle: function (item) {
					return { "width": item.lastExaminateScore || item.lastExaminateScoreaigo === 0 ? item.lastExaminateScoreaigo + "%" : "0", "background-color": item.pass == "0" ? "rgb(245, 108, 108)" : "rgb(103, 194, 58)" };

				},
				intoExam: function (e) {

					var title = e.name;

					var route = [{ "url": "/mainFrame/trainWeb/report/mistakeFeedback.jsp", "title": "mistakeFeedback" }];

					var routeid = guidGenerator();
					sAdd(routeid, JSON.stringify(route));


					parent.AddItem("trainWeb/report/mistakeFeedbackDetail.jsp?id=" +e.id
						+ "&routeid=" + routeid
						+ "&type=" + this.radio,
						title, false
					);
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

						time += " " + getLanguage("auto_1800") + "  " + item.end;
					}
					return time;
				},
				load() {
					this.pageIndex++;
					let _this = this
					PostRequest("/mainFrame/trainWeb/selTrainQuestionFeedback",
						function (res) {
							HidenLoading();
							$("#items").show();
							let oldList = JSON.parse(JSON.stringify(_this.data))
							const newArr = oldList.concat(res.data);
							_this.data = newArr;
						}, { "page": this.pageIndex, "rows": this.pageSize, 'tname': this.examName,'code': this.examCode,'common': this.common,'type':this.radio,"sourceType":this.sourceType,self:GetRequest().self });
				},
				reloadcallback: function () {
					this.pageIndex = 1;
					// 每次查询清空
					this.data = [];
					let _this = this
					
					PostRequest("/mainFrame/trainWeb/selTrainQuestionFeedback",
						function (res) {
							HidenLoading();
							$("#items").show();
							_this.data.push(...res.data);
						}, { "page": this.pageIndex, "rows": this.pageSize, 'tname': this.examName,'code': this.examCode,'common': this.common,'type':this.radio,"sourceType":this.sourceType,self:GetRequest().self });
				}
			},
			
		});

	});
</script>
</body>
</html>