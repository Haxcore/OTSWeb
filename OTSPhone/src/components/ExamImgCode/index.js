import PropTypes from 'prop-types';
import { Modal,Button } from 'antd-mobile';
import { ImageUploader } from "antd-mobile-v5";
import { useState, useEffect,useRef } from "react";
import { ToastFunc } from "../../util";
import { hideLoading, showLoading } from "../../util/Axios";
import { uploadSnapPicture} from "../../util/request";
import { forwardRef } from 'react';
import { useImperativeHandle } from 'react';
import { AddOutline } from 'antd-mobile-icons'
import ImageCode from '../ImageCode';

//考试弹出图像验证码
const ExamImgCode = forwardRef((props,ref) => {
    let { examinationTime,counter,changeCheckOnlineTime } = props;
    const [isshow, setIsShow] = useState(false) //展示上传图片弹框
     const [snapTime,setSnapTime] = useState(counter);
     const [startCloseTime, setStartCloseTime] = useState(0);//记录开始拍照的时间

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
        console.error('弹出时间',cNewArr);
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
        changeCheckOnlineTime(snapTime)
    },[snapTime])


    //子组件将方法暴露出去
    useImperativeHandle(ref,()=>({
        getTempSnapStateRef:()=>{
            return startCloseTime;
        }
    }))

    const successCallback=()=>{ 
        const restCount = snapTime -1;
        setSnapTime(restCount);

        console.error("successCallback",restCount);
    }

  
    return ( 
            <ImageCode isshow={isshow} setIsShow={setIsShow} successCallback={successCallback}/>
    );
})

ExamImgCode.propsTypes = {
    isExaming: PropTypes.boolean,
    examinationTime: PropTypes.number.isRequired,
}

ExamImgCode.defaultProps = {
    isExaming: true,
}

export default ExamImgCode;