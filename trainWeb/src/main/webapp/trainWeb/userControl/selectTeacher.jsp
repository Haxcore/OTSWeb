<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTeacherDlg" style="display:none;display:flex"  >
<div id="selectTeacher_filter">
	<div class="row-fluid form-group" style="display: flex;">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px;text-align: right;">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTeacherTable_filter_name" class="col-md-12 filter_cell_addTeacher" />
				</div>
			</div>

			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px;text-align: right;">
					<spring:message code="auto_1957"/>: </label>
				<div class="col-md-8">
				
					<select id="selectTeacherTable_filter_type" style="width: 100%">
						<option value="0"><spring:message code="auto_2501" /></option>
						<option value="1"><spring:message code="auto_1655" /></option>
						<option value="2"><spring:message code="auto_1965" /></option>
					</select>
				</div>
			</div>


			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px;text-align: right;">
					<spring:message code="3000_39"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTeacherTable_filter_dep" class="col-md-12 filter_cell_addTeacher" />
				</div>
			</div>
		</div>
		<div class="row-fluid form-group" style="display: flex;">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px;text-align: right;">
					<spring:message code="auto_2496"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTeacherTable_filter_ins" class="col-md-12 filter_cell_addTeacher" />
				</div>
			</div>

			<!-- <div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px;">
					<spring:message code="4000_43"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTeacherTable_filter_code" class="col-md-12 filter_cell_addTeacher" />
				</div>
			</div> -->

			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectTeacher">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectTeacher">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>

		<div class="btn-group" style="width: 100%">
			<button class="btn btn-primary btn-sm"  type='button' id="selectTeacher_add"><spring:message code="0000_title_add"/></button> 
			<button class="btn btn-primary btn-sm"  type='button' id="selectTeacher_edit"><spring:message code="0000_title_edit"/></button>
			<button class="btn btn-primary btn-sm"  type='button' id="selectTeacher_delete"><spring:message code="0000_title_del"/></button>
		</div>

		<div class="row-fluid">
		   	<table id="selectTeacherTable"></table>
    		<div id="selectTeacherTable_nav"></div>
		</div>
 </div>
 <div class="selectInfoWrap" id="selectTeacherDlg_selectInfoWrap" style="flex:1">
			<table-select-mode 
				 v-bind:bind ="bind" 
				 ref="selectTeacherDlg_selectListRef" 
				 v-bind:data="data" 
				 v-on:change-func="change" ></table-select-mode>
		</div>
</div>

<script type="text/javascript" language="javascript">

    var selectTeacherDlgCallBack = null;
	var g_OpenselecteTeacherInner = false;
var g_openSelecteTeacherInner_selectDom = null;
var g_openSelecteTeacherInner_param=null;

    function openSelecteTeacherInner(callBack,param) {
	
    	g_openSelecteTeacherInner_param = param;
        selectTeacherDlgCallBack = callBack;
        
        if (!g_OpenselecteTeacherInner) {
			g_OpenselecteTeacherInner = true;         	
        	
        	g_openSelecteTeacherInner_selectDom = new Vue({
          		el: "#selectTeacherDlg_selectInfoWrap",
          		data: {
          			data: {},
          			bind: "#selectTeacherTable",
				  },
          		methods: {
          			change: function(data){
						  this.data = Object.assign({}, data);
          			}
          		}
			  })
			
        	  
        	$("#selectTeacherTable").jqGrid({
        		url : "/mainFrame/trainWeb/selectLecturer",
        	      datatype: 'json',
        	      mtype: 'post',		 
        	      height: getContentHeight()*0.5,
        		  width: getClientWidth()/1.5,
        		  postData : {
      				"querycolumn" : JSON.stringify([ 'id',"workcode", "name",'ownerInstitution',"ownerInstitutionid","professionalType","professionalTypeId","lecturerLevel","lecturerLevelId","specility","type","remark","typeid"]),
      				"idcolumn" : "id",
      			},
      			colNames : [ 'ID', getLanguage("4000_43"),""+getLanguage("auto_1958")+"",""+getLanguage("auto_1959")+"/"+getLanguage("2001_10")+"","ownerInstitutionid",""+getLanguage('1000_professionalType'),"professionalTypeId",""+getLanguage('x_0090'),"lecturerLevelId",""+getLanguage("auto_2508")+"",""+getLanguage("auto_1957")+"",""+getLanguage("4000_44")+"","typeid"],
      			colModel : [
      					{
      						name : 'id',
      						index : "id",
      						hidden : true,
      						sortType : "int",
      						width : 0
						},{
							name: 'workcode',
							sortable: false,
						},
      					{
      						name : 'name',
							sortable: false
      					},
      					{
							name : 'ownerInstitution',
							sortable: false,
						},{
							name : "ownerInstitutionid",
							hidden: true,
						},{
							name : 'professionalType',
							sortable: false,
						},{
							name : "professionalTypeId",
							hidden: true,
						},{
							name : 'lecturerLevel',
							sortable: false,
						},{
							name : "lecturerLevelId",
							hidden: true,
						},
      					{
      						name : 'specility',
      					},
      					{
      						name : 'type',
      					},
      					{
      						name : 'remark',
							sortable: false
						},
						{
							name : 'typeid',
							hidden:true,
      					} ], 
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100,500,1000],
					sortname:"name",
					sortorder:'asc',
					 ondblClickRow: function (rowid, irow, iCol, e) {

			               {
							if(g_openSelecteTeacherInner_param["isMul"] == "0"){
								 g_openSelecteTeacherInner_selectDom.$refs.selectTeacherDlg_selectListRef.formatData(rowid, true);
								 setTimeout(() => {
									 selectTeacherOK();
								 }, 50);

							 }
						 }
			            },
			            
					pager : $("#selectTeacherTable_nav"),
					multiselect: true,
					gridComplete: function() {
						g_openSelecteTeacherInner_selectDom.$refs.selectTeacherDlg_selectListRef.gridComplete();
					},
					onSelectRow:function(rowid, status){
						if(g_openSelecteTeacherInner_param["isMul"]== "0"){
							// 取消其他行的选择
							var $grid = $("#selectTeacherTable");
							var selectedRowIds = $grid.jqGrid("getGridParam", "selarrrow");
							$.each(selectedRowIds, function(index, rowId) {
								if (rowId !== rowid) {
									$grid.jqGrid("setSelection", rowId, false);
								}
							});
						}
						g_openSelecteTeacherInner_selectDom.$refs.selectTeacherDlg_selectListRef.formatData( rowid, status);
						// console.error("this.$refs.input", selectDom.$refs.selectListRef.formatMessage(rowids, status))
					},
					onSelectAll: function(aRowids, status) {
						g_openSelecteTeacherInner_selectDom.$refs.selectTeacherDlg_selectListRef.formatData(aRowids, status);
					}
					,
					
					
					
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
						
						$("#selectTeacherDlg_selectInfoWrap").height($("#selectTeacherDlg_selectInfoWrap")[0].offsetHeight)
    					
						
						
					} 
				});
        	$("#selectTeacherTable").jqGrid('navGrid',"#selectTeacherTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selectTeacherDlg").dialog({
                autoOpen: false,
                width:getClientWidth()/1.19,
                title: ""+getLanguage("auto_2576")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                selectTeacherOK();  
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								$(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {
                }
            });
		} 

		if (g_openSelecteTeacherInner_param["isMul"] !== "0") {
              $('#selectTeacherTable').jqGrid('showCol', 'cb'); 
              $("#gview_selectTeacherTable .cbox").removeAttr("disabled"); 
              var infowidth = (getClientWidth() - 400-20);
               $('#selectTeacherTable').setGridWidth(infowidth * 0.98);
              $("#selectTeacherDlg_selectInfoWrap").show();
        }else { 
            $('#selectTeacherTable').jqGrid('hideCol', 'cb'); 
            var infowidth = (getClientWidth()/1.19 -20); 
             $('#selectTeacherTable').setGridWidth(infowidth * 0.98);
            $("#selectTeacherDlg_selectInfoWrap").hide();

		}

		g_openSelecteTeacherInner_selectDom.data=selectTeacherDlgCallBack()

		clearSelectTeacherFilter();
		
        selectTeacherDlg_select();
        $("#selectTeacherDlg").dialog("open");
        return false;
    }
	$("#query_selectTeacher").click(function(){ 
		selectTeacherDlg_select();
	})
	 
	$("#clear_selectTeacher").click(function(){ 
		clearSelectTeacherFilter();
	})

	$("#selectTeacher_add").click(function(){

		if (!hasRight("2001_OTSmgr_51")) {
			OpenMsgDlg("<spring:message code='0000_permission'/>");
			return;
		}
		OpenAddOrEditTeacherSelecte(function(){
			selectTeacherDlg_select();
		},null);
	})


	

	$("#selectTeacher_edit").click(function () {

		if (!hasRight("2001_OTSmgr_52")) {
			OpenMsgDlg("<spring:message code='0000_permission'/>");
			return;
		}

		var $jqgried = $("#selectTeacherTable");
		var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
		if (selectid?.length == 0) {

			OpenMsgDlg("<spring:message code='z_0229'/>");
			return;
		}
		
		var rowData = $jqgried.jqGrid('getRowData',selectid[0]);

		OpenAddOrEditTeacherSelecte(function () {
			selectTeacherDlg_select();
		}, rowData);
	})

	$("#selectTeacher_delete").click(function () {

		if (!hasRight("2001_OTSmgr_53")) {
			OpenMsgDlg("<spring:message code='0000_permission'/>");
			return;
		}

		var $jqgried = $("#selectTeacherTable");
		var selectid = $jqgried.jqGrid(
			'getGridParam', 'selarrrow');
		if (selectid?.length == 0) {

			OpenMsgDlg("<spring:message code='z_0229'/>");
			return;
		}

		var param = {
			"id": JSON.stringify(selectid)
		};
		PostRequest("/mainFrame/trainWeb/deleteLecturer", function (data) {
			if (data["result"] != 'success') {
				OpenMsgDlg(data["result"]);
			}
			$("#selectTeacherTable").jqGrid('setGridParam', {
				datatype: 'json',
				'page': 1
			}).trigger('reloadGrid');
		}, param);
			
	})

	
	function clearSelectTeacherFilter(){
		$("#selectTeacherDlg #selectTeacherTable_filter_type").val("0"); 	 
       $("#selectTeacherDlg .filter_cell_addTeacher").val("");
	}
        	
	function selectTeacherOK() {  //将选择的行打包json数组输出
		
		var select = g_openSelecteTeacherInner_selectDom.$refs.selectTeacherDlg_selectListRef.getValue();
    

		if(select?.length > 0) 
    	{
			if(g_openSelecteTeacherInner_param["isMul"] == "0")
				{
				selectTeacherDlgCallBack(select[0]);	
				}
			else
				{
				selectTeacherDlgCallBack(select);
			}
    		  
    	 
    		
		}	
		$("#selectTeacherDlg").dialog("close");
	}
	

	function getSelectTeacherDilterdata() {
		return filterVue.filterData;
	}



    function selectTeacherDlg_select()
    {
    	var param = {
    		 
				"name" : $("#selectTeacherTable_filter_name").val(),
				"type" : $("#selectTeacherTable_filter_type").val(),
				"dep" : $("#selectTeacherTable_filter_dep").val(),
				"ins" : $("#selectTeacherTable_filter_ins").val(),
    		};
    		// $('#selectTeacherTable').jqGrid("clearGridData");
    		$("#selectTeacherTable").jqGrid('appendPostData', param);
    		$("#selectTeacherTable").jqGrid('setGridParam', {
    			datatype : 'json'
			}).trigger('reloadGrid');
			
			
			
			
    	}
</script>
