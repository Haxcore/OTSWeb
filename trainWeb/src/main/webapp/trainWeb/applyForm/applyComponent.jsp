<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />  
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<style>
	.el-input__icon{
		line-height: 32px !important;
	}
</style>
<template id="apply_class_templete">
	
	<div class="container-fluid  form-horizontal filter-table-form" style="margin-top:5px">
		 <div  class="row-fluid form-group">
		     <rangefilter :data="data.ranges"></rangefilter>
		 </div>
		 <div class="diF">
		 		<div class="row-fluid form-group" style="flex:1">
					 <div class="col-md-3">
				        <div class="row-fluid ">
				            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1200"/>: </label>
						    <div class="col-md-8">
							    <input type="text" id="tablefilter_tableid"  class="col-md-12 filter_cell" v-model="data.applyid"/>
						    </div>
			        	</div>
			        </div>
			         <div class="col-md-3">
				        <div class="row-fluid">
				            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1515"/>: </label>
						    <div class="col-md-8">
						   		<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyStart" type="date" placeholder="<spring:message code='0000_starttime'/>" :picker-options="data.pickerOptions0"></el-date-picker>
								
							    <!-- <input type="text" id="tablefilter_tableinitstart"   placeholder="yyyy-MM-dd"  class="col-md-12 needtime filter_cell"  v-model="data.applyStart"/> -->
						    </div>
				        </div>
			        </div> 
			        <div class="col-md-3">
				        <div class="row-fluid">
				            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1516"/>: </label>
						    <div class="col-md-8">
						    	<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyEnd" type="date" placeholder="<spring:message code='auto_1989'/>" :picker-options="data.pickerOptions1"></el-date-picker>
							   <!--  <input type="text" id="tablefilter_tableinitend"  placeholder="yyyy-MM-dd" class="col-md-12 needtime filter_cell" v-model="data.applyEnd"/> -->
						    </div>
				        </div>
			        </div> 
			        <div class="col-md-3">
				        <div class="row-fluid">
				            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1517"/>: </label>
				
						    <div class="col-md-8">
							    <input type="text" id="tablefilter_initemploee"   class="col-md-12 filter_cell" v-model="data.creater"/>
						    </div>
				
				        </div>
			        </div>
			       
				</div>
				 <div class="" style="width: 200px">
					  <div class="btn-group pull-right"   >
					 
						  <button class="btn btn-primary   " id="query" @click="submit"><spring:message code="0000_query"/></button>
						 
						  <button class="btn btn-default   " id="clear" @click="clearlove"><spring:message code="0000_clear"/></button>
					  </div>
					</div>
		 </div>
</div>

</template>
<template id="apply_course_templete">

 <div  class="row-fluid form-group filter-table-form">
		     <rangefilter :data="data.ranges"></rangefilter>
		 </div>
		 <div class="diF">
		 	<div class="row-fluid form-group" style="flex:1">
			 <div class="col-md-3">
		        <div class="row-fluid ">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1200"/>: </label>
				    <div class="col-md-8">
					    <input type="text" id="tablefilter_tableid"  class="col-md-12 filter_cell" v-model="data.applyid"/>
				    </div>
	        	</div>
	        </div>
	         <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1515"/>: </label>
				    <div class="col-md-8">
				   		<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyStart" type="date" placeholder="<spring:message code='0000_starttime'/>" :picker-options="data.pickerOptions0"></el-date-picker>
						
					    <!-- <input type="text" id="tablefilter_tableinitstart"   placeholder="yyyy-MM-dd"  class="col-md-12 needtime filter_cell"  v-model="data.applyStart"/> -->
				    </div>
		        </div>
	        </div> 
	        <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1516"/>: </label>
				    <div class="col-md-8">
				    	<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyEnd" type="date" placeholder="<spring:message code='auto_1989'/>" :picker-options="data.pickerOptions1"></el-date-picker>
					   <!--  <input type="text" id="tablefilter_tableinitend"  placeholder="yyyy-MM-dd" class="col-md-12 needtime filter_cell" v-model="data.applyEnd"/> -->
				    </div>
		        </div>
	        </div> 
	        <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1517"/>: </label>
		
				    <div class="col-md-8">
					    <input type="text" id="tablefilter_initemploee"   class="col-md-12 filter_cell" v-model="data.creater"/>
				    </div>
		
		        </div>
	        </div>
	        
		</div>
		<div class="" style="width: 200px">
			  <div class="btn-group pull-right"   >
			 
				  <button class="btn btn-primary   " id="query" @click="submit"><spring:message code="0000_query"/></button>
				 
				  <button class="btn btn-default   " id="clear" @click="clearlove"><spring:message code="0000_clear"/></button>
			  </div>
			</div>
	 </div>
		 

</template>
<template id="apply_exam_templete">

 <div  class="row-fluid form-group filter-table-form">
		     <rangefilter :data="data.ranges"></rangefilter>
		 </div>
		 <div class="diF">
		 	 <div class="row-fluid form-group" style="flex:1">
				 <div class="col-md-3">
			        <div class="row-fluid ">
			            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1200"/>: </label>
					    <div class="col-md-8">
						    <input type="text" id="tablefilter_tableid"  class="col-md-12 filter_cell" v-model="data.applyid"/>
					    </div>
		        	</div>
		        </div>
		         <div class="col-md-3">
			        <div class="row-fluid">
			            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1515"/>: </label>
					    <div class="col-md-8">
					   		<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyStart" type="date" placeholder="<spring:message code='0000_starttime'/>" :picker-options="data.pickerOptions0"></el-date-picker>
							
						    <!-- <input type="text" id="tablefilter_tableinitstart"   placeholder="yyyy-MM-dd"  class="col-md-12 needtime filter_cell"  v-model="data.applyStart"/> -->
					    </div>
			        </div>
		        </div> 
		        <div class="col-md-3">
			        <div class="row-fluid">
			            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1516"/>: </label>
					    <div class="col-md-8">
					    	<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyEnd" type="date" placeholder="<spring:message code='auto_1989'/>" :picker-options="data.pickerOptions1"></el-date-picker>
						   <!--  <input type="text" id="tablefilter_tableinitend"  placeholder="yyyy-MM-dd" class="col-md-12 needtime filter_cell" v-model="data.applyEnd"/> -->
					    </div>
			        </div>
		        </div> 
		        <div class="col-md-3">
			        <div class="row-fluid">
			            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1517"/>: </label>
			
					    <div class="col-md-8">
						    <input type="text" id="tablefilter_initemploee"   class="col-md-12 filter_cell" v-model="data.creater"/>
					    </div>
			
			        </div>
		        </div>
		        
			</div>
			<div class="" style="width: 200px">
				  <div class="btn-group pull-right"   >
				 
					  <button class="btn btn-primary   " id="query" @click="submit"><spring:message code="0000_query"/></button>
					 
					  <button class="btn btn-default   " id="clear" @click="clearlove"><spring:message code="0000_clear"/></button>
				  </div>
				</div>
		 </div>
		 

</template>
<template id="apply_lecture_templete">

 <div  class="row-fluid form-group filter-table-form">
		     <rangefilter :data="data.ranges"></rangefilter>
		 </div>
		 <div class="diF">
		 	<div class="row-fluid form-group" style="flex: 1">
			 <div class="col-md-3">
		        <div class="row-fluid ">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1200"/>: </label>
				    <div class="col-md-8">
					    <input type="text" id="tablefilter_tableid"  class="col-md-12 filter_cell" v-model="data.applyid"/>
				    </div>
	        	</div>
	        </div>
	         <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1515"/>: </label>
				    <div class="col-md-8">
				   		<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyStart" type="date" placeholder="<spring:message code='0000_starttime'/>" :picker-options="data.pickerOptions0"></el-date-picker>
						
					    <!-- <input type="text" id="tablefilter_tableinitstart"   placeholder="yyyy-MM-dd"  class="col-md-12 needtime filter_cell"  v-model="data.applyStart"/> -->
				    </div>
		        </div>
	        </div> 
	        <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1516"/>: </label>
				    <div class="col-md-8">
				    	<el-date-picker value-format="yyyy-MM-dd" v-model="data.applyEnd" type="date" placeholder="<spring:message code='auto_1989'/>" :picker-options="data.pickerOptions1"></el-date-picker>
					   <!--  <input type="text" id="tablefilter_tableinitend"  placeholder="yyyy-MM-dd" class="col-md-12 needtime filter_cell" v-model="data.applyEnd"/> -->
				    </div>
		        </div>
	        </div> 
	        <div class="col-md-3">
		        <div class="row-fluid">
		            <label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1517"/>: </label>
		
				    <div class="col-md-8">
					    <input type="text" id="tablefilter_initemploee"   class="col-md-12 filter_cell" v-model="data.creater"/>
				    </div>
		
		        </div>
	        </div>
	        
		</div>
		<div class="" style="width: 200px">
			  <div class="btn-group pull-right"   >
			 
				  <button class="btn btn-primary   " id="query" @click="submit"><spring:message code="0000_query"/></button>
				 
				  <button class="btn btn-default   " id="clear" @click="clearlove"><spring:message code="0000_clear"/></button>
			  </div>
			</div>
		 </div>
		 

</template>
<template id="apply_range_state">
	<div class="container-fluid  form-horizontal " style="margin-top:5px">
	<div class="row-fluid form-group">
		 <div class="col-md-3">	 
		    <label class="control-label no-padding-right" for="form-field-1"> <spring:message code="auto_1177"/>: </label>
			<input type="radio" class="ace"  id="needtodo" name="tablefilter_range" value="1" v-model="data.picked" /><label for="needtodo" class="lbl"> <spring:message code="auto_1178"/></label>
			<input type="radio" class="ace" id="querytable" name="tablefilter_range" value="2" v-model="data.picked" /><label for="querytable" class="lbl"> <spring:message code="auto_1179"/></label>
		 </div>
		 <div v-if="data.picked=='1'" class="col-md-9 tablefilter_needtodo">	
		   <label class="control-label no-padding-right" for="form-field-1"> <spring:message code="auto_660"/>: </label>
		   <label><input   type="radio" class="ace" id="tablefilter_needtype_0" name="tablefilter_needtype" checked="checked" /><span class="lbl"> <spring:message code="4000_08"/></span></label>  
		 </div>
		  <div v-if="data.picked=='2'" class="col-md-9 tablefilter_querytable">	
		     <label class="control-label no-padding-right" for="form-field-1"> <spring:message code="auto_1180"/>: </label>
		       <label><input   type="radio" class="ace"  value=""  v-model="data.applyState" checked="checked" /><span class="lbl"> <spring:message code="4000_08"/></span></label>
			   <label><input   type="radio" class="ace"  value="0"  v-model="data.applyState"/><span class="lbl"> <spring:message code="auto_1181"/></span></label>
			   <label><input   type="radio" class="ace"  value="1"  v-model="data.applyState"/><span class="lbl"> <spring:message code="nopass"/></span></label>
			   <label><input   type="radio" class="ace"  value="3"  v-model="data.applyState"/><span class="lbl"> <spring:message code="delete"/></span></label>
			   <label><input   type="radio" class="ace"  value="2"  v-model="data.applyState"/><span class="lbl"> <spring:message code="OK"/></span></label>

		  </div>
	</div>
</div>
</template>
<script type="text/javascript">
var langStr = getLangCode();
if (langStr === "EN") {
	ELEMENT.locale(ELEMENT.lang.en);
}

Vue.component('rangefilter', {
	template : $('#apply_range_state').html(),
	props : {
		data:null
	},
	methods : {
		changeRange : function(e) {
			debugger;
			this.$emit('range-change', e);
		}
	}

});
 Vue.component('classfilter', {
		template : $('#apply_class_templete').html(),
		props : {
			data:{
				ranges:{},
				customFilters:{}
			}
		},
		methods : {
			submit : function(e) {
				if(this.data.applyStart && this.data.applyEnd && (this.data.applyStart >this.data.applyEnd)){
					this.$message.warning(''+getLanguage('auto_1519')+getLanguage('auto_2059'))
					return
				}
				this.$emit('submit',e);
			},
			clearlove : function(e) {
				this.$emit('clearlove',e);
			}
		}

 });
 Vue.component('coursefilter', {
		template : $('#apply_course_templete').html(),
		props : {
			data:{
				ranges:{},
				customFilters:{}
			}
		},
		methods : {
			submit : function(e) {
				this.$emit('submit',e);
			},
			clearlove : function(e) {
				this.$emit('clearlove',e);
			}
		}

});
 Vue.component('examfilter', {
		template : $('#apply_exam_templete').html(),
		props : {
			data:{
				ranges:{},
				customFilters:{}
			}
		},
		methods : {
			submit : function(e) {
				this.$emit('submit',e);
			},
			clearlove : function(e) {
				this.$emit('clearlove',e);
			}
		}

});
 Vue.component('lecturefilter', {
		template : $('#apply_lecture_templete').html(),
		props : {
			data:{
				ranges:{},
				customFilters:{}
			}
		},
		methods : {
			submit : function(e) {
				this.$emit('submit',e);
			},
			clearlove : function(e) {
				this.$emit('clearlove',e);
			}
		}

});

</script>
