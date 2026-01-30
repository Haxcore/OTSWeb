import "./index.less";
import { memo } from "react";
import ApplyAddTrainClassTableUserControl from "../../../../components/ComTable/ApplyAddTrainClassTableUserControl";
import ApplyAddCourseTableUserControl from "../../../../components/ComTable/ApplyAddCourseTableUserControl";
import ApplyVideoControl from "../../../../components/ComTable/ApplyVideoControl";
import { SafeArea} from "antd-mobile-v5";

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const OpenForm = (props) => {
 
    let tabletype=props.location.params ? props.location.params.tabletype : null
    let tableid=props.location.params ? props.location.params.tableid : null;
    let callback=props.location.params ? props.location.params.callback : null;

    const getForm=()=>{
         switch(tabletype){
            case "ApplyAddTrainClass":
               return  <ApplyAddTrainClassTableUserControl {...props} options={{ mode: 1, tableid: tableid, callback: () => { if (callback) callback() }, tabletype: tabletype }} ></ApplyAddTrainClassTableUserControl>
            case "ApplyAddCourseTable":
                return <ApplyAddCourseTableUserControl {...props} options={{ mode: 1, tableid: tableid, callback: () => { if (callback) callback() }, tabletype: tabletype }} ></ApplyAddCourseTableUserControl>
            case "ApplyVideoTable":
                return <ApplyVideoControl {...props} options={{ mode: 1, tableid: tableid, callback: () => { if (callback) callback() }, tabletype: tabletype }} ></ApplyVideoControl>
            default: break;
        }
    }
    

    return (
        <div className="formPage" >
            <div style={{backgroundColor:"#fff"}}>
                <SafeArea position='top' />
            </div>
            {tabletype &&  tableid ?  getForm() : ""}
               
        </div>
    );
}
export default memo(OpenForm);