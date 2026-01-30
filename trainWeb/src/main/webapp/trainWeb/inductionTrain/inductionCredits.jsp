<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<div id="selectInductCreditsDlg" style="display:none;display:flex;"  >
	<template > 
		<div class="diF" id="selectInductCredits" style="height: 100%; overflow: hidden">
			<div>
				<!-- <p>
					<span>
						<spring:message code="3000_38"/>:
					</span> 
					<input type="text" id="inductionSystem_search" name="inductionSystem_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
					<button class="btn btn-primary " type='button'  id="inductionSystem_search_bt"><spring:message code="0000_query"/></button>
					<button class="btn btn-default " type='button'  id="inductionSystem_search_bt_clear"><spring:message code="0000_clear"/></button>
				</p> -->
				<table id="selectInductCreditsTable"></table>
				<div id="selectInductCreditsTable_nav"></div> 
			</div>
		</div>
	</template> 
</div>
<script type="text/javascript" language="javascript">
    $(function() {	 
		let g_empId = GetRequest()["id"];
        var selectInductCreditsDom=selectInductCreditsDom = new Vue({
        		el: "#selectInductCreditsDlg",
        		data: {
        			data: {},
        			bind: "#selectInductCreditsTable",
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectInductCreditsTable").setGridWidth(getClientWidth()/1.19 - 500)
        				}else{
        					$("#selectInductCreditsTable").setGridWidth(getClientWidth()/1.19 - 300)
        				}        				
        			}
        		}
        	})
        $("#selectInductCreditsTable").jqGrid({
        		url : '/mainFrame/Induction/selInductionSystemCredits',
                datatype : 'local',
                mtype : 'post',
				width : getClientWidth() - 30,
				height : getClientHeight() -271,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','liveDate','overDue','overTime','time','score',"operation"]),
                    "idcolumn" : "id",
                },
                colNames : [
                        'id',
                        getLanguage('x_0354'),
						getLanguage('x_0473'),
                        getLanguage('x_0474'),
                        getLanguage('auto_1809'),
						getLanguage('x_0475'),
						getLanguage('2001_21'),
                        getLanguage('4000_07'),
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            editable : true,hidden:true
                        },
                        {
                            name : 'name',
                            width : 300,
                            editable : false
                        },{
                            name : 'liveDate',
                            width : 300,
                            editable : false
                        },{
                            name : 'overDue',
                            width : 200,
                            editable : false,
							formatter : function(cellvalue,options, rowObject) {
								
								return cellvalue ? getLanguage('x_0476') : getLanguage('x_0477');
                            },
                        },{
                            name : 'overTime',
                            width : 200,
                            editable : false
                        },{
                            name : 'time',
                            width : 200,
							formatter : function(cellvalue,options, rowObject) {
								
								return formatSeconds(cellvalue);
                            },
                            editable : false
                        },{
                            name : 'score',
                            width : 200,
                            editable : false
                        },
                        {
                            name : 'operation',
                            width : 200,
                            title:false,
							hidden:true,
							formatter : function(cellvalue,options, rowObject) {
								
								return "";
                            },
                            editable : false
				}],
	            toolbar: [true, "top"],
				viewrecords : true,
				rowNum:10,
				multiselect: true,
				rowList:[10,20,30],
				pager : $("#selectInductCreditsTable_nav"),
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
				ondblClickRow: function (rowid, irow, iCol, e) {	  
                },
				loadComplete : function() {
					var table = this;
					setTimeout(function(){

						updatePagerIcons(table);
					 
					}, 0);
				} 
			});
						
		$("#selectInductCreditsTable").jqGrid('navGrid', "#selectInductCreditsTable_nav", { //navbar options
			edit : false,
			add : false,
			search : false,
			del : false,
			refresh : true,
		});
		$('#selectInductCreditsTable').jqGrid('hideCol', 'cb'); 
        $("#selectInductCreditsTree").jstree("deselect_all", true);
        $("#selectInductCreditsTree").jstree("refresh", -1);
        selectInductCreditsDom.data = {};
		resizeGirdHeight("#selectInductCreditsTable");	
        openSelecteInductCreditsInnerReload({id:g_empId});
    })
    function openSelecteInductCreditsInnerReload(p){
		
		$('#selectInductCreditsTable').jqGrid("clearGridData");
		$("#selectInductCreditsTable").jqGrid('appendPostData', p);
		$("#selectInductCreditsTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>