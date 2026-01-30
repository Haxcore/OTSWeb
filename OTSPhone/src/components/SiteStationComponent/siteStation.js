/*
 * @Date: 2024-06-11 10:01:19
 * @LastEditTime: 2024-06-11 16:57:02
 * @FilePath: \OTSPhone\src\components\SiteStationComponent\siteStation.js
 * @Description: 
 */
/* eslint-disable jsx-a11y/anchor-is-valid */
import "./index.less";
import {Button,Modal} from "antd";
import { useEffect, useRef, useState } from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

const SiteStation=(props)=>{
    let  { open, tags,setOpen} = props
    const intl = useIntl();

    const [localTags, setLocalTags] = useState([]);
    useEffect(() => {
      setLocalTags(props.tags);
    }, [props.tags]);
    //创建位号看板
    return (
        <div >
          {/* 位号列表面板 */}
            <Modal
                title={intl.formatMessage({ id: 'teacher.tagsList' })}
                centered
                open={open}
                mask={false}
                maskClosable={false}
                width={400}
                onCancel={() => {
                  setOpen(false);
                }}
                footer={null}
                className="siteStation"
            >
                <div className="window">
                  <ul>
                    {localTags.map((tag) => (
                      <li key={tag.name}>{tag.name}={tag.value}</li>
                    ))}
                    {/* more bit numbers... */}
                  </ul>
                </div>
            </Modal>
        </div>
    );
}
export default SiteStation;