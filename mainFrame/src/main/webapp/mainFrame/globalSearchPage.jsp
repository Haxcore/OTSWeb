<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
    #globalSearchPageDom{
        padding: 10px 20px;
    }
    .input_container{
        display: flex;
        align-items: center;
        max-width: 500px;
    }
    .searchBtn{
        background: #2db7f5;
        color: #fff;
        width: 60px;
        text-align: center;
        line-height: 36px;
        cursor: pointer;
    }
    .tips{
        font-size: 12px;
        text-overflow: ellipsis;
        white-space: nowrap;
        overflow: hidden;
        color: #999;
        padding: 7px 0 12px 0;
        border-bottom:1px solid #e2e2e2;
    }
    .tabs{
        height: 35px;
        display: flex;
        font-size: 15px;
    }
    .tabs .active{
        color: #00a9ff;
        text-decoration: underline;
    }
    .tab_panel{
        margin-right: 20px;
        cursor: pointer;
    }
    .input_container .el-input__inner{
        border: 1px solid #2db7f5 !important;
        height: 36px !important;
    }
    .result_item{
        padding: 9px 0;
    }
    .result_header{
        color: #00a9ff;
        line-height: 30px;
        height: 30px;
        font-size: 15px;
        cursor: pointer;
    }
    .result_create{
        padding-right: 20px;
        color: #999;
        font-size: 12px;
    }
    .el-select{
        min-width: 90px !important;
    }
    .main_list_container{
        height: calc(100vh - 150px);
        overflow: auto;
    }
    .main_list_container::-webkit-scrollbar{ /*滚动条优化*/
        width:8px;
        height:8px;
    }
    .main_list_container::-webkit-scrollbar-thumb{
        background: #dad8d8;
        border-radius:10px;
    }
    .main_list_container::-webkit-scrollbar-thumb:hover{
        background: rgba(180, 179, 179, 0.835);
    }
    [v-cloak] {
        display: none;
    }
</style>
<body>
	<form enctype="multipart/form-data">
	    <%@ include file="../commonResource/jsp/head.jsp"%>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
        <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

        <div id="globalSearchPageDom">
            <div>
                <ul class="tabs">
                    <li class="tab_panel" :class="{ 'active': activeTab === '*' }" @click="setActiveTab('*')" id="*" ><spring:message code="4000_08" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'course' }" @click="setActiveTab('course')" id="course"><spring:message code="4000_30" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'examination' }" @click="setActiveTab('examination')" id="examination"><spring:message code="c_0007" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'trainclass' }" @click="setActiveTab('trainclass')" id="trainclass"><spring:message code="3000_78" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'questionnaire' }" @click="setActiveTab('questionnaire')" id="questionnaire"><spring:message code="Questionnairetask" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'file' }" @click="setActiveTab('file')" id="file"><spring:message code="auto_1976" /></li>
                    <li class="tab_panel" :class="{ 'active': activeTab === 'employee' }" @click="setActiveTab('employee')" id="employee"><spring:message code="auto_1763" /></li>
                </ul>
               
                <div class="input_container">
                    <el-input v-model="keyword" @keyup.enter.native="elasticSearch"></el-input>
                    <span class="searchBtn" @click="elasticSearch"><spring:message code="auto_961" /></span>
                </div>
                <div class="tips">
                    <spring:message code="auto_961" /><span style="color: red;">{{keyword}}</span><spring:message code="z_0968" />{{total}}<spring:message code="z_0969" />{{start}}-{{end}}<spring:message code="auto_1242" />
                </div>
                <div class="main_list_container">
                    <div class="resultList">
                        <div class="result_item" v-for="(item,index) in list" :key="index" v-cloak>
                            <div class="result_header" @click="goDetail(item)">
                                <span style="color: #333;padding-right: 6px;">[{{getResultType(item.index)}}]</span>
                                <span v-if="item.index !== 'employee_index' "  v-html="item[getTitle(item.index)]"></span>
                                <span v-else>
                                    <span v-html="item[getTitle(item.index)]"></span>
                                    <span style="color: #444;padding-left: 8px;">({{ item.sex}})</span>
    
                                </span>
                            </div>
                            <div class="result_subtitle" v-if="item.index == 'course_index' ||item.index == 'examination_index' ||item.index == 'trainclass_index' ||item.index == 'questionnaire_index'||item.index == 'file_index' ">
                                <span class="result_create"><spring:message code="4000_04" />：{{item.createBy}}</span>
                                <span class="result_create"><spring:message code="4000_05" />：{{getTimeFun(item.createTime)}}</span>
                                <span class="result_create" v-if="item.index !== 'file_index'"><spring:message code="4000_02" />：{{item.type}}</span>
                                <span class="result_create" v-else><spring:message code="auto_1667" />：{{item.type.slice(1)}}</span>
                            </div>
                            <div class="result_subtitle" v-else>
                                <span class="result_create"><spring:message code="z_0555" />：{{item.department}}</span>
                                <span class="result_create"><spring:message code="auto_1694" />：{{item.quarters}}</span>
                                <span class="result_create"><spring:message code="auto_1566" />：{{item.email}}</span>
                                <span class="result_create"><spring:message code="auto_1565" />：{{item.phone}}</span>
                            </div>
    
                        </div>
                    </div>
                    <el-pagination
                        style="margin-top: 15px;"
                        @size-change="handleSizeChange"
                        @current-change="handleCurrentChange"
                        :current-page="pageIndex"
                        :page-sizes="[10, 20, 30, 40]"
                        :page-size="rows"
                        layout="total, sizes, prev, pager, next, jumper"
                        :total="total">
                    </el-pagination>
                </div>
                
            </div>
        </div>

		
    </form>
    

<script type="text/javascript">
    var globalSearchPageVue = null

    $(function() {
         // 监听消息事件
        window.addEventListener('message', event => {
            console.error('event',event);
            if(event.data == 'search_globalSearchPageVue'){
                globalSearchPageVue.keyword = window.top.$('#GlobalSearchInputTextId').val()
                globalSearchPageVue.activeTab = window.top.$('#GlobalSearchSelect').val()
                globalSearchPageVue.elasticSearch('message')
            }
        });

        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        
        globalSearchPageVue = new Vue({
            el: "#globalSearchPageDom",
            data() {
                return {
                    keyword:'',
                    list:[],
                    total:0,
                    start:0,
                    end:0,
                    pageIndex:1,
                    rows:10,
                    activeTab:'*',
                }
            },
            mounted() {
                let obj = JSON.parse(sessionStorage.getItem('globalSearchObj')) 
                let historyUrl = JSON.parse(sessionStorage.getItem('historyUrl'))
                let lastPage = historyUrl[historyUrl.length-2].url
                let split = lastPage.split('/')
                let url = split[split.length-1]
                let num = url.indexOf('.jsp')
                let pageName = url.slice(0,num)

                let tabs=['course','exminationManagementPage','TrainClass','questionnaire','userInfo','personalCenter']
                if(obj?.activeTab && obj?.keyword && tabs.indexOf(pageName) >=0 && lastPage.indexOf('fromGlobal') >=0 ){
                    this.activeTab = obj.activeTab
                    this.keyword = obj.keyword
                }else{
                    if(window.top.$('#GlobalSearchInputTextId').val()){
                        this.keyword = window.top.$('#GlobalSearchInputTextId').val()
                    }
                    if(window.top.$('#GlobalSearchSelect').val()){
                        this.activeTab = window.top.$('#GlobalSearchSelect').val()
                    }
                }

                this.elasticSearch()
            },
            methods: {
                getResultType(key){
                    switch (key) {
                        case 'course_index':
                            return ''+getLanguage('4000_30')
                            break;
                        case 'examination_index':
                            return ''+getLanguage('c_0007')
                            break;
                        case 'trainclass_index':
                            return ''+getLanguage('3000_78')
                            break;
                        case 'questionnaire_index':
                            return ''+getLanguage('Questionnairetask')
                            break;
                        case 'employee_index':
                            return ''+getLanguage('auto_1763')
                            break;
                        case 'file_index':
                            return ''+getLanguage('auto_1976')
                            break;
                        default:
                            break;
                    }
                },
                getTimeFun(time){
                    return timeNumberToDate(time,true)
                },
                getTitle(key){
                    if(key == 'course_index' ||key == 'examination_index' ||key == 'trainclass_index' ||key == 'questionnaire_index' ){
                        return 'name'
                    }else if(key  == 'file_index'){
                        return 'title'
                    }else if(key =='employee_index'){
                        return 'username'
                    }
                },
                setActiveTab(tab) {
                    this.activeTab = tab;
                    this.pageIndex = 1
                    this.elasticSearch()
                },
                elasticSearch(type){
                    console.log('type',type);
                    let param = {
                        keyword : this.keyword || window.top.$('#GlobalSearchInputTextId').val(),
                        type : this.activeTab || window.top.$('#GlobalSearchSelect').val(),
                        page:this.pageIndex,
                        rows:this.rows,
                    }
                    let obj = {
                        activeTab:this.activeTab,
                        keyword:this.keyword
                    }
                    sessionStorage.setItem('globalSearchObj',JSON.stringify(obj))
                    let _this = this

                    PostRequest("/mainFrame/trainWeb/elasticsearch",function(res){
                        if(res.total >=0){
                            _this.list = res.data
                            _this.total = res.total
                            _this.start = ((_this.pageIndex-1) * _this.rows)+1
                            _this.end = res.data.length < _this.rows ? (((_this.pageIndex-1) * _this.rows) + Number(res.data.length) ) : (_this.pageIndex * Number(_this.rows))
                        }
                    },param);
                   
                },
                goDetail(item){
                    switch (item.index) {
                        case 'course_index':
                            this.hrefCourseMgr(item,'2001_OTSmgr_37')
                            break;
                        case 'examination_index':
                            this.hrefCourseMgr(item,'2001_OTSmgr_32')
                            break;
                        case 'trainclass_index':
                            this.hrefCourseMgr(item,'2001_OTSmgr_42')
                            break;
                        case 'questionnaire_index':
                            this.hrefQuestionaireMgr(item,)
                            break;
                        case 'employee_index':
                            if(item.id !== sGet('UserId')){
                                parent.AddItem("mainFrame/userControl/userInfo.jsp?fromGlobal=true&id=" + item.id,''+getLanguage('1000_Peolplemgr'),false);
                            }else{
                                parent.AddItem("mainFrame/personalCenter.jsp?fromGlobal=true",''+getLanguage('z_0506'),false);
                            }
                            break;
                        case 'file_index':
                            this.intoResourcePath(item)
                            break;
                        default:
                            break;
                    }

                },
                hrefQuestionaireMgr(rowData){
                    if (!hasRight("2001_OTSmgr_71") ) {
                        OpenMsgDlg("<spring:message code='0000_permission'/>");
                        return;
                    }
                    PostRequest( "/mainFrame/trainWeb/queryQuestionnaire_basicinfo", function (data) {

                        let publicState = data.state == ""+getLanguage("4000_09") ? "1" : "0"
                        sessionStorage.setItem("questionnairePubState", publicState);
                        let name =rowData.name.replace(/<[^>]*>/g, "")

                        parent.AddItem("trainWeb/questionnaire.jsp?fromGlobal=true&id="+ rowData.id + "&public=" + publicState, name ,false);

                    },{id:rowData.id})
                    
                },
                hrefCourseMgr(row,code){
                    let id =row.id;
                    let name =row.name.replace(/<[^>]*>/g, "")
                    let typeIndex = row.index
                    if ( !hasRight(code)  ) {
                        //是否被设为管理员
                        let param = {
                            id,
                            type:typeIndex == 'course_index' ? 'forCourse' : typeIndex == 'trainclass_index' ? 'forClass' : 'forExam'
                        }
                        PostRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                                
                            if(data["right"] != "true"){
                                    OpenMsgDlg("<spring:message code='0000_permission'/>");
                                    return false;
                            }else{
                                if(typeIndex == 'course_index'){
                                    parent.AddItem("trainWeb/course/course.jsp?fromGlobal=true&id=" + id , name,false);

                                }else if(typeIndex == 'trainclass_index'){
                                    parent.AddItem("trainWeb/TrainClass/TrainClass.jsp?fromGlobal=true&id=" + id, name ,false );

                                }else if(typeIndex == 'examination_index'){
                                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById", function(data) {
                                        let publishState = data?.state
                                        sessionStorage.setItem("examinationId", id);
                                        AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?fromGlobal=true&id="+id+"&type="+"forexam"+"&pState="+publishState, name,false);

                                    },{id})

                                }
                                return false;
                            }
                        },{"id":id,"type":"forCourse"});
                    }else{
                        if(typeIndex == 'course_index'){
                            parent.AddItem("trainWeb/course/course.jsp?fromGlobal=true&id=" + id , name,false);
                        }else if(typeIndex == 'trainclass_index'){
                            parent.AddItem("trainWeb/TrainClass/TrainClass.jsp?fromGlobal=true&id=" + id, name ,false );
                        }else if(typeIndex == 'examination_index'){
                            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById", function(data) {
                                let publishState = data?.state
                                sessionStorage.setItem("examinationId", id);
                                AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?fromGlobal=true&id="+id+"&type="+"forexam"+"&pState="+publishState, name,false);

                            },{id})

                        }
                        return false;
                    }
                },
                intoResourcePath(item){
                    let filePath = '/mainFrame/Resource' + item.previewPath
                    if(item.resourceType == 5){// 视频
                        
                        PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
							if (data.completed) {
								window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=" + item.resourceType + "&file=" + filePath, "_blank");
							} else {
								OpenMsgDlg("" + getLanguage("x_0011") + "");
							}
						}, {"id": item.id});
                    }else{
						window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=" + item.resourceType + "&file=" + filePath, "_blank");
                    }
                },
                handleSizeChange(size) {
                    this.rows = size;
                    this.elasticSearch(this.activeTab,this.keyword)
                },
                handleCurrentChange(page) {
                    this.pageIndex = page;
                    this.elasticSearch(this.activeTab,this.keyword)
                }
                
            },
        })

    })
    
</script>
</body>
</html>
