<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
		<!DOCTYPE html>
		<html id="printWraps">

		<head>
			<meta charset="utf-8">
			<title>
				<spring:message code="auto_2370" />
			</title>
			<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap.css" />
			<link rel="stylesheet" href="/mainFrame/commonResource/js/print/print.min.css" />
			<link rel="stylesheet" href="/mainFrame/commonResource/js/element-ui/element-ui.css" />
			<script type="text/javascript" language="javascript"
				src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>"></script>
			<script src=" /mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>
			<script type="text/javascript" language="javascript"
				src="/mainFrame/commonResource/js/jquery.jqprint-0.3.js"></script>
			<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/vue.js"></script>
			<script type="text/javascript" language="javascript"
				src="/mainFrame/commonResource/js/element-ui/element-ui.js"></script>
			<script type="text/javascript" language="javascript"
				src="/mainFrame/commonResource/js/print/print.min.js"></script>
			<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

			<style>
				#printWrap {
					width: 100%;
				}

				#table {
					width: 1040px;
					margin: 0 auto;
				}

				.demo-table-expend {
					display: flex;
					flex-wrap: wrap;
				}

				.el-form-item.expand-item {
					margin: 0;
					width: 50%;
				}

				.expand-item .el-form-item__label,
				.expand-item .el-form-item__content {
					line-height: 20px;
					padding: 3px 0px;
				}

				.expand-item .el-form-item__label {
					width: 120px;
					color: #99a9bf
				}
			</style>
		</head>
		<body>
			<form>
				<div style="width:100%;  " id="ignoreDiv">
					<div style="float:right;margin:5px">
						<input class="btn btn-primary" type="button" id="print" value="<spring:message code='auto_2371'/>" />
						<input class="btn btn-primary" type="button" id="close" value="<spring:message code='auto_2372'/>" />
					</div>
					<div style="clear:both"></div>
				</div>
				<div id="printWrap">
					<div id="table" style="position: relative;">
						<div id="app">

						</div>
					</div>
				</div>
			</form>
			<!-- 输出统计表 -->
			<template>
				<div>
					<el-collapse v-model="item.title" v-for="(item , i) in tableData">
						<el-collapse-item>
							<div>{{item.title}}</div>
							<canvas id="q"></canvas>
						</el-collapse-item>
					</el-collapse>
				</div>
			</template>
			<script type="text/javascript">
				var langStr = getLangCode();
				if (langStr === "EN") {
					ELEMENT.locale(ELEMENT.lang.en);
				}
				var main = {
					template:$("#personalPage").html(),
					data() {
						return {
							tableData: [
								{
									title:"fuck",
								}
							],
							loading: true,
						}
					},
					created: function () {
						var _this = this;
						param["token"] = sGet("token");

						$.ajax({
							url: "/mainFrame/trainWeb/initRequestCollectionReport",
							data: {},
							type: 'POST',
							dataType: 'JSON',
							success: function (data) {
								
							},
							error: function () {
								_this.loading = false;
								_this.tableData = [];
							}
						})
					},
					methods: {
					}
				}
				//绑定到树种
				var Ctor = Vue.extend(main);
				new Ctor().$mount('#app')

				$("#print").click(function () {
					printJS({
						printable: 'printWraps',
						type: 'html',
						scanStyles: false,
						css: '/mainFrame/commonResource/js/element-ui/element-ui.css',
						headStyle: 'display: none',
						maxWidth: 3000,
						ignoreElements: ['ignoreDiv'],
					})
				});
				$("#close").click(function () {
					window.close();
				});
			</script>
		</body>
		</html>