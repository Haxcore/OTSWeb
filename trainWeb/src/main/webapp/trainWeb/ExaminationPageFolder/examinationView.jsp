<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="viewDlg" style="padding-bottom: 0px">
	<iframe id="viewDlg_iframe" style="width: 100%; height: 99.3%" />
</div>

<script type="text/javascript">
	var g_openExaminationViewInner_IsInit = false;
	var params;
	function openExaminationViewInnerFunc_close()
	{
			$("#viewDlg").dialog("close");
	}
	function printPage(param){    
		//打开新窗口
		//var iframe = document.getElementById("viewDlg_iframe");
		//把获取的 局部div内容赋给body标签
		//iframe.contentWindow.print();
		var url='/mainFrame/trainWeb/userControl/printPage.jsp?paperId='
			+ param['id'] 
			+ "&parentId="+ param["parentId"] 
			+ "&rootId="+ param["rootId"] 
			+ "&readonly=1" 
			+ "&memid="+ param["memid"] 
			+ "&type=" + param["type"]
			+ "&pre=true"
		window.open(url, "_blank"); 
		
	

		return false; 
	}
	function openExaminationViewInnerFunc(param) {
		params=param;
		if (!g_openExaminationViewInner_IsInit) {
			g_openExaminationViewInner_IsInit = true;
			$("#viewDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				height : getClientHeight() - 200,
				width : getClientWidth() - 130,
				modal : true,
				appendTo : "form",
				resizable : true,
				//show: 'fade',
				////hide: 'fade',
				title : ""+getLanguage("auto_2324")+"",

				buttons : [ {
					text : "<spring:message code='0000_close'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {

						$("#viewDlg").dialog("close");

					}
				}, {
					text : ""+getLanguage("auto_841")+"",
					"class" : "btn btn-primary btn-minier",
					click : function() {

						//打印 格式化预览界面，加入新窗口。在新窗口中打印
						debugger;
						printPage(params);

					}
				} ],

				close : function() {
				},
				gridComplete : function() {

				},
			});/* $("#viewDlg").dialog */

		}

		$("#viewDlg_iframe")
				.attr(
						"src",
						"/mainFrame/trainWeb/class/examinationExam.jsp?closefun=openExaminationViewInnerFunc_close&paperId="
								+ param['id'] + "&parentId="
								+ param["parentId"] + "&rootId="
								
								+ param["rootId"] + "&readonly=1" + "&memid="
								+ param["memid"] + "&type=" + param["type"]+"&pre=true");
		$("#viewDlg").dialog("open");

	}
</script>
