import React, { useReducer, useContext, useState } from 'react';
import { HashRouter, Redirect, Route, Switch} from "react-router-dom";
import { initState, context, loginReducer } from "./reducer/";
import TabBar from "./components/TabBar";
import Learn from "./page/Learn";
import Login from "./page/Login";
import Register from './page/Register'
import ChangePassword from './page/ChangePassword'
import MyTask from "./page/MyTask";
import Center from "./page/Center";
import Questionnaire from "./page/QuestionnaireDetail";
import './index.css';
import CenterDetail from './page/CenterDetail';
import Application from './page/Application';
import MyWait from './page/Application/TrainWorkFlow/MyWait';
import Me from './page/Me';
import Settings from './page/Settings';
import DogInfoPage from './page/DogInfoPage'
import NewForm from './page/Application/TrainWorkFlow/NewForm';
import ActiveFlow from './page/Application/TrainWorkFlow/Active';
import MyRequest from './page/Application/TrainWorkFlow/MyRequest';
import TeacherStation from './page/Application/TeacherStation';
import Seach from './page/Application/TeacherStation/Seach';
import Distribute from './page/Application/TeacherStation/Distribute';
import Contribute from './page/Application/TeacherStation/Contribute';
import Mistake from './page/Application/TeacherStation/Mistake';
import Examination from './page/Examination';
import ExaminationReport from './page/Examination/Report';
import OperaResultCom from './components/ComTable/OperaResultCom';
import Examing from './page/Examing';
import AddForm from './page/Application/TrainWorkFlow/AddForm';
import CourseDetail from './page/CourseDetail';
import cookie from 'react-cookies'
import ClassDetail from './page/ClassDetail';
import ProjectDetail from './page/ProjectDetail';
import CompetitionDetail from './page/CompetitionDetail';
import TrainListDetail from './page/TrainListDetail';
import KnowledgeBase from './page/Center/Knowledge';
import { appLogOut, getCurrentToken, heart, queryCurreentInfor,checkAppVersion, sGet, sAdd,hasRight } from './util/request';
import OpenForm from './page/Application/TrainWorkFlow/OpenForm';
import QuestionsBase from './page/Center/QuestionsBase';
import QuestionsBaseDetail from './page/Center/QuestionsBase/QuestionsBaseDetail';
import OrderPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/orderPractice';
import ChallengePractice from './page/Center/QuestionsBase/QuestionsBaseDetail/ChallengePractice';
import MatchPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/MatchPractice';
import MockSetting from './page/Center/QuestionsBase/QuestionsBaseDetail/mockExam';
import Mock from './page/Center/QuestionsBase/QuestionsBaseDetail/mockExam/mockExamDetail';
import mistakedPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/mistakedPractice';
import collectedPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/collectedPractice';
import randomPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/randomPractice';
import SearchBase from './page/Center/QuestionsBase/QuestionsBaseDetail/Search';
import DailyPractice from './page/Center/QuestionsBase/QuestionsBaseDetail/DailyPractice';
import ClassifyPracticeDes from './page/Center/QuestionsBase/QuestionsBaseDetail/classifyPractice';
import ClassifyPracticeDetail from './page/Center/QuestionsBase/QuestionsBaseDetail/classifyPractice/classifyPracticeDetail';
import SeacherDetail from './page/Application/TeacherStation/SearchDetail';
import MyTrainPractice from './page/MyTrain/MyTrainPractice'
import MyCredit from './page/MyCredit'
import MyOrders from './page/MyOrders'
import CreditShop from './page/CreditShop'
import ProductsDetail from './page/CreditShop/ProductsDetail'
import OrderComplete from './page/CreditShop/OrderComplete'
import QRScanner from './components/QRScanner'
import PCLoginConfirm from './page/pcLoginConfirm'
import { useEffect } from 'react';
import { useRef } from 'react';
import { Modal } from 'antd-mobile';
import {Account} from 'sm-js-native'
import { getUrlParams, ToastFunc,formatSeconds } from './util';
import { SafeArea } from "antd-mobile-v5";
import { createHashHistory } from 'history'; 
import { todoReducer, initTodoNums,QuestionsContext } from "./page/Center/QuestionsBase/QuestionsBaseDetail/reducer";
import { FormattedMessage,useIntl  } from 'react-intl';
import { privateRoutes } from './routes/privateRoutes';

export const Component = (props) => {
    const intl = useIntl();


    let store = useReducer( loginReducer,  initState);
    let [QAstore,dispatch] = useReducer(todoReducer, initTodoNums);

    const currentHeartRef = useRef();
    const history = createHashHistory();  // 调用 createHashHistory
    const countRef = useRef(QAstore.trailTime);

    useEffect(() => {
        countRef.current = QAstore.trailTime;
    }, [QAstore]);

    history.listen(async(location, action) => {

        if(location.search.includes('noRightCodes')) {
            return
        }
        let athurItem = privateRoutes.find(item => {
            if(location.pathname.includes(item.path)) {
                return item 
            }
        })
        
        if(athurItem?.authorityid?.length) {
            Promise.all(
                athurItem?.authorityid.map(code => hasRight(code))
            ).then(res => {
                let noRightsList = []
                let hasRightRoute = false
                res.map((resItem,index) =>{
                        if(resItem.data == 1) {
                            hasRightRoute= true
                        }else {
                            noRightsList.push(athurItem?.authorityid[index])
                        }
                    }
                    
                )
                if (!hasRightRoute) {
                    Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.noRight' }),
                    [
                        {
                            text: intl.formatMessage({ id: 'tip.OK' }), onPress: () => {
                                history.goBack(); // 返回上一页
                            }
                        }
                    ]);
                    // message.error("您无权访问该页面");
                    history.goBack(); // 返回上一页
                    return
                }
                if(noRightsList?.length) {
                    //替换当前路由
                    
                    let newSearch = noRightsList.join(',')
                    const encodedParam = encodeURIComponent(newSearch);
                    history.replace({
                        ...location,
                        search: `?noRightCodes=${encodedParam}`,
                    });
                }
            })
            
        }
        
        return
    });
 
    useEffect(() => {
        currentHeartRef.current=store[0];
     });

    //心跳开启定时器
    useEffect(() => {
        let timer = 0;

        timer = setInterval(() => {
            let currentHref = window.location.hash

            if(currentHref.indexOf('login') < 0){
 
                heart({}).then((data) => {

                    if (data.status === 200 && data.data && data.data.result === "Failed") {
                        
                        clearInterval(timer);
                        if(data.data.param && data.data.param == 'dog_auth_failed'){
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.dogError' }),
                            [
                                {
                                    text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                        Account.logout(
                                            function (res) {                    
                                                appLogOut();
                                            }, function (result) {
                                                appLogOut();                    
                                                history.push("/login");
                                            }
                                        );
                                    }
                                }
                            ]);
                            return
                        }

                        if(data.data.error&&data.data.error==="701"){
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), data.data.param,
                            [
                                {
                                    text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                        Account.logout(
                                            function (res) {                    
                                                appLogOut();
                                            }, function (result) {
                                                appLogOut();                    
                                                history.push("/login");
                                            }
                                        );
                                    }
                                }
                            ]);
                        }else{
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.loginStatusExpired' }),
                            [
                                {
                                    text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                        Account.logout(
                                            function (res) {                    
                                                appLogOut();
                                            }, function (result) {
                                                appLogOut();                    
                                                history.push("/login");
                                            }
                                        );
                                    }
                                }
                            ]);
                        }
                    }else if(data.status === 200 && data?.data?.result === "success"){
                        let authObj = data?.data?.param
                        if(Object.keys(authObj).length > 0){

                            dispatch({ type:'SAVE_STARTAUTH', data:true})  
                            dispatch({ type:'SAVE_BHASAUTH', data:authObj.bHasAuth ==1})  
                            dispatch({ type:'SAVE_BHASTIME', data:authObj.bHasTime ==1})                     

                            let lLeftTime = authObj?.lLeftTime
                            let showTime = ''
                                
                            if(lLeftTime >= 0){
                                showTime = lLeftTime==0 ? formatSeconds(7200,false): formatSeconds(lLeftTime,false)
                                dispatch({
                                    type:'SAVE_1LEFTTIME',
                                    data:showTime
                                })
                                if(lLeftTime == 0){
                                    ToastFunc({
                                        type: "info",
                                        content: intl.formatMessage({ id:'tip.dosAuthTimeover' }),
                                    })
                                }
                            }else{	
                                dispatch({
                                    type:'SAVE_1LEFTTIME',
                                    data:'00:00:00'
                                })
                                dispatch({ type:'SAVE_SHOWTRAIL', data:true})
                                let trailTime = countRef.current-5 
                                dispatch({ type:'SAVE_TRAILTIME', data:trailTime})
                                console.error('Root',trailTime);

                                if(trailTime <= 0){
                                    ToastFunc({
                                        type:"info",
                                        content: intl.formatMessage({ id:'tip.tratilTimeover' }),
                                    })
                                    setTimeout(() => {
                                        appLogOut();                 
                                        history.push("/login");
                                    }, 3000);
                                }
                            }
                            
                        }else{
                            dispatch({ type:'SAVE_STARTAUTH', data:false})  
                        }
                    }
                }).catch(() => {
                    clearInterval(timer);
                     Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.heartError' }),
                        [
                            {
                                text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                    Account.logout(
                                        function (res) {                  
                                            appLogOut();
                                        }, function (result) {
                                            appLogOut();                    
                                            history.push("/login");
                                        }
                                    );
                                }
                            }
                        ]);

                })

            }


            
            // checkAppVersion({}).then((data) => {
            //     if (data.status === 200 && data.data && data.data.result === "success") {
            //         let getAppVersion= data.data.param;
            //         let currentVersion =  sGet("_current_app_version");

            //         return;
            //         /*if(getAppVersion !== currentVersion){

            //             sAdd("_current_app_version", getAppVersion);
            //             Modal.alert('提示', "app版本已更新,请重新登录",
            //             [
            //                 {
            //                     text: '我知道了', onPress: () => {
            //                         Account.logout(
            //                             function (res) {                    
            //                                 appLogOut();
            //                             }, function (result) {
            //                                 appLogOut();  
                                              
            //                                 history.push("/login");
            //                             }
            //                         );
            //                     }
            //                 }
            //             ]);
            //         }*/



            //     }
            // }).catch(() => {
            //     clearInterval(timer);
            //      Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.versionError' }),
            //         [
            //             {
            //                 text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
            //                     Account.logout(
            //                         function (res) {                    
            //                             appLogOut();
            //                         }, function (result) {
            //                            appLogOut();                    
            //                            history.push("/login");
            //                         }
            //                     );
            //                 }
            //             }
            //         ]);

            // })

        }, 5 * 1000)
        
       

        return () => {
            console.log("exit")
            // 组件销毁时，清除定时器
            clearInterval(timer)
        };
    }, [])

    // todo 增加路由鉴权（待确认具体的鉴权形式）
    return(
        <context.Provider value={{store,QAstore}}>
            <HashRouter>
                <Switch>
                    <Route path="/login" exact component={Login}/>
                    <Route path="/register" exact component={Register}/>
                    <Route path="/changePassword" exact component={ChangePassword}/>
                    <Route path="*" render={(props)=>{

                        //直接参数传递token时进行判断
                        const urlParams=props.location.search;
                        const paramStr=getUrlParams("param",urlParams);
                        if(paramStr){
                            const param=JSON.parse(paramStr);
                            if(param.token){
                                localStorage.setItem("_userInfo_Token",param.token);
                                cookie.save("token", param.token,{path:'/'});
                            }
                        }
                        //获取保存在cookie中的token
                        if( (getCurrentToken()&&getCurrentToken()!=="undefined"&&getCurrentToken()!=="null") ||store.token){                            
            
                            //检测用于信息是否存在 和版本信息
                            queryCurreentInfor();                            

                            return <>
                            <QuestionsContext.Provider value={{store,QAstore}}>
                                <div style={{backgroundColor:"#fff"}}>
                                    <SafeArea position='top' />
                                </div>
                                <div id="pageContentWrap" style={{overflow:"hidden"}}>
                                
                                    <Switch>
                                        {/* 添加路由鉴权，当前仅添加公共路由 */}
                                        <Route exact path="/learn" component={Learn} />
                                        <Route exact path="/mytask/:type" component={MyTask} />
                                        <Route exact path="/center" component={Center} />
                                        <Route exact path="/questionnaire/:id" component={Questionnaire} />
                                        <Route exact path="/centerdetail/:type" component={CenterDetail} />
                                        <Route exact path="/application" component={Application} />
                                        <Route exact path="/application/workFlow/wait" component={MyWait} />
                                        <Route exact path="/application/workFlow/newForm" component={NewForm} />
                                        <Route exact path="/application/workFlow/myRequest" component={MyRequest} />
                                        <Route exact path="/application/workFlow/active" component={ActiveFlow} />
                                        <Route exact path="/application/workFlow/addForm/:type" component={AddForm} />
                                        <Route exact path="/application/workFlow/openForm" component={OpenForm} />
                                        <Route exact path="/application/teacherStation" component={TeacherStation} />
                                        <Route exact path="/application/teacherStation/search" component={Seach} />
                                        <Route exact path="/application/teacherStation/distribute" component={Distribute} />
                                        <Route exact path="/application/teacherStation/mistake" component={Mistake} />
                                        <Route exact path="/application/teacherStation/contribute" component={Contribute} />
                                        <Route exact path="/exam/:id" component={Examination} />
                                        <Route exact path="/examinatioReport" component={ExaminationReport} />
                                        <Route exact path="/examing" component={Examing} />
                                        <Route exact path="/me" component={Me} />
                                        <Route exact path="/form" component={Me} />
                                        <Route exact path="/dogInfo" component={DogInfoPage} />
                                        <Route exact path="/setting" component={Settings} />
                                        <Route exact path="/settingPassword"  component={ChangePassword}/>
                                        <Route exact path="/OperaResultCom/:type" component={OperaResultCom} />
                                        <Route exact path="/coursedetail/:id" component={CourseDetail} />
                                        <Route exact path="/classdetail/:id" component={ClassDetail} />
                                        <Route exact path="/knowledge" component={KnowledgeBase} />
                                        <Route exact path="/questionsbase" component={QuestionsBase} />
                                        <Route exact path="/questionsBaseDetail/:id" component={QuestionsBaseDetail} />
                                        <Route exact path="/questionsBaseDetail/:id/orderPractice" component={OrderPractice} />
                                        <Route exact path="/questionsBaseDetail/:id/ChallengePractice" component={ChallengePractice} />
                                        <Route exact path="/questionsBaseDetail/:id/mockSetting" component={MockSetting} />
                                        <Route exact path="/questionsBaseDetail/:id/mock" component={Mock} />
                                        <Route exact path="/questionsBaseDetail/:id/mistakedPractice" component={mistakedPractice} />
                                        <Route exact path="/questionsBaseDetail/:id/collectedPractice" component={collectedPractice} />
                                        <Route exact path="/questionsBaseDetail/:id/randomPractice" component={randomPractice} />
                                        <Route exact path="/questionsBaseDetail/:id/SearchBase" component={SearchBase} />
                                        <Route exact path="/questionsBaseDetail/:id/DailyPractice" component={DailyPractice} />
                                        <Route exact path="/questionsBaseDetail/:id/matchPractice" component={MatchPractice} />
                                        
                                        <Route exact path="/questionsBaseDetail/:id/ClassifyPracticeDes" component={ClassifyPracticeDes} />
                                        <Route exact path="/questionsBaseDetail/:id/ClassifyPracticeDetail" component={ClassifyPracticeDetail} />
                                        <Route exact path="/scoreSearch/:id" component={SeacherDetail} />
                                        <Route exact path="/myTrain/:id/:panoId/:type/:taskId" component={MyTrainPractice}/>
                                        <Route exact path="/projectDetail/:id" component={ProjectDetail} />
                                        <Route exact path="/skillTrain/:id" component={TrainListDetail} />
                                        <Route exact path="/competitionDetail/:id" component={CompetitionDetail} />

                                        <Route exact path="/scanQRcode" component={QRScanner}/>
                                        <Route exact path="/pcLoginConfirm" component={PCLoginConfirm}/>

                                        <Route exact path="/shop/myCredit" component={MyCredit}/>
                                        <Route exact path="/shop" component={CreditShop}/>
                                        <Route exact path="/shop/ProductsDetail/:id" component={ProductsDetail}/>
                                        <Route exact path="/shop/OrderComplete" component={OrderComplete}/>
                                        <Route exact path="/shop/MyOrders" component={MyOrders}/>
                                        
                                    </Switch>
                                    <TabBar></TabBar>
                                    
                                </div>
                                <div style={{backgroundColor:"#fff"}}>
                                    <SafeArea position='bottom' />
                                </div>
                                </QuestionsContext.Provider>
                            </>
                        }else{
                            //直接参数传递token时进行判断
                            const urlParams=props.location.search;
                            const paramStr=getUrlParams("param",urlParams);
                            if(paramStr){
                                const param=JSON.parse(paramStr);
                                if(param.token){
                                    localStorage.setItem("_userInfo_Token",param.token);
                                    cookie.save("token", param.token,{path:'/'});
                                    //重新进入路由
                                    props.history.push('.');
                                    return;
                                }
                            }
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.tokenLost' }),
                            [
                                {
                                    text: intl.formatMessage({ id: 'tip.OK' }), onPress: () => {
                                        Account.logout(
                                            function (res) {                    
                                                appLogOut();
                                            }, function (result) {
                                                appLogOut();                    
                                                history.push("/login");
                                                 
                                              
                                            }
                                        );
                                    }
                                }
                            ]);
                             // return <Redirect to="/login" />
                        }
                       
                    }}/>
                </Switch>
            </HashRouter>
        </context.Provider>
    )
}

export default Component;