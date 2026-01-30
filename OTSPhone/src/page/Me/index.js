import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useReducer } from "react"
 import {Account} from 'sm-js-native'
import { appLogOut,getCurrentToken,updateUserInfoByToken,clearToken} from "../../util/request"
 import "./me.less"
import { useState } from "react"
import PageWrap from "../../components/PageWrap"
import { useContext } from "react"
import { context,loginReducer,initState } from "../../reducer" 
import { FormattedMessage,useIntl  } from 'react-intl';
import { todoReducer, initTodoNums,QuestionsContext } from "../../page/Center/QuestionsBase/QuestionsBaseDetail/reducer.js";


const Me = (props) => {
    const intl = useIntl();

    const [data, setData] = useState([]);
    const [status, setStatus] = useState("loading");
    const dispatch = useContext(context)[1];
    const newstate = useContext(QuestionsContext).QAstore;

    const onRefresh = () => {
        
        // if (!cookie.load("token")) {//当前用户token失效
        //     let storageToken = localStorage.getItem("_userInfo_Token") || localStorage.getItem("token_mare_basic");//存储的token
        //     cookie.save("token", storageToken, { path: '/' });//设置所有位置都可以访问的cookie
        // }
        setStatus("loading");
        return updateUserInfoByToken().then((responen) => {
            if (responen.status === 200 && responen.data) {
                setData(responen.data);
                localStorage.setItem("user_token", JSON.stringify(responen.data));
                setStatus("success");

            } else {
                setStatus("error");
            }
            return responen;
        }).catch(() => {
            setStatus("error")
        })
    }



    useEffect(()=>{
        window.history.pushState(null,null,document.URL);
    })

    useEffect(() => {
        let currentToken = getCurrentToken();
        console.log("currentToken",currentToken);
        let token = localStorage.getItem("user_token");
        let storeToken= token ? JSON.parse(token).token : "";
        if (!token || storeToken !== currentToken ) {//token对应的用户缓存信息不存在 或者 当前token不一致都要更新缓存信息
            onRefresh()
        } else {
            setData(JSON.parse(token));
            setStatus("success");
        }
    }, [])

    const logoutClick = (e) => {
        e.preventDefault();


        Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.ifLogout' }), [{
            text:intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

            }
        }, {
            text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                try {
                    dispatch({
                        "type": "timer",
                        "data": {
                             "continue":false
                        }
                    });
        
                     Account.logout(
                        function (res) {                    
                            appLogOut();
                        }, function (result) {
                            //非真机环境时退出到登录首页
                            appLogOut();                    
                            props.history.push(`/login`);
                            
        
                        }
                    );
                 } catch (ex) {
                    console.log("Account.logout 没有真机环境,返回仿真数据");
                } 
            }
        }]);
       
    }

    return ( <PageWrap className="myPageView" headerRender={()=>{}} status={status} pullRefresh={true} onRefresh={()=>{return onRefresh()}}>
        <div className="mePage" >
            <div className="top">
                <div className="title"><FormattedMessage id="menu.userProfile" /></div>
                <div className="em-imfor">
                    <div className="em-ico"></div>
                    <div className="emp-name">{data ? data.userName : ""}</div>
                </div>
                <div className="emp-desc">
                    <div className="emp-dep">
                        <div className="emp-dep-content">
                            <div className="emp-dep-title"><FormattedMessage id="label.department" /></div>
                            <div className="emp-dep-desc">{data ? data.dept : ""}</div>
                        </div>
                    </div>
                    <div className="emp-qua">
                        <div className="emp-qua-content">
                            <div className="emp-qua-title"><FormattedMessage id="label.position" /></div>
                            <div className="emp-qua-desc">{data ? data.post : ""}</div>
                        </div>
                    </div>
                </div>
            </div>
            <div className="down">
                {
                    newstate?.startAuth &&
                     <NavBar mode="light" key="nav_bar_dogInfo" 
                    onClick={()=>{
                        props.history.push('/dogInfo')
                    }}
                    leftContent={
                        <div className="bar-img">
                            <div className="version-bgImage-dog"></div>
                            <div className="cont" ><FormattedMessage id="tip.dogTitle" /> ：</div>
                        </div>
                    }
                    rightContent={
                        <div className="dogInfo">
                           {newstate?.lLeftTime}
                            <Icon type='right' color='#323232' />
                        </div>
                    } >
                </NavBar>
                }
                
                <NavBar mode="light" key="nav_bar_credit"  
                    rightContent={<Icon type='right' color='#323232' />} 
                    onClick={()=>{
                        props.history.push('/shop/myCredit')
                    }}
                    leftContent={
                        <div className="bar-img">
                            <div className="credit-bgImage"></div>
                            <div className="cont"><FormattedMessage id="user.myPoint" /></div>
                        </div>
                    }
                    >
                </NavBar>
            
                <NavBar mode="light" key="nav_bar_setting" 
                    onClick={()=>{
                        props.history.push('/setting')
                    }}
                    leftContent={
                        <div className="bar-img">
                            <div className="version-bgImage-setting"></div>
                            <div className="cont" ><FormattedMessage id="practice.setting" /></div>
                        </div>
                    }
                    rightContent={<Icon type='right' color='#323232' />} >
                </NavBar>
                
                <NavBar mode="light" key="nav_bar_qrcode" 
                    onClick={()=>{
                        props.history.push('/scanQRcode')
                    }}
                    leftContent={
                        <div className="bar-img">
                            <div className="scan-bgImage"></div>
                            <div className="cont" ><FormattedMessage id="user.scan" /></div>
                        </div>
                    }
                    rightContent={<Icon type='right' color='#323232' />} >
                </NavBar>
                <NavBar mode="light" key="nav_bar_version" leftContent={
                    <div className="bar-img">
                        <div className="version-bgImage"></div>
                        <div className="cont"><FormattedMessage id="user.version" /></div>
                    </div>
                }
                    rightContent={<div className="version">1.0.0</div>} >
                </NavBar>

            

                {/* <NavBar mode="light" key="nav_bar_note" leftContent={
                    <div className="bar-img">
                        <div className="version-bgImage-note"></div>
                        <div className="cont">意见反馈</div>
                    </div>
                }
                    rightContent={<Icon type='right' color='#323232' />} >
                </NavBar> */}

            </div>
            <div className="foot">
                <Button onClick={(e)=>{logoutClick(e)}}><FormattedMessage id="user.logout" /></Button>
                {/* <Button onClick={()=>{cookie.remove("token",{path:'/'});props.history.push("/login")}}>返回登录</Button> */}
            </div>
    </div>
  </PageWrap>

    
    );
}
export default Me;