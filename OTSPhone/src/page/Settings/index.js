/*
 * @Date: 2023-11-13 13:54:26
 * @LastEditTime: 2024-07-25 10:59:46
 * @FilePath: \OTSPhone\src\page\Settings\index.js
 * @Description: 
 */
import { Button, Icon,  NavBar } from "antd-mobile"
import { useEffect,useState } from "react"
 import "./index.less"
import PageWrap from '../../components/PageWrap';
import { FormattedMessage } from 'react-intl';
import { checkVersion } from '../../util/request.js'
import { Picker} from "antd-mobile-v5";

const basicColumns = [
    [
        {
            label:'中文',
            value:'CN'
        },
        {
            label:'English',
            value:'EN'
        },
    ]
]

const Settings = (props) => {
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
            <FormattedMessage id="practice.setting" />
            </NavBar>
        ]
    }


    const changeLang=(type)=>{
        if(type == localStorage.getItem('languageType')){
            return
        }
        localStorage.setItem('languageType',type)
        checkVersion(type).then(res => {
            window.location.reload();
        })
    }

    const openLang = () => {
        setVisible(true)
    }

    const onConfirm = (e) => {
        console.log('e',e)
        let type = e[0]
        setValue(type)
        setVisible(false)
        changeLang(type)
    }

  

    return  <PageWrap className="settingPages" headerRender={headerRender} status="success" pullRefresh={false}>
        <div className="container">
            <div className="set_item" onClick={()=>{
                props.history.push({
                    pathname: '/settingPassword',
                    params: {
                       type:'fromSetting',
                    }
                })
            }}><FormattedMessage id="main.resetPassword" /></div>
            <div className="set_item" onClick={openLang}>
            <FormattedMessage id="main.currentLanguage" />:<FormattedMessage id={`lang.${value}`} /></div>
            <Picker
                columns={basicColumns}
                value={value}
                onConfirm={onConfirm}
                visible={visible}
                onCancel={()=>{setVisible(false)}}
                // onSelect={(val, extend) => {
                //     console.log('onSelect', val, extend.items)
                // }}
                >
                {/* {(items, { open }) => {
                  return (
                    <div className="set_item" onClick={open}>
                      {items.every(item => item === null)
                        ? '未选择'
                        : items.map(item => item?.label ?? '未选择').join(' - ')}
                    </div>
                  )
                }} */}
              </Picker>
              
                
        </div>
    </PageWrap>
  
}
export default Settings;