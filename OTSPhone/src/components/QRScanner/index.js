import React, { useState} from 'react';
import { Icon,  Modal,  NavBar } from "antd-mobile"
import { QrReader } from 'react-qr-reader';
import PageWrap from '../PageWrap'
import './index.less'
import { FormattedMessage,useIntl  } from 'react-intl';

const QRScanner = (props) => {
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
            {intl.formatMessage({ id: 'user.scan' })}
            </NavBar>
        ]
    }

    const handleResult = (result, error)=>{
        if (!!result) {
            props.history.push({
                pathname: '/pcLoginConfirm',
                params: {
                   qrcodeId:result
                }
            })
        }
    }
  return (<PageWrap className="QRScannerPage" headerRender={headerRender} status="success" pullRefresh={false}>
            <div className="blurredBackground"></div>
            <div className="warp_quart">
                <div className="square"></div>
                <div className="scan_txt">
                    {intl.formatMessage({ id: 'tip.scanTip' })}
                </div>
            </div>
           <QrReader
                className="QrReaderDom"
                constraints={{facingMode: 'environment'}}
                legacyMode={true}
                onResult={(result, error) => {handleResult(result, error)}}
                videoId="otsapp_qrscan_video"
                videoStyle={{ objectFit: 'fill' }}

            />
  </PageWrap>
  );
};

export default QRScanner;