<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
	<script type="text/javascript"   src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"  ></script>
		<style>
			.file {
				position: relative;
				display: inline-block;
				border-radius: 4px;
				padding: 4px 12px;
				overflow: hidden;
				text-decoration: none;
				text-indent: 0;
				line-height: 20px;
			}
			.file input {
				position: absolute;
				font-size: 100px;
				right: 0;
				top: 0;
				opacity: 0;
			}
			.file:hover {
				text-decoration: none;
			}
		</style>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
		<div id="CourseTaskOTSExamDlg" style="display: none">
			<div id="OTSExamVue" class="">
			  <input-wrap label="<spring:message code='auto_964'/>:" :required= "false">
					<template  v-slot:input-info >
					  <input type="text"  class="col-md-12 filter_cell" v-model='title'/>
				  </template>
			  </input-wrap>
				<input-wrap label="<spring:message code='x_0319'/>:" :required= "true">
					<template  v-slot:input-info >
						<el-select 
								v-model="data.pickedNodes"
								value-key="id"
								multiple 
								collapse-tags
								clearable
								placeholder="<spring:message code='auto_626'/>"> 
								<el-option
								v-for="(item ,i) in data.items" :key="item.id" :label="item.name" :value="item.id">
							</el-option> 
						</el-select>
					</template>
				</input-wrap>
			</div>
		</div>
		<script type="text/javascript" language="javascript">
			var langStr = getLangCode();
			if (langStr === "EN") {
				ELEMENT.locale(ELEMENT.lang.en);
			}
			var TaskOTSExamDlgCallBack = null;//回调函数
			var g_TaskOTSExamDlg = false;//重复初始化标识符
			var OTSExamVue;//vue实例对象

			var CourseTaskOTSExamDlg = null;

			function OpenTaskOTSExamInner(callBack, param) {

				if (g_TaskOTSExamDlg) {
					OTSExamVue.data = param;
				}
				TaskOTSExamDlgCallBack = callBack;
				if (!g_TaskOTSExamDlg) {
					debugger;
					OTSExamVue = new Vue({
						el: "#OTSExamVue",
						methods: {

						},
						data: function (e) {
							return {
								data: param,
								title:""
							}
						}
					});
					g_TaskOTSExamDlg = true;
					CourseTaskOTSExamDlg = $("#CourseTaskOTSExamDlg").dialog({

							autoOpen: false,
							width: 900,
							height: getClientHeight() - 350,
							title: "OTS Examination",
							modal: true,
							appendTo: "form",
							draggable: true,
							resizeable: true,
							buttons: [
								{
									text: "<spring:message code='0000_ok'/>",
									"class": "btn btn-primary btn-minier",
									click: function () {
										callBack(OTSExamVue.$data);
										CourseTaskOTSExamDlg.dialog("close");
									}
								},
								{
									text: "<spring:message code='0000_cancle'/>",
									"class": "btn btn-default btn-minier",
									click: function () {
										CourseTaskOTSExamDlg.dialog("close");
									}
								}
							],
							close: function () {
								OTSExamVue.data = { type: "OTSExamtask" };//watch事件会检测type,限制文件的上传类型
							}
						});
				}
				CourseTaskOTSExamDlg.dialog("open");
				return false;
			}
		</script>