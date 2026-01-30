/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-06-07 15:13:36
 * @FilePath: \OTSPhone\src\components\ListItem\index.js
 * @Description: 
 */
import PropTypes from 'prop-types';
import "./index.less";
import { ParseTime } from './../../../src/util/index'
import DefaultImage from "./../../images/default.jpg";
import { FormattedMessage,useIntl  } from 'react-intl';


const ListItem = ({ imgUrl, title, desc, start, end ,status, onClick, updateTime}) => {
    return ( <li className="c-FBH listItemCom" onClick={ onClick}>
        <div className="bgImage" style={{"backgroundImage": imgUrl ? "url("+imgUrl+")": "url("+DefaultImage+")"}}>
            {status ? <span className='status'>{status ? <FormattedMessage id="label.hasJoin" /> :''}</span> :''}
        </div>
        <div className="cont">
            <div className="title c-omit">{title}</div>
            <div className="desc  c-omit3">{desc}</div>
            <div className="time">{updateTime ? ParseTime(updateTime)  : start ? `${ParseTime(start)}~${ParseTime(start)}` : ''}</div>
        </div>
    </li> );
}

ListItem.propsTypes = {
    imgUrl: PropTypes.string, 
    title: PropTypes.string.isRequired,
    desc: PropTypes.string,
    start: PropTypes.string,
    end: PropTypes.string,
    status:PropTypes.boolean,
    onClick: PropTypes.func
}

ListItem.defaultProps = {
    imgUrl: "",    
    onClick: ()=>{}
}
 
export default ListItem;