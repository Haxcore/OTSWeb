
<%@ page language="java" contentType="text/html; charset=utf-8"
pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
	.questionCont img{
		max-width: 100%;
		max-height: 500px;
	}
	.questionCont video{
		max-width: 100%;
		max-height: 500px;
	}
</style>

<template id="questionGroupTemplate">
<div style="padding: 20px; padding-top:40px;padding-bottom:40px; border-bottom: 1px solid #dcdfe6;" v-if="show">
	<span style="font-weight:700;font-size:16px">{{showTitle}}</span>
	<span style="font-weight:400;font-size:16px">{{calcExaminationQuestionDesc}}<span>
</div>
</template>

<template id="selectquestionExamTemplate">
<div  :class = "data.fortype=='questionnaire' ? 'exam_com_wrap questionnaireClass' : 'exam_com_wrap ' "  style="padding: 20px">
	
	<div class="diF" v-bind:id='data.id'>
		<div class="questionCode">
			<div><span>{{no}}<span v-if="data.fortype!='questionnaire'">({{data.score}} <spring:message code="auto_1790"/>):</span></span></div>
			<div class="questionTypeTag" v-if="data.fortype=='questionnaire' || !group">
				<span class="questiontype"> <spring:message code="4000_22"/> </span>
			</div>
		</div>
		<div class="questionCont">
			<div>
				<span v-html="data.title"></span>
			</div>
			<ul  class="" style="margin-top: 20px">
				<li v-for="(item ,i) in data.items" class="diF" style="margin-top: 20px">
					<div  :class="hasselect(item.id) ?'optionorder optionorderActive':' optionorder '"  :key="i" v-on:click="select"  v-bind:id='item.id' v-bind:code='data.code' style="margin-top: 0px" > 
						{{item.no}}
					</div>
					<div>{{item.title}}</div>
				</li>
				
			</ul>
			<div v-if="isResultViewModel" style="padding-top: 20px;clear:both">
				<div class="">
					<div  v-if="canlookscore === '1'">
						<div v-if="data.isRight" style="color: #2E8B57">
							<spring:message code="auto_2542"/>
						</div>
						<div v-if="!data.isRight">
							<p style="color:red"><spring:message code="auto_2543"/>:{{data.errormsg }}</p>
							<p v-if=" canlookanswer === '1'"><spring:message code="auto_2544"/> {{data.rightIndex}}</p>
						</div>
					</div>
				</div> 
			</div>	
		</div>
	</div>
</template>



<template id="judgequestionexamTemplate">
<div :class = "data.fortype=='questionnaire' ? 'exam_com_wrap questionnaireClass' : 'exam_com_wrap ' " style="padding: 20px">
	
	<div class="diF" v-bind:id='data.id'>
		<div class="questionCode">
			<div>{{no}}<span v-if="data.fortype!='questionnaire'">({{data.score}} <spring:message code="auto_1790"/>):</span></div>
			<div class="questionTypeTag"  v-if="data.fortype=='questionnaire' || !group">
				<span class="questiontype"> <spring:message code="4000_judgeQuetion"/> </span>
			</div>
		</div>
		<div class="questionCont" v-bind:id='data.id'>
			<div>
				<span v-html="data.title"></span>
			</div>
			<div class="control-group">
				 <div class="radio">
					<label>
						<input  v-bind:name='data.id'  @change='update($event)' type="radio" value="1" :disabled="isradonly()"  v-model="data.state"  class="ace" />
						<span class="lbl"> <spring:message code="4000_true"/></span>
					</label>
				</div>
				<div class="radio">
					<label>
						<input v-bind:name='data.id' @change='update($event)' type="radio"  value="0" :disabled="isradonly()"  v-model="data.state" class="ace" />
						<span class="lbl"> <spring:message code="4000_false"/></span>
					</label>
				</div>
			 </div>
		 	<div v-if="isResultViewModel" style="padding-top: 20px;clear:both">
				<div class="" v-if="canlookscore === '1'"	 >
					<div class="">
						<div v-if="data.isRight" style="color: #2E8B57">
							<spring:message code="auto_2542"/>
						</div>
						<div v-if="!data.isRight">
							<p style="color:red">
								<spring:message code="auto_2543"/>:{{data.errormsg }}
							</p>
							<p v-if=" canlookanswer === '1'">
								<spring:message code="auto_2544"/> {{data.rightIndex}}
							</p>
						</div>
					</div>
				</div> 
			</div>
		</div>
	</div>

</div>
</template>




<template id="mulselectquestionExamTemplate">
<div  :class = "data.fortype=='questionnaire' ? 'exam_com_wrap mulselect questionnaireClass' : 'exam_com_wrap mulselect' "  style="padding: 20px"> 
	
	<div class="diF" v-bind:id='data.id'>
		<div class="questionCode">
			<div>{{no}}<span v-if="data.fortype!='questionnaire'">({{data.score}} <spring:message code="auto_1790"/>):</span></div>
			<div class="questionTypeTag" v-if="data.fortype=='questionnaire' || !group ">
				<span class="questiontype"> <spring:message code="4000_23"/> </span>
			</div>
		</div>
		<div class="questionCont ">
			<div>
				<span v-html="data.title"></span>
			</div>
			<ul class="" style="margin-top: 20px">
				<li v-for="(item ,i) in data.items" class="diF" style="margin-top: 20px">
					<div  :class="hasselect(item.id) ?'optionorder optionorderActive':' optionorder '" v-on:click="select" v-bind:id='item.id' > 
						{{item.no}}
					</div>
					<div>{{item.title}}</div>
				</li>
			</ul>
			<div v-if="isResultViewModel" style="padding-top: 20px;clear:both">
				<div class="" 	>
					<div v-if="canlookscore === '1'">
						<div v-if="data.isRight&&!data.isPartRight" style="color: #2E8B57">
							<spring:message code="auto_2542"/>
						</div>
						<div v-if="!data.isRight && !data.isPartRight">
							<p style="color:red">
								<spring:message code="auto_2543"/>:{{data.errormsg }}
							</p>
							<p v-if="canlookanswer === '1'">
								<spring:message code="auto_2544"/> {{data.rightIndex}}
							</p>
						</div> 
						<div v-if="data.isPartRight" style="color: #2E8B57">
							<p style="color:rgb(255, 162, 0)">
								<spring:message code="auto_2543"/>:{{data.errormsg }}
							</p>
							<p style="color:rgb(255, 162, 0)">
								<spring:message code="auto_2024"/>:({{data.partScore}} <spring:message code="auto_1790"/>)
							</p>
							<p v-if="canlookanswer === '1'">
								<spring:message code="auto_2544"/> {{data.rightIndex}}
							</p>
						</div>
					</div>
				</div> 
			</div>
		</div>
	</div>

</div>
</template>

<template id="questionblockTemplate">
<div :class = "data.fortype=='questionnaire' ? 'exam_com_wrap mulselect questionnaireClass' : 'exam_com_wrap mulselect ' "  style="padding: 20px"> 
	<div class="col-md-11" v-bind:id='data.id'>
		<div class="row">
			<div class="col-md-12 ">
				<div class="row">
					<div class="col-md-11 "><span style="font-weight:700;font-size:16px">{{data.title}}</span></div>
				</div>
			</div>
		</div>
	</div>
</div>
</template>

<template id="answersheetTemplate">
<div v-if="canlookscore === '1' || from ==='report'">  
	<div class="row ">
		<h3 class="questionExamName" style="margin-left: 4px">&nbsp;&nbsp;<spring:message code="auto_2545"/></h3>
	</div>
	<div class="row question_list_content" style="margin-left:0px;margin-right:0px">
		<ul v-if="!isResultViewModel" style="list-style: none; padding-bottom: 10px;">
			<li v-if="item.no != 0  && (  item.canshow !==false) " v-for="(item ,i) in data"
				:class=" !hasselect(item) ?'question_index':' question_index optionorderActive'" @click="clickItem(i,item.id)"  :title="item.questiondesc">
		 {{item.no}}</li>
		</ul>
		<ul v-if="isResultViewModel" style="list-style: none; padding-bottom: 10px;">
		
			<li v-if="item.no != 0 && ( item.canshow !==false)  " v-for="(item ,i) in data" :title="item.questiondesc" @click="clickItem(i,item.id)" 
				:class="pre !=null ?'question_index':!hasselect(item)?item.fortype!='questionnaire'?
				iscorrect(item.isRight)?!isPartRight(item.isPartRight)?'question_index optionorderActive' :'partActive question_index':'e-error question_index':'question_index':
				iscorrect(item.isRight)?!isPartRight(item.isPartRight)?'question_index optionorderActive' :'partActive question_index':item.fortype=='questionnaire'?'question_index optionorderActive':'e-error question_index'">
		 {{item.no}}</li>
		</ul>
	</div>
	<div class="row">
		<div class="col-md-12 text-center">
			<button  type='button' @click="sub" v-if="!isResultViewModel" class="btn btn-primary"><spring:message code="submit"/></button>
		</div>
	</div>
</div>
</template>


<template id="fillquestionexamTemplate" >
<div>
</div>
</template>


<template id="essayquestionexamTemplate">
<div>
</div>
</template>


<template id="essayquestionexamTemplate_mark">
<div class="" v-if="canlookscore === '1'"  >
	<div class="">
		<div class="" v-if="canlookanswer === '1'">
			<div class=""><spring:message code="auto_1837"/>:</div>
		</div>
		<div class="" v-if="canlookanswer === '1'">
			<div class="">
				 <textarea  style="width:100%;height:90px;" readonly = 'readonly'  v-model="data.analyze"></textarea>
			 </div>
		 </div>			 
		 <p>
			 <spring:message code="auto_1170"/>:<input readOnly type="text" v-model="data.allscore"></input>
		 </p> 
		 <p v-if="!openai">
			 <spring:message code="auto_2024"/>:<input type="number" :readonly="data.readonly?'readonly':null"  v-model="data.getscore"></input>
		 </p>
		 <p v-if="openai">
			<spring:message code="y_0262"/>:<input type="number" readonly  v-model="data.getAiScore"></input>
		</p>
		  <p v-if="openai">
			 <spring:message code="y_0261"/>:<input type="number" :readonly="data.readonly?'readonly':null"  v-model="data.getscore"></input>
		 </p>
		 <div> 
			 <p><spring:message code="auto_2107"/>:</p>
			 <p>
				 
				 <textarea style="width:100%;height:90px;" :readonly="data.readonly?'readonly':null" v-model="data.comment"></textarea>
			 </p>
		 </div>			 
	</div>					 
</div>
</template>


<script type="text/javascript">
var g_InitQuestionExamInner = false;
 
 


 var component = null;
 var component_2 = null;
 var g_componentmap = new Map();
 var g_componentParentmap = new Map();
 var MyComponent_test = null ;
 var MyComponent_test_data = null ;
function InitQuestionExamInner_fillquestionexam() { 
	Vue.component('fillquestionexam'/*名字不能有大寫*/, {
		template : $('#fillquestionexamTemplate').html(),
		props : {
			data : null,
			no : null,
			canlookanswer: {
				type: String,
				default: '1',
			},
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		data: function() {
			return {
				answerDomList: [],
				showRefCodeMap: {}
			}
		},
		methods: {  
			getStateValue: function(){
			  var _this = this;
			  var codeArr = [];
			  var arr = this.answerDomList;
			  if(_this.data.myanswerAry){
				  for(var i = 0; i <arr.length; i++){
					  var obj = {};
					  obj.code = _this.data.code+"."+arr.eq(i).attr("code");
					  obj.value = _this.data.myanswerAry[i].myanswer;
					  codeArr.push(obj)
				  }
			  }
			  return codeArr;
		  },
		  matchValue(value1, value2) {
			    var res = false;
			    if(!value1 || !value2){
			    	return res;
			    }
			    if(Array.isArray(value1) || Array.isArray(value2)){
			    	var arr1 = Array.isArray(value1) ? value1 : value1.split(";");
			    	var arr2 = Array.isArray(value2) ? value2 : value2.split(";");
			    	if(compareArray(arr1, arr2)){
			    		res = true;
			    	}
			    }else if(value1 === value2){
			    	res = true;
			    }
			    return res;
		   },
		   refCellChange:function(e){
				  var that  = this; 
				   // 处理多个显示条件的情景
				   if(that.data.refShowList && that.data.refShowList.length > 0){
					   that.showRefCodeMap[e["code"]] = e["value"];
					   var canShowFlag = false;
					   that.data.refShowList.forEach(function(item, i){
						   if(canShowFlag === false){
							   var value =  that.showRefCodeMap[item.showRefCode]
							    if(that.showRefCodeMap[item.showRefCode] && that.showRefCodeMap[item.showRefCode] === item.showRefValue){
							    	canShowFlag =  true
							    }else if(that.showRefCodeMap[item.showRefCode] && value && (item.showRefCode.indexOf(".") > -1)){
							    	// 填空题目关联，判断逻辑不同
							    	canShowFlag = true;
							    	var arr = Array.isArray(value) ? value : value.split(";");
							    	var brr = item.showRefValue.split(";");
							    	if(!compareArray(arr, brr)){
							    		canShowFlag =  false
							    	}
							    }else if(that.showRefCodeMap[item.showRefCode] && value && Array.isArray(value)) {
							    	// 多选题
							    	canShowFlag = true;
							    	var arr = value;
							    	var brr = item.showRefValue.split(";");
							    	if(!compareArray(arr, brr)){
							    		canShowFlag =  false
							    	}
							    }
						   }   
					   })
					   if(canShowFlag !== g_componentParentmap[that.id].data.canshow){
						   Vue.set(g_componentParentmap[that.id].data , "canshow", canShowFlag);
						   that.$parent.changeShow && that.$parent.changeShow(that.data, canShowFlag);
					   }
				   }
				   this.answerDomList.each(function(i,v){
					   {
						   if(isJSON( $(v).attr("defaultshow"))){
								   $.each(eval($(v).attr("defaultshow")), function(ii,vv){
									   var refCode = vv["refCode"]; 			
									   if(refCode.split(".").length == 2){
										   var temp = refCode.split(".");
										   if(temp[0] == "this"){
											   temp[0] = that.data.code;
										   }
										   refCode = temp.join(".");
									   }
									   if(refCode == e["code"]){
										   if(that.matchValue(vv["refValue"],  e["value"])){
											   $.each(g_componentParentmap[that.id].data.items, function(jj,tt){	
												   if(tt["id"] == $(v).attr("id")){
													   if($(v).hasClass("answerCheckBoxplugin") ){
														   if(IsNull(tt["time"] )){
																Vue.set(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))], "time" , (new Date()).getTime()  );
															}
														   if(IsNull(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))].value))
															   { 
															Vue.set(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))], "value" ,vv["value"].split(";") );
															g_componentmap[that.id].updateState();
															   }
													   }
														 if($(v).hasClass("answerplugin")||$(v).hasClass("answerlistplugin")){  
															 
															if(IsNull(tt["time"] )){
																
																Vue.set(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))], "time" , (new Date()).getTime()  );
															}
															if(IsNull(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))].value))
																{ 
															Vue.set(g_componentmap[that.id].data.items[parseInt( $(v).attr("index"))], "value" ,vv["value"] );
															g_componentmap[that.id].updateState(); 
																}
														 }							   							
												   }
											   });
										   }
									   }
								   });
						   }
					   }
				   });			 
			   }
		},	  
		mounted: function() {  	 
			  this.$el.appendChild(g_componentmap[this.id].$el); 
		}, 
		watch:{
			data:{
				handler: function  (newVal, oldVal) {
					if(newVal.myanswerAry && g_componentmap[newVal.id]){
						if( JSON.stringify(newVal.myanswerAry) !== JSON.stringify(g_componentmap[newVal.id].data.myanswerAry) 
								|| (newVal.myscore !==  g_componentmap[newVal.id].data.myscore)
						){
							var newData = Object.assign({},g_componentmap[newVal.id].data );
							newData.myanswerAry = newVal.myanswerAry;
							newData.myscore = newVal.myscore;
							newData.haschange = newVal.haschange;
							newData.error = newVal.error;
							newData.canshow = newVal.canshow;
							g_componentmap[newVal.id].data = Object.assign({}, newData);
						}			
					}else if(g_componentmap[newVal.id]) {
						if(JSON.stringify(newVal) !== JSON.stringify(g_componentmap[newVal.id].data) ){
							g_componentmap[newVal.id].data = Object.assign({}, newVal);
						}
					}
				},
				deep: true
			}
		},
		 created:function(){  	
			 
			 this.id  =this.data.id;
			 var $this = this;
			 var obj = "";
			 var preTag = "";
			// 判断是否是预览模式 并且是隐藏题目，要在题目上加上tag
			if(this.data.refShowList && this.data.refShowList.length > 0 && this.pre){
				preTag = '<span style="color: red">'+getLanguage('auto_2546')+'</span>'
			}	
			 var answerDetail = `<div v-if="isResultViewModel" style="padding-top: 20px;clear:both">
				 <div v-if="canlookscore === '1'">
					<div>` +getLanguage('auto_2024') +`: {{data.myscore}} ` +getLanguage('auto_1790') +`</div>
					<div class="">
						
						<div class="answerBody" style="margin:10px 0" v-for="(answer, i) in data.myanswerAry">

							<div style="color:red" v-if="answer.error || answer.curscore === '0' || !answer.curscore" class="answerStatusError">`
							+ getLanguage('auto_2550')
							+`: {{answer.error}}</div>

							<div class="changeResult" style="margin:10px 0" v-else-if="answer.haschange">`
							+getLanguage('auto_2300')//修改分值
							+`：<span v-if="answer.remark">`
							+getLanguage('auto_2551')//（
							+`{{answer.remark}}`
							+getLanguage('auto_1353')+
							`</span></div>

							<div v-else  class="answerStatusRight" style="color:green">`
								+ getLanguage('auto_2550') +`：`+getLanguage('auto_2542')
							+`</div>


							<div style="margin:10px 0;line-height: 24px;">` +getLanguage('auto_2548') +`：{{answer.myanswer}}</div>
							<div v-if="canlookanswer==='1'" style="margin:10px 0;line-height: 24px;">`+ getLanguage('auto_2549')+ `：{{answer.standardAnswer}}</div>
							
							
							<div class="score" style="margin:10px 0">
								<div v-if="answer.type === '1' && canChangeScore === '1'" >
									<div>`+getLanguage('auto_2024')+`：{{answer.curscore}}</div>
									<div class="rechangeScore" @click="editScore(answer)"></div>
								</div>
							</div>
						</div>
						
					</div>		 				
				 </div>
			 </div>`;
			 var tagStr = "";
			 if(this.data.fortype == 'questionnaire' || !this.group){
				 tagStr =	'<div class="questionTypeTag"  >'+
						'	<span class="questiontype"> '+getLanguage('4000_35')+' </span>'+
						'</div>';
			 }
			 obj +=	'<div class="diF" v-bind:id="data.id">'+
		 		'<div class="questionCode">'+
		 			'<div class="">{{data.no}}{{scoreShow}}:</div>'+
		 			tagStr+
		 			'<div>'+preTag+'</div>'+
		 		'</div>'+
		 		'<div class="questionCont">'+
		 			'<div class="">'+this.data.title+'</div>'+
		 			answerDetail+
		 		'</div>'+
			'</div>' ;	
			 obj = $('<div >'+ obj +'</div>'); 
			// 处理答案的逻辑
			 /* var listFill = obj.find("input.answerlistplugin");
			 if(obj.find("input.answerlistplugin")){
				 
			 } */
			var that = this;
			var ncount = 0;
			// 列表型的填空内容
			obj.find("input.answerlistplugin").each(function(i,v){ 
				 var temp = $(v).attr("list").split(";");
				 var defaultshow = $(v).attr("defaultshow") ;
				 var options = "<option "+(g_readonly?"disabled":"") + " value=''></option>";;
				 $.each(temp, function(it,tt){
					 var optionItem = "<option "+(g_readonly?"disabled":"") + " value='" +(tt) + "'>"+tt+"</option>";
					 if(!IsNull( that.data.answer)){
							 $.each(that.data.answer, function(ai,item){				 
								 if(item["id"] == $(v).attr("id")){
									 if(tt ==  item["value"]){ 
										 optionItem = "<option selected='selected' value='" +(tt) + "'>"+tt+"</option>";
										 ncount++;
									 }
								 }
								 
							 });
					 } else if(!IsNull(defaultshow) && !isJSON(defaultshow)){ 
						 if(tt == defaultshow){
							 optionItem = "<option selected='selected' "+(g_readonly?"disabled":"") + " value='" +(tt) + "'>"+tt+"</option>"; 
						 }
					 }
					 options += optionItem;
					 
				 });
				 
				 $(v).replaceWith( $("<select  code=\'"+ $(v).attr("code") +"\' defaultshow=\'" +defaultshow +"\' @change='update($event)' class='answerlistplugin answer' style='width:140px' id='"+ $(v).attr("id")+"'>"+options+"</select>"))

			 }); 
			// 复选框的填空类型
			obj.find("input.answerCheckBoxplugin").each(function(i,v){  
					 var temp;
					 var checkStr = $(v).attr("checkbox")
					 // 格式化设置项 数据形式可能为对象，也可能是字符串
					 try{
						temp = JSON.parse(checkStr);
					 }catch(e) {
						 var CheckBox = checkStr.split(";");  
						temp= [];
						   for(var i=0; i< CheckBox.length; i++){
							if(CheckBox[i] !== "<br/>"){
								var obj = {
									   "item": CheckBox[i],
									   "setting": []
								   }
								
								   if(CheckBox[i+1] === "<br />"){
									   obj.setting.push("lineBreak");
									   i = i+1;
								   }
								temp.push(obj);
							  }
						   }
					 }
					 var defaultshow = $(v).attr("defaultshow") ;
					 var options = "";
					 $.each(temp, function(it,tt){
						 var optionItem  = ' <span class="lbl bigger-120"> '+tt.item+'</span><input value="'+ tt.item +'" type="checkbox" ' +(g_readonly?"disabled":"")+'  style="width:18px;height:18px;position: relative;"   checkItem="'+ tt.item+'"/> ';
						 if(!IsNull( that.data.answer)){
							 $.each(that.data.answer, function(ai,item){
								 if(item["id"] == $(v).attr("id") && !IsNull(item["value"])){
									 var myanswer= item["value"].split(";");							 					
									 $.each(myanswer, function (ii,jj){							 						
										 if(tt.item ==  jj){
											 optionItem =  '<span class="lbl bigger-120"> '+tt.item+'</span>' +  '<input value="'+ tt.item +'"' +(g_readonly?"disabled":"")+' type="checkbox"  checked="checked"  style="width:18px;height:18px"    checkItem="'+ tt.item+'"/>  '; 
											 ncount++;
										 }
									 }) 
								 }	
							 });
						 }else if(!IsNull(defaultshow) && !isJSON(defaultshow)){
							var myanswer= defaultshow.split(";");
							 $.each(myanswer, function (ii,jj){
								 if(tt.item ==  jj){
									  optionItem =    '<span class="lbl bigger-120"> '+tt.item+'</span> <input ' +(g_readonly?"disabled":"")+' type="checkbox"   value="'+tt.item+'"   checked="checked" style="width:18px;height:18px"   checkItem="'+ tt.item+'"/>  ';	
								 }
							 });
						 }
						 options += optionItem;
						 // 遇到换行符
						 if(tt.setting.indexOf("lineBreak")  > -1){
							 options += '<br/>'
						 }
					 });
					 $(v).replaceWith( $("<span code=\'"+ $(v).attr("code") +"\' defaultshow=\'" +defaultshow +"\'" +(g_readonly?"disabled":"")+" @change='update($event)' style='display: inline-flex;' class='answerCheckBoxplugin answer'   id='"+ $(v).attr("id")+"'>"+options+"</span>"))
				 }); 
			// 普通填空内容
			obj.find("input.answerplugin").each(function(i,v){   				 
					$(v).addClass("answer");
					 $(v).attr("v-on:keyup","update($event)");			 	
					 $(v).attr("placeholder", "");
					 if (g_readonly) {
						 $(v).attr("readonly", "readonly");
					}else{
						 $(v).removeAttr("readonly");
					 }	 
			});  
				
		
			 var count = 0;
			 var items = [];
			 this.answerDomList = obj.find(".answer");
			 if (!this.data.isCache) {
				 this.answerDomList.each(function (i, v) {
					 if ($(v).hasClass("answerCheckBoxplugin")) {
						 var values = [];
						 $(v).find("input").each(function (t, vv) {
							 $(vv).attr("v-model", "data.items[" + i + "].value");
							 $(vv).attr("v-bind:time", "data.items[" + i + "].time");
							 $(vv).attr("index", i);
							 $(vv).parent().attr("index", i);
							 if ($(vv).is(':checked')) {
								 values.push($(vv).attr("checkItem"));
							 }
						 });
						 items.push({
							 "id": $(v).attr("id"),
							 "value": values,
							 "time": $(v).attr("time"),
							 "code": $(v).attr("code")
						 });
						 if (!IsNull(values)) {
							 count++;
						 }
					 } else {
						 var value = "";
						 //若为缓存查找是否存在items
						 if (that.data.isCache) {
							 if (that.data.items) {
								 that.data.items.forEach(function (j, q) {
									 if (j.id === v.id) {
										 $(v).html(j.value);
									 }
								 });
							 }
						 }
						 if (IsNull(value) && !IsNull($(v).attr("defaultshow"))) {
							 if (!isJSON($(v).attr("defaultshow"))) {
								 value = $(v).attr("defaultshow");

							 }
						 }

						 if (typeof (that.data.answer) != 'undefined') {
							 $.each(that.data.answer, function (ai, item) {
								 if (item["id"] == $(v).attr("id") && typeof (item["value"]) != 'undefined') {
									 value = item["value"];
								 }
							 });
						 }

						 items.push({
							 "id": $(v).attr("id"),
							 "value": value,
							 "time": $(v).attr("time"),
							 "code": $(v).attr("code")
						 });
						 $(v).attr("v-model", "data.items[" + i + "].value");
						 $(v).attr("v-bind:time", "data.items[" + i + "].time");
						 $(v).attr("index", i);
						 if (!IsNull($(v).val())) {
							 count++;
						 }
					 }
				 });

				 this.data.title = obj.html();
				 Vue.set(this.data, "items", items);
			 }
			 var size = obj.find("input.answerplugin").length + obj.find("span.answerCheckBoxplugin").length + obj.find("select.answerlistplugin").length;
			 if (ncount == size) {
				 this.data.state = "fill";
			 }
			 var that = this;
			 
			 if (this.data.refShowList && this.data.refShowList.length > 0 && !this.pre) {
				 var canShowFlag = false;
				 if (this.$parent.getShowFlag) {
					 canShowFlag = this.$parent.getShowFlag(this.data);
				 }
				 Vue.set(this.data, "canshow", false);
				 this.$parent.changeShow && this.$parent.changeShow(this.data, false);
			 } else {
				 Vue.set(this.data, "canshow", true);
				 // this.$parent.changeShow && this.$parent.changeShow(this.data, true);
			 }
			var MyComponent = Vue.extend({
				  template:"<div class='exam_com_wrap' v-if='data.canshow' style='padding: 20px'  id='"+ this.id +"'>"+ this.data.title +"</div>", 
				  props : {
						data : null ,
						size: null,
						id:null,
						canlookanswer: {
							type: String,
							default: '1',
						},
						canlookscore: {
							type: String,
							default: '1',
						},
				},
				data() {
					return {
						editAnswer: {},
					}
				},
				computed : {
					isResultViewModel:function(){
						if(!IsNull(this.data.model) && this.data.model == 'resultview'){
							return true;
						}
						return false;
					} ,
					scoreShow: function() {
						var scoreShow = "";
						if(this.data.fortype !== 'questionnaire'){
							scoreShow = '('+this.data.score+' '+getLanguage('auto_1790')+''+')'
						}
						return scoreShow;
					},
					canChangeScore: function() {
						var flag = GetRequest().canChange || "0";
						return flag;
					}
				},
				methods: {  
					   refCellChange:function(e){
							
					   },
					   updateState:function( ) {
						   var count = 0;
						   $.each(this.data.items,function (i, v) {
								   if (!IsNull(v["value"])) {
									   count++;
								   }
							   });
						   //this.data.title = $("#" + this.id).html();
						   if (count == this.size) {
							   this.data.state = "filled";
						   }
						   else {
							   this.data.state = "";
						   }
						   //this.data.title = $("#" + this.id).html();
					   },
					   update: function(ev) {
						   var $this = $(  ev.target );							   
							if(IsNull(this.data.items[parseInt($this.attr("index"))].time))
							{
							   this.data.items[parseInt($this.attr("index"))].time =  (new Date()).getTime() ; 
							}
							
							this.updateState();
							
							if(isJSON(this.data.items[parseInt($this.attr("index"))].value)){
								that.$parent.change && that.$parent.change( {
									"code":this.data.code+"."+ this.data.items[parseInt($this.attr("index"))].code,
									"value": this.data.items[parseInt($this.attr("index"))].value.join(";") 
									
								} );
							}else{
								that.$parent.change && that.$parent.change( {
									"code":this.data.code+"."+ this.data.items[parseInt($this.attr("index"))].code,
									"value": this.data.items[parseInt($this.attr("index"))].value
									
									
								} );
							}
				   },
				   editScore: function(answer){
					   var _this = this;
					   var editAnswer = Object.assign({}, answer, {editScore: answer.curscore, remark: answer.remark || ""});
					   this.editAnswer = Object.assign({},editAnswer);
					   OpenEditSpacesScore(editAnswer, function(newAnswer) {
						   var p = {
							   reportid: GetRequest().id,
							   answerid: newAnswer.answerid,
							   itemid: newAnswer.itemid,
							   score: newAnswer.editScore,
							   remark: newAnswer.remark
						   };
						   PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/updateFillQuestionScore",
								function(data) {
									   $this.$emit("change-score");
								}, p
							);
					   })
				   }
				  } 
				 });
				 g_componentmap[this.id] = new MyComponent(({propsData: {
					 data : this.data,
					 size:size,
					 id:this.id,
					 canlookanswer: this.canlookanswer,
					 canlookscore: this.canlookscore,
				 }})).$mount();
				 
				 g_componentParentmap[this.id] = this;	 
		 } 
		 
	});
	
	 
}
function InitQuestionExamInner_essayquestionexam() {
	Vue.component('essayquestionexam'/*名字不能有大寫*/, {
		template : $('#essayquestionexamTemplate').html(),
		props : {
			data : null ,
			no : null,
			openai:null,
			canlookanswer: {
				type: String,
				default: '1',
			},
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		computed: {
			calcscore:function(){
			  return this.data.getscore;
			},
			isResultViewModel:function(){
				
				return g_readonly;
			},
		  },
		 watch:{
			  calcscore:function(val) {
				  if(val>this.data.allscore){
					 
					  this.data.getscore=this.data.allscore;
					  }
				  if(val<=0){
					  this.data.getscore=0;
				  }
			  },
			  data: {
				 handler: function(newVal, oldVal) {
					  if(g_componentmap[newVal.id] && g_componentmap[newVal.id].data && JSON.stringify(newVal) !== JSON.stringify(g_componentmap[newVal.id].data)){
						 var newData = Object.assign({}, g_componentmap[newVal.id].data);
						 newData.no = newVal.no;
						 g_componentmap[newVal.id].data = Object.assign({}, newData);
					  }
				  },
				  deep: true
			  }
		 },
		mounted:function() {  
			  this.$el.appendChild(g_componentmap[this.id].$el);
		}, 
	 
		 created:function()
		 { 
			 
			 this.id  =this.data.id;
			 var $this = this;
			 var obj = "";
			 var answerInfo =
				 '	<p  style="margin-top:20px">' + getLanguage('auto_1003') + ':' +
				 '	</p>' +
				 '<p>' +
				 '<textarea @input="update" style="width:100%;height:90px;"' +
				 (g_readonly ? 'readonly = readonly' : '')
				 +
				 ' v-model="data.state"></textarea>' +
				 '</p>' +
				 '<div>' +
				 (this.data.hasAnswer ? $("#essayquestionexamTemplate_mark").html() : "") + "</div>";

			 var tagStr = "";
			 if (this.data.fortype == 'questionnaire' || !this.group) {
				 tagStr = '<div class="questionTypeTag"  >' +
					 '	<span class="questiontype"> ' + getLanguage('4000_essayquestion') + ' </span>' +
					 '</div>';

			 }

			 obj += '<div class="diF" v-bind:id="data.id">' +
				 '<div class="questionCode">' +
				 '<div class="">{{showNo}} {{scoreShow}} :</div>' +
				 tagStr +
				 '</div>' +
				 '<div class="questionCont">' +
				 '<div>' + this.data.title + '</div>' +
				 answerInfo +
				 '</div>' +
				 '</div>';
			 	
				 //结果查看模式与批阅模式
			 if (!IsNull(this.data.model) && this.data.model == 'resultview') {

				 this.data.readonly = true;
			 }
			 else {

				 this.data.readonly = false;
				 //this.data.readonly=IsNull(m_readonly)?false:!m_readonly;
			 }
			 //判断是否为缓存对象
			 if (!this.data.isCache) {
				this.data.title = obj;
			 }
				 var className = this.data.fortype =='questionnaire' ? 'exam_com_wrap questionnaireClass' : 'exam_com_wrap ' ;
				 var MyComponent = Vue.extend({
				  template:"<div class='"+className+"' style='padding: 20px'>"+this.data.title+"</div>", 
				  props : {
						data : null , 
						id:null,
						openai:null,
						canlookanswer: {
							type: String,
							default: '1',
						},
						canlookscore: {
							type: String,
							default: '1',
						},
					},
				computed: {
					showNo: function() {
						var no = "1";
						if(!IsNull(this.data.no)){
							no = this.data.no;
						}
						return no;
					},
					scoreShow: function() {
						var scoreShow = "";
						if(this.data.fortype !== 'questionnaire'){
							scoreShow = '('+this.data.score+' '+getLanguage('auto_1790')+''+')'
						}
						return scoreShow;
					}
				},
				   methods: {  
					   update: function(ev) {
							Vue.set(g_componentParentmap[this.id].data, "state", ev.target.value)
					   } 
				  } 
				 });
				 g_componentmap[this.id] = new MyComponent(({propsData: {
					 data : this.data,
					 id:this.id,
					 canlookanswer: this.canlookanswer,
					 canlookscore: this.canlookscore,
					 openai:this.openai,
				 
				 }})).$mount();
				 g_componentParentmap[this.id] = this;
			 
				 
		 } 
		 
	});
	
	 
}

function InitQuestionExamInner_answersheet() {
	Vue.component('answersheet'/*名字不能有大寫*/, {
		template : $('#answersheetTemplate').html(),
		props : {
			data : null,
			pre: null,
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			from:{
				type: String,
			},
			changeshow: function() {}
		},
		computed : {
			hasselect : function() {
				return function(item) {
					var flag = false;
					if(item.state && item.state.length > 0){
						flag = true;
					}else if(item.questiontype === "fillquestionexam"){
						var fillFalg = true
						// 填空题目特殊处理
						if(item.items && item.items.length > 0){
							item.items.forEach(function(_e, _i) {
								if(!_e.value){
									fillFalg = false;
								}else if(Array.isArray(_e.value) && _e.value.length < 1){
									fillFalg = false;
								}
							})
						}else{
							fillFalg = false;
						}
						flag = fillFalg;
					}
					return flag; 
				}
			},
			isResultViewModel:function()
			{
				 
				return g_readonly;
			},
			iscorrect: function() {
				return function(e) {	 
					return e;
			   }
		   },
		   isPartRight: function() {
				return function(e) {	 
					return e;
			   }
		   },
		},
		methods : {
			select : function(e) {
			},
			sub :function(e) {
				//子页面需要重写这个函数
				submitFunction();
			},
			clickItem: function(i,id) {
				this.$emit("changeshow", i, id)
			}
		}
		
	});
}
function InitQuestionExamInner_initquestionblock() {
	Vue.component('questionblock'/*名字不能有大寫*/, {
		template : $('#questionblockTemplate').html(),
		props : {
			data : null,
			no : null,
			group: {
				type: Boolean,
				default: true,
			}, 
			pre: {
				type: Boolean,
				default: false,
			}
		}
	});

}

function InitquestionGroupTemplate(){
	Vue.component('questionGroup'/*名字不能有大寫*/, {
		template : $('#questionGroupTemplate').html(),
		props : {
			data : null,
			no : null,
			group: {
				type: Boolean,
				default: true,
			},
			groupinfo:{
				type: Object,
				default: {}
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		computed : {
			calcExaminationQuestionDesc: function(){
				
				var total = this.data.totalscore;

				if (this.data.groupQuestiontype == "fillquestionexam" && this.data.childids && this.data.childids.length > 0) {

					total = 0;
					$.each(this.data.childids, function (i, v) {

						if (!IsNull(g_componentParentmap[v])) {
							if (!IsNull(g_componentParentmap[v].data.canshow)) {
								if (g_componentParentmap[v].data.canshow) {
									total += g_componentParentmap[v].data.score;
								}
							}
							else {
								total += g_componentParentmap[v].data.score;

							}
						}
						else {
						}
					});
				}
				var title = ""+getLanguage("auto_1241")+"" +this.data.questionnumber +   ""
				+getLanguage("auto_2552")+""  
				+total.toFixed(1) + ""+getLanguage("auto_1790")+"";
				
				return title;	
			},
			show: function() {
				if(this.groupinfo[this.data.groupQuestiontype] && this.groupinfo[this.data.groupQuestiontype].questionnumber > 0){
					return true;
				}else{
					return false
				}
			},
			showTitle: function() {
				//这里的处理需要写死处理逻辑，当前显示隐藏的逻辑仅针对填空题目。且需要改变大题号的只有问答题； 以此作为判断逻辑  无填空题时无需改变序号
				if(this.data.groupQuestiontype === "essayquestionexam" && !IsNull(this.groupinfo.fillquestionexam) &&!(this.groupinfo.fillquestionexam && this.groupinfo.fillquestionexam.questionnumber > 0)){
					var nTitle = this.data.title;
					var arr = nTitle.split(""+getLanguage("auto_1529")+"");
					switch(arr[0]){
						case ""+getLanguage("auto_794")+"": arr[0] = ""+getLanguage("auto_793")+"";
						break;
						case ""+getLanguage("auto_795")+"": arr[0] = ""+getLanguage("auto_794")+"";
						break;
						case ""+getLanguage("auto_796")+"": arr[0] = ""+getLanguage("auto_795")+"";
						break;
						case ""+getLanguage("auto_797")+"": arr[0] = ""+getLanguage("auto_796")+"";
						break;
					}
					return arr.join(""+getLanguage("auto_1529")+"");
				}
				return this.data.title;
			}
		}
	});
}
function InitQuestionExamInner_initSingleSelect() {
	Vue.component('selectquestionexam'/*名字不能有大寫*/, {
		template : $('#selectquestionExamTemplate').html(),
		props : {
			data : null,
			no : null,
			canlookanswer: {
				type: String,
				default: '1',
			},
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		computed : {
			hasselect : function() {
				return function(e) { 
					return e == this.data.state;
				}
			},
			isResultViewModel:function()
			{
				if(!IsNull(this.data.model) && this.data.model == 'resultview')
					{
					return true;
					}
				return false;
			}
		},
		methods : {
			getCodeValue: function(e){
				if(this.data.code == e)
					{
					return this.data.state;
					}
				return "";
			},
			getStateValue: function () {
				if (IsNull(this.data.state)) {
					return "";
				}
				return {
					"code": this.data.code,
					"value": $("#" + this.data.state).html().trim()
				};
			},
			select : function(e) {
				if (g_readonly) {
					return;
				}
				if (this.data.state == e.target.id) {
					this.data.state = null;
					this.$parent.change && this.$parent.change({
						"code": $("#" + e.target.id).attr("code"),
						"value": ""
					});
					return;
				}
				this.data.state = e.target.id;
				this.$parent.change && this.$parent.change({
					"code": $("#" + e.target.id).attr("code"),
					"value": $("#" + e.target.id).html().trim()
				});
				return;
			}
		}
	});

}

function InitQuestionExamInner_inijudgequestionexam() {
	Vue.component('judgequestionexam'/*名字不能有大寫*/, {
		template : $('#judgequestionexamTemplate').html(),
		props : {
			data : null,
			no : null,
			canlookanswer: {
				type: String,
				default: '1',
			},
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		 
		computed : {
			
			isResultViewModel:function()
			{
				if(!IsNull(this.data.model) && this.data.model == 'resultview')
					{
					return true;
					}
				return false;
			},
			isradonly : function() {
				return function(e) {	 
					
						return g_readonly ; 
				}
			}
		},
		methods : {	
			update: function (e) {
				this.$parent.change && this.$parent.change({
					"code": this.data.code,
					"value": this.data.state
				});
			},
			select : function(e) {
				if (g_readonly) {
					return;
				}
				if (IsNull(this.data.state)) {
					this.data.state = [];
				}
				 var bfind = false;
				for (var i = 0; i < this.data.state.length; ++i) {
					
					if (this.data.state[i] == e.target.id) {  
						 this.data.state.splice(i, 1); 
						 bfind = true;
						 return;
					}
				} 
				if(!bfind)
				{ 
					this.data.state.push(e.target.id);  
				}
			}/* function */,
			getStateValue:function(){
				 return {
					 "code":this.data.code,
					 "value":this.data.state
					 
				 }; 
			 },
		}/* method */

	});

}

function InitQuestionExamInner_initMulSelect() {
	Vue.component('mulselectquestionexam'/*名字不能有大寫*/, {
		template : $('#mulselectquestionExamTemplate').html(),
		props : {
			data : null,
			no : null,
			canlookanswer: {
				type: String,
				default: '1',
			},
			canlookscore: {
				type: String,
				default: '1',
			},
			group: {
				type: Boolean,
				default: true,
			},
			pre: {
				type: Boolean,
				default: false,
			}
		},
		computed : {
			isResultViewModel:function()
			{
				if(!IsNull(this.data.model) && this.data.model == 'resultview')
					{
					return true;
					}
				return false;
			},
			
			hasselect : function() {
				return function(e) {
					// `this` 指向 vm 实例
				for (var i = 0; i < this.data.state.length; ++i) {
						if (this.data.state[i] == e) {
					return true;
						}
					}
					return false;
				}
			}
		},
		
		methods : {
			getStateValue: function() {
				var valueArr= [];
				for (var i = 0; i < this.data.state.length; ++i) {
					valueArr.push($("#"+this.data.state[i]).html().trim())
				} 
				return {
					"code":this.data.code,
					"value": valueArr		
				};
			},
			select : function(e) {
				if (g_readonly) {
					return;
				}
				if (IsNull(this.data.state)) {
					this.data.state = [];
				}
				var valueArr = [];
				var bfind = false;
				var bindIndex = 0;
				for (var i = 0; i < this.data.state.length; ++i) {
					if (this.data.state[i] == e.target.id) {  
						 bindIndex = i;
						 bfind = true;
					}else{
						valueArr.push($("#"+this.data.state[i]).html().trim())
					}
				} 
				if(!bfind){ 
					valueArr.push($("#"+e.target.id).html().trim())
					this.data.state.push(e.target.id);  
				}else{
					 this.data.state.splice(bindIndex, 1); 
				}
				this.$parent.change && this.$parent.change( {
					"code":this.data.code,
					"value": valueArr		
				} )
			}/* function */
		}/* method */

	});

}
function InitQuestionExamInner() {
	//初始化题目组件
	if (!g_InitQuestionExamInner) {
		g_InitQuestionExamInner = true;
		InitQuestionExamInner_initSingleSelect();
		InitQuestionExamInner_initMulSelect();
		InitQuestionExamInner_initquestionblock();
		InitQuestionExamInner_answersheet();
		InitQuestionExamInner_fillquestionexam();
		InitQuestionExamInner_essayquestionexam();
		InitQuestionExamInner_inijudgequestionexam();
		InitquestionGroupTemplate();
	}
	var lang = getLangCode();
	if(lang === "en"){
		$("body").addClass("lang-en");
	}

}
</script>
<style>
	/* .exam_com_wrap{
		overflow: hidden;
	} */	
	.exam_com_wrap .questionCode{
		min-width: 70px;
		flex: 0 0 auto;
	}
	.exam_com_wrap .questionCont{
		flex: 1 1 auto;
		max-width: 1000px;
		display: flex;
		flex-direction: column;
	}
	.exam_com_wrap.mulselect .optionorder{
		border-radius: 5px;
	} 
	.lang-en .exam_com_wrap .questionCode{
		width: auto;
		min-width: 100px;
		max-width: 120px;
		padding-right: 10px;
	}
	.exam_com_wrap .questionTypeTag{
		margin-top: 4px;
	}
	.exam_com_wrap.questionnaireClass .questionCode{
		width: auto;
	    display: flex;
	}
	.exam_com_wrap.questionnaireClass .questionTypeTag{
	    margin-top: 0px; 
    	margin-left: 6px;
	}
</style>
