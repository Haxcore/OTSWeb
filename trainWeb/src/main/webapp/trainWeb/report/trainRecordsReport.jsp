<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>
		<spring:message code="auto_1975" />
	</title>
	<style>
		html{
			overflow: hidden;
		}
		.reportDatepicker .el-input__inner {
			height: 30px !important;
		}

		.el-input__icon {
			line-height: 30px !important;
		}

		.el-date-editor .el-input {
			width: 100%;
		}

		.OTS_filter .OTS_filterItem {
			margin-bottom: 10px;
			width: 20%;
		}
	</style>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
	<link rel="stylesheet" href="/mainFrame/commonResource/css/inputFile.css">
</head>

<body>
	<form>
		<div id="summary">
			<div class="container-fluid  form-horizontal " style="margin-top: 5px; margin-bottom: 10px;">
				<div class="OTS_filter" style="display: flex;flex-wrap: wrap;">
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="auto_2461" />
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_name" v-model="userName" readonly="readonly"
									v-on:click="selectUser"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right" style="padding-left: 0">
								<spring:message code="2001_10" />
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_dep" v-model="depName" readonly="readonly"
									v-on:click="selectDep"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>

					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="auto_1695" />
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_vname" v-model="visitorName" readonly="readonly"
									v-on:click="selectVisitor"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="1000_2" />
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_company" v-model="companyName" readonly="readonly"
									v-on:click="selectCompany"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code='0000_starttime'/>
							</label>
							<div class="col-md-9 reportDatepicker">
								<el-date-picker v-model="startTime" type="date" name="endTime"
									placeholder="<spring:message code='0000_starttime'/>"
									:picker-options="pickerOptions0" style="width: 100%;"></el-date-picker>
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code='0000_endtime'/>
							</label>
							<div class="col-md-9 reportDatepicker">
								<el-date-picker v-model="endTime" type="date" name="endTime"
									placeholder="<spring:message code='0000_endtime'/>"
									:picker-options="pickerOptions1" style="width: 100%;"></el-date-picker>
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="4000_28" />
							</label>
							<div class="col-md-9">
								<div>
									<select v-model="state" class="col-md-12">
										<option value="-1">
											<spring:message code="auto_1263" />
										</option>
										<option value="0">
											<spring:message code="1000_incumbency" />
										</option>
										<option value="1">
											<spring:message code="1000_dimission" />
										</option>
									</select>
								</div>
							</div>
						</div>
					</div>
					<div class="OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code='4000_18'/>
							</label>
							<div class="col-md-9">
								<input type="text" v-model="ctype.name" readonly="readonly"
									v-on:click="selectCommtype"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div style="flex:1;margin-top: 5px; float: right;">
						<div class="btn-group pull-right">
							<button class="newBtn btn-search " type='button' v-on:click="query">
								<spring:message code="0000_query" />
							</button>
							<button class="newBtn btn-import" type='button' v-on:click="importRecord">
								<spring:message code='auto_1525'/>
							</button>
							<button class="newBtn btn-reset " type='button' v-on:click="clear">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<div id="trainRecordsDetail" style="display: none">
				<button class="iconBtn btn-changeList" v-on:click="changeDetail"><span class='toolTip-top'><spring:message code='x_0566'/></span></button>
				<table id="gridDetail-table"></table>
				<div id="gridDetail-pager"></div>
			</div>
		</div>
	</form>

	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		
		<script type="text/javascript">
			var trainRecordsApp={};
			$(function () {
				var langStr = getLangCode();
				if (langStr === "EN") {
					ELEMENT.locale(ELEMENT.lang.en);
				}
				// 表格的一些配置项
				var postUrl = "/mainFrame/trainWeb/trainRecordsReport";
				var postData = {
					"querycolumn": JSON.stringify(['id', 'name', "detail",  'ontime', 'offtime',"totalScore", 'summaryScore', "summaryUseTime", "operation"]),
					"idcolumn": "id"
				};
				var postDetailUrl = "/mainFrame/trainWeb/trainRecordsDetail";
				var postDetailData = {
					"querycolumn": JSON.stringify(['id', 'cName', "cType", 'cTime', 'cScore', 'cTeacher']),
					"idcolumn": "id"
				};

				app = new Vue({
					el: "#summary",
					data: function () {
						return {
							rows: 0,
							order: "",
							sortname: "",
							userName: "",
							name: "",
							user: [],
							pickerOptions0: {},
							depName: "",
							deps: [],
							visitorName: "",
							visitor: [],
							companyName: "",
							company: [],
							startTime:[new Date().getFullYear(),(new Date().getMonth()+1),'01'].join("-"),
							endTime: "",
							state: "-1",
							currentid:"",
							isManual:false,
							ctype:{
								id:'',
								name:''
							},
							pickerOptions0: {
								disabledDate: time => {

									if (this.endTime != "" && this.endTime) {
										let timeStr = new Date(this.endTime.toString().replace(/-/g, "/"));
										return time.getTime() > timeStr;
									} else {
										return "";
									}
								}
							},//picker0
							pickerOptions1: {
								disabledDate: time => {

									if (this.startTime != "" && this.startTime) {
										let timeStr = new Date(this.startTime.toString().replace(/-/g, "/"));
										return time.getTime() < timeStr;
									} else if (this.startTime == "") {
										return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
									} else {
										return "";
									}
								}
							}//picker1
						}
					},
					methods: {
						selectUser: function (e) {
							var _this = this;
							const IDS = _this.user.map(el=>{return el.id})
							const NAMES = _this.user.map(el=>{return el.name})
							OpenselecteEmployee(function (data) {
								_this.user = data;
								var names = "";
								for (var i = 0; i < data.length; i++) {
									names += ";" + data[i]["name"];
								}
								_this.userName = names;

							}, null, true, IDS, NAMES, [], "_Train_SummaryStatistic_REPORT_MGR");/* 打开人员选择窗口 */
						},
						selectDep: function (e) {
							var _this = this;
							OpenSelecteMulDep(function (data) {
								_this.deps = data;
								_this.depName = "";
								for (var i = 0; i < data.length; i++) {
									_this.deps = data;
									_this.depName += data[i]["value"] + ";";

								}
							});
						},
						selectVisitor: function (e) {
							var _this = this;
							OpenselecteVisitor(function (data) {
								_this.visitor = data;
								var names = "";
								for (var i = 0; i < data.length; i++) {
									names += ";" + data[i]["name"];
								}
								_this.visitorName = names;

							});/* 打开人员选择窗口 */
						},
						selectCompany: function (e) {
							var _this = this;
							OpenSelecteMulVisitorCompany(function (data) {
								_this.company = data;
								_this.companyName = "";
								for (var i = 0; i < data.length; i++) {
									_this.companyName += data[i]["value"] + ";";

								}
							});
						},
						selectCommtype: function (e) {//课程选择
							var _this = this;
							window.top.OpenselectCommonTree(function (data) {
								_this.ctype=data;
							}, {
								"url": "/mainFrame/trainWeb/queryTypeTree",
								"rootid": 2
							});
						},
						query: function (e) {
							this.reload();
						},
						clear: function (e) {
							// this.startTime = "";
							// this.endTime = "";
							// this.userName = "";
							// this.user = [];
							// this.deps = [];
							// this.depName = [];
							// this.visitorName = "";
							// this.visitor = [];
							// this.company = [];
							// this.companyName = [];
							Object.assign(this.$data,this.$options.data());
							this.startTime = "";
						},
						exportData: function (e) {
							var _this = this;
							if (!(this.user && this.user.length > 0) && !(this.deps && this.deps.length > 0) && !(this.visitor && this.visitor.length > 0) && !(this.company && this.company.length > 0)) {
								OpenMsgDlg("" + getLanguage("auto_2404") + " ");
								return;
							}
							window.top.OpenExportDlg(function (param) {

								var filter = _this.getFilterParam();
								filter["sord"] = _this.order;
								filter["sidx"] = _this.sortname;
								//filter["type"] = param["type"];
								if (param["type"] != "all") {
									filter["end"] = param["end"];
									filter["start"] = param["start"];
									filter["rows"] = parseInt(_this.rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1);    
								}
								turnpage('/mainFrame/trainWeb/exportTrainSummaryStatisticForm', filter);
							});
						},
						print: function () {
							var _this = this;
							console.error("" + getLanguage("auto_2405") + "")
							// 避免清空数据之后打印出错
							if (!(this.user && this.user.length > 0) && !(this.deps && this.deps.length > 0) && !(this.visitor && this.visitor.length > 0) && !(this.company && this.company.length > 0)) {
								OpenMsgDlg("" + getLanguage("auto_2404") + " ");
								return;
							}
							// window.open(  "/mainFrame/trainWeb/print.jsp");
							window.top.OpenExportDlg(function (param) {
								var filter = _this.getFilterParam();
								filter["sord"] = _this.order;
								filter["sidx"] = _this.sortname;
								// 选择打印全部
								if (param.type !== "all") {
									// 选择打印部分
									filter["start"] = param["start"];
									filter["end"] = param["end"];
									filter["rows"] = parseInt(_this.rows);
								}
								var colNames = ['id', '' + getLanguage('4000_42') + '', '' + getLanguage('auto_2406') + '', '' + getLanguage('auto_2407') + '', '' + getLanguage('auto_2409') + ''];
								var colModel = [
									{
										name: 'id',
										hidden: true,
										width: 100
									},
									{
										name: 'name'
									}, {
										name: 'totalScore'
									}, {
										name: 'summaryScore'
									}, {
										name: 'summaryUseTime',
										formatter: function (cellvalue, options, rowObject) {
											return formatSeconds(cellvalue);
										},
									}
								];

								// 表格的配置项也需要传递过去
								var gridConfig = {
									colNames: colNames,
									colModel: colModel,
									postData: postData
								}

								var time = new Date().getTime();
								// 因为数据量过大，所以使用localstorage传值
								openPrintPage({
									"url": postUrl,
									"filter": filter,
									"gridConfig": gridConfig
								}, time)
								window.open("/mainFrame/trainWeb/print.jsp?v=" + time);
							});
						},
						getFilterParam: function () {
							var _this = this;
							return {
								"name": _this.name,
								"user": JSON.stringify(_this.user),
								"deps": JSON.stringify(_this.deps),
								"visitor": JSON.stringify(_this.visitor),
								"company": JSON.stringify(_this.company),
								"startTime": _this.startTime ? formatTime(new Date(_this.startTime)) : "",
								"endTime": _this.endTime ? formatTime(_this.endTime) : "",
								"state": _this.state,
								"ctype":_this.ctype.id,
								"loadOnce": true,
								"authcode": "_Train_TrainRecords_REPORT_MGR"
							};
						},
						reload: function () {

							var _this = this;
							var param = _this.getFilterParam();
							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', param);
							$("#grid-table").jqGrid('setGridParam', {
								datatype: 'json'
							}).trigger('reloadGrid');
						},
						openTrainDetail: function (id) {
							//打开详情页面
							this.currentid=id;
							$("#trainRecordsDetail").dialog("open");
							this.detailReload(id,false);
						},
						detailDlgInit: function () {
							$("#trainRecordsDetail").dialog({
								autoOpen: false,
								title: getLanguage('x_0567'),
								width: getClientWidth() / 2,
								modal: true,
								appendTo: "form",
								buttons: [
									{
										text: '<spring:message code="0000_cancle" />',
										"class": "btn btn-default btn-minier",
										click: function () {
											$(this).dialog("close");
										}
									}
								],
								close: function () {

								}
							});
						},
						detailReload: function (id,isManual) {

							$('#gridDetail-table').jqGrid("clearGridData");
							$("#gridDetail-table").jqGrid('appendPostData', {id:id,ctype:this.ctype.id,isManual:isManual});
							$("#gridDetail-table").jqGrid('setGridParam', {
								datatype: 'json'
							}).trigger('reloadGrid');
						},
						changeDetail:function(){
							this.isManual=!this.isManual;
							this.detailReload(this.currentid,this.isManual);
						},
						detailTableInit: function () {
							
							$("#gridDetail-table").jqGrid({
								url: postDetailUrl,
								datatype: 'local',
								mtype: 'post',
								width:getClientWidth()/2-50,
								height:window.top.getClientHeight()*0.4,
								postData: postDetailData,
								colNames: ['id', getLanguage('auto_2028'), getLanguage('auto_2358'), getLanguage('x_0523'), getLanguage('x_0568'), getLanguage('auto_1659')],
								colModel: [{
									name: 'id',
									hidden: true,
								},
								{
									name: 'cName',
									sortable : false
								}, {
									name: 'cType',
									sortable : false,
									name: 'operation',
									formatter: function (cellvalue, options, rowObject) {

										if(cellvalue===0){
											return getLanguage('auto_1375') + "/" + getLanguage('auto_1680');
										}else if(cellvalue===2){
											return getLanguage('auto_1680');
										}
										return getLanguage('auto_1375');
									},
								}, {
									name: 'cTime',
									sortable : false
								}, {
									name: 'cScore',
									sortable : false
								}, {
									name: 'cTeacher',
									sortable : false
								}],
								toolbar: [false, "top"],
								viewrecords: true,
								rowNum: 30,
								rowList: [30, 50, 100],
								sortname: "cName",
								sortorder: "desc",
								pager: $("#gridDetail-pager"),
								multiselect: false,
								loadComplete: function () {
									var table = this;
									setTimeout(function () {
										updatePagerIcons(table);
									}, 0);
								},
								gridComplete: function () {

								}
							});
							$("#gridDetail-table").jqGrid('navGrid', "#gridDetail-pager", { //navbar options
								edit: false,
								add: false,
								search: false,
								del: false,
								refresh: true,
								refreshicon: 'ace-icon fa fa-refresh green'
							});
							setJqgridWidthAutoAttr("gridDetail-table", "gridDetail-pager");
						},
						exportDetails: function (id) {
							var _this = this;
							turnpage('/mainFrame/trainWeb/exportTrainRecordsDetail', {id:id,ctype:_this.ctype.id});
						},
						exportManualDetails:function(id){
							formatAjaxToPromise({
								url: '/mainFrame/trainWeb/checkManualExist',
								data: {id:id,token:sGet("token")},
								processData: true
							}).then((data)=>{
								if(data.result&&data.result==="success"){
									turnpage('/mainFrame/trainWeb/exportTrainRecordsDetail', {id:id,isManual:true});
								}else{
									OpenMsgDlg(getLanguage('x_0569'));
								}
							})
							
						},
						importRecord: function () {
							if(!window.FileReader){
								alert(getLanguage('x_0570'));
								return;
							}
							//下载模板
							window.top.openImportModuleDlg(function (file, moduleCallBack) {

								var formData = new FormData();
								var fr=new FileReader();
								if(file){
									if(file.name.match(/.[^.]+$/)[0]!='.json'){
										
										OpenMsgDlg(getLanguage('x_0571'));
										moduleCallBack();
										return;
									}
								}
								//异步传递
								fr.onloadend=function () {
									//校验
									formData.append("inner", this.result);
									formData.append("token", sGet("token"));
									PostRequestPlugin({
										src: "/mainFrame/trainWeb/importTrainRecordsDetails",
										processData: false,
										contentType: false,
										needshowloading: true,
										data: formData,
										callback: function (data = {}) {
											if (data["result"] == 'Failed') {
												OpenBigMsgDlg(data["param"]);
											} else if (data["result"] == 'success') {
												OpenMsgDlg(getLanguage("auto_1474"));
												app.reload();
											}
											if (moduleCallBack) {
												moduleCallBack();
											}
										}
									})
								};
								fr.readAsText(file);
							}, {
								"downloadModuleDesc": getLanguage('x_0572'),
								"downloadModuleLink": "/mainFrame/trainWeb/downloadTrainReocrdModule?recordHisotry",
								"chooseFileModuleDesc": getLanguage('x_0573'),
							})
						}
					}
				});
				$("#grid-table").cacheGrid({
					url: postUrl,
					datatype: 'local',
					mtype: 'post',
					height: 240,
					width: getContentWidth() - 30,
					postData: postData,
					colNames: ['id', '' + getLanguage('4000_42') + '', getLanguage('x_0526'), getLanguage('x_0574'), getLanguage('x_0575'), '' + getLanguage('auto_2406') + '', '' + getLanguage('auto_2407') + '', getLanguage('auto_2409'), getLanguage('4000_07')],
					colModel: [{
						name: 'id',
						hidden: true,
						width: 100
					},
					{
						name: 'name',
						sortable : true
					}, {
						name: 'detail',
						sortable : true
					}, {
						name: 'ontime',
						formatter: function (cellvalue, options, rowObject) {
							return formatSeconds(cellvalue);
						},
						sortable : true
					}, {
						name: 'offtime',
						formatter: function (cellvalue, options, rowObject) {
							return formatSeconds(cellvalue);
						},
						sortable : true
					}, {
						name: 'totalScore',
						sorttype: "float",
						sortable : true
					}, {
						name: 'summaryScore',
						sorttype: "float",
						sortable : true
					}, {
						name: 'summaryUseTime',
						formatter: function (cellvalue, options, rowObject) {
							return formatSeconds(cellvalue);
						},
						sortable : true
					}, {
						name: 'operation',
						classes: "toolTipCell",
						formatter: function (cellvalue, options, rowObject) {

							//打开详细报告
							var detailFunc = "onclick=openDetail(this)";
							var exportFunc = "onclick=exportDetail(this)";
							var exportManualDetail = "onclick=exportManualDetail(this)";
							return '<div class="btn-group" >'
								+ "<button  type='button'  class='iconBtn btn-examPreview'  " + detailFunc + " reportId= '" + options.rowId +  "' ><span class='toolTip-top'>"+ getLanguage('x_0576') + " "  +"</span></button>"
								+ "<button  type='button'  class='iconBtn btn-publish'  " + exportFunc + " reportId= '" + options.rowId +  "' ><span class='toolTip-top'>"+ getLanguage('x_0577') + " "  +"</span></button>"
								+ "<button  type='button'  class='iconBtn btn-manage'  " + exportManualDetail + " reportId= '" + options.rowId +  "' ><span class='toolTip-top'>"+ getLanguage('x_0578') + " "  +"</span></button>"
								+ "</div>";
						},
						width: 200,
						sortable : false
					}],
					toolbar: [false, "top"],
					viewrecords: true,
					rowNum: 30,
					rowList: [30, 50, 100],
					sortname: "name",
					sortorder: "desc",
					pager: $("#grid-pager"),
					multiselect: false,
					loadComplete: function () {
						var table = this;
						setTimeout(function () {
							updatePagerIcons(table);
						}, 0);
					},
					gridComplete: function () {
						//合并单元格
						app.rows = this.p.rowNum;
						app.sortname = this.p.sortname;
						app.order = this.p.sortorder;
					}
				}, "report_train_records_cache");
				$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
					edit: false,
					add: false,
					search: false,
					del: false,
					refresh: true,
					refreshicon: 'ace-icon fa fa-refresh green'
				});

				setJqgridWidthAutoAttr("grid-table", "grid-pager");
				resizeGirdHeight("grid-table");
				app.detailDlgInit();
				app.detailTableInit();
				app.reload();
			});
			function openDetail(target){
				app.openTrainDetail($(target).attr("reportId"));
			}
			function exportDetail(target){
				app.exportDetails($(target).attr("reportId"));
			}
			function exportManualDetail(target){
				app.exportManualDetails($(target).attr("reportId"));
			}
		</script>
</body>

</html>