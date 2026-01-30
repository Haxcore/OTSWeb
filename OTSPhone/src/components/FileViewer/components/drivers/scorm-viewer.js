import React, { useState, useRef, useEffect } from 'react';


const ScormViewer = (props) => {
    const { filePath,fileType,callBack } = props
    const screentWidth = window.screen.width


    useEffect(()=>{
        if(fileType === 'htm'){
            callBack('htm');   
        }
    },[])

    
    return (
        <div className="scorm-container" style={{width:`${screentWidth}`}}>
            {
               fileType === 'html' ? <iframe src={filePath} style={{width:'100%',height:'100%'}}> </iframe>:''
            }
            

        </div>
    )
}
export default ScormViewer