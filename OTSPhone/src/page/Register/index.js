
import { Modal } from "antd-mobile";
import { Form, Input, Button,Switch  } from "antd-mobile-v5";
import { useState } from "react";
import { ToastFunc,Encrypt } from "./../../util/";
import { useRequest } from "./../../util/hooks";
import "./index.less";
import { registerEmployee,checkVersion,sGet } from "./../../util/request.js";
import SelectDepartMent  from "../../components/AccordionDialog/selectDepartment";
import SelectQuarters  from "../../components/AccordionDialog/SelectQuarter";
import { FormattedMessage,useIntl  } from 'react-intl';

const Register = (props) => {
    const intl = useIntl();

    const [loading, setLoading] = useState(false);
    const [depVisible, setDepVisible] = useState(false);
    const [modal_type,setMod_type] = useState('')//弹框类型
    const [depid,setDepid] = useState('')
    useRequest(checkVersion);//检测版本号
    const [form] = Form.useForm()

    const dialogCallback=(key,value,type)=>{

        let oldDepid=form.getFieldValue('depid');
        if(oldDepid !== key){
            form.setFieldValue('quartersid','')
            form.setFieldValue('quarters','')
        }
        let title = value?.split(':')[1]
        form.setFieldValue('dep',title)
        form.setFieldValue('depid',key)
        
        setDepid(key)
        console.log('dialogCallback',key,value,type);
        setDepVisible(false)
    }
    const quarterCallback=(val,extend)=>{
        console.log('回调触发',val,extend?.items);
        form.setFieldValue('quartersid',val[1])
        form.setFieldValue('quarters',extend?.items[1]?.cell[1])
        setDepVisible(false)
    }
    const dialogBack= ()=>{
        setDepVisible(false)
    }
    const onClickQua=()=>{
        if(!depid) {
            ToastFunc({content: intl.formatMessage({ id: 'tip.plzlectdepartment' })})
            return
        }
        setMod_type('QUARTER');
        setDepVisible(true)
    }

    const validatePassword = (rule, value, callback)=> {

        const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;

        if(sGet('needCheckPWD')=='true' && !regex.test(value)){
            callback(intl.formatMessage({ id: 'tip.passwordNotComplexity' }));
        }else{
            callback();

        }
    }

    const onFinish = (values) => {
        
        if(!values.depid && values.quartersid ){
             ToastFunc({content: intl.formatMessage({ id: 'tip.departmentCannotEmpty' })});
            return;
        }

        if(values.depid && !values.quartersid){
             ToastFunc({content:intl.formatMessage({ id: 'tip.positionCannotEmpty' })});
            return;
        }
        
        setLoading(true);
        

        console.log('values',values);
        let _param={
            userName:Encrypt(values.userName),
            password:Encrypt(values.password),
            dep:Encrypt(values.dep),
            depid:Encrypt(values.depid),
            quarters:Encrypt(values.quarters),
            quartersid:Encrypt(values.quartersid),
        }
        registerEmployee(_param).then((res)=>{
            setLoading(false);
            if(res.data.result === 'success'){
                ToastFunc({content: intl.formatMessage({ id: 'tip.registrationSuccessful' })});
                props.history.push('/login')
            }else if(res.data.result === 'Failed'){
                ToastFunc({content: res.data.param});
                form.setFieldsValue({
                    userName:'',
                    password:'',
                    dep:'',
                    depid:'',
                    quarters:'',
                    quartersid:'',
                })
            }
            console.log('res==>',res);
           
        }).catch((err)=>{
            setLoading(false);
            ToastFunc({content: intl.formatMessage({ id: 'tip.registrationFaild' })});
        })
        
    }

    return (<div className="registerPage">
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
                        <FormattedMessage id="label.register" />
                    </Button>
                    <Button className="loginBtn" color='primary' fill='outline' onClick={() => {
                        props.history.push('/login')
                    }}><FormattedMessage id="label.backToLogin" /></Button>
                </div>
         }>
            <Form.Item 
                label={intl.formatMessage({ id: 'point.username' })} name='userName' 
                rules={[{ required: true, message: intl.formatMessage({ id: 'tip.UsernameCannotEmpty' }) }]}
                >
                <Input placeholder={intl.formatMessage({ id: 'tip.plzEnterUsername' })} />
            </Form.Item>
            <Form.Item label={intl.formatMessage({ id: 'label.password' })} name='password'
                rules={[
                    { required: true, message: intl.formatMessage({ id: 'tip.pawCannotEmpty' }) },
                    { validator: validatePassword }
                ]}
                >
                <Input placeholder={intl.formatMessage({ id: 'shop.pasword' })} clearable type='password'/>
            </Form.Item>
            <Form.Item
                name='dep'
                label={intl.formatMessage({ id: 'label.department' })}
                trigger='onConfirm'
                rules={[{ required: false, message:intl.formatMessage({ id: 'tip.departmentCannotEmpty' }) }]}
                onClick={() => {
                    setMod_type('DEP');
                    setDepVisible(true)
                }}
                >
                    <Input placeholder={intl.formatMessage({ id: 'tip.plzlectdepartment' })} readOnly />
            </Form.Item>
            <Form.Item  name='depid' style={{display:'none'}}></Form.Item>
            <Form.Item
                name='quarters'
                label={intl.formatMessage({ id: 'label.position' })}
                trigger='onConfirm'
                rules={[{ required: false, message: intl.formatMessage({ id: 'tip.positionCannotEmpty' }) }]}
                onClick={() => {onClickQua()}}
                >
                    <Input placeholder={intl.formatMessage({ id: 'tip.plzlectdepartment' })} readOnly />
            </Form.Item>
            <Form.Item  name='quartersid' style={{display:'none'}}></Form.Item>
        </Form>
        {
            modal_type == 'DEP' ?
            <Modal
                visible={depVisible}
                popup
                onClose={()=>{setDepVisible(false)}}
                closable={false}
                animationType = "slide-up"
            >
                <div style={{ height: '60vh'}}>
                    <SelectDepartMent 
                        showable={depVisible}  
                        dialogBack={dialogBack} 
                        dialogCallback={dialogCallback}
                    />
                </div>
            </Modal>
            :<SelectQuarters 
                depid={depid} 
                showable={depVisible}  
                dialogBack={dialogBack} 
                dialogCallback={quarterCallback}
            />
        }
        
        
    </div>);
}

export default Register;