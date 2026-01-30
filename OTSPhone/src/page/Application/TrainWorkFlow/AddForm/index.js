import { Modal } from "antd-mobile";
import { memo } from "react";
import ApplyAddCourseTableUserControl from "../../../../components/ComTable/ApplyAddCourseTableUserControl";
import ApplyAddTrainClassTableUserControl from "../../../../components/ComTable/ApplyAddTrainClassTableUserControl";
import ApplyVideoControl from "../../../../components/ComTable/ApplyVideoControl";
import "./form.less";

const AddForm = (props) => {

    let type = props.match.params.type;
    const { callBack} =props.location && props.location.params !== undefined ? props.location.params : null;

    if (type === 'ApplyVideo') {
        return (<div className="formPage" >
            <ApplyVideoControl  {...props} options={{ mode: 0, tableid: null, callback: callBack }} ></ApplyVideoControl>
        </div>);
    }else if (type === 'Class') {
        return (<div className="formPage" >
            <ApplyAddTrainClassTableUserControl {...props} options={{ mode: 0, tableid: null, callback: callBack }} ></ApplyAddTrainClassTableUserControl>
        </div>);
    } else if(type === "Lesson"){
        return (<div className="formPage" >
             <ApplyAddCourseTableUserControl {...props} options={{ mode: 0, tableid: null, callback: callBack }} ></ApplyAddCourseTableUserControl>
        </div>);
    }else {
        return (<div className="formPage" >
        </div>);
    }


}

export default memo(AddForm);