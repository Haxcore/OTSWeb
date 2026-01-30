<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html id="printWraps">
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2370"/></title>
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/js/print/print.min.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/js/element-ui/element-ui.css" />
<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>""></script>
<script src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>
<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/jquery.jqprint-0.3.js"></script>
<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/vue.js"></script>
<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/element-ui/element-ui.js"></script>
<script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/print/print.min.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<style>
	#printWrap{
		width: 100%;
	}
	#table { 
		width: 1040px;
		margin: 0 auto;
	}
	.demo-table-expend{
		display: flex;
	    flex-wrap: wrap;
	}
	
	.el-form-item.expand-item{
		margin: 0;
	    width: 50%;
	}
	.expand-item .el-form-item__label,.expand-item .el-form-item__content{
		line-height: 20px;
    	padding: 3px 0px;
	}
	.expand-item .el-form-item__label{
		width: 120px;
		color: #99a9bf
	}
</style>

</head>
<body>
	<form>
		 <div   style="width:100%;  "  id="ignoreDiv" >
	
			<div style="float:right;margin:5px">
				<input class="btn btn-primary"  type="button" id="print" value="<spring:message code='auto_2371'/>" />
				<input class="btn btn-primary"  type="button" id="close" value="<spring:message code='auto_2372'/>" />

			</div>

			<div style="clear:both"></div>
 		</div>
		<div id="printWrap">
			<div id="table" style="position: relative;">
				<div id="app"></div>
			</div>
		</div>
		
	</form>
	<script type="text/javascript">
	var langStr = getLangCode();
	if(langStr === "EN"){
		ELEMENT.locale(ELEMENT.lang.en);
	}
		// 查询表格打印预览界面的参数信息
		function getPrintParams(v){
			var params = {};
			if(window.sessionStorage.getItem("print_config_set"+v)){
				params = JSON.parse(window.sessionStorage.getItem("print_config_set"+v))
			}
			return params;
		}
		// 查询url中的参数
		function getUrlParams() {
			var params = {};
			var url = decodeURI(location.search);
			var obj = {};
			if(url.indexOf("?") > -1){
				var str = url.split("?")[1];
				var strs =  str.split("&");
				for(var i = 0; i < strs.length;i++){
					params[strs[i].split("=")[0]] = strs[i].split("=")[1];
				}
			}
			return params;
		} 

		var urlParams = getUrlParams();
		var v = urlParams.v || '';
		var printParams = getPrintParams(v);
		var param = $.extend({}, printParams.gridConfig.postData, printParams.filter); 
		var validNames = [];
		var htmlText = "";
		var colNames = printParams.gridConfig.colNames;
		var colModel = printParams.gridConfig.colModel;

		//列数
		var colNums = printParams.colNums ? printParams.colNums : 16;

		// 有效的数据
		var validRows = [];
		var validRowsObj = {};

		//过滤下有效的数据
		for(var i=0; i<colModel.length;i++){
			var item = colModel[i];
			if(!colModel[i].hidden){
				validRowsObj[item.name] = item;
				validRows.push(item);
				validNames.push(colNames[i]);
			}
		}
		var showCell = validRows.length;
		// 根据有效的数据算出应该展示的扩展数据
		if(urlParams.cell && urlParams.cell.length < validRows.length) {
			showCell = urlParams.cell;
		}else if(validRows.length >= colNums){
			showCell = 10;
		}
		// 展示的扩展数据
		var expendFlag = validRows.length > showCell ? true : false;
		var expendHtml = "";

		for(var t = showCell; t < validRows.length; t++){
			var item = validRows[t];
			expendHtml = expendHtml + '<el-form-item label="' + validNames[t] + '"  class="expand-item"> <span>{{formatterValue(props, "'+ item.name+'")}}</span></el-form-item>';
		}
		if(expendHtml){
			expendHtml = `<el-table-column type="expand">
				<template slot-scope="props">
					<el-form label-position="left"  class="demo-table-expend">` + expendHtml +`</el-form>
				</template>
			 </el-table-column>`
		}
		// 展示的表格数据
		for(var i = 0; i< showCell; i++){
			var item = validRows[i];
			htmlText = htmlText + '<el-table-column prop="' + item.name+'" label="' + validNames[i] + '" ';
			if(item.formatter){
				htmlText = htmlText + ':formatter="formatter" '
			}
			if(item.width){
				htmlText = htmlText + 'width="'+item.width +'" '
			}
			htmlText = htmlText + '></el-table-column>'
		}
		var main = {
				template: '<el-table :data="tableData"  v-loading="loading" default-expand-all border style="width:100%">' + expendHtml + htmlText + '</el-table>',
				data() {
					return {
						tableData: [],
						loading: true,
					}
				},
				created: function() {
					var _this = this;
					 param[  "token"]=sGet("token");
					
					$.ajax({
						url: printParams.url,
							data:param,
						type: 'POST',
						dataType: 'JSON',
						success: function(data){
								var tableData = [];
								if(data.rows.length > 0){
									for(var i=0; i< data.rows.length; i++){
										var item = data.rows[i].cell;
										var querycolumn =  JSON.parse(param.querycolumn);
										var obj = {};
										for(var j = 0; j<querycolumn.length; j++){
											obj[querycolumn[j]] = item[j];
										}
										tableData.push(obj);
									}
								}
								_this.loading = false;
								_this.tableData = tableData;
						},
						error: function() {
			    			 	_this.loading = false;
							     _this.tableData = [];	 
			    			}
					})
							},
				methods: {
					formatter(row, column){
						if(column.id){
							var value = row[column.property] || '';
							var idArr = column.id.split("_");
							var index = idArr[idArr.length - 1];
							var item =  validRowsObj[column.property] || {};
							var valueObj = {};

							// select类型
							if(item.formatter && item.formatter === "select"  && item.editoptions && item.editoptions.value){
								 var arr = item.editoptions.value.split(";");
								 if(arr.length > 0){
									 for(var i = 0; i< arr.length; i++){
										 valueObj[arr[i].split(':')[0]] = arr[i].split(':')[1]
									 }
									
								 }
								 if(row[column.property]){
									value = valueObj[row[column.property]];
								 }
							// function类型的
							}else if(item.formatter){
								try{
									var formatFunc = eval('('+ item.formatter +')');
									value = formatFunc(row[column.property]);
								}catch(err){
									console.error(""+getLanguage("auto_2373")+"")
								}
							}
							return value;
						}
					},
					formatterValue(props, name){
						var item = validRowsObj[name];
						if(item && item.formatter){
							var property = props.row[name];
							var value = props.row[name];
							if(item.formatter === "select"  && item.editoptions && item.editoptions.value){
								var arr = item.editoptions.value.split(";");
								var valueObj = {};
								 if(arr.length > 0){
									 for(var i = 0; i< arr.length; i++){
										 valueObj[arr[i].split(':')[0]] = arr[i].split(':')[1]
									 }
									
								 }
								 if(property){
									value = valueObj[property];
								 }
							}else if(item.formatter){
								try{
									var formatFunc = eval('('+ item.formatter +')');
									value = formatFunc(property);
								}catch(err){
									console.error(""+getLanguage("auto_2373")+"")
								}
							}
							return value;
						}
						return props.row[name];							
					}
				}
			}	
			
			var Ctor = Vue.extend(main);
			new Ctor().$mount('#app')
	    $("#print").click(function () {
			printJS({
				printable:'printWraps',
				type: 'html',
				scanStyles: false,
				css: '/mainFrame/commonResource/js/element-ui/element-ui.css',
				headStyle: 'display: none',
				maxWidth: 3000,
				ignoreElements: ['ignoreDiv'],
			})
	    });
	    $("#close").click(function () {
	        window.close();
	    });
	   
    
	</script>
</body>
</html>
