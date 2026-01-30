import "./sign.less";
import { NavBar, Icon, InputItem, List, Button, Modal } from "antd-mobile";
import { useState } from "react";
import { ImageUploader } from "antd-mobile-v5";
import { useEffect } from "react";
import { ToastFunc } from "../../../util";
import { hideLoading, showLoading } from "../../../util/Axios";
import { useRequest } from "../../../util/hooks";
import { queryEmployeSignatrue,uploadEmployeeSignature} from "../../../util/request";
import { FormattedMessage,useIntl  } from 'react-intl';

//数字签名的组件
const SignatureDetail = (props) => {
    const intl = useIntl();

    
    const {callBack,failCallBack,taskName,showBar=false,taskTitle=""}=props;
    const [signPwd,setSignPwd]=useState("");
    const [baseBasicMsg,setBaseBasicMsg]=useState({headerImage:null , headerURL:[]  });

    let [data, status, onRefresh] = useRequest(queryEmployeSignatrue, {});


    useEffect(() => {

        if(data  && data.param && status === "success"){
            console.error(data.param.signUrl);
            setBaseBasicMsg({...baseBasicMsg, headerURL: data.param && data.param.signUrl? [{url:data.param.signUrl}]:[] });    
        }   
 
    }, [data,status]) 

    const  mockUpload=(file)=>{
 
        let url =  {
            "url": URL.createObjectURL(file),
         }
         
        setTimeout(()=>setBaseBasicMsg({ ...baseBasicMsg, headerImage: file ,headerURL: [url]}),50);
        return url;
    }

    //确认签名信息
    const saveSignBasic = () => {
        const { headerImage, headerURL } = baseBasicMsg;

        debugger

        if ( headerURL && headerURL.length === 0 && !headerImage) {
            ToastFunc({ content: intl.formatMessage({ id: 'course.uploadSignImg' }) });
            return;
        }

        if (!signPwd) {
            ToastFunc({ content:intl.formatMessage({ id: 'course.enterSignPwd' }) });
            return;
        }

        let formData = new FormData();
        formData.append("pwd", signPwd);
        formData.append("fromFile", headerImage);

        showLoading();
        uploadEmployeeSignature(formData).then((data)=>{
            hideLoading();

            if(data.status === 200 && data.data && data.data.result === "success"){
                // ToastFunc({content:"签名成功"});
                if(callBack){
                    callBack(data.data.param.signUrl);
                }
                ToastFunc({content:intl.formatMessage({ id: 'train.signSuc' })});
                 
            }else if(data.data && data.data.result === "Failed"){
                ToastFunc({content:data.data.param});
            }else{
                 Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signFail' }),
                [
                    {
                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                            if(failCallBack){
                                failCallBack();
                            }                        

                        }
                    }
                ]);

            }
        }).catch(()=>{
            hideLoading();
            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signError' }),
            [
                {
                    text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                        if(failCallBack){
                            failCallBack();
                        }                        

                    }
                }
            ]);
;
            
        })

    }

    
    const headerRender = () => {
        return (<NavBar mode="light" key="nav_bar" icon={showBar ? <Icon type="left" color="#323232" />:""} onLeftClick={() => { callBack() }} >
           {taskTitle ? <FormattedMessage id="exam.examSign" />:<FormattedMessage id="course.taskSign" />}
        </NavBar>
        )
    }

    return (<div className="signDetail" >
        <div className="mysignDetailHeader">{headerRender()} </div>
        <div className="mysignDetailCont">
            <List className="down">

                <List.Item >
                    <div className="cont-title">{taskTitle? <FormattedMessage id="exam.examname" />:<FormattedMessage id="course.missionName" />}</div>
                    <div className="cont-title-content">
                        <InputItem editable={false} value={taskName}></InputItem>
                    </div>
                </List.Item>

                <List.Item >
                    <div className="cont-remark"><span style={{ color: "red" }}>*</span><FormattedMessage id="course.signImg" /></div>
                    <div className="cont-title-content">

                        <ImageUploader
                            key="sign-ImageUploader"
                            value={baseBasicMsg.headerURL}
                            onChange={(v) => {
                                if (v.length === 0) {//删除图片
                                    setBaseBasicMsg({ ...baseBasicMsg, headerImage: null, headerURL: [] });
                                }
                            }}
                            upload={mockUpload}
                            maxCount={1}
                        />

                    </div>
                </List.Item>

                <List.Item >
                    <div className="cont-title"><span style={{ color: "red" }}>*</span><FormattedMessage id="course.signPwd" /></div>
                    <div className="cont-title-content">
                        <InputItem editable={true} type="password" value={signPwd} onChange={(v) => {
                            setSignPwd(v)
                        }} ></InputItem>
                    </div>
                </List.Item>

                <List.Item className="list-item-save">
                    <Button key="item_save" className="save" onClick={() => { saveSignBasic() }} ><FormattedMessage id="btn.ok" /></Button>
                </List.Item>
            </List>



        </div>
    </div>
    )

}

export default SignatureDetail;