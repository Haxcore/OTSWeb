<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
 .FillSetBtn {
    display: inline-block;
    position: absolute;
    /* left: 310px; */
    /* font-size: 14px; */
    /* line-height: 40px; */
    margin-left:5px;
    padding: 5px;
    border: 1px solid #428bca;
    top: 50%;
    transform: translateY(-50%);
    color: #428bca;
    border-radius: 3px;
}
</style>
	<div id="spaceSetCom" style="display:none">
		<div id="spaceSetComInfo">
			<div class="tips diF">
				<div class="tipIcon"></div>
				<div><spring:message code="auto_980"/>. <spring:message code="auto_981"/>  <spring:message code="auto_982"/> " <spring:message code="auto_983"/>,<spring:message code="auto_982"/> ' <spring:message code="auto_983"/>, <spring:message code="auto_982"/> < ”, “ > <spring:message code="auto_983"/>, <spring:message code="auto_982"/> + <spring:message code="auto_983"/>, <spring:message code="auto_982"/>-<spring:message code="auto_983"/>, <spring:message code="auto_982"/>!<spring:message code="auto_983"/></div>
			</div>
			<div>
				<input-wrap label="<spring:message code='auto_638'/>:"  required>
					<template  v-slot:input-info >
						<input type="text" @input="filterSpecialCharacters($event,'code')" v-model= "data.code" class="TextBoxStyle"/>
					</template>
				</input-wrap>
				<div v-if="type === 'spaces'">
					<input-wrap label="<spring:message code='auto_1187'/>:"  required>
						<template  v-slot:input-info > 
							<select v-model="answerType"  >
								 <option value="0"><spring:message code="4000_answer_simple_type"/></option>
								 <option value="1"><spring:message code="4000_answer_complex_type"/></option>
							 </select>
						</template>
					</input-wrap>
					<input-wrap  label="<spring:message code='auto_991'/>:"  >
						<template  v-slot:input-info > 
						<div style="display:flex">
							<textarea  v-if="answerType === '0'"   @input="filterSpecialCharacters($event,'answer')"  type="text"  v-model= "data.answer" style="height:50px;flex:1"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
							<textarea v-else type="text"  v-model= "data.answer" @click="setListAnswer(answer)" readonly="readonly" style="height:50px;flex:1"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
							
								<div style="width:60px;position: relative"  v-if="answerType === '1'" >
								
							<div ref="answerplugin_answer" v-if="answerType === '1'" @click="setListAnswer(answer)" class="FillSetBtn" ><spring:message code="auto_990"/></div>
							</div>
							</div>
							
						</template>
					</input-wrap>
				</div>
				<div v-else-if="type === 'check'">
					<input-wrap label="<spring:message code='4000_20'/>:"  required >
						<template  v-slot:input-info >
							<textarea readonly type="text" @click="openSettingAnswer" @input="filterSpecialCharacters($event,'answerCheckBox')" v-model="data.answerCheckBox" style="height:50px" id="answerplugin_answerCheckBox"  class="TextBoxStyle" > </textarea>  
							<!-- <div class="inputTips"><spring:message code="auto_1007"/>;<spring:message code="auto_989"/></div> -->
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='auto_1187'/>:"  required>
						<template  v-slot:input-info > 
							<select v-model="answerType"  >
								 <option value="0"><spring:message code="4000_answer_simple_type"/></option>
								 <option value="1"><spring:message code="4000_answer_complex_type"/></option>
							 </select>
						</template>
					</input-wrap>
					<input-wrap  label="<spring:message code='auto_1008'/>:"  >
						<template  v-slot:input-info >
							<div style="display:flex">
								<textarea  type="text" v-if="answerType !== '1'" @input="filterSpecialCharacters($event,'answer')"  v-model= "data.answer" style="height:50px;flex:1"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
								<textarea type="text" v-else v-model="data.answer" @click="setListAnswer(answer)" readonly="readyonly" style="height:50px;flex:1"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
								<div style="width:60px;position: relative"  v-if="answerType === '1'" >				
									<div ref="answerplugin_answer"    @click="setListAnswer(answer)"   class="FillSetBtn" > <spring:message code="auto_990"/></div>
								</div>
							</div>
							<div class="inputTips" v-if="answerType !== '1'"><spring:message code="auto_1007"/>;<spring:message code="auto_989"/></div>
						</template>
					</input-wrap>
				</div>
				<div v-else-if="type === 'list'">
					<input-wrap label="<spring:message code='auto_1006'/>:"  required >
						<template  v-slot:input-info >
							<textarea type="text" @input="filterSpecialCharacters($event,'answerList')" v-model="data.answerList" style="height:50px" id="answerplugin_answerCheckBox"  class="TextBoxStyle" > </textarea>  
							<div  class="inputTips"><spring:message code="auto_1007"/>;<spring:message code="auto_989"/></div>
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='auto_1187'/>:"  required>
						<template  v-slot:input-info > 
							<select v-model="answerType"  >
								 <option value="0"><spring:message code="4000_answer_simple_type"/></option>
								 <option value="1"><spring:message code="4000_answer_complex_type"/></option>
							 </select>
						</template>
					</input-wrap>
					<input-wrap  label="<spring:message code='auto_1008'/>:"  >
						<template  v-slot:input-info >
						<div style="display:flex">
						
						
							<textarea  type="text" v-if="answerType !== '1'" @input="filterSpecialCharacters($event,'answer')"  v-model= "data.answer" style="height:50px;flex:1"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
							<textarea type="text"  v-else  @click="setListAnswer(answer)" v-model= "data.answer" style="height:50px;flex:1" :readonly="readyonly"  id="answerplugin_answer" class="TextBoxStyle required"> </textarea>
							<div style="width:60px;position: relative"  v-if="answerType === '1'" >
								
								<div ref="answerplugin_answer"   @click="setListAnswer(answer)" class="FillSetBtn" ><spring:message code="auto_990"/></div>
							</div>
						</div>
						
						</template>
					</input-wrap>
				</div>
				<input-wrap label="<spring:message code='auto_992'/>:"  required>
					<template  v-slot:input-info >
						<input type="text" @input="filterSpecialCharacters($event,'score')"  v-model= "data.score" id="answerplugin_score"  class="TextBoxStyle"/>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_1188'/>:" >
					<template  v-slot:input-info > 
						<select v-model="defaultAnswerType"  >
							 <option value="0"><spring:message code="4000_answer_simple_type"/></option>
							 <option value="1"><spring:message code="4000_answer_complex_type"/></option>
						 </select>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_997'/>:" >
					<template  v-slot:input-info >
					<div style="display:flex">
						<textarea type="text" v-if="defaultAnswerType !== '1'" v-model="data.defaultShow" @input="filterSpecialCharacters($event,'defaultShow')" style="height:50px;flex:1" i id="answerplugin_defaultShow"  class="TextBoxStyle"></textarea>
						
						<textarea type="text"  v-else readonly="readonly" v-model="data.defaultShow" @click="setdefaultshow(this)"  
						style="height:50px;flex:1" i id="answerplugin_defaultShow"  class="TextBoxStyle"></textarea>
					
					
					
					<div style="width:60px;position: relative" v-if="defaultAnswerType === '1'" >
						<div ref="answerplugin_defaultShow" @click="setdefaultshow(this)"  class="FillSetBtn" ><spring:message code="auto_990"/></div>
						</div>
						</div>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_993'/>:"  >
					<template  v-slot:input-info >
						<input type="text" v-model="data.no" @input="filterSpecialCharacters($event,'no')"  id="answerplugin_no"  class="TextBoxStyle" />
						<div class="inputTips"><spring:message code="z_0006"/></div>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_984'/>:"  >
					<template  v-slot:input-info >
						<textarea type="text" v-model="data.peranswer" @input="filterSpecialCharacters($event,'peranswer')" style="height:50px" id="answerplugin_peranswer"  class="TextBoxStyle" > </textarea>  
						<div class="inputTips"><spring:message code="auto_985"/>+"." + <spring:message code="auto_986"/>, <spring:message code="auto_987"/> this +"." + <spring:message code="auto_986"/>,<spring:message code="auto_988"/>;<spring:message code="auto_989"/></div>
					</template>
				</input-wrap>
				
			</div>
		</div>
		 
	</div>

<script type="text/javascript" language="javascript">
var g_SpaceSetIsInit=false;
var g_SpaceSetCallback;
var g_SpaceSetParams;
var g_SpaceSetVue;
// 默认数据的data
var clearData = {
	code: "", // 编码
	answer: "", // 答案
	score: "", // 分数
	defaultShow: '', //默认显示
	peranswer: "", // 前置项题目
	no: "", // 显示顺序	
	answerCheckBox: "", // 这个是复选框的
	answerList: "", //这个是列表选项的
}

//打开弹窗的方法
function OpenSpaceSetInner(callback, params) {
    g_SpaceSetCallback = callback;
    g_SpaceSetParams= params;
    if (!g_SpaceSetIsInit) {
    	g_SpaceSetIsInit = true;
    }
    var $dlg = $("#spaceSetCom");
    if(params.type){
    	var title = ""+getLanguage("auto_979")+"";
    	switch(params.type){
    		case "spaces": title = ""+getLanguage("auto_979")+""; break;
    		case "list": title = ""+getLanguage("auto_1006")+""; break;
    		case "check": title = ""+getLanguage("auto_1013")+""; break;
    	}
    	$dlg.dialog({"title": title})
    }
    var newData = clearData;
    if(params.value){
    	newData = Object.assign(clearData, params.value);
    }
    if(!isJSON(newData.answer)){
    	g_SpaceSetVue.answerType = "0";
    }else{
    	g_SpaceSetVue.answerType = "1";
    }
    if(!isJSON(newData.defaultShow)){
    	g_SpaceSetVue.defaultAnswerType = "0";
    }else{
    	g_SpaceSetVue.defaultAnswerType = "1";
    }
    g_SpaceSetVue.$nextTick(function(){
    	g_SpaceSetVue.type = params.type
        g_SpaceSetVue.data = Object.assign({}, newData);
    })
    $dlg.dialog("open");
}
var g_cancle = 'cancle';

$(function () {
	g_SpaceSetVue = new Vue({
		el: "#spaceSetComInfo",
		data: function() {
			return {
				type: "spaces",
				answerType: "0",
				defaultAnswerType: "0",
				data: {
				}
			}
		},
		watch:{
			answerType(newVal, oldVal){
				if(newVal && oldVal && newVal !== oldVal){
					this.data.answer = "";
				}
			},
			defaultAnswerType(newVal, oldVal){
				if(newVal && oldVal && newVal !== oldVal){
					this.data.defaultShow = "";
				}
			}
		},
		methods: {
			 setListAnswer(){
				var that = this;
			 	if(that.data.answer  && that.data.answer != ""){
		 			 if( !isJSON(that.data.answer)){
		 				if(confirm(""+getLanguage("auto_1004")+"")){
		 					that.data.answer = "" ;	
	 					}else{
		 					return;
	 					}
		 			}
				 }
				 let param = {
					complexAnswer:that.data.answer,
				} 
			 	openrefAnswer(function(data){
			 		if(data){
			 			that.data.answer = JSON.stringify(data);
			 		}else{
			 			that.data.answer = "";
			 		}
			 		
			 		return true;
			 	}, param);
			 },
			 setdefaultshow() {
				 var that = this;
				if(that.data.defaultShow !== ""){
					 if(!isJSON(that.data.defaultShow)){ 
						 if(confirm(""+getLanguage("auto_1005")+"")){
							 that.data.defaultShow = "";						
						 }else{
							return;
						}
					}
				}
				openrefAnswer(function(data){
					if(data){
						that.data.defaultShow = JSON.stringify(data);
					}else{
						that.data.defaultShow = "";
					}
					return true;
				}, that.data.defaultShow, 1);
			 },
			filterSpecialCharacters (e, k){
				 if(k === "defaultShow" && this.type !== "spaces" ){
					 return;
				 }
			    var newData = Object.assign({}, this.data);
			    var value = e.target.value;
				if(!inputLock){
					if(value){
						value = value.replace(/[\-\!\"\'\?<>+]/g, "");
					}
				}
				newData[k] = value; 
				this.data = Object.assign({}, newData);
			},
			openSettingAnswer() {
				var _this = this;
				openCompletionOptionSetting({
					data: _this.data.answerCheckBox,
					answerType: _this.answerType,
					answer: _this.data.answer
				}, function(res) {
					var newData = Object.assign({}, _this.data);
					newData.answerCheckBox = JSON.stringify(res.answerOptions);
					if(res.answerType === "0"){
						newData.answer = res.answerStr
					}
					_this.data = newData;
				});
			}
		}
	});
	
	 $("#spaceSetCom").dialog({
         closeText: "<spring:message code='0000_close'/>",
         dialogClass: "spaceSetComDialog",
         modal: true,
         appendTo: "form",
         title: ""+getLanguage("auto_979")+"",
         draggable: true,
         resizable: false,
         modal: true,
         width: 800,
         maxHeight: getClientHeight() - 200,
         autoOpen: false,
         zIndex: 1051,
         buttons: [
             {
                 text: "<spring:message code='0000_ok'/>",
                 "class": "btn btn-primary btn-minier",
                 click: function () {  
	                 if (typeof (g_SpaceSetCallback) != 'undefined') {
	                	 console.error(""+getLanguage("auto_1189")+"")
	                	 var errorMsg = "";
	                	 //1. 先执行校验逻辑
	                	 if (!g_SpaceSetVue.data.code) {
	                		 errorMsg = ""+getLanguage("auto_998")+"";
	                	 }else if(!g_SpaceSetVue.data.answerCheckBox && g_SpaceSetVue.type === "check"){
	                		 errorMsg = ""+getLanguage("auto_1190")+"";
	                	 } else if(!g_SpaceSetVue.data.answerList && g_SpaceSetVue.type === "list"){
	                		 errorMsg = ""+getLanguage("auto_1010")+"";
	                	 } /* else if( !g_SpaceSetVue.data.answer){
                        	 errorMsg = g_SpaceSetVue.type === "check" ? ""+getLanguage("auto_1191")+"" : ""+getLanguage("auto_999")+"";
                         } */else if(!g_SpaceSetVue.data.score) {
                        	 errorMsg = ""+getLanguage("auto_1000")+"";
                         }else if(!checkFloat(g_SpaceSetVue.data.score)){ 
                        	 errorMsg = ""+getLanguage("auto_1001")+"";
                         }else if(g_SpaceSetVue.data.no && !checkFloat(g_SpaceSetVue.data.no)) {
                        	 errorMsg = ""+getLanguage("auto_1002")+"";
                         }else if(g_SpaceSetVue.type === "check") {
       						// 判断设置项是否是对象类型
       						var answers = g_SpaceSetVue.data.answer.split(";");
       						var CheckBoxList;
       						try{
       							CheckBoxList = JSON.parse(g_SpaceSetVue.data.answerCheckBox);
       						}catch(e) {
       							var CheckBox = g_SpaceSetVue.data.answerCheckBox.split(";");  
       							CheckBoxList= [];
       							for(var i=0; i< CheckBox.length; i++){
                            		if(CheckBox[i] !== "<br/>"){
                            			CheckBoxList.push({
                            				"item": CheckBox[i],
                            			});
                           			}
                      			}
       						}
       						if(g_SpaceSetVue.data.answer !== ''){       							
                            if(!isJSON( g_SpaceSetVue.data.answer)) { 
                            	for(var j=0; j<answers.length; ++j){
                                	var bfind=0;
                                	for(var i=0; i< CheckBoxList.length; i++){
                                		if(answers[j] == CheckBoxList[i].item){
                                			bfind=1;
                                		}
                          			}
                                	if(!bfind){
                                		errorMsg += ""+getLanguage("auto_1008")+""+answers[j] +""+getLanguage("auto_1014")+"";
                                	}
                              	}
                          	}else if(!errorMsg){ // 如果答案项的设置时json时，即设置的答案时关联选项时
                          		var linkAnswerInfo = JSON.parse(g_SpaceSetVue.data.answer);
                         		var errorOptions = "";
                         		$.each(linkAnswerInfo, function(index, item) {
                         			var checkItem = item.value.split(";");
                         			$.each(checkItem, function(i, c) {
                         				var bfind=0;
                                    	for(var i=0; i< CheckBoxList.length; i++){
                                    		if(c === CheckBoxList[i].item){
                                    			bfind=1;
                                    		}
                              			}
                                    	if(!bfind){
                                    		errorOptions= errorOptions ? errorOptions +"," +  c : c;
                                    	}
                         			})
                         		})  
                         		if(errorOptions){
                         			errorMsg += ""+getLanguage("auto_1008")+""+errorOptions +""+getLanguage("auto_1014")+""; 
                         		}                      		
                          	}
       						}
 
                             // 校验默认显示项
                            if(!isJSON(g_SpaceSetVue.data.defaultShow) && !errorMsg){
                             	if(g_SpaceSetVue.data.defaultShow != ""){
                                 	var answers= g_SpaceSetVue.data.defaultShow.split(";");
                                 	for(var j=0; j<answers.length; ++j){
                                     	var bfind=0;
                                     	for(var i=0; i< CheckBoxList.length; i++){
	                                     	if(answers[j] == CheckBoxList[i].item){
	                                     		bfind=1;
                                     		}
                                		}
	                                    if(!bfind){
	                                    	errorMsg += ""+getLanguage("auto_1009")+""+answers[j] +""+getLanguage("auto_1014")+"";                                     	
                                    	}
                                 	}
                             	}
                           	}else if(!errorMsg){
                           		var linkAnswerInfo = JSON.parse(g_SpaceSetVue.data.defaultShow);
                          		var errorOptions = "";
                          		$.each(linkAnswerInfo, function(index, item) {
                          			var checkItem = item.value.split(";");
                          			$.each(checkItem, function(i, c) {
                          				var bfind=0;
                                     	for(var i=0; i< CheckBoxList.length; i++){
	                                     	if(c == CheckBoxList[i].item){
	                                     		bfind=1;
                                     		}
                                		}
	                                    if(!bfind){
	                                    	errorOptions= errorOptions ? errorOptions +"," +  c : c;
	                                    }
                          			})
                          			
                          		})  
                          		if(errorOptions){
                          			errorMsg += ""+getLanguage("auto_1009")+""+errorOptions +""+getLanguage("auto_1014")+""; 
                          		}
                           	}
                         }else if(g_SpaceSetVue.type === "list"){
                       	 	var list = g_SpaceSetVue.data.answerList.split(";");
                       	 if(g_SpaceSetVue.data.answer !== ''){  
                  	 	    if(!isJSON(g_SpaceSetVue.data.answer)){  
 	                            var bfind=0;
                            	for(var i=0; i< list.length; i++){
                            		if(g_SpaceSetVue.data.answer == list[i]){
                            			bfind=1;
                            		}
                        		}
 	                            if(!bfind){
 	                            	errorMsg = ""+getLanguage("auto_1011")+"";
                           		}
                          	}else if(!errorMsg){
                          		var linkAnswerInfo = JSON.parse(g_SpaceSetVue.data.answer);
                          		var errorOptions = "";
                          		$.each(linkAnswerInfo, function(index, item) {
                          			if(list.indexOf(item.value) < 0){
                          				errorOptions= errorOptions ? errorOptions +"," +  item.value : item.value;
                          			}
                          		}) 
                          		if(errorOptions){
                          			errorMsg = ""+getLanguage("auto_1008")+""+errorOptions+""+getLanguage("auto_1014")+"";
                          		}
                          	}  
                       	 }
                          	if(!isJSON(g_SpaceSetVue.data.defaultShow) && !errorMsg){ 
                          		 if(g_SpaceSetVue.data.defaultShow){
                           	  		var bfind=0;
                                  	for(var i=0; i< list.length; i++){
	                                   	if(g_SpaceSetVue.data.defaultShow == list[i]){
	                                   		bfind=1;
	                               		}
	                              	}
                                  	if(!bfind){
                               	   		errorMsg = ""+getLanguage("auto_1012")+"";
                               		}  
                           		}
                      		}else if(!errorMsg){
                      			var linkAnswerInfo = JSON.parse(g_SpaceSetVue.data.defaultShow);
                          		var errorOptions = "";
                          		$.each(linkAnswerInfo, function(index, item) {
                          			if(list.indexOf(item.value) < 0){
                          				errorOptions= errorOptions ? errorOptions +"," +  item.value : item.value;
                          			}
                          		}) 
                          		if(errorOptions){
                          			errorMsg = ""+getLanguage("auto_1009")+""+errorOptions+""+getLanguage("auto_1014")+"";
                          		}
                      		}
                     	 }
	                	 if(errorMsg){
	                		 OpenMsgDlg(errorMsg, function() {});
	                		 return;
	                	 }
                         // 2. 关闭弹窗
                          $(this).dialog("close");
	                	 // 3.   回传值
	                	 g_SpaceSetCallback("confirm", g_SpaceSetVue.data);
	                 }   
                 }
             },
			{
                 text: ""+getLanguage("0000_cancle")+"",
                 "class": "btn btn-default btn-minier",
                 click: function () {
                     $(this).dialog("close");
                     if(g_SpaceSetParams != null && !IsNull(g_SpaceSetParams["needCancleBack"])){ 
                    	 g_SpaceSetCallback(g_cancle);
                   	 }
                 }
             }

         ]
     });
});
</script>
<style>
	#spaceSetComInfo .inputWrapCom .inputCont textarea{
		width: 100%;
	}
	#spaceSetComInfo .inputWrapCom .inputCont input[type="text"]{
		max-width: 100%;
		width: 100%;
	}
</style>
