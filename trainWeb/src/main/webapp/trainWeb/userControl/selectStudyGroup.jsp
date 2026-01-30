<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectStudyGroupControlDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="z_0573"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectStudyGroup_filter_name" class="col-md-12 filter_cell selectStudyGroup_filter_cell" />
				</div>
			</div>
		 	<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="z_0574"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectStudyGroup_filter_code" class="col-md-12 filter_cell selectStudyGroup_filter_cell" />
				</div>
			</div>
			<div  class="col-md-4 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectStudyGroup">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectStudyGroup">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectStudyGroupTable"></table>
    		<div id="selectStudyGroupTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectStudyGroupDlgCallBack = null;
	var g_OpenselecteStudyGroupInner = false;
	var g_OpenselecteStudyGroup_param = {};
	var selectedRows =[]
	var StudyGroupDlg =null

    function openSelecteStudyGroupInner(callBack,param) {
 
		selectStudyGroupDlgCallBack = callBack;
		g_OpenselecteStudyGroup_param =param;
		selectedRows =param?.IDs;
		
        if (!g_OpenselecteStudyGroupInner) {
        	g_OpenselecteStudyGroupInner = true;
        		
        	$("#selectStudyGroupTable").jqGrid({
                url : '/mainFrame/trainWeb/studyGroup/queryStudyGroup',
                datatype : 'local',
                mtype : 'post',
                height: getContentHeight()/1.5,
                width: getClientWidth()*0.67,
                postData : {
                    "querycolumn" : JSON.stringify(["id","code","name","type","startTime","endTime","createBy","createTime","state"]),
                    "idcolumn" : "id"
                },
                colNames : [ 'ID','<spring:message code="z_0574"/>',
                        ''+getLanguage('z_0573')+'',
                        '<spring:message code="4000_02"/>',
                        ''+getLanguage('0000_starttime')+'', 
                        ''+getLanguage('0000_endtime')+'',
                        ''+getLanguage('4000_04')+'',
                        ''+getLanguage('4000_05')+'',
                        ''+getLanguage('4000_06')+'',
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            hidden : true,
                            editable : true
                        },{
                            name : 'code',
                            width : 120
                        },{
                            name : 'name',
                            width : 120,
                            sortable: false
                        },{
                            name : 'type',
                            width : 100
                        },{
                            name : 'startTime',
                            width : 100
                        },{
                            name : 'endTime',
                            width : 150
                        },{
                            name : 'createBy',
                            width : 100
                        },{
                            name : 'createTime',
                            width : 150
                        },{
                            name : 'state',
                            width : 100
                        }],
                viewrecords : true,
                rowNum : 30,
                rowList : [ 30, 50, 100 ],
                pager : $("#selectStudyGroupTable_nav"),
                sortname: "createTime",
                sortorder: "desc", 
                ondblClickRow: function (rowid, irow, iCol, e) {
                    selectStudyGroupOK();  
                
                },
                multiselect: param?param.multiselect == true:false,
                gridComplete: function () {

                    if(selectedRows && selectedRows.length){
                        $.each(selectedRows, function (index, value) {
                            $('#selectStudyGroupTable').jqGrid('setSelection', value,false);
                        });
                    }
                },
                loadComplete : function() {
                    var table = this;
                    setTimeout(function() {
                        updatePagerIcons(table);
                    }, 0);
                }

            });
        	$("#selectStudyGroupTable").jqGrid('navGrid',"#selectStudyGroupTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            StudyGroupDlg = $("#selectStudyGroupControlDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()*0.7,
                title: ""+getLanguage("z_0572")+"",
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
                                selectStudyGroupOK();  
                            }
                        },{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                StudyGroupDlg.dialog("close");
                            }
                        }
                    ],
                close: function () {
                    StudyGroupDlg.dialog("close");
                }
            });
        } 
        selectStudyGroupDlg_select();
        StudyGroupDlg.dialog("open");
        return false;
    }
	$("#query_selectStudyGroup").click(function(){
		selectStudyGroupDlg_select();
	})
	$("#clear_selectStudyGroup").click(function(){
		
		$(".selectStudyGroup_filter_cell").val("");
	 
	})
    function selectStudyGroupOK() {  //将选择的行打包json数组输出
    
		if (g_OpenselecteStudyGroup_param && g_OpenselecteStudyGroup_param.multiselect  == true) {//多选
			var rows = [];
			var ids=$("#selectStudyGroupTable").jqGrid('getGridParam', 'selarrrow');
			if (ids != null && ids.length > 0) {

				for (var i = ids.length - 1; i >= 0; i--) {
 					var v = ids[i];
					var rowData = $("#selectStudyGroupTable").jqGrid('getRowData', v);
					rows.push(rowData);
				};
				selectStudyGroupDlgCallBack(rows);
				
				if(selectedRows && selectedRows.length){
					$.each(selectedRows, function (index, value) {
						$('#selectStudyGroupTable').jqGrid('setSelection', value,false);
					});
				}	
			}
		}else {//单选
			var ids=$("#selectStudyGroupTable").jqGrid('getGridParam', 'selrow');
			if (ids != null ) {
				var rowData = $("#selectStudyGroupTable").jqGrid('getRowData', ids);
				selectStudyGroupDlgCallBack(rowData);
			}
			
		}
		StudyGroupDlg.dialog("close");

    }

    function selectStudyGroupDlg_select(){
    	var param = {
            "name" : $("#selectStudyGroup_filter_name").val(),
            "code":$("#selectStudyGroup_filter_code").val()
        };
        $('#selectStudyGroupTable').jqGrid("clearGridData");
        $("#selectStudyGroupTable").jqGrid('appendPostData', param);
        $("#selectStudyGroupTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    		
    }
</script>
