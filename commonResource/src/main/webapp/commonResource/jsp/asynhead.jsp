<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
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

<link rel="stylesheet" href="/mainFrame/commonResource/css/Global.css" />  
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
             
             <!-- 

<script src="/mainFrame/commonResource/theme/assets/js/ace-extra.js"></script>
<script src="/mainFrame/commonResource/js/common.js"></script>
<script src="/mainFrame/commonResource/js/json/json2.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-en.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/jquery.tablednd.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/js/jquery.jqGrid.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jquery.validate.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/grid.postext.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jquery-ui.js"></script>
<script src="/mainFrame/commonResource/js/jstree/jquery.jstree.js"></script>
<script src="/mainFrame/commonResource/js/chart.js/Chart.min.js"></script>
<script src="/mainFrame/commonResource/js/chart.js/utils.js"></script>

<script src="/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.js"></script>


<script src="/mainFrame/commonResource/js/vue.js"></script>


<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-timepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/locales/bootstrap-datepicker.zh-CN.js"></script>
		
 
 
 <script type="text/javascript"   src="/mainFrame/commonResource/js/tinymce/tinymce.min.js"  ></script>
 
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>

 
 <script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxcore.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxbuttons.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxscrollbar.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxlistbox.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxdropdownlist.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxcombobox.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxinput.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/jqwidgets/jqxmenu.js"></script> -->
<script type="text/javascript" src="/mainFrame/commonResource/js/LAB.src.js"></script>

</head>
<body>
</body>
<script type="text/javascript">
 

$LAB.script("/mainFrame/commonResource/theme/assets/js/jquery-ui.js").wait()
.script("/mainFrame/commonResource/theme/assets/js/jquery.validate.js").wait()
.script("/mainFrame/commonResource/theme/assets/js/ace-extra.js")

.script("/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>")

.script("/mainFrame/commonResource/js/json/json2.js")
.script("/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-cn.js")

.script("/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/jquery.tablednd.js")
.script("/mainFrame/commonResource/theme/assets/js/jqGrid/js/jquery.jqGrid.js")

.script("/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/grid.postext.js")

.script("/mainFrame/commonResource/js/jstree/jquery.jstree.js")
.script("/mainFrame/commonResource/js/chart.js/Chart.min.js")
.script("/mainFrame/commonResource/js/chart.js/utils.js")
.script("/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.js")
.script("/mainFrame/commonResource/js/vue.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datepicker.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-timepicker.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/moment.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/locales/dateTimePicker.zh-CN.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datetimepicker.js")
.script("/mainFrame/commonResource/theme/assets/js/date-time/locales/bootstrap-datepicker.zh-CN.js")
.script("/mainFrame/commonResource/js/tinymce/tinymce.min.js")
.script("/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>")
.script("/mainFrame/commonResource/js/jqwidgets/jqxcore.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxbuttons.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxscrollbar.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxlistbox.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxdropdownlist.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxcombobox.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxinput.js")
.script("/mainFrame/commonResource/js/jqwidgets/jqxmenu.js")
.script("/mainFrame/commonResource/js/tinymce/tinymce.min.js")
 
 .script("/mainFrame/commonResource/js/jquery.qtip.min.js")
 
.script("/mainFrame/commonResource/js/kindeditor/kindeditor-all.js")
.script("/mainFrame/commonResource/js/vueComponent/TableSelectMode.js")
.wait()
.script("/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js")

.wait(function () {
	(function() {
		var lang = getLangCode();
		if(lang && lang.toLocaleLowerCase() === "en"){
			asyncLoadJS("/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-en.js");
		}else
			{
			 
			asyncLoadJS("/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-cn.js");
			}
	})()
    initrule();
    //设置定时器，防止线程顺序错误，保证脚本函数的调用，
	var timer=setInterval(()=>{
		if(typeof(g_docReady) != 'undefined' && g_docReady != null)
		{
			g_docReady();
			clearInterval(timer);
		}	
	},100);
	});
 
	//var g_docReady = null;
	
</script>
</html>