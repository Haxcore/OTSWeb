<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@page import="com.supcon.commonResource.CommonHelper"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<title></title>
<!-- Tell the browser to be responsive to screen width -->
<meta content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no" name="viewport">
<!-- Bootstrap 3.3.7 -->
<script src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/theme/assets/js/bootstrap.js"></script>
<!-- Bootstrap 3.3.7 -->
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/font-awesome.css" />
<!-- page specific plugin styles -->
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/jquery-ui.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap-datepicker3.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/ui.jqgrid.css" />

<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap-datetimepicker.css" />


<!-- text fonts -->
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/ace-fonts.css" />
<!-- ace styles -->
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/ace.css"	 class="ace-main-stylesheet" id="main-ace-style" />
<link rel="stylesheet" href="/mainFrame/commonResource/js/jstree/themes/default/style.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/js/chart.js/Chart.css" />

<link rel="stylesheet" href="/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.css" />
 
 
<link rel="stylesheet" href="/mainFrame/commonResource/js/jqwidgets/styles/jqx.base.css" type="text/css" />

<link rel="stylesheet" href="/mainFrame/commonResource/js/jqwidgets/styles/jqx.light.css" type="text/css" />
             
<link rel="stylesheet" href="/mainFrame/commonResource/css/jquery.qtip.min.css" type="text/css" >           
<link rel="stylesheet" href="/mainFrame/commonResource/css/Global.css" />   
<link rel="stylesheet" href="/mainFrame/commonResource/css/score-search.css" />   

<script src="/mainFrame/commonResource/theme/assets/js/ace-extra.js"></script>
<script src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>"></script>



<script src="/mainFrame/commonResource/js/json/json2.js"></script>
<%
if (CommonHelper.requestLocalIsChinese((HttpServletRequest) request)) {%>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-cn.js"></script>
<%}else{%>	
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-en.js"></script>
<%}%>

<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/jquery.tablednd.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/js/jquery.jqGrid.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jquery.validate.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/grid.postext.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jquery-ui.js"></script>
<script src="/mainFrame/commonResource/js/jstree/jquery.jstree.js"></script>
<script src="/mainFrame/commonResource/js/chart.js/Chart.min.js"></script>
<script src="/mainFrame/commonResource/js/chart.js/utils.js"></script>

<script src="/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.js"></script>


<script src="/mainFrame/commonResource/js/vue.js?v=<%%>"></script>


<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-timepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/moment.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/locales/dateTimePicker.zh-CN.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datetimepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/locales/bootstrap-datepicker.zh-CN.js"></script>
		
 
 <script type="text/javascript"   src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"  ></script>
 	<script   type="text/javascript" charset="utf-8" src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script>
 
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
 <script type="text/javascript"   src="/mainFrame/commonResource/js/tinymce/tinymce.min.js"  ></script>
 
 <script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxcore.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxbuttons.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxscrollbar.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxlistbox.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxdropdownlist.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxcombobox.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxinput.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxmenu.js"></script>

<script type="text/javascript" src="/mainFrame/commonResource/js/jquery.qtip.min.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TableSelectMode.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TextInput.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/ScoreSearch.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/polyfill/promise-polyfill.js"></script>
</head>
<body>
</body>
<script type="text/javascript">
initrule();
</script>
</html>