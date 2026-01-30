import {TJValue,KGValue} from '../SiteStationComponent'
import {useState} from 'react'
import {Modal, Tabs, Input, message, Button} from 'antd'
import {postUploadFile} from '../../util/request'
const ValveContent=(props)=>{
    const {showValveDetailModal,setShowModal, openValveContent,tags,tagIds, setShowValveDetailModal, valveSwitch, sliderFlowRate, valueName, setValueName, updateStepTable,title} = props
    const [tabNum, setTabNum] = useState('1');
    const [opValue, setOpValue] = useState()
    const [cvValue, setCvValue] = useState()
    const [isInit, setIsInit] = useState(true)
    const [historyname, setHistoryname] = useState(valueName)
    const items = [
        {
            key: '1',
            label: `基本信息`,
        },
        {
            key: '2',
            label: `操作`,
        },
    ];
    const examClick=(key)=>{
        setTabNum(key);
    }
    const saveValveContent=()=>{
        let fromdata = new FormData()
        fromdata.append('id', openValveContent.id)

        fromdata.append("videoBrowseTime", 0)
        fromdata.append('imgArray', '')
        fromdata.append("deleteImgArray", '')
        fromdata.append("imgBrowseTime", 0)
        fromdata.append("examination", '[]')
        fromdata.append("passRate", 0)
        fromdata.append('fromFile', null)
        fromdata.append("retakeExam", false)
        fromdata.append("examNum", 0)
        if(openValveContent.valve=='1'){
            fromdata.append('valveState', valveSwitch)
        }else{
            fromdata.append('flowRate', sliderFlowRate)
        }
        fromdata.append("device", valueName);
        fromdata.append("title", valueName);
        postUploadFile('/trainPano/panoSiteStation/updateValue', fromdata).then(res=>{
            if(res.data.result == 'success'){
                message.success('修改成功')
                updateStepTable('updateValve', openValveContent.id)
                setShowValveDetailModal(false);
                window.location.reload()

            }else{
                message.error('修改失败')
            }
        }).catch(err=>{
            message.error('修改失败')
        })
        
    }
    return(
        <Modal
            title="设备信息"
            centered
            maskClosable={false}
            open={showValveDetailModal}
            width={600}
            onCancel={() => {
                setShowValveDetailModal(false);
            }}
            onOk={()=>{
                saveValveContent();
            }}
            cancelText="取消"
            okText="确定"
        >
            <Tabs defaultActiveKey="1" activeKey={tabNum} items={items} onChange={examClick} />
            {
                tabNum==1?
                <div>
                    <p style={{display: 'flex', flexWrap: 'nowrap', alignItems: 'center'}}>
                        标签:<Input style={{width: 'calc(100% - 40px)', marginLeft: '5px'}} placeholder={openValveContent&&openValveContent.valve=='1'?'VX01':'VI01'} value={valueName} onChange={(e)=>{setValueName(e.target.value)}}/>
                    </p>
                    <p style={{display: 'flex', flexWrap: 'nowrap', alignItems: 'center'}}>
                        设备:<Input style={{width: 'calc(100% - 40px)', marginLeft: '5px'}} placeholder="绑定的设备" value={title}/>
                    </p>
                    {
                        <Button onClick={()=>{
                            setShowModal(true);
                        }}>设备选择</Button>
                    }
                </div>
                :
                <div>
                    {
                        (openValveContent&&openValveContent.valve=='1')?
                        <KGValue updateStepTable={updateStepTable} tags={tags} data={openValveContent} valueName={valueName} isInit={isInit} setIsInit={setIsInit} cvValue={cvValue} setCvValue={setCvValue}/>
                        :
                        <TJValue tags={tags} data={openValveContent} isInit={isInit} setIsInit={setIsInit} opValue={opValue} setOpValue={setOpValue} cvValue={cvValue} setCvValue={setCvValue}/>
                    }
                </div>
            }
        </Modal>
    )
}
export default ValveContent;