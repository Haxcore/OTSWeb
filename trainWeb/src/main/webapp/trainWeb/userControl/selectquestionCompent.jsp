<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript"   src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"  ></script>
<script type="text/javascript" 	charset="utf-8" src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script>
<script type="text/javascript"   src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"  ></script>
 <%@ include file="./selectTags.jsp"%>
<template id="selectquestionTemplate">
<div class="selectquestionTemplate">
	<div>
	    <input-wrap label="<spring:message code='auto_964'/>:" :required= "false">
	  	<template  v-slot:input-info >
				<input type="text"  class="col-md-12 filter_cell" v-model='data.questiondesc'/>
			</template>
		</input-wrap>
		<input-wrap label="<spring:message code='auto_2539'/>:" required>
			<template  v-slot:input-info >
				<div lass="form-group" style="height: 460px">
					<iframe frameborder="0" :id="data.questiontype"  style="height:100% ;margin:0px;padding:0px" src="/mainFrame/commonResource/jsp/poorEdit.jsp" width="100%"></iframe>
				</div>
			</template>
		</input-wrap>
		<div class="diF"></div>
			<input-wrap label="<spring:message code='auto_1852'/>:" :required= "true"  v-if="data.fortype != 'forQuestionnaire'">
				<template  v-slot:input-info >
					<select id="filter_diff" class="form-control filter_cell" v-model="data.difficult">
						<option value="0"><spring:message code="4000_easy"/></option>
						<option value="1"><spring:message code="4000_general"/></option>
						<option value="2"><spring:message code="4000_difficult"/></option>
					</select>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='4000_44'/>:" >
				<template  v-slot:input-info >
					<input type="text" id="filter_name" class="col-md-12 filter_cell" v-model='data.topic' style="min-width: 300px"/>
				</template>
			</input-wrap>
		</div>
		<input-wrap label="<spring:message code='auto_992'/>:" :required= "true" v-if="data.fortype != 'forQuestionnaire'">
			<template  v-slot:input-info >
				<input type="text" id="select_filter_score" class="col-md-12 filter_cell" v-model='data.score'/>
			</template>
		</input-wrap>
		<div class="diF">
			<input-wrap label="<spring:message code='auto_1667'/>:" :required= "true"  v-if="pagetag === 'question' && data.fortype !== 'forPanoType'" >
				<template  v-slot:input-info >
					<input type="text" v-on:click='selectquestiontype' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.qtype' style="min-width: 300px"></input>
					<input type="hidden"   class="col-md-12 filter_cell" v-model='data.qtypeid'></input>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='1000_TrainTag'/>:" :required= "true" v-if="data.fortype !== 'forPanoType'">
				<template  v-slot:input-info >
					<input v-model='data.tag.labels' v-on:click='selectTag' type="text" :id="data.questiontype+'_TagsName'"  placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"  style="min-width: 300px"></input>
					<input v-model='data.tag.values' type="hidden"  :id="data.questiontype+'_Tagsid'" class="col-md-12 filter_cell" ></input>
					<!-- <tags :data="data.tag" v-model="data.tag"></tags> -->
				</template>
			</input-wrap>
		</div>
		<input-wrap label="<spring:message code='auto_1827'/>:" v-if="data.fortype!='forQuestionnaire' && data.fortype !=='forPanoType'">
			<template  v-slot:input-info >
				<input  type="text" style="width:400px" v-model='data.perAnswer'  class="TextBoxStyle"/> 
				<div class="inputTips"><spring:message code="auto_985"/>+"." +<spring:message code="auto_986"/>,<spring:message code="auto_988"/>;<spring:message code="auto_989"/></div>
			</template>
		</input-wrap>
		<div class="diF" v-if="data.fortype!='forQuestionnaire'">
			<input-wrap label="<spring:message code='z_0443'/>:" :required= "true"  v-if="data.questiontype==='mulselectquestionexam'">
				<template  v-slot:input-info >
					<select class="filter_cell" v-model="data.strategy" style="min-width: 300px">
						<option value="0"><spring:message code='z_0445'/></option>
						<option value="1"><spring:message code='z_0446'/></option>
						<option value="2"><spring:message code='z_0447'/></option>
					</select>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='x_0711'/>:" :required= "true"  v-if="data.strategy==1" style="white-space: pre;margin-left: 39.4px;">
				<template  v-slot:input-info >
					<input placeholder="<spring:message code='x_0711'/>" type="number" class="filter_cell" v-model='data.strategyScore' style="min-width: 260px"/>
				</template>
			</input-wrap>
		</div>
		<div v-for="(item ,i) in data.items" :key="i" class="diF">
			<input-wrap :label="item.no" >
				<template  v-slot:input-info >
					<textarea type="text" id="filter_name" class="filter_cell" v-model='item.title' style="min-width: 300px"></textarea>
				</template>
			</input-wrap>
			<div>
				<button  type='button' class="btn btn-primary btn-sm btn-delete" v-on:click='deleteItem' v-bind:id='item.id'><spring:message code="auto_2603"/></button>
			</div>	
		</div>
		<input-wrap  >
			<template  v-slot:input-info >
				<button  type='button'  class="btn btn-primary btn-sm" v-on:click='addItem'><spring:message code="auto_2604"/></button>
			</template>
		</input-wrap>
	   <div class="diF" v-if="data.fortype!='forQuestionnaire'">
			<input-wrap label="<spring:message code='auto_1187'/> :" :required= "true">
				<template  v-slot:input-info >
					 <select v-model="data.answertype"  style="min-width: 300px" :disabled="data.fortype==='forPanoType'">
						 <option value="0"><spring:message code="4000_answer_simple_type"/></option>
						 <option value="1"><spring:message code="4000_answer_complex_type"/></option>
					 </select>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='auto_1837'/> :" :required= "true" v-if="data.answertype=='0'">
				<template  v-slot:input-info >
					<el-select 
						v-if="data.questiontype==='selectquestionexam'"
						v-model="data.picked"
						value-key="id"
						collapse-tags 
						clearable
						placeholder="<spring:message code='auto_626'/>"> 
						<el-option v-for="(item ,i) in data.items" :key="item.id" :label="item.no" :value="item.no">
						</el-option> 
					</el-select>
					<el-select 
						 v-if="data.questiontype==='mulselectquestionexam'"
						 v-model="data.pickedAnswers"
						 value-key="id"
						 multiple 
						 collapse-tags
						 clearable
						 placeholder="<spring:message code='auto_626'/>"> 
						 <el-option
							v-for="(item ,i) in data.items" :key="item.id" :label="item.no" :value="item.no">
						</el-option> 
					</el-select>
				</template>
			</input-wrap>
		</div>
		<input-wrap label="<spring:message code='auto_1837'/> :" :required= "true" v-if="data.answertype=='1' && data.fortype!='forQuestionnaire'">
			<template  v-slot:input-info >
				 <div class="diF"> 
					  <textarea 
					  	type="text"
						height="50px" 
						v-model='data.complexAnswer'
						class="TextBoxStyle"> 
					</textarea>
					<div>
						<button type="button" class="btn btn-primary btn-sm" v-on:click='setcomplexAnswer' style="margin-left: 12px;margin-top: 12px;"> <spring:message code="auto_990"/></button>
					</div>	
				</div>
			</template>
		</input-wrap>
		
		<input-wrap label="<spring:message code='auto_1391'/>:"   v-if="data.fortype != 'forQuestionnaire'" >
			<template  v-slot:input-info >
				<textarea type="text" id="filter_analyze" class="col-md-12 filter_cell" v-model='data.analyze'/>
			</template>
		</input-wrap>		
	</div>
	
</div>
</template>
<script type="text/javascript">
	var g_InitSelectquestion = false;
	function InitSelectquestionInner() {
		if (!g_InitSelectquestion) {
			g_InitSelectquestion = true;
			Vue.component('selectquestion',{
				template : $('#selectquestionTemplate').html(),
				props : {
					data : {
						picked:'',
						pickedAnswers:[],
						tag:{
							values:[]
						}
					},
					pagetag: { 
						type: String,
						default: "question", 
					},
				},
				methods : {
					selectTag(){						
						let _this = this
						const ids = $("#"+_this.data.questiontype+'_Tagsid').val().split(",")
						const names = $("#"+_this.data.questiontype+'_TagsName').val().split(",")

						openSelecteQuestionTitle(function (data) {

							if(!data){
								let arr = {}
								ids.map((val,index)=>{
									names.map((_e,indey)=>{
										if(val!='' && _e!='' && index==indey){
											arr[val]={
												id:val,
												name:_e
											}
										}
									})
								})
								return arr
							}
							_this.data.tag.values =[]
							_this.data.tag.labels =[]

							$.each(data, function(i, v) {
								_this.data.tag.values.push(v["id"])
								_this.data.tag.labels.push(v["name"])
							});
						});
					},
					selectquestiontype: function(e){
						console.log('this.data',this.data);
						let  typeid = "";
						if(this.data.fortype =='forlevel'){
							typeid = 'levelBankTree';
						}else if(this.data.fortype!='forQuestionnaire'){
							typeid = 800;
						}else{
							typeid = 801;
						}
						var that = this;
						OpenselectCommonTree(function(data) {
							Vue.set(that.data , "qtypeid", data["id"]);
							Vue.set(that.data , "qtype", data["name"]);
						}, {
							"url" : "/mainFrame/trainWeb/queryTypeTree",
							"rootid" : typeid
						});
					},
					setcomplexAnswer: function(e){
						var that = this;
						let arr = []
						this.data.items.map((val)=>{
							arr.push(val.no)
						})
						if(this.data.complexAnswer != ""){
							 if(!isJSON(this.data.complexAnswer )){
								if(confirm(""+getLanguage("auto_1004")+"")){
									this.data.complexAnswer="";
								}else{
									return;
								}
							}
						}
						let param = {
							answerItem:arr,
							complexAnswer:this.data.complexAnswer,
							questiontype:this.data.questiontype
						}
						openrefAnswer(function(data){
							if(!data){
								that.data.complexAnswer = "";
								return true;
							}
							that.data.complexAnswer = JSON.stringify(data);
							return true;
						}, param);
						
					} ,
					showPick:function(e){
						return !IsNull(this.data.seen) && this.data.seen;
					},
					addItem : function(e) {
						if (IsNull(this.data.items)) {
							this.data.items = [];
						}
						if(this.data.items.length>=15){
							return;
						}
						//this.data.items.push({	"no":String.fromCharCode(65+ this.data.items.length), "title":"", "id":guidGenerator()});
						this.data.items.push({
							"no" : String.fromCharCode(65 + this.data.items.length),
							"title" : "",
							"id" : guidGenerator(),
						});
					},
					deleteItem : function(e) {
						var itemLength = this.data.items.length;

 						

						if (itemLength > 0) {
							for (var i = itemLength - 1; i >= 0; i--) {

								if (this.data.items[i]["id"] == e.target.id) {
 									this.data.items.splice(i, 1);
								}
							}
						}
						 						
						var picked="";//记录新答案的选项no
						var pickedArray=[];//记录新答案选项no数组

						//重命名item orderName "no" 
						for (var i = 0; i <this.data.items.length; i++) {
							
                            var currentNo=String.fromCharCode(65 + i);

							if (this.data.questiontype === 'selectquestionexam') {//单选题
								if (!IsNull(this.data.picked) && this.data.picked == this.data.items[i]["no"]) {//原始答案不为空，则记录原始答案的选项-选项id键值对
									picked=currentNo;
								}

							} else {//多选题

								if (!IsNull(this.data.pickedAnswers) && this.data.pickedAnswers.length > 0 &&
									this.data.pickedAnswers.indexOf(this.data.items[i]["no"]) > -1) {//原始答案数组不为空，则记录原始答案的选项-选项id键值对
									pickedArray.push(currentNo);
								}

							}

							this.data.items[i]["no"]=currentNo;
						}

 
						//赋值新答案
						if (this.data.questiontype === 'selectquestionexam') {//单选题
							this.data.picked=picked;
						} else {//多选题
							this.data.pickedAnswers=pickedArray;
						}	
						
					}
				},
				mounted() {
					
				}
			});
		}
		 
	};

</script>
<style>
	.selectquestionTemplate .el-select .el-input input{
		padding-top: 2px;
	    padding-bottom: 2px;
	    height: 32px;
	}
	.selectquestionTemplate .el-select .el-input__icon{
		line-height: 32px;
	}
	.selectquestionTemplate .btn-delete{
		margin-top: 12px;
    	margin-left: 20px;
	}
	.selectquestionTemplate .inputWrapCom{
		padding-bottom: 12px;
	}
	.selectquestionTemplate .el-select{
		width: 300px;
	}
</style>
