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
.colnav{
    width: 20%;
    padding: 0 20px;
}
.groupTitle{
    padding-bottom: 13px;
    padding-left: 32px;
    text-align: center;
    border-bottom: 1px solid #eeeeee;
}
.rownav{
    display: flex;
    align-items: center;
    line-height: 50px;
}
.labelfiled{
    min-width: 175px;
    text-align: right;
}
.tab-content{
    height: 90vh;
}
</style>
<body>
	<form enctype="multipart/form-data">
	    <%@ include file="../commonResource/jsp/head.jsp"%>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>


        <div id="homepageConfigDom">
            <div>
                <ul class="nav nav-tabs">
                    <li class="active" id="userPort"><a 
                        href="#panel-1" data-toggle="tab"><spring:message code="y_0069"/></a></li>
                    <!-- <li id="adminPort"><a 
                        href="#panel-2" data-toggle="tab"><spring:message code="y_0070"/></a></li> -->
                   
                </ul>
                <div class="tab-content" id="tab-content">
                    <div class="active tab-pane" id="panel1" >
                        <div style="display: flex;">
                            <div class="colnav" v-for="group in userlist" :key="group.key" >
                                <h3 class="groupTitle">{{group.group}}</h3>
                                <div class="rownav" v-for="item in group.children" :key="item.key">
                                    <div class="labelfiled">{{item.label}}：</div>
                                    <el-switch v-model="userForm[item.key]">
                                </div>
                            </div>
                        </div>
                        <div style="display: flex;justify-content: center;width: 100%;">
                            <el-button type="primary" @click="hanldeSaveStudent">
                                <spring:message code="auto_1217"/>
                            </el-button>
                        </div>
                    </div>
                    <!-- <div class="tab-pane" id="panel2">
                        <div style="display: flex;">
                            <div class="colnav" style="width: 25%;" v-for="group in adminlist" :key="group.key" >
                                <h3 class="groupTitle">{{group.group}}</h3>
                                <div class="rownav" v-for="item in group.children" :key="item.key">
                                    <div class="labelfiled">{{item.label}}：</div>
                                    <el-switch v-model="userForm[item.key]">
                                </div>
                            </div>
                        </div>
                
                    </div> -->
                
                </div>
            </div>
        </div>

		
    </form>
    

<script type="text/javascript">
    var homepageVue = null

    $(function() {
            
        homepageVue = new Vue({
            el: "#homepageConfigDom",
            data() {
                return {
                    userForm:{},
                    userlist:[
                        {
                            group:getLanguage('y_0071'),
                            key:'learningStatisticsGroup',
                            children:[
                                {label:getLanguage('3000_78'),key:'trainClass'},
                                {label:getLanguage('c_0007'),key:'examnaition'},
                                {label:getLanguage('z_0572'),key:'studygroup'},
                                {label:getLanguage('4000_30'),key:'course'},
                                {label:getLanguage('Questionnairetask') ,key:'questionaire'},
                                {label:getLanguage('y_0072'),key:'skill'},
                                {label:getLanguage('y_0073'),key:'medal'},
                                {label:getLanguage('y_0074'),key:'certificate'},
                            ]
                        },
                        {
                            group:getLanguage('y_0075'),
                            key:'quickEntranceGroup',
                            children:[
                                {label:getLanguage('auto_1990'),key:'myexam'},
                                {label:getLanguage('y_0096'),key:'mycourse'},
                                {label:getLanguage('y_0097'),key:'myclass'},
                                {label:getLanguage('y_0208'),key:'myquestionaire'},
                                {label:getLanguage('z_0406'),key:'publicCourse'},
                                {label:getLanguage('y_0076'),key:'publicExam'},
                                {label:getLanguage('z_0572'),key:'studyGroupEnter'},
                                {label:getLanguage('z_0625'),key:'skillEnter'},
                                {label:getLanguage('x_0149'),key:'mycompetition'},
                                {label:getLanguage('l_0013'),key:'mypractice'},
                                // {label:getLanguage('x_0009'),key:'myotstrain'},
                                // {label:getLanguage('mistakeFeedback'),key:'mistakeFeedback'},
                                // {label:getLanguage('3000_207'),key:'historyinfo'},
                                {label:getLanguage('2000_1'),key:'cloudtrain'},
                            ]
                        },
                        {
                            group:getLanguage('auto_1164'),
                            key:'studyTodoGroup',
                            children:[
                                {label:getLanguage('y_0077'),key:'courseUpcoming'},
                                {label:getLanguage('y_0078'),key:'examinationUpcoming'},
                                {label:getLanguage('y_0079'),key:'trainClassUpcoming'},
                                {label:getLanguage('y_0098'),key:'questionnaireUpcoming'},
                                {label:getLanguage('y_0080'),key:'studyGroupUpcoming'},
                                {label:getLanguage('y_0081'),key:'techTalentPlanUpcoming'}
                            ]
                        },
                        // {
                        //     group:getLanguage('y_0082'),
                        //     key:'courseStudyGroup',
                        //     children:[
                        //         {label:getLanguage('y_0082'),key:'courseStudy'},
                        //     ]
                        // },
                        // {
                        //     group:getLanguage('y_0083'),
                        //     key:'examStudyGroup',
                        //     children:[
                        //         {label:getLanguage('y_0083'),key:'examStudy'},
                        //     ]
                        // },
                    ],
                    adminForm:{},
                    adminlist:[
                        {
                            group:getLanguage('y_0075'),
                            key:'quickEntranceGroup',
                            children:[
                                {label:getLanguage('y_0084'),key:'addAccount'},
                                {label:getLanguage('y_0085'),key:'addQuestion'},
                                {label:getLanguage('3000_84'),key:'addExam'},
                                {label:getLanguage('3000_89'),key:'addCourse'}
                            ]
                        },
                        {
                            group:getLanguage('auto_1159'),
                            key:'workTodoGroup',
                            children:[
                                {label:getLanguage('y_0086'),key:'dayTodo'},
                                {label:getLanguage('y_0087'),key:'7daysTodo'},
                                {label:getLanguage('y_0088'),key:'30daysTodo'},
                                {label:getLanguage('y_0089'),key:'allTodo'}
                            ]
                        },
                        {
                            group:getLanguage('y_0090'),
                            key:'usage',
                            children:[
                                {label:getLanguage('auto_2129'),key:'learners'},
                                {label:getLanguage('auto_2492'),key:'examNums'},
                                {label:getLanguage('z_0405'),key:'classHours'},
                                {label:getLanguage('y_0091'),key:'hostNums'},
                            ]
                        },
                        {
                            group:getLanguage('y_0092'),
                            key:'statisticalDashboard',
                            children:[
                                {label:getLanguage('y_0093'),key:'examParticipation'},
                                {label:getLanguage('y_0094'),key:'courseParticipation'},
                                {label:getLanguage('y_0095'),key:'accountInformation'},
                            ]
                        },
                    ]
                }
            },
            mounted() {
                this.getStudentConfig()
            },
            methods: {
                getCode(code){
                    return sessionStorage.getItem(code)
                },
                getStudentConfig(){
                    let _this = this
                    PostRequest('/mainFrame/CommonResource/selSystemPageSetting',function (data) {

                        if (data["result"] == "success") {
                            _this.userForm = JSON.parse(data.param)
                        } else {
                            
                        }
                    }, {type:'student'});
                },
                hanldeSaveStudent(){
                    let _this = this
                    console.log('this.userForm',this.userForm);
                    
                    let newList = [...this.userlist]
                   
                    const areAllValuesFalse = newList.map(el=>{
                        let flag = false
                        let newobj = {}
                        el.children.map(child=>{
                            newobj[child.key] = this.userForm[child.key] || false
                        })
                        flag = Object.values(newobj).every(value => value === false);
                        if(flag){
                            return el.group
                        }else{
                            return ''
                        }
                    })
                    const resuleFlag = areAllValuesFalse.filter(el=>{return el !== ''})
                    if(resuleFlag.length){
                        let txt = resuleFlag.join()+'：'+getLanguage('y_0209')
                        this.$message.warning(txt)
                        return
                    }
                  
                    let param = {
                        type:'student',
                        data:JSON.stringify(this.userForm)
                    }
                    PostRequest('/mainFrame/CommonResource/updateSystemPageSetting',function (data) {

                        if(data.result == "success") {
                            _this.$message.success(''+getLanguage('auto_1761'))
                            _this.getStudentConfig()
                        }else if(data.result !== "success" && data.param){
                            _this.$message.success(data.param)
                        }

                    }, param);
                }
                
            },
        })
    
        $('#userPort').click(function () {
            $('#panel1').addClass('active');
            $('#panel2').removeClass('active');

            $('#userPort').removeClass('active');
            $('#adminPort').addClass('active');
            
        })

        $('#adminPort').click(function () {
            $('#panel2').addClass('active');
            $('#panel1').removeClass('active');

            $('#adminPort').removeClass('active');
            $('#userPort').addClass('active');
        })


    })
    
</script>
</body>
</html>
