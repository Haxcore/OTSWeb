<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>


<div id="perViewQuestionDlg" style="display: none">
 
 <script type="text/javascript">
				InitQuestionExam()  
			</script>
			
	<div id="perViewQuestionCompent" v-if="show">
 
		 <component :is=data.questiontype :no=1 :data=data></component>
	</div>
	
	
		<script type="text/javascript">
		var g_readonly = true;
		var	 g_OpenPerViewQuestionnDlgInner_vue= null;
		var g_OpenPerViewQuestionnDlgInner = false;
		function OpenPerViewQuestionnDlgInner(  param) {
			
			
			if(!g_OpenPerViewQuestionnDlgInner)
				{

				g_OpenPerViewQuestionnDlgInner  = true;
				
				 
				g_OpenPerViewQuestionnDlgInner_vue = new Vue({
					el : '#perViewQuestionCompent',
					data(){  
						return	{
							"data": {  
							
							},
							show: true
						};
					
					},
					watch:{
						data(newVal, oldVal) {
							if(newVal.id !== oldVal.id){
								this.show = false;
								this.$nextTick(()=>{
									this.show = true;
								})
							}
						}
					}

				});
				
			 
				$("#perViewQuestionDlg").dialog({

					autoOpen : false,
					width : 800,
					title : ""+getLanguage("auto_803")+"",
				 
					modal : true,
					appendTo : "form",
					draggable : true,
					resizeable : true,
					 
					buttons : [

					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							
							 	$(this).dialog("close");
						}
					}, {
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					}

					],
					close : function() {

					}
				});
				}
			
			PostRequest("/mainFrame/trainWeb/selectQuestionJsonDataById",
					function(ret) {
			 
				
			 
				console.log({"data":ret});
				g_OpenPerViewQuestionnDlgInner_vue.data =  Object.assign({}, ret) ;
				$("#perViewQuestionDlg").dialog("open");
			}
			,
			{
				"id":param["id"],
				"fortype":param["type"]
			}
			
			 
			 );
			
			
		}
		
		</script>
</div>
