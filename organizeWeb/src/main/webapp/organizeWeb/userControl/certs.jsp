<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<div id="selectCertsDlg" style="display:none;display:flex;"  >

	<div class="diF" id="selectCerts" style="height: 100%; overflow: hidden">
		<div>
			<table id="selectCertsTable"></table>
			<div id="selectCertsTable_nav"></div> 
		</div>
	</div>
	<div id="certDlg"  style="display: hidden;">
		<div style="display:flex;line-height:34px;height:34px;margin-top: 5px;">
			<table style="width: 100%">
				<tr>
					<td><spring:message code="z_0841"/></td>
					<td><spring:message code="4000_07"/></td>						
				</tr>
				<tr v-for="(item ,i) in files" :key="i">
					<td>{{item.name}}</td>
					<td>
						<span>
							<button  type="primary" class="btn btn-primary btn-small"
							   v-on:click="preview(item.url)" ><spring:message code="auto_803"/></button>
						</span>
						<span>
							<button type="button"  type="primary" class="btn btn-primary btn-small"
							  v-on:click="download(item.url)"><spring:message code="auto_1540"/></button>
						</span>
					</td>	
				</tr>
			</table>
		</div>
	</div>
</div>
<form></form>
<script type="text/javascript" language="javascript">
	var selectCertsDom={};
    $(function() {	 
		let g_empId = GetRequest()["id"];
        selectCertsDom = new Vue({
        		el: "#certDlg",
        		data: {
        			files: [],
        		},
        		methods: {
        			change: function(data){
        				this.data = Object.assign({}, data);
        			},
					preview:function(url){
						//预览
						window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
					},
					download:function(url){
						//下载 
						var alink = document.createElement('a');
						alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="+ url;
						document.body.appendChild(alink);
						alink.click();
						document.body.removeChild(alink); 
					},
        			resize: function(flag){
        				if(flag === "open"){
        					$("#selectCertsTable").setGridWidth(getClientWidth()/1.19 - 500)
        				}else{
        					$("#selectCertsTable").setGridWidth(getClientWidth()/1.19 - 300)
        				}        				
        			}
        		},
				created:function(){
					
				}

        	})

        $("#selectCertsTable").jqGrid({
        		url : '/mainFrame/Organize/selCerts',
                datatype : 'local',
                mtype : 'post',
				width : getClientWidth() - 30,
				height : getClientHeight() -271,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','name','code','type','validDay',"getDay","level","operation"]),
                    "idcolumn" : "id",
                },
                colNames : [
                        'id',
						'<spring:message code="z_0842"/>',
						'<spring:message code="x_0057"/>',
						'<spring:message code="z_0843"/>',
                        '<spring:message code="z_0844"/>',
						'<spring:message code="z_0845"/>',
						'<spring:message code="z_0846"/>',
						'<spring:message code="z_0847"/>'
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            editable : true,hidden:true
                        },
                        {
                            name : 'name',
                            width : 150,
                            editable : false
                        },{
                            name : 'code',
                            editable : false
                        },{
                            name : 'type',
                            editable : false,
                        },{
                            name : 'validDay',
                            editable : false
                        },
						{
                            name : 'getDay',
                            editable : false
                        },
						{
                            name : 'level',

                            editable : false
                        },
                        {
                            name : 'operation',
							formatter : function(cellvalue,options, rowObject) {
												
									var Fun = "onclick=checkCerts(this)";
									return "<button  type='button' class='btn btn-xs btn-primary ' " + Fun  + " rowid='"+rowObject[0]+"' ><spring:message code='z_0848'/></button>";
							},
                            editable : false
				}],
	            toolbar: [true, "top"],
				viewrecords : true,
				rowNum:10,
				multiselect: true,
				rowList:[10,20,30],
				pager : $("#selectCertsTable_nav"),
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
						
		$("#selectCertsTable").jqGrid('navGrid', "#selectCertsTable_nav", { //navbar options
			edit : false,
			add : false,
			search : false,
			del : false,
			refresh : true,
		});
		$("#certDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			height: 400,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : getLanguage('z_0848'),
			buttons : [
					{
						text : ""+getLanguage("0000_cancle")+"",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					}
			],
			close : function() {
				
			}
		});
		$('#selectCertsTable').jqGrid('hideCol', 'cb'); 
        $("#selectCertsTree").jstree("deselect_all", true);
        $("#selectCertsTree").jstree("refresh", -1);
        selectCertsDom.data = {};
		resizeGirdHeight("#selectCertsTable");	
        openSelecteCertsInnerReload({id:g_empId});
    })
	function checkCerts(target){
		//打开查看证书窗口
		debugger;
		formatAjaxToPromise({
			url: '/mainFrame/Organize/getCertsDetail',
			data: {id:$(target).attr("rowid"),token:sGet("token")},
			processData: true
		}).then((data)=>{
			//开启证书列表窗口
			if(!data||data.length==0){
				OpenMsgDlg(getLanguage('z_0849'));
				return;
			}
			for (let i = 0; i < data.files.length; i++) {
				const e = data.files[i];
				selectCertsDom.$set(selectCertsDom.files,i,data.files[i]);
				
			}
			$("#certDlg").dialog("open");
		})
	}
    function openSelecteCertsInnerReload(p){
		
		$('#selectCertsTable').jqGrid("clearGridData");
		$("#selectCertsTable").jqGrid('appendPostData', p);
		$("#selectCertsTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>