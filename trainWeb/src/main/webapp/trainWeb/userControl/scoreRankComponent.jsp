<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="scoreRankDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="scoreRankTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_scoreRank">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_scoreRank">
						<spring:message code="0000_clear" />
					</button>
					<button  type='button' class="btn btn-sm btn-primary " id="export">
						<spring:message code="z_0026"/>
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="scoreRankTable"></table>
    		<div id="scoreRankTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var scoreRankDlgCallBack = null;
	var params;
    var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    function openScoreRankInner(callBack,param) {
 
        scoreRankDlgCallBack = callBack;
		params=param;
        	$("#scoreRankTable").jqGrid({
        		url : "/mainFrame/trainWeb/ExaminationPageFolder/selectScoreRank",
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2.05,
        		  postData : {
        				"querycolumn" : JSON.stringify([ 'id',"ename","estart","eend","eover",'stuID',"name",'depName','isPass',"score"]),
        				"idcolumn" : "id",
        			},
        			colNames : [ 'ID', ""+getLanguage("auto_1808")+"",""+getLanguage("0000_starttime")+"",""+getLanguage("0000_endtime")+"",""+getLanguage("auto_1809")+"",""+getLanguage("auto_1810")+"",""+getLanguage("auto_1811")+"",""+getLanguage("2001_10")+"",""+getLanguage("auto_1812")+"",""+getLanguage("auto_2759")+"",],
          			colModel : [
          					{
          						name : 'id',
          						index : "id",
          						hidden : true,
          						sortType : "int",
          						width : 0
          					},
          					{
          						name : 'ename',
          						sortable:false,
          					},
          					{
          						name : 'estart',
          						sortable:false,
          					},
          					{
          						name : 'eend',
          						sortable:false,
          					},
          					{
          						name : 'evoer',
          						sortable:false,
          					},
          					{
          						name : 'stuID'
          					},
          					{
          						name : 'name'
          					},{
          						name : 'depName'
          					},{
          						name : 'isPass',
          						formatter:'select',
          						sortable:false,
    							editoptions:{value:"1:"+getLanguage("auto_676")+";0:"+getLanguage("auto_677")+""}	
          					},
          					{
          						name : 'score',
          						sortable:false
          					} ], /* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,80],
					sortname:"no",
					sortorder:'asc',
					 ondblClickRow: function (rowid, irow, iCol, e) {

			               {
			            	   scoreRankOK();  
			                }
			            },
			            
					pager : $("#scoreRankTable_nav"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					},
					gridComplete: function (pgButton) {
	                    g_rows = this.p.rowNum;
	                    g_sortname = this.p.sortname;
	                    g_sortorder = this.p.sortorder;

	                }
				});
        	$("#scoreRankTable").jqGrid('navGrid',"#scoreRankTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#scoreRankDlg").dialog({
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
                                scoreRankOK();  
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
		  						id:params["id"],
		  						taskId:params["taskId"],
		  						type:params["type"],
		  						name:$("#scoreRankTable_filter_name").val(),
		  						"querycolumn" : JSON.stringify([ 'id',"ename","estart","eend","eover",'stuID',"name",'depName','isPass',"score"]),
		  	      				"idcolumn" : "id",
		  				};
	
	                    filter["sord"] = g_sortorder;
	                    filter["sidx"] = g_sortname;
	                    //filter["type"] = param["type"];
	                   
	                    var url = "";
	                    if (param["type"] != "all") { 
	
	                       filter["start"] =  param["start"] ;
	                       filter["rows"] =  parseInt(g_rows);
	                       filter["end"] =  param["end"] ;
	                        
	                    } 
	                    turnpage('/mainFrame/trainWeb/exportScoreRankForm', filter);
	  			});
        		//window.open('/mainFrame/trainWeb/exportScoreRankForm?id='+params["id"]+"&taskId="+params["taskId"]+"&type="+params["type"]+"&name="+ $("#scoreRankTable_filter_name").val());
        	})
        $("#scoreRankDlg .filter_cell").val("");
        scoreRankDlg_select(param);
        $("#scoreRankDlg").dialog("open");
        return false;
    };
	$("#query_scoreRank").click(function(){ 
		scoreRankDlg_select();
	})
	 
	$("#clear_scoreRank").click(function(){
        	 
        $("#scoreRankDlg .filter_cell").val("")
    })
        	
    function scoreRankOK() {  //将选择的行打包json数组输出
	    var $jqgrid = $("#scoreRankTable");
	    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
	    	 
	    if(id != null){
	    		scoreRankDlgCallBack($jqgrid.jqGrid('getRowData', id));
	    	}	 
	    $("#scoreRankDlg").dialog("close");
    }
    function scoreRankDlg_select()
    {
    	debugger;
    	params["name"]=$("#scoreRankTable_filter_name").val();

    		$('#scoreRankTable').jqGrid("clearGridData");
    		$("#scoreRankTable").jqGrid('appendPostData', params);
    		$("#scoreRankTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
