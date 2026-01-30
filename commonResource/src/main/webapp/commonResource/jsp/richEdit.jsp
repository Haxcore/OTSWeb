<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html style="margin: 0px; padding: 0px">
<head style="margin:0px;padding:0px">
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body style="margin: 0px; padding: 0px; overflow: hidden;">
	<!-- Bootstrap 3.3.7 -->
	
	<style>
		.ke-icon-answer {
			background: url('./../js/kindeditor/themes/default/tiankongti.svg');
			width: 16px;
			height: 16px;
	
		}
	
		.ke-icon-answerlist {
			background: url('./../js/kindeditor/themes/default/liebiao.svg');
			width: 16px;
			height: 16px;
	
		}
	
		.ke-icon-answerCheckBox {
			background: url('./../js/kindeditor/themes/default/checkBoxList.svg');
			width: 16px;
			height: 16px;
	
		}
		.ke-icon-video {
			background: url('./../js/kindeditor/themes/common/media.gif');
			width: 16px;
			height: 16px;
	
		}
		.ke-icon-clearall {
			background: url('./../js/kindeditor/themes/common/clearall.svg');
			width: 16px;
			height: 16px;
		}
		.ke-icon-delvideo{
			background: url('./../js/kindeditor/themes/common/delvideo.svg');
			background-size: 100%;
			width: 16px;
			height: 16px;
		}
	</style>
	<script src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>
	<script src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"></script>
<!-- 	<script type="text/javascript" charset="utf-8"
		src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script> -->
	<script type="text/javascript"   src="/mainFrame/commonResource/js/clipboard.js"  ></script>


	<textarea id="content" style="width: 100%; height: 100%"></textarea>

	<script type="text/javascript" language="javascript">
		function getContent() {
			var temp = g_content_Edit.html();
			try {
				var t = $(temp);
			} catch (err) {
				temp = "<div>" + temp + "</div>";
			}
			return temp;
		}
		function setHtml(param) {
			g_content_Edit.html(param);
		}
		function init(height) {
			$("#content").height(height);
			KindEditor.remove("#content");
			var lan=navigator.language;
			var plg="";
			if(lan == 'zh-CN' || lan == 'zh-cn'){
				plg='zh-CN';
			}else{
				plg='en';
			}
			g_content_Edit = KindEditor.create("#content", {
				/* langType:plg, */
				allowFileManager : true,
				filterMode : false,
				allowPreviewEmoticons:true,
				allowImageUpload:true,
				height: 460,
				resizeType: 0,
				uploadJson:'/mainFrame/uploadFile', 
				items : [ 'source', '|', 'undo', 'redo', '|', 'preview',
						'print', 'code', 'cut', 'copy', 'paste',
						'plainpaste', 'wordpaste', '|', 'justifyleft',
						'justifycenter', 'justifyright', 'justifyfull',
						'insertorderedlist', 'insertunorderedlist', 'indent',
						'outdent', 'subscript', 'superscript', 'clearhtml',
						'quickformat', 'selectall', '|', 'fullscreen', '/',
						'formatblock', 'fontname', 'fontsize', '|',
						'forecolor', 'hilitecolor', 'bold', 'italic',
						'underline', 'strikethrough', 'lineheight',
						'removeformat', '|', 'table', 'hr', 'emoticons','image',
						'pagebreak', 'anchor', 'link', 'unlink',
						'answer','answerlist' ,'answerCheckBox','video','delvideo','clearall']
			});

		}

		$(function() {

		});
	</script>
</body>
</html>