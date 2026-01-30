<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="refAnswerDlg" class="row-fluid">
	<div class="btn-group" id="operarea" style="margin-left: 10px">
		<button type='button' class="btn btn-primary btn-sm" id="refAnswerDlg_create"><spring:message code="auto_2581"/></button>
		<button type='button' class="btn btn-primary btn-sm" id="refAnswerDlg_createExam"><spring:message code="auto_2582"/></button>
		<button type='button' class="btn btn-primary btn-sm" id="refAnswerDlg_edit"><spring:message code="0000_title_edit"/></button>
		<button type='button' class="btn btn-primary btn-sm" id="refAnswerDlg_del"><spring:message code="0000_title_del"/></button>
	</div>
	<div class="row-fluid">
		<table id="refAnswerTable"></table>
		<div id="refAnswerNva"></div>
	</div>
</div>
<div id="refExamDlg" class="row-fluid">
	<input-wrap label="<spring:message code='auto_2583'/>"   >
		<template  v-slot:input-info >
			<select id="refExamDlgType">
				<option value="Exam"><spring:message code="2001_31"/></option>
			</select>
		</template>
	</input-wrap>
	<input-wrap label="<spring:message code='auto_1838'/>"  required >
		<template  v-slot:input-info >
			<input 
				style="width: 400px" 
				type="text"
				class="refExamDlg_cell required refExamDlg_needCheck" 
				placeholder="<spring:message code='0000_required'/>"
				id="refExamDlg_gk" 
				name="refExamDlg_gk" 
			/>
		</template>
	</input-wrap>
	<input-wrap label="<spring:message code='auto_2584'/>"  required >
		<template  v-slot:input-info >
			<input 
				style="width: 400px" 
				type="text" 
				placeholder="<spring:message code='0000_required'/>" 
				id="refExamDlgValue" 
				name="refExamDlgValue"
				class="refExamDlg_cell required refExamDlg_needCheck" 
			/>
			<%-- <p class="inputTips" style="margin: 0"><spring:message code="4000_judgeQuetion"/><span class="refAnswerItemDlg_answer"><spring:message code="auto_2584"/></span> <spring:message code="auto_2570"/>1, 0  <spring:message code="auto_2585"/>1<spring:message code="auto_2586"/>  0 <spring:message code="auto_2587"/></p>
			<p class="inputTips" style="margin: 0"><spring:message code="auto_2588"/><span class="refAnswerItemDlg_answer"><spring:message code="auto_2584"/></span><spring:message code="auto_2570"/>A, B,C,D<spring:message code="auto_2589"/> <spring:message code="auto_2590"/>;<spring:message code="auto_989"/></p> --%>
			<p class="inputTips" style="margin: 0"><spring:message code="z_0004"/></p>
			<p class="inputTips" style="margin: 0"><spring:message code="z_0005"/></p>
		</template>
	</input-wrap>
</div>

<div id="refAnswerItemDlg" class="row-fluid">
	<input-wrap label="<spring:message code='auto_1835'/>"  required >
		<template  v-slot:input-info >
			<input 
				style="width: 400px" 
				type="text" 
				placeholder="<spring:message code='0000_required'/>"
				class="refAnswerItemDlg_cell required refAnswerItemDlg_needCheck"
				id="refAnswerItem" 
				name="refAnswerItem" 
			/>			
			<div class="inputTips"><spring:message code="auto_2591"/>+"." + <spring:message code="auto_986"/>,<spring:message code="auto_987"/> this +"." + <spring:message code="auto_986"/></div>
		</template>
	</input-wrap>
	<input-wrap label="<spring:message code='auto_1836'/>"  required >
		<template  v-slot:input-info >
			<input 
				style="width: 400px" 
				type="text" 
				placeholder="<spring:message code='0000_required'/>"
				id="refAnswerItemValue" 
				name="refAnswerItemValue"
				class="refAnswerItemDlg_cell required refAnswerItemDlg_needCheck" 
			/>
			<p class="inputTips" style="margin: 0"><spring:message code="z_0004"/></p>
			<p class="inputTips" style="margin: 0"><spring:message code="z_0005"/></p>
		</template>
	</input-wrap>
	<input-wrap label="<spring:message code='auto_1837'/>"  required >
		<template  v-slot:input-info >
			<input 
				style="width: 400px" 
				type="text" 
				placeholder="<spring:message code='0000_required'/>"
				id="refAnswerItemMyValue"
				name="refAnswerItemMyValue"
				class="refAnswerItemDlg_cell required refAnswerItemDlg_needCheck" 
				v-model="setAnswer"
				@change="changeAnswer"
			/>

		</template>
	</input-wrap>
</div>

<script type="text/javascript" language="javascript">
	var refAnswerCallBack = null;
	var g_OpenrefAnswerInner = false;
	var g_OpenrefAnswer_param = false;
	var g_OpenrefAnswer_mode = false;
	// 添加关联题目
	var refAnswerItemDlgVue = new Vue({
		el: "#refAnswerItemDlg",
		data(){
			return {
				setAnswer:''
			}
		},
		methods:{
			changeAnswer(){
				const {questiontype,answerItem} =g_OpenrefAnswer_param
				if(questiontype === 'selectquestionexam'&&answerItem.indexOf(this.setAnswer)<0){
					OpenMsgDlg(getLanguage('x_0701'));
					return
				}else if(questiontype ==='judgequestionexam' && (this.setAnswer!==1 ||this.setAnswer!==0)){
					OpenMsgDlg(getLanguage('x_0702'));
					return
				}else if(questiontype ==='mulselectquestionexam'){
					let arr = []
					arr = this.setAnswer.split(';')
					arr.map((val)=>{
						const index=answerItem.findIndex(e => { return e === val  });
						if(index<0){
							OpenMsgDlg(getLanguage('auto_1003') + val + getLanguage('x_0703'));
							return
						}
					})
				}
			}
		},
	})
	// 添加考试属性 
	var refExamDlgVue = new Vue({
		el: "#refExamDlg",
		data(){
			return {}
		}
	})

	function openrefAnswerInner(callBack, param, model) {
		g_OpenrefAnswer_mode = model
		refAnswerCallBack = callBack;
		g_OpenrefAnswer_param = param

		if(g_OpenrefAnswer_mode == 1){
			$(".refAnswerItemDlg_answer").html(""+getLanguage("auto_997")+"");
			$("#refAnswerDlg_createExam").hide();
		}else{
			$("#refAnswerDlg_createExam").show();
			$(".refAnswerItemDlg_answer").html(""+getLanguage("auto_1837")+"");
		}
		
		if (!g_OpenrefAnswerInner) {
			$("#refAnswerDlg_create").click(function() {
				$(".refAnswerItemDlg_cell").val("");
				$("#refAnswerItemDlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
				$("#refAnswerItemDlg").dialog("open");
			});
			g_OpenrefAnswerInner = true;
			$("#refAnswerDlg_createExam").click(function(){	
				$(".refExamDlg_cell").val("");
				$("#refExamDlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
				$("#refExamDlg").dialog("open");
			});
			$("#refAnswerTable").jqGrid({
				datatype : 'json',
				mtype : 'local',
				height : 500,
				width : 900,

				colNames : [ ''+getLanguage('auto_2593')+'', ""+getLanguage("auto_2592")+"", ""+getLanguage("auto_1003")+"" ],
				colModel : [
						/*{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
							},*/
						{
							name : 'refCode',
						}, {
							name : 'refValue',
						}, {
							name : 'value',
						} ],/* colModel */
						//toolbar: [true, "top"],
						viewrecords : true,
						 
						rowList: [],
				        pgbuttons: false,
				        pginput: false,
						sortname : "name",
						sortorder : 'asc',
						pager : $("#refAnswerNva"),
						multiselect : true,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
						onSelectRow : function(id) {
							var isDumplicate = $("#refAnswerTable").jqGrid(
									"getRowData", id)["dumplicate"];
							//验证是否重复
							if (isDumplicate == "true") {
								//设置某一行不可用
								$("#refAnswerTable").jqGrid("setSelection", id,
										false);
							}
						}
					});
			$("#refAnswerTable").jqGrid('navGrid', "#refAnswerNva", {
				edit : false,
				del : false,
				add : false,
				search : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			$("#refAnswerDlg").dialog({
				autoOpen : false,
				width : getClientWidth() / 2,
				title : ""+getLanguage("auto_990")+"",
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				//show: 'fade',
				////hide: 'fade',
				buttons : [ {
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						refAnswerOK();
					}
				},/*button确定  */
				{
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],/* 按钮 */
				close : function() {

				}
			});

			$("#refAnswerDlg_edit").click(
					function() {
						var ids = $("#refAnswerTable").jqGrid('getGridParam',
								'selarrrow');
						if (ids.length > 0) {
							var rowdata = $("#refAnswerTable").jqGrid(
									'getRowData', ids[0]);

							if(rowdata["refCode"] != "Exam.Condition"){ 
									$("#refAnswerItem").val(rowdata["refCode"]);
									$("#refAnswerItemValue").val(rowdata["refValue"]);
									$("#refAnswerItemMyValue").val(rowdata["value"]);
									$("#refAnswerItemDlg").dialog("option", "title",
											""+getLanguage("0000_title_edit")+"");
									$("#refAnswerItemDlg").dialog("open");
							}else {
								 
								$("#refExamDlg_gk").val(rowdata["refValue"]);
								$("#refExamDlgValue").val(rowdata["value"]);
								$("#refExamDlg").dialog("option", "title",
										""+getLanguage("0000_title_edit")+"");
								$("#refExamDlg").dialog("open");
							}
						}

					});
			$("#refAnswerDlg_del").click(
					function() {

						var ids = $("#refAnswerTable").jqGrid('getGridParam',
								'selarrrow');

						for (var i = ids.length - 1; i >= 0; --i) {
							$("#refAnswerTable").jqGrid("delRowData", ids[i]);
						}

					});
			
			
			

			$("#refExamDlg")
					.dialog(
							{
								autoOpen : false,
								width : getClientWidth() / 2,
								title : ""+getLanguage("auto_1008")+"",
								modal : true,
								appendTo : "form",
								draggable : true,
								resizeable : true,
								dialogClass: "refExamDlgDialog",
								//show: 'fade',
								////hide: 'fade',
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {

												if (!$(
														".refExamDlg_needCheck")
														.valid()) {
													return;
												}

												if ($("#refExamDlg")
														.dialog("option",
																"title") == ""+getLanguage("0000_title_add")+"") {
													var id = guidGenerator();

													$("#refAnswerTable")
															.jqGrid(
																	"addRowData",
																	id,
																	{
																		"id" : id,
																		"refCode" : "Exam.Condition",
																		"refValue" : $(
																				"#refExamDlg_gk")
																				.val(),
																		"value" : $(
																				"#refExamDlgValue")
																				.val()

																	});
												} else {
													var ids = $(
															"#refAnswerTable")
															.jqGrid(
																	'getGridParam',
																	'selarrrow');

													$("#refAnswerTable")
															.jqGrid(
																	"setRowData",
																	ids[0],
																	{
																		"id" : ids[0],
																		"refCode" : "Exam.Condition",
																		"refValue" : $(
																				"#refExamDlg_gk")
																				.val(),
																		"value" : $(
																				"#refExamDlgValue")
																				.val()

																	});

												}
												$(this).dialog("close");

											}
										},/*button确定  */
										{
											text : "<spring:message code='0000_cancle'/>",
											"class" : "btn btn-default btn-minier",
											click : function() {
												$(this).dialog("close");
											}
										} ],/* 按钮 */
								close : function() {

								}
							});

	 
			
			
			$("#refAnswerItemDlg")
					.dialog(
							{
								autoOpen : false,
								width : getClientWidth() / 2,
								title : ""+getLanguage("auto_1008")+"",
								modal : true,
								appendTo : "form",
								draggable : true,
								resizeable : true,
								//show: 'fade',
								////hide: 'fade',
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {

												if (!$(
														".refAnswerItemDlg_needCheck")
														.valid()) {
													return;
												}

												if ($("#refAnswerItemDlg")
														.dialog("option",
																"title") == ""+getLanguage("0000_title_add")+"") {
													var id = guidGenerator();

													$("#refAnswerTable")
															.jqGrid(
																	"addRowData",
																	id,
																	{
																		"id" : id,
																		"refCode" : $(
																				"#refAnswerItem")
																				.val(),
																		"refValue" : $(
																				"#refAnswerItemValue")
																				.val(),
																		"value" : $(
																				"#refAnswerItemMyValue")
																				.val()

																	});
												} else {
													var ids = $(
															"#refAnswerTable")
															.jqGrid(
																	'getGridParam',
																	'selarrrow');

													$("#refAnswerTable")
															.jqGrid(
																	"setRowData",
																	ids[0],
																	{
																		"id" : ids[0],
																		"refCode" : $(
																				"#refAnswerItem")
																				.val(),
																		"refValue" : $(
																				"#refAnswerItemValue")
																				.val(),
																		"value" : $(
																				"#refAnswerItemMyValue")
																				.val()

																	});

												}
												$(this).dialog("close");

											}
										},/*button确定  */
										{
											text : "<spring:message code='0000_cancle'/>",
											"class" : "btn btn-default btn-minier",
											click : function() {
												$(this).dialog("close");
											}
										} ],/* 按钮 */
								close : function() {

								}
							});

		}
		$('#refAnswerTable').jqGrid("clearGridData");

		if (!IsNull(param.complexAnswer)) {

			$.each(eval(param.complexAnswer), function(i, v) {
				$('#refAnswerTable').jqGrid("addRowData", i, v);

			});
		}
		// $("#refAnswerTable").jqGrid('appendPostData',{"type":param["type"],"id":param['id']});

		//$("#refAnswerTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		$("#refAnswerDlg").dialog("open");
		return false;
	}
	$("#query_refAnswer").click(function() {
		reload_Select_ref_answer();
	})
	function refAnswerOK() { //将选择的行打包json数组输出
		var $jqgrid = $("#refAnswerTable");
		var ids = $jqgrid.jqGrid('getDataIDs');

		var select = [];
		$.each(ids, function(i, v) {
			select.push($jqgrid.jqGrid('getRowData', v));
		});

		if (select.length > 0) {
			if(!refAnswerCallBack(select)){
				return;
			}
		}else if(!refAnswerCallBack()){
			return;
		}
		$("#refAnswerDlg").dialog("close");
	}
	function reload_Select_ref_answer() {
		var param = {
			"filter" : "",
			"name" : ""

		};
		$('#refAnswerTable').jqGrid("clearGridData");
		$("#refAnswerTable").jqGrid('appendPostData', param);
		$("#refAnswerTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

	}
</script>
