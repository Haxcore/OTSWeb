
<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
<style>
    #commonSelTableDlg{
        padding: 20px;
        min-height: 600px !important;
        max-height: 800px !important;
        min-width: 950px !important; 
        position: relative;
    }
    table{
        border-spacing: 0 !important;
    }
    .el-table{
        border-left: 1px solid #ebeef5;
    }
    .el-table::before{
        content: '';
        height: 0 !important;
    }
    .el-table th.is-leaf{
        border-right: 1px solid #e1e1e1;
    }
    .el-table td, .el-table th{
        padding: 4px 0 !important;
    }
    .el-select-dropdown, .el-popper{
        min-width: 120px !important;
    }
    .el-form-item {
        margin-bottom: 15px !important;
    }
    .el-select {
        min-width: auto !important;
    }
    .table-pagination{
        position: absolute;
        left: 20px;
        right: 20px;
        bottom: 0;
        background: #eff3f8;
        padding: 5px 12px !important;
        border-top: 1px solid #e1e1e1;
        border-bottom: 1px solid #e1e1e1;
    }
    .pagination-main{
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .pageTurn{
        display: flex;
        justify-content: center;
        align-items: center;
    }
    .page-center{
        padding: 0 15px;
        margin: 0 15px;
        position: relative;
    }
    .page-center::after{
        content: '';
        position: absolute;
        top: 4px;
        left: 0px;
        height: 20px;
        width: 2px;
        background: #C9D4DB;
    }
    .page-center::before{
        content: '';
        position: absolute;
        top: 4px;
        right: 0px;
        height: 20px;
        width: 2px;
        background: #C9D4DB;
    }
    .firstPage{
        height: 23px;
        width: 23px;
        padding: 4px;
        border-radius: 50%;
        border: 1px solid #c9d4db;
        background: #fff;
    }
    .current_page{
        width: 30px;
        text-align: center;
        height: 28px;
        border: none !important;
    }
    .firstPage:hover,.refreshIcon:hover{
        cursor: pointer;
    }
    .hasSelected{
        font-size: 20px;
        font-weight: 500;
        color: #000;
        line-height: 50px;
        border-bottom: 1px solid #e5e5e5;
    }
    .online{
        display: flex;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    .el-table__body tr.current-row>td {
        background-color: #e6f2ff !important;
    }
</style>

<div id="commonSelTableDlg" style="display: none;">
    <div id="selectTableTemplate">
        <div style="display: flex;">
            <div style="flex: 1;">
                <el-form v-if="filterList && filterList.length" :inline="true" :model="formInline" class="demo-form-inline">
                    <el-form-item :label="item.label" v-for="(item,index) in filterList" :key="index">
                      <el-input v-if="!item.type" v-model="formInline[item.key]" placeholder="<spring:message code='auto_624'/>"></el-input>
                      <el-date-picker
                            v-if="item.type === 'dataPick'" 
                            v-model="formInline[item.key]"
                            type="date"
                            value-format="yyyy-MM-dd"
                            style="width: 100%;"
                            :placeholder="selecttip" 
                        ></el-date-picker>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" size="small" @click="onSearch"><spring:message code='0000_query'/></el-button>
                      <el-button size="small" @click="onClear"><spring:message code='0000_clear'/></el-button>
                      <el-button v-if="type == 'type_scoreDetail'" size="small" @click="onExport"><spring:message code='z_0026'/></el-button>
                      <el-button v-if="type == 'type_condition'" size="small" @click="onLoading"><spring:message code='x_0327'/></el-button>
                    </el-form-item>
                </el-form>
                <el-table
                    ref="multipleTable"
                    :data="tableData"
                    tooltip-effect="dark"
                    style="width: 100%;"
                    height="482"
                    :row-key="getRowKey"
                    :highlight-current-row ="!isMulti"
                    :show-checkbox="true"
                    :header-cell-style="{backgroundColor:'#f2f2f2'}"
                    @selection-change="handleSelectionChange($event)"
                    @row-click="toggleRowSelections"
                    @current-change="handleSingleChange"
                >
        
                    <el-table-column  width="80" label="<spring:message code='4000_15'/>">
                        <template slot-scope="scope">
                            {{((currentPage-1)*pageSize)+scope.$index+1}}
                        </template>
                    </el-table-column> 
                    <el-table-column v-if="isMulti == true" type="selection" width="55" ></el-table-column> 
        
                    <el-table-column v-for="(item,_index) in labelList" :key="_index" :min-width="item.width || 110" :label="item.label" show-overflow-tooltip>
                        <template slot-scope="scope">
                            <el-button v-if="item.label == '<spring:message code='4000_07'/>' && type == 'type_scoreDetail'" type="primary" plain size="mini" @click="stepDetail(scope.row)"><spring:message code='auto_655'/></el-button> 
                            <el-button v-if="item.label == '<spring:message code='4000_07'/>' && (type == 'type_activityFaultManage' ||type =='type_faultManageDetail')" 
                                type="primary"
                                plain 
                                size="mini" 
                                @click="cancelFalut(scope.row)"
                            ><spring:message code='x_0721'/></el-button> 
                            <!-- <el-button v-if="_index+1 == scope.row.cell.length && type == 'type_condition'" type="primary" plain size="mini"><spring:message code='x_0339'/></el-button>  -->
                            <span v-else>
                                {{
                                    item?.dataIndex?scope.row[item.dataIndex]:scope.row.cell[_index+1]
                                }}
                            </span>
                        </template>
                    </el-table-column>
        
                </el-table>
                <div class="table-pagination">
                    <div class="pagination-main">
                        <img class="refreshIcon" src="trainWeb/img/refresh.svg" alt="<spring:message code='3000_47'/>" @click="onSearch" >
                        <div class="pageTurn">
                            <div>
                                <img class="firstPage" src="trainWeb/img/left2.svg" alt="<spring:message code='x_0722'/>" @click="handleCurrentChange('first')">
                                <img class="firstPage" src="trainWeb/img/left.svg" alt="<spring:message code='y_0043'/>"  @click="handleCurrentChange('prev')">
        
                            </div>
                            <div class="page-center">
                                <input class="current_page" id="topageDom" type="text" :value="currentPage" @keydown="inputDown" @change="changePageNum" style="height: 24px;">
                                <span><spring:message code='auto_1241'/>{{records >0 ? total : 1}}<spring:message code='auto_1245'/></span>
                            </div>
                            <div>
                                <img class="firstPage" src="trainWeb/img/right.svg" alt="<spring:message code='y_0044'/>" @click="handleCurrentChange('next')" >
                                <img class="firstPage" src="trainWeb/img/right2.svg" alt="<spring:message code='x_0723'/>" @click="handleCurrentChange('last')"  >
                                <select style="border: none;margin-left: 6px;height: 24px;" @change="handleSizeChange">
                                    <option value="15" selected="selected">15</option>
                                    <option value="30">30</option>
                                    <option value="50">50</option>
                                </select>
                            </div>
                        </div>
                        <div>
                            <span v-if="records >0">
                                <span>{{startNum}}-{{endNum}}</span>
                                <span style="padding-left: 5px;"><spring:message code='auto_1241'/>{{records}}<spring:message code='auto_1242'/></span>
                            </span>
                            <span v-else><spring:message code='auto_1243'/></span>
                        </div>
                    </div>
                </div>
            </div>
            <!-- <div style="width: 200px;padding-left: 15px;" v-if="isMulti">
                <div class="hasSelected"><spring:message code='auto_1158'/></div>
                <div style="margin-top: 15px;" id="selectCommonItemDom">

                    <ul class="">
                        <li v-for="(item,index) in multipleSelection" :key="item.id" class="online">
                            <div class="close-icon" v-on:click="deleteFunc(item)"></div>
                            <div class="tomit cont" v-html="item.cell[nameIndex]" ></div>
                        </li>
                    </ul>
                   
                </div>
            </div> -->
        </div>
        
        
    </template>
</div>


<script type="text/javascript">

    var langStr = getLangCode();
    if (langStr === "EN") {
        ELEMENT.locale(ELEMENT.lang.en);
    }
    var commonSelTable_CallBack = null;
    var commonSelTable_Url = null;
    var commonSelTable_Type = null;
    var commonSelTable_PostData = null;
    var g_commonSelTableInner = false;
	var g_commonSelTableDlg = null;
    var commonTableVue = null
    var g_param= null
    var g_isMulti= null

    //应为有onClearn，导致查询两边，不改动onClearn，加一个字段保证初始化查询一遍
    var initSearchType = false

    function InitselectTableInner(callBack, url, type, postData, labelList,filterLable,titleDlg,isMulti, p) {
		console.log('type', type,isMulti);
 
		commonSelTable_CallBack = callBack;
		commonSelTable_Url = url;
		commonSelTable_Type = type;
        commonSelTable_PostData = postData;
        g_param = p
        g_isMulti = isMulti
        initSearchType = false
        ShowLoading();
		
        if ( !g_commonSelTableInner) {

            g_commonSelTableInner = true;
            commonTableVue = new Vue({
                el: "#selectTableTemplate",
                data() {
                    return {
                        isMulti:false,
                        type:'',
                        formInline:{},
                        currentPage:1,
                        pageSize:15,
                        total:1,
                        records:0,
                        startNum:0,
                        endNum:0,
                        nameIndex:null,
                        tableData: [],
                        multipleSelection: [],
                        labelList:[],
                        filterList:[],
                        preventSelectionChange: false,
                        oper:getLanguage('4000_07'),
                        selecttip:getLanguage('auto_626')
                    }
                },
                methods: {
                    changePageNum(e){
                        this.currentPage = e.target.value
                        loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData)

                    },
                    inputDown(event){
                        if (event.key === 'Enter') {
                            event.preventDefault()
                            $('#topageDom').blur();
                        }
                    },
                    cancelFalut(row){
                        let _this = this
                        let publishState = sessionStorage.getItem("cPubState")
                        let msg = getLanguage('x_0724')
                        if(!parseInt(publishState)){
                            _this.$message.warning(msg)
                            return false;
                        };
                       
                        if(_this.type =='type_activityFaultManage'){
                            const active_param ={
                                fid:row.id,
                                ptype :row.cell[row.cell?.length-1],
                                taskid :commonSelTable_PostData.taskid,
                            }
                            PostRequest('/mainFrame/trainWeb/Course/cancelEffectOTSConfig', function(data){
                                if(data.result == 'success'){
                                    _this.$message.success(getLanguage('x_0341'))
                                    _this.onSearch()
                                }else{
                                    let msg = data.param ?  data.param : getLanguage('x_0342');
                                    _this.$message.error(msg)
                                }
                            },active_param);
                        }else if(_this.type =='type_faultManageDetail'){
                            const postParam = {
                                eids:JSON.stringify([commonSelTable_PostData.eid]),
                                groups :JSON.stringify([{id:row.id}]),
                                projectname:g_param.project,
                                ptype :row.cell[row.cell?.length-1],
                                taskid :commonSelTable_PostData.taskid
                            }
                            PostRequest('/mainFrame/trainWeb/Course/cancelOTSConfig', function(data) {
                                if (data.result == 'success') {
                                    _this.$message.success(getLanguage('x_0341'));
                                    _this.onSearch();
                                } else {
                                    let msg = data.param ? data.param : getLanguage('x_0342');
                                    _this.$message.error(msg);
                                }
                            }, postParam)
                        };
                       
                    },
                    onSearch(){
                        if(this.formInline.name){
                            this.currentPage = 1
                            loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData,this.formInline)
                        }else{
                            loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData,this.formInline)
                        }
                        
                    },
                    onClear(){
                        this.formInline = {}
                        loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData,this.formInline)
                    },
                    onExport(){
                        let _this = this
                        OpenExportDlg(function (param) {

                            let filter = {
                                ...commonSelTable_PostData,
                                ename:_this.formInline.ename ? _this.formInline.ename : "" ,
                            }
                            if (param["type"] != "all") {
                                filter["rows"] = _this.pageSize;
                                filter["start"] = param["start"];
                                filter["end"] = param["end"];
                            }
                            turnpage('/mainFrame/trainWeb/Course/exportOTSTrainScoreDetail', filter);
                        });
                    },
                    handleSingleChange(selection){
                        console.log('单选',selection);
                        this.multipleSelection = [selection];
                    },
                    handleSelectionChange(selection) {
                        console.log('selection',selection);

                        if(this.preventSelectionChange){
                            this.preventSelectionChange = false
                            return
                        }
                        
                         
                        let _this = this
                        // if(g_isMulti == 'single'){
                        //     if(selection.length == this.tableData.length){
                        //         return
                        //     }
                        //     if (selection.length > 1) {
                        //         console.log('123132312312');
                        //         const lastSelectedRow = selection[selection.length - 1];
                        //         selection.map((el,index)=>{
                        //             if(index !== lastSelectedRow.length-1){
                        //                 this.$refs.multipleTable.toggleRowSelection(el, false);
                        //             }
                        //         })
                        //         this.$refs.multipleTable.toggleRowSelection(lastSelectedRow, true);
                        //         this.multipleSelection = lastSelectedRow;
                        //     }else{
                        //         this.multipleSelection = selection;
                        //     }
                        // }else if(g_isMulti == 'multi'){

                            let IDS = [] 
                            let prevDelete = []
                            let filteredArray = []

                            if(selection?.length){
                                IDS = selection?.map(el=>{return el.id})
                                prevDelete = this.multipleSelection?.filter(item => !IDS.includes(item.id)).map(el => {return el.id});
                                prevDelete.map(el=>{
                                    if(this.isRowSelected(el)){
                                        filteredArray.push(el)
                                    }
                                })
                            }

                            if(!selection?.length && this.multipleSelection?.length){
                                let list = [...this.multipleSelection]
                                list.map((el,index)=>{
                                    if(this.isRowSelected(el.id)){
                                        this.multipleSelection.splice(index,1)
                                    }
                                })
                            }else{
                                selection.map(el=>{
                                    const isSelected = this.multipleSelection?.some(
                                        selected => this.getRowKey(selected) === this.getRowKey(el)
                                    );
                                    if(!isSelected){

                                        this.multipleSelection = [...this.multipleSelection,el]
                                    }
                                    if(filteredArray?.length){
                                        filteredArray.map((item,_index)=>{

                                            this.multipleSelection = this.multipleSelection?.filter(ml => {return ml.id !==item} )
                                        })
                                    }
                                })
                            }
                           

                        // }
                    },
                    isRowSelected(id) {
                        let flag = false
                        let list = this.tableData.map(el=>{
                            if(el.id ==id){
                                flag = true
                            }
                        })
                        return flag;
                    },
                    toggleRowSelections(row){

                    },
                    handleSizeChange(e) {
                        let num = e.target.value
                        if(num >this.records){
                            this.currentPage = 1
                        }else if(((this.currentPage-1)*num) > this.records){
                            this.currentPage = Math.ceil(this.records / num)
                        }
                        this.pageSize = num
                        
                        loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData)
                    },
                    handleCurrentChange(item) {
                        console.log('this.$refs.multipleTable.selection',this.$refs.multipleTable.selection?.length);
                        if(this.$refs.multipleTable.selection?.length > 0){
                            this.preventSelectionChange = true;
                        }
                        this.saveSelectedRows();
                        let _this = this

                        switch (item) {
                            case 'first':
                                this.currentPage = 1
                                break;
                            case 'last':
                                this.currentPage = this.total
                                break;
                            case 'prev':
                                if(this.currentPage-1 < 1) return
                                this.currentPage = this.currentPage - 1
                                break;
                            default:
                                if(this.currentPage+1 > this.total) return
                                this.currentPage = this.currentPage + 1 

                                break;
                        }

                        loadTableData(commonSelTable_CallBack, commonSelTable_Url, commonSelTable_Type, commonSelTable_PostData)
                        
                    },
                    stepDetail(row){
                        openCourseScoreStepDlg(function(params) {
				
                        },{
                            rowId:row.cell[row.cell?.length-1],
                            detailUrl:'/mainFrame/trainWeb/queryOTSTrainStepDetail',
                            exportUrl:'/mainFrame/trainWeb/exportOTSTrainStepDetail',
                            type:'courseStep'
                        })
                    },
                    saveSelectedRows() {
                        
                        const selection = this.$refs.multipleTable.selection;
                        selection.map(el=>{
                            const isSelected = this.multipleSelection.some(
                                selected => this.getRowKey(selected) === this.getRowKey(el)
                            );
                            if(!isSelected){
                                this.multipleSelection = [...this.multipleSelection,el]
                            }
                        })
                    },
                    restoreSelectedRows() {
                        const { tableData, multipleSelection } = this;
                        for (const row of tableData) {
                            const isSelected = multipleSelection.some(
                                selected => this.getRowKey(selected) === this.getRowKey(row)
                            );
                            if (isSelected) {
                                this.$nextTick(() => {
                                    this.$refs.multipleTable.toggleRowSelection(row, true);
                                });
                            }
                        }
                        console.log('restoreSelectedRows',multipleSelection);
                    },
                    selectRow(){
                        let _this = this
                        const { selectdName } = g_param 
                        if( this.isMulti && selectdName && selectdName!==''){
                            this.tableData.forEach(row => {
                                if(row.cell[1] === selectdName){
                                    _this.$refs.multipleTable.toggleRowSelection(row,true);
                                }
                            });
                        }   
                    },
                    deleteFunc(row){
                        const index = this.multipleSelection.indexOf(row); // 检查行是否已选中
                        if (index > -1) {
                            this.multipleSelection.splice(index, 1); // 如果已选中，则取消选中
                            this.$refs.multipleTable.toggleRowSelection(row,false);
                        }
                        console.log('deleteFunc',this.multipleSelection);

                    },
                    getRowKey(row){
                        return row.id
                    }

                }

            });			
			g_commonSelTableDlg = $("#commonSelTableDlg").dialog({
                autoOpen: false,
            	width:"auto",
                title: titleDlg,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                const {isMulti,multipleSelection} = commonTableVue
                                let list = []
                                if(!Array.isArray(multipleSelection)){
                                    list = [{...multipleSelection}]
                                }else{
                                    list =multipleSelection
                                }
                                if( isMulti !== 'no' && !list.length){
                                    commonTableVue.$message.warning(getLanguage('x_0725'))
                                    return 
                                }
                                commonSelTable_CallBack(list);
                                console.log('已选择',list);
                                
								g_commonSelTableDlg.dialog("close");
                            }
                        },{
                        	text:"<spring:message code='0000_cancle'/>",
                            "class": "btn  btn-minier",
                            click: function () {
								g_commonSelTableDlg.dialog("close");
                            }
                        },
         				 
                    ],/* 按钮 */
                close: function () {

                }
			});
        } else {
            commonTableVue.onClear();
        }
        formatAjaxToPromise({
            url: url,
            data: {token:sGet("token"),...postData,page:1,rows:15},
            processData: true
        }).then((res)=>{
            initSearchType = true
            commonTableVue.type = commonSelTable_Type
            commonTableVue.labelList = labelList
            commonTableVue.filterList = filterLable
            
            commonTableVue.isMulti = isMulti == 'multi' ? true : isMulti == 'single' ? false : 'no'
            commonTableVue.multipleSelection = []
            commonTableVue.currentPage = 1
            commonTableVue.pageSize = 15
            if(commonSelTable_Type == 'StudyProjectMgr'){
                let list = [...res.rows]
                list.map(el=>{
                    if(!IsNull(el.cell[6])){
                        el.cell[6] = timeNumberToDate(el.cell[6],true)
                    }
                })
                commonTableVue.tableData = list
            }else{
                commonTableVue.tableData = res.rows

            }
            commonTableVue.total = res.total 
            commonTableVue.records = res.records
            commonTableVue.startNum = ((commonTableVue.currentPage-1)*commonTableVue.pageSize)+1
            commonTableVue.endNum = commonTableVue.startNum + res.rows?.length -1
            
            if(commonSelTable_Type =='type_skill_addTask'){
                commonTableVue.nameIndex = 2
            }
            // setTimeout(()=>{
            //     commonTableVue.selectRow()
            // },100)
            if(!commonTableVue.isMulti){
                commonTableVue.$refs.multipleTable.setCurrentRow({}); 

            }
            commonTableVue.multipleSelection = []
            g_commonSelTableDlg.dialog("option","title",titleDlg).dialog("open");
            
            if(commonSelTable_Type === 'type_scoreDetail'){
                $("#commonSelTableDlg").parent().css("width",getClientWidth()/1.2);
            }
            HidenLoading();
        }).catch((err)=>{
            console.error('err',err);
            HidenLoading();
            initSearchType = true
        })
        
        return false;
    }

    
    function loadTableData(callBack, url, type, postData,p) {
        if(!initSearchType) return;
        let postParam = {
            page:commonTableVue?.currentPage,
            rows:commonTableVue?.pageSize,
            ...postData,
            ...p
        }
        PostRequestPlugin({
            data:postParam,
            src:url,
            needshowloading: true,
            callback: function(res){
                if(res){
                    commonTableVue.tableData = res.rows
                    commonTableVue.total = res.total
                    commonTableVue.records = res.records
                    commonTableVue.startNum = ((commonTableVue.currentPage-1)*commonTableVue.pageSize)+1
                    commonTableVue.endNum = commonTableVue.startNum + res.rows?.length -1

                    commonTableVue.restoreSelectedRows()
                  

                } 
            }
        })
    }


</script>
