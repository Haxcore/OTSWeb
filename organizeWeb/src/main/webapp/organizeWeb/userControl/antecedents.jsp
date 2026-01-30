<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<div id="selectAntecedentsDlg" style="display:none;display:flex;"  >
	<template > 
		<div class="diF" id="selectAntecedents" style="height: 100%; overflow: hidden">
			<div>
				<!-- <p>
					<span>
						<spring:message code="3000_38"/>:
					</span> 
					<input type="text" id="Antecedents_search" name="Antecedents_search" class="fitercell  TextBoxStyle" style="margin-left:5px" />
					<button class="btn btn-primary " type='button'  id="Antecedents_search_bt"><spring:message code="0000_query"/></button>
					<button class="btn btn-default " type='button'  id="Antecedents_search_bt_clear"><spring:message code="0000_clear"/></button>
				</p> -->
				<table id="selectAntecedentsTable"></table>
				<div id="selectAntecedentsTable_nav"></div> 
			</div>
		</div>
	</template> 
</div>
<script type="text/javascript" language="javascript">
    $(function() {	 
		let g_empId = GetRequest()["id"];
        var selectAntecedentsDom=selectAntecedentsDom = new Vue({
        		el: "#selectAntecedentsDlg",
        		data: {
        			data: {},
        			bind: "#selectAntecedentsTable",
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectAntecedentsTable").setGridWidth(getClientWidth()/1.19 - 500)
        				}else{
        					$("#selectAntecedentsTable").setGridWidth(getClientWidth()/1.19 - 300)
        				}        				
        			}
        		}
        	})
        $("#selectAntecedentsTable").jqGrid({
        		url : '/mainFrame/Organize/selAntecedents',
                datatype : 'local',
                mtype : 'post',
				width : getClientWidth() - 30,
				height : getClientHeight() -271,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','depart','quater',"pastAntes",'time',"operation"]),
                    "idcolumn" : "id",
                },
                colNames : [
                        'id',
                        '<spring:message code="4000_16"/>',
						'<spring:message code="2001_10"/>',
                        '<spring:message code="z_0558"/>',
						'<spring:message code="z_0839"/>',
                        '<spring:message code="z_0840"/>',
                        '<spring:message code="4000_07"/>',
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
                            name : 'depart',
                            width : 300,
                            editable : false
                        },{
                            name : 'quater',
                            width : 200,
                            editable : false,
                        },{
                            name : 'pastAntes',
                            editable : false,
                        },{
                            name : 'time',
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
	            toolbar: [false, "top"],
				viewrecords : true,
				rowNum:10,
				multiselect: true,
				rowList:[10,20,30],
				pager : $("#selectAntecedentsTable_nav"),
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
						
		$("#selectAntecedentsTable").jqGrid('navGrid', "#selectAntecedentsTable_nav", { //navbar options
			edit : false,
			add : false,
			search : false,
			del : false,
			refresh : true,
		});
		$('#selectAntecedentsTable').jqGrid('hideCol', 'cb'); 
        $("#selectAntecedentsTree").jstree("deselect_all", true);
        $("#selectAntecedentsTree").jstree("refresh", -1);
        selectAntecedentsDom.data = {};
		resizeGirdHeight("#selectAntecedentsTable");	
        openSelecteAntecedentsInnerReload({id:g_empId});
    })
    function openSelecteAntecedentsInnerReload(p){
		
		$('#selectAntecedentsTable').jqGrid("clearGridData");
		$("#selectAntecedentsTable").jqGrid('appendPostData', p);
		$("#selectAntecedentsTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>