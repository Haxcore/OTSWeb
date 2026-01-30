/*
 * @Date: 2024-06-11 10:01:19
 * @LastEditTime: 2024-06-11 17:00:47
 * @FilePath: \OTSPhone\src\components\StatusBox\index.js
 * @Description: 
 */
import PropTypes from 'prop-types';
import classnames from "classnames";
import { Icon } from "antd-mobile";
import "./index.less";
import { FormattedMessage,useIntl  } from 'react-intl';

const StatusBox = ({status, size, desc, className, onReload}) => {
    const intl = useIntl();

    return ( <div className={classnames(`statusBoxCom  ${className}`, {
        "sizeSM": size === "sm",
        "sizeLg": size === "lg"
    })}>
        {
            status === "error" ? <div className="c-FBV contStatus" onClick={()=>{onReload()}}>
                <div className="statusIcon error"></div>
                <p>{desc || intl.formatMessage({ id: 'tip.loadFailToReload' })}</p>
            </div> : null
        }
        {
            status === "null" ? <div className="c-FBV contStatus">
                <div className="statusIcon null"></div>
                <p>{ desc || intl.formatMessage({ id: 'tip.DataEmpty' }) }</p>
            </div> : null
        }
        {
            status === "loading" ? <div className="c-FBV contStatus">
               <Icon  type={"loading"} />
                <p>{desc || intl.formatMessage({ id: 'tip.loading' })}</p> 
            </div> : null
        }
    </div> );
}

StatusBox.propTypes = {
    "className": PropTypes.string,
    "status": PropTypes.oneOf(["error", "null", "loading","success"]),
    "size": PropTypes.oneOf(["sm", "md", "lg"]),
    "desc": PropTypes.string,
    "onReload": PropTypes.func
}
StatusBox.defaultProps = {
    "status": "null",
    "size": "md",
    "desc": "",
    "className": "",
    "onReload": ()=>{}
} 

export default StatusBox;