<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectCourseDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectCourseTable_filter_name" class="col-md-12 filter_cell selectCourse_filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectCourse">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectCourse">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectCourseTable"></table>
    		<div id="selectCourseTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectCourseDlgCallBack = null;
	var g_OpenselecteCourseInner = false;
	var g_OpenselecteCourse_param = {};
	var selectedRows =[]
	var CourseControlDlg = null

    function openSelecteCourseInner(callBack,param) {
 
        selectCourseDlgCallBack = callBack;
        g_OpenselecteCourse_param = param;
		selectedRows =param?.IDs;


        if (!g_OpenselecteCourseInner) {
        	g_OpenselecteCourseInner = true;
        	
        	$("#selectCourseTable").jqGrid({
        		url : '/mainFrame/trainWeb/selectCourse',
				datatype: 'json',
				mtype: 'post',		 
				height: getContentHeight()/1.5,
				width:  getClientWidth()-200,
				shrinkToFit:true,
				postData : {
					"querycolumn" : JSON.stringify([
						'id','name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf',
						'creater', 'creatertime', 'state','remark','goal',"typeid","wfid",'start','end','filePath','fileUrl',"planName","planId",'isCommon','isCommontext',
						]),
					"idcolumn" : "id",
					"state": 1,
					"checkAllState":g_OpenselecteCourse_param?.checkAllState
				},
				colNames : [ 
					'ID',
					''+getLanguage('auto_2028')+'',
					'<spring:message code="4000_02"/>',
					''+getLanguage('4000_31')+'',''+getLanguage('auto_1659')+'',''+getLanguage('auto_1659')+'',
					''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
					'<spring:message code="4000_04"/>',
					'<spring:message code="4000_05"/>',
					'<spring:message code="4000_06"/>',
					''+getLanguage('4000_44')+'',
					//''+getLanguage('auto_2084')+'',
					''+getLanguage('0000_5')+'',
					'typeid',	'wfid',
					''+getLanguage('0000_starttime')+'',
					''+getLanguage('0000_endtime')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId",
					'isCommon',
					'<spring:message code="z_0072"/>',
				],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							editable : true
						},
						{
							name : 'name',
                            width : 100,
                            sortable: false
						},
						{
							name : 'type',
							width : 140
						},
						
						{
							name : 'score',
							width : 50
						},
						{
							name : 'lecturer',
                            width : 100,
                            sortable: false
						},
						{
							name : 'lecturerids',hidden:true,
							width : 100
						},
						
						{name:'isopen',
						width:100	,hidden:true
						} 
						, 
						{name:'isopentext',
						width:60	
						},
						{
                            name:'wf',
                            width:100,
                            sortable: false
						},
						{
							name : 'creater',
                            width : 100,
                            sortable: false
						},
						{
							name : 'creatertime',
							width : 150,
							formatter: function(cellVall) {
								return cellVall.split(".")[0]
							}
						},
						{
							name : 'state',
							width : 60,
							formatter:'select',
							editoptions:{value:"0:"+getLanguage("4000_10")+";1:"+getLanguage("auto_1670")+""},
						},{
							name : 'remark',
                            width : 100,
                            sortable: false
						},{
							name : 'goal',
                            width : 100,
                            sortable: false
						},{
							name : 'typeid',
							hidden : true,
						},{
							name : 'wfid',
							hidden : true,
						},
						{
							name : 'start',
							width : 100
						},
						{
							name : 'end',
							width : 100
						},
						{
							name : 'filePath',
							width : 150,	
							hidden : true
						},
						{
							name : 'fileUrl',
							width : 150,	
							hidden : true
						},{
							name : 'planName',
							width : 150
						},{
							name : 'planId',
							width : 150,	
							hidden : true
						},
						{
							name:'isCommon',
							width:100,
							hidden:true
						}, 
						{
							name:'isCommontext',
							width:100,
						}], /* colModel */

				viewrecords : true,
				rowNum:30,
				rowList:[30,50,100],
				sortname:"creatertime",
				sortorder:'desc',
				pager : $("#selectCourseTable_nav"),
				multiselect: true, //param?param.multiselect == true:false,
				beforeSelectRow: function (rowid, irow, iCol, e) {
					
					if(g_OpenselecteCourse_param && g_OpenselecteCourse_param.multiselect == true){
						return true
					}else{
						$(this).jqGrid('resetSelection');
						return true; // 允许选择行
					}
					
				},
				ondblClickRow: function (rowid, irow, iCol, e) {
				},
				gridComplete: function () {
					if(selectedRows && selectedRows.length){
						$.each(selectedRows, function (index, value) {
							$('#selectCourseTable').jqGrid('setSelection', value,false);
						});
					}
				},
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
					updatePagerIcons(table); 
					}, 0); 
				} 
			});
        	$("#selectCourseTable").jqGrid('navGrid',"#selectCourseTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            CourseControlDlg = $("#selectCourseDlg").dialog({
                autoOpen: false,
            	width:'fit-content',
                title: ""+getLanguage("auto_1660")+"",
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
								selectCourseOK();  
								reset()
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								CourseControlDlg.dialog("close");
								reset()
                            }
                        }
                    ],/* 按钮 */
                close: function () {
					CourseControlDlg.dialog("close");
					reset()

                }
            });
		} 
		
		//设置dialog多选参数
		setJqgridSelection("selectCourseDlg","selectCourseTable",param);	
		selectCourseDlg_select();
		
        CourseControlDlg.dialog("open");
        return false;
    }
	$("#query_selectCourse").click(function(){
		selectCourseDlg_select();
	})
	$("#clear_selectCourse").click(function(){
		
		$(".selectCourse_filter_cell").val("");
	 
	})
	function reset(params) {
		$(".selectCourse_filter_cell").val("");
		selectCourseDlg_select()
	}
    function selectCourseOK() {  //将选择的行打包json数组输出		
		
		if (g_OpenselecteCourse_param && g_OpenselecteCourse_param.multiselect  == true) {//多选
			var rows = [];
			var ids=$("#selectCourseTable").jqGrid('getGridParam', 'selarrrow');
			if (ids != null && ids.length > 0) {

				for (var i = ids.length - 1; i >= 0; i--) {
 					var v = ids[i];
					var rowData = $("#selectCourseTable").jqGrid('getRowData', v);
					rows.push(rowData);
				};
				
			}
			selectCourseDlgCallBack(rows);

			if(selectedRows && selectedRows.length){
				$.each(selectedRows, function (index, value) {
					$('#selectCourseTable').jqGrid('setSelection', value,false);
				});
			}	
		}
		else {//单选
			var ids=$("#selectCourseTable").jqGrid('getGridParam', 'selrow');
			if (ids != null ) {
				var rowData = $("#selectCourseTable").jqGrid('getRowData', ids);
				selectCourseDlgCallBack(rowData);
			}
			
		}

		CourseControlDlg.dialog("close");
	}
	
    function selectCourseDlg_select(){
    	var param = {
			"name" : $("#selectCourseTable_filter_name").val(),
			"state": 1,
			"checkAllState":g_OpenselecteCourse_param?.checkAllState
		};
		param=Object.assign({},param,g_OpenselecteCourse_param);
		$('#selectCourseTable').jqGrid("clearGridData");
		$("#selectCourseTable").jqGrid('appendPostData', param);
		$("#selectCourseTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
    		
    }
</script>
