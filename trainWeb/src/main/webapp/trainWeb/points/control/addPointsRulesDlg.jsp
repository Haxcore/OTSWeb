<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .el-date-editor .el-range-separator,.el-date-editor .el-range__icon{
        line-height: 24px !important;
    }
    #pointsRulesVueDom{
        padding: 20px;
        height: 100%;
        width: 100%;
    }
    .el-select{
        max-width: none !important;
        min-width: 0 !important;
    }
    .el-input-number {
        line-height: 26px !important;
    }
    #context-menu, #tasks-menu {
        position: fixed;
        z-index: 1000;
        background-color: #ffffff;
        border: 1px solid #ccc;
        padding: 5px;
        box-shadow: 0px 2px 4px 1px rgba(0,0,0,0.15);
        border-radius: 6px;
        width: 115px;
        /* text-align: center; */
    }

    #context-menu ul, #tasks-menu ul {
        list-style-type: none;
        padding: 0;
    }

    #context-menu li, #tasks-menu li {
        cursor: pointer;
        padding: 5px;
    }
    #context-menu li:hover, #tasks-menu li:hover{
        background:#70b3fa ;
        color: #fff;
    }
    .el-table,table{
        border-collapse: collapse !important;
    }
    .el-table td, .el-table th{
        padding: 4px 0 !important;
    }
    .gap{
        width: 10px;
        height: 100%;
        background: #f3f3f3;
        margin-right: 60px;
    }
    .el-form-item{
        margin-bottom: 15px !important;
    }
    /* .el-step .is-vertical{
        flex-basis: 70% !important;
    } */
    .publicRight{
        width: 100%;
    }
    .unpublicRight{
        width: calc(100% - 240px);
    }
</style>
<form>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
    
    <div id="pointsRulesDom" style="height: 100%;">
        <div id="pointsRulesVueDom" >
            <div style="display: flex;height: 100%">
                <el-steps  v-if="!isPublic"  :active="active" finish-status="success" direction="vertical" style="width: 170px;"> 
                    <el-step title="<spring:message code='auto_2088'/>" ></el-step>
                    <el-step title="<spring:message code='4000_24'/>"> </el-step>
                </el-steps>
                <div class="gap"  v-if="!isPublic" ></div>
                <div :class="{ 'publicRight': isPublic, 'unpublicRight': !isPublic}">
                    <div v-if="active == 0">
                        <el-form :model="formData" ref="myForm" label-width="160px" :rules="rules" >
                            <el-row :gutter="20">
                                <el-col :span="12">
                                    <el-form-item label="<spring:message code='y_0140'/>：" prop="name">
                                        <el-input v-model="formData.name"></el-input>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12" v-if="!showParticipate">
                                    <el-form-item label="<spring:message code='y_0141'/>：" prop="particleCredit">
                                        <el-input-number v-model="formData.particleCredit" :min="min" style="width: 100%;"  @keydown.native="checkIntegerInput($event)"></el-input-number>
                                    </el-form-item>
                                </el-col>
                            </el-row>
                            
                            <el-row :gutter="20">
                                <el-col :span="12" v-if="!showOvercome">
                                    <el-form-item label="<spring:message code='y_0142'/>：" prop="overcomeCredit">
                                        <el-input-number v-model="formData.overcomeCredit" :min="min" style="width: 100%;"  @keydown.native="checkIntegerInput($event)"></el-input-number>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="<spring:message code='y_0143'/>：" prop="maxCredit">
                                        <el-input-number v-model="formData.maxCredit" :min="min" style="width: 100%;"  @keydown.native="checkIntegerInput($event)"></el-input-number>
                                    </el-form-item>
                                </el-col>
    
                            </el-row>
                            <el-row :gutter="20">
                                <el-col :span="12">
                                    <el-form-item label="<spring:message code='y_0144'/>：" prop="finishType">
                                        <el-select v-model="formData.finishType" style="width: 100%;">
                                            <el-option v-for="(op,index) in options" :key="index"
                                                :value="op.value"
                                                :label="op.label"
                                            ></el-option>
                                        </el-select>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="<spring:message code='y_0154'/>：" v-if="formData.finishType =='3' " prop="dateRange">
                                        <el-date-picker
                                            v-model="formData.dateRange"
                                            type="daterange"
                                            style="width: 100%;"
                                            start-placeholder="<spring:message code='2001_12'/>"
                                            end-placeholder="<spring:message code='2001_13'/>"
                                            :picker-options="pickerOptions"
                                            @change="handleDateChange"
                                            value-format="yyyy-MM-dd HH:mm:ss"
                                        ></el-date-picker>
                                    </el-form-item>
                                </el-col>
                            </el-row>
                            
                            <el-form-item label="<spring:message code='4000_44'/>：">
                                <el-input v-model="formData.profile" type="textarea" maxlength="100" show-word-limit></el-input>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0155'/>：" prop="trainBasicIds" v-if="showLinkTasks">
                                <el-button size="mini" @click="showTasksMenu"><spring:message code='z_0032'/></el-button>
                                <el-button size="mini" type="danger" plain @click="deleteTask('multi')"><spring:message code='auto_2447'/></el-button>
                            </el-form-item>
                        </el-form>
                        <el-table 
                            v-if="showLinkTasks"
                            style="margin-top:-20px;margin-left:110px;max-height:30vh; overflow-y: auto;max-width: 88%;overflow-x: hidden;"
                            ref="tasksTable"
                            :height="400"
                            :data="showTaskList" 
                            :header-cell-style="{backgroundColor:'#f2f2f2'}" border
                            :show-checkbox="true"
                            :selection="selection"
                            :row-key="row => row.id"
                            :style="{ 'border-collapse': 'collapse' }"
                            @select="handleSelectionChange($event,'task')"
                            @select-all="handleSelectionChange($event,'task')"
                            @row-click="handleRowClick($event,'task')"
                        >
                            <el-table-column  width="70" label="<spring:message code='4000_15'/>" type="index"> </el-table-column> 
                            <el-table-column type="selection" width="55" ></el-table-column> 
                            <el-table-column prop="type" label="<spring:message code='4000_18'/>" min-width="100"></el-table-column>
                            <el-table-column prop="name" label="<spring:message code='4000_16'/>"  min-width="100"></el-table-column>
                            <el-table-column prop="oper" label="<spring:message code='4000_07'/>" >
                                <template slot-scope="scope">
                                    <el-button icon="el-icon-delete" circle size="mini" type="danger" @click="deleteTask('single',scope.row.id)"></el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                        <el-button v-if="isPublic" type="primary" size="mini" style="margin: 15px 0 0 110px;" @click="onSaveForm"><spring:message code='auto_1217'/></el-button>
                        <div v-if="!isPublic" style="display: flex;justify-content: space-between;margin-left: 110px;">
                            <el-button type="primary" size="mini" style="margin-top: 8px;" @click="onSaveForm"><spring:message code='auto_2180'/></el-button>
                            <el-pagination
                                v-if="showLinkTasks"
                                style="margin-top: 8px;"
                                @current-change="handleCurrentChange2"
                                :current-page="pageIndex2"
                                :page-size="pageSize2"
                                layout="total, prev, pager, next, jumper"
                                :total="total2">
                            </el-pagination>
                        </div>

                        
                    </div>
                   
                    <div v-if="active == 1 && !isPublic" style="width: 100%;overflow-x: hidden;">
                        <el-form :model="memberForm" ref="memberForm" label-width="130px" inline >
                            <div style="display:flex;justify-content: space-between;">
                                <div>
                                    <el-button size="mini" type="primary" plain @click="showContextMenu"><spring:message code='4000_24'/></el-button>
                                    <el-button size="mini" type="danger" plain @click="DeleteMember('multi')"><spring:message code='auto_2447'/></el-button>
                                </div>
                                <div>
                                    <el-form-item label="<spring:message code='auto_1604'/>：">
                                        <el-input v-model="memberForm.name"></el-input>
                                    </el-form-item>
                                    <el-form-item >
                                        <el-button size="mini" type="primary" plain @click="fetchMember"><spring:message code='0000_query'/></el-button>
                                        <el-button size="mini"  @click="clearMember"><spring:message code='0000_clear'/></el-button>
                                    </el-form-item>
                                </div>
                            </div>
                        </el-form>
                        <el-table 
                            style="margin-top:-20px;max-height:50vh; overflow-y: auto;max-width: 100%;overflow-x: hidden;"
                            ref="memeberTable"
                            :data="tableData" 
                            :header-cell-style="{backgroundColor:'#f2f2f2'}" border
                            :show-checkbox="true"
                            :selection="selection"
                            :row-key="row => row.id"
                            @select="handleSelectionChange"
                            @select-all="handleSelectionChange"
                            @row-click="handleRowClick"
                        >
                            <el-table-column  width="100" label="<spring:message code='4000_15'/>" type="index"> </el-table-column> 
                            <el-table-column type="selection" width="55" ></el-table-column> 
                            <el-table-column prop="type" label="<spring:message code='0000_root'/>" min-width="100"></el-table-column>
                            <el-table-column prop="name" label="<spring:message code='4000_16'/>"  min-width="100"></el-table-column>
                            <el-table-column prop="createtime" label="<spring:message code='4000_27'/>"  min-width="100"></el-table-column>
                            <el-table-column prop="oper" label="<spring:message code='4000_07'/>" >
                                <template slot-scope="scope">
                                    <el-button icon="el-icon-delete" circle size="mini" type="danger" @click="DeleteMember(scope.row.id)"></el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                        <div style="display: flex;justify-content: space-between;align-items: center;">
                            <el-button type="primary" size="mini" style="margin-top: 8px;" @click="preStep">
                                <spring:message code='x_0413'/>
                            </el-button>
                            <el-pagination
                                style="margin-top: 10px;float: right;"
                                @size-change="handleSizeChange"
                                @current-change="handleCurrentChange"
                                :current-page="pageIndex"
                                :page-sizes="[10, 20, 30, 50]"
                                :page-size="pageSize"
                                layout="total, sizes, prev, pager, next, jumper"
                                :total="total">
                            </el-pagination>
                        </div>
                        
                    </div>
                    <div id="context-menu" style="position: fixed; display: none;">
                            <ul>
                            <li @click="addMember"><spring:message code='3000_8'/></li>
                            <li @click="addDepartment"><spring:message code='4000_26'/></li>
                            <li @click="addQuart"><spring:message code='auto_1588'/></li>
                            </ul>
                    </div>
                    <div id="tasks-menu" style="position: fixed; display: none;">
                        <ul>
                            <li @click="addTasks('trainClass')"><spring:message code='3000_78'/></li>
                            <li @click="addTasks('course')"><spring:message code='4000_30'/></li>
                            <li @click="addTasks('exam')"><spring:message code='examinationtask'/></li>
                            <li @click="addTasks('questionaire')"><spring:message code='Questionnairetask'/></li>
                            <li @click="addTasks('studygroup')"><spring:message code='z_0572'/></li>
                            <li @click="addTasks('skill')"><spring:message code='z_0611'/></li>
                        </ul>
                    </div>
                </div>
            </div>
            
        </div>
    
    </div>
</form>


<script type="text/javascript" language="javascript">
    var pointsRulesFlag = false
    var pointsRulesCallBack = null;
	var pointsRulesParam = false;
	var pointsRulesDlg = false;
    var pointsRulesVue = false;
    var dialogType = ''

    function openPointsRulesControlInner(callBack,param) {

        pointsRulesCallBack = callBack;
        pointsRulesParam = param;

        if (!pointsRulesFlag) {
        	pointsRulesFlag = true;

            pointsRulesDlg = $("#pointsRulesDom").dialog({
                autoOpen: false,
                width:parent.getContentWidth()*0.8,
                height:parent.getClientHeight() * 0.8,
                title: "",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                // open:function(event,ui){
                //    $('.ui-dialog-titlebar-close').hide();
                // },
                beforeClose: function () {
                    // if(!pointsRulesVue.isPublic && pointsRulesVue.ruleId && pointsRulesVue.tableData.length <= 0){
                    //     pointsRulesVue.$message.warning('请先添加成员再关闭！')
                    //     return false
                    // }
                },
                close: function () {
                    if(IsNull(pointsRulesVue.ruleId)){
                        pointsRulesDlg.dialog("close")
                    }
                    pointsRulesCallBack()
                },
            });
            var langStr = getLangCode();
            console.log('langStr',langStr);
            if(langStr === "EN"){
                ELEMENT.locale(ELEMENT.lang.en);
            }
            pointsRulesVue = new Vue({
                el: "#pointsRulesVueDom",
                data() {
                    return {
                        active: 0,
                        min:1,
                        ruleId:'',
                        showLinkTasks:false,
                        isPublic:false,
                        showParticipate:false,
                        showOvercome:false,
                        pageIndex:1,
                        pageSize:10,
                        pageSize2:10,
                        pageIndex2:1,
                        total2:0,
                        total:0,
                        selection:[],
                        taskSelection:[],
                        showTaskList:[],
                        tableData:[],
                        taskTable:[],
                        memberForm:{
                            name:''
                        },
                        options:[
                            {label:''+getLanguage('y_0157'),value:'0'},
                            {label:''+getLanguage('y_0158'),value:'1'},
                            {label:''+getLanguage('y_0159'),value:'2'},
                            {label:''+getLanguage('z_0136'),value:'3'},
                        ],
                        formData:{
                            id:'',
                            name:'',
                            particleCredit:1,
                            overcomeCredit:1,
                            maxCredit:1,
                            finishType:'',
                            startTime:'',
                            endTime:'',
                            profile:'',
                            trainBasicIds:'',
                            dateRange:[],
                        },
                        rules: {
                            name: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                            finishType: [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
                            maxCredit : [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
                            overcomeCredit  : [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
                            particleCredit  : [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
                            dateRange: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                        },
                        pickerOptions: {
                            disabledDate: (time) => {
                                return time.getTime() < new Date(this.formData.startTime).getTime();
                            }
                        }
                        
                    }
                },
                watch:{
                    taskTable(newVal){
                        this.total2 = newVal.length
                        this.showTaskList = newVal.slice((this.pageIndex2-1)*10,this.pageIndex2*10+1)
                    }
                },
                methods: {
                    preStep(){
                        this.active = 0
                    },
                    onSaveForm(){
                        let _this = this
                        
                        let urlmodel = dialogType == 'add' && IsNull(this.ruleId) ? 'ADD' : 'EDIT'
                        let url = urlmodel == 'ADD' ? '/mainFrame/trainWeb/creditPoint/addCreditPointTask' : '/mainFrame/trainWeb/creditPoint/editCreditPointTask'
                        this.$refs.myForm.validate((valid) => {
                            if (valid) {
                                let form = {}
                                if(this.showLinkTasks){
                                    if(!this.taskTable.length){
                                        this.$message.warning(''+getLanguage('y_0160'))
                                        return
                                    }
                                    form = {  
                                        ...this.formData,
                                        startTime:timeNumberToDate(this.formData.startTime,true),
                                        endTime:timeNumberToDate(this.formData.endTime,true),
                                        trainBasicIds:JSON.stringify(this.taskTable.map(el=>{return el.id})) 
                                    }
                                }else{
                                    form = {
                                        ...this.formData,
                                        startTime:timeNumberToDate(this.formData.startTime,true),
                                        endTime:timeNumberToDate(this.formData.endTime,true),
                                    }
                                }

                                // 点击上一步再点击下一步时调修改的接口，而且此时的id应该时新增接口返回的id
                                let _form = {
                                    ...form,
                                    id:dialogType == 'add' && !IsNull(this.ruleId) ? this.ruleId : form.id
                                }

                                PostRequest(url,function(data) {
                                    if (data["result"] == 'Failed') {
                                        OpenMsgDlg(data["param"]);
                                    }else{
                                        _this.$message.success(''+getLanguage('auto_1761'))
                                        if(urlmodel == 'EDIT'){
                                            _this.ruleId = _this.ruleId || _this.formData.id
                                        }else{
                                            _this.ruleId = data.param
                                        }
                                        if(_this.ruleId){
                                            _this.fetchMember()
                                        }
                                        if(!_this.isPublic){
                                            _this.active = 1
                                        }else{
                                            pointsRulesDlg.dialog("close")
                                            pointsRulesCallBack()
                                        }
                                        
                                    }
                                }, _form);

                            } else {
                                console.log('表单验证不通过');
                            }
                        });
                    },
                    clearMember(){
                        this.memberForm.name = ''
                    },
                    showContextMenu(event){
                        const contextMenu = document.getElementById('context-menu');
                        contextMenu.style.top = event.clientY+'px';
                        contextMenu.style.display = 'block';
                        contextMenu.style.left = event.clientX+'px';
                        // 阻止事件传播到全局点击处理程序
                        event.stopPropagation();
                    },
                    showTasksMenu(event){
                        const tasksMenu = document.getElementById('tasks-menu');
                        tasksMenu.style.top = event.clientY+'px';
                        tasksMenu.style.display = 'block';
                        tasksMenu.style.left = event.clientX+'px';
                        // 阻止事件传播到全局点击处理程序
                        event.stopPropagation();
                    },
                    hiddenMenu(type){
                        if(type === 'task'){
                            const tasksMenu = document.getElementById('tasks-menu');
                            tasksMenu.style.display = 'none';
                        }else{
                            const contextMenu = document.getElementById('context-menu');
                            contextMenu.style.display = 'none';

                        }                        
                    },
                    addMember(){
                        this.hiddenMenu()
                        let me = this
                        window.top.OpenselecteEmployee(function(data) {

                            var param = {
                                "datas" : JSON.stringify(data),
                                "id" : me.ruleId
                            };
                            PostRequest("/mainFrame/trainWeb/creditPoint/addMember",function(data) {
                                if (data["result"] == 'Failed') {
                                    OpenMsgDlg(data["param"]);
                                } else {
                                    me.fetchMember();
                                }
                            }, param);
                        });
                    },
                    addDepartment(){
                        this.hiddenMenu()
                        let me = this
                        window.top.OpenSelecteMulDep(function(data) {
                            var param = {
                                "datas" : JSON.stringify(data),//多选添加，数组后台解析
                                "id" : me.ruleId
                            };
                            PostRequest( "/mainFrame/trainWeb/creditPoint/addMember_Department", function(data) {
                                if (data["result"] == 'Failed') {
                                    OpenMsgDlg(data["param"]);
                                } else {
                                    me.fetchMember();
                                }
                            }, param);
                        });
                    },
                    addQuart(){
                        this.hiddenMenu()
                        let me = this
                        window.top.OpenselecteQuarters(function(data) {
									
                            if(data.length == 0) {
                                return;
                            } 
                            var param = {
                                "datas" : JSON.stringify(data),
                                "id" : me.ruleId
                            };
                            PostRequest( "/mainFrame/trainWeb/creditPoint/addMember_Quarters",
                                function(data) {
                                    if (data["result"] == 'Failed') {
                                        OpenMsgDlg(data["param"]);
                                    } else {
                                        me.fetchMember();
                                    }
                            }, param);
                            
                        }, {"isMult":"1" });
                    },
                    fetchMember(){
                        let param  = {
                            filter_name:this.memberForm.name,
                            id :this.ruleId,
                            idcolumn :'id',
                            page :this.pageIndex,
                            rows :this.pageSize,
                            sidx :'createtime',
                            sord :'desc',
                            querycolumn :JSON.stringify(['id', 'ownerid', 'type', 'name', 'createtime', 'oper'])
                        }
                        let me = this
                        PostRequest('/mainFrame/trainWeb/creditPoint/queryMember',function(data) {
                            if (data["result"] == 'Failed') {
                                OpenMsgDlg(data["param"]);
                            }else{
                                me.tableData = me.FomateData(data.rows)
                                me.total = data.records
                            }
                        }, param);
                    },
                    FomateData(list){
                        let result = []
                        let colum = ["id","ownerid","type","name","createtime","oper"]
                        list.map((el,index)=>{
                            let obj ={}
                            const {id,cell} = el
                            colum.map((key,i)=>{
                                obj[key] = cell[i]
                            })
                            result.push(obj)
                        })
                        return result
                    },
                    DeleteMember(id){
                        let me = this
                        if(id =='multi' && !me.selection.length){
                            me.$message.warning(''+getLanguage('y_0161'))
                            return
                        }
                        window.top.OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {

                            let pid = id!=='multi' ? [id] : me.selection.map(el=>{return el.id})

                            let param = {
                                ownerid :me.ruleId,
                                ids : JSON.stringify(pid) 
                            }
                            PostRequest('/mainFrame/trainWeb/creditPoint/deleteMember',function(data) {
                                if (data["result"] == 'Failed' && data.param) {
                                    OpenMsgDlg(data["param"]);
                                }else if(data["result"] == 'Failed'){
                                    OpenMsgDlg(''+getLanguage('auto_682'));
                                }else if(data["result"] == 'success'){
                                    let len = pid.length
                                    me.reloadMemberTable(len)
                                }
                                
                            }, param);
                        });
                        
                    },
                    handleDateChange(value) {
                        if(value.length){
                            this.formData.startTime = value[0]
                            this.formData.endTime = value[1]
                        }
                    },
                    handleSizeChange(val) {
                        this.pageSize = val;
                        this.fetchMember()
                    },
                    handleCurrentChange(val) {
                        this.pageIndex = val;
                        this.fetchMember()
                    },
                    handleSelectionChange(selection,type){
                        if(type === 'task'){
                            this.taskSelection = selection
                        }else{
                            this.selection = selection
                        }
                    },
                    handleRowClick(row,type){
                        let str = type ==='task' ? 'taskSelection' :'selection'
                        let selected =  this[str].filter(el=>{return el.id == row.id})
                        if (!selected.length) {
                            if(type ==='task'){
                                this.taskSelection.push(row)
                                this.$refs.tasksTable.toggleRowSelection(row, true);
                            }else{
                                this.selection.push(row)
                                this.$refs.memeberTable.toggleRowSelection(row, true);
                            }
                        
                        } else {
                            let filteredArray = []
                            if(type ==='task'){
                                this.$refs.tasksTable.toggleRowSelection(row, false);
                                filteredArray = this.selection.filter(item => item.id !== row.id);
                                this.taskSelection = filteredArray
                            }else{
                                this.$refs.memeberTable.toggleRowSelection(row, false);
                                filteredArray = this.selection.filter(item => item.id !== row.id);
                                this.selection = filteredArray
                            }
                            
                        }
                    },
                    handleCurrentChange2(val){
                        this.pageIndex2 = val;
                        this.showTaskList = this.taskTable.slice((this.pageIndex2-1)*10,this.pageIndex2*10+1)
                    },
                    addTasks(type){
                        this.hiddenMenu('task')
                        let IDs = this.taskTable.filter(el=>{return el.type == type}).map(el=>{return el.id})
                        let _this = this
                        if(type === 'course'){
                            openSelecteCourse(function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{multiselect:true,IDs})

                        }else if(type === 'exam'){
                            openSelecteExam (function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{multiselect:true,IDs});

                        }else if(type === 'questionaire'){
                            openSelecteQuestionnaire(function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{"isMult":"1",type:'forStudyProject',IDs});
                        }else if(type ==='trainClass'){
                            openSelecteTrainClass(function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{multiselect:true,IDs})
                        }else if(type === 'studygroup'){
                            openSelecteStudyGroup(function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{multiselect:true,IDs})
                        }else if(type === 'skill'){
                            openSelecteSKill(function(res){
                                if(res){
                                    const result = res.filter(el => !IDs.includes(el.id));
                                    _this.addlist(result,type)
                                }
                            },{multiselect:true,IDs})
                        }
                    },

                    addlist(data,type){
                        let list = []
                        let type2 = ''
                        switch (type) {
                            case 'trainClass':
                                type2=getLanguage('auto_1588')
                                break;
                            case 'course':
                                type2=getLanguage('4000_30')
                                break;
                            case 'exam':
                                type2=getLanguage('examinationtask')
                                break;
                            case 'questionaire':
                                type2=getLanguage('Questionnairetask')
                                break;
                            case 'studygroup':
                                type2=getLanguage('z_0572')
                                break;
                            case 'skill':
                                type2=getLanguage('z_0611')
                                break;
                            default:
                                break;
                        }
                        let temp = type == 0 ? 'courseId' : type == 1 ? 'examId' :'questionnaireId'
                        
                        data.forEach((el)=>{
                            let index  = this.taskTable.filter(t=>{return t.type == type2}).findIndex(i=>i.id == el.id)
                            if(index < 0){
                                let obj = {
                                    id:el.id,
                                    type:type2,
                                    typeCode:type,
                                    name:el.name,
                                }
                                list.push(obj)
                            }
                        })
                        let _copyList = JSON.parse(JSON.stringify(this.taskTable))
                        this.taskTable =[..._copyList,...list]
                    },
                    deleteTask(type,id){
                        let me = this
                        if(type == 'multi' && !me.taskSelection.length){
                            me.$message.warning(''+getLanguage('z_0229'))
                            return
                        }
                        OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
                            let list = JSON.parse(JSON.stringify(me.taskTable))
                            let selectId = type ==='multi' ? me.taskSelection.map(el=>{return el.id}) : [id]
                            let result = []
                            list.map(el=>{
                                let index = selectId.findIndex(i => i == el.id)
                                if(index < 0){
                                    result.push(el)
                                }
                            })
                            me.taskTable = result
                            me.reloadTaskTable()
                        })
                        
                    },
                    checkIntegerInput(e){
                        let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
                        if (!a || e.shiftKey ) { e.preventDefault(); }
                    },
                    reloadTaskTable(){
                        
                        let len = this.taskTable.length
                        let size = this.pageSize2
                        let page = len == 0 ? 1 : Math.ceil(len/size)
                        if(page >= this.pageIndex2){
                            this.handleCurrentChange2(this.pageIndex2)
                        }else{
                            this.pageIndex2 = page
                            this.handleCurrentChange2(page)
                        }
                    },
                    reloadMemberTable(num){
                        
                        let rest = this.total-num
                        let page = rest== 0 ? 1 : Math.ceil(rest/this.pageSize)
                        if(page >= this.pageIndex){
                            this.handleCurrentChange(this.pageIndex)
                        }else{
                            this.pageIndex = page
                            this.handleCurrentChange(page)
                        }
                        
                        
                    },

                    
                }
            });
    
        } 

        // id是积分的id form里面的id是规则id
        const { id,specialtype,isPublic,typeDlg,form,typeIndex } = pointsRulesParam

        pointsRulesVue.formData.id = id
        pointsRulesVue.showLinkTasks = specialtype ==1 ? true :false
        pointsRulesVue.showParticipate = (specialtype == 2 || typeIndex ==3) ? true :false
        pointsRulesVue.showOvercome = typeIndex == 5 ? true :false
        pointsRulesVue.isPublic = isPublic ==1 ? true :false
        pointsRulesVue.active = 0
        dialogType = typeDlg

        if(dialogType == 'add'){
            pointsRulesVue.tableData = []
            pointsRulesVue.showTaskList = []
            pointsRulesVue.taskTable = []
            pointsRulesVue.taskSelection = []
            pointsRulesVue.selection = []
            pointsRulesVue.ruleId = ''
            pointsRulesVue.pageIndex =1
            pointsRulesVue.pageIndex2 =1
            pointsRulesVue.total2 =0
            pointsRulesVue.total =0
            pointsRulesVue.memberForm.name =''

            pointsRulesDlg.dialog('option','title',''+getLanguage('y_0162'))
            pointsRulesVue.formData = {
                id:id,
                name:'',
                particleCredit:1,
                overcomeCredit:1,
                maxCredit:1,
                finishType:'',
                startTime:'',
                endTime:'',
                profile:'',
                trainBasicIds:'',
                dateRange:[]
            }

        }else{
            pointsRulesVue.pageIndex =1
            pointsRulesVue.pageIndex2 =1
            pointsRulesVue.total2 = form.refTrainBasic.length
            pointsRulesVue.total = form.memberList.length
            pointsRulesVue.ruleId = form.id
            pointsRulesVue.formData = {
                ...form,
                dateRange:form.finishTypeIndex == 3 ? [new Date(form.startTime),new Date(form.endTime)] : []
            }
            pointsRulesVue.taskTable = form.refTrainBasic
            pointsRulesDlg.dialog('option','title',getLanguage('0000_title_edit'))
        }
        if(isPublic == 1){
            if(specialtype ==1){
                pointsRulesDlg.dialog('option','height',parent.getClientHeight()*0.8)
            }else{
                pointsRulesDlg.dialog('option','height',parent.getClientHeight()*0.5)
            }
            pointsRulesDlg.dialog('option','width',parent.getContentWidth()*0.5)
        }else{
            if(specialtype ==1){
                pointsRulesDlg.dialog('option','height',parent.getClientHeight()*0.8)
            }else{
                pointsRulesDlg.dialog('option','height',parent.getClientHeight()*0.7)
            }
            pointsRulesDlg.dialog('option','width',parent.getContentWidth()*0.65)
        }
        pointsRulesVue.hiddenMenu()
        pointsRulesVue?.$refs?.myForm?.resetFields();
        pointsRulesDlg.dialog("open");
        return false;

    }

    document.addEventListener('click', function(event) {
        const contextMenu = document.getElementById('context-menu');
        const taskMenu = document.getElementById('tasks-menu');
        
        if (event.target !== contextMenu && !contextMenu.contains(event.target)) {
            // 点击了页面空白处或其他地方，关闭弹出菜单
            contextMenu.style.display = 'none';
        }
        if (event.target !== taskMenu && !taskMenu.contains(event.target)) {
            // 点击了页面空白处或其他地方，关闭弹出菜单
            taskMenu.style.display = 'none';
        }
    });

	
</script>
