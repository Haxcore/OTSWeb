<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!-- <%@ include file="../../commonResource/jsp/head.jsp"%> -->
<style>
	.loading-img{ 
		height: fit-content;
		width: fit-content;
		margin-top: 64px;
	}
	.erCode-img{ 
		height: 100%;
		width: 100%;
		margin-top: 0px;
	}
</style>
<div id="selectAppDlg" class="row-fluid">
	 
	<table class=""
		style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;"
		border="1" cellspacing="5">
		<tr>
			<td>
				<div style="display: flex;flex-direction: column;">
					<div style="width: 159px;height: 159px;background-color: #dddddd;float:left;margin: 0 auto;">
						<img src="/mainFrame/commonResource/js/showLoading/images/loading.gif" class="loading-img" style="background-repeat: no-repeat;	background-position: center center;" id="code_pic_img">
					</div>
					<div>Android</div>
				</div>
				
				
			</td>
			
		</tr>
	</table>
		 
 
</div>

<script type="text/javascript" language="javascript">

    var selectAppDlgCallBack = null;
	var g_openSelecteAppInner = false;

    function openSelecteAppInner(callBack) {
 
        selectAppDlgCallBack = callBack;
        
        if (!g_openSelecteAppInner) {
			g_openSelecteAppInner = true;
			
			$("#code_pic_img").attr("class", "loading-img");
			$("#code_pic_img").attr("src", "/mainFrame/commonResource/js/showLoading/images/loading.gif");

 		    PostRequest("/mainFrame/getLoalApkCode", function(ret) {
 				if (ret["result"] == "success") {
					if (ret.param && ret.param.erCode){
						$("#code_pic_img").attr("class","erCode-img");
						$("#code_pic_img").attr("src", ret.param.erCode);
					}
 				}else if (ret["result"] == "Failed") {
					if (ret.param && ret.param.param){
 						OpenMsgDlg( ret.param.param);
					}
 				}


			},{});
		
			
        	
			
			$("#selectAppDlg").dialog({
                autoOpen: false,
                title: "<spring:message code='z_0230'/>",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
         				{
                        	  text:"<spring:message code='3000_40'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 
        $("#selectAppDlg").dialog("open");
        return false;
    }
 
   
</script>
