import { Component } from "react";
import Pdfh5 from './Pdfh5Source/js/pdfh5';
import "./Pdfh5Source/css/pdfh5.css"
import "./index.less"

 

class PDFH5Com extends Component {
    constructor(props) {
        super(props);
        this.jroll = null;
        this.state={
            disabled:false,
        }
    }
    componentDidMount() {
        const { id, filePath } = this.props;
        const option = {
            pdfurl: filePath,
            zoomEnable:true,
            scrollEnable:true,
            lazy:true,
            withCredentials:true,
            renderType:"svg",

           
        }
        this.pdfh5 = new Pdfh5(`#${id}`, option)
       
        this.pdfh5.on("ready", () => {
            console.log("开始渲染");
        });

        this.pdfh5.on("complete", (status,msg,time) => {
            console.log("加载、渲染完成"+status+",信息："+msg+",耗时："+time+",总页数："+this.totalNum);
        });

        this.pdfh5.on("zoom", (scale) => {
            console.log("开始缩放",scale);
        });
    }
    componentDidUpdate() {        
       
    }

    componentWillUnmount(){
        console.error("componentWillUnmount");
        this.pdfh5.destroy();
    }

     

    render() {
        const { id } = this.props;
        return (<div id={id} className={`pdfh5COM`} style={{ height: "100%" }} ></div>)
    }
}
 
export default PDFH5Com;