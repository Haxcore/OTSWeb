<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>

	<%@ include file="../../commonResource/jsp/head.jsp" %>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<link rel="stylesheet" href="./index.css" type="text/css" />
	<%@ include file="./KnowledgeAnalyzePage.jsp" %>
	<%@ include file="./KnowledgeTypeMgr.jsp" %>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

	<style>
		body{
			background: #ecf0f5 !important;
		}
	</style>
</head>

<body>
<form>
	
	<div id="knowLedgePageDom">
		<div class="know_header">
			<div class="know_header_left">
				<span v-for="(item,index) in tabList" :key="item.key" 
					v-cloak 
					v-if="item.hasRight"
					:style="{color:activeTab == item.key ? '#555' :'#acacac'}"
					@click="handleTab(item.key)"
				>{{item.name}}</span>

			</div>
			<div class="know_header_right" v-if="activeTab!=='Analyze' && activeTab!=='typeMgr' ">
				<span @click="changeSidx('click')"><spring:message code='x_0585'/></span>
				<span style="display: flex;flex-flow: column;margin-left: 4px;" @click="changeSidx('click')">
					<i class="el-icon-caret-top" :style="{color:clickSidx ? '#ffbc37' :'#acacac'}" style="line-height: 6px;"></i>
					<i class="el-icon-caret-bottom" :style="{color:clickSidx==false ? '#ffbc37' :'#acacac'}" style="line-height: 10px;"></i>
				</span>
			
				<span style="margin-left: 20px;" @click="changeSidx('collect')"><spring:message code='x_0584'/></span>
				<span style="display: flex;flex-flow: column;margin-left: 4px;" @click="changeSidx('collect')">
					<i class="el-icon-caret-top" :style="{color:collectSidx ? '#ffbc37' :'#acacac'}" style="line-height: 6px;color: #ffbc37;"></i>
					<i class="el-icon-caret-bottom" :style="{color:collectSidx==false ? '#ffbc37' :'#acacac'}" style="line-height: 10px;"></i>
				</span>
			</div>
		</div>

		<div v-if="activeTab !== 'Analyze' && activeTab !== 'typeMgr'">
			<div class="knowledge_operNav">
				<div>
					<button class="knowAdd" @click="handleSigleAdd"><spring:message code='0000_title_add'/></button>
					<button class="knowAdd" @click="handleMultiAdd"><spring:message code='auto_2440'/></button>
					<button class="knowAdd" @click="handleMultiEdit"><spring:message code='x_0586'/></button>
					<button class="knowDelete" @click="handleMultiDelete('multi')"><spring:message code='auto_2447'/></button>
				</div>
				<el-form class="filterForm" inline :model="searchForm" style="display: flex;align-items: center;">
					<el-form-item label="">
						<el-checkbox v-model="searchForm.state"><spring:message code='x_0587'/></el-checkbox>
					</el-form-item>
					<el-form-item label="">
						<el-checkbox v-model="searchForm.myPublish"><spring:message code='x_0588'/></el-checkbox>
	
					</el-form-item>
					<!-- <el-form-item label="">
						<el-checkbox v-model="searchForm.myDownload"><spring:message code='x_0589'/></el-checkbox>
	
					</el-form-item> -->
					<el-form-item label="<spring:message code='4000_18'/>" v-if="activeTab ==7 || activeTab ==8 ">
						<el-select v-model="searchForm.resourceType" placeholder="<spring:message code='auto_626'/>">
							<el-option v-for="(option,index) in optionList" 
								:key = "option.value"
								:label = "option.label"
								:value = "option.value"
							></el-option>
						</el-select>
					</el-form-item>
					<el-form-item label="<spring:message code='4000_02'/>">
						<el-input placeholder="<spring:message code='z_0715'/>" v-model="searchForm.filterText"
							@focus="isPopoverVisible = true"
							@blur="isPopoverVisible = false"
						> </el-input>
						<el-popover
							class="popover_Tree"
							ref="popover"
							v-model="isPopoverVisible"
							placement="bottom-start"
							trigger="manual"
							popper-class="tree-dropdown"
							width="500px"
							>
							<el-tree
								ref="tree"
								:data="treeData"
								node-key="id"
								default-expand-all
								:current-node-key="currentNodeKey"
								:filter-node-method="filterNode"
								:props="{
									children: 'children',
									label:'label'
								}"
								@node-click="handleCheckChange($event,'filter')"
							></el-tree>
						</el-popover>
					</el-form-item>
					<el-form-item label="<spring:message code='4000_16'/>">
						<el-input v-model="searchForm.name"></el-input>
					</el-form-item>
					<button class="knowAdd" @click="getTableData(null)"><spring:message code='0000_query'/></button>
					<button class="knowAdd" @click="handlerClear"><spring:message code='0000_clear'/></button>
				</el-form>
			</div>
	
			<div style="background: #fff;height: calc(100vh - 150px);">
				<div  style="width: 95%;margin: 0 auto;">
	
					<el-table class="knowTable" 
						:data="tableData" 
						:row-class-name="rowClassName"
						:row-key="row => row.id"
						:selection="selection"
						@select="handleSelectionChange"
						@select-all="handleSelectionChange"
					>
						<el-table-column type="selection" width="55"></el-table-column>
						<el-table-column prop="name" label="<spring:message code='4000_16'/>" min-width="150" show-overflow-tooltip></el-table-column>
						<el-table-column label="<spring:message code='auto_638'/>" min-width="90">
							<template slot-scope="scope">
								<span style="color: #7e98ff;">{{scope.row.code}}</span>
							</template>
						</el-table-column>
						<el-table-column label="<spring:message code='4000_18'/>" min-width="90" show-overflow-tooltip>
							<template slot-scope="scope">
								<span style="color: #71d3b2;">{{scope.row.resourcetypetext}}</span>
							</template>
						</el-table-column>
						<el-table-column label="<spring:message code='4000_02'/>" min-width="150" show-overflow-tooltip>
							<template slot-scope="scope">
								<span style="color: #ffd067;">{{scope.row.type}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="viewcount" label="<spring:message code='x_0585'/>" min-width="100"></el-table-column>
						<el-table-column prop="collectcount" label="<spring:message code='x_0584'/>" ></el-table-column>
						<el-table-column prop="updatetime" label="<spring:message code='auto_2352'/>" min-width="150" show-overflow-tooltip></el-table-column>
						<el-table-column prop="lastEmployee" label="<spring:message code='auto_2453'/>" min-width="120"></el-table-column>
						
						<el-table-column prop="remark" label="<spring:message code='4000_44'/>" min-width="200" show-overflow-tooltip></el-table-column>
	
						<el-table-column label="<spring:message code='4000_07'/>" min-width="200">
							<template slot-scope="scope">
								<el-tooltip effect="dark" content="<spring:message code='auto_1540'/>" placement="top">
									<img src="/mainFrame/trainWeb/img/know_down.svg" alt="<spring:message code='auto_1540'/>" class="operBtn" @click="downloadfile(scope.row)">
								</el-tooltip>
								<el-tooltip effect="dark" content="<spring:message code='auto_1697'/>" placement="top">
									<img src="/mainFrame/trainWeb/img/know_view.svg" alt="<spring:message code='auto_1697'/>" class="operBtn" @click="openview(scope.row)">
								</el-tooltip>
								<el-tooltip effect="dark" content="<spring:message code='0000_title_del'/>" placement="top">
									<img src="/mainFrame/trainWeb/img/know_delete.svg" alt="<spring:message code='0000_title_del'/>" class="operBtn" style="width: 16px !important;" @click="handleMultiDelete(scope.row.id)">
								</el-tooltip>
								<el-tooltip effect="dark" content="<spring:message code='0000_title_edit'/>" placement="top">
									<img src="/mainFrame/trainWeb/img/know_edit.svg" alt="<spring:message code='0000_title_edit'/>" class="operBtn" @click="handleSingleEdit(scope.row)">
								</el-tooltip>
								<el-tooltip effect="dark" :content="scope.row.hasCollection == 0 ? collectTxt : cancleCollectTxt" placement="top">
									<img v-if="scope.row.hasCollection == 0" src="/mainFrame/trainWeb/img/know_collect.svg" :alt="collectTxt" class="operBtn" @click="collectResource(scope.row)">
									<img v-else src="/mainFrame/trainWeb/img/know_cancleCollect.svg" :alt="cancleCollectTxt" class="operBtn" @click="collectResource(scope.row)">
								</el-tooltip>
								<el-tooltip effect="dark" content="<spring:message code='auto_2085'/>" placement="top">
									<img src="/mainFrame/trainWeb/img/know_version.svg" alt="<spring:message code='auto_2085'/>" class="operBtn" @click="viewResourceVersion(scope.row)">
								</el-tooltip>
								
							</template>
						</el-table-column>
					</el-table>
					<el-pagination style="margin-top: 10px;display: flex;justify-content: flex-end;" 
						@size-change="handleSizeChange" 
						@current-change="handleCurrentChange"
						:current-page="pageIndex"
						:page-sizes="[15,30,50,100]"
						:page-size="pageSize"
						layout="total, sizes, prev, pager, next, jumper"
						:total="total">
					</el-pagination>
				</div>
				
			</div>
		</div>
		<div v-if="activeTab == 'Analyze'">
			<renderbarchart></renderbarchart>
		</div>
		<div v-if="activeTab == 'typeMgr'">
			<knowledgetypemgr></knowledgetypemgr>
		</div>
		
		
		
		<!-- 批量修改分类 -->
		<div id="multiUpdate" style="display: none">
			<form class="test">
				<div style="display: flex;align-items: center; margin: 20px auto;">
					<span style="margin-right: 10px;min-width:45px;"><spring:message code="4000_02" />：</span>
					<div style="flex: 1;">
						<el-input placeholder="<spring:message code='z_0715'/>" v-model="multiEdit.title"></el-input>
						<el-popover
							class="popoverDlg_Tree"
							ref="popover2"
							v-model="isPopoverVisible2"
							placement="bottom-start"
							trigger="manual"
							popper-class="tree-dropdown"
							>
							<el-tree
								ref="tree2"
								:data="treeData"
								node-key="id"
								default-expand-all
								:current-node-key="currentNodeKey2"
								:filter-node-method="filterNode"
								:props="{
									children: 'children',
									label:'label'
								}"
								@node-click="handleCheckChange($event,'multiedit')"
							></el-tree>
						</el-popover>
					</div>
				</div>
			</form>
			
		</div>

		<!-- 单个编辑/单个添加 -->
		<div id="resourceSetDlg" style="display: none">
			<el-form class="resourceForm" ref="addform" :model="addform" :rules="rules" label-width="100px">
				
				<el-form-item label="<spring:message code='z_0776'/>" prop="name">
				  	<el-input v-model="addform.name"></el-input>
				</el-form-item>
				<el-form-item label="<spring:message code='4000_02'/>：" prop="typeText">
					<el-input placeholder="<spring:message code='z_0715'/>" v-model="addform.typeText"
						@focus="isPopoverVisible3 = true"
						@blur="isPopoverVisible3 = false"
					> </el-input>
					<el-popover
						class="popover_Tree3"
						ref="popover3"
						v-model="isPopoverVisible3"
						placement="bottom-start"
						trigger="manual"
						popper-class="tree-dropdown"
						>
						<el-tree
							ref="tree3"
							:data="treeData"
							node-key="id"
							default-expand-all
							:current-node-key="currentNodeKey3"
							:filter-node-method="filterNode"
							:props="{ children: 'children', label:'label' }"
							@node-click="handleCheckChange($event,'add')"
						></el-tree>
					</el-popover>
				</el-form-item>
				<el-form-item label="<spring:message code='auto_2482'/>" prop="resourcetype">
					<el-select v-model="addform.resourcetype" placeholder="<spring:message code='auto_626'/>" style="width: 100%;" @change="changeFileType">
						<el-option v-for="(option,index) in optionList" 
							:key = "option.value"
							:label = "option.label"
							:value = "option.value"
						></el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="<spring:message code='auto_638'/>：">
					<el-input v-model="addform.code" placeholder="<spring:message code='x_0590'/>"></el-input>
			  	</el-form-item>
				<el-form-item label="<spring:message code='x_0591'/>：" prop="outurl" v-if="addform.resourcetype == 8">
					<el-input v-model="addform.outurl"></el-input>
				</el-form-item>
				<el-form-item label="<spring:message code='auto_2227'/>：" prop="file" v-if="addform.resourcetype != 8">
					<el-upload
						action=""
						:accept="acceptedFormats"
						:file-list="fileList"
						:limit="1"
						:before-upload="beforeUpload"
					>
						<el-button type="primary" size="mini"><spring:message code='y_0164'/></el-button>
					</el-upload>
				</el-form-item>
				<el-form-item label="<spring:message code='4000_44'/>：" >
					<el-input
						type="textarea"
						v-model="addform.remark"
						maxlength="50"
						show-word-limit
					></el-input>
				</el-form-item>
			</el-form>
		</div>

	</div>

	<!-- 预览 -->
	<div id="filedlg" style="display: none">
		<table id="fileTable"></table>
		<div id="fileTable_nav"></div>
	</div>

	

</form>


<script type="text/javascript">

	var urlparam = GetRequest()["type"];
	var knowLedgeVue = null
	var filedDlg = null
	var multiUpdateDlg = null
	var resourceSetDomDlg = null
	
	$(function () {
		var langStr = getLangCode();
		if (langStr === "EN") {
			ELEMENT.locale(ELEMENT.lang.en);
		}
		knowLedgeVue = new Vue({
			el: "#knowLedgePageDom",
			data() {
				return {
					activeTab:'7',
					currentNodeKey: null,
					currentNodeKey2:null,
					currentNodeKey3:null,
					isPopoverVisible: false,
					isPopoverVisible2:true,
					isPopoverVisible3:false,
					clickSidx:null,
					collectSidx:null,
					optionList:[],
					acceptedFormats:'',
					addform:{
						remark:'',
						name:'',
						code:'',
						resourcetype:'',
						id:'',
						type:'',
						outurl:'',
						typeText:'',
						typeid:''
					},
					fileList:[],
					multiEdit:{
						id:'',
						title:''
					},
					treeData:[],
					selection:[],
					tabList:[
						{name:getLanguage('x_0592'),key:'typeMgr',hasRight:true},
						{name:getLanguage('4000_46_page'),key:'8',hasRight:false},
						{name:getLanguage('4000_47_page'),key:'9',hasRight:false},
						{name:getLanguage('4000_45_page'),key:'7',hasRight:false},
						{name:getLanguage('4000_48_page'),key:'10',hasRight:false},
						{name:getLanguage('4000_51_page'),key:'Analyze',hasRight:false},
					],
					pageSize:15,
					total:0,
					pageIndex:1,
					searchForm:{
						filterText:'',
						id:'',
						name:'',
						state:'',
						myPublish:'',
						myDownload:false
					},
					collectTxt:getLanguage('auto_2438'),
					cancleCollectTxt:getLanguage('auto_2456'),
					tableData:[],
					rules: {
						name: [{ required: true, message: getLanguage('auto_2531'), trigger: 'blur' }],
						resourcetype: [ { required: true, message: getLanguage('z_0431'), trigger: 'change' }],
						typeText: [ { required: true, validator: (rule, value, callback)=>this.customValidator(rule, value, callback), trigger: 'change' }],
						file: [ { required: true, validator: (rule, value, callback)=>this.validateFile(rule, value, callback), trigger: 'change' }],
						outurl:[{ required: true, message: getLanguage('x_0593'), trigger: 'blur' }],
					}
				}
			},
			mounted() {

				let rightList = urlparam.split('_')
				this.tabList.map(el=>{
					if(el.key !== 'typeMgr'){
						el.hasRight = rightList.indexOf(el.key) != -1 ? true : false
					}
				})

				let tab = sessionStorage.getItem('knowledgeTab')
				if(!tab) {
					sessionStorage.setItem('knowledgeTab','typeMgr')
				}
				this.activeTab = tab ? tab : 'typeMgr'
				if(!tab || tab == 'Analyze' || tab == 'typeMgr'){
					return
				}else{
					this.getTreeData()
					this.getTableData()
					this.changeTypeList()
				}
				
			},
			watch: {
				"searchForm.filterText"(val) {
					this.$refs.tree.filter(val);
				},
				"multiEdit.title"(val) {
					this.$refs.tree2.filter(val);
				},
				"addform.typeText"(val) {
					this.$refs.tree3.filter(val);
				},
			},
			methods: {
				customValidator(rule, value, callback) {
					if(!this.addform.typeText){
						callback(new Error(''+getLanguage('auto_626')));
					}else{
						callback();
					}
				},
				validateFile(rule, value, callback){
					if (!this.fileList.length) {
						callback(new Error(''+getLanguage('auto_2464')));
					} else {
						callback();
					}
				},
				getTableData(sidx,sord){
					
					let _this = this
					let column = ['resourcetypetext','code', 'name', 'remark','type', 'lastEmployee', 'updatetime','url',
						'viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype','viewcount','collectcount']
					let param = {
						querycolumn: JSON.stringify(column), 
						idcolumn: "id",
						id: this.searchForm.id ? this.searchForm.id : sessionStorage.getItem('knowledgeTab'),
						sidx: sidx || "updatetime",
						sord : sord || "desc",
						page:this.pageIndex,
						rows:this.pageSize,
						state:this.searchForm.state ? 1 : 0,
						myPublish:this.searchForm.myPublish ? 1 : '',
						// myDownload:this.searchForm.myDownload ? 1 : '',
						name:this.searchForm.name,
						resourceType:this.searchForm.resourceType,

					}

					ShowLoading();
					PostRequest("/mainFrame/trainWeb/queryResource", function (res) {
						
						if (res["result"] !== "Failed") {
							_this.total = res.records
							let list = []
							res.rows.map((el,index)=>{
								let obj = {
									id:el.id,
								}
								el.cell.map((cell,indey)=>{
									obj[column[indey]] = !IsNull(cell) ? cell : ''
								})
								list.push(obj)
							})
							_this.tableData = list
							HidenLoading();
						}else if(res.param){
							_this.$message.error(res.param)
							HidenLoading();
						}
					
					},param);
				},
				
				downloadfile(row){
					let typeText = row.resourcetypetext;
					let _this = this
					
					if (typeText === getLanguage("videotask")) {
						PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
							if (data.completed) {
								_this.UpViewCount(row.id);
								downloadfileFunc("/mainFrame/trainWeb/downloadFile?id="+row.id + "&token=" + sGet("token"));
							} else {
								OpenMsgDlg("" + getLanguage("x_0010") + "");
							}
						}, {"id": row.id});
					} else {
						_this.UpViewCount(row.id);
						downloadfileFunc("/mainFrame/trainWeb/downloadFile?id="+row.id + "&token=" + sGet("token"));
					}
				},
				
				UpViewCount(id){
					let _this = this
					PostRequest("/mainFrame/trainWeb/addViewCount", function (data) {
						HidenLoading();
						_this.getTableData()
					}, {id});
				},
				
				openview(rowdata){
					let _this = this
					
					if(rowdata["resourcetype"] == "1"){

						let files = rowdata.preVewUrl.split(",")
						$('#fileTable').jqGrid("clearGridData");
												
						for(let i=0; i<files.length; ++i){
							
							let tempList = files[i].split("/");
							let name = tempList[tempList.length - 1];
														
							$("#fileTable").jqGrid("addRowData",i,{
								"file":files[i],
								"name":name,
								"srcid":rowdata.id
							});
						}
						filedDlg.dialog("open");

					}else if(rowdata.resourcetype == "8"){
						window.open( rowdata["preVewUrl"]  , "_blank");
						_this.UpViewCount(rowdata.id);

					}else if (rowdata.resourcetype == "5") {

						PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
							if (data.completed) {
								_this.UpViewCount(rowdata.id);
								window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=" + rowdata.resourcetype + "&file=" + escape(rowdata.preVewUrl), "_blank");
							} else {
								OpenMsgDlg("" + getLanguage("x_0011") + "");
							}
						}, {"id": rowdata.id});

					}else {
						_this.UpViewCount(rowdata.id);
						window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+rowdata.resourcetype+"&file=" + escape(rowdata.preVewUrl)  , "_blank"); 
					}
				},
				
				changeSidx(type){
					
					if(type =='click'){
						this.collectSidx = null
						this.clickSidx = !this.clickSidx
						let sord = this.clickSidx == true ? 'desc' : 'asc'
						this.getTableData('viewcount',sord)
					}else{
						this.clickSidx = null
						this.collectSidx = !this.collectSidx
						let sord = this.collectSidx == true ? 'desc' : 'asc'
						this.getTableData('collectcount',sord)
					}

				},

				handleSelectionChange(selection){
					this.selection = selection;
				},

				handleMultiDelete(row){

					let IDS = []
					IDS = row == 'multi' ? this.selection?.map(el=>{return el.id}) : [row]
					let _this = this
					
					if (IDS.length == 0) {
						this.$notify.warning(getLanguage("auto_2671"))
						return;
					}
					OpenConfirmDlg( ""+getLanguage("auto_1538")+"?", function () {
						ShowLoading() ;
						PostRequest( "/mainFrame/trainWeb/deleteResourceItem", function (data) {
							HidenLoading() ;
							if (data["result"] == "Failed") {
								OpenMsgDlg( data["param"]);
								
							}
							_this.getTableData()
							_this.selection = []

						}, {"ids":JSON.stringify(IDS)});

					});
				},
				
				handleMultiEdit(){
					let IDS =  this.selection?.map(el=>{return el.id})
					let _this = this
					
					if (IDS.length == 0) {
						this.$notify.warning(getLanguage("auto_2466"))
						return;
					}
					multiUpdateDlg.dialog("open");
				},

				handleSigleAdd(){
					this.fileList = []
					this.$refs.addform.resetFields();
					resourceSetDomDlg.dialog('option','title',getLanguage('3000_43'))
					resourceSetDomDlg.dialog("open")
					
				},

				filterNode(value, data) {
					if (!value) return true;
					return data.label.indexOf(value) !== -1;
				},
				
				getTreeData(){
					let _this = this
					PostRequest("/mainFrame/trainWeb/queryTypeTree", function (res) {

						if (res["result"] !== "Failed") {
							let list = [res]
							list.map(el=>{
								el.label=el.data.title
								el.id = el.metadata.id
								if(el.children.length){
									el.children = _this.DG(el.children)
								}
							})
							_this.treeData = list
						}
					
					},{ "rootid": sessionStorage.getItem('knowledgeTab')});
				},
				
				collectResource(row) {
					let _this = this
					ShowLoading();
					PostRequest("/mainFrame/trainWeb/collectResource", function(data) {
						HidenLoading();
						if (data["result"] == "Failed") {
							_this.$notify.error(data["param"])

						}else {
							_this.getTableData()
							let tip = data.msg == 0 ? getLanguage('x_0594') : getLanguage('x_0595');
							_this.$notify.success(tip)
						}
					}, { id:row.id });
				},
				
				viewResourceVersion(row){
		 
					let param={
						url:"/mainFrame/trainWeb/selectResourceVession",
						id :row.id,
					}
					let _this = this

					window.top.openSelecteResourceVession(function(data) {
						_this.getTableData()
					},param);
				},
				
				handleCheckChange(checkedNodes,type) {
					
					if(type == 'add'){
						if(IsNull(this.addform.id)){
							this.addform.typeText = checkedNodes.label
							this.addform.id = checkedNodes.id
						}else{
							this.addform.typeText = checkedNodes.label
							this.addform.typeid = checkedNodes.id
						}
						
					}else if(type == 'multiedit'){
						this.multiEdit = {
							title:checkedNodes.label,
							id:checkedNodes.id,
						}
					}else if(type == 'filter'){
						this.searchForm.filterText = checkedNodes.label
						this.searchForm.id = checkedNodes.id
					}
					this.$forceUpdate()
				},
				
				handleSingleEdit(row){
					this.addform = {...row,typeText:row.type}
					this.fileList = [{
						name:row?.filename,
						url:row?.preVewUrl
					}]
					resourceSetDomDlg.dialog('option','title',getLanguage('0000_title_edit'))
					resourceSetDomDlg.dialog("open")
				},

				changeTypeList(){
					
					let list = [
						{ label:getLanguage('scormtask'),value:'1'},
						{ label:'word',value:'2'},
						{ label:'excel',value:'3'},
						{ label:'pdf',value:'4'},
						{ label:getLanguage('z_0028'),value:'5'},
						{ label:getLanguage('z_0029'),value:'6'},
						{ label:'ppt',value:'7'},
						{ label:getLanguage('ExternalScormtask'),value:'8'},
					]
					let type = sessionStorage.getItem('knowledgeTab')

					if(type == '7'){
						this.optionList = list
					}else if(type == '8'){
						this.optionList = list.filter(el=>{return el.value != 5 && el.value != 6})
					}else if(type == '9'){
						this.optionList = [list[4]]
					}else if(type == '10'){
						this.optionList = [list[3]]
					}
				},

				handleMultiAdd(){
					let params ={
						id: '',//$(oSelectNode).data("id"),
						requestParams:sessionStorage.getItem('knowledgeTab')
					}
					let _this = this  	
					openBatchAddDlg(params, function() {
						_this.getTableData()
					});
				},

				DG(list){
					let children = []
					list.map(el=>{
						let obj={
							label : el.data.title,
							id:el.metadata.id,
							children:this.DG(el.children)
						}
						children.push(obj)
						if(el.children.length){
							this.DG(el.children)
						}
					})
					return children

				},
				
				handleTab(key){
					this.activeTab = key
					sessionStorage.setItem('knowledgeTab',key)
					this.searchForm = {
						filterText:'',
						id:'',
						name:'',
						state:'',
						myPublish:'',
						myDownload:''
					} 
					this.clickSidx = null
					this.collectSidx = null
					this.selection = []
					if(this.activeTab !== 'Analyze' && this.activeTab !== 'typeMgr'){
						this.getTreeData()
						this.getTableData()
						this.changeTypeList()
						this.pageSize = 15
						this.pageIndex =1
					}
					
				},
				
				changeFileType(){
					switch (this.addform.resourcetype) {
						case '1':
							this.acceptedFormats  = 'application/x-zip-compressed,application/x-rar-compressed'
							break;

						case '2':
							this.acceptedFormats  = 'application/vnd.ms-word,application/msword,application/vnd.ms-word,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document'
							break;
						case '3':
							this.acceptedFormats  = 'application/vnd.ms-excel,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
							break;
						case '4':
							this.acceptedFormats  = 'application/pdf'
							break;
						case '5':
							this.acceptedFormats  = 'video/mp4,video/x-msvideo,video/x-m4v,video/quicktime'
							break;
						case '6':
							this.acceptedFormats  = 'image/jpeg,image/png'
							break;
						case '7':
							this.acceptedFormats  = 'application/vnd.openxmlformats-officedocument.presentationml.presentation'
							break;					
						default:
							break;
					}

				},
				
				handlerClear(){
					this.searchForm.state = ''
					this.searchForm.myPublish = ''
					this.searchForm.filterText = '',
					this.searchForm.id = '',
					this.searchForm.name = '',
					this.searchForm.resourceType = '',
					
					// this.searchForm.myDownload=''			
					this.clickSidx = null
					this.collectSidx = null
					this.$forceUpdate()
				},

				beforeUpload(file) {
					const allowedFormats = this.acceptedFormats.split(',').map(format => format.trim());

					const fileExt = file.name.split('.').pop();
					if (!allowedFormats.includes(file.type) && !allowedFormats.includes(`.${fileExt}`)) {
						this.$message.error(getLanguage('x_0596'));
						return false;
					}

					this.fileList = []
					this.fileList.push(file);
					this.addform.file = file
					this.$refs.addform.clearValidate('file');
					return false; // 阻止实际上传
				},
				rowClassName({ rowIndex }) {
					return rowIndex % 2 === 0 ? 'even-row' : 'odd-row';
				},
				handleSizeChange(val){
					this.pageSize = val
					this.getTableData()
				},
				handleCurrentChange(val){
					this.pageIndex = val
					this.getTableData()
				},
			},
		})
	
		filedDlg = $("#filedlg").dialog({
			closeText: "" + getLanguage("0000_close") + "",
			autoOpen: false,
			width: getContentWidth()*0.5,
			height:getClientHeight()*0.73,
			title: "" + getLanguage("auto_803") + "",
			modal: true,
			appendTo: "form",
			buttons: [],
			close: function () {
				filedDlg.dialog("close");
			}
		});
		$("#fileTable").jqGrid({ 
			datatype: "local",
			width: getContentWidth()*0.48,
			height:getClientHeight()*0.5,
			pager: '#fileTable_nav',
			mtype: 'post',
			rownumbers: true,
			colNames: [ ''+getLanguage('auto_698')+'', ''+getLanguage('auto_698')+'', ''+getLanguage('auto_698')+'',''+getLanguage('4000_07')],
			colModel: [ 
				{ name: 'name',  width : 100, sorttype: "text", editable: true, editrules: { required: true} },
				{ name: 'file', hidden:true, width : 100, sorttype: "text", editable: true, editrules: { required: true} },
				{ name: 'srcid', hidden:true, width : 100, sorttype: "text", editable: true, editrules: { required: true} },
				{
					name : 'oper', width:100,
					formatter : function(cellvalue, options, rowObject) {
							
						var ViewFun = "onclick=openviewEx(this)";
						return  "<div class='btn-group' > <button type='button' class='btn btn-primary btn-sm'  " + ViewFun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1697")+"</button> </div>"; 
					}
				}, 
			],
			multiselect: false,
			caption: null,
			viewrecords: true,
			shrinkToFit: false,
			rownumbers: true,
			rowList: [],
			pgbuttons: false,
			pginput: false,
			gridComplete: function (pgButton) {
				
			}
		});

		$("#fileTable").jqGrid('navGrid', "#fileTable_nav" , {
			edit: false,
			add: false,
			del: false,
			search: false 
		});

		
		//批量修改
		multiUpdateDlg = $("#multiUpdate").dialog({
			autoOpen: false,
			width: getContentWidth()*0.3,
			height:getClientHeight()*0.55,
			modal: true,
			title:getLanguage('y_0189'),
			buttons: [{
				text: getLanguage('0000_ok')+'',
				"class": "btn btn-primary btn-sm",
				click: function () {

					let IDS = JSON.stringify( knowLedgeVue.selection?.map(el=>{return el.id}) )
					
					if(!knowLedgeVue.multiEdit.id){
						knowLedgeVue.$notify.warning(getLanguage('x_0415'))
						return;
					}
					PostRequest("/mainFrame/updateResourceNode", function (data) {
							
						if (data["result"] == "Failed") {
							knowLedgeVue.$notify.error(getLanguage('x_0597'))
						}else {
							knowLedgeVue.$notify.success(''+getLanguage('auto_1396'))
							knowLedgeVue.getTableData()
							multiUpdateDlg.dialog("close");
							knowLedgeVue.multiEdit = {
								id:'',
								title:''
							}
						}
					},{id:knowLedgeVue.multiEdit.id,ids:IDS});	
				}
			},{
				text: "" + getLanguage("0000_cancle") + "",
				"class": "btn btn-default btn-sm",
				click: function () {
					multiUpdateDlg.dialog("close");
					knowLedgeVue.multiEdit = {
						id:'',
						title:''
					}
				}
			}],
			close: function () {
				multiUpdateDlg.dialog("close");
				knowLedgeVue.multiEdit = {
					id:'',
					title:''
				}
			}
		});

		// 单个添加/修改
		resourceSetDomDlg = $("#resourceSetDlg").dialog({
			autoOpen: false,
			width: getContentWidth()*0.35,
			modal: true,
			appendTo: "form",
			buttons: [{
				text: "" + getLanguage("0000_ok") + "",
				"class": "btn btn-primary btn-minier",
				click: function () {

					

					knowLedgeVue.$refs.addform.validate(valid=>{
						if(valid){
							let form  = {
								...knowLedgeVue.addform,
								type:sessionStorage.getItem('knowledgeTab'),
								token:sGet('token')
							} 
							let formData = new FormData()
							ShowLoading();
							Object.keys(form).forEach(key=>{
								if(resourceSetDomDlg.dialog('option','title') == getLanguage('0000_title_edit')){
									if(key =='typeid'){
										formData.append('id', form[key]);
									}else if(key =='id'){
										formData.append('resourceItemid', form[key]);
									}else{
										formData.append(key, form[key]);
									}
								}else{
									formData.append(key, form[key]);
								}
							})
							formatToPromise({ url: "/mainFrame/trainWeb/addOrEditResource", "type": "post", data: formData }).then(function (res) {
								HidenLoading();
								var status = res.status;
								var data = res.data;
								if (status === "success" && !(data && data.result__code)) {
									resourceSetDomDlg.dialog("close");
									knowLedgeVue.addform = {
										remark:'',
										name:'',
										code:'',
										resourcetype:'',
										id:'',
										type:''
									}
									knowLedgeVue.getTableData();
								} else {
									// 500M为判断是不是文件过大
									var flagFileSize = 500 * 1024 * 1024;
									var errorMsg = data && data.param || (data && data.message) || "";
									if (!errorMsg && knowLedgeVue.fileList.length > 0) {
										var fileSize = knowLedgeVue.fileList[0].size;
										if (fileSize > flagFileSize) {
											errorMsg = getLanguage("auto_930");
										}
									}
									if (!errorMsg) {
										errorMsg = getLanguage("z_0049");
									}
									knowLedgeVue.$notify.error(errorMsg)
								}
							})
						}else{
							console.error(getLanguage('x_0598'));
						}
					})
						

					
				}
			},
			{
				text: "" + getLanguage("0000_cancle") + "",
				"class": "btn btn-default btn-minier",
				click: function () {
					resourceSetDomDlg.dialog("close");
					knowLedgeVue.fileList = []
					knowLedgeVue.addform = {
						remark:'',
						name:'',
						code:'',
						resourcetype:'',
						id:'',
						type:''
					}
				}
			}],
			close: function () {
				resourceSetDomDlg.dialog("close");
				knowLedgeVue.fileList = []
				knowLedgeVue.addform = {
					remark:'',
					name:'',
					code:'',
					resourcetype:'',
					id:'',
					type:''
				}
			}
		});
			
	});

	function openviewEx(target){

		var rowdata = $("#fileTable").jqGrid('getRowData', $(target).attr("rowid"));

		window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=1&file=" +rowdata["file"]  , "_blank"); 
		knowLedgeVue.UpViewCount(rowdata["srcid"]);

	}


</script>
</body>
</html>