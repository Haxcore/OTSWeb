<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="./css/logMessage.css">
<style>

.row_poi{
	display: flex;
	flex-direction: row;
	padding: 5px 0;
}

.td_title{
	width:100px;
}

.td_content{
	flex: 1;
}

.width_control{
	width: 100%;
}

.content-li{
	display: flex;
}
.content-title,.content-op{
	flex:1;
}

</style>
</head>
<body class="logMessage">
	<form>
        <%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div id="filterCodeWrap">
			<filter-form-gronp :config="configData" @search="search"></filter-form-gronp>
		</div>
	
		<div class="content">
			<table id="grid-code-table"></table>
			<div id="grid-code-pager"></div> 
		</div>


		<div id="editCodeDlg" style="display: none">
		
		
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;" border="1" cellspacing="10">
				<tr class="row_poi">
					<td class="td_title">
						<spring:message code="0000_root" />
					</td>
					<td class="td_content" >
						<input  type="hidden" autofocus />
						<input id="editCodeDlg_name" name="editCodeDlg_name" readonly class="editCodeDlg_cell width_control" />
						 
					</td>
				</tr>
					<tr class="row_poi">
					<td class="td_title">
						<spring:message code="z_0379" />
					</td>
					<td class="td_content" style="display: flex;flex-direction: column;">
						<span style="text-align: left;"><spring:message code="z_0451" />;<br/><spring:message code="z_0380" />;<br/><spring:message code="z_0452" /></span>
 						<input id="editCodeDlg_express" name="editCodeDlg_express" class="editCodeDlg_cell width_control required editCodeDlg_needcheck" />
					  
						<span style="text-align: left;padding: 2px 0;"><spring:message code="z_0349" /><spring:message code="z_0381" /></span>
 						<input id="editCodeDlg_express_example" name="editCodeDlg_express_example" readOnly class="editCodeDlg_cell width_control" />
						<ul style="text-align: left;padding: 2px 0;">
							<li class="content-li"><span class="content-title">%tY <spring:message code="z_0382" /></span>
								<a onclick="addTargetStr('%tY')"><i class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i>
								</a>
							</li>
							<li class="content-li"><span class="content-title">%ty <spring:message code="z_0383" /></span>
								<a onclick="addTargetStr('%ty')"> <i class="glyphicon glyphicon-arrow-up content-op"
										style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tm <spring:message code="z_0384" /></span>
								<a onclick="addTargetStr('%tm')"><i class="glyphicon glyphicon-arrow-up content-op"
										style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%td <spring:message code="z_0385" /></span>
								<a onclick="addTargetStr('%td')"><i
										class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tj <spring:message code="z_0386" /></span><a onclick="addTargetStr('%tj')"><i
										class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tH <spring:message code="z_0387" /></span><a onclick="addTargetStr('%tH')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tl <spring:message code="z_0388" /></span><a onclick="addTargetStr('%tl')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tM <spring:message code="z_0389" /></span><a onclick="addTargetStr('%tM')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tS <spring:message code="z_0390" /></span><a onclick="addTargetStr('%tS')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tF <spring:message code="z_0391" /></span><a onclick="addTargetStr('%tF')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tD <spring:message code="z_0392" /></span><a onclick="addTargetStr('%tD')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tR <spring:message code="z_0393" /></span><a onclick="addTargetStr('%tR')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%tT <spring:message code="z_0394" /></span><a onclick="addTargetStr('%tT')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>

							</li>
							<li class="content-li"><span class="content-title">%dno <spring:message code="z_0395" /></span><a onclick="addTargetStr('%dno')"><i
									class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
							<li class="content-li"><span class="content-title">%no <spring:message code="3000_11" /></span><a onclick="addTargetStr('%no')"><i
										class="glyphicon glyphicon-arrow-up content-op" style="cursor: pointer;padding:0 6px;"><spring:message code="3000_43" /></i></a>
							</li>
						
						</ul>

								
							
							
						</span>
					</td>
				</tr>
				 
				<tr class="row_poi">
					<td class="td_title">
						<spring:message code="4000_44" />
					</td>
					<td class="td_content">
						<textarea id="editCodeDlg_remark" name="editCodeDlg_remark" class="editCodeDlg_cell width_control" maxlength="300"></textarea>
						 
					</td>
				</tr>
				 
			</table>
		
		</div>
	
   
   </form>
	<script type="text/javascript">
	var selectid="";
		$(function() {


			$("#editCodeDlg_express").change(changeExpressionValue);
			
			// 添加的时候
            var filterWrapVue = new Vue({
				el:"#filterCodeWrap",
				data: function() {
					return {
						configData: [
							 {
								type: "text",
								label: getLanguage("0000_root"),
								key: "codeName",
								placeholder: getLanguage("z_0462")
							},
							{
								type: "text",
								label: getLanguage("z_0379"),
								key: "express",
								placeholder: getLanguage("z_0463")
							}
						]
					}
				},
				methods: {
					search(data) {	 
						reloadCodeJqgrid(data);
					}
				}
			})
			$("#grid-code-table").cacheGrid({
				url : '/mainFrame/CommonResource/querySystemCode',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 100,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','name', 'express', 'example' ,'remark' ]),
					"idcolumn" : "id"
				},
				colNames : [ 'ID', getLanguage('0000_root'), getLanguage('z_0379'),getLanguage('z_0349'),getLanguage('auto_1600')],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							sorttype : "int",
 						},
						{
							name : 'name',
							sortable: false,
						},
						{
							name : 'express',
						},
						{
							name : 'example',sortable:false,
							formatter:function (cellvalue, options, rowObject) {
								
								if(!IsNull(rowObject[2])){
									return getShowTargetCode(rowObject[2]);
								}else{
									return "";
								}
								
							}
						},
						{
							name : 'remark',
							sortable: false,
						},
					],
				sortname: "precode",
			    sortorder: "desc",
				toolbar : [ false, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100],			
				pager : $("#grid-code-pager"),
				multiselect : false,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			}, "code_Mgr_Cache");
			$("#grid-code-table").jqGrid('navGrid', "#grid-code-pager", { //navbar options
				edit :  hasRight("2001_CodeMgr_edit"),
				editicon : 'ace-icon fa fa-pencil blue',
				editfunc : function() {
					  
					var $jqgried = $("#grid-code-table");
					selectid = $jqgried.jqGrid('getGridParam','selrow');
					if (selectid == null || selectid.length == 0) {
						OpenMsgDlg(getLanguage("z_0229"));
						return;
					}
					$('.editCodeDlg_cell').val('');	
						
					var rowData = $jqgried.jqGrid('getRowData',
							selectid);
					$("#editCodeDlg_name").val(rowData["name"]);
					$("#editCodeDlg_express").val(rowData["express"]);
					$("#editCodeDlg_express_example").val(rowData["example"]);

 					$("#editCodeDlg_remark").val(rowData["remark"]);
																
					$("#editCodeDlg").dialog("option", "title",g_edit);
					$("#editCodeDlg").dialog("open");
				},
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			initCodeMgrDlg();
			setJqgridWidthAutoAttr("grid-code-table", "grid-code-pager");
			resizeGirdHeight("grid-code-table");
			reloadCodeJqgrid();
		});

		function changeExpressionValue(){
			var value=$("#editCodeDlg_express").val();
			value=value.trim();
			$("#editCodeDlg_express").val(value);
			var newValue=getShowTargetCode(value);
			$("#editCodeDlg_express_example").val(newValue);
		}

		function iframeCodeResizeLoad() {
			setTimeout(function(){
				resizeGirdHeight("grid-code-table");
				setJqgridWidthAutoAttr("grid-code-table", "grid-code-pager");
				$("#grid-code-table").setGridWidth(getContentWidth() - 20);
			}, 10) 
		}
	 
		function initCodeMgrDlg() {
			$("#editCodeDlg").dialog({
				autoOpen: false,
				title: "",
				modal: true,
				appendTo: "form",
				width: 800,
				maxHeight:getClientHeight() -50,
				draggable: true,
				resizeable: true,
				buttons: [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click: function () {

							if (!$(".editCodeDlg_needcheck").valid()) {
								return;
							}

							var param={
								id: selectid,
								express:$("#editCodeDlg_express").val().trim(),
 								remark:$("#editCodeDlg_remark").val(),
							};

							PostRequest('/mainFrame/CommonResource/addOrEditSystemCode',
								function (data) {

									if (data["result"] == "success") {
										reloadCodeJqgrid();
										$("#editCodeDlg").dialog("close");
									} else {
										OpenMsgDlg(data["param"]);
										return;
									}

							}, param);
							
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					}
				],
				close: function () {

				}
			});
		}

		function reloadCodeJqgrid(searchParams) {
			searchParams = searchParams || {};
			$('#grid-code-table').jqGrid("clearGridData");
			$("#grid-code-table").jqGrid('appendPostData', searchParams);
			$("#grid-code-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}


		function addTargetStr(title){
			
			var cmTitle=$("#editCodeDlg_express").val()+title;
			$("#editCodeDlg_express").val(cmTitle);
			changeExpressionValue();
		}

	</script>
</body>
</html>
