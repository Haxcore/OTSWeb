import { Modal, Select, Form, Cascader } from 'antd';
import './index.less'
import { useEffect, useState } from 'react';
const AlarmSelect=(props)=>{
    const {showModal, setShowModal, selectOption, okBtn} = props
    const [selectVal, setSelectVal] = useState('')
    const [filterSelectOption, setFilterSelectOption] = useState(selectOption)
    useEffect(()=>{
        setSelectVal('')
    }, [])
    const selectChange=(data)=>{
        setSelectVal(data)
    }
    const searchFun=(param)=>{
        let list = []
        selectOption.map(item=>{
            if(!param || item.label.indexOf(param)>-1){
                list.push(item)
            }
        })
        setFilterSelectOption(list)
    }
    return(
        <Modal open={showModal} title="添加位号"
            onCancel={()=>{setShowModal(false)}}
            onOk={()=>{okBtn(selectVal); setShowModal(false)}}>
                <Form>
                    <Form.Item label="位号" required>
                    <Select
                        showSearch
                        defaultActiveFirstOption={false}
                        showArrow={false}
                        filterOption={false}
                        onSearch={searchFun}
                        style={{
                            width: 120,
                        }}
                        onChange={selectChange}
                        value={selectVal}
                        options={filterSelectOption}
                    />
                    </Form.Item>
                </Form>
        </Modal>
    )
}
export default AlarmSelect;