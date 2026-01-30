import { useEffect } from "react";
import { useState } from "react";
import FileViewer from "./components"
import "./index.less"

const MyFileViwer = (props) => {
    const { taskid,fileType, fileUrl,currentTime,callBack,getWorkTaskPage } = props;
    const [info,setInfo]=useState(null);

    useEffect(()=>{
        if(info === null || fileUrl !== info.path){
            console.error("useeffect", fileUrl,info ?info.path:"woshikong");
             setInfo({
                tid: taskid,
                type: fileType,
                path: fileUrl,
            });
        }
      
    },[fileUrl]);


    return (     
        <div className="file-viewer" key={`${info ? info.tid : ""}_viewer`}  >
            <div className="file-content" key={`${info ? info.tid : ""}_file_content`}>

                {/* //支持的文件格式png,jpeg,gif,bmp，pdf,CSV,xlsx,docx,mp4,webm,mp3;  htm,html(scorm) */}
                {
                    info ?

                        < FileViewer key={`${info.tid}_${info.type}_inner_fileviewer`}
                            id={info.tid}
                            fileType={info.type}
                            filePath={info.path}
                            currentTime={currentTime}
                            getWorkTaskPage={getWorkTaskPage}
                            callBack={callBack}
                            // errorComponent={console.log('出现错误')}
                            // unsupportedComponent={console.log('格式错误')}
                            disableVisibilityCheck={true}
                        />
                        : ""
                }

            </div>

        </div>
)
}
 


export default MyFileViwer