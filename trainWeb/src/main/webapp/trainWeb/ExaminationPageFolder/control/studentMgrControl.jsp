<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
    <title>Insert title here</title>
          
    <style>
        .odd-row{
            background: rgba(42, 84, 209, 0.06) !important ;
        }
        .el-table td,.el-table th{
            padding: 6px 0 !important;
        }
        table {
            border-collapse: collapse !important;
        }
        .context-menu-list,.context-menu-item{
            background: #f4f4f4 !important;
        }
        .context-menu-item:hover{
            color: #fff !important;
            background: #3399ff !important;
        }
        .el-select{
            min-width: 0 !important;
        }
        #tasks-menu {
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

        #tasks-menu ul {
            list-style-type: none;
            padding: 0;
        }

        #tasks-menu li {
            cursor: pointer;
            padding: 5px;
        }
        #tasks-menu li:hover{
            background:#70b3fa ;
            color: #fff;
        }
        .newBtn{
            border-radius: 3px;
            margin: 0 5px;
        }
        .newBtn:hover{
            box-shadow:0 2px 6px 0 rgba(0, 0, 0, 0.25);
            cursor: pointer;
        }
        .btn-search{
            background: #fff;
            color: #2a54d1;
            padding: 4px 20px;
            border: 1px solid #2a54d1;
        }
    </style>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
</head>

<body>
<form>
	<div id="studentMgrControlDom" style="display: none;">
        <div id="studentMgrSimpleTemplate" style="padding: 10px 20px 0 20px;">
            <el-button plain size="mini" type="primary" @click="showTasksMenu">{{title_add}}</el-button>
            <el-button plain size="mini" type="danger" @click="handleMultiDelete">{{auto_2447}}</el-button>
            <el-table
                class="studentSimpleTable"
                style="margin-top: 10px;"
                border 
                :data="showData"
                :selection="selection"
                :row-class-name="rowClassName"
                :row-key="row => row.id"
                @select="handleSelectionChange"
                @select-all="handleSelectionChange"
            >
                <el-table-column type="selection" width="55"></el-table-column>
                <el-table-column type="index" :label='number_4000_15' width="120">
                    <template slot-scope="scope">
                        <span>{{(pageSize*(pageIndex-1))+scope.$index+1}}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="name" :label='name_4000_16' min-width="150"></el-table-column>
                <el-table-column :label='auto_1667' min-width="150">
                    <template slot-scope="scope">
                        <span>{{scope.row.type == 0 ? auto_1763 : scope.row.type == 1 ? z_0555 : quarters_3000_38}}</span>
                    </template>
                </el-table-column>
                <el-table-column :label='oper_4000_07' >
                    <template slot-scope="scope">
                        <el-button circle icon="el-icon-delete" size="mini" type="danger" @click="handleDelete(scope.row.id)"></el-button>
                    </template>
                </el-table-column>
            </el-table>
            <el-pagination style="margin-top: 10px;display: flex;justify-content: flex-end;" 
                @size-change="handleSizeChange" 
                @current-change="handleCurrentChange"
                :current-page="pageIndex"
                :page-sizes="[10,20,30]"
                :page-size="pageSize"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total">
            </el-pagination>
            <div id="tasks-menu" style="position: fixed; display: none;">
                <ul>
                    <li @click="addStudent('employee')"><spring:message code='4000_25'/></li>
                    <li @click="addStudent('partment')"><spring:message code='4000_26'/></li>
                    <li @click="addStudent('quarts')"><spring:message code='auto_1588'/></li>
                </ul>
            </div>
        </div>
    </div>	

</form>


<script type="text/javascript">

var  studentMgrDlg = null
var  studentMgrVue = null
var  studentMgrDlgParam = null
var  studentMgrDlgCallBack = false
var  studentMgrDlgInner = false
var langStr = getLangCode();
if (langStr === "EN") {
    ELEMENT.locale(ELEMENT.lang.en);
}

function openStudentMgrSimpleDlgInner (param,callBack) {
    console.log('param',param);
    studentMgrDlgCallBack = callBack

    if( !studentMgrDlgInner){

        studentMgrDlgInner = true
    
        studentMgrVue = new Vue({
            el:"#studentMgrSimpleTemplate",
            data() {
                return {
                    showData:[],
                    tableData:[],
                    total:0,
                    selection:[],
                    pageIndex:1,
                    pageSize:10,
                    title_add: getLanguage('0000_title_add'),
                    auto_2447: getLanguage('auto_2447'),
                    number_4000_15: getLanguage('4000_15'),
                    name_4000_16: getLanguage('4000_16'),
                    auto_1667: getLanguage('auto_1667'),
                    oper_4000_07: getLanguage('4000_07'),
                    auto_1763: getLanguage('auto_1763'),
                    z_0555: getLanguage('z_0555'),
                    quarters_3000_38: getLanguage('3000_38'),
                }
            },
            watch: {
                tableData(newVal,oldVal){
                    console.log('newVal',newVal);
                    this.showData = newVal.slice((this.pageIndex-1)*this.pageSize,this.pageIndex*this.pageSize)
                    this.total = newVal.length
                },
            },
            methods: {
                addStudent(type){
                    let _this = this
                    if(type =='employee'){
                        OpenselecteEmployee(function(res){
                            if(res.length == 0){
                                return;
                            }
                            res.map(el=>{
                                let index = _this.tableData.findIndex(i=> i.id ==el.id)
                                if(index < 0){
                                    _this.tableData.push({...el,type:0})
                                }
                            })
                            console.log('employee',res);
                        });	
                    }else if(type =='partment'){
                        OpenSelecteMulDep(function(res) {
                            if(res.length == 0){
                                return;
                            }
                            res.map(el=>{
                                let index = _this.tableData.findIndex(i=> i.id ==el.id)
                                if(index < 0){
                                    _this.tableData.push({
                                        id:el.id,
                                        name:el.value,
                                        type:1
                                    })
                                }
                                
                            })
                            console.log('partment',res);
                            
                        });
                    }else{
                        OpenselecteQuarters(function(res) {
                            if(res.length == 0){
                                return;
                            }
                            res.map(el=>{
                                let index = _this.tableData.findIndex(i=> i.id ==el.id)
                                if(index < 0){
                                    _this.tableData.push({...el,type:2})
                                }
                            })							
                            console.log('quarts',res);
                            
                        }, {"isMult":"1" });	
                    }
                },
                showTasksMenu(event){
                    const tasksMenu = document.getElementById('tasks-menu');
                    tasksMenu.style.top = event.clientY+'px';
                    tasksMenu.style.display = 'block';
                    tasksMenu.style.left = event.clientX+'px';
                    // 阻止事件传播到全局点击处理程序
                    event.stopPropagation();
                },
                reloadTable(){
                    let len = this.tableData.length
                    let size = this.pageSize
                    let page = len == 0 ? 1 : Math.ceil(len/size)
                    if(page >= this.pageIndex){
                        this.handleCurrentChange(this.pageIndex)
                    }else{
                        this.pageIndex = page
                        this.handleCurrentChange(page)
                    }
                },
                handleDelete(rowid){
                    let tempList = JSON.parse(JSON.stringify(this.tableData)) 
                    this.tableData = tempList.filter(el=>{return el.id !== rowid})
                    this.reloadTable()
                },
                rowClassName({ rowIndex }) {
					return rowIndex % 2 === 0 ? 'even-row' : 'odd-row';
				},
                handleSelectionChange(selection){
                    this.selection = selection                   
                },
                handleMultiDelete(){
                    let targetIds = this.selection.map(el=>{return el.id})
                    this.tableData = this.tableData.filter(item => !targetIds.includes(item.id));
                    this.reloadTable()
                },
                handleSizeChange(val){
                    this.pageSize = val
                    this.showData = this.tableData.slice((this.pageIndex-1)*this.pageSize,this.pageIndex*this.pageSize)
                },
                handleCurrentChange(val){
                    this.pageIndex = val
                    this.showData = this.tableData.slice((this.pageIndex-1)*this.pageSize,this.pageIndex*this.pageSize)
                }
            },
        })

       
        
        studentMgrDlg = $("#studentMgrControlDom").dialog({
            autoOpen : false,
            width : getContentWidth()*0.6,
            height:getClientHeight()*0.7,
            modal : true,
            appendTo: "form",
            title: getLanguage('auto_2327'),
            draggable : true,
            resizeable : false,
            buttons : [{
                    text : getLanguage('0000_ok'),
                    "class" : "newBtn btn-search",
                    click : function() {
                        let employee_ids = studentMgrVue.tableData.filter(el=>{return el.type==0}).map(vl=>{return vl.id})
                        let quarters_ids = studentMgrVue.tableData.filter(el=>{return el.type==2}).map(vl=>{return vl.id})
                        let department_ids = studentMgrVue.tableData.filter(el=>{return el.type==1}).map(vl=>{return vl.id})
                        studentMgrDlgCallBack({employee_ids,quarters_ids,department_ids})
                        studentMgrDlg.dialog("close");
                        sessionStorage.setItem('newexamSimple',0)
                    }
                }
            ],
            close : function() {
                sessionStorage.setItem('newexamSimple',0)
                 studentMgrDlg.dialog("close");
            },
        });
   
    }
    if(sessionStorage.getItem('newexamSimple') == 1){
        studentMgrVue.showData = []
        studentMgrVue.tableData = []
        studentMgrVue.total = 0
        studentMgrVue.selection = []
        studentMgrVue.pageIndex = 1
        studentMgrVue.pageSize = 10
    }
   
     studentMgrDlg.dialog("open");

	return false;
}

document.addEventListener('click', function(event) {

    const taskMenu = document.getElementById('tasks-menu');

    if (event.target !== taskMenu && !taskMenu.contains(event.target)) {
        // 点击了页面空白处或其他地方，关闭弹出菜单
        taskMenu.style.display = 'none';
    }
});



</script>
</body>
</html>