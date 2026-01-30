<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<link rel="stylesheet" href="/mainFrame/commonResource/css/Global.css" />
<style>
	.batchAddFilter .el-popover{
		max-height: 300px !important;
		width: 270px !important;
		overflow: auto;
		left: 70px;
	}
	.el-input__inner{
		height: 33px !important;
		line-height: 33px !important;
	}
	.minBtn{
		display: none;
	}
	#batchAddDlg .formTableHeader{
	    font-weight: 700;
	    color: #3c4353;
	    line-height: 34px;
		font-size: 14px;
	}
	#batchAddDlg .formTableHeader li,  .formTableBody li>div {
		padding: 5px 10px;
	}
	.formTableBody li>div,
	.formTableBody li input,
	.formTableBody li textarea,
	.formTableBody li select{
		width: 100%;
	}
	.formTableBody li>div{
		padding-bottom: 15px;
	}
	.formTableBody li textarea{
		resize: none;
	}
	#batchAddDlg .uploadBtn{
		position: relative;
	    position: relative;
	    min-height: 34px;
	    padding-top: 6px;
	    color: #428bca;
	}
	#batchAddDlg .uploadBtn input[type="file"]{
	    position: absolute;
	    z-index: 2;
	    height: 100%;
	    width: 100%;
	    top: 0;
	    opacity: 0;
    }
    #batchAddDlg .btnWrap{
   	    text-align: right;
   	    padding: 0 10px;
    }
    #batchAddDlg .btn {
   	    padding: 0px 10px;
    }
    #batchAddDlg .operateWrap .deleteBtn{
    	margin-top: 6px;
    }
    #batchAddDlg .icon{
    	margin-top: 8px;
    }
    #batchAddDlg .icon.progress{
    	font-size: 14px;
    	font-weight: 600;
    	color: #428bca;
    	background: transparent;
    }
     #batchAddDlg .requireIcon{
     	color: red;
   	    font-size: 16px;
	    display: inline-block;
	    position: relative;
	    top: 4px;
	    font-weight: 800;
     	
     }
     #batchAddDlg .errorTip{
     	position: absolute;
	    font-size: 12px;
	    color: red;
	    line-height: 18px;
     }
</style>
<form enctype="multipart/form-data" id="showmin">
	<div>
		<div id="batchAddDlg" title="<spring:message code='auto_2440'/>" style="display: none">
			<div id="batchAddDlgVueTemplate">
				<div style="display: flex;justify-content: space-between;margin: 15px auto;">
					<div class="batchAddFilter">
						<span style="width: 90px;padding-left: 8px;"><span class="requireIcon">*</span><spring:message code='auto_2285'/></span>
						<input type="text"  
							style="width: 270px;"
							v-model="treeObj.typeText"  class="code" 
							placeholder="<spring:message code='z_0715'/>"
							@focus="isPopoverVisible = true"
							@blur="isPopoverVisible = false" 
						/>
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
								@node-click="handleCheckChange"
							></el-tree>
						</el-popover>
					</div>
					<div class="btnWrap">
						<button type='button' class="btn btn-primary " @click="addLine"><spring:message code="auto_2530"/></button>
					</div>
				</div>
				
				
				<div>
					<ul class="formTableHeader diF" >
						<li style="width: 80px"><spring:message code="4000_15"/></li>
						<li v-for="(h, i) in header" :key="i" :style="h.style"   >
							<span class="requireIcon" v-if="h.required">*</span>
							{{h.name}}
						</li>
						<li style="width: 80px"><spring:message code="4000_07"/></li>
						<li style="width: 60px"><spring:message code="4000_28"/></li>
					</ul>
					<ul class="formTableBody">
						<li v-for="(h, i) in list" class="diF" >
							<div style="width: 80px;text-align: center; line-height: 32px;color:#666">{{i}}</div>
							<div class="codeInput" :style="header[0].style">
								<input type="text" :readonly="getEdit(h)" v-model="h.code"  class="code" placeholder="<spring:message code='auto_1546'/>" />
							</div>
							<div class="nameInput"  :style="header[1].style">
								<input type="text" :readonly="getEdit(h)" v-model="h.name" @input="function(){nameChange(h, i)}" class="name" placeholder="" />
								<div class="errorTip" v-if="h.error && h.error.name">{{h.error.name}}</div>
							</div>
							<div class="typeSelect" :style="header[2].style">
								<select :disabled="getEdit(h)" v-model="h.type" @change="typeChange(h, i)">
									<option v-for="(o, i) in typeOptions" :value="o.value" >{{o.label}} </option>
								</select>
							</div>
							<div class="uploadInput" :style="header[3].style">
								<div v-if="h.type === '8'"><input v-model= "h.file.url" @input="function(){fileUrlChange(h, i)}"  type="text" :readonly="h.status === 'success'" placeholder="<spring:message code='auto_2463'/>"/></div>
								<div v-else class="uploadBtn">
									<div class="tomit2" v-if="h.file && h.file.name">{{h.file.name}}</div>
									<div v-else ><span class="glyphicon glyphicon-paperclip"></span><spring:message code="auto_914"/></div>
									<input type="file" :title="h.file.name" :disabled="getEdit(h)" :accept="getAccept(h.type)" multiple @change="function(e) {fileChange(e, h, i)}"/>
								</div>
								<div class="errorTip" v-if="h.error && h.error.file">{{h.error.file}}</div>
							</div>
							<div class="remarkInput" :style="header[4].style" style="position: relative;">
								<textarea  :readonly="getEdit(h)" type="text" v-model="h.remark" rows="2" class="remark" maxlength="50" />
								<p style="position: absolute;right: 20px;bottom: 10px;"><span id="text_count">{{h.remark.length}}</span>/50</p>
							</div>

							<div class="operateWrap" style="width: 80px">
								<div v-if="list.length > 1 && !getEdit(h)" class="deleteBtn deleteBgIcon icon" @click="deleteLine(h, i)"></div>
							</div>
							<div class="statusWrap" style="width: 60px">
								<div v-if="h.status === 'loading'" :class= "h.progress ? 'progress icon' : 'loadingBgIcon icon'">{{h.progress}}</div>
								<div v-else-if="h.status === 'error'" class="errorBgIcon icon"></div>
								<div v-else-if="h.status === 'success'" class="successBgIcon icon"></div>
							</div>
						<li>
					</ul>
				</div>
			</div>
		</div>
	</div>
	
</form>

<script type="text/javascript" >
var initDialog = void 0;
var batchAddCb = function() {};
var batchAddParams = {};
var batchAddTemplateVue = void 0;
var defalutItem ={
	code: "",
	name: "",
	type: "1",
	file: {},
	remark: "",
	status: "add", // add 新增 success 成功 'error' 失败 'loading' 正在执行添加 'edit' 编辑状态
};
(function() {
	
	// 新增状态  默认出现三项 （最后一项需要不可删除）
	var typeMapOptions = {
		"7": {
			defalutType: "1",
			support: [
				{value: "1", label: "scorm"+getLanguage("z_0002")},
				{value: "2", label: "word"},
				{value: "3", label: "excel"},
				{value: "7", label: "ppt"},
				{value: "4", label: "pdf"},
				{value: "5", label: ""+getLanguage("z_0028")+""},
				{value: "6", label: ""+getLanguage("z_0029")+""},
				{value: "8", label: ""+getLanguage("z_0003")+"scorm"+getLanguage("z_0002")+""}
			]
		},
		"8": {
			defalutType: "1",
			support: [
				{value: "1", label: "scorm"+getLanguage("z_0002")+""},
				{value: "2", label: "word"},
				{value: "3", label: "excel"},
				{value: "7", label: "ppt"},
				{value: "4", label: "pdf"},
				{value: "8", label: ""+getLanguage("z_0003")+"scorm"+getLanguage("z_0002")+""}
			]
		},
		"9": {
			defalutType: "5",
			support: [
				{value: "5", label: ""+getLanguage("z_0028")+""}
			]
		},
		"10": {
			defalutType: "4",
			support: [
				{value: "4", label: "pdf"}
			]
		}
	}
    batchAddTemplateVue = new Vue({
    	el: "#batchAddDlgVueTemplate",
    	data: {
    		list: [],
    		header: [
    			{name: ""+getLanguage("auto_638")+"", style: {width: "120px"}},
    			{name: ""+getLanguage("4000_42")+"", style: {flex: 2}, required: true},
    			{name: ""+getLanguage("0000_root")+"", style: {flex: 2}, required: true},
    			{name: ""+getLanguage("auto_2227")+"", style: {flex: 2, flexBasis: "100px", overflow: "hidden"}, required: true},
    			{name: ""+getLanguage("4000_44")+"", style: {flex: 4}}
    		],
    		selectType: "",
    		typeOptions: [],
    		uploading: false, //是否处于上传过程中 
			flag :false,
			errType:[],
			isPopoverVisible:false,
			treeObj:{
				typeText:'',
				id:''
			},
			treeData:[],
			currentNodeKey:''
    	},
    	watch: {
    		selectType: function(newVal, old) {
   			  defalutItem.type = typeMapOptions[newVal].defalutType;
   			  this.list =[Object.assign({}, defalutItem), Object.assign({}, defalutItem),Object.assign({}, defalutItem)];
    		  this.typeOptions = typeMapOptions[newVal].support
			},
			"treeObj.typeText"(val){
				this.$refs.tree.filter(val);
			}
			
    	},
    	mounted() {
    		this.getTreeData()
    	},
    	methods: {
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
			filterNode(value, data) {
				if (!value) return true;
				return data.label.indexOf(value) !== -1;
			},
			handleCheckChange(checkedNodes) {
				this.treeObj.typeText = checkedNodes.label
				this.treeObj.id = checkedNodes.id

			},
	
			checkFileType(param,list,filename) {
				if (list.indexOf(param) < 0) {
					this.errType.push(filename)
					this.flag = true
					return true
				}else{
					return false
				}
			},
    		confirmAdd() {
    			var _this = this;
				_this.errType = []
				_this.flag = false
    			var promiseArr = [];
    			var canAddList = [];
    			// 执行校验
    			$.each(_this.list, function(i, item) {
    				var error = {};
    				// 状态等于”Success“的直接跳过
    				if(item.status === "success"){
    					return true;
    				}
					//如果名字和附件都没有 则直接跳出，不进行校验
    				if(!item.name && !(item.file.name || item.file.url)){
    					return true;
					}
					// 406772 【知识库】批量添加存在未上传资源项时页面卡住,期望没有上传文件时跳过校验
					if(!(item.file.name || item.file.url)){
						return true;
					}
    				if(!item.name){
    					error.name = ""+getLanguage("auto_2531")+"";
    				}
    				console.log(item, "------------------")
					let fileExtension = item.file.name.split('.').pop().toLowerCase();//文件名后缀
					switch (item.type) {
						case '1'://scorm
							if (fileExtension !== 'zip') {
								_this.errType.push(item.file.name)
								_this.flag = true
								return true
							}
							break;
						case '2':
							let type2 = ['doc','dot','dotx','docx']
							if(_this.checkFileType(fileExtension,type2,item.file.name) ) return true
							break;
						case '3':
							let type3 = ['xls','xlsx','xlsm','xlsb']
							if(_this.checkFileType(fileExtension,type3,item.file.name) ) return true
							break;
						case '4':
							if (fileExtension !== 'pdf') {
								_this.errType.push(item.file.name)
								_this.flag = true
								return true
							}
							break;
						case '5':
							let type5 = ['m4v','mp4','avi','mov']
							if(_this.checkFileType(fileExtension,type5,item.file.name) ) return true
							break;
						case '6':
							let type6 = ['jfif','pjpeg','jpeg','pjp','jpg','png','svg']
							if(_this.checkFileType(fileExtension,type6,item.file.name) ) return true
							break;
						case '7':
							let type7 = ['ppt','pptx','pptm','pot','potx','potm']
							if(_this.checkFileType(fileExtension,type7,item.file.name) ) return true
							break;
						default:
							break;
					}
    				if(item.type === "8" && !item.file.url){
    					error.file= ""+getLanguage("auto_2463")+"";
    				}
    				if(item.type !== "8" && !item.file.name){
    					error.file = ""+getLanguage("auto_2464")+"";
    				}
    				if(Object.keys(error).length > 0){
    					var newItem = Object.assign({}, item);
    					newItem.error = error;
    					newItem.status = "error";
    					_this.$set(_this.list, i, newItem)
    					return true;
    				}
    				_this.$set(_this.list[i], "status", "loading");
	                _this.$set(_this.list[i], "process", void 0);
	                canAddList.push({
    					index: i,
    					data: item
    				})
    			})
   				
				if(_this.flag){
					OpenMsgDlg(getLanguage('x_0674') + '：\n'+_this.errType.join('; '))
					return
				}
				
				// 开始执行上传数据
   				if(canAddList && canAddList.length > 0){
					   $('.minBtn').show()
					   // ShowLoading();
					onlyKlgDialog=true
					parent.footerTools.isfinished=true
   					function next(n) {
   						if(n >= canAddList.length){
							   // HidenLoading();
							_this.cancelAdd()
							onlyKlgDialog=false
							parent.footerTools.isfinished=false
							$("#batchAddDlg").dialog("close");
   							return;
   						}
   						// 如果是上传文件
   						if(canAddList[n].data.file.file){
                            var notiParams={
                                "remark": canAddList[n].data.remark,
                                "name": canAddList[n].data.name,
                                "code": canAddList[n].data.code,
                                "type": batchAddParams.requestParams,
                                "resourcetype": canAddList[n].data.type,
                                "id":_this.treeObj.id,
                                "fileName": canAddList[n].data.file.file.name,
                                "token":sGet("token")
                            };
                            
                            var uploadFile =  SliceUpload({
                                file: canAddList[n].data.file.file,
                                autoUpload: false,
                                noticeParams:notiParams,
                                url: "/mainFrame/trainWeb/uploadMutipartFile?token="+ sGet("token"),
                                noticeUrl:"/mainFrame/trainWeb/noticeUploadDone",
                                progressFunc: function(progress){
                                    progress = progress || 0;
                                    _this.$set(_this.list[canAddList[n].index], "progress", progress+'%');
                                },
                                upLoadFunc: function(status, info) {
                                    if(status === "success"){
                                        _this.$set(_this.list[canAddList[n].index], "status", "success");
                                    }else{
                                        _this.$set(_this.list[canAddList[n].index], "status", "error");
                                    }
                                    next(n+1);
                                }
                            })
                            uploadFile.begin();
   						}else if(canAddList[n].data.file.url){
   							var formData = new FormData();
   							formData.append("token", sGet("token"));
	   						formData.append("remark", canAddList[n].data.remark);
	                        formData.append("name", canAddList[n].data.name);
	                        formData.append("code", canAddList[n].data.code);
	                        formData.append("type", batchAddParams.requestParams);
	                        formData.append("resourcetype", canAddList[n].data.type);
	                        formData.append("id", _this.treeObj.id);
	                        formData.append("outurl", canAddList[n].data.file.url);
	                        formData.append("token", sGet("token"));
   							formatToPromise({url: "/mainFrame/trainWeb/addOrEditResource", "type" : "post", data: formData}).then( function(res){
   								var status = res.status;
                            	var data = res.data;
   	   							if(status === "success"){
   	   								_this.$set(_this.list[canAddList[n].index], "status", "success");
   	   							}else{
   	   								_this.$set(_this.list[canAddList[n].index], "status", "error");
   	   							}
   	   							n++;
   	   							next(n);
   	   						});
   						 }
   						  
   					}
   					next(0);
   				}else{
   				 // 没有可上传的资源信息， 需要给予提示
   					OpenConfirmDlg(""+getLanguage("auto_2533")+" "+getLanguage("auto_2534")+"", function() {
   						$("#batchAddDlg").dialog("close");
   					}, {}, true)
   				}
    		},
    		cancelAdd() {
    			batchAddCb("cancel")
    		},
    		addLine() {
    			var newDefaultItem = Object.assign({}, defalutItem);
    			this.list.push(newDefaultItem)
    		},
    		deleteLine(h, i) {
    			this.list.splice(i, 1)
    		},
    		fileUrlChange(item, i) {
    			var _this = this;
    			if(item.error){
    				if(item.error && item.error.file){
        				delete item.error.file
        			}
        			if(item.status === "error"){
        				item.status = "add";
        			}
        			_this.$set(_this.list, i, item);
    			}
    			
    		},
    		typeChange(h, i) {
    			h.file = {};
    			if(h.error && h.error.file){
    				delete h.error.file
    			}
    			if(h.status === "error"){
    				h.status = "add";
    			}			
    			this.list.splice(i, 1, h);
    		},
    		nameChange(v, i) {
    			var _this = this;
    			if(v.error){
    				if(Object.keys(v.error).length <= 0 && v.status === "error"){
    					v.status = "add";
    				}
    				if(v.error.name){
    					delete v.error.name;
    				}
    				
    				_this.$set(_this.list, i, v);
    			}
    		},
    		fileChange(e, item, i) {
    			var files = e.target.files;
    			var _this = this;
    			if(files.length < 1){ // 未选择文件， 不处理
    				return;
    			}
    			if(item.error && item.error.file){
    				delete item.error.file
    			}
    			if(item.status === "error"){
    				item.status = "add";
    			}	  
    			if(files.length === 1) { // 选择一个文件
    				var newCourseware = Object.assign({}, item);
    				newCourseware.name = newCourseware.name ||  files[0].name.split(".")[0];
    				newCourseware.file = {
    					name: files[0].name,
    					file: files[0]
    				}
    				_this.list.splice(i, 1, newCourseware);
    			}else if(files.length > 1){ // 选择多个文件
    				$.each(files, function(n, f){
    					var newCourseware = n === 0 ? Object.assign({}, item) : {
    						code: "",
    	    				name: "",
    	    				type: item.type,
    	    				file: {},
    	    				remark: "",
    					};
    					newCourseware.name = newCourseware.name ||  f.name.split(".")[0];
    					var index =  n+i;
    					var deleteI = n === 0 ? 1 : 0;
    					newCourseware.file = {
   	       					name: f.name,
   	       					file: f
   	       				}
    					_this.list.splice(index, deleteI, newCourseware);
    				})
    			}
    		}, 
    		getAccept(type){
    			var accept = "";
    			// 根据type值返回可支持上传的类型
    			switch(type){
	    			case "1": 
	    				accept = "application/x-zip-compressed,application/x-rar-compressed";
	    				break;
	    			case "2": 
	    				accept = "application/vnd.ms-word,application/msword,application/vnd.ms-word,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document";
	    				break;
	    			case "3": 
	    				accept = "application/vnd.ms-excel,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
	    				break;
	    			case "4": 
	    				accept = "application/pdf";
	    				break;
	    			case "5": 
	    				accept = "video/mp4,video/x-msvideo,video/x-m4v,video/quicktime";
	    				break;
	    			case "6": 
	    				accept = "image/jpeg,image/png";
	    				break;
	    			case "7": 
	    				accept = "application/vnd.openxmlformats-officedocument.presentationml.presentation";
	    				break;
    			}
    			return accept;
    		},
    		// 获取是否可编辑的状态
    		getEdit(h) {
    			if(h.status === "success" || h.status === "loading"){
    				return true;
    			}
    			return false;
    		}
    	}
    })
	 $("#batchAddDlg").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width: 1100,
		height: getClientHeight() - 300,
		modal : true,
		appendTo : "#openOnlyDepInner",
		resizable : false,
		title : ""+getLanguage("auto_2440")+"",
		buttons : [
			{
				text : ""+getLanguage("0000_title_add")+"",
				"class" : "btn btn-primary btn-minier",
				click : function() { 
					if(!batchAddTemplateVue.treeObj.typeText){
						batchAddTemplateVue.$message.warning(getLanguage('x_0415'))
						return
					}
					batchAddTemplateVue.confirmAdd();
				}
			}, {
				text : "<spring:message code='0000_cancle'/>",
				"class" : "btn btn-default btn-minier",
				click : function() {
					// batchAddTemplateVue.cancelAdd();
					// $(this).dialog("close");
					if(!onlyKlgDialog){
						$(this).dialog("close");
					}else{
						$('#openOnlyDepInner').css('visibility','hidden')
					}
				}
			},{
				text : getLanguage('x_0675'),
				"class" : "newBtn btn-search minBtn",
				click : function() {
					if(!onlyKlgDialog){
						$(this).dialog("close");
					}else{
						$('#openOnlyDepInner').css('visibility','hidden')
					}
					
				}
			} 
		],
		open:function(e){
			$('.ui-dialog-titlebar-close',$(this).parent()).hide()
		},
		close : function(e) {
			return false;
		},
	}); 
	initDialog = function (params, cb){
		batchAddCb = cb;
		batchAddParams = params;
		if(batchAddTemplateVue){
			batchAddTemplateVue.selectType = params.requestParams;
		}
		$("#batchAddDlg").dialog("open");
	} 
})()
</script>

