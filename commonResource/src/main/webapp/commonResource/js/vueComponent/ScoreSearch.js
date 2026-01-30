// 教师报表模块的查询条件
Vue.component('score-search', {
    template: `<div class="container-flex  form-horizontal "  id="socre_filter" >

        <div class="courseMgr-header-main">
            <div class="courseMgr-header-top">
                <div class="search-formItem-top"  v-show="type == 'type_05'">
                    <label >{{label.course}}</label>
                    <div class="search-sonItem"  @click="chooseCourse">
                        <input v-model="filter.course" type="text" class="form-control  filter_cell"  
                            :placeholder=label.course readonly data-clearbtn="true" />
                        <span class="input-group-addon" style="cursor: pointer"><i class=" fa fa-binoculars"> </i></span>
                        <input v-model="filter.courseId" type="hidden" class="filter_cell" id="filter_courseId"/>
                    </div>
                </div>
                <div class="search-formItem" v-if="!self">
                    <label>{{label.employee}}</label>
                    <div class="search-sonItem" @click="chooseEmployee">
                        <input v-model="filter.employee_names" type="text" class="form-control filter_employee filter_cell" :placeholder=label.employee readonly
                            id="filter_employee" data-clearbtn="true" /> <span class="input-group-addon" id="filter_employee_b"
                            style="cursor: pointer"><i class=" fa fa-binoculars">
                            </i></span>
                        <input v-model="filter.employee_ids" type="hidden" id="filter_employee_ids" class="filter_cell"/>
                    </div>
                </div>
                <div class="search-formItem" v-if="type == 'type_06'">
                    <label>{{label.exam}}</label>
                    <div class="search-sonItem" style="min-width:200px">
                        <input v-model="filter.examQuestion" id="filter_examQuestion" type="text" class="form-control  filter_cell" style="width:85%"
                            @keydown="handleInput"
                            />
                    </div>
                </div>
                <div class="search-formItem-top">
                    <label>{{label.timeFrame}}</label>
                    <div class="search-sonItem">
                        <select @change="chooseTimeFrame" :placeholder=label.timeFrame id="filter_timeFrame" style="height:32px;width:160px">
                            <option v-for="item in label.timeFrameOption" :key="item.value" :value="item.value">{{item.label}}</option>
                        </select>
                    </div>
                </div>
                
                <div class="search-formItem" v-show=" showTimeFilter">
                    <label>{{label.startTime}}</label>
                    <div class="search-sonItem" @click="datePicker">
                        <input type="text" class="form-control filter_dep filter_cell date-picker"
                            :placeholder=label.startTime id="filter_start" data-clearbtn="true" />
                        <span class="input-group-addon input-group-addon-start " style="cursor: pointer"><i class=" fa fa-clock-o">
                            </i></span>
                    </div>
                </div>

                <div class="search-formItem" v-show="showTimeFilter">
                    <label>{{label.endTime}}</label>
                    <div class="search-sonItem" @click="datePicker">
                        <input type="text" class="form-control filter_dep filter_cell date-picker"
                        :placeholder=label.endTime id="filter_end" data-clearbtn="true" />
                    <span class="input-group-addon input-group-addon-end" style="cursor: pointer"><i class=" fa fa-clock-o">
                        </i></span>
                    </div>
                </div>
            </div>
            <div class="search-menu-btn-box" @click="changeShow">
                <span :class="[showAll ?'glyphicon glyphicon-menu-up': 'glyphicon glyphicon-menu-down']" id="score_showAllSearch" ></span>
            </div> 
        </div>
        


        <div class="courseMgr-header-search header-search-close" id="courseMgr-header-search" v-show="showAll">
            <div class="headerSearch_hidden_top">
                <div class="search-formItem ">
                    <label>{{label.project}}</label>
                    <div class="search-sonItem" @click="chooseProject">
                        <input type="text" class="form-control filter_project  filter_cell  required filter_needcheck  "
                            :placeholder=label.project id="filter_project" name="filter_project"
                            data-clearbtn="true" />
                        <span class="input-group-addon filter_project" style="cursor: pointer"><i class=" fa fa-binoculars">
                            </i></span>
                    </div>
                </div>
                <div class="search-formItem">
                    <label>{{label.subject}}</label>
                    <div class="search-sonItem" @click="chooseSubject">
                        <input type="text" :placeholder=label.subject id="filter_km" name="filter_km" 
                            class="form-control filter_km filter_cell required filter_needcheck" data-clearbtn="true" />
                        <input type="hidden"
                                id="filter_subjectID" class="filter_cell"
                                style="width: 0px; height: 0px" /> 
                        <span class="input-group-addon filter_km" style="cursor: pointer"><i class=" fa fa-binoculars">
                            </i></span>
                    </div>
                </div>
                
                <div class="search-formItem" v-if="!self">
                    <label>{{label.partment}}</label>
                    <div class="search-sonItem" @click="choosePartment">
                        <input v-model="filter.dep_names" type="text" class="form-control filter_dep filter_cell" :placeholder=label.partment readonly
                            id="filter_dep" data-clearbtn="true" /> 
                        <span class="input-group-addon" id="filter_dep_b" style="cursor: pointer"><i class=" fa fa-binoculars"> </i></span>
                        <input v-model="filter.dep_ids" type="hidden" id="filter_dep_ids" class="filter_cell"/>
                    </div>
                </div>

                <div class="search-formItem" v-if="!self && !hiddenvisitor">
                    <label>{{label.visitor}}</label>
                    <div class="search-sonItem" @click="chooseVisitor">
                        <input v-model="filter.visitor_names" type="text" class="form-control  filter_cell" :placeholder=label.visitor readonly
                            id="filter_visitor" data-clearbtn="true" /> 
                        <span class="input-group-addon" id="filter_visitor_b"style="cursor: pointer"><i class=" fa fa-binoculars"></i></span>
                        <input v-model="filter.visitor_ids" type="hidden" id="filter_visitor_ids" class="filter_cell"/>
                    </div>
                </div>
                <div class="search-formItem" v-if="!self && !hiddenvisitor">
                    <label style="padding-left:0px">{{label.company}}</label>
                    <div class="search-sonItem" @click="chooseCompany">
                        <input v-model="filter.comp_names" type="text" class="form-control  filter_cell" :placeholder=label.company readonly
                            id="filter_company" data-clearbtn="true" />
                        <span class="input-group-addon" id="filter_company_b" style="cursor: pointer"><i class=" fa fa-binoculars"> </i></span>
                        <input v-model="filter.comp_ids" type="hidden" id="filter_company_ids" class="filter_cell"/>
                    </div>
                </div>
                <div class="search-formItem">
                    <label>{{label.number}}</label>
                    <div class="search-sonItem" style="min-width:200px">
                        <input v-model="filter.examno" id="filter_examno" type="text" class="form-control  filter_cell" 
                            @keydown="handleInput"     
                            :placeholder=label.number 
                            />
                    </div>
                </div>
                
            </div>
        </div>
        <div class="courseMgr-header-btn">

            <div class="search-btn-group-right">
                <button class="btn btn-primary " type='button' @click="onQuery">
                    {{searchBtn}}
                </button>
                <button v-if="type == 'type_05'" class="btn btn-primary " type='button' @click="onDistribution">
                    {{distributeBtn}}
                </button>
                <button v-if="type == 'type_05'" class="btn btn-primary " type='button' @click="onCompare">
                    {{compareBtn}}
                </button>
                <button class="btn btn-default "  type='button' id="clear" @click="onClear">
                    {{clearBtn}}
                </button>
                <button v-if="type == 'type_01'||type == 'type_05' || type=='type_06'" class="btn btn-primary " type='button' @click="onExport" >
                    {{exportBtn}}
                </button>
            </div>
        </div>

</div>`,
	props:{
        /*
            type_01:成绩查询,
            type_02:成绩分布,
            type_03:历史成绩对比,
            type_04:错题统计,
            type_05:OTS培训统计报表,
            type_06:伯努利仿真成绩查询
        */
        type:String,
        self:Boolean,
        hiddenvisitor:Boolean,
        filterparam:Object,
        resizeheight:Function,
        onsearch:Function,
        ondistribution:Function,
        oncompare:Function,
        onupdate:Function,
	},
	data() {
		return {
            showAll:false,
            label:{
                project:getLanguage("2001_26"),
                subject:getLanguage("2001_14"),
                startTime:getLanguage("2001_12"),
                endTime:getLanguage("2001_13"),
                employee:getLanguage("2001_11"),
                partment:getLanguage("2001_10"),
                visitor:getLanguage("auto_1508"),
                company:getLanguage("auto_2163"),
                number:getLanguage("2001_22"),
                course:getLanguage("4000_30"),
                timeFrame: getLanguage("auto_2557"),
                exam:getLanguage("z_1130"),
                timeFrameOption:[
                    {
                        value:'thisWeek',
                        label:getLanguage("x_0823")
                    },
                    {
                        value:'thisMonth',
                        label:getLanguage("x_0531")
                    },
                    {
                        value:'thisYear',
                        label:getLanguage("x_0824")
                    },
                    {
                        value:'all',
                        label:getLanguage("auto_1263")
                    },
                    {
                        value:'custom',
                        label:getLanguage("z_0136")
                    },
                ]
            },
            searchBtn:getLanguage("0000_query"),
            clearBtn:getLanguage("0000_clear"),
            exportBtn:getLanguage("z_0026"),
            compareBtn:getLanguage("2001_8"),
            distributeBtn:getLanguage("2001_7"),
            synUpdataBtn:getLanguage("z_0508"),
            authType:'',
            projectName:'',
            filter:{
                dep_names:'',
                dep_ids:'',
                comp_names:'',
                comp_ids:'',
                visitor_names:'',
                visitor_ids:'',
                employee_ids:'',
                employee_names:'',
                examno:'',
                course:'',
                courseId:'',
                examQuestion:''
            },
            showTimeFilter:false,
               			
		}
    },
	mounted() {
        console.log('filterparam',this.filterparam, this.hiddenvisitor, this.self);
        const {employee_ids,employee_names,start,end} = this.filterparam
        if(employee_ids){
            this.filter.employee_ids = employee_ids
            this.filter.employee_names = employee_names
            $("#filter_employee_ids").val(employee_ids)
            $("#filter_employee").val(employee_names)
        }
        if(start){
            $('#filter_start').val(start)
        }
        if(end){
            $('#filter_end').val(end)
        }
        if(start || end){
            this.showTimeFilter = true
        }
        switch(this.type){
            case 'type_01':
                this.authType = "2001_OTSmgr_4"
                break;
            case 'type_02':
                this.authType = "2001_OTSmgr_15"
                break;
            case 'type_03':
                this.authType = "2001_OTSmgr_16"
                break;
            case 'type_04':
                this.authType = "2001_OTSmgr_17"
                break;
            default:
                break
        }
    },
	methods: {
        handleInput(e){ 
            let a = e.key.replace(/\s/g, "");//限制输入空格

			if (!a) { e.preventDefault(); }
        }, 
        changeShow(){
            this.showAll= !this.showAll;
            let msg = this.showAll ? 140 : 0
            this.$emit('resizeheight',msg)
        },
        onQuery(){
            let start = $('#filter_start').val()
            let end = $("#filter_end").val()
            if(start && end && start > end){
                OpenMsgDlg(''+getLanguage('auto_2033')+'')
                return
            }
            this.$emit('onsearch')
        },
        onDistribution() {
            if (this.type == 'type_05') {
                this.$emit('ondistribution');
            }
        },
        onCompare() {
            if (this.type == 'type_05') {
                this.$emit('oncompare');
            }
        },
        onUpdate(){
            // if(this.type!=='type_01' && !$(".filter_needcheck").valid())//检查所有fliter_needcheck类型的元素
			// 	{
			// 		console.log(""+getLanguage("auto_2748")+"");
			// 		return;
            //     }
            this.$emit('onupdate')
        },
        onExport(){
            if(this.type =='type_01' || this.type =='type_05' || this.type == 'type_06')
				{
					this.$emit('onexport')
                }
            
        },

        chooseProject(){
            let param = {
                "type":"forOtsReport",
                "authType":this.authType,
                reqUrl: this.type === 'type_05'?'/mainFrame/OtsWeb/queryCloudOTSAllProject'
                        :'/mainFrame/OtsWeb/queryOTSProject'
            }
            OpenselecteOTSProject(function(data) {
                $("#filter_project").val(data["name"]);
            }, param);
        },

        chooseSubject(){
            if (IsNull($("#filter_project").val())) {
                OpenMsgDlg(getLanguage('z_0750'));
                return;
            }
            let _this = this
            let param = {
                "projectName":$("#filter_project").val(),
                "type":"forOtsReport",
                "authType":this.authType,
                reqUrl: this.type === 'type_05'?'/mainFrame/OtsWeb/queryCloudOTSAllSubject'
                        :'/mainFrame/OtsWeb/queryOTSSubject'
            }
            OpenselecteOTSSubject(function(data){
                console.log(data);
                $("#filter_km").val(data["name"]);
                if(_this.type =='type_03' ||_this.type =='type_04'){
                    $("#filter_subjectID").val(data["id"]);
                }
            }, param);

        },
        chooseTimeFrame(){
            if($("#filter_timeFrame").val() == 'custom'){
                this.showTimeFilter = true
            }else{
                this.showTimeFilter = false
            }
        },
        chooseEmployee(){

            let _this = this
            const ids =  this.filter.employee_ids?.split(",") 
            const names =  this.filter.employee_names?.split(",") 

            OpenselecteEmployee(function(data) { 

                _this.filter.employee_names=''
                _this.filter.employee_ids=''					

                $.each(data, function(i,v){		
                    
                    if(i===data.length-1){
                        _this.filter.employee_names +=v.name;
                        _this.filter.employee_ids  += v.id;
                    }else{
                        _this.filter.employee_names +=v.name+",";
                        _this.filter.employee_ids  += v.id+",";
                    }
                });	

                _this.$forceUpdate();//强制更新视图

            },'',true,ids,names);

           

        },

        choosePartment(){
            let _this = this
            const depIds = this.filter.dep_ids ? this.filter.dep_ids : null
            OpenSelecteMulDep(function(data) {
    
                _this.filter.dep_names='';
                _this.filter.dep_ids='';

                $.each(data, function(i,v){	
                    if (_this.filter.dep_names == "") {
                        _this.filter.dep_names = v.value;
                        _this.filter.dep_ids = v.id;
                    } else {
                        _this.filter.dep_names += "," + v.value;
                        _this.filter.dep_ids += "," + v.id;
                    }
                });	

                _this.$forceUpdate();//强制更新视图
            },depIds);	
            
           
        },
        chooseVisitor(){
            let _this = this
            const ids =  this.filter.visitor_ids?.split(",") 
            const names =  this.filter.visitor_names?.split(",") 

            OpenselecteVisitor(function(data) { 

                _this.filter.visitor_names=''
                _this.filter.visitor_ids=''					

                $.each(data, function(i,v){		
                    
                    if(i===data.length-1){
                        _this.filter.visitor_names +=v.name;
                        _this.filter.visitor_ids  += v.id;
                    }else{
                        _this.filter.visitor_names +=v.name+",";
                        _this.filter.visitor_ids  += v.id+",";
                    }
                });	

                _this.$forceUpdate();//强制更新视图

            },'',true,ids,names);

        },
        chooseCompany(){
            let _this = this
            const comIds = this.filter.comp_ids ? this.filter.comp_ids :null
            OpenSelecteMulVisitorCompany(function(data){
                _this.filter.comp_names = "";
                _this.filter.comp_ids = "";

                $.each(data, function(i, v) {
                    if (_this.filter.comp_names == "") {
                        _this.filter.comp_names = v["value"];
                        _this.filter.comp_ids = v["id"];
                    } else {
                        _this.filter.comp_names += "," + v["value"];
                        _this.filter.comp_ids += "," + v["id"];
                    }
                });

                _this.$forceUpdate();//强制更新视图
                
            },comIds);

        },
        chooseCourse(){
            let IDs=[]
            let _this = this
			if(this.filter.courseId){
				IDs = this.filter.courseId
			}
			console.log('chooseCourse',);
			//根据权限过滤
			openSelecteCourse(function(data){
				//多选对象
				let ids=[];
				let names="";
				if(data){
					data.forEach((e)=>{
						names+=e.name+";";
						ids.push(e.id);
					})
                }	
                _this.filter.course = names
                _this.filter.courseId = ids
		  	},{multiselect:true,IDs,checkAllState:true});
        },
        datePicker(){

            $('.date-picker').datepicker({
                language: getDatepickerLanguageType(),
                autoclose : true,
                todayHighlight : true,
                format: "yyyy-mm-dd"
            })	
            // 图标点击触发结束时间的选择
            $(".input-group-addon-end").click(function() {
                $("#filter_end").trigger("focus");
            })
            // 图标点击触发开始时间的选择
            $(".input-group-addon-start").click(function() {
                $("#filter_start").trigger("focus");
            })
        },
        onClear(){
            this.filter={
                dep_names:'',
                dep_ids:'',
                comp_names:'',
                comp_ids:'',
                visitor_names:'',
                visitor_ids:'',
                employee_ids:'',
                employee_names:'',
                examno:'',
                course:'',
                courseId:''
            }
			$(".filter_cell").val("");
        }
        

	}
	
})
