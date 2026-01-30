<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="./css/logMessage.css">
<style>
	#grid-table_rn{
		width: 80px;
	}
	.differentFlag {
        color:#FF0000;
    }
</style>
</head>
<body class="logMessage">
	<form>
        <%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div id="filterWrap">
			<filter-form-gronp :config="configData" @search="search" :hasexport="true" @handleexport="handleexport"></filter-form-gronp>
		</div>
	
		<div class="content">
			<table id="grid-table"></table>
			<div id="grid-pager"></div> 
		</div>
		<!-- 日志详情 -->
		<div id="detailDlg" style="display:none">
			<ul class="list-group" id="details">
				<li class="list-group-item"><spring:message code="z_0970" /></li>
			</ul>
		</div>
   
   </form>
	<script type="text/javascript">
		var g_sortname = "";
		var g_sortorder = "";
		var g_rows = 10;
		$(function() {
			// 添加的时候
            var filterWrapVue = new Vue({
				el:"#filterWrap",
				data: function() {
					return {
						configData: [
							{
								type: "radio", // 操作人
								label: getLanguage('z_0971'),
								key: "type",
								defaultValue:'1',
								list:[
									{label:''+getLanguage('4000_08'),value:'2'},
									{label:''+getLanguage('auto_1358'),value:'1',checked:true},
									{label:''+getLanguage('education_10'),value:'0'},
								]
							},
							{
								type: "employee", // 操作人
								label: ""+getLanguage("auto_1399")+"",
								key: "name",
								placeholder: ""+getLanguage("auto_1400")+""
							},
							{
								type: "text",
								label: ""+getLanguage("auto_1401")+"",
								key: "content",
								placeholder: ""+getLanguage("auto_1402")+""
							},
							{
								type: "text",
								label: getLanguage('z_0972')+":",
								key: "ip",
								placeholder: getLanguage('z_0973')
							},
							{
								type: "date", // 日期
								label: ""+getLanguage("auto_1403")+"",
								key: "startTime",
								placeholder: ""+getLanguage("auto_1404")+""
							},
							{
								type: "date", // 日期
								label: ""+getLanguage("auto_1405")+"",
								key: "endTime",
								placeholder: ""+getLanguage("auto_1406")+""
							}
						]
					}
				},
				methods: {
					search(data) {
						var message = "";
						if(data.start && new Date(data.start) > new Date()){
							message = ""+getLanguage("auto_1407")+""; 
						}
						if(data.start && data.end && new Date(data.start) > new Date(data.end)){
							message = ""+getLanguage("auto_1408")+"";
						}
						if(message){
							OpenMsgDlg(message);
							return;
						}
						reloadjqgrid(data);
					},
					resizeTable(){
						setJqgridWidthAutoAttr("grid-table", "grid-pager");
						resizeGirdHeight("grid-table");
					},
					handleexport(data){
						logExportClick(data)
					},
				}
			})
			$("#grid-table").cacheGrid({
				url : '/mainFrame/querylog',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
				postData : {
					"querycolumn" : JSON.stringify([ 'id',"username",
							'name', 'code', 'logDesc', 'createtime','paramData',"ip",
							'operation' ]),
					"idcolumn" : "id"
				},
				colNames : [ 'ID', getLanguage('auto_1458'),''+getLanguage('auto_1399').slice(0,3)+'', ''+getLanguage('4000_43')+'', ''+getLanguage('4000_07')+'', ''+getLanguage('auto_1409')+'','paramData','IP',getLanguage("auto_655")],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							sorttype : "int",
						},{
							name : 'username',
							width : 100,
						},
						{
							name : 'name',
							width : 100,
						},
						{
							name : 'code',
							width : 120,
						},
						{
							name : 'logDesc',
							width : 160,
						},
						{
							name : 'createtime',
							width : 150,
						},
						{
							name : 'paramData',
							hidden : true,
						},
						{
							name : 'ip',
							width : 120,
						},
						{
							name : 'operation',
							width : 180,
							sortable:false,
							formatter : function(cellvalue,options, rowObject) {
								//无详情信息时不显示该详情按钮
								if(!cellvalue){
									return '';
								}
								let content='<div class="btn-group" >'+
												"<input type='button' rowid='" + options.rowId + "' value="+getLanguage('auto_2008')+" class='btn btn-primary btn-sm' onclick='openDetails(this)'/>"
											+'</div>'
                                // let txt = JSON.parse(rowObject[6])
                                let txt = rowObject[6]
								if(rowObject[4] !== ''+getLanguage('auto_1358') && rowObject[4] !== 'auto_1358'){
									return content;
								}else{
									return '<div class="btn-group" >'+txt+'</div>'
								}
							},
						} 
					],
				sortname: "createtime",
			    sortorder: "desc",
				toolbar : [ false, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100,500,1000],	
				rownumbers:true,//显示序号
				rownumWidth:100,//设置序号列的宽度
				pager : $("#grid-pager"),
				multiselect : false,
				loadComplete : function(res) {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);

					//获取这一页所有的id
					var ids = $("#grid-table").jqGrid("getDataIDs");
					//如果id存在
					if(res.rows){
						//循环id
						for(var i=0; i<res.rows.length; i++){
							//指定id行的数据
							for(var j=0; j<ids.length; j++){

							if(res.rows[i].id===ids[j]){
								var rowData = res.rows;
								let txt = getLanguage('z_0560')

								if(res.rows[i]?.cell[4] == getLanguage('auto_1358') && res.rows[i]?.cell[6]?.indexOf(txt) >= 0){
									$('#grid-table '+'#'+ids[j]).addClass("differentFlag"); 
								}else{
									$('#'+ids[j]).removeClass("differentFlag"); 
								}
							}
							}
						
						}
					}

				},
				gridComplete: function () {	
					g_rows = this.p.rowNum;
					g_sortname = this.p.sortname;
					g_sortorder = this.p.sortorder;
				}
			}, "log_Mgr_Cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			//初始化详情表格
			initDetailDlg();
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			reloadjqgrid({type:1});
		});
		function iframeResizeLoad() {
			setTimeout(function(){
				resizeGirdHeight("grid-table");
				setJqgridWidthAutoAttr("grid-table", "grid-pager");
				$("#grid-table").setGridWidth(getContentWidth() - 20);
			}, 10) 
		}
		function Jump(target) {
			window.open($(target).attr("url"));
		}
        function isJSON(str) {
            try {
                JSON.parse(str);
            } catch (e) {
                console.log(e);
                return false;
            }

            return true;
        }
		function openDetails(target) {
			var oUl = document.getElementById("details");
			//清空列表组-重新构建
			oUl.innerHTML='';
			var details=$("#grid-table").jqGrid('getRowData', $(target).attr("rowid")).paramData;
			var array=[];
			if(details && isJSON(details)){
				array=JSON.parse(details);
			} else {
                array = details;
            }
			if(array instanceof Object){
				if(array.length){
					array.forEach(element => {
						var oLi =document.createElement("li");
						oLi.setAttribute("class","list-group-item")
						oLi.innerHTML = element;
						oUl.appendChild(oLi);
					});
				}else{
					for (const key in array) {

						const element = array[key];
						var oLi =document.createElement("li");
						oLi.setAttribute("class","list-group-item")
						oLi.innerHTML =key+":"+JSON.stringify(element);
						oUl.appendChild(oLi);
					}
				}
			}else{
				//非对象类型直接输出值
				var oLi =document.createElement("li");
				oLi.setAttribute("class","list-group-item")
				oLi.innerHTML =array;
				oUl.appendChild(oLi);
			}
			
			$("#detailDlg").dialog("open");
		}
		function initDetailDlg(){
			$("#detailDlg").dialog({
                autoOpen: false,
                title: getLanguage('z_0974'),
                modal: true,
                appendTo: "form",
				width:600,
                draggable: true,
                resizeable: true,
                buttons:[
					{
						text:"<spring:message code='3000_40'/>",
						"class": "btn btn-default btn-minier",
						click: function () {
							$(this).dialog("close");
						}
					}
				],
                close: function () {

                }
            });
		}
		function reloadjqgrid(searchParams) {
			searchParams = searchParams || {};
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', searchParams);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function logExportClick(data) {
			OpenExportDlg(function(param){
                var filter = data;
                filter["sord"] = g_sortorder;
                filter["sidx"] = g_sortname;
                if (param["type"] != "all") { 
                    filter["rows"] = g_rows;
                    filter["start"] =  param["start"] ;
                    filter["end"] =  param["end"] ;
                } else {
                    filter["rows"] = null;
                    filter["start"] = param["start"];
                    filter["end"] = null;
                }
                turnpage('/mainFrame/exportLogRecordsForm', filter);
			});
		}
	</script>
</body>
</html>
