<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTaskProcessDlg" class="row-fluid">
  
 <div class="container-fluid  form-horizontal "    style="margin-top: 5px;  ">
		<div class="row-fluid form-group">
			<div class="col-md-3">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message code='auto_2201'/>:
					</label>
					<div class="col-md-8">
						<input type="text" id="selectTaskProcessDlg_name" class="col-md-12 filter_course_cell" />
					</div>
				</div>
			</div>
		
			<div class="col-md-3">
				<button type='button' class="btn btn-primary " type='button' id="selectTaskProcessDlg_query">
					<spring:message code="0000_query" />
				</button>
		
				<button type='button' class="btn btn-default " type='button' id="selectTaskProcessDlg_clear">
					<spring:message code="0000_clear" />
				</button>
			</div>
		
		</div>
				 

		<div class="row-fluid">
		   	<table id="selectTaskProcessTable"></table>
    		<div id="selectTaskProcessPager"></div>
		</div>
</div>

<script type="text/javascript" language="javascript">

    var selectTaskProcessCallBack = null;

	$(function(){
		
		$("#selectTaskProcessDlg_clear").click(function () {

			openTaskProcessDetailClear();
		})

		$("#selectTaskProcessDlg_query").click(function () {

			openTaskProcessDetailReload();
		})
	});

 

	var g_openTaskProcessDetail_param = null;

	function openTaskProcessDetailClear() {
		$("#selectTaskProcessDlg .filter_course_cell").val("");
	}
	function openTaskProcessDetailReload() {
		$('#selectTaskProcessDlg_query').jqGrid("clearGridData");

		if (g_openTaskProcessDetail_param != null) {
			g_openTaskProcessDetail_param["_name"] = $("#selectTaskProcessDlg_name").val();
		} else {
			g_openTaskProcessDetail_param = { "_name": $("#selectTaskProcessDlg_name").val() };
		}
 
		$("#selectTaskProcessTable").jqGrid('appendPostData', g_openTaskProcessDetail_param);

		$("#selectTaskProcessTable").jqGrid('setGridParam', {
			url: g_openTaskProcessDetail_param["url"],/*重新设置parm,解决不同的url调用时url不变的问题*/
			datatype: 'json',
			"page": 1

		}).trigger('reloadGrid');

	}

    function openTaskProcessDetailInner(callBack,param) {

		g_openTaskProcessDetail_param = param;
    	
    	openTaskProcessDetailClear();

    	selectTaskProcessCallBack = callBack;
 
        	$("#selectTaskProcessTable").jqGrid({
        		  url:param["url"],
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getClientHeight()/2.5,
        		  width: getClientWidth()/1.8,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id', "name","studytime","state","process",'score','SignImg']),
						"idcolumn" : "id",
					},
					colNames : [ 'ID',""+getLanguage("auto_2201")+"",getLanguage("auto_2073")+"("+getLanguage("auto_2074")+")",""+getLanguage("4000_28")+"",""+getLanguage("auto_2072")+"%", getLanguage('auto_2024'), getLanguage('x_0726')],
					colModel : [ {
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
							}, {
								name : 'name',
							},{
								name : 'studytime',
							},{
								name : 'state',
								formatter : function(cellvalue,options, rowObject) {
									console.log("");
									 
									if(cellvalue==1){
										return ''+getLanguage('4000_38')+'';
									}else if(cellvalue==0){
										return ''+getLanguage('auto_1202')+'';
									}else if(cellvalue==-1){
										return ''+getLanguage('4000_39')+'';
									}
								return	''+getLanguage('auto_1202')+'';
								
								}
							},{
								name : 'process',
							},{
								name : 'score',
							},{
								name : 'SignImg',formatter:

									 function imageFormat(cellvalue, options, rowObject) {
										if(!IsNull(cellvalue)){
											  return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
										}else
											 return '';
									}
							
							}],/* colModel */
		            //toolbar: [true, "top"],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					sortname:"name",
					sortorder:'asc',
					pager : $("#selectTaskProcessPager"),
					multiselect: true,
					  gridComplete: function () {
					     
				            $(".head-pic").each(function (index, value) {      	
				                $(value).qtip({
				                    content: {
				                        text: $("<img width=200 height=200 src=" + $(value).attr("src") + "  ></img>")
				                    }, style: {
				                        classes: 'qtip-light'
				                    }
				                });

				            });
				        }
					,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					},
				});
        	$("#selectTaskProcessTable").jqGrid('navGrid',"#selectTaskProcessPager",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selectTaskProcessDlg").dialog({
                autoOpen: false,
				width:getClientWidth()/1.7,
				height:getClientHeight()/1.45,
                title: ""+getLanguage("auto_655")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
/*                         {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                           		selectTaskProcessCallBack();
                           		$(this).dialog("close");	
                            }
                        },
 */         				{
                        	  text:"<spring:message code='0000_close'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });


		openTaskProcessDetailReload();

        	   
         $("#selectTaskProcessDlg").dialog("open");
        return false;
    }
</script>
