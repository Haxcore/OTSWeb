<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTeacherDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTeacherTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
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
		<div class="row-fluid">
		   	<table id="selectTeacherTable"></table>
    		<div id="selectTeacherTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectTeacherDlgCallBack = null;
	var g_OpenselecteTeacherInner = false;

    function openSelecteTeacherInner(callBack) {
 
        selectTeacherDlgCallBack = callBack;
        
        if (!g_OpenselecteTeacherInner) {
        	g_OpenselecteTeacherInner = true;
        	
        	
        	$("#selectTeacherTable").jqGrid({
        		url : "/mainFrame/trainWeb/selectLecturer",
        	      datatype: 'json',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2.05,
        		  postData : {
      				"querycolumn" : JSON.stringify([ 'id', "name",'ownerInstitution',
      						"specility","type","remark"]),
      				"idcolumn" : "id",
      			},
      			colNames : [ 'ID', ""+getLanguage("auto_1958")+"",""+getLanguage("auto_1959")+"/"+getLanguage("2001_10")+"",""+getLanguage("auto_2508")+"",""+getLanguage("auto_1957")+"",""+getLanguage("4000_44")+"" ],
      			colModel : [
      					{
      						name : 'id',
      						index : "id",
      						hidden : true,
      						sortType : "int",
      						width : 0
      					},
      					{
      						name : 'name',
							sortable: false
      					},
      					{
      						name : 'ownerInstitution',
      					},
      					{
      						name : 'specilly',
      					},
      					{
      						name : 'type',
      					},
      					{
      						name : 'remark',
							sortable: false
      					} ], /* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100,500],
					sortname:"name",
					sortorder:'asc',
					 ondblClickRow: function (rowid, irow, iCol, e) {

			               {
			            	   /* selectTeacherOK(); */
			                }
			            },
			            
					pager : $("#selectTeacherTable_nav"),
					multiselect: true,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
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
            	width:getClientWidth()/2,
                title: ""+getLanguage("auto_2576")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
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
        $("#selectTeacherDlg .filter_cell").val("");
        selectTeacherDlg_select();
        $("#selectTeacherDlg").dialog("open");
        return false;
    }
	$("#query_selectTeacher").click(function(){
		selectTeacherDlg_select();
	})
	$("#clear_selectTeacher").click(function(){
		$("#selectTeacherDlg .filter_cell").val("");
	})
    function selectTeacherOK() {  //将选择的行打包json数组输出
    var $jqgrid = $("#selectTeacherTable");
	var ids = $jqgrid.jqGrid('getGridParam', 'selarrrow');//支持多选
	var select=[];
	$.each(ids, function(i,v){		
		select.push(	$jqgrid.jqGrid('getRowData', v));	
	});
	
	if(select.length> 0)
	{
		selectTeacherDlgCallBack(select);
	}
    
     $("#selectTeacherDlg").dialog("close");
    }
	
    function selectTeacherDlg_select()
    {
    	var param = {
    		 
    			"name" : $("#selectTeacherTable_filter_name").val()
    		 
    		};
    		$('#selectTeacherTable').jqGrid("clearGridData");
    		$("#selectTeacherTable").jqGrid('appendPostData', param);
    		$("#selectTeacherTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
   }   
    
</script>
