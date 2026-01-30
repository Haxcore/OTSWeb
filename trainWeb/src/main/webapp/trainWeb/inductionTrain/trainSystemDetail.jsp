<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<div id="selectInductSystemDlg" style="display:none;display:flex;"  >
	<template > 
		<div class="diF" id="selectInductSystemRight" style="height: 100%; overflow: hidden">
			<div>
				<span>
					<spring:message code='4000_16'/>:
				</span> 
				<input type="text" class="fitercell  TextBoxStyle" style="margin-left:5px" v-model="filter.name"/>
				<button class="btn btn-primary btn-sm" id="query" type='button' ><spring:message code="0000_query"/></button>
				<button class="btn btn-default btn-sm" id="clear" type='button' ><spring:message code="0000_clear"/></button>
				<table id="selectInductSystemTable"></table>
				<div id="selectInductSystemTable_nav"></div> 
			</div>
		</div>
	</template> 
</div>

<script type="text/javascript" language="javascript">
    var selectInductSystemCallBack = null;
	var g_openSelecteInductSystemInner = false;
	var g_openSelecteInductSystemInner_param = null;

	function openSelecteInductSystemInnerReload(p){
		debugger;
		var param = p || {id: ""};
		//param.name = $("#inductionSystem_search").val();
		if(g_openSelecteInductSystemInner_param != null && !IsNull(g_openSelecteInductSystemInner_param["id"])){
			param["id"] = g_openSelecteInductSystemInner_param["id"];
		}
		param.name=selectInductSystemDom.filter.name;
		$('#selectInductSystemTable').jqGrid("clearGridData");
		$("#selectInductSystemTable").jqGrid('appendPostData', param);
		$("#selectInductSystemTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	var selectInductSystemDom=null;
    function openSelecteInductSystemInner(callBack,param) {
        selectInductSystemCallBack = callBack;
        g_openSelecteInductSystemInner_param = param;
        if (!g_openSelecteInductSystemInner) {  	
        	selectInductSystemDom = new Vue({
        		el: "#selectInductSystemDlg",
        		data: {
					filter:{
						name:""
					},
        			data: {},
        			bind: "#selectInductSystemTable",
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectInductSystemTable").setGridWidth(getClientWidth()/1.19 - 500)
        				}else{
        					$("#selectInductSystemTable").setGridWidth(getClientWidth()/1.19 - 300)
        				}        				
					},
					query:function(){
						openSelecteInductSystemInnerReload();
					},
					clear:function(){
						Object.assign(this.filter,this.$options.data().filter);
					},
					forceOver:function(ids){
	                	debugger;
						//强制结束该流程
						parent.OpenConfirmDlg(getLanguage('x_0489') + "?", ()=>{
							PostRequest("/mainFrame/Induction/forceOverEmpTrainSystem", (data)=>{
									if(data.param){
										OpenMsgDlg(data.param)
										return;
									}
									openSelecteInductSystemInnerReload();
							}, {"ids" :JSON.stringify(ids)});
						});
					}
        		}
        	})
        	g_openSelecteInductSystemInner = true;
        	$("#selectInductSystemTable").jqGrid({
        		url : '/mainFrame/Induction/selStateMachines',
                datatype : 'local',
				mtype : 'post',
				height: 560,
    			width: 835,
				loadonce:true,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','type','curNode','version',"operation"]),
                    "idcolumn" : "id",
                },
                colNames : ['id',
                        getLanguage('4000_16'),
                        getLanguage('4000_18'),
                        getLanguage('x_0490'),
						getLanguage('auto_2085'),
                        ''+getLanguage('4000_07')+'',
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            editable : true,hidden:true
                        },
                        {
                            name : 'name',
                            width : 200,
                            editable : false
                        },
                        {
                            name : 'type',
                            width : 200,
                            formatter:'select',
                            editoptions:{value:"action:"+ getLanguage('x_0491') + ";start:" + getLanguage('x_0492') + ""},
                            editable : false
                        },{
                            name : 'curNode',
                            width : 200,
                            editable : false
                        },{
                            name : 'version',
                            width : 200,
                            editable : false
                        },
                        {
                            name : 'operation',
                            width : 200,
                            title:false,
							formatter : function(cellvalue,options, rowObject) {
								//强制结束培训
								const forceOver="onclick=forceOver(this)"
								let content='<div class="btn-group btn-oper" >' 
													+ "<a rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ forceOver + " >" + getLanguage('x_0493')
													+"</a>"
											+"</div>";
									
								return content;
                            },
                            editable : false
				}],
				viewrecords : true,
				rowNum:100,
				multiselect: true,
				rowList:[100,200,300],
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
						updatePagerIcons(table); 
					}, 0);
				},
				pager : $("#selectInductSystemTable_nav"), 
				ondblClickRow: function (rowid, irow, iCol, e) {	  
                },
				loadComplete : function() {
					var table = this;
					setTimeout(function(){

						updatePagerIcons(table);
					 
					}, 0);
				} 
			});
        	$("#selectInductSystemTable").jqGrid('navGrid', "#selectInductSystemTable_nav" ,
        	{
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: true,
        		deltitle: getLanguage('x_0494') + "?",
				delfunc:function(){
					if ($("#selectInductSystemTable").jqGrid('getGridParam', 'selarrrow').length===0) {
							 OpenMsgDlg(getLanguage('x_0495'));
							 return;
					}	
	                selectInductSystemDom.forceOver($("#selectInductSystemTable").jqGrid('getGridParam', 'selarrrow'));
	            }, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selectInductSystemDlg").dialog({          
                autoOpen: false,
                width:900,
                title: getLanguage('x_0496'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizable: true,
               	height:800,
                buttons:
                [
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            class: "btn btn-primary btn-minier",
                            click: function () {
                                selectInductSystemOK();
                            }
                        },
                        {
                        	text:"<spring:message code='0000_cancle'/>",
                            class: "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close"); 
                            }
                        }
                ],
                close: function () {

                }
            });
		} 
		$("#query").click(function(){
			openSelecteInductSystemInnerReload();
		})
		$("#clear").click(function(){
			selectInductSystemDom.filter.name="";
		})
		//关闭多选框
		//$('#selectInductSystemTable').jqGrid('hideCol', 'cb'); 	
        selectInductSystemDom.data = {};
        $("#selectInductSystemDlg").dialog("open");
        openSelecteInductSystemInnerReload();
        return false;
    }
    function selectInductSystemOK() {
        $("#selectInductSystemDlg").dialog("close");
    }
	function forceOver(target) {
        selectInductSystemDom.forceOver([$(target).attr("rowid")]);
    }
