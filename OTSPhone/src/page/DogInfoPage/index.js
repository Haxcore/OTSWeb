import { Button, Icon,  NavBar } from "antd-mobile"
import { useEffect,useState,useContext } from "react"
import { context,loginReducer,initState } from "../../reducer" 
 import "./index.less"
import PageWrap from '../../components/PageWrap';
import { FormattedMessage } from 'react-intl';
import { checkVersion } from '../../util/request.js'
import {formatSeconds} from '../../util'
import { Picker} from "antd-mobile-v5";
import { todoReducer, initTodoNums,QuestionsContext } from "../../page/Center/QuestionsBase/QuestionsBaseDetail/reducer.js";

const DogInfoPage = (props) => {

    const store = useContext(QuestionsContext).QAstore;
    const [value,setValue] = useState(localStorage.getItem('languageType'))
    const [visible,setVisible] = useState(false)
    
    const onLeftMenuBack = () => {

        if (!props.location.params) {
            window.history.back(-1);
            return;
        }
        const { callBack, backUrl } = props.location.params;

        if (callBack) {
            callBack();
        } else if (backUrl) {
            props.history.push(backUrl)
        }

    }

    const headerRender = () => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {onLeftMenuBack()}}>
                <FormattedMessage id="tip.dogInfo" />
            </NavBar>
        ]
    }
    return  <PageWrap className="DogInfoPage" headerRender={headerRender} status="success" pullRefresh={false}>
        <div className="container">
            <div className="auth_item">
                <div><FormattedMessage id="tip.hasDogAuth" /> ：</div>
                <div>{store.bHasAuth ? <FormattedMessage id="tip.yes" /> :<FormattedMessage id="tip.yes" />}</div>
            </div>
            <div className="auth_item">
                <div><FormattedMessage id="tip.hasTimeAuth" /> ：</div>
                <div>{store.bHasTime ? <FormattedMessage id="tip.yes" /> :<FormattedMessage id="tip.yes" />}</div>
            </div>
            <div className="auth_item">
                <div><FormattedMessage id="tip.dogTitle" /> ：</div>
                <div>{store.lLeftTime}</div>
            </div>
            {
                store.showTrail && 
                <div className="auth_item">
                    <div><FormattedMessage id="tip.dogTratil" /> ：</div>
                    <div>{formatSeconds(store.trailTime)}</div>
                </div>
            }
            
        </div>
    </PageWrap>
  
}
export default DogInfoPage;