<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="OtherScoreDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="OtherScoreTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_OtherScore">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_OtherScore">
						<spring:message code="0000_clear" />
					</button>
					<button  type='button' class="btn btn-sm btn-primary " id="export">
						<spring:message code="z_0026"/>
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="OtherScoreTable"></table>
    		<div id="OtherScoreTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var OtherScoreDlgCallBack = null;
	var params;
    var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    function openOtherScoreInner(callBack,param) {
    	
        OtherScoreDlgCallBack = callBack;
		params=param;
        	$("#OtherScoreTable").jqGrid({
        		url : "/mainFrame/trainWeb/selectOtherScore?type="+param["type"],
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2.05,
        		  postData : {
      				"querycolumn" : JSON.stringify([ 'id',"no","name","overTime","score","detail"]),
      				"idcolumn" : "id",
      			},
      			colNames : [ 'ID', ""+getLanguage("4000_15")+"", ""+getLanguage("4000_42")+"",""+getLanguage("auto_2108")+"",""+getLanguage("auto_1743")+"", getLanguage('x_0718'), ""],
      			colModel : [
      					{
      						name : 'id',
      						index : "id",
      						hidden : true,
      						sortType : "int",
      						width : 0
      					},
      					{
      						name : 'no',
      						sortType : "int",
      						hidden:true,
      					},
      					{
      						name : 'name',
      						sortable:true,
      					},
      					{
      						name : 'overTime',
      						sortable:false
      					},
      					{
      						name : 'score',
      						sortable:true
      					},
      					{
      						name : 'detail',
      						hidden:true
      					},
      					{
      						name : 'operation',
      						sortable:false,
      						formatter : function(cellvalue,options, rowObject) {
      							
      							var detailFunc = "onclick=\"openDetail('"+options.rowId+"')\"";
								return  '<div class="btn-group" >' +
							 
								"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '"+ options.rowId + "'  >"+ getLanguage('auto_655') +"</button></div>"
									+"</div>";
							}
      					} ], /* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					sortname:"no",
					sortorder:'asc',
					 ondblClickRow: function (rowid, irow, iCol, e) {

			               {
			            	   OtherScoreOK();  
			                }
			            },
			            
					pager : $("#OtherScoreTable_nav"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					} , 
					gridComplete: function (pgButton) {
	                    g_rows = this.p.rowNum;
	                    g_sortname = this.p.sortname;
	                    g_sortorder = this.p.sortorder;

	                }
				});
        	$("#OtherScoreTable").jqGrid('navGrid',"#OtherScoreTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#OtherScoreDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/2,
                title: ""+getLanguage("auto_2331")+"",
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
                                OtherScoreOK();  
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
        	$("#export").click(function(){ 
        		debugger;
				OpenExportDlg(function(param){
					  var filter = {
					 	"name" : $("#OtherScoreTable_filter_name").val(),
					 	"taskId" : params["taskId"],
					 	"type":params["type"],
					 	"id":params["id"]
					 };

					  filter["sord"] = g_sortorder;
			          filter["sidx"] = g_sortname;
	                  //filter["type"] = param["type"];
	                  if (param["type"] != "all") { 
	                	  filter["end"] =  param["end"] ;
	                     filter["start"] =  param["start"] ;
	                     filter["rows"] =  parseInt(g_rows) * (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
	                  } 
	                  turnpage('/mainFrame/trainWeb/exportOtherScoreForm', filter);
				});
        		//window.open('/mainFrame/trainWeb/exportOtherScoreForm?id='+params["id"]+"&taskId="+params["taskId"]+"&type="+params["type"]+"&name="+ $("#OtherScoreTable_filter_name").val());
        	})
        OtherScoreDlg_select(param);
        $("#OtherScoreDlg").dialog("open");
        return false;
    };
    
	$("#query_OtherScore").click(function(){ 
		OtherScoreDlg_select();
	})
	 
	$("#clear_OtherScore").click(function(){
        	 
        $("#OtherScoreDlg .filter_cell").val("")
    })
    function openDetail(id){
		//todo 生成表格

		var _detail=$("#OtherScoreTable").jqGrid('getRowData', id)['detail'];

		OpenBigMsgDlg(
		'<textarea rows="20" readonly cols="100">'+_detail+'</textarea>',
		function() {}, 
		{
			"title": ""+getLanguage("auto_2019")+"",
			"height": 400
		})
    	}
    function OtherScoreOK() {  //将选择的行打包json数组输出
	    var $jqgrid = $("#OtherScoreTable");
	    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
	    	 
	    if(id != null){
	    		OtherScoreDlgCallBack($jqgrid.jqGrid('getRowData', id));
	    	}	 
	    $("#OtherScoreDlg").dialog("close");
    }
    function OtherScoreDlg_select()
    {
    	debugger;
    	params["name"]=$("#OtherScoreTable_filter_name").val();

    		$('#OtherScoreTable').jqGrid("clearGridData");
    		$("#OtherScoreTable").jqGrid('appendPostData', params);
    		$("#OtherScoreTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
