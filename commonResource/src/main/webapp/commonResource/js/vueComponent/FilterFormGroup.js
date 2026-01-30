Vue.component('filter-form-gronp', {
	template: `<div class="filter-form-group-com diF" style="width: 100%;  flex-direction: row;">
		<ul class="filter-ul diF" id="searchForm" style="flex: 1;border: none;overflow:hidden">
			<li v-for="(item, index) in config" style="width: 23%">
				<div class="inputWrapCom" v-if="item.type === 'text'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont">
						<input type="text" v-model= "filterData[item.key]" autocomplete="off" class="" :placeholder="item.placeholder"/>
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'employee'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont">
						<div class="diF employeeInput" style="max-width:300px">
							<input type="text"  readonly v-model= "filterData[item.key]" class="" autocomplete="off" :placeholder="item.placeholder"/>
							<div class="more" @click="choiceEmployee(item)"></div>
						</div>
						
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'quarter'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont"  @click="choiceQuarter(item)">
						<div class="diF employeeInput" style="max-width:300px">
							<input type="text"  readonly v-model= "filterData[item.key]" class="" autocomplete="off" :placeholder="item.placeholder"/>
							<div class="more"></div>
						</div>
						
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'department'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont">
						<div class="diF employeeInput">
							<input type="text" readonly  v-model= "filterData[item.key]" class="" autocomplete="off" :placeholder="item.placeholder"/>
							<div class="more" @click="choiceDep(item)"></div>
						</div>
						
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'date'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont">
						<input type="text"  :name="item.key"  class="needtime"  autocomplete="off" v-model= "filterData[item.key]"  :placeholder="item.placeholder"/>
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'select'">
					<div  class="inputLabel" > 
						<div class="labelName">{{item.label}}</div>
					</div>
					<div class="inputCont">
					 	<select :name="item.key" id="filter_state" style="width:100%" v-model= "filterData[item.key]" :placeholder="item.placeholder">
					 		<option v-for="(option, i) in item.options" :value="option.value" :key="option.value">{{option.label}}</option>
					 	</select>
					</div>
				</div>
				<div class="inputWrapCom" v-else-if="item.type === 'treeType'">
				<div  class="inputLabel" > 
					<div class="labelName">{{item.label}}</div>
				</div>
				<div class="inputCont">
					<div class="diF employeeInput">
						<input type="text" readonly  v-model= "filterData[item.key]" class="" :placeholder="item.placeholder" :treeid="item.treeid" :typeid="item.typeid" @click="choiceQuestionType(item)"/>
					</div>
				</div>
			</div>
			<div class="inputWrapCom" v-else-if="item.type === 'multreeType'">
				<div  class="inputLabel" > 
					<div class="labelName">{{item.label}}</div>
				</div>
				<div class="inputCont">
					<div class="diF employeeInput">
						<input type="text" readonly  v-model= "filterData[item.key]" class="" :placeholder="item.placeholder" :treeid="item.treeid" :typeids="item.typeids" @click="choiceMulQuestionType(item)"/>
					</div>
				</div>
			</div>
			<div class="inputWrapCom" v-else-if="item.type === 'professionalTypeLevel'">
				<div  class="inputLabel" > 
					<div class="labelName">{{item.label}}</div>
				</div>
				<div class="inputCont">
					<div class="diF employeeInput">
						<input type="text" readonly  v-model= "filterData[item.key]" class="" :placeholder="item.placeholder" :treeid="item.treeid" :typeids="item.typeids" @click="choiceProcessTypeLevel(item)"/>
					</div>
				</div>
			</div>
			<div class="inputWrapCom" style="align-items:center" v-else-if="item.type === 'radio'">
				<div  class="inputLabel" > 
					<div class="labelName">{{item.label}}</div>
				</div>
				<div class="inputCont">
					<div class="diF" style="align-items:center">
						<span style="display:flex;margin-right:15px" v-for="(opt,indey) in item.list" :key="indey">
							<input type="radio" 
								v-model= "filterData[item.key]"
								style="margin-right:6px"
								name="ifSend_range" 
								:value="opt.value"
							/><span class="lbl">{{opt.label}}</span>
						</span>
						
					</div>
				</div>
			</div>

			</li>
			<div class="ilter-botton-wrap" v-if="sortRule === 'row'" style="min-width: 180px; padding-left: 12px;margin-top:5px">
				<button class="newBtn btn-search " @click="confirm"  type='button' >{{languageConfig.query}}</button>
				<button class="newBtn btn-reset " @click="clear" type='button' >{{languageConfig.clear}}</button>
				<button class="newBtn btn-reset " v-if="receptType === 'fromMisTake'" @click="report" type='button' >{{languageConfig.queryMistakeReport}}</button>
			</div>
		</ul>
		<div class="" v-if="sortRule === 'column'" style="min-width: 180px;max-width:25%; display:flex;justify-content: end;align-items: start;margin-top:5px;margin-right:45px">
			<button class="newBtn btn-search " @click="confirm" type='button' >{{languageConfig.query}}</button>
			<button class="newBtn btn-reset " @click="clear"  type='button' >{{languageConfig.clear}}</button>
			<button class="newBtn btn-reset " v-if="receptType === 'fromMisTake'" @click="report" type='button'>{{languageConfig.queryMistakeReport}}</button>
			<button class="newBtn btn-import" v-if="hasimport" type='button' @click="importclick">{{languageConfig.inport}}</button>
			<button class="newBtn btn-export" v-if="hasexport" type='button' @click="exportclick">{{languageConfig.export}}</button>
		

			<div class="search-menu-btn-box" v-if="config.length>4">
				<span class="glyphicon glyphicon-menu-down" v-if="config.length>4 && !showAll" @click="changeShow" ></span>
				<span class="glyphicon glyphicon-menu-up" v-if="config.length>4 && showAll" @click="changeShow"></span>
			</div> 
			
		</div>
	</div>`, 
	props: {
		config: { // input的label
			type: Array,
			default: [], 
		},
		fromtype: {
			type: String,
			default: '',
		},
		hasexport:{
			type: Boolean,
			default: false,
		},
		hasimport:{
			type: Boolean,
			default: false,
		},
 	},
	data (){
		var languageConfig = {

			"query": getLanguage("0000_query"),
			"clear": getLanguage("0000_clear"),
			'queryMistakeReport':  getLanguage("auto_2757"),
			'inport':  getLanguage("auto_1525"),
			'export':  getLanguage("z_0026"),
		};
		return {
			filterData: {},
			receptType:"",
			showConfig:[],
			showAll:false,
 			languageConfig
		}
	},
	watch: {
		config:{
			handler(newVal){
				var data = {};
				var _this = this;
				$.each(newVal, function(index, item){
					if(item.key){
						data[item.key] = "";
						if(item.defaultValue){
							data[item.key] = item.defaultValue;
						}
					}
				})
				this.filterData = Object.assign({}, data);
			},
			immediate: true,
			deep: true
		},
	},
	// 计算属性，获取配置的key选项 
	computed: {
		sortRule() {
 			if(this.config.length >= 4){
				return "column";
			}
			return "row";
		},
	},
	mounted(){
		var _this = this;
		_this.receptType = _this.fromtype
		if(_this.config?.length>4){
			$('#searchForm').css('height','50px')
		}
		$('.needtime').datepicker({
			language : getDatepickerLanguageType(),
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd",
		}).on("changeDate", function(e) {
			if($(e.target).attr("name")){
				var name = $(e.target).attr("name");
				var value = $(e.target).val();
			   _this.filterData[name] =value;
			}
		})
	},
	methods: {
		choiceProcessTypeLevel(input){
			var _this = this;
			var newFilterData = Object.assign({}, this.filterData);
			OpenSelectProcessTypeLevel(function(data){
				newFilterData[input.treeid] =data[input.treeid] || "";
				newFilterData[input.typeids] = data[input.typeids] || "";
				newFilterData[input.key] = data.name || ""
				_this.filterData = Object.assign({}, newFilterData)
			})
		},
		choiceMulQuestionType(input) {
			var _this = this;
			var newFilterData = Object.assign({}, this.filterData);
			OpenselectMulCommonTree(function(data) {
				debugger
				newFilterData[input.key] = data.names || "";
				newFilterData[input.typeids] = data.ids || "";
				_this.filterData = Object.assign({}, newFilterData)
				
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : input.treeid,
				"selectedids":newFilterData[input.typeids],
				"onlyGetName":true,
			});
		},

		choiceQuestionType(input) {
			var _this = this;
			var newFilterData = Object.assign({}, this.filterData);
			OpenselectCommonTree(function(data) {
				newFilterData[input.key] = data.name || "";
				newFilterData[input.typeid] = data.id || "";
				_this.filterData = Object.assign({}, newFilterData)
				
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : input.treeid
			});
		},
        choiceEmployee(input) {
			
			var _this = this;
			var newFilterData = Object.assign({}, this.filterData);
			
			OpenselecteEmployee(function(data){
				
				/* 打开人员选择窗口 */ 
				newFilterData[input.key] = "";
				newFilterData[input.id] = "";
				newFilterData.employeeids = "";
				var depstr="";
				var depIds=[];
				for(var i=0;i<data.length;i++){
					depstr+=data[i]["name"]+";";
					depIds.push(data[i]["id"]);
				}
				newFilterData[input.key] = depstr;
				newFilterData.employeeids =JSON.stringify(depIds);
				_this.filterData = Object.assign({}, newFilterData);				
			},null,true);/* 打开人员选择窗口 */ 


		},
		choiceQuarter(input){
			let _this = this;
			let newFilterData = Object.assign({}, this.filterData);
			OpenselecteQuarters(function(data) { 
				console.log('选择的职位数据',data);

				if(IsNull(data)) return;
				newFilterData[input.key] = "";
				newFilterData[input.id] = "";

				let quartstr="";
				let quartIds="";
				for(let i=0; i<data.length; i++){
					quartstr+=data[i]["name"]+";";
					quartIds+=data[i]["id"]+";";
				}
				newFilterData[input.key] = quartstr;
				newFilterData[input.id] = quartIds;

				_this.filterData = Object.assign({}, newFilterData)
			}, {"isMult":"1"});
		},
		choiceDep(input) {
			var _this = this;
			var newFilterData = Object.assign({}, this.filterData);
			if(input.unMulti){
				OpenSelecteDep(function(data) {
					console.log('OpenSelecteDep',data);
					newFilterData[input.key] = data["Name"];
					newFilterData[input.id] = data["ID"];
					_this.filterData = Object.assign({}, newFilterData)
				});
			}else{
				OpenSelecteMulDep(function(data) {

					newFilterData[input.key] = "";
					newFilterData[input.id] = "";
					newFilterData.employee_id="";
					if(IsNull(data)){
						return;
					}
					var depstr="";
					var depIds="";
					for(var i=0;i<data.length;i++){
						depstr+=data[i]["value"]+";";
						depIds+=data[i]["id"]+";";
					}
					newFilterData[input.key] = depstr;
					newFilterData[input.id] = depIds;
					//默认返回成员id
					newFilterData.employee_id= data.id || "";
					_this.filterData = Object.assign({}, newFilterData)
				});
			}

			
		},
		confirm() {
			var _this = this;
		    this.$emit("search", this.filterData);
		},
		clear() {
			var newFilterData = {};
			var _this = this;
			for(var i=0;i < this.config.length; i++ ){

				var type=_this.config[i].type;
				if( type == 'employee'){
					newFilterData.employeeids = "";
				}else if(type == "department"){
					newFilterData.employee_id="";
				}else if(type == "treeType"){
					newFilterData[_this.config[i].typeid]="";
				}

				if(_this.config[i].id){
					newFilterData[_this.config[i].id] = "";
				}

				if(_this.config[i].defaultValue){
					console.error("Appearing the default Value", _this.config[i].defaultValue);
					newFilterData[_this.config[i].key] = _this.config[i].defaultValue;
				}else{
					newFilterData[_this.config[i].key] = "";

				

				}
			}
			_this.filterData = Object.assign({}, newFilterData);
			_this.$emit("clear", _this.filterData);
		},
		importclick(){
			this.$emit("handleimport");
		},
		exportclick(){
			this.$emit("handleexport",this.filterData);
		},
		report() {
			var _this = this;
		    this.$emit("report", this.filterData);
		},
		changeShow(){
			this.showAll = !this.showAll
			if(!this.showAll){
				$('#searchForm').css('height','50px')
				return
			}
			$('#searchForm').css('height','auto');
			this.$emit('resizeTable')
			
		}
	},
})