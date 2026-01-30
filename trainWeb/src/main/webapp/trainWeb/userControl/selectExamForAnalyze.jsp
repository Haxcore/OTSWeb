<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
		<style>
			#selecteExamAnalyzeDlg {
				display: flex;
				overflow: hidden;
			}

			#selecteExamAnalyzeDlg .ExamAnalyze_selectInfoWrap {
				flex: 1;
				box-sizing: border-box;
				padding-left: 15px;
				overflow: hidden;
			}
		</style>
		<div id="selecteExamAnalyzeDlg" class="row-fluid">
			<div>
				<div class="row-fluid" style="margin-bottom:40px">
					<div class="col-md-3 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="auto_638" />:
						</label>
						<div class="col-md-8">
							<input type="text" id="selecteExamAnalyzeDlg_filter_code"
								class="col-md-12 filter_exam_cell" />
						</div>
					</div>
					<div class="col-md-3 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="4000_42" />:
						</label>
						<div class="col-md-8">
							<input type="text" id="selecteExamAnalyzeDlg_filter_name"
								class="col-md-12 filter_exam_cell" />
						</div>
					</div>
					<div class="col-md-3 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="auto_1991" />:
						</label>

						<div class="col-md-8 pull-left">
							<select id="selecteExamAnalyzeDlg_filter_fromtype" style="width: 100%">

								<option value="-1">
									<spring:message code="4000_08" />
								</option>
								<option value="0">
									<spring:message code="examinationtask" />
								</option>
								<option value="1">
									<spring:message code="4000_30" />
								</option>
								<option value="2">
									<spring:message code="3000_78" />
								</option>

							</select>
						</div>
					</div>
					<div class="col-md-3 ">
						<div class="btn-group pull-right">
							<button type='button' class="btn btn-sm btn-primary " id="query_ExamAnalyzeRepository">
								<spring:message code="0000_query" />
							</button>
							<button type='button' class="btn btn-sm btn-default " id="clear_ExamAnalyzeRepository">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
				<div class="row-fluid">
					<table id="selectExamAnalyzeTable"></table>
					<div id="selectExamAnalyzeTable_nav"></div>
				</div>
			</div>
			<div class="ExamAnalyze_selectInfoWrap" id="ExamAnalyze_selectInfoWrap">
				<table-select-mode v-bind:bind="bind" ref="ExamAnalyze_selectListRef" v-bind:data="data"
					v-on:change-func="change" v-bind:multiselect="multiful"></table-select-mode>
			</div>

		</div>

		<script type="text/javascript" language="javascript">

			var selectExamAnalyzeCallBack = null;
			var g_OpenselecteExamAnalyzeInner = false;
			var params = {};
			// 初始化右侧选中栏
			var ExamAnalyze_selectDom = new Vue({
				el: "#ExamAnalyze_selectInfoWrap",
				data: {
					data: {},
					bind: "#selectExamAnalyzeTable",
					multiful:true
				},
				methods: {
					change: function (data) {
						this.data = Object.assign({}, data);
					}
				}
			})
			function openSelecteExamAnalyzeInner(callBack, datas) {
				debugger
				selectExamAnalyzeCallBack = callBack;
				params = datas;
				ExamAnalyze_selectDom.multiful=params.multiful?true:false;
				if (!g_OpenselecteExamAnalyzeInner) {

					g_OpenselecteExamAnalyzeInner = true;

					$("#selectExamAnalyzeTable").jqGrid({
						url: '/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationforanalyze',
						datatype: 'local',
						mtype: 'post',
						height: getContentHeight() / 1.5,
						width: getClientWidth() / 1.5, shrinkToFit: false,
						postData: {
							"querycolumn": JSON.stringify(['id', 'code', "name",
								'version', "from", "fromName", "creator", "createtime", "profile", "paperId"]),
							"idcolumn": "id",
						},

						sortname: "createtime",
						sortorder: "desc",

						colNames: ['ID', getLanguage('auto_638'), "" + getLanguage("auto_2261") + "", '' + getLanguage('auto_2085') + '', "" + getLanguage("auto_1991") + "", "" + getLanguage("auto_1992") + "", "" + getLanguage("4000_04") + "", '' + getLanguage('4000_05') + '', "" + getLanguage("4000_44") + "",
							"" + getLanguage("4000_02") + "id"],
						colModel: [
							{
								name: 'id',

								hidden: true,

								width: 0
							}, {
								name: 'code', width: 60
							},
							{
								name: 'name',
							},
							{
								name: 'version', width: 60, hidden: true
							},

							{

								name: 'from', width: 60
							},
							{

								name: 'fromName', widh: 100
							},
							{
								name: 'creator', sortable: false, width: 100,
								hidden: true,
							},
							{
								name: 'createtime',
								hidden: true,
							},
							{
								name: 'profile', 
								width: 100,
								hidden: true,
							},

							{
								name: 'paperId',
								hidden: true, 
							}],
						//toolbar: [true, "top"],
						viewrecords: true,
						rowNum: 30,
						rowList: [30, 50, 100],
						sortname: "code",
						sortorder: 'desc',
						loadonce: true,
						pager: $("#selectExamAnalyzeTable_nav"),
						multiselect: params.multiful,
						loadComplete: function () {
							var table = this;
							setTimeout(function () {
								updatePagerIcons(table);
							}, 0);
							$("#ExamAnalyze_selectInfoWrap").height($("#ExamAnalyze_selectInfoWrap")[0].offsetHeight)
						},
						gridComplete: function () {
							ExamAnalyze_selectDom.$refs.ExamAnalyze_selectListRef.gridComplete();
						},
						onSelectRow: function (rowid, status) {
							ExamAnalyze_selectDom.$refs.ExamAnalyze_selectListRef.formatData(rowid, status);
						},
						onSelectAll: function (aRowids, status) {
							ExamAnalyze_selectDom.$refs.ExamAnalyze_selectListRef.formatData(aRowids, status);
						}
					});
					$("#selectExamAnalyzeTable").jqGrid('navGrid', "#selectExamAnalyzeTable_nav", {
						edit: false,
						del: false,
						add: false,
						search: false,
						refresh: true,
						refreshicon: 'ace-icon fa fa-refresh green'
					});
					$("#selecteExamAnalyzeDlg").dialog({
						autoOpen: false,
						width: getClientWidth() / 1.19,
						title: "" + getLanguage("z_0496") + "",
						modal: true,
						appendTo: "form",
						draggable: true,
						resizable: false,
						//show: 'fade',
						////hide: 'fade',
						buttons:
							[
								{
									text: "<spring:message code='0000_ok'/>",
									"class": "btn btn-primary btn-minier",
									click: function () {
										selectExamAnalyzeOK();
										ExamAnalyze_selectDom.data = {};
									}
								},/*button确定  */
								{
									text: "<spring:message code='0000_cancle'/>",
									"class": "btn btn-default btn-minier",
									click: function () {
										ExamAnalyze_selectDom.data = {};
										$(this).dialog("close");
									}
								}
							],/* 按钮 */
						close: function () {

						}
					});
				}
				clearFilterParamters();
				$('#selectExamAnalyzeTable').jqGrid("clearGridData");
				$("#selecteExamAnalyzeDlg").dialog("open");
				reload_SelectExamAnalyze();
				return false;
			}
			$("#query_ExamAnalyzeRepository").click(function () {
				reload_SelectExamAnalyze();
			})
			$("#clear_ExamAnalyzeRepository").click(function () {
				clearFilterParamters();
			})


			function clearFilterParamters() {

				$("#selecteExamAnalyzeDlg_filter_fromtype").val("-1");
				$(".filter_exam_cell").val("");
			}

			function selectExamAnalyzeOK() {  //将选择的行打包json数组输出
				var select = ExamAnalyze_selectDom.$refs.ExamAnalyze_selectListRef.getValue();
				if (select.length > 0) {
					selectExamAnalyzeCallBack(select);
				}
				$("#selecteExamAnalyzeDlg").dialog("close");
			}
			function reload_SelectExamAnalyze() {
				var param = {
					"fromtype": $("#selecteExamAnalyzeDlg_filter_fromtype").val(),
					"name": $("#selecteExamAnalyzeDlg_filter_name").val(),
					"code": $("#selecteExamAnalyzeDlg_filter_code").val()
				};
				$('#selectExamAnalyzeTable').jqGrid("clearGridData");
				$("#selectExamAnalyzeTable").jqGrid('appendPostData', { ...param, ...params });
				$("#selectExamAnalyzeTable").jqGrid('setGridParam', {
					datatype: 'json'
				}).trigger('reloadGrid');

			}
		</script>