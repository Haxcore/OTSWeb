
<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 

<style>
	.videoInputWrapCom{
		min-width: 300px;
		display: flex;
		padding-bottom: 20px;
	}
	.videoInputLabel{
		width: 132px;
		text-align: right;
		padding-right: 10px;
		display: flex;
		justify-content: flex-end;
		line-height: 20px;
		padding-top: 5px;
	}
	.videoFileDif{
		padding: 5px 10px 0 0;
	}
	.showVideoName{
		word-break: break-all;
	}

	.delBtn {
		margin-left: 20px;
		color: red;
	}

	.selectItemInput{
		margin: 0 5px;
	}
	
	.selectItem{
		width : 100px;
	}

	.formTable .row{
        padding: 5px 0;
	}
	.el-input__icon{
		line-height: 30px !important;
	}
	input[type="file"] {
		display: block;
	}
	.el-tooltip__popper {
		white-space: pre-line;
		line-height: 20px;
	}
</style> 
<template id="fileSourseTemplate">
	<form enctype="multipart/form-data" class="formTable">
		<!-- 改版 -->
		<div class="container-fluid">
			<!-- 公共 start -->
			<div class="row">
				<div class="col-md-5">
					<div class="col-md-4" >
						<spring:message code="auto_964" />:<span style="color: red">*</span>
					</div>
					<div class="col-md-8">
						<input class="needcheck required form-group"
							:disabled="data.funcType!=='copy' && data.type==='otstraintask' && data.hasMember"
							v-model="data.name" style="width:100%" ></input>
					</div>
				</div>
				<div class="col-md-7">
					<div class="col-md-4" v-if="data.type=='otstraintask' || data.type == 'otstraintaskpractice' ">
						<spring:message code='auto_2042'/>(<spring:message code='auto_1792'/>):<span style="color: red">*</span>
					</div>
					<div class="col-md-4" v-else>
						<spring:message code="auto_2043" />(<spring:message code="auto_2555" />):
					</div>
					<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
					<input type="number" min="0" class="needcheck required" id="minviewTime" name="minviewTime"
							@keydown="handleInput($event,'minviewTime')"
							@change="timeChange($event,'minviewTime')"
							@paste.prevent="handlePaste"
							v-model="data.minviewTime"  style="flex: 1;"/> 
							<span style="padding-left: 5px;">	<spring:message code="auto_1792" />	</span>
					</div>
				</div>
			</div>
			<div class="row" v-show="data.type !== 'otstraintaskpractice'">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="auto_2556" />:
					</div>
					<div class="col-md-8">
						<select v-model="data.finishtype" style="width:100%">
							<option value="1">
								<spring:message code="auto_1731" />
							</option>
							<option value="2">
								<spring:message code="auto_1732" />
							</option>
						</select>
					</div>
				</div>
				<div class="col-md-7" v-if="data.finishtype=='2'">
					<div class="col-md-12">
						<p style="display: flex;align-items: center;">
							<el-date-picker value-format="yyyy-MM-dd HH:mm:ss" v-model="data.startTime" type="datetime"
								placeholder="<spring:message code='0000_required'/> <spring:message code='0000_starttime'/>"
								:picker-options="pickerOptions0"></el-date-picker>
								<span style="margin: 0 10px;"><spring:message code="auto_1800" /></span>
							<el-date-picker value-format="yyyy-MM-dd HH:mm:ss" v-model="data.endTime" type="datetime"
								placeholder="<spring:message code='0000_required'/>  <spring:message code='0000_endtime'/>"
								:picker-options="pickerOptions1"></el-date-picker>
						</p>
					</div>
				</div>
			</div>
			<!-- 文档&视频任务 在线验证 -->
			<div class="row" v-show="data.type == 'videotask' || data.type == 'wordtask'">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="y_0105" />:
					</div>
					<div class="col-md-8">
						<select v-model="data.checkOnlinePermission" style="width:100%">
							<option :value="true">
								<spring:message code="auto_676" />
							</option>
							<option :value="false">
								<spring:message code="auto_677" />
							</option>
						</select>
					</div>
				</div>
				<div class="col-md-7" v-if="data.checkOnlinePermission">
					<div class="col-md-4">
						<spring:message code="y_0106" />:
						<el-tooltip :content="tooltipContent" placement="top">
							<i class="el-icon-question" style="color: #ff9900"></i>
						</el-tooltip>
					</div>
					<div class="col-md-8">
						<input type="number" min="1" class="needcheck required" id="checkOnlineTime" name="checkOnlineTime"
							@keydown="handleInput($event,'checkOnlineTime')"
							@paste.prevent="handlePaste"
							v-model="data.checkOnlineTime" style="width: 100%;"/> 
					</div>
				</div>
			</div>
			<div class="row" v-show="data.type === 'otstraintask'">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="auto_2050" />:
					</div>
					<div class="col-md-8">
						<select style="width:100%" @change="changeFix">
							<option value="true" :selected="data.canFix">
								<spring:message code="auto_676" />
							</option>
							<option value="false" :selected="!data.canFix">
								<spring:message code="auto_677" />
							</option>
						</select>
					</div>
				</div>
				<div class="col-md-7" v-if="data.canFix">
					<div class="col-md-4">
						<spring:message code="auto_2051" />:
					</div>
					<div class="col-md-8">
						<input class="form-control" type="number" min="1" max="10000"
							@keydown="handleInput($event,'fixTime')"
							@change="timeChange"  id="fixTime"
							v-model="data.fixTime" style="width:100%"/>
					</div>
					
				</div>
			</div>
			<div class="row">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="auto_2047" />:
					</div>
					<div class="col-md-8">
						<input type="checkbox" id="checkbox" v-model="data.mustDone">
					</div>
				</div>

				<div class="col-md-7">
					<div class="col-md-4">
						<spring:message code="z_0240" />:
					</div>
					<div class="col-md-8">
						<select v-model="data.needsign" style="width:100%">
							<option value="0">
								<spring:message code="auto_677" />
							</option>
							<option value="1">
								<spring:message code="auto_676" />
							</option>
						</select>
					</div>
				</div>
			</div>
			<div class="row">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="z_0262" />:
					</div>
					<div class="col-md-8">
						<input class="form-control" type="number" min="0" max="100"
							 id="weight"
							@keydown="handleInput($event,'weight')"
							@paste.prevent="handlePaste"
							v-model="data.weight" style="width:100%"/>
					</div>
				</div>
				<!-- <div class="form-group">
								<label class="control-label col-md-3"><spring:message code="z_0263" />:</label>
								<div class="col-md-9">
									<input class="form-control" type="number" min="0" v-model="data.tTime" />
								</div>
							</div> -->

				<div class="col-md-7">
					<div class="col-md-4">
						<spring:message code="z_0257" />:
					</div>
					<div class="col-md-8">
						<select v-model="data.trainRequirements" style="width:100%">
							<option value="1">
								<spring:message code="z_0258" />
							</option>
							<option value="2">
								<spring:message code="z_0259" />
							</option>
							<option value="3">
								<spring:message code="z_0260" />
							</option>
							<option value="4">
								<spring:message code="z_0261" />
							</option>
						</select>
					</div>
				</div>
			</div>
			<div class="row" v-show=" data.type !== 'otstraintaskpractice' && data.type!=='otstraintask' ">
				<div class="col-md-5">
					<div class="col-md-4">
						<spring:message code="auto_2553" />:<span style="color: red">*</span>
					</div>
					<div class="col-md-8">
						<select id="TaskVideoDlg_fromtype" v-model="data.fromtype" class="form-group"
							@change="fromChange" style="width:100%">
							<option value="1">
								<spring:message code="auto_912" />
							</option>
							<option value="2">
								<spring:message code="auto_2554" />
							</option>
						</select>
					</div>
				</div>
				<div class="col-md-7">
					<div class="col-md-4">
						<spring:message code="auto_2052" />:
					</div>
					<div class="col-md-8">
						<input class="form-control" type="text" v-model="data.profile" style="width:100%" />
					</div>
				</div>
			</div>
			<!-- 公共 end -->


		<div>
			<div class="row" v-if="data.type=='videotask'">
				<div class="col-md-12">
					<div class="control-label col-md-12">{{addtype}}: <span style="color: red">*</span>
					</div>
				</div>
				<div class="col-md-12">
					<div class="col-md-12 file-array"
						style="display: flex; flex-direction: column;border: 1px solid #b5b5b5; padding: 3px;">
				
						<div v-for="(item ,i) in data.fileList" :key="i" class="diF videoFileDif">
				
							<template>
								<a class="file" v-if="data.fromtype=='1'" style="flex: 1;"> 
									<span
										class="showVideoName">{{item.fileName!=null && item.fileName != undefined
										&&item.fileName!=""?item.fileName: "<spring:message code='auto_626' />"}}
									</span>
									<input v-if="!item.fileName"  ref="localUpload" type="file" v-bind:accept='fileAccept_a'
										class="form-group needcheck required" v-bind:itemid='item.id' v-on:change="itemFileChange" />
								</a>
								<a v-on:click="itemSelectFromOther" class="file" v-if="data.fromtype=='2'" style="flex: 1;"> <!-- 视频的新增和编辑-->
									<span class="showVideoName" v-bind:itemid='item.id'>
										{{item.filename!=null&& item.filename !=
										undefined&&item.filename!=""?item.filename: "<spring:message code='auto_626' />"}}
									</span>
								</a>
							</template>
				
							<template class="videoInputWrapCom">
								<div class="videoInputLabel">
									<span class="labelName">
										<spring:message code='auto_1659' />:
									</span>
								</div>
								<div class="inputCont selectItemInput">
									<select v-bind:itemid='item.id' v-model="item.lectureid" class="form-group selectItem"
										@change="itemLecChange">
										<option v-for="ioption in data.options" :value="ioption.key">
											{{ioption.value}}
										</option>
				
									</select>
								</div>
							</template>
				
							<template>
								<a style="padding: 4px 10px;" v-on:click="deleteItem">
									<i class="glyphicon glyphicon-trash" style="vertical-align: middle;" v-bind:id='item.id'>
										<spring:message code='auto_2603' />
									</i>
								</a>
							</template>
				
							<div class="statusWrap" style="width: 60px; padding: 6px 10px;">
								<div v-if="item.status === 'loading'" :class="item.progress ? 'progress icon' : 'loadingBgIcon icon'">
									{{item.progress}}</div>
								<div v-else-if="item.status === 'error'" class="errorBgIcon icon"></div>
								<div v-else-if="item.status === 'success'" class="successBgIcon icon"></div>
							</div>
				
						</div>
				
						<a style="padding-top: 5px;width: fit-content;" v-on:click="addItem"><i class="glyphicon glyphicon-plus">
								<spring:message code='auto_2604' />
							</i></a>
					</div>
				</div>

			</div>
			<div v-else-if="data.type=='otstraintask' || data.type == 'otstraintaskpractice'">
				<div class="row">
					<div class="col-md-5">
						<div class="col-md-4"> <spring:message code='2001_22'/>: </div>
						<div class="col-md-8">
							<input class="form-control" type="text" style="width:100%"
								v-model="data.scene"
								id="scene" name="scene"></input>
						</div>
					</div>
					<div class="col-md-7">
						<div class="col-md-4">
							<spring:message code='x_0689'/>:
						</div>
						<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
							<input v-model="data.remindertime"
								@change="timeChange"
								@keydown="handleInput($event,'remindertime')"
								@paste.prevent="handlePaste"
								id="remindertime"
							 	type="number" min=0 class="needcheck required"  style="flex: 1;"/>
						</div>
					</div>
				</div>
				<div class="row" v-if="data.type=='otstraintask' ">
					<div class="col-md-5">
						<div class="col-md-4"> 
							<spring:message code="auto_2046" />(%):<span style="color: red">*</span>
						</div>
						<div class="col-md-8">
							<input class="form-control" type="number" min="0" max="100"
								@keydown="handleInput($event,'passRate')"
								@paste.prevent="handlePaste"
								id="passRate"
								v-model="data.passRate" style="width:100%"/>
						</div>
					</div>
					<div class="col-md-7">
						<div class="col-md-4">
							<spring:message code='x_0690'/>:
						</div>
						<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
							<select v-model="data.reviewShow" style="width:100%">
								<option value="true">
									<spring:message code="auto_676" />
								</option>
								<option value="false">
									<spring:message code="auto_677" />
								</option>
							</select>
						</div>
                    </div>

				</div>

				<div class="row">
					<div class="col-md-5">
						<div class="col-md-4">
							<spring:message code='y_0028'/>:
						</div>
						<div class="col-md-8" >
							<input type="text"
							   v-model="data.subProcess"
							   style="width: 100%;"
							   class="needcheck required"
							   placeholder=''
							/>
						</div>
					</div>
					<div class="col-md-7">
						<div class="col-md-4">
							<spring:message code='y_0029'/>:
						</div>
						<div class="col-md-8">
							<input type="text"
							   v-model="data.dataConmmu"
							   style="width: 100%;"
							   class="needcheck required"
							   placeholder=''
							/>
						</div>
					</div>
				</div>
				<div class="row">
					<div class="col-md-5">
						<div class="col-md-4">
							<spring:message code='0000_root'/>:<span style="color: red">*</span>
						</div>
						<div class="col-md-8" >
							<spring:message code='z_0136'/>
							<input type="radio"
								   value="custom"
								   v-model="data.selectProType"
								   v-on:change="()=>{selectTypeChange('custom')}"
								   class="needcheck required"/>
							<spring:message code='auto_975'/>
							<input type="radio" value="template"
								   v-model="data.selectProType"
								   v-on:change="()=>{selectTypeChange('template')}"/>
						</div>
					</div>
					<div class="col-md-7" v-if="data.selectProType == 'template'">
						<div class="col-md-4">
							<spring:message code='auto_975'/>:<span style="color: red">*</span>
						</div>
						<div class="col-md-8" >
							<input type="text"
								   v-model="data.templateVal"
								   @click="openSelOTSTemplate"
								   readonly
								   style="width: 81%"
								   placeholder='<spring:message code="0000_clickselect"/>'
							/>
							<button  @click="onClear('templateVal')"
									 type='button' class="btn btn-primary btn-minier" id="clear_ots">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
				<div class="row" v-if="data?.selectProType != 'template'">
					<div class="col-md-5" style="margin-top: 10px;">
						<div class="col-md-4">
							<spring:message code='x_0691'/>:
						</div>
						<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
							<select v-model="data.canLoadSnapshot" style="width:100%">
								<option value="true">
									<spring:message code="auto_676" />
								</option>
								<option value="false">
									<spring:message code="auto_677" />
								</option>
							</select>
						</div>
					</div>
					<div class="col-md-7" style="margin-top: 10px;">
						<div class="col-md-4">
							<spring:message code='x_0692'/>:
						</div>
						<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
							<select v-model="data.canChangeKM" style="width:100%">
								<option value="true">
									<spring:message code="auto_676" />
								</option>
								<option value="false">
									<spring:message code="auto_677" />
								</option>
							</select>
						</div>
					</div>
					<div class="col-md-5" style="margin-top: 10px;">
						<div class="col-md-4">
							<spring:message code='x_0693'/>:
						</div>
						<div class="col-md-8" style="display: flex;	flex-direction: row;align-items: center;">
							<select v-model="data.canReplay" style="width:100%">
								<option value="true">
									<spring:message code="auto_676" />
								</option>
								<option value="false">
									<spring:message code="auto_677" />
								</option>
							</select>
						</div>
					</div>
				</div>
				<div class="row" v-if="data?.selectProType != 'template'">
					<div class="col-md-5">
						<div class="col-md-4">
							<spring:message code='x_0694'/>:<span style="color: red">*</span>
						</div>
						<div class="col-md-8" >
							<input type="text"
								v-model="data.project"
								@click="openSelOTSProject"
								readonly
								style="width: 72%"
								class="needcheck required"
								placeholder='<spring:message code="0000_required"/>' 
							/>
							<button  @click="onClear('project')" type='button' class="btn btn-primary btn-minier" 
								id="clear_project"
								:disabled="data.funcType!=='copy' && data.type==='otstraintask' && data.hasMember"
								>
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
					<div class="col-md-7">
						<div class="col-md-4">
							<!-- HMI工程:<span style="color: red">*</span> -->
							<spring:message code='x_0696'/>:
						</div>
						<div class="col-md-8" >
							<input type="text"
								   v-model="data.hmi"
								   @click="openSelOTSHMIProject"
								   readonly
								   style="width: 72%"
								   placeholder='<spring:message code="0000_clickselect"/>'
							/>
							<button  @click="onClear('hmi')"
									 :disabled="data.funcType!=='copy'&&  data.type==='otstraintask' && data.hasMember"
									 type='button' class="btn btn-primary btn-minier" id="clear_hmi">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
				<div class="row">
					<div class="col-md-5">
						<div class="col-md-4">
							<spring:message code='x_0697'/>:
						</div>
						<div class="col-md-8" >
							<el-select v-model="data.maxSpeed" placeholder="<spring:message code='auto_626'/>" style="min-width:0;width: 100%;">
								<el-option v-for="(speed,index) in speedOptions" :key="index"
									:label="speed.label"  
									:value="speed.value"
								></el-option>
							</el-select>
						</div>
					</div>
					<div class="col-md-7">
						<div class="col-md-4">
							<spring:message code='x_0695'/>:<span style="color: red">*</span>
						</div>
						<div class="col-md-8">
							<input type="text"
								   v-model="data.km"
								   @click="openSelOTSSubject"
								   readonly
								   style="width: 81%"
								   class="needcheck required"
								   placeholder='<spring:message code="0000_required"/>'
							/>
							<button  @click="onClear('km')"
									 :disabled="data.funcType!=='copy'&& data.type==='otstraintask' && data.hasMember"
									 type='button' class="btn btn-primary btn-minier" id="clear_km">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<div class="row" v-else>
				<div class="col-md-12">
					<div class="control-label col-md-2">{{addtype}}: <span style="color: red">*</span>
					</div>
					<div class="col-md-10">
						<a class="file" v-if="data.fromtype=='1'"> <span
								class="showVideoName">{{data.fileName!=null&&data.fileName!=""?data.fileName:'<spring:message code="auto_626" />'}}
							</span><span class="delBtn" @click="deleteFile" v-if="data.fileName!=null&&data.fileName!=''">删除</span>
							<input v-if="!data.fileName"  ref="localUpload" type="file" v-bind:accept='fileAccept_a' class="form-group needcheck required"
								v-on:change="fileChange" />
						</a> 
						<a v-on:click="selecct_fromOther" class="file" v-if="data.fromtype=='2'"> <span
								 class="showVideoName">{{data.otherName!=null&&data.otherName!=""?data.otherName:'<spring:message code="auto_626" />'}}<!--文档的新增和编辑 -->
							</span>
						</a>
			     	</div>
				</div>
			</div>
		</div>
		</div>
	</form>
</template>

<script type="text/javascript">
	var langStr = getLangCode();
	if (langStr === "EN") {
		ELEMENT.locale(ELEMENT.lang.en);
	}
	function InitFileSourseInner() {
		
		Vue.component('file-form', {
			template : $('#fileSourseTemplate').html(),
			props : {
				data :null,
				addtype:"",
				fileAccept:"",
				type:"",
				pickerOptions0: {        
					disabledDate: time => {
						
							if (this.data.endTime != "" && this.data.endTime) {
								let timeStr = new Date(this.data.endTime.toString().replace(/-/g, "/"));
								return time.getTime() > timeStr;
							} else {
								return "";
							}
						}
					},//picker0
				pickerOptions1: {
					disabledDate: time => {

						if (this.data.startTime != "" && this.data.startTime) {
							let timeStr = new Date(this.data.startTime.toString().replace(/-/g, "/"));
							return time.getTime() < timeStr;
						} else if (this.data.startTime == "") {
							return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
						} else {
							return "";
						}
					}
				}//picker1
			},
			data(){
				return{
					tooltipContent: getLanguage('x_0698'),
					fileAccept_a:this.fileAccept,
					speedOptions:[
						{label:'2x',value:'2'},
						{label:'3x',value:'3'},
						{label:'4x',value:'4'},
						{label:'5x',value:'5'},
						{label:'10x',value:'10'},
						{label:'20x',value:'20'},
						{label:'50x',value:'50'},
					],
					templateId: '',
					selectProType: 'custom',
					templateVal: '',
					projectName: '',
					factory: '',
				}
			},
			watch: {
					data:function(value) {
						this.$nextTick(function(){ //数据渲染完成后的回调
							if(IsNull(this.data.fileName) && this.$refs.localUpload){
								this.$refs.localUpload.value ='';
							}
						});
						
					},
					fileAccept_a:function(value) {
						value=this.data.type;
						if(value=='wordtask'){
							this.fileAccept_a= 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.presentationml.presentation,application/vnd.openxmlformats-officedocument.wordprocessingml.document';
						}else if(value=='videotask'){
							
							this.fileAccept_a= 'audio/mp4, video/mp4';
							
						}else if(value=='scromtask'){
							
							this.fileAccept_a= 'application/zip';
						}

					}
					},
			methods : {

				fromChange:function(e){

					if (this.data.type == "videotask") {
						//切换来源，删除原来的视频数字数据
						if (!IsNull(this.data.fileList)) {
							var itemLength = this.data.fileList.length;
							if (itemLength > 0) {
								for (var i = itemLength - 1; i >= 0; i--) {
									this.data.fileList.splice(i, 1);
								}
							}
						
						}
						this.data.fileList.push({
								"id": guidGenerator()
							});
					}
					
					
				},
				changeFix:function(e){
					this.data.canFix = e.target.value ==='true'
					this.data.fixTime = 1
				},
				fileChange:function(e){
					console.log(e);
				
					this.data.file=e.target.files[0];
					
					this.data.fileName=e.target.value;
				},
				downloadFile:function(e) {//提交
					console.log(this);
					if(!!this.data.add){
						return;
					}
					window.location.href="/mainFrame/trainWeb/Course/downloadFile?taskId="+
					this.data.taskId;
				},
				selecct_fromOther:function(e){
					
					var _this=this;
					var paramData = {
						"url" : "/mainFrame/trainWeb/selectKnowledgeFile",
						"type":this.type,
						"multiselect":false
					};
					top.openKnowledgeSelect(function(param) {
						
						_this.data.otherName=param[0]["filename"];
						_this.data.otherId=param[0]["id"];
						
					}, paramData)
				},
				handleInput:function(e,type) {

					let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
					if (!a || e.shiftKey ) { e.preventDefault(); }
					if(type =='checkOnlineTime'){
						let num = Number(this.data.minviewTime) / Number(this.data.checkOnlineTime)
						if(num <=2 ){
							this.$message.warning(getLanguage('x_0317'))
							return
						}
					}

				},
				handlePaste(e){
					e.preventDefault();// 阻止默认粘贴行为
				},
				timeChange:function(e,type){

				},
				addItem : function(e) {
					if (IsNull(this.data.fileList)) {
						this.data.fileList = [];
					}
					// if(this.data.fileList.length>=10){
					// 	return;
					// }
					this.data.fileList.push({
						"id":guidGenerator()
					});
				},
				deleteItem:function(e){
					
					var itemLength = this.data.fileList.length;

					if (itemLength > 0) {
						for (var i = itemLength - 1; i >= 0; i--) {
							if (this.data.fileList[i]["id"] == e.target.id) {
								this.data.fileList.splice(i, 1);
								break;
							}
						}
					}
				},
				itemFileChange:function(e){
						
					console.log('itemFileChange',e);
					var id =e.target.getAttribute("itemid");
					if(IsNull(id)){
						return;
					}
					var itemLength = this.data.fileList.length;
					if (itemLength > 0) {
						for (var i=0;i < itemLength ;i++) {
							if (this.data.fileList[i]["id"] == id) {
								
							
								var params=this.data.fileList[i];
								params={...params,file: e.target.files[0],fileName:e.target.value.substring(e.target.value.lastIndexOf("\\") + 1)}
								this.data.fileList.splice(i,1,params);

								break;
							}
						}
					}					 
				},
				itemLecChange:function(e){
					var id =e.target.getAttribute("itemid");
					var that= this;
					var itemLength = that.data.fileList.length;

					
					if (itemLength > 0) {
					for (var i = 0; i < itemLength; i++) {
						if (that.data.fileList[i]["id"] == id) {

							var params = that.data.fileList[i];


							var lecname = "";
							if (that.data.options) {
								that.data.options.forEach(element => {
									if (element.key === e.target.value) {
										lecname = element.value;
										return true;
									}

								});
							}
							
							params = { ...params, lectureName: lecname, lectureid: e.target.value }
							that.data.fileList.splice(i, 1, params);

							break;
						}
					}
				}
				},
				chooseLecture:function(e){
						
						console.log(e);
						var id =e.target.getAttribute("itemid");
						if(IsNull(id)){
							return;
						}

						var that= this;

						// 打开讲师的选择对话框
						openSelecteTeacher(function (data) { //打开讲师选择对话框窗口
								
							var itemLength = that.data.fileList.length;
							if (itemLength > 0) {
								for (var i = 0; i < itemLength; i++) {
									if (that.data.fileList[i]["id"] == id) {

										var params = that.data.fileList[i];
										params = { ...params, lectureName: data.name, lectureid: data.id }
										that.data.fileList.splice(i, 1, params);

										break;
									}
								}
						}	
					},{"isMul":"0"});										 
					},
				itemSelectFromOther:function(e){
					
					var id =e.target.getAttribute("itemid");
						if(IsNull(id)){
							return;
						}

					var that= this;

					var paramData = {
						"url" : "/mainFrame/trainWeb/selectKnowledgeFile",
						"type":this.type,
						"multiselect":true
					};
					top.openKnowledgeSelect(function(param) {
						console.log('param',param);
						var itemLength = that.data.fileList.length;
						if (itemLength > 0) {
							for (var i = 0; i < itemLength; i++) {
								if (that.data.fileList[i]["id"] == id) {

									var list = [];
									
									if(param.length>0){
										for (var j = 0; j < param.length; j++) {
											list.push({
												id: guidGenerator(),
												otherName: param[j]["filename"],
												otherId: param[j]["id"],
												filename: param[j]["name"]
											})
											that.data.fileList.splice(i, 1, ...list);
										}
									}
									that.data.fileList = [...new Set(that.data.fileList)]
									break;
								}
							}
						}
						
						
					}, paramData)
					
				},
				onClear(temp){
					this.data[temp] = ''
					if(temp =='project'){
						this.data.km = ''
					}
				},
				openSelOTSProject(){
					let _this = this
					if(this.data.funcType!=='copy' && this.data.type==='otstraintask' && this.data.hasMember) return

					let url = '/mainFrame/OtsWeb/queryCloudOTSAllProject'
					let	type = 'type_project'
					let	postData = {
						querycolumn: JSON.stringify([ 'id', 'name']),
						idcolumn: "id",
						projectName:"",
						sidx: "name",
						sord: 'desc',
					}
					let	labelList=[
						{label:'<spring:message code="2001_29" />'}
					]
					let filterLbale = [{label:'<spring:message code="2001_29" />',key:'projectName'}]
					
					top.InitselectTableControl(function (data) {
						let isList = Array.isArray(data);
						let selected = isList ? data[0]?.cell[1] : data?.cell[1]
						if(_this.data.project !== selected){
							_this.data.km = ''
						}
						_this.data.project =  data[0]?.cell[1] || data?.cell[1]
						_this.data.templateId = ''
						_this.data.templateVal = ''
						_this.data.projectName = ''
						_this.data.factory = ''
			
					},url, type , postData, labelList,filterLbale,'<spring:message code="2001_44" />','single',{selectdName:_this.data?.project})
					
				},
				selectTypeChange(data){
					debugger
					this.data.selectProType = data
				},
				openSelOTSSubject(){
					let _this = this
					if(this.data.funcType!=='copy' && this.data.type==='otstraintask' && this.data.hasMember) return

					if(_this.data.selectProType == 'custom'){
						if(!_this.data.project || _this.data.project == ''){
							_this.$message.warning(getLanguage('z_0750'))
							return
						}
					}else{
						if(!_this.data.templateId){
							_this.$message.warning(getLanguage('z_0750'))
							return
						}
					}

					let url = '/mainFrame/OtsWeb/queryCloudOTSAllSubject'
					let	type = 'type_subject'
					let	postData = {
						querycolumn: JSON.stringify([ 'id', 'name']),
						idcolumn: "id",
						projectName:_this.data.project,
						sidx: "name",
						sord: 'desc',
					}
					let	labelList=[
						{label:'<spring:message code="2001_30" />'}
					]
					let filterLbale = [{label:'<spring:message code="2001_30" />',key:'km'}]
					let date = new Date()
					let month1 = date.getMonth()+1
					let month = month1 >= 10 ? month1 : '0'+month1
					let day = date.getDate()

					top.InitselectTableControl(function (data) {
						_this.data.km = data[0]?.cell[1] || data?.cell[1]
						_this.data.scene = IsNull(_this.data.scene) ? _this.data.km+month+day : _this.data.scene
					},url, type , postData, labelList,filterLbale,'<spring:message code="2001_45" />','single',{selectdName:_this.data?.km})

				},
				openSelOTSHMIProject(){
					let _this = this
					if(this.data.funcType!=='copy' && this.data.type==='otstraintask' && this.data.hasMember) return

					let url = '/mainFrame/OtsWeb/queryOTSHMIList'
					let	type = 'type_hmi'
					let	postData = {
						querycolumn: JSON.stringify([ 'id', 'name']),
						idcolumn: "id",
						name:'',
						sidx: "id",
						sord: 'desc',
					}
					let	labelList=[
						{label:'HMI<spring:message code="2001_29" />'}
					]
					let filterLbale = [{label:'HMI<spring:message code="2001_29" />',key:'name'}]
					
					top.InitselectTableControl(function (data) {
						_this.data.hmi = data[0]?.cell[1] || data?.cell[1]
						_this.data.templateId = ''
						_this.data.templateVal = ''
						_this.data.projectName = ''
						_this.data.factory = ''

					},url, type , postData, labelList,filterLbale,'HMI<spring:message code="2001_26" />','single',{selectdName:_this.data?.hmi})
				},
				openSelOTSTemplate(){
					let _this = this
					// if(this.data.funcType!=='copy' && this.data.type==='otstraintask' && this.data.hasMember) return

					let url = '/mainFrame/OtsWeb/queryOTSTrainTemplate'
					let	type = 'OTSProject'
					let	postData = {
						name: ''
						// querycolumn: JSON.stringify([ 'id', 'name']),
						// idcolumn: "id",
						// name:'',
						// sidx: "id",
						// sord: 'desc',
					}
					let	labelList=[
						{label:'<spring:message code="4000_16" />', dataIndex: 'name'},
						{label:'OTS<spring:message code="2001_29" />', dataIndex: 'otsProjectName'},
						{label:'HMI<spring:message code="2001_29" />', dataIndex: 'hmiProjectName'}
					]
					let filterLbale = [{label:'<spring:message code="2001_29" />',key:'name'}]

					let date = new Date()
					let month1 = date.getMonth()+1
					let month = month1 >= 10 ? month1 : '0'+month1
					let day = date.getDate()
					top.InitselectTableControl(function (data) {
						console.log("选择数据" + data)
						_this.data.templateVal = data[0]?.name
						_this.data.templateId = data[0]?.id
						_this.data.projectName = data[0]?.projectName
						_this.data.factory = data[0]?.factory
						_this.data.project = data[0]?.otsProjectName
						_this.data.hmi = data[0]?.hmiProjectName
						_this.data.km = data[0]?.subject
						_this.data.scene = IsNull(_this.data.scene) ? _this.data.km+month+day : _this.data.scene
						_this.data.canLoadSnapshot = data[0]?.isLoadgk
						_this.data.canChangeKM = data[0]?.checkClass
						_this.data.canReplay = data[0]?.isReload

					},url, type , postData, labelList,filterLbale,'<spring:message code="2001_26" />','single',{selectdName:""})
				},
				deleteFile(){
					this.data.file='';
					
					this.data.fileName='';
				}
			},
			mounted: function () {
				this.fileAccept_a=this.data.type;
			}
		});
	}
</script>
