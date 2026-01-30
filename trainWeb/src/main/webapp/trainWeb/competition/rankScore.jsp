<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
</head>
<body>
  <form>
  <%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="scoreRankDlg" class="row-fluid" >
				<div class="row-fluid" style="padding-bottom: 30px;margin-bottom:20px">
					<div  class="col-md-4 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="auto_1811"/>: </label>
						<div class="col-md-6">
							<input type="text" id="scoreRankTable_filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
					
					<div  class="col-md-4 ">
						<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
							<spring:message code="3000_39"/>: </label>
						<div class="col-md-6">
							<input type="text" id="scoreRankTable_filter_dep_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				 
				 <div class="col-md-3" style="float:right;margin-top: 5px;margin-bottom: 5px;">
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
				   	<table id="competitionRank"></table>
		    		<div id="competitionRank_nav"></div>
				</div>
		</div>
	</form>	
</body>

<script type="text/javascript" language="javascript">

	var parentId=GetRequest()["id"];
    var r_sortname = "";
    var r_sortorder = "";
    var r_rows = 10;
    $(function(){
        $("#competitionRank").jqGrid({
            url : "/mainFrame/trainWeb/competition/scoreRanking",
                datatype: 'local',
                mtype: 'post',		
                height:getClientHeight()-500,
                width: getClientWidth() - 100,
                postData : {
                "querycolumn" : JSON.stringify([ 'id',"ranking","code","name","department",'overTime',"score"]),
                "idcolumn" : "id",
            },
            colNames : [ 'ID', getLanguage('x_0292'),""+getLanguage("x_0021")+"",""+getLanguage("auto_1811")+"",""+getLanguage("z_0555")+"",""+getLanguage("z_0480")+"",""+getLanguage("auto_1743")+""],
            colModel : [
                    {
                        name : 'id',
                        index : "id",
                        hidden : true,
                        sortType : "int",
                        width : 0
                    },
                    {
                        name : 'ranking',
                        sortable:false,
                    },
                    {
                        name : 'code',
                        sortable:false,
                    },
                    {
                        name : 'name',
                        sortable:false,
                    },
                    {
                        name : 'department',
                        sortable:false,
                    },
                    {
                        name : 'overTime',
                        sortable:false,
                    },{
                        name : 'score',
                        sortable:false,
                    }], /* colModel */
                viewrecords : true,
                rowNum:10,
                rowList:[10,20,30],
                sortname:"ranking",
                sortorder:'asc',
                ondblClickRow: function (rowid, irow, iCol, e) {
                    scoreRankOK();  
                },
                pager : $("#competitionRank_nav"),
                multiselect: false,
                loadComplete : function() {
                    var table = this;
                    setTimeout(function(){	 
                        updatePagerIcons(table); 
                    }, 0); 
                    r_rows = this.p.rowNum;
                    r_sortname = this.p.sortname;
                    r_sortorder = this.p.sortorder;
                    window.parent.resizePage9Pageframe && window.parent.resizePage9Pageframe();
                } 
            });
        $("#competitionRank").jqGrid('navGrid',"#competitionRank_nav",{
            edit : false,
            del : false,
            add : false,
            search : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        resizeGirdHeight("competitionRank", 40);
        reload();
    });
	$("#query_scoreRank").click(function(){ 
		reload();
	})
	$("#export").click(function(){ 
		OpenExportDlg(function(param){
            var filter = {
                    id:parentId,
                    name:$("#scoreRankTable_filter_name").val(),
                    depName:$("#scoreRankTable_filter_dep_name").val(),
                    "querycolumn" : JSON.stringify([ 'id',"ename","estart","eend","eover",'stuID',"name",'depName','isPass',"score"]),
                    "idcolumn" : "id",
            };

            filter["sord"] = r_sortorder;
            filter["sidx"] = r_sortname;
           
            var url = "";
            if (param["type"] != "all") { 

               filter["start"] =  param["start"] ;
               filter["rows"] =  parseInt(r_rows);
               filter["end"] =  param["end"] ;
                
            }else{
			  		filter["page"] =  1;
               	filter["rows"] =  10000;  
            }
            turnpage('/mainFrame/trainWeb/exportScoreRanking', filter);
		});
	})
	$("#clear_scoreRank").click(function(){
        	 
        $("#scoreRankDlg .filter_cell").val("")
    })
        	
    function reload(){
    	var param = {
            "name" : $("#scoreRankTable_filter_name").val(),
            "depName":$("#scoreRankTable_filter_dep_name").val(),
            "id" :parentId,
        };	
        $('#competitionRank').jqGrid("clearGridData");
        $("#competitionRank").jqGrid('appendPostData', param);
        $("#competitionRank").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    		
    }
	
    function resizeGirdPageHeight(w){
        resizeGirdHeight("competitionRank", 40);
        $("#competitionRank").setGridWidth(w-80);
    }
</script>
</html>
