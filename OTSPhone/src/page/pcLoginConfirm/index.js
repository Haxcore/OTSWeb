/*
 * @Date: 2024-03-18 14:17:11
 * @LastEditTime: 2024-06-11 10:39:33
 * @FilePath: \OTSPhone\src\page\pcLoginConfirm\index.js
 * @Description: 
 */
import React, { useState } from 'react';
import { Icon,  Modal,  NavBar } from "antd-mobile"
import PageWrap from '../../components/PageWrap'
import { Button} from "antd-mobile-v5";
import userImg from '../../images/computer.svg'
import {qrScanLogin} from '../../util/request'
import { ToastFunc } from "./../../util";
import { FormattedMessage,useIntl  } from 'react-intl';

const PCLoginConfirm = (props) => {
    const [result, setResult] = useState('');
    const intl = useIntl();

    const onLeftMenuBack = () => {

        if (!props.location.params) {
            window.history.back(-1);
            return;
        }
        const { callBack, backUrl } = props.location.params;

        if (callBack) {
            callBack();
        } else if (backUrl) {
            props.history.push(backUrl)
        }

    }

    const headerRender = () => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {onLeftMenuBack()}}>
            <FormattedMessage id="tip.projectCantView" />
            </NavBar>
        ]
    }

    const handleResult = ()=>{
        let qrcodeId = ''
        qrcodeId = props.location.params.qrcodeId + ''
        qrScanLogin({
            qrCodeId: qrcodeId,
            token:localStorage.getItem("_userInfo_Token")
        }).then((res)=>{
            if (res.status === 200 && res.data.result === 'success') {
                ToastFunc({content:intl.formatMessage({ id: 'tip.scanSuccess' })});
            }else{
                ToastFunc({content: intl.formatMessage({ id: 'tip.scanFail' })})
            }
            props.history.push({
                pathname: '/me'
            })
        }).catch((err)=>{
            ToastFunc({content: intl.formatMessage({ id: 'tip.scanFail' })});
        })
    }
    const cancelLogin =()=>{
        props.history.push({
            pathname: '/me'
        })
    }
  return (<PageWrap headerRender={headerRender} status="success" pullRefresh={false}>
      <div style={{display:'flex',alignItems:'center',flexDirection:'column'}}>
            <img src={userImg} style={{height:'150px',textAlign:'center',marginTop:'25%'}}/>
            <div style={{fontSize:'16px',color:'#7a7a7a'}}><FormattedMessage id="main.pcLogin" /></div>
           <Button style={{width:'70%',margin:'30% 0 20px'}} color='primary' onClick={handleResult}><FormattedMessage id="label.login" /></Button>
           <Button style={{width:'70%'}} onClick={cancelLogin}><FormattedMessage id="main.cancelLogin" /></Button>
      </div>
           

  </PageWrap>
  );
};

export default PCLoginConfirm;