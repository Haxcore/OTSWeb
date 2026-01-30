import { Component } from "react";
import {Button} from "antd-mobile"
import "./index.less";

//上传文件组件
class FileInputItem extends Component {
    constructor(props) {
        super(props);
        this.jroll = null;
        this.state={
            fileName:'',
            file:''
        }
        this.changeCallback=this.props.changeCallback;
    }

    uploadFile=(event)=>{
        const files = this.refs.upVideoFile.files
        // const files=[...event.target.files];
        if (files.length === 0) return;
        this.setState({ file:files[0] ,fileName:files[0].name});
        this.changeCallback(files[0],files[0].name);//回调函数，传输文件流和文件名
    }
     
    render() { 
        const { innerKey, title, mustDo,clickText,fname,clickable}  = this.props;
        return ( <div className="fileInputCom" key={`${title}_${innerKey}`}>
            
        <div className="videoFT"> {title}</div><div className="red1 span_start" style={{display: `${mustDo}` === 'true' ? 'block' : 'none' }}>*</div>
        <div>
        <div className="videoFT_second" >
            <div className="videoFT_second_click" >{clickText}</div>
            <div>{this.state.fileName || fname}</div>
            <div className="videoFT_second_file" >
                {
                    clickable ?  <input ref='upVideoFile' type="file" onChange={(event)=>{this.uploadFile(event)}} /> : ""
                }
               
            </div>
        </div>
        </div>
        
    </div>);
    }
}

export default FileInputItem;