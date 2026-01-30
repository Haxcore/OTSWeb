import { Button, Icon, Modal, NavBar } from 'antd-mobile';
import { useEffect, useState } from 'react';
import { Prompt } from 'react-router-dom';
 import PageWrap from '../PageWrap';
import "./index.less"
import { FormattedMessage,useIntl  } from 'react-intl';

//使用iframe打开文件的组件
const IframeViewer = ({ url,callback }) => {
  const intl = useIntl();

  const [title , setTitle]=useState("文件");
  const [isPdf , setIsPdf]=useState(false);
  const [showView ,setShowView]=useState(true);

  useEffect(()=>{
    if(url){
       const fsf=url.split('/');
      if(fsf.length > 1){
        let title=fsf[fsf.length -1];
        let ftype =title.split(".");
        let type=ftype[ftype.length-1];
        setTitle(title);
        setIsPdf(type === 'PDF' || type === 'pdf');

        createFileElement()

      }
    }
    return ()=>{
      const bf= document.getElementById(url);
      if(bf){
        document.body.removeChild(bf);
      }
    }
   },[]);

  const headerRender = () => {
    return <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {
      if (callback) {
        callback();
      }
    }}>
      {intl.formatMessage({ id: 'train.fileView' })}
        </NavBar>
  }

 

  const createFileElement=()=>{

    if(process.env.REACT_APP_ENV === "dev" || !isPdf){
      setShowView(true);
    }else{
      const bf= document.getElementById(url);
      if(bf){
        document.body.removeChild(bf);
      }
  
      const iframe = document.createElement('iframe');
      iframe.src=url;
      iframe.width="100%";
      iframe.height= isPdf ?  "0%" : "100%";//视频文件能够直接在网页上显示
      iframe.scrolling="auto";
      iframe.title="iframe-pdf";
      iframe.allowFullScree=true;
      iframe.id=url;
      document.body.appendChild(iframe);
    }

    
  }


  const [needPrompt,setNeedPrompt]=useState(true);

  return <PageWrap className="myTaskPageView" headerRender={headerRender} status="success" pullRefresh={false}>
  <div className="container">
      <div className="top-content">
        <div className="contain-ico" ></div>
        <div className="contain-title c-omit" style={{  wordBreak: "break-word"}}>{title}</div>
      </div>
   
    <div className="contain-state"> 
    <Button className="btn-box" key="btn-view" style={{ color: "#fff", backgroundColor: "#409ffd", margin: "15pt 10pt", padding: "0 10px" }} 
    onClick={() => {createFileElement()}} >{intl.formatMessage({ id: 'train.view' })}</Button>
      
     </div>
    

      <Modal className=" exercise-dlg-view"
        popup
        visible={(process.env.REACT_APP_ENV === "dev" || !isPdf) && showView}
        closable={false}
        onClose={() => { setShowView(false) }}
        animationType="slide-up"
        afterClose={() => { }}
      >
        <div className="baseManagePage" >
          <iframe width="100%" height="100%" scrolling="auto" frameBorder="0" allowFullScree={true}  src={url} title="iframe-pdf"/>
        </div>
      </Modal>

            <Prompt
                when={needPrompt}
                message={() => {
                  if( (process.env.REACT_APP_ENV === "dev" || !isPdf ) && showView){
                    setShowView(false);
                    return false;
                  }else{
                    setNeedPrompt(false);
                    return true;
                  }                     
                }
                }
            ></Prompt>

  </div></PageWrap>
}
 

export default IframeViewer;