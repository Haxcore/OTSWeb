<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
</head>
<body>

	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="filterRange"></div>


<div class="container-fluid  form-horizontal " style="margin-top:5px">

	 <div class="row-fluid form-group">
		 <div class="col-md-3">
        <div class="row-fluid ">
            <label class="col-md-4 control-label no-padding-right"  > <spring:message code="auto_1200"/>: </label>

		    <div class="col-md-8">
			    <input type="text" id="tablefilter_tableid"  class="col-md-12 filter_cell" />
		    </div>

        </div>

        </div>
         
         <div class="col-md-3">
        <div class="row-fluid">
            <label class="col-md-4 control-label no-padding-right"  > <spring:message code="auto_1515"/>: </label>

		    <div class="col-md-8">
			    <input type="text" id="tablefilter_tableinitstart"   placeholder="yyyy-MM-dd"  class="col-md-12 needtime filter_cell"  />
		    </div>

        </div>

        </div> <div class="col-md-3">
        <div class="row-fluid">
            <label class="col-md-4 control-label no-padding-right" > <spring:message code="auto_1516"/>: </label>

		    <div class="col-md-8">
			    <input type="text" id="tablefilter_tableinitend"  placeholder="yyyy-MM-dd" class="col-md-12 needtime filter_cell" />
		    </div>

        </div>

        </div> <div class="col-md-3">
        <div class="row-fluid">
            <label class="col-md-4 control-label no-padding-right"    > <spring:message code="auto_1517"/>: </label>

		    <div class="col-md-8">
			    <input type="text" id="tablefilter_initemploee"   class="col-md-12 filter_cell" />
		    </div>

        </div>

        </div>
	</div>
    <div class="row-fluid form-group">
		 

 

        </div> <div class="col-md-12">
       	 <div class="btn-group pull-right"   >
 
  <button class="btn btn-primary   " id="query"><spring:message code="0000_query"/></button>
 
  <button class="btn btn-default   " id="clear"><spring:message code="0000_clear"/></button>

        </div>
	</div>
	 
	</div>
   
    	 <div class="row-fluid">   <div class="col-md-12">
          </div>
         </div>
    </div> 

 <div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button' class="btn btn-primary btn-sm" id="create">
			<spring:message code="auto_1519"/>
			</button>

		</div>
		
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		
		
		
	</form>



</body>

<script type="text/javascript">
	var offsetHeight = 70;
	$(function(){
		$('.needtime').datepicker({
			language : getDatepickerLanguageType(),
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd"
		})
		$("#clear").click(function(){
			$(".filter_cell").val("");
			initfilterrange();
		})
		$("#query").click(function(){
			reloadjqgrid();
		});
		$("#create").click(function(){
			if (!hasRight("_Train_APPLY_PLAN_ACTIVE_INIT")      ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			openApplyTrainPlanActiveDlg({ "mode": 0, "tableid": null,   "callback": function () {

				reloadjqgrid(); 
			}
            });
		});
		
		
		$("#grid-table")
		.jqGrid(
				{
					url : '/mainFrame/workflow/querytablelist',
					datatype : 'local',
					mtype : 'post',
					height : 250,
					width : getContentWidth() - 30,
					  postData: { "querycolumn": JSON.stringify(['id','planType','trainPlan','statecode', 'state',   'name', 'departmentname', 'inittime', 'actionname', 'next']), "idcolumn": "id" },
		                colNames: [''+getLanguage('auto_1520')+'',''+getLanguage('z_0183')+'',''+getLanguage('z_0114')+'', 'statecode',''+getLanguage('4000_28')+'',  ''+getLanguage('auto_1517')+'', ''+getLanguage('auto_1521')+'', ''+getLanguage('auto_1522')+'', ''+getLanguage('auto_1523')+'', ''+getLanguage('auto_1524')+''],
		                colModel: [
		                                {
		                                    name: 'id', width: 140, formatter: function (cellvalue, options, rowObject) {
		                                        var Fun = "onclick=openTable(this,reloadjqgrid)";
		                                   
		                                        

		                                        return "<span callback='reloadjqgrid'class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " + options.rowId + " >" + cellvalue + "</span>";
		                                    }, editable: true
										},
										{
											name: 'planType',
											width: 60,
											formatter: "select",
											editoptions: { value: { "0": getLanguage('auto_652'), "1": getLanguage("z_0180") } }
										},
		                                { name: 'trainPlan', width: 60, editable: true,classes: "tomit"},
		                                { name: 'statecode', hidden:true, width: 60, editable: true },

		                                 { name: 'state', width: 60, editable: true },
		                                  
		                                { name: 'name', width: 80, editable: true,sortable:false },
		                                { name: 'departmentname', width: 80, editable: true,sortable:false },



		                                    { name: 'inittime', width: 80, editable: true }

		                                 , { name: 'actionname', sortable: false, width: 80, editable: true }, {
		                                     name: 'next', sortable: false, width: 90, formatter: function (cellvalue, options, rowObject) {
		                                    	 
		                                    	 
		                                    	 if(rowObject[3] == "2"||
			                                			 rowObject[3] == "3" )
		                                    		 {
		                                    		 return "";
		                                    		 }
		                                         var Fun = "onclick=openNextDealEmployeeDetail(this)";
		                                         return "<a href='#' " + Fun + " rowid= " + options.rowId + " >"+getLanguage("auto_940")+"</a>";
		                                     }, editable: true
		                                 }



		                ],
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					pager : $("#grid-pager"),
					   sortname: "inittime",
		                sortorder: "desc",
		                
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				});
$("#grid-table")
		.jqGrid(
				
				'navGrid',
				"#grid-pager",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : false,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					editfunc : function() { 
					},
					addfunc : function() { 
					},
					del :false,
					delfunc : function() { 
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
setJqgridWidthAutoAttr("grid-table", "grid-pager");
resizeGirdHeight("grid-table",offsetHeight);

appendTableFilterRangeUserControl("filterRange",function(){
	resizeGirdHeight("grid-table",offsetHeight);
	reloadjqgrid();
	 
});

	});
	
	function reloadjqgrid() {
		 var filterdata = getfilterrange();


         filterdata["creater"] = $("#tablefilter_initemploee").val();
         filterdata["tablefilter_tableid"] = $("#tablefilter_tableid").val();
         filterdata["tablefilter_tableinitstart"] = $("#tablefilter_tableinitstart").val();
         filterdata["tablefilter_tableinitend"] = $("#tablefilter_tableinitend").val();
 
         filterdata["TableType"] = 'ApplyTrainPlanActiveTable';

         filterdata["tablefilter_reftableid"] = $("#tablefilter_reftableid").val();
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', filterdata);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
	}
	// 增加iframeResizeLoad事件， resize的时候调用
	function iframeResizeLoad() {
		$("#grid-table").setGridWidth(getContentWidth() - 30);
		setJqgridWidthAutoAttr("grid-table", "grid-pager");
		resizeGirdHeight("grid-table",offsetHeight);
		$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%")
		
	}
</script>
</html>
