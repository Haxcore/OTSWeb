
import { List, InputItem} from "antd-mobile";
import { Button} from "antd-mobile-v5";
import { useContext, useState,useReducer } from "react";
import { ToastFunc,Encrypt } from "./../../util/";
import { context,loginReducer,initState } from "./../../reducer/";
import { useRequest } from "./../../util/hooks";
import "./login.less";
import { login,checkVersion, queryCurreentInfor,sGet } from "./../../util/request.js";
import cookie from 'react-cookies'
import { useEffect } from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

const Login = (props) => {
    const intl = useIntl();

    const [ usernameText, setUsername ] = useState("");
    const [ passwordText, setPassword ] = useState("");
    const [ loading, setLoading ] = useState(false);
    // const dispatch = useContext(context)[1];
    const dispatch = useReducer(loginReducer,initState)[1]


    useEffect(()=>{

        dispatch({
            "type": "timer",
            "data": {
                 "continue":false
            }
        })
    },[]);


    useRequest(checkVersion);//检测版本号

    let loadingFrame=document.querySelector("#loadingMain");
    if(loadingFrame){
        loadingFrame.style.display="none";
    }

    const validatePassword = (password)=> {

       // 密码长度不低于6位，并且包含数字、字母大小写
        const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;
        return regex.test(password);
    }

    const onLogin = ()=>{
        setLoading(true);
        login({
                "userName": Encrypt(usernameText),
                "password": Encrypt(passwordText),
                // SaveName: "false",  
        }           
        ).then((res)=>{
            setLoading(false);
            
            if (res.status === 200 && res.data.code === 0) {
                localStorage.setItem('UserId',res?.data?.result?.data?.UserId)
                if( !validatePassword(passwordText) && sGet("needCheckPWD") === "true" ){ 
                    ToastFunc({
                        type: "success",
                        content: intl.formatMessage({ id: 'tip.pwdNotComlexity' }),
                        onClose: ()=>{
                            props.history.push("/changePassword")
                        }
                    })
                    return
                }else{
                    // * 假的数据， 默认设置一个session
                    let token = res.data.result &&  res.data.result.data ? res.data.result.data.token :"";
                    cookie.save("token", token,{path:'/'});//设置所有位置都可以访问的cookie
                    dispatch({
                        "type": "login",
                        "data": {
                            "userName": usernameText,
                            "token":token,
                            "continue":true
                        }
                    })
                    queryCurreentInfor();               

                    ToastFunc({
                        type: "success",
                        content: intl.formatMessage({ id: 'tip.loginSuccess' }),
                        onClose: ()=>{
                            props.history.push("/learn")
                        }
                    })
                }

                
            }else if(res.data.code === 1003){
                ToastFunc({content: res.data.msg})
            }else{
                ToastFunc({content: intl.formatMessage({ id: 'tip.loginfail' })})
            }
        }).catch((err)=>{
            setLoading(false);
            ToastFunc({content: intl.formatMessage({ id: 'tip.loginfail' })});
        })
    }

    return ( <div className="loginPage">
        <div className="icon"></div>
        <List>
            <InputItem type="text"  value={usernameText}  onChange={setUsername} ><FormattedMessage id="user.username" /></InputItem>
            <InputItem type="password" value={passwordText} onChange={(v)=>{setPassword(v)}}><FormattedMessage id="label.password" /></InputItem>
        </List>
        <div style={{display:'flex',flexDirection:'column',justifyContent:'center',marginTop:20,}}>
            <div className="loginBtn" style={{display:'flex',alignItems:'center',justifyContent:'space-between'}}>
               
                <span onClick={()=>{
                    props.history.push('/changePassword')
                }}><FormattedMessage id="main.resetPassword" /></span>
                {
                    sGet('showRegister') == 'true' ?
                    <span onClick={()=>{
                        props.history.push('/register')
                    }}><FormattedMessage id="user.noAccount" /></span>
                    :null
                }
               
                
            </div>
            <Button  loading={loading} disabled={loading} className="loginBtn" color='primary' onClick={onLogin}><FormattedMessage id="label.login" /></Button>

        </div>
        
    </div> );
}
 
export default Login;