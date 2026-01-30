<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>


<div id="selectWorkFlowDlg" style="display: none">



	<div class="container-fluid  form-horizontal " style="margin-top: 5px">

		<div class="row-fluid form-group">

			<div class="col-md-3">
				<fieldset id="fd"
					style="margin-top: 10px; height: 100%; width: 100%;">

					<legend><spring:message code="auto_2699"/></legend>
					<div style="width: 100%; height: 97%; overflow: auto">
						<div id="selectwf_CompentsationTree" style="margin-left: 10px">
						</div>
					</div>

				</fieldset>
			</div>

			<div class="col-md-9">

				<fieldset id="Iteminfo" style="margin-top: 10px;">
					<legend><spring:message code="auto_2700"/></legend>


					<div id="filter" style="display: none; width: 99%; margin: auto">


						<div id="filter_table">


							<table class="filter_table">
								<tr>
									<td class="filter_th"><spring:message code="auto_2701"/>:</td>
									<td class="filter_td"><input type="text"
										id="tablefilter_name" class="TextBoxStyle filter_cell" /></td>

									<td class="filter_th"></td>
									<td class="filter_td"></td>



									<td colspan="2" style="text-align: right">
										<div class="btn-group pull-right">

											<button  type='button' class="btn btn-primary " id="query"><spring:message code="0000_query"/></button>

											<button  type='button' class="btn btn-default " id="clear"><spring:message code="0000_clear"/></button>

										</div>
									</td>

								</tr>
							</table>
						</div>

					</div>
					<div class="btn-group" id="operarea_"></div>
					<table id="selectwf_FlowTableTable">
					</table>
					<div id="selectwf_FlowTable_nav"></div>

				</fieldset>


			</div>
		</div>
	</div>



	<script type="text/javascript">
		var g_OpenselectWorkFlowDlgInner = false;
		var g_OpenselectWorkFlowDlgInner_callback = null;
		var g_OpenselectWorkFlowDlgInner_param = null;

		function OpenselectWorkFlowDlgInnerOK() {
			if (g_OpenselectWorkFlowDlgInner_callback != null) {
				var selectid = $("#selectwf_FlowTableTable").jqGrid(
						'getGridParam', 'selrow');

				if (selectid != null) {
					var rowdata = $("#selectwf_FlowTableTable").jqGrid(
							'getRowData', selectid);

					g_OpenselectWorkFlowDlgInner_callback(rowdata);
				}
			}

			$("#selectWorkFlowDlg").dialog("close");
		}

		function OpenselectWorkFlowDlgInner(callback,param) {
			console.log('打开工作流',param?.id);
			g_OpenselectWorkFlowDlgInner_callback = callback;
			g_OpenselectWorkFlowDlgInner_param = {}
			g_OpenselectWorkFlowDlgInner_param = param

			if (!g_OpenselectWorkFlowDlgInner) {
				g_OpenselectWorkFlowDlgInner = true;
				var menuitems = {};
				menuitems["create"] = null;

				menuitems["rename"] = null;

				menuitems["remove"] = null;

				menuitems["ccp"] = null;
				menuitems["reflashtree"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("3000_47")+"",
					"icon" : "images/jstreeicon/door.png",
					"action" : function(obj) {
						reflashtree();
					}

				};

				$("#selectWorkFlowDlg").dialog({
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					title : ""+getLanguage("auto_2702")+"",
					closed : true,
					appendTo : "form",
					width : getContentWidth()*0.6,
					height : getContentHeight() - 100,
					draggable : true,
					resizeable : true,
					modal : true,
					buttons : [ {
						text : ""+getLanguage("0000_ok")+"",
						"class" : "btn btn-primary btn-minier",
						click : function() {

							OpenselectWorkFlowDlgInnerOK();

							 
						}

					}, {
						text : ""+getLanguage("0000_cancle")+"",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
							
						
							
						}

					}, ]

				});

				$("#selectwf_FlowTableTable").jqGrid({
					loadError : function() {
						parent.reload();
					},

					url : "/mainFrame/workflow/querywf",
					width : getClientWidth() - 340,
					pager : "#selectwf_FlowTable_nav",
					rownumbers : true,
					mtype : 'post',
					datatype : "local",
					shrinkToFit : false,
					postData : {
						"querycolumn" : JSON.stringify([ 'id','name', 'state', 'system','table', 'tableid'/*,'type'*/,'wfVersion','oper', 'Des' ]),
						"idcolumn" : "id",
						type:g_OpenselectWorkFlowDlgInner_param?.id
					},

					colNames : [ ''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('auto_2656')+'', ''+getLanguage('auto_2648')+'',
							''+getLanguage('auto_2657')+'', ''+getLanguage('auto_2657')+'ID',''+getLanguage('auto_2085')+'', /* ''+getLanguage('4000_07')+'',*/''+getLanguage('4000_07')+'',
							''+getLanguage('auto_1209')+'' ],
					colModel : [
							{
								name : 'id',
								index : 'id',
								sorttype : "text",
								hidden : true,
								hidedlg : true
							},
							{
								name : 'name',
								index : 'name',
								sorttype : "text",
								title : false
							},
							{
								name : 'state',
								width : 80,
								sorttype : "text",
								title : false
							},
							{
								name : 'system',
								width : 80,
								align : 'center',
								sorttype : "text",
								title : false
							},

							{
								name : 'table',
								sortable : false,
								width : 200,
								sorttype : "text"
							},
							{
								name : 'tableid',
								sorttype : "text",
								hidden : true
							},
							
								{ name: 'wfVersion', sortable: false,  width:80,sorttype: "text" },
								
								
							{
								name : 'oper',
								hidden : true,
								index : "oper",
								sortable : false,
								width : 200,
								align : 'center',
								title : false,
								sorttype : "text"/* ''+getLanguage('auto_2658')+''*/

								,
								formatter : function(cellvalue,
										options, rowObject) {
									var Fun = "onclick=endwf(this)";
									var design = "onclick=design(this)";
									var ref = "onclick=reftable(this)";

									var oper = " <button   type='button' class='btn btn-primary btn-sm' " + design + " rowid='" + options.rowId + "' >"+getLanguage("auto_2659")+"</button> ";
									//+ " <button  class='btn btn-primary btn-sm'  style='margin-left:10px' href='#' " + Fun + " rowid='" + options.rowId + "' >"+getLanguage("auto_2660")+"</button> ";

									//if (rowObject[3] == ""+getLanguage("auto_677")+""
										//	|| typeof (rowObject[3]) == 'undefined') {
										//oper += " <a  style='margin-left:10px' href='#' " + ref + " rowid='" + options.rowId + "' >"+getLanguage("auto_2657")+"</a> ";
									//}
									return oper;

								}

							}, {
								name : 'Des',
								sortable : false,
								width : 80,
								index : 'Des',
								sorttype : "text",
								hidden:true
							}

					],
					ondblClickRow : function(rowid, irow, iCol, e) {

						OpenselectWorkFlowDlgInnerOK();
					},
					sortname : "name",
					sortord : "asc",
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 80 ]

				});

				$("#selectwf_CompentsationTree").jstree({
					"json_data" : {

						"ajax" : {
							"type" : "post",
							"url" : "/mainFrame/workflow/queryWFTypeTree",
							"dataType" : "json",
							"data":{ "token":sGet("token"),type:g_OpenselectWorkFlowDlgInner_param?.id}
						}
					},
					"contextmenu" : {
						select_node : true,
						items : menuitems
					},
					"themes" : {
						"theme" : "apple"
					},
					"plugins" : [ "themes", "json_data", "ui", "contextmenu" ]
				}).bind("select_node.jstree", function() {

					selectwf_reloadtable();

				}).bind("load_node.jstree", function(e, data) {
					data.inst.open_all(-1);
				});

				$("#filter").show();

				setJqgridWidthAutoAttr("selectwf_FlowTableTable","selectwf_FlowTable_nav");

			}

			$("#selectWorkFlowDlg .filter_cell").val("");
			
			selectwf_reloadtable()
			$("#selectWorkFlowDlg").dialog("open");

			
			$(".ui-jqgrid-bdiv", "#gview_selectwf_FlowTableTable").css("height",
				getClientHeight()- $(".ui-jqgrid-bdiv","#gview_selectwf_FlowTableTable").offset().top - 150 - 40 - 50);

			$("#fd").css("height", $("#Iteminfo").css("height"));

		}
		
		$("#query").click(function(){ 
			selectwf_reloadtable();
		})
		 
		$("#clear").click(function(){  	 
	       $("#selectWorkFlowDlg .filter_cell").val("");
	    })
		
		function selectwf_reloadtable() {
			var oSelectNode = $("#selectwf_CompentsationTree").jstree("get_selected");
			 
			if(IsNull(oSelectNode.data("id")) && !g_OpenselectWorkFlowDlgInner_param?.id){
				return;
			}
			$('#selectwf_FlowTableTable').jqGrid("clearGridData");

			$("#selectwf_FlowTableTable").jqGrid('appendPostData', {
				"id" : $(oSelectNode).data("id"),
				"name" : $("#tablefilter_name").val(),
				"type":g_OpenselectWorkFlowDlgInner_param?.id
			});

			$("#selectwf_FlowTableTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

		}
	</script>
</div>
