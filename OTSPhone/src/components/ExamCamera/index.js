import PropTypes from 'prop-types';
import { Modal,Button } from 'antd-mobile';
import { ImageUploader } from "antd-mobile-v5";
import { useState, useEffect,useRef } from "react";
import { ToastFunc } from "./../../util";
import { hideLoading, showLoading } from "./../../util/Axios";
import { uploadSnapPicture} from "./../../util/request";
import { forwardRef } from 'react';
import { useImperativeHandle } from 'react';
import { AddOutline } from 'antd-mobile-icons'
import { FormattedMessage,useIntl  } from 'react-intl';

const ExamCamera = forwardRef((props,ref) => {
    let { examinationTime,counter,changeSnapTime,changeSnapFile } = props;
    const [isshow, setIsShow] = useState(false) //展示上传图片弹框
    const [baseBasicMsg,setBaseBasicMsg]=useState({headerImage:null , headerURL:[]  });
    // let timeArr =[]; //随机生成的拍照时间
   // let fTimer = 0;
    const [snapFile, setSnapFile] = useState([]);
    const [snapTime,setSnapTime] = useState(counter);
    //const [newArr,setNewArr] =useState([])
    const [countTime, setCountTime] = useState(0);//记录拍照的时间秒
    const [startCloseTime, setStartCloseTime] = useState(0);//记录开始拍照的时间
    const intl = useIntl();

    useEffect(() => {
        if (!examinationTime) {
            return;
        }        
        let gap =Math.floor((examinationTime-15000)/snapTime) 
        
        var cNewArr=[];

        for(let i=0; i <snapTime;i++){
            if(i === 0){
                cNewArr.push(gap)
            }else{
                let time = cNewArr[i-1]+gap
                cNewArr.push(time);
            }     
        }
        console.log('拍照时间',cNewArr);
        let fTimer = 0;
        for(let a=0;a<cNewArr.length;a++){
            fTimer = setTimeout(() => {
                setIsShow(true);
            }, cNewArr[a]);
        }
        return(()=>{
            clearTimeout(fTimer)
        })
    }, [])


    useEffect(()=>{
        changeSnapFile(snapFile)
    },[snapFile])

    useEffect(()=>{
        changeSnapTime(snapTime)
    },[snapTime])

    const  mockUpload=(file)=>{
        let url =  { "url": URL.createObjectURL(file)}
        setTimeout(()=>setBaseBasicMsg({ ...baseBasicMsg, headerImage: file ,headerURL: [url]}),50);
        return url;
    }
    //确认上传信息
    const saveSignBasic = (msg) => {

        let mssf=  msg || baseBasicMsg;

        const { headerImage, headerURL } = mssf;

        if ( headerURL && headerURL.length === 0 && !headerImage) {
             ToastFunc({ content: intl.formatMessage({ id: 'tip.photoAndUp' }) });
             setIsShow(false);
             return;
        }

        let formData = new FormData();
        formData.append("file", headerImage);

        showLoading();
        uploadSnapPicture(formData).then((data)=>{
            hideLoading();
            const res = data.data

            if(data.status === 200 && res && res.result === "success"){
                // ToastFunc({content:"上传成功"});
                let newArr = [...snapFile]
                newArr.push({id:res.param})
                setSnapFile(newArr)

                const restCount = snapTime -1
                setSnapTime(restCount)

                setIsShow(false)
                setBaseBasicMsg({ ...baseBasicMsg, headerImage: null, headerURL: [] });

                 //计时时间
                 let endTime = new Date();
                 let screenCloseTime = Math.floor((endTime.getTime() - startCloseTime) / 1000)*1000;
                 setCountTime(screenCloseTime);

                 console.error("screenCloseTime:"+screenCloseTime);


            }else if(res && res.result === "Failed"){
                ToastFunc({content:data.data.param});
                setIsShow(false)
            }
        }).catch((err)=>{
            hideLoading();
            console.log(err);
            setIsShow(false)
            
        })

    }

    const openCamare=()=>{
        
        //开始计时时间
        let currentTime = new Date();
        console.error("openCamare："+currentTime);
        setStartCloseTime(currentTime);
    }

    //文件上传后，上传文件
    const onSnapChange = (e) => {
        
        let files=e.target.files;

        var  bmsg={};

        if(files.length >0 ){
            let url = { "url": URL.createObjectURL(files[0]) }
            bmsg={headerImage: files[0], headerURL: [url] };
        }
         saveSignBasic(bmsg)

      
    }


    //子组件将方法暴露出去
    useImperativeHandle(ref,()=>({
        getTempSnapStateRef:()=>{
            return startCloseTime;
        }
    }))
  
    return (
        <div>
            <Modal
                className="camareModalless"
                visible={isshow}
                transparent
                onClose={()=>{setIsShow(false);console.log("关闭窗口")}}
                afterClose={() => {  setStartCloseTime(0);}}
                closable={false}
                maskClosable={false}
             >
                <div style={{ height: 120 }}>
                    <div style={{ color: 'red', textAlign: 'center' }}>{intl.formatMessage({ id: 'train.plzFacePhoto' })}</div>

                   
 
                    {/* <ImageUploader
                    style={{margin:'20px auto'}}
                            key="user-ImageUploader"
                             value={baseBasicMsg.headerURL}
                            onChange={(v) => {
                                
                                if (v.length === 0) {//删除图片
                                    setBaseBasicMsg({ ...baseBasicMsg, headerImage: null, headerURL: [] });
                                }
                            }}
                           
                            capture="camera"
                            upload={mockUpload}
                            maxCount={1}
                    >
                       <AddOutline style={{ fontSize: 64 }} onClick={()=>{console.error("click me")}} />

                         </ImageUploader> */}

                        <div className="adm-image-uploader" style={{margin: "20px auto"}}>
                            <div className="adm-space adm-space-wrap adm-space-horizontal adm-image-uploader-space">
                                <div className="adm-space-item" onClick={()=>{openCamare()}}>
                                    <div className="adm-image-uploader-upload-button-wrap">
                                        <AddOutline style={{ fontSize: 62 }}  />
                                          {/* // 1.ios 和 安卓都可以调用摄像头 capture="camera" accept="image/*" */}
                                        <input accept="image/gif,image/jpeg,image/jpg,image/png,image/svg" type="file" className="adm-image-uploader-input"
                                         onChange={(e)=>{onSnapChange(e)}} /> 
                                    </div>
                                </div>
                            </div>
                        </div>

                        {/* <Button key="item_save" onClick={() => { saveSignBasic() }} >确定</Button> */}
                </div>
            </Modal>

        </div>
    );
})

ExamCamera.propsTypes = {
    isExaming: PropTypes.boolean,
    examinationTime: PropTypes.number.isRequired,
}

ExamCamera.defaultProps = {
    isExaming: true,
}

export default ExamCamera;