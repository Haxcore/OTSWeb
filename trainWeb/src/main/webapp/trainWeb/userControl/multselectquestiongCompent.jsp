
<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<script type="text/javascript" language="javascript">
	InitSelectquestion();
</script>

<template id="multselectquestionTemplate">
	<div>
		<selectquestion :data=data :pagetag=pagetag> </selectquestion>
		<div class="row  " style="display:none">
			<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2579"/>:</label>
			<div class="col-md-8"> 
				<spring:message code="auto_2580"/>:	<input type="text"   class="filter_cell"  v-model='data.minitems' /><spring:message code="auto_1372"/>
				 <spring:message code="auto_2766"/><spring:message code="z_0001"/><input type="text"   class="filter_cell"  v-model='data.maxitems' /><spring:message code="auto_1372"/>
			</div>
		</div>
	</div>
</template>
	
<script type="text/javascript">
	var g_InitmultiSelectquestion = false;
	function InitmultSelectquestionInner(){
		if(!g_InitmultiSelectquestion){
			g_InitmultiSelectquestion = true;
			Vue.component('multselectquestion'/*名字不能有大寫*/, { 
				template : $('#multselectquestionTemplate').html(),
				props : {
					data :null,
					pagetag: {
						type: String,
						default: "question", 
					}
				},
				methods:{
					addItem:function(e){
						if(IsNull(this.data.items)){
							this.data.items = [];
						 }
						this.data.items.push({
							"no":String.fromCharCode(65+ this.data.items.length), 
							"title":"", 
							"id":guidGenerator()
						});
						this.data.items.push({
							"no":   String.fromCharCode(65+ this.data.items.length    ), 
							"title":"",
							"id":guidGenerator()
						});
					},
					deleteItem:function(e){	
						var itemLength=this.data.items.length;
						if(itemLength>0){
							for(var i=itemLength-1;i>=0;i--){
								if(this.data.items[i]["id"]==e.target.id){
									this.data.items.splice(i,1);
								}
							}
						}
					}
				}
			
			});
		}
	}
	</script>
	
