<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<link rel="stylesheet" href="./css/global.css" />
	<style>
		.active-content {
			padding: 20px;
		}
		.el-input__icon{
			line-height: 31px !important;
		}
		.el-col-3 {
			height: 270px !important;
			margin-bottom: 20px !important;
		}
		.card{
			margin: 0 6px 30px 6px;
			height: 270px;
			border: 1px solid #ecedf2d6;
			border-radius: 8px;
			background: #fff;
			box-shadow: 0 3px 6px 0 rgba(0,0,0,0.12);
			cursor: pointer;
			padding-bottom: 10px;
			transition: all 0.15s;
		}
		.card:hover{
			transform: scale(0.97);
			box-shadow: 0 3px 6px 0 rgba(0,0,0,0.12);
		}
		.card_img{
			border-top-left-radius: 8px;
			border-top-right-radius: 8px;
		}
		.card_name{
			width: 100%;
			font-size: 15px;
			padding: 0 15px;
			color: #000;
			font-weight: 600;
		}
		.card_type{
			padding: 0 15px;
			line-height: 24px;
			font-size: 13px;
			color: #525252;
		}
		.card_time{
			color: #a19e9e;
			padding: 0 15px;
			line-height: 24px;
			font-size: 13px;
		}
		.col-item{
            width: calc(100% / 7) !important; /* 每个元素占据父元素的 1/7 宽度 */
		}
		.studyprocess{
			display: flex;
			align-items: center;
		}
		.el-progress{
			display: flex;
			align-items: center;
		}
	</style>
</head>

<body>
	<form>

		<%@ include file="../commonResource/jsp/head.jsp" %>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

		<section class="active-content" id="items" style="display:none ">
			<div style="display: flex; justify-content: space-between;">
				<div>
					<el-form :model="form" ref="form" inline style="padding-left: 20px;">
						<el-form-item label="<spring:message code='z_0573' />：">
							<el-input v-model="form.name"></el-input>
						  </el-form-item>
						  <el-form-item label="<spring:message code='y_0016'/>：">
							<el-select v-model="form.completeState" placeholder="<spring:message code='auto_626'/>" style="min-width:0">
								<el-option label="<spring:message code='x_0004'/>" value="-1"></el-option>
								<el-option label="<spring:message code='4000_38'/>" value="1"></el-option>
								<el-option label="<spring:message code='4000_39'/>" value="0"></el-option>
							</el-select>
						  </el-form-item>
						  <el-form-item label="<spring:message code='4000_27'/>：" style="display: inline-flex;align-items: center;">
							<el-date-picker value-format="yyyy-MM-dd" :picker-options="pickerOptions0"  v-model="form.startTime" type="date" name="startTime" placeholder="<spring:message code='0000_starttime'/>" ></el-date-picker>
							<span><spring:message code='auto_1800'/></span>
							<el-date-picker value-format="yyyy-MM-dd" :picker-options="pickerOptions1"  v-model="form.endTime" type="date" name="endTime" placeholder="<spring:message code='0000_endtime'/>" ></el-date-picker>
						  </el-form-item>
						  
					</el-form>
				</div>
				<div style="display: flex;align-items: center;">
					<el-button type="primary" size="mini" @click="onSearch"><spring:message code="0000_query" /></el-button>
                    <el-button size="mini"  @click="onClear"><spring:message code="0000_clear" /></el-button>
					
					<button type='button' class="newBtn btn-changeList" @click="changePanel"></button>
				</div>

			</div>

			<!-- 时间轴展示 -->
			<div class="content" style="width: 1200px; margin: auto"  v-show="!showCard" >
				<div class="radio">
					<spring:message code='x_0499'/>：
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
											<h3 class="title ellipsis">{{item.name}}</h3>
											<div class="info">
												{{item.startTime}} -{{item.endTime}} - {{item.intruction}}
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
											v-on:click='intoExam'
											v-bind:memid='item.memberid'
											v-bind:name='item.name' v-bind:id='item.id'>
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
					<el-col :span="7" class="col-item"  v-for="(_e,i) in data" :key="_e.id">
						<div class="card" v-on:click='intoExam(_e)'>
							<img :src="_e.imgUrl ? _e.imgUrl : '../img/default.jpg'" width="100%" height="115px" class="card_img" alt="">
							<h2 class="card_name">{{_e.name}}</h2>
							<div class="card_type lineone studyprocess"><spring:message code='x_0500'/>：
                                <el-progress :percentage="Number(_e.studyProcess)" :stroke-width="strokeWidth" :status="progressStatus(_e.studyProcess)" style="width: 60%;"></el-progress>
                            </div>
                            <div class="card_type lineone studyprocess"><spring:message code='x_0501'/>：
                                <el-progress :percentage="Number(_e.completeProcess)" :stroke-width="strokeWidth" :status="progressStatus(_e.completeProcess)" style="width: 60%;"></el-progress>
                            </div>
							<div class="card_time" style="margin-top: 2px;"><spring:message code="auto_1615"/>：{{_e.startTime}}</div>
							<div class="card_time"><spring:message code="auto_1203"/>：{{_e.endTime}}</div>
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

		<div id="nav" style="margin-top: -15px;">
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
					form:{
						name:'',
						startTime:null,
						endTime:null,
						completeState:'-1'
					},
					strokeWidth:6,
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
				progressStatus(num){
                    if(num ==100){
                        return 'success'
                    }else{
                        return ''
                    }

                },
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
					this.form={
						name:'',
						startTime:'',
						endTime:'',
						completeState:'-1'
					}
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
					var name = this.showCard ? e.name :  $("#" + e.target.id).attr("title")
					var memid = this.showCard ? e.memberid :  $("#" + e.target.id).attr("memid");

					parent.AddItem("trainWeb/studyProject/myStudyProjectDetail.jsp?id=" + ID + "&memid=" + memid + "&back=/myStudyProjectPage",
						name, false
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
						"/mainFrame/trainWeb/studyGroup/queryMySGroup",
						function (data) {
							HidenLoading();
							$("#items").show();
							vue.data = data["data"];
							var navdata = [];
							for (var i = 1; i <= parseInt(data["total"]); ++i) {
								navdata.push(i);
							}

							nav.data = navdata;
							nav.total = parseInt(data["total"]);

						}, { "page": pageIndex, "rows": vue.showCard?16: 30 ,
							name:vue.form.name,
							startTime:vue.form.startTime,
							endTime:vue.form.endTime,
							completeState :vue.form.completeState,
							sidx: 'createtime',
							sord: sord || 'desc',
                            type: "forStudyGroup"
						});
				}
			}

		});
		
		nav.reloadcallback(1);


	});
</script>
</body>

</html>