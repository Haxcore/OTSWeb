import { Button, Flex, Icon, InputItem, Modal, WhiteSpace } from 'antd-mobile';
import React, { useCallback } from 'react';
import { useState } from 'react';
import { useRef } from 'react';
import Captcha from 'react-captcha-code';
import { ToastFunc } from '../../util';
import "./index.less";
import { FormattedMessage,useIntl  } from 'react-intl';

const ImageCode = ({isshow,setIsShow,successCallback}) => {
      const intl = useIntl();
    
      const captchaRef = useRef();
      const [targetCode,setTargetCode] = useState("");//实际的验证码
      const [userCode,setUserCode] = useState("");//用户验证码

      // const [isshow, setIsShow] = useState(true) //展示上传图片弹框


      const handleChange = useCallback((captcha) => {
        setTargetCode(captcha);
      }, []);


        // 刷新验证码
      const refreshClick = () => {
        (captchaRef).current.refresh();
      };

      const verify=()=>{
          if(targetCode.toUpperCase() !== userCode.toUpperCase()){
            ToastFunc({content:intl.formatMessage({ id: 'tip.codeWrong' }),type:"fail"});
            // (captchaRef).current.refresh();
          }else{
            setIsShow(false);
            setUserCode("");
            successCallback();
            ToastFunc({content:intl.formatMessage({ id: 'tip.codeRight' }),type:"success"});

          }

      }
    
      return (
        <Modal
          visible={isshow}
          transparent
          className="imageCode_modal"
          onClose={() => { setIsShow(false); console.log("关闭窗口") }}
          closable={false}
          maskClosable={false}
          title={intl.formatMessage({ id: 'exam.checkonline' })}
        >
          <div className="captcha">
            <div className="captcha_content">
              <div className="icon_content">
                  <Captcha className="captcha_canva" ref={captchaRef} charNum={4} onChange={handleChange} height={30} fontSize={18} />
                  <Button className="icon_btn" onClick={refreshClick}>{intl.formatMessage({ id: 'train.refresh' })}</Button>
                  
              </div> 
              <WhiteSpace />
              <InputItem type="text" editable={true} value={userCode} onChange={(v) => { setUserCode(v) }} placeholder={intl.formatMessage({ id: 'tip.plzCode' })}>{intl.formatMessage({ id: 'train.code' })}:</InputItem>
            </div>

            <Button className="captcha_btn" onClick={verify}>{intl.formatMessage({ id: 'btn.ok' })}</Button>
          </div>
        </Modal>
         
      );
};

export default ImageCode;