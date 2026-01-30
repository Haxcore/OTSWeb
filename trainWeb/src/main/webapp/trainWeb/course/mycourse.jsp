<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<style>
	.el-input__icon{
		line-height: 31px !important;
	}
</style>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<link rel="stylesheet" href="../css/global.css" />
	<style>
		.active-content {
			padding: 20px;
		}

		.el-col-3 {
			height: 270px !important;
			margin-bottom: 20px !important;
		}
	</style>
</head>

<body>
	<form>

		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

		<section class="active-content" id="items" style="display:none ">
			<div style="display: flex; justify-content: space-between;">
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code="auto_2028" />：
					</template>
					<template v-slot:input-info>
						<input type="text" v-model="courseName" class="col-md-12 filter_cell" style="width: 200px" />
					</template>
				</input-wrap>
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code='4000_27'/>：
					</template>
					<template v-slot:input-info>
						<el-date-picker value-format="yyyy-MM-dd" :picker-options="pickerOptions0"  v-model="startTime" type="date" name="startTime" placeholder="<spring:message code='0000_starttime'/>" ></el-date-picker>
						<el-date-picker value-format="yyyy-MM-dd" :picker-options="pickerOptions1"  v-model="endTime" type="date" name="endTime" placeholder="<spring:message code='0000_endtime'/>" ></el-date-picker>
					</template>
				</input-wrap>
				<div style="display: flex;align-items: flex-start;">
					<button type='button' class="newBtn btn-search" @click="onSearch">
						<spring:message code="0000_query" />
					</button>
					<button type='button' class="newBtn btn-reset" @click="onClear">
						<spring:message code="0000_clear" />
					</button>
					<button type='button' class="newBtn btn-changeList" @click="changePanel"></button>
				</div>

			</div>

			<!-- 时间轴展示 -->
			<div class="content" style="width: 1200px; margin: auto"  v-show="!showCard" >
				<div class="radio">
					<spring:message code='auto_941'/>：
					<el-radio-group v-model="reverse" @change="sordChange">
					  <el-radio :label="true"><spring:message code='x_0424'/></el-radio>
					  <el-radio :label="false"><spring:message code='x_0425'/></el-radio>
					</el-radio-group>
				  </div>
				<div class="block">
					<el-timeline >
					  <el-timeline-item 
					  	v-for="(item, i) in data" 
						:timestamp="item.createtime" 
						placement="top"
						>

						<div class="content-right ml-10" style="width: 1000px">
							<section class="right">
								<section class="active-item">
									<div class="cover">
										<img alt="" v-bind:src="item.imgUrl ? item.imgUrl :'../img/default.jpg'"
											style="width:100%;height:100%;" />
									</div>
									<div class="class-container">
										<div class="content">
											<h3 class="title ellipsis">{{item.title}}</h3>
											<div class="info">
												{{item.start}} -{{item.end}} - {{item.remark}}
											</div>
										</div>
										<div class="count"></div>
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
									<div class="mybtn">
										<button type="button"
											class="el-button enter-btn el-button--primary el-button--medium is-plain"
											v-if="item.hasAnswer==1?false:true" v-on:click='intoExam'
											v-bind:memid='item.CourseMemberid'
											v-bind:title='item.title' v-bind:id='item.id'>
											<spring:message code="auto_2114" />
										</button>
										<!---->
									</div>
								</section>
							</section>
						</div>
					  </el-timeline-item>
					</el-timeline>
				</div>
			</div>

			<!-- 卡片展示 -->
			<div v-show="showCard" style="width:100%;margin-top: 15px;">
				<el-row :gutter="20">
					<el-col :span="3" v-for="(_e,i) in data" :key="_e.id">
						<div class="myStudy-card" v-on:click='intoExam(_e)'>
							<img :src="_e.imgUrl ? _e.imgUrl: '../img/default.jpg'" width="100%"
								height="130px" style="border-radius: 4px;" alt="">
							<div class="myStudy-title">{{_e.title}}</div>
							<div class="myStudy-lowLevel">{{_e.remark}}</div>
							<div class="myStudy-lowLevel"><spring:message code="z_0163"/>：{{_e.start}}</div>
							<div class="myStudy-lowLevel"><spring:message code="auto_1203"/>：{{_e.end}}</div>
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

		var langStr = getLangCode();
		if (langStr === "EN") {
			ELEMENT.locale(ELEMENT.lang.en);
		}
		vue = new Vue({
			el: "#items",
			data() {
				return { 
					"data": null,
					showCard:true,
					courseName:'',
					startTime:null,
					endTime:null,
					reverse:true,
					pickerOptions0: {        
						disabledDate: time => {
					          if (this.data.endTime != "" && this.data.endTime) {
					            let timeStr = new Date(this.data.endTime.toString().replace(/-/g, "/"));
					            return time.getTime() > timeStr;
					          } else {
					            return "";
					          }
					        }
					      },//picker0
					pickerOptions1: {
				        disabledDate: time => {

				          if (this.data.startTime != "" && this.data.startTime) {
				            let timeStr = new Date(this.data.startTime.toString().replace(/-/g, "/"));
				            return time.getTime() < timeStr;
				          } else if (this.data.startTime == "") {
				            return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
				          } else {
				            return "";
				          }
				        }
				     }//picker1
				};
			},
			methods: {
				changePanel(){
					this.showCard = !this.showCard;
					let sord =this.showCard ? 'desc' : (this.reverse ? 'desc' :'asc');
					nav.reloadcallback(1,sord)
				},
				onSearch(){
					if(this.startTime >this.endTime){
						this.$message.warning(getLanguage("auto_2032"))
						return
					}
					nav.reloadcallback(1)
				},
				onClear(){
					this.courseName='';
					this.startTime='';
					this.endTime='';
					nav.reloadcallback(1)
				},

				hasContent: function () {

					if (this.data != null && this.data.length == 0) {
						return true;
					}
					return false;
				},
				intoExam: function (e) {

					var ID = this.showCard ? e.id : e.target.id
					var title = this.showCard ? e.title :  $("#" + e.target.id).attr("title")
					var memid = this.showCard ? e.CourseMemberid :  $("#" + e.target.id).attr("memid");

					parent.AddItem("trainWeb/course/CourseDetail.jsp?id=" + ID + "&memid=" + memid + "&back=course/mycourse",
						title, false
					);
				},
				sordChange(){
					let param = this.reverse ? 'desc' :'asc'
					nav.reloadcallback(1,param)
				}

			},
			
		});


		nav = new Vue({
			el: "#nav",
			data() {
				return { "data": nav, 'index': 1, 'total': 0, 'navid': '1' };
			},
			methods: {
				reloadcallback: function (pageIndex,sord) {
					ShowLoading();
					PostRequest(
						"/mainFrame/trainWeb/Course/queryMyCourse",
						function (data) {
							HidenLoading();
							$("#items").show();
							vue.data = data.forStudy["data"];
							var navdata = [];
							for (var i = 1; i <= parseInt(data.forStudy["total"]); ++i) {
								navdata.push(i);
							}

							nav.data = navdata;
							nav.total = parseInt(data.forStudy["total"]);

						}, { "page": pageIndex, "rows": vue.showCard?16: 30 ,
							name:vue.courseName,
							startTime:vue.startTime,
							endTime:vue.endTime,
							sidx: 'createtime',
							sord: sord || 'desc'
						});
				}
			}

		});
		
		nav.reloadcallback(1);


	});
</script>
</body>

</html>