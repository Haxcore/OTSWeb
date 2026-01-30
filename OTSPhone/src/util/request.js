import { Modal } from 'antd-mobile';
import Axios from 'axios';
import Qs from "qs";
import cookie from 'react-cookies';
import axiosLoading, { hideLoading } from './Axios.js';
import {QUERY_TIMEOUT} from "./config.js"
import { ToastFunc } from './index.js';
 const axios = Axios.create({
    baseURL: "/mainFrame",
    widthCredentials: true,
    timeout: QUERY_TIMEOUT,
    dataType: "JSON",
    
    headers: {
        'Content-Type': "application/x-www-form-urlencoded; charset=UTF-8",
        'X-Requested-With': 'XMLHttpRequest',
    }
})

axios.interceptors.request.use(
    config => { 

        if (!cookie.load("token")) {//token为空
            ///todo token为空时的处理
            cookie.save("token", getCurrentToken(), { path: '/' });//设置所有位置都可以访问的cookie
        }
        
        if (config.method === "post") {
            
            if(!config.data){
                config.data={};
            }
            config.data.token= getCurrentToken();


            config.data = Qs.stringify(config.data);
        }
        
        return config;
    },
    error => {
        return Promise.reject(error);
    }
)

axios.interceptors.response.use(
    response => { 
        return response;
    },
    error => {
        if(error === undefined || error.code === "ECONNABORTED"){
            ToastFunc({content:"服务请求超时"});
            return {data:{code:"timeout"}};
        }

        if(error?.message.indexOf('Network') >= 0 ){
            const retryCount = error.config.retryCount || 0;
            // Check if maximum retry limit has been reached
            if (retryCount < maxRetries) {
                // Increment the retry counter
                error.config.retryCount = retryCount + 1;
                let params = error.config.data;
                const urlParams = new URLSearchParams(params);
                const jsonObj = {};

                for (let pair of urlParams.entries()) {
                    const [key, value] = pair;
                    jsonObj[key] = value;
                }
                error.config.data=jsonObj;

                return new Promise(resolve => setTimeout(() => resolve(axios(error.config)), 2*1000));
            }

        }


        return Promise.reject(error);
    }
)

// 上传文件 特殊的请求
let newAxios = Axios.create({
    baseURL: "/mainFrame",
    headers: {
         "Content-Type": "multipart/form-data;charset=utf-8",
         'X-Requested-With': 'XMLHttpRequest',
         }
});
newAxios.defaults.transformRequest = [function (data, config) {
    switch (config['Content-Type'].toLowerCase()) {
        case "multipart/form-data;charset=utf-8": {
            return data;
        }
        default: 
        break;
    }
}];

newAxios.interceptors.request.use(
    config => {

        if (!cookie.load("token")) {//token为空
            ///todo token为空时的处理
            cookie.save("token", getCurrentToken(), { path: '/' });//设置所有位置都可以访问的cookie

        }

        config.data.append("token", getCurrentToken());
        return config;
    },
    error => {
        return Promise.reject(error);
    }
)

newAxios.interceptors.response.use(
    response => { 
        return response;
    },
    error => {
        if(error === undefined || error.code === "ECONNABORTED"){
            ToastFunc({content:"服务请求超时"});

            return {data:{code:"timeout"}};
        }

        return Promise.reject(error);
    }
)

const jsonAxios = Axios.create({
    baseURL: "/mainFrame",
    widthCredentials: true,
    timeout: QUERY_TIMEOUT,
    dataType: "JSON",
    headers: {
        'Content-Type': "application/json; charset=UTF-8",
        'X-Requested-With': 'XMLHttpRequest',
    }
})

jsonAxios.interceptors.request.use(
    config => { 

        if (!cookie.load("token")) {//token为空
            ///todo token为空时的处理
            cookie.save("token", getCurrentToken(), { path: '/' });//设置所有位置都可以访问的cookie

        }
        
        if (config.url !== "/msc/fusionsite-are-basic/v1/app/login/account") {//非登陆接口则，添加token
            if (!config.data) {
                config.data = {};
            }
            config.data.token = getCurrentToken();
            config.data = Qs.stringify(config.data);
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
)

jsonAxios.interceptors.response.use(
    response => { 
        return response;
    },
    error => {
        if(error === undefined || error.code === "ECONNABORTED"){
            ToastFunc({content:"服务请求超时"});

            return {data:{code:"timeout"}};
        }

        return Promise.reject(error);
    }
)



function login (data) {
     return jsonAxios.post("/msc/fusionsite-are-basic/v1/app/login/account",JSON.stringify(data));
}

// 扫码登录
function qrScanLogin(p) {
    return axios.post("getTokenFromApp", p);
}

// 查询课程待办
function queryCourseWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "type" : "forStudy",
        "firstRequest" : false,
        "array[]" : []
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/Course/queryMyCourse", params);
}

// 查询考试待办
function queryExamWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        // "type" : "forStudy",
        "firstRequest" : false,
        "array[]" : []
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/ExaminationPageFolder/queryMyExamination", params);
}

// 查询问卷待办
function queryQuestionnaireData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "type" : "forStudy",
        "firstRequest" : false,
        "array[]" : []
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/queryMyQuestionnaire", params);
}

// 查询班级待办
function queryClassWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "type" : "forStudy",
        "firstRequest" : false,
        "array[]" : []
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/trainClass/queryMyTrainClass", params);
}
function queryWorkWaitingData(p={}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "type" : "forStudy"
    }
    params = {...params, ...p};
   return axios.post("trainWeb/ExaminationPageFolder/queryMyExamination", params);
}

//课程中心和班级中心查询后台数据时公用的请求参数
const centerQuerycolumn= "['id','name','type','wf','creater','creatertime','remark','goal','filePath','fileUrl','start','end','hasin']";

//查询学习中心的课程
function queryApplyCourseWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "selecttype" : "forcenter",
        "querycolumn": centerQuerycolumn,
        "idcolumn": "id",
        "sidx": "creatertime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/selectCourse", params);
}

//查询学习中心的班级
function queryApplyTrainClassWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "selecttype" : "forcenter",
        "querycolumn": centerQuerycolumn,
        "idcolumn": "id",
        "sidx": "creatertime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/queryTrainClass", params);
}

//查询学习中心的考试
function queryApplyExamWaitingData(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "selecttype" : "forcenter",
        "querycolumn": centerQuerycolumn,
        "idcolumn": "id",
        "sidx": "creatertime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/ExaminationPageFolder/selectExamination", params);
}

function getHomeWaitingNums(type, dispatch, params = {}) {
    let funcName = "";
    switch (type) {
        case "course":
            funcName = queryCourseWaitingData;
            break;
        case "exam":
            funcName = queryExamWaitingData;
            break;
        case "questionnaire":
            funcName = queryQuestionnaireData;
            break;
        case "class":
            funcName = queryClassWaitingData;
            break;
        case "questionBase":
            funcName = queryCollectRepository;
            break;
        case "myTrain":
            funcName = queryMyTrain;
            break; 
        case "project":
            funcName = queryMySGroup;
            break; 
        case "skillTrain":
            funcName = queryMyTalentTrainList;
            break;
        case "competition":
            funcName = queryMyCompetition;
            break;  
                     
        default:
            break;
    }

    // dispatch({
    //     type,
    //     data: {
    //         "status": "loading",
    //     }
    // })
    if (params.page === 1) {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })

    } else if (params.page) {//制定了页面的分页查询
        type = `load${type}`;
    } else {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })
    }
    return funcName(params).then((res) => {

        if (res.status === 200 && res.data) {
            // ! 如果新接口数据有变化， 可直接在修改取值的方式即可
            let count = 0
            let _data = []
            if(type == 'course' || type =='exam' ||type =='class'){
                count = res.data.forStudy.data ? res.data.forStudy.data.length : 0;
                _data = res.data.forStudy.data
            }else{
                count = res.data.data ? res.data.data.length : 0;
                _data = res.data.data
            }
            dispatch({
                type,
                data: {
                    "status": "success",
                    "nums": count,
                    "data": _data
                }
            })
        } else {
            dispatch({
                type,
                data: {
                    "status": "error",
                    "nums": 0,
                    "data": []
                }
            })
        }
        return res;
    }).catch((err) => {
        dispatch({
            type,
            data: {
                "status": "error",
                "nums": 0,
                "data": []
            }
        })
    })
}
function getTrainBasicDetail(type, dispatch, params = {}) {
    let funcName = "";
    switch (type) {
        case "course":
            funcName = queryCourseDetail;
            break;
        case "exam":
            funcName = queryExamDetail;
            break;
        case "questionnaire":
            funcName = getQuestionnaireDetail;
            break;
        case "class":
            funcName = queryClassDetail;
            break;
        default:
            break;
    }
    return funcName(params).then((res) => {
        if (res.status === 200 && res.data) {
            // ! 如果新接口数据有变化， 可直接在修改取值的方式即可
            dispatch({
                type,
                data: {
                    "status": "success",
                    "data": res.data
                }
            })
        } else {
            dispatch({
                type,
                data: {
                    "status": "error",
                    "data": []
                }
            })
        }
        return res;
    }).catch((err) => {
        dispatch({
            type,
            data: {
                "status": "error",
                "data": []
            }
        })
    })
}
const queryCourseDetail=(data)=>{
    return axios.post("trainWeb/Course/queryCourseInfo", data);
}
const queryExamDetail=(data)=>{
    return axios.post("trainWeb/ExaminationPageFolder/queryExaminationDetail", data);
}

/*
查询考试是否有考前练习
*/
const getExaminationhasPreExercise=(data)=>{
    return axios.post("trainWeb/ExaminationPageFolder/getExaminationhasPreExercise", data);
}

/*
查询考试考前练习
*/
const getExaminationPaperPreExercise=(data)=>{
    return axios.post("trainWeb/ExaminationPageFolder/getExaminationPaperPreExercise", data);
}

const queryClassDetail=(data)=>{
    return axios.post("trainWeb/trainClass/queryTrainClassDetail", data);
}
/** 查询问卷详情 
 *  @method getQuestionnaireDetail
 *  @param {Object} data 请求的参数，有两个key。 memid和id  
*/
function getQuestionnaireDetail(data) {
    return axios.post("trainWeb/getQuestionnaireExam", data);
}

// 查询学习项目详情
const queryTrainClassDetail1=(data)=>{
    return axios.post("trainWeb/trainClass/queryTrainClassDetail", data);
}





//var defaultRequestTime=5;
let maxRetries = 3;//最大重连次数
// post请求方法
function PostRequest(src, callback, param, needshowloading, requestTime, processDataP, contentTypeP, asyncP, dataTypeP) {
   

      if(param.languageType){
        cookie.save('local', param.languageType, { path: '/' });
       
        return axios.post(src,param).then((res)=>{
            let result;
            if(res.status === 200 && res.data){
                result = res.data;
                callback(res.data);
            }
            return result;
        }).catch((error) => {
            if (axios.isCancel(error)) {
              console.warn('Request canceled:', error.message);
            } else {
              console.error('Request failed:', error);
            }
          })
      }else {
        return axios.post(src,param).then((res)=>{
            let result;
            if(res.status === 200 && res.data){
                result = res.data;
                callback(res.data);
            }
            return result;
        })
      }
     
}


function openNextSetDlg(callback) {
    // if (window.location.href != top.location.href) {

    // 	window.parent.openNextSetDlg (callback);

    // 	return;
    // } 
    // if (typeof (openNextSetDlgInner) == 'undefined') {
    // 	$.get("/mainFrame/workflow/userControl/NextDealEmployee.jsp",
    // 			function(ret) {
    // 				$("<div id='openNextSetDlgInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#openNextSetDlgInner").html(ret);
    // 				openNextSetDlgInner(callback);
    // 			});
    // } else {
    // 	openNextSetDlgInner(callback);
    // }
}

function getLanguage(targetID) {
    return sGet(targetID);
}

function OpenselecteEmployee(callback, rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData, InitAuthType) {

}

function ShowLoading() {

    // if (window.location.href != top.location.href) {
    // 	window.parent.ShowLoading ( );
    // 	return;
    // }

    // loadingMager.ShowLoading();
}


function HidenLoading() {
    // if (window.location.href != top.location.href) {
    // 	window.parent.HidenLoading ( );
    // 	return;
    // } 
    // loadingMager.HidenLoading();
}

function OpenMsgDlg(msg, callback) {
    // if (window.location.href != top.location.href) {
    // 	window.parent.OpenMsgDlg (msg,callback);
    // 	return;
    // } 


    // if (typeof (OpenMsgDlgInner) == 'undefined') {
    // 	$.get("/mainFrame/commonResource/jsp/usercontrol/mssagebox.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenMsgDlgInner'></div>").appendTo($("form"));
    // 				$("#OpenMsgDlgInner").html(ret);
    // 				OpenMsgDlgInner(msg, callback);
    // 			});
    // } else {
    // 	OpenMsgDlgInner(msg, callback);
    // }
}

function IsNull(str) {
    if (typeof (str) == 'boolean') {
        return false;
    }
    if (typeof (str) === 'undefined' || str === null || str === "" || str === "&nbsp;" || str === "undefined") {
        return true;
    }
    return false;
}

function  OpenSelectNextEmployeeDlg(callback, param) {
    // if (window.location.href != top.location.href) {

    // 	window.parent.OpenSelectNextEmployeeDlg (callback,param);

    // 	return;
    // } 
    // if (typeof (OpenSelectNextEmployeeDlgInner) == 'undefined') {
    // 	$.get("/mainFrame/workflow/userControl/selectNextDealEmployee.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenSelectNextEmployeeDlgInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#OpenSelectNextEmployeeDlgInner").html(ret);
    // 				OpenSelectNextEmployeeDlgInner(callback,param);
    // 			});
    // } else {
    // 	OpenSelectNextEmployeeDlgInner(callback,param);
    // }
    callback();
}

function getClientWidth() {
    // // if (window.parent == null) {
    // if (window.location.href === top.location.href) {
    // 	return getContentWidth();
    // }
    // return (window.parent.getContentWidth());
    // // return document.documentElement.clientWidth;
}
function getContentWidth() {
    //return $(document.body).width();// - $(".ui-layout-center").offset().left -
    // 10;
}
function getContentHeight() { // $("#workcenter").offset().top
    // 相对于html的上偏移（不指定其余元素高度，偏移量会变化）+新建的标题栏高度
    // if(window.location.href === top.location.href){
    // 	return $(document.body).height() - $("#workcenter",top.document).offset().top - $("#footer-tools").height() - 26;// -
    // 	// $(".main-footer").outerHeight();
    // }else{
    // 	return $(document.body).height() - 124;
    // }

}

function formatDataEx(data, mask) {

    var d = data;

    var zeroize = function (value, length) {

        if (!length) length = 2;

        value = String(value);

        for (var i = 0, zeros = ''; i < (length - value.length); i++) {

            zeros += '0';

        }

        return zeros + value;

    };

    return mask.replace(/"[^"]*"|'[^']*'|\b(?:d{1,4}|m{1,4}|yy(?:yy)?|([hHMstT])\1?|[lLZ])\b/g, function ($0) {

        switch ($0) {

            case 'd': return d.getDate();

            case 'dd': return zeroize(d.getDate());

            case 'ddd': return ['Sun', 'Mon', 'Tue', 'Wed', 'Thr', 'Fri', 'Sat'][d.getDay()];

            case 'dddd': return ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'][d.getDay()];

            case 'M': return d.getMonth() + 1;

            case 'MM': return zeroize(d.getMonth() + 1);

            case 'MMM': return ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'][d.getMonth()];

            case 'MMMM': return ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'][d.getMonth()];

            case 'yy': return String(d.getFullYear()).substr(2);

            case 'yyyy': return d.getFullYear();

            case 'h': return d.getHours() % 12 || 12;

            case 'hh': return zeroize(d.getHours() % 12 || 12);

            case 'H': return d.getHours();

            case 'HH': return zeroize(d.getHours());

            case 'm': return d.getMinutes();

            case 'mm': return zeroize(d.getMinutes());

            case 's': return d.getSeconds();

            case 'ss': return zeroize(d.getSeconds());

            case 'l': return zeroize(d.getMilliseconds(), 3);

            case 'L': var m = d.getMilliseconds();

                if (m > 99) m = Math.round(m / 10);

                return zeroize(m);

            case 'tt': return d.getHours() < 12 ? 'am' : 'pm';

            case 'TT': return d.getHours() < 12 ? 'AM' : 'PM';

            case 'Z': return d.toUTCString().match(/[A-Z]+$/);



            default: return $0.substr(1, $0.length - 2);

        }

    });

};

function setSelectIndexByIndex(id, index) {
    if (IsNull(id)) {
        return;
    }

    var obj = document.getElementById(id);
    if (IsNull(obj)) {
        return;
    }
    //console.log(id);
    //console.log(obj.options);
    if (index >= 0 &&
        obj.options.length > index) {
        obj.selectedIndex = index;
        // $(obj).attr("selected", "selected");
        obj.setAttribute("selected", "selected");

    }
}

function getEmployeeName() {
    return sGet("_employeename");
}

function getEmployeeId() {
    return sGet("_employeenameid");
}
function getdepmarent() {
    return sGet("_department");
}

function OpenselecteTrainGoal(callback) {

    // if (typeof (OpenselecteTrainGoalInner) == 'undefined') {
    // 	$.get("/mainFrame/trainWeb/userControl/selectTrainGoal.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenselecteTrainGoalInner'></div>").appendTo( $("form"));
    // 				$("#OpenselecteTrainGoalInner").html(ret);
    // 				OpenselecteTrainGoalInner(callback);
    // 			});
    // } else {
    // 	OpenselecteTrainGoalInner(callback);
    // }
}

function OpenSelecteVideo(callback) {
    // if (typeof (OpenSelecteVideoInner) == 'undefined') {
    // 	$.get("/mainFrame/trainWeb/userControl/selectVideoResourcesType.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenSelecteVideoInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#OpenSelecteVideoInner").html(ret);
    // 				OpenSelecteVideoInner(callback );
    // 			});
    // } else {
    // 	OpenSelecteVideoInner(callback );
    // }
}

function uploadVideoFile() {

    // if ($("#editType").val() == "5") {
    //     $("#p_fileupload").attr("accept",
    //             "video/mp4,video/x-msvideo,video/x-m4v,video/quicktime");
    // }

    // $("#p_fileupload").click();
}

function openMulSelecteTeacher(callback) {
    //     if (window.location.href != top.location.href) {//top.location.href获取主页的地址
    //         window.parent.openMulSelecteTeacher(callback)
    //           return;
    //     }
    //    if (typeof (openSelecteTeacherInner) == 'undefined') {
    //        $.get("/mainFrame/trainWeb/userControl/selectTeacher.jsp",
    //                function(ret) {
    //                    $("<div id='openSelecteTeacherInner'></div>").appendTo( $("form"));
    //                    $("#openSelecteTeacherInner").html(ret);
    //                    openSelecteTeacherInner(callback, {"isMul":"1"});
    //                });
    //    } else {
    //        openSelecteTeacherInner(callback, {"isMul":"1"});
    //    }
}

function OpenselectCommonTree(callback, param) {
    // if (typeof (OpenselectCommonTreeInner) == 'undefined') {
    // 	$.get("/mainFrame/commonResource/jsp/usercontrol/selectCommonTree.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenselectCommonTreeInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#OpenselectCommonTreeInner").html(ret);
    // 				OpenselectCommonTreeInner(callback,param);
    // 			});
    // } else {
    // 	OpenselectCommonTreeInner(callback,param);
    // }
}

function OpenselectWorkFlowDlg(callback) {
    // if (window.location.href != top.location.href) {

    // 	window.parent.OpenselectWorkFlowDlg (callback);

    // 	return;
    // } 
    // if (typeof (OpenselectWorkFlowDlgInner) == 'undefined') {
    // 	$.get("/mainFrame/workflow/userControl/selectWorkFlow.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenselectWorkFlowDlgInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#OpenselectWorkFlowDlgInner").html(ret);
    // 				OpenselectWorkFlowDlgInner(callback);
    // 			});
    // } else {
    // 	OpenselectWorkFlowDlgInner(callback);
    // }
}

 function OpenselecteTrainPaln(callback) {
    // if (window.location.href != top.location.href) {
    // 	window.parent.OpenselecteTrainPaln (callback );
    // 	return;
    // }
    // if (typeof (OpenselecteTrainPlanInner) == 'undefined') {
    // 	$.get("/mainFrame/trainWeb/userControl/selectTrainPlan.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenselecteTrainPlanInner'></div>").appendTo( $("form"));
    // 				$("#OpenselecteTrainPlanInner").html(ret);
    // 				OpenselecteTrainPlanInner(callback);
    // 			});
    // } else {
    // 	OpenselecteTrainPlanInner(callback);
    // }
}

function OpenSelecteDep(callback) {
    // if (typeof (OpenSelecteDepInner) == 'undefined') {
    // 	$.get("/mainFrame/organizeWeb/userControl/selectDepartment.jsp",
    // 			function(ret) {
    // 				$("<div id='OpenSelecteDepInner'></div>").appendTo(
    // 						$("form"));
    // 				$("#OpenSelecteDepInner").html(ret);
    // 				OpenSelecteDepInner(callback );
    // 			});
    // } else {
    // 	OpenSelecteDepInner(callback );
    // }
}

function openSelecteCourse(callback) {
    // if (window.location.href != top.location.href) {
    // 	window.parent.openSelecteCourse (callback );
    // 	return;
    // }
    // if (typeof (openSelecteCourseInner) == 'undefined') {
    // 	$.get("/mainFrame/trainWeb/userControl/selectCourse.jsp",
    // 			function(ret) {
    // 				$("<div id='openSelecteCourseInner'></div>").appendTo( $("form"));
    // 				$("#openSelecteCourseInner").html(ret);
    // 				openSelecteCourseInner(callback);
    // 			});
    // } else {
    // 	openSelecteCourseInner(callback);
    // }
}

function openCourse() {
    openSelecteCourse(function (data) {

        //    $(".editQuestionnaireDlg_cell").val("");
        //    $("#editQuestionnaireDlg_isOpen").val("0");
        //    editQuestionnaireDlg_isOpenChange(false);
        //    $("#pic-img").hide();

        //    //课程名，课程ID,课程图像，备注，简介，分类名，是否开放，流程名，学分，培训计划，开始时间，结束时间
        //    $("#courseCnane").val(data['name']);
        //    $("#courseCnaneid").val(data['id']);
        //    //$("#editQuestionnaireDlg_lecids").val(data['lecturerids']);
        //    if( !IsNull(data['fileUrl'])){
        //        $("#pic-img").attr("src",(data['fileUrl']));
        //        $("#pic-img").show();
        //        $("#file_path").val(data['filePath']);//复制文件路径

        //    }else{
        //        $("#pic-img").hide();
        //    }

        //    $("#editQuestionnaireDlg_remark").val(data['remark']);
        //    $("#editQuestionnaireDlg_goal").val(data['goal']);
        //    $("#editQuestionnaireDlg_type").val(data['type']);
        //    $("#editQuestionnaireDlg_typeid").val(data['typeid']);
        //    $("#editQuestionnaireDlg_isOpen").val(data['isopen'] );
        //    editQuestionnaireDlg_isOpenChange(false);
        //    if( !IsNull(data['isopen']) && data['isopen'] == '1'){
        //        $("#editQuestionnaireDlg_wf").val(data['wf'] );
        //        $("#editQuestionnaireDlg_wfid").val(data['wfid'] );

        //    }
        //    $("#editQuestionnaireDlg_score").val(data['score'] );
        //    $("#editQuestionnaireDlg_plan").val(data['planName'] );
        //    $("#editQuestionnaireDlg_planid").val(data['planId'] );

        //    $("#editQuestionnaireDlg_starttime_course").val(data['start'] );
        //    $("#editQuestionnaireDlg_endtime_course").val(data['end'] );

        //    $("#editLecturer").val(data['lecturer'] );	//讲师
        //    $("#editLecturerid").val(data['lecturerids'] );

    });
}

function sGet(key) {
    if (window.localStorage) {
        return window.localStorage.getItem(key);
    }
    else {
        return cookie.load(key);
    }
}

function sAdd(key, value) {
    if (window.localStorage) {
        window.localStorage.setItem(key, value);
    }
    else {
        cookie.save(key, value);
    }
}

function checkVersion(langType) {
    var currentVersion = sGet("currentVersion");
    var languageType = (langType&&Object.keys(langType).length > 0)?langType:sGet("languageType");
    console.error('checkVersion--------',langType,sGet("languageType"),languageType);
    return PostRequest("CommonResource/checkWebVersion", function (data) {

        if (!IsNull(data) && !IsNull(data.languageType)) {

            sAdd("currentVersion", data.currentVersion);
            sAdd("languageType", data.languageType);
            sAdd("maxUploadSize", data.maxUploadSize);
            sAdd('showRegister',data.showRegister)
			sAdd("needCheckPWD",data.needCheckPWD);

            for(var v in data.Languages){
                sAdd(data.Languages[v].key, data.Languages[v].value);
            }
            
        }
    }, { 'currentVersion': currentVersion, 'languageType': languageType });
}

function getClientHeight() {
    // if (window.location.href === top.location.href) {
    // 	return document.body.clientHeight;
    // }
    // return (window.parent.getContentHeight());
    return 100;
}

function PostRequestPlugin(param) {
    var defaultParams = {
        requestTime: 0,
        processDataP: true,
        contentTypeP: "application/x-www-form-urlencoded; charset=UTF-8",
        needshowloading: true,
        async: true,
        dataType: "json"
    }
    param = { ...defaultParams, ...param };
    PostRequest(param.src, param.callback, param.data, param.needshowloading, param.requestTime, param.processData, param.contentType, param.async, param.dataType)

}




//上传文件
function PostUploadFile(url, param) {
    return newAxios.post(url, param)
}

// 查询当前用户的信息，用户token 不一致则更新用户信息，和语言项信息
function queryCurreentInfor(p = {}) {

    let loading=document.querySelector("#loadingMain");
    if(loading){
       loading.style.display="none";
    }

    let currentToken = cookie.load('token');

    let token = getCurrentToken();//localStorage.getItem("_userInfo_Token");


    if(!currentToken){
        if(token){//currentToken 为空则从缓存取
            cookie.save("token", token ,{path:'/'});//设置所有位置都可以访问的cookie
        }        
    }

    
    
    if (token !== currentToken) {//token对应的用户缓存信息不存在 或者 当前token不一致都要更新缓存信息
        checkVersion();//检查语言信息
         
        return axios.post("Organize/getCurrentUserInfor").then((res) => {

            if (res.status === 200 && res.data) {
                sAdd("_employeename", res.data.userName);
                sAdd("_employeenameid", res.data.userID);
                sAdd("_departmentid", res.data.DepartID);
                sAdd("_department", res.data.DepartName);
                sAdd("_userInfo_Token", res.data.userInfoToken);
                 if(!currentToken){
                    cookie.save("token", res.data.userInfoToken ,{path:'/'});//设置所有位置都可以访问的cookie
                }
            }

        });
    }
}

function selectEmployee(param={id:null}){
    console.log('request queryDepWithEmpById',param);
    return axios.post("Organize/queryDepWithEmpById",param);
}
function selectDepartMents(param){
    return axios.post("Organize/queryDepartment",param);
}
function selectQuarters(p={}){
    let params={
        querycolumn: "['quarterscode','quartersname','Des','rzyqDesc','gzyq','id','position','positionid','positiontype','positiontypeid','name']",
        idcolumn: "id",
        _search: false,
        rows: 100,
        page: 1,
        sord: "asc",
    }
    params = { ...params, ...p };
    return axios.post("Organize/queryquarters",params);
}
function selectPosition(p={}){
    let params ={
        querycolumn: "['quarterscode','quartersname','Des','rzyqDesc','gzyq','id','position','positionid','positiontype','positiontypeid','name']",
        idcolumn: "id",
        _search: false,
        rows: 100,
        page: 1,
        sord: "asc",
    }
    params = { ...params, ...p };
    return axios.post("Organize/querypositionsystem",params);
}
// 注册
function registerEmployee(params){
    return axios.post("Organize/registerEmployee",params);
}
function checkNameExist(params){
    return axios.post("checkNameExist",params);
}
function submitExamination(param={callback:null}){
    return axios.post("trainWeb/ExaminationPageFolder/submitExamination",param);
}
// 缓存考试信息
function autoSaveTempExamination(param){
    return axios.post("trainWeb/autoSaveTempExamination",param);
}

// 缓存课程视频时间 更新视频的时间
function updateTaskTempCurrentTime(param){
    return axios.post("trainWeb/Course/updateTaskTempCurrentTime",param);
}

// 获取课程视频任务等缓存时间
function getTaskTempCurrentTime(param){
    return axios.post("trainWeb/Course/getTaskTempCurrentTime",param);
}

function submitQuestionNaire(param){
    return axios.post("trainWeb/subQuestionnaireExam",param);
}
function queryPaperInner(param={callback:null}){
    return axios.post("trainWeb/ExaminationPageFolder/getExaminationPaperInner",param);
}
//获取考试报告
function queryExaminationReport(param={}){

    return axios.post("trainWeb/ExaminationPageFolder/getExaminationReport",param);
}

//添加考试人员
function addEmployeeExaminationMember(param={}){
    return axios.post("trainWeb/ExaminationPageFolder/addEmployeeExaminationMember",param);
}

//获取学习中心的数据
function getCenterData(type, dispatch, params = {},callback) {
    let funcName = "";
    switch (type) {
        case "coursecenter":
            funcName = queryApplyCourseWaitingData;
            break;
        case "classcenter":
            funcName = queryApplyTrainClassWaitingData;
            break;
        case "examcenter":
            funcName = queryApplyExamWaitingData;
            break;
        case "questionsbase":
            funcName = queryQuestionBase;
            break;
        case "myTraincenter":
            funcName = queryTrainCenter
            break;
        default:
            break;
    }
    if (params.page === 1) {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })

    } else if (params.page) {//制定了页面的分页查询
        type = `load${type}`;
    } else {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })
    }
    return funcName(params).then((res) => {
        callback && callback(res)
        if (res.status === 200 && res.data) {
            // ! 如果新接口数据有变化， 可直接在修改取值的方式即可
            let count = res.data ? res.data.total : 0;
            if(type === "myTraincenter"){
                count = res.data?.data?.length || 0
            }
            dispatch({
                type,
                data: {
                    "status": "success",
                    "nums": count,
                    "data": res.data.rows || res.data.data
                }
            })
        } else {
            dispatch({
                type,
                data: {
                    "status": "error",
                    "nums": 0,
                    "data": []
                }
            })
        }
        return res;
    }).catch((err) => {
        dispatch({
            type,
            data: {
                "status": "error",
                "nums": 0,
                "data": []
            }
        })
    })
}

/*'yyyy-MM-dd'格式的字符串转日期*/
function stringToDate(str){
    let tempStrs = str.split(" ");
    let dateStrs = tempStrs[0].split("-");
    let year = parseInt(dateStrs[0], 10);
    let month = parseInt(dateStrs[1], 10) - 1;
    let day = parseInt(dateStrs[2], 10);
    let date = new Date(year, month, day );
    return date;

}

//获取下一天
function getNextDate(dayStr){
    let dd = new Date(dayStr);
    dd.setDate(dd.getDate()+1);
    let y = dd.getFullYear(); 
    let m = dd.getMonth()+1;//获取当前月份的日期 
    let d = dd.getDate(); 
    return y+"-"+m+"-"+d; 
}

//删除评论-app
function deleteCourseComment(cid) {
    return axios.post("trainWeb/Course/deleteCourseComment", {id:cid});
}
// 删除评论-web
function deleteCourseOverallComment(cid) {
    return axios.post("trainWeb/Course/deleteCourseOverallComment", {id:cid});
}
//提交评论
function postCommnent(param){
    return axios.post("trainWeb/Course/postCourseComment", param);
}

// 跟web端保持一致 提交所有评论接口
function postCourseOverallComment(param){
    return axios.post("trainWeb/Course/postCourseOverallComment", param);
}

//提交课程问答
function postCourseQuestion(param){
    return axios.post("trainWeb/postCourseQuestion", param);
}

//提交课程笔记
function postCourseMark(param){
    return axios.post("trainWeb/postCourseMark", param);
}

//查询课程任务详情
function getCourseMemberTaskInfo(param){
    return axios.post("trainWeb/Course/getCourseMemberTaskInfo", param);
}

//删除课程笔记
function deleteCourseMark(makerid){
    return axios.post("trainWeb/Course/deleteCourseMark", {id:makerid});
}

//删除课程问答
function deleteCourseQuestion(qid){
    return axios.post("trainWeb/Course/deleteCourseQuestion", {id:qid});
}

//添加课程问题的回答
function postCourseQuestionAnswer(params){
    return axios.post("trainWeb/Course/postCourseQuestionAnswer", params);
}

//查询课程评价
function querycomment(p={}){

    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['id','user','userId','overallRate','contentRate','difficultyRate','logicRate','content','createtime','isCurrentUser']",
        "idcolumn": "id",
        "sidx": "createtime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/Course/querycomment", params);
}

//查询任务问答
function queryTaskQuestions(p={}){
      
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['id','title','content','creater','createrId','createtime','skipCount','answerCount','answers','answersLastestIndex','editable']",
        "idcolumn": "id",
        "sidx": "createtime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/Course/queryTaskQuestions", params);
}

//查询任务笔记
function queryTaskMarks(p={}){
      
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['id','title','content','creater','createrId','createtime','editable']",
        "idcolumn": "id",
        "sidx": "createtime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/Course/queryTaskMarks", params);
}

//替换链接地址中的端口号 8080 -> 3000 "http://localhost:8080/mainFrame/Resource\Course\781b64a0-bbdd-46c1-a026-02233223fca1\doc.pdf"
function replaceAddressPort(linkAddress){
    
    if (!linkAddress || !linkAddress.startsWith("http")) {
        return [linkAddress,null];
    }

   let httpIndex= linkAddress.indexOf("//");
   let httpStr=linkAddress.substr(0,httpIndex+2); //htttp://
   
   let nextStr=linkAddress.substr(httpIndex+2);//localhost:8080/mainFrame/Resource\Course\781b64a0-bbdd-46c1-a026-02233223fca1\doc.pdf"
   let ipIndex=nextStr.indexOf(":");
   
//    let ipStr='10.30.70.172';//localhost:
   let ipStr=nextStr.substr(0,ipIndex+1);//localhost:
   let nextStr2=nextStr.substr(ipIndex+1);//8080/mainFrame/Resource\Course\781b64a0-bbdd-46c1-a026-02233223fca1\doc.pdf"
   
   let portIndex=nextStr2.indexOf("/");
   let portStr=nextStr2.substr(0,portIndex);//8080

   let nextStr3=nextStr2.substr(portIndex);///mainFrame/Resource\Course\781b64a0-bbdd-46c1-a026-02233223fca1\doc.pdf

   let lastIndex=nextStr3.lastIndexOf(".")
   let sggx=nextStr3.substr(lastIndex+1);//文件类型的后缀
    
   let env = process.env.REACT_APP_ENV;
   let port = portStr;// "8080";
   if (env === "dev") {
       port = "3000";
   }
   return [httpStr+ipStr+port+nextStr3,sggx];

}

//提交课程任务
function submitTask(param={callback:null}){
    return axios.post("trainWeb/Course/subTask",param);
}
//获取问卷内容
function queryQuestionNaireInner(param={callback:null}){
    return axios.post("trainWeb/getQuestionnaireExam",param);
}

//查询知识库（按根节点查询）
function queryResource(p={}){
    //7：资源库，8：课件库，9：视频库，10：图书库
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['oper','resourcetypetext','code','name','remark','type','lastEmployee','updatetime','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype','viewcount','collectcount','surl']",
        "idcolumn": "id",
        "sidx": "code",
        "sord": "asc",
        'state': "0"
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/queryResource", params);
}
//获取问卷报告
function queryQuestionNaireReport(param={}){

    return axios.post("trainWeb/getQuestionnaireExam",param);
}

//获取知识库的数据
function getKonwledgeData(type, dispatch, params = {},callback) {
     
    let funcName = queryResource;

    //7：资源库，8：课件库，9：视频库，10：图书库
    switch (type) {
        case "resource":
             
            if(params && params.resource && params.resource.nodeid){
                params ={id : params.resource.nodeid,...params};
            }else{
                params ={...params,id : "7"};
            }

            break;
        case "courseware":
            if(params && params.courseware && params.courseware.nodeid){
                params ={id : params.courseware.nodeid,...params};
            }else{
                params ={...params,id : "8"};
            }

            break;
        case "video":
            if(params && params.video  && params.video.nodeid){
                params ={id : params.video.nodeid,...params};
            }else{
                params ={...params,id : "9"};
            }
            break;
        case "library":
            if(params && params.library && params.library.nodeid){
                params ={id : params.library.nodeid,...params};
            }else{
                params ={...params,id : "10"};
            }
            break;
        default:
            break;
    }

    if (params.page === 1) {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })

    } else if (params.page) {//制定了页面的分页查询
        type = `load${type}`;
    } else {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })
    }
    return funcName(params).then((res) => {
        
        callback && callback(res)
        if (res.status === 200 && res.data) {
            // ! 如果新接口数据有变化， 可直接在修改取值的方式即可
            let count = res.data ? res.data.total : 0;
            dispatch({
                type,
                data: {
                    "status": "success",
                    "nums": count,
                    "data": res.data.rows
                }
            })
        } else {
            dispatch({
                type,
                data: {
                    "status": "error",
                    "nums": 0,
                    "data": []
                }
            })
        }
        return res;
    }).catch((err) => {
        dispatch({
            type,
            data: {
                "status": "error",
                "nums": 0,
                "data": []
            }
        })
    })
}

//收藏资源
function collectResource(param={}){
    return axios.post("trainWeb/collectResource",param);
}

//上传预览次数
function UpViewCount(param={}){
    return axios.post("trainWeb/addViewCount",param);
}

//!教师站成绩查询
//教师站信息
function queryOTSInfo(param={}){
    return axios.post("trainWeb/queryOTSInfo",param);
}
//成绩查询
function queryOTSScore(param={}){
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": '["id","start","end","name","code","stationNo","km","project","totalScore","score","examno","pecent"]',
        "idcolumn":     "id",
        "sidx":         "start",
        "sord":         "desc",
        "employeeids":     "",
        "depids":          "",
        "visitorids":      "" ,
        "companyids":      "",
    }
    params = { ...params, ...param };
    return axios.post("OtsWeb/queryOtsScore",params);
}
//成绩查询详情
function queryOtsScoreDetail(param={}){
    return axios.post("OtsWeb/queryOtsScoreDetail",param);
}
//成绩分布查询
function queryOTSDistributeScore(param={}){
    return axios.post("OtsWeb/queryOTSDistributeScore",param);
}
//历史成绩对比
function queryOTSComparison(param={}){
    return axios.post("OtsWeb/queryComparison",param);
}
//错题统计分析
function queryOTSMistake(param={}){
    return axios.post("OtsWeb/queryMistakeConclusion",param);
}
//OTS服务器查询
function queryOTSServer(param={}){
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": '["id","name","code","ip","remark"]',
        "idcolumn": "id",
        "sidx":"name",
        "sord":"asc"
    }
    params = { ...params, ...param };
    return axios.post("OtsWeb/queryOtsNode",params);
}
//OTS服务器内工程查询
function queryOTSProject(param={}){
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": '["id","name"]',
        "idcolumn": "id",
        "sidx":"name",
        "sord":"asc"
    }
    params = { ...params, ...param };
    return axios.post("OtsWeb/queryOTSProject",params);
}
//OTS工程科目列表查询
function queryOTSSubject(param={}){
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": '["id","name"]',
        "idcolumn": "id",
        "sidx":"name",
        "sord":"asc"
    }
    params = { ...params, ...param };
    return axios.post("OtsWeb/queryOTSSubject",params);
}

//查询表单历史操作记录
function queryTableHistoryOpera(p={}){
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['name','dealtime','OperName','dealresoult','Des','depart']",
        "idcolumn": "dealtime",
        "sidx": "dealtime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("workflow/tablehislog", params);
}

//退出登录
function appLogOut(param={}){
    localStorage.removeItem("user_token");
    return axios.post("msc/fusionsite-are-app-management/logout/account",param).then((res)=>{
        //登出后清空token信息
        cookie.remove("token");
        localStorage.removeItem("user_token");
        localStorage.removeItem("_userInfo_Token");
        localStorage.removeItem("token_mare_basic");
        return;
    });
    
}


//获取token对应的用户信息
function updateUserInfoByToken(param = {}) {
    return axios.post("Organize/getUserInfoByToken",param);
}

//获取换缓存中的用户信息
function  getUserInfo(){
    return JSON.parse(localStorage.getItem("user_token"))
}

//查询我的请求
function selectMyApply(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['type','class','id','state','inittime','dealer']",
        "idcolumn": "id",
        "sidx": "inittime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("workflow/selectMyApply", params);
}

//查询表单信息
function queryTableList(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['id','trainGoal','statecode','state','name','departmentname','inittime','actionname','next','type','class','dealer']",
        "idcolumn": "id",
        "sidx": "inittime",
        "sord": "desc"
    }
    params = { ...params, ...p };
    return axios.post("workflow/querytablelist", params);
}

//查询题库
function queryQuestionBase(p = {}){
    return axios.post("practice/queryQuestionTreeList",p);
}

//查询题库详情
function queryRepositoryInfo(p={}){
    return axios.post("practice/repositoryInfo", p);
}

//查询顺序练习正确索引
function getOrderPracticeRealIndex(p={}){
    return axios.post("practice/getOrderPracticeRealIndex", p);
}

//收藏题库
function collectReposity(p={}){
    return axiosLoading.post("practice/collection", p);
}

//取消收藏题库
function disCollectReposity(p={}){
    return axiosLoading.post("practice/disCollection", p);
}

//获取题库中各个类型的题目
function allListTypeCount(p={}){
    return axios.post("practice/allListTypeCount", p);
}

//进入模拟考试
function enterMockExam(p={}){
    return axiosLoading.post("practice/mockExam", p);
}

//检查模拟考试是否有未完成的练习
function checkMock(p={}){
    return axios.post("practice/checkMock", p);
}

//查询模拟考试中的练习
function queryMockExam(p={}){
    return axios.post("practice/queryMockExam", p);
}

//提交练习题库中的答案
function postMockAnswer(p={}){
    return axiosLoading.post("practice/resultReport", p);
}

//更新练习题库中的模拟考试时间
function updateMockExamUseTime(p={}){
    return axios.post("practice/updateMockExamUseTime", p);
}

//练习题库收藏题目
function collectQuestionInExercise(p={}){
    return axiosLoading.post("practice/collectQuestion", p);
}

//练习题库取消收藏题目
function discollectQuestionInExercise(p={}){
    return axiosLoading.post("practice/discollectQuestion", p);
}

//练习库提交全部题目 
function submitReportInExercise(p={}){
    return axiosLoading.post("practice/submitReport", p);
}

//练习库顺序练习答案对应题目id的集合
function getOrderExerciseAnwsers(p={}){
    return axios.post("practice/order", p);
}

//获取练习库顺序练习题
function queryOrderExerciseList(p={}){
    return axios.post("practice/allList", p);
}

//获取清空练习
function clearAnswersInExercise(p={}){
    return axiosLoading.post("practice/clearAnswers", p);
}

//查询特定题目的题目列表
function queryTargetPracticeInExercise(p={}){
    return axios.post("practice/queryTargetPractice", p);
}

//查询用户收藏的题库
function queryCollectRepository(p={}){
    let params = {
        "page" : 1,
        "rows" : 10,
    }
    return axios.post("practice/collectRepository", {...params,...p});
}
//查询我的实训数据
function queryMyTrain(p={}){
    let params = {
        "page" : 1,
        "rows" : 10,
    }
    return axios.post("trainPano/panoPractice/getCollectRepository", {...params,...p});
}
//查询实训中心
function queryTrainCenter(p={}){
    let params = {
        "page" : 1,
        "rows" : 10,
        fromType: 'fromCenter'
    }
    return axios.post("trainPano/panoPractice/getPanoPractice", {...params,...p});
}
//查询用户收藏的题库
function getIds(p={}){

    return axios.post("practice/ids", p);
}

//判断考试是否异常
function startupBeforExamination(param={}){

    return axios.post("trainWeb/ExaminationPageFolder/startupBeforExamination",param);
}

//判断查询树
function queryTypeTree(p={}){

    let params = {
        "token":sGet("token")
    }
    params = { ...params, ...p };
    return axios.post("trainWeb/queryTypeTree", params);
}

//查询练习树（包含分类）
function queryPracticeTree(param={}){

    return axios.post("practice/queryPracticeTree",param);
}


//查询学习中心的班级
function queryEmployee(p = {}) {
    let params = {
        "page" : 1,
        "rows" : 20,
        "querycolumn":"['id','photo','name','code','userName','sex','birthDay','dep','depid','quarters','quartersid','quartersLeave','state','enterWorkTime','politicalStatusID','politicalStatus','nationID','nation','certificateTypeID','certificateType','certificateNumber','talentNames','talentids','officePhone','phone','Email','address']",
        "idcolumn": "id",
        "sidx":!p.type? "name": "code",
        'fromVisitor':!p.type?'': 'isVisitor',
        "sord": "asc",
        "fstate": "1",
    }
    params = { ...params, ...p };
    return axios.post("Organize/queryEmployee", params);
}

//保存题库信息
function savePracticeBasic(param) {
    return PostUploadFile("practice/savePracticeBasic", param);
}

//删除（错题集或者收藏集中）所有题目
function clearQuestionsInPractice(param={}){
    return axios.post("practice/clearQuestionsInPractice",param);
}

//搜索题库内指定类型的题目
function queryTargetTypeQuestionList(p={}){
    //7：资源库，8：课件库，9：视频库，10：图书库
    let params = {
        "page" : 1,
        "rows" : 30,
        "querycolumn": "['id','type','name','code','data']",
        "idcolumn": "id",
        "sidx": "code",
        "sord": "asc",
        'state': "0"
    }
    params = { ...params, ...p };
    return axios.post("practice/queryTargetTypeQuestionList", params);
}


//搜索题库题库
function searchQuestionBase(type, dispatch, params = {}) {
     
    let funcName = queryTargetTypeQuestionList;

    if (params.page === 1) {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })

    } else if (params.page) {//制定了页面的分页查询
        type = `load${type}`;
    } else {
        dispatch({
            type,
            data: {
                "status": "loading",
            }
        })
    }
    return funcName(params).then((res) => {
        if (res.status === 200 && res.data) {
            // ! 如果新接口数据有变化， 可直接在修改取值的方式即可
            let count = res.data ? res.data.total : 0;
            dispatch({
                type,
                data: {
                    "status": "success",
                    "nums": count,
                    "data": res.data.rows
                }
            })
        } else {
            dispatch({
                type,
                data: {
                    "status": "error",
                    "nums": 0,
                    "data": []
                }
            })
        }
        return res;
    }).catch((err) => {
        dispatch({
            type,
            data: {
                "status": "error",
                "nums": 0,
                "data": []
            }
        })
    })
}

//查询人员封面
function queryEmployeSignatrue(p={}){
    return axios.post("Organize/queryEmployeSignatrue", p);
}

//上传签章图片
function uploadEmployeeSignature(p={}){
    return PostUploadFile("Organize/uploadEmployeeSignature", p);
}

//考试防作弊拍照
function uploadSnapPicture(p={}){
    return PostUploadFile("trainWeb/ExaminationPageFolder/uploadSnapPicture", p);
}

//课程任务签名
function signCourseTask(p={}){
    return axios.post("trainWeb/Course/signCourseTask", p);
}

//查询我的技能人才培训
function queryMyTalentTrainList(p={}){
    
    let params = {
        "page" : 1,
        "rows" : 10,
    }
    if(!p.type) {
        return axios.post("/trainWeb/cert/queryMyTalentTrainList", {...params,...p});
    }else {
        return axios.post("/trainWeb/cert/queryMyTalentTrainList"+`?fromType=${p.type}`, {...params,...p});
    }
}

//查询我的学习项目
function queryMySGroup(p={}){
    let params = {
        "page" : 1,
        "rows" : 10,
    }
    return axios.post("/trainWeb/studyGroup/queryMySGroup", {...params,...p});
}

//查询我的学习项目详情
function querySGroupInfo(p={}){
    return axios.post("/trainWeb/studyGroup/querySGroupInfo", {...p});
}

//查询积分详情
function queryEmployeeByID(p={}){
    return axios.post("/Organize/queryEmployeeByID", {...p});
}

//查询积分排行
function queryCreditRankData(p={}){
    return axios.post("/trainWeb/creditPoint/queryCreditRankData", {...p});
}

//查询今日积分
function queryMyCreditRecordsDetail(p={}){
    return axios.post("trainWeb/creditPoint/queryMyCreditRecordsDetail", {...p});
}

//查询积分图表数据
function queryMyCreditRecords(p={}){
    return axios.post("/trainWeb/creditPoint/queryMyCreditRecords", {...p});
}

//查询所有商品
function queryCreditGoods(p={}){
    return axios.post("/trainWeb/creditMall/queryCreditGoods", {...p});
}

//查询所有详情
function queryCreditGoodsBasicInfo(p={}){
    return axios.post("/trainWeb/creditMall/queryCreditGoodsBasicInfo", {...p});
}

//校验兑换码
function checkPayPWD(p={}){
    return axios.post("/Organize/checkPayPWD", {...p});
}

//兑换商品
function exchangeGoods(p={}){
    return axios.post("/trainWeb/creditMall/exchangeGoods", {...p});
}

//查询我的订单
function queryCreditOrder(p={}){
    return axios.post("/trainWeb/creditMall/queryCreditOrder", {...p});
}

//删除订单
function deleteCreditOrder(p={}){
    return axios.post("/trainWeb/creditMall/deleteCreditOrder", {...p});
}

//查询闯关信息
function getChallengeInfo(p={}){
    return axios.post("/practice/getChallengeInfo", {...p});
}

//闯关超时
function challengeTimeOut(p={}){
    return axios.post("/practice/challengeTimeOut", {...p});
}

//竞赛
function queryMyCompetition(p={}){
    let params = {
        "page" : 1,
        "rows" : 10,
    }
    return axios.post("/trainWeb/competition/queryMyCompetition", {...params,...p});
}

//竞赛详情
function queryCompetitionInfo(p={}){
    return axios.post("/trainWeb/competition/queryCompetitionInfo", {...p});
}


//app心跳
function heart(p={}){
    return axios.post("/heart", p);
}

//app版本检测
function checkAppVersion(p={}){
    return axios.post("/appCheckVersion", p);
}

//获取当前用户的token
function getCurrentToken(){

  let token= cookie.load("token") || localStorage.getItem("_userInfo_Token") || localStorage.getItem("token_mare_basic");

  if(cookie.load("token") && (!localStorage.getItem("_userInfo_Token")||localStorage.getItem("_userInfo_Token")==='null')){//从cookie里取值到缓存
     localStorage.setItem("_userInfo_Token", cookie.load("token") );
  }
 
  return token;

}

//获取当前用户的id
function getCurrentUserId(){
     
    let userID = sGet("_employeenameid");

    let currentToken = getCurrentToken();
    let token = localStorage.getItem("_userInfo_Token");
    if (!token || token !== currentToken ) {//token对应的用户缓存信息不存在 或者 当前token不一致都要更新缓存信息
            
        axios.post("Organize/getCurrentUserInfor").then((res) => {
            if (res.status === 200 && res.data) {
                userID =res.data.userID;
                sAdd("_employeenameid",userID );
                sAdd("_userInfo_Token", res.data.userInfoToken);

                return userID;
            }
        });
    }else if(IsNull(userID)){
        axios.post("Organize/getCurrentUserInfor").then((res) => {
            if (res.status === 200 && res.data) {
                userID =res.data.userID;
                sAdd("_employeenameid",userID );
                return userID;
            }
        });
    }else{
        return userID;
    }  

}

// 查询权限
function hasRight (data, params){
    let _param ={
        "code":data,
        "fromPage":true
    }
    // let sendObj ={
    //     method:'post',
    //     url:'authorityWeb/hasRight',
    //     params:params,
    //     data:_param,
    // }
    return axios.post("/authorityWeb/hasRight", {..._param});
}

/*
长请求
*/
function loopPostRequest(url, param,callback,exceptionCallBack=null) {
    
    axiosLoading.post(url, param).then((res) => {
        var max_request_count=60;//请求一分钟没有相应结果则提示请求超时异常，请稍后重试
        var current_count=0;

        var handle = setInterval(function () {
            current_count++;

            if(current_count > max_request_count){

                hideLoading();
                hideLoading();
                hideLoading();
                Modal.alert('提示', "请求超时异常，请稍后重试",
                [
                    {
                        text: '我知道了', onPress: () => {
                            if(exceptionCallBack){
                                exceptionCallBack();                         
                            }
                        }
                }
                ]);
               
                clearInterval(handle);
                return;
            }

            PostRequest("CommonResource/queryResult", function (data) {

                if (typeof (data["__error"]) !== 'undefined' && data["__error"] === "noResult") {

                }
                else {
                    clearInterval(handle);
                    callback({data:data,status:200});

                }

            }, { "taskid": res.data.param?.taskid });
        }, 1000);

    }).catch(() => {
        if(exceptionCallBack){
            exceptionCallBack()
        }else{
            Modal.alert('提示', "请求异常");
        }
        
    });
}

export function post(url,p={}){
    return axios.post(url,p);
}

export function all(arr){
    return Axios.all(arr);
}
export function postJSON(url, params={}) {
    axios.headers = {
        'Content-Type': "application/json;charset=UTF-8",
        'X-Requested-With': 'XMLHttpRequest',
    }
    return axios.post(url, params).catch((error)=>{
        if(error.code==="ECONNABORTED"){
        }
        return Promise.reject(error);
    });
}
let fileAxios = Axios.create({
    baseURL: "/mainFrame",
    headers: {
         "Content-Type": "multipart/form-data;charset=utf-8"
         }
});
export function postUploadFile(url, param={}) {
    return fileAxios.post(url, param).catch((error)=>{
        if(error.code==="ECONNABORTED"){
        }
        return Promise.reject(error);
    });
}
export {
    login,
    queryCourseWaitingData,
    queryExamWaitingData,
    queryQuestionnaireData,
    queryClassWaitingData,
    queryWorkWaitingData,
    getHomeWaitingNums,
    getQuestionnaireDetail,
    PostRequest,
    openNextSetDlg,
    getLanguage,
    OpenselecteEmployee,
    ShowLoading,
    HidenLoading,
    OpenMsgDlg,
    IsNull,
    OpenSelectNextEmployeeDlg,
    getClientWidth,
    getContentWidth,
    getContentHeight,
    formatDataEx,
    setSelectIndexByIndex,
    getEmployeeName,
    getEmployeeId,
    getdepmarent,
    OpenselecteTrainGoal,
    OpenSelecteVideo,
    uploadVideoFile,
    openMulSelecteTeacher,
    OpenselectCommonTree,
    OpenselectWorkFlowDlg,
    OpenselecteTrainPaln,
    OpenSelecteDep,
    openSelecteCourse,
    openCourse,
    sGet,
    sAdd,
    checkVersion,
    getClientHeight,
    PostRequestPlugin,
    PostUploadFile,
    queryCurreentInfor,
    selectEmployee,
    selectDepartMents,
    selectQuarters,
    selectPosition,
    registerEmployee,
    checkNameExist,
    submitExamination,
    autoSaveTempExamination,
    getTaskTempCurrentTime,
    updateTaskTempCurrentTime,
    getTrainBasicDetail,
    queryCourseDetail,
    queryExamDetail,
    getExaminationhasPreExercise,
    getExaminationPaperPreExercise,
    queryPaperInner,
    getCenterData,
    queryApplyCourseWaitingData,
    queryApplyTrainClassWaitingData,
    queryApplyExamWaitingData,
    stringToDate,
    getNextDate,
    deleteCourseComment,
    deleteCourseOverallComment,
    postCommnent,
    postCourseOverallComment,
    postCourseQuestion,
    postCourseMark,
    getCourseMemberTaskInfo,
    deleteCourseMark,
    deleteCourseQuestion,
    postCourseQuestionAnswer, 
    queryExaminationReport,
    querycomment,
    queryTaskQuestions,
    queryTaskMarks,
    replaceAddressPort,
    //submitTask,
	getKonwledgeData,
    queryClassDetail,
    queryQuestionNaireInner,
    submitQuestionNaire,
    queryQuestionNaireReport,
    collectResource,
    UpViewCount,
    queryOTSDistributeScore,
    queryOTSScore,
    queryOtsScoreDetail,
    queryOTSComparison,
    queryOTSMistake,
    queryOTSServer,
    queryOTSProject,
    queryOTSSubject,
    queryTableHistoryOpera,
    appLogOut,
    updateUserInfoByToken,
    getUserInfo,
    selectMyApply,
    queryTableList,
    startupBeforExamination,
    queryTypeTree,
    queryEmployee,
    queryEmployeSignatrue,
    uploadEmployeeSignature,
    uploadSnapPicture,
    signCourseTask,
    heart,
    getCurrentToken,
    loopPostRequest,
    checkAppVersion,
    addEmployeeExaminationMember,
    qrScanLogin,
    queryMyTalentTrainList,
    queryMySGroup,
    querySGroupInfo,
    queryEmployeeByID,
    queryCreditRankData,
    queryMyCreditRecordsDetail,
    queryMyCreditRecords,
    queryCreditGoods,
    queryCreditGoodsBasicInfo,
    checkPayPWD,
    exchangeGoods,
    queryCreditOrder,
    deleteCreditOrder,
    getChallengeInfo,
    challengeTimeOut,
    queryMyCompetition,
    queryCompetitionInfo
}
//题库练习相关
export{
    queryQuestionBase,
    queryRepositoryInfo,
    collectReposity,
    disCollectReposity,
    allListTypeCount,
    enterMockExam,
    checkMock,
    queryMockExam,
    postMockAnswer,
    updateMockExamUseTime,
    collectQuestionInExercise,
    discollectQuestionInExercise,
    submitReportInExercise,
    getOrderExerciseAnwsers,
    queryOrderExerciseList,
    clearAnswersInExercise,
    queryTargetPracticeInExercise,
    queryCollectRepository,
    queryMyTrain,
    getIds,
    queryPracticeTree,
    savePracticeBasic,
    clearQuestionsInPractice,
    searchQuestionBase,
    getOrderPracticeRealIndex,
    getCurrentUserId,
    hasRight
}
