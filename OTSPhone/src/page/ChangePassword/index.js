
import { Modal } from "antd-mobile";
import { Form, Input, Button,Switch  } from "antd-mobile-v5";
import { useState,useEffect} from "react";
import { ToastFunc,Encrypt } from "./../../util/";
import "./index.less";
import { checkNameExist,updateUserInfoByToken,sGet } from "./../../util/request.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const ChangePassword = (props) => {
    const intl = useIntl();

    const [loading, setLoading] = useState(false);
    const [data, setData] = useState([]);

    const [form] = Form.useForm()
    let pageType = props.location.params?.type;


    const validatePassword = (rule, value, callback)=> {

        const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;

        if(sGet('needCheckPWD')=='true' && !regex.test(value)){
            callback( intl.formatMessage({ id: 'tip.passwordNotComplexity' }));
        }else{
            callback();

        }
    }

    const onFinish = (values) => {
    
        
        setLoading(true);

        console.log('values',values);
        if(pageType =='fromSetting'){
            values.forgotName = data.userName
        }
        if(values.nPass !== values.dPass){
            setLoading(false);
            ToastFunc({content: intl.formatMessage({ id: 'tip.twicePwdDiff' })});
            return
        }
        let _param={
            forgotName:Encrypt(values.forgotName),
            oPass:Encrypt(values.oPass),
            nPass:Encrypt(values.nPass),
            dPass:Encrypt(values.dPass),
        }
        
        checkNameExist(_param).then((res)=>{
            setLoading(false);
            if(res.data.result == 'true'){
                ToastFunc({content: intl.formatMessage({ id: 'tip.passwordNotComplexity' })});
                form.setFieldsValue({
                    forgotName:'',
                    oPass:'',
                    nPass:'',
                    dPass:'',
                })
                if(pageType !=='fromSetting'){
                    props.history.push('/login')
                }
            }else if(res.data.result === 'false'){
                if(res.data.param){
                    ToastFunc({content: res.data.param});
                }else{
                    ToastFunc({content:intl.formatMessage({ id: 'tip.changeFaildOnUserOrPwd' })});
                }
            }
           
        }).catch((err)=>{
            setLoading(false);
        })
        
    }

    useEffect(()=>{
    console.log('pageType',props,pageType);

        updateUserInfoByToken().then((responen) => {
            if (responen.status === 200 && responen.data) {
                setData(responen.data);
            }
        }).catch(() => {
            console.log('获取用户名失败');
        })
    },[pageType])

    return (<div className="changePswPage">
        <div className="icon"></div>

        <Form layout='horizontal' 
            mode='card'
            form={form}
            onFinish={onFinish}
            footer={
                <div style={{display:'flex',flexDirection:'column',justifyContent:'center'}}>
                    <Button 
                        type='submit' 
                        loading={loading} 
                        disabled={loading} 
                        className="loginBtn" 
                        color='primary'> 
                        <FormattedMessage id="main.resetPassword" />
                    </Button>
                    {
                        pageType =='fromSetting' ?<Button className="loginBtn" color='primary' fill='outline' onClick={() => {
                            window.history.back(-1);
                        }}><FormattedMessage id="btn.back" /></Button>
                        :<Button className="loginBtn" color='primary' fill='outline' onClick={() => {
                            props.history.push('/login')
                        }}><FormattedMessage id="label.backToLogin" /></Button>
                    }
                    
                </div>
         }>
            {
                pageType =='fromSetting' ?
                <Form.Item  label={intl.formatMessage({ id: 'point.username' })} name='forgotName' >
                   { data.userName }
                </Form.Item> :
                <Form.Item 
                    label={intl.formatMessage({ id: 'point.username' })} name='forgotName' 
                    rules={[{ required: true, message: intl.formatMessage({ id: 'tip.UsernameCannotEmpty' }) }]}
                    >
                    <Input placeholder={intl.formatMessage({ id: 'tip.plzEnterUsername' })} />
                </Form.Item>
            }             
            
            <Form.Item label={intl.formatMessage({ id: 'user.oriPwd' })} name='oPass'
                rules={[{ required: true, message: intl.formatMessage({ id: 'tip.pawCannotEmpty' }) }]}
                >
                <Input placeholder={intl.formatMessage({ id: 'shop.pasword' })} clearable type='password'/>
            </Form.Item>
            <Form.Item label={intl.formatMessage({ id: 'user.newPwd' })} name='nPass'
                rules={[
                    { required: true, message: intl.formatMessage({ id: 'tip.pawCannotEmpty' }) },
                    { validator: validatePassword }
                ]}
                >
                <Input placeholder={intl.formatMessage({ id: 'shop.pasword' })} clearable type='password'/>
            </Form.Item>
            <Form.Item label={intl.formatMessage({ id: 'user.confirmNewowd' })} name='dPass'
                rules={[
                    { required: true, message: intl.formatMessage({ id: 'tip.pawCannotEmpty' }) },
                    { validator: validatePassword }
                ]}
                >
                <Input placeholder={intl.formatMessage({ id: 'shop.pasword' })} clearable type='password'/>
            </Form.Item>
            {
                sGet('needCheckPWD') =='true' ?
                <div className="tips"><FormattedMessage id="tip.pwdLonger6" /></div>
                :null
            }

        </Form>

        
        
    </div>);
}

export default ChangePassword;