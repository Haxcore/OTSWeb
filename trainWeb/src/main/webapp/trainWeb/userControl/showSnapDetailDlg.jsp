<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 <div id="showSnapDetailDlg" style="display:none;display:flex">
	<div id="showSnapDetailDlgDetail" style="width: 100%;">
		<div style="display:flex;line-height:34px;height:34px;margin-top: 5px;">
			<table style="width: 100%">
				<tr>
					<td><spring:message code="4000_15" /></td>
					<td><spring:message code="auto_830" /></td>
					<td><spring:message code="auto_2257" /></td>		
					<td><spring:message code="4000_07" /></td>					
				</tr>
				<tr v-for="(item ,i) in data" :key="i">
					<td>{{i+1}}</td>
					<td><img :src="item.preViewPath" class="head-pic" style="width:125px;height:125px;" /></td>
					<td>{{item.createtime}}</td>
					<td>
						<span>
							<button type='button' class="btn btn-primary " v-on:click="previewAttach(item.filePath)">
								<spring:message code="auto_803" />
							</button>
						</span>
						<!-- <span >
							<el-button slot="trigger" size="small" type="primary" plain	
							  v-on:click="downloadAttach(item.sourceUrl)"><spring:message code='auto_1540'/></el-button>
						</span> -->

					</td>	
				</tr>


			</table>
		</div>
	</div>
</div>


<script type="text/javascript" language="javascript">

    var showSnapDetailDlgCallBack = null;
	var g_snapDetailDlgInner = false;
 	var g_snapDetailDlgInner_param=null;
 
	var dlgVue;

    function showSnapDetailDlgInner(callBack,param) {
    	g_snapDetailDlgInner_param = param;
		showSnapDetailDlgCallBack = callBack;
		
        if (!g_snapDetailDlgInner) {
			g_snapDetailDlgInner = true;  
			
			
			dlgVue=new Vue({
					el:"#showSnapDetailDlgDetail",
					data:function(e){
						return{
							data:[],
  						}
					},
					methods: {
					    previewAttach:function(target) { 
							var url = escape(target);    
			                window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
						
						},
						downloadAttach:function(target) {	
							var url = target;    
							var alink = document.createElement('a');
							alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="+ url;
							document.body.appendChild(alink);
							alink.click();
							document.body.removeChild(alink); 

					    },
					 },
					 		 
			});
	
			$("#showSnapDetailDlg").dialog({
                autoOpen: false,
				width: getClientWidth()/2,
				height: getClientHeight()/1.5,
                title: getLanguage('z_0439'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
								

								if(showSnapDetailDlgCallBack){
									showSnapDetailDlgCallBack();
								}

								$("#showSnapDetailDlg").dialog("close");

				             }
                        }
                    ],/* 按钮 */
                close: function () {
					$("#showSnapDetailDlg").dialog("close");
                }
            });
		}
debugger
		dlgVue.data= g_snapDetailDlgInner_param; 	

		$("#showSnapDetailDlg").dialog("open");
        return false;
	} 
</script>
