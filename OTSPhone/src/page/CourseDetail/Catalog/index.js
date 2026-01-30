/*
 * @Date: 2023-01-05 10:42:25
 * @LastEditTime: 2024-06-05 09:36:38
 * @FilePath: \OTSPhone\src\page\CourseDetail\Catalog\index.js
 * @Description: 
 */
import "./catalog.less";
import { NavBar, Icon } from "antd-mobile";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage } from 'react-intl';

//任务的目录组件
const Catalog = (props) => {

    
    const {callBack,getTaskCatalogue,showBar}=props;
    
    const headerRender = () => {
        return showBar === undefined  ?(<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { callBack() }} >
            <FormattedMessage id="course.directory" />
        </NavBar>
        ):""
    }

    return (<div className="courseCatalog" >
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="mycourseCatalogHeader">{headerRender()} </div>
        <div className="mycourseCatalogCont">
         {getTaskCatalogue()}
        </div>
    </div>
    )

}

export default Catalog;