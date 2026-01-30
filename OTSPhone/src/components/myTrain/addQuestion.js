import React, { useEffect, useState} from 'react'
import { CloseOutline } from 'antd-mobile-icons'

import { Modal, Tree, Table, Form, Input, Button, Select, Spin } from "antd";

import { post } from "../../util/request";
import './index.less'
import { FormattedMessage,useIntl  } from 'react-intl';

const AddQuestion = (props) => {
    const intl = useIntl();

    let  { addTip, setAddTip, addSubjectList, subjectList } = props;
    const [targetKeys, setTargetKeys] = useState();
    const [treeData, setTreeData] = useState();
    const [tableData, setTableData] = useState([]);
    const [selectQuestion] = Form.useForm()
    const [loading, setLoading] = useState(false);
    const [searchParamTags, setSearchParamTags] = useState([])
    const [selectedList, setSelectedList] = useState([])
    const [treeItemId, setTreeItemId] = useState('')
    const [expandedKeys, setExpandedKeys] = useState(null)
    const [defaultSelectedRowKeys, setDefaultSelectedRowKeys] = useState([])
    const [tableLoading, setTableLoading] = useState(false)
    const [topicDetailModal,setTopicDetailModal] = useState(false)
    const [topicDetailData, setTopicDetailData] = useState(null)
    const columns = [
        {
            title:intl.formatMessage({ id: 'label.code' }),
            dataIndex: "code",
        },
        {
            title: intl.formatMessage({ id: 'label.title' }),
            dataIndex: "remark",
        },
        {
            title:  intl.formatMessage({ id: 'label.question' }),
            dataIndex: "name",
            render:(row, index)=>{
                return <a type='button' onClick={()=>{openTopicDetail(row)}}>{ intl.formatMessage({ id: 'label.questionDetail' })}</a>
            }
        },
        {
            title: intl.formatMessage({ id: 'label.category' }),
            dataIndex: "type",
        },
        {
            title: intl.formatMessage({ id: 'label.difficulty' }),
            dataIndex: "difficult",
        },
        {
            title: intl.formatMessage({ id: 'mock.score' }),
            dataIndex: "score",
        },
        {
            title: intl.formatMessage({ id: 'label.tag' }),
            dataIndex: "tag",
        },
        {
            title: intl.formatMessage({ id: 'label.type2' }),
            dataIndex: "qttype",
        },
        // {
        //     title: "备注",
        //     dataIndex: "topic",
        // },
        // {
        //     title: "操作",
        //     width: 180,
        //     dataIndex: "operation",
        //     render: (row, index) => (
        //         <>
        //             <Button style={{marginRight: '10px'}} onClick={() => editQuestion(row, index)} type="primary">编辑</Button>
        //             <Button onClick={() => deleteQuestion(row, index)} type="primary" danger>删除</Button>
        //         </>
        //     )
        // },
    ];

    useEffect(() => {
        init();
        // openJspModal()
    }, []);
    useEffect(()=>{
        setSelectedList(subjectList)
        let keys = []
        subjectList.forEach(item=>{
            keys.push(item.key)
        })
        setDefaultSelectedRowKeys(keys)
    }, [subjectList])
    // 初始化添加题目弹窗
    const openJspModal = ()=>{
        debugger
        window.top.openSelecteQuestion((data)=>{
            console.log(data);
        },{
            url: "/mainFrame/trainWeb/selectRepositoryQuestion",
            parent: 'panoTrain'
        })
    }
    const init = ()=>{

        post('/CommonResource/queryDataDictionnaryItemsByNodeID', {brandNodeID: 'TrainTagID'}).then(res=>{
            let list = []
            list.push({
                label: intl.formatMessage({ id: 'course.all' }),
                value: -1
            })
            res.data?.oList.forEach(item=>{
                list.push({
                    label: item.name,
                    value: item.id
                })
            })
            setSearchParamTags(list)
        })

        let arr = [];
        post('/trainWeb/queryTypeTree', {rootid: 800}).then(res => {
            if(res.data) {
                arr.push(res.data);
                buildTree(arr, 0);
                setTreeData(arr);
            }
        });
        searchTable()
    }
    const searchTable = (name, filter, tag, id)=>{
        setTableLoading(true)
        const params = {
            "querycolumn": JSON.stringify([ 'id','code',"remark","name",
                        "type", "difficult",'score','tag','qttype', 'topic']),
            "idcolumn": "id",
            "sidx": 'code',
            "sord": 'desc',
            name: name || '',
            filter: filter || -1,
            tag: tag || -1,
            qttypeid: id || '',
            type:"forresource",
            panoType: 'forPanoTrain',
        };
        post('/trainWeb/selectRepositoryQuestion', params).then(res => {
            let data = [];
            for(let i=0;i<res.data.rows.length;i++){
                let item = res.data.rows[i]
                if(item.cell[4] != intl.formatMessage({ id: 'practice.easy' }) && item.cell[4] != intl.formatMessage({ id: 'practice.fillQue' })){
                    let obj = {};
                    obj.id = item.cell[0];
                    obj.key = item.cell[0];
                    obj.code = item.cell[1];
                    obj.remark = item.cell[2];
                    obj.name = item.cell[3];
                    obj.type = item.cell[4];
                    switch(item.cell[5]) {
                        case 'Easy': 
                            obj.difficult = intl.formatMessage({ id: 'train.easy' });
                            break;
                        case 'General': 
                            obj.difficult = intl.formatMessage({ id: 'train.normal' });
                            break;
                        case 'Difficult': 
                            obj.difficult = intl.formatMessage({ id: 'train.difficult' });
                            break;
                        default: 
                            obj.difficult = '';
                    }
                    obj.score = item.cell[6];
                    obj.tag = item.cell[7];
                    obj.qttype = item.cell[8];
                    obj.topic = item.cell[9];
                    data.push(obj);
                }
            }
            setTableData(data);
            setTableLoading(false)
        }).catch(()=>{
            setTableLoading(false)
        });
    }
    const buildTree = (arr, index) => {
        if(arr && arr.length > 0) {
            arr.map((item, i) => {
                item.value = item.metadata.id;
                item.title = item.data.title;
                item.key = index+'-'+i
                if(item.children && item.children.length > 0) {
                    buildTree(item.children, item.key);
                } else {
                    item.children = null;
                }
                return item;
            })
        }
    };
    const openTopicDetail=(row)=>{
        setTopicDetailModal(true)
        setTopicDetailData(row)
    }
    const onSelect = (selectedKeys, info) => {
        setTreeItemId(info.node.value)
        searchTable(selectQuestion.getFieldValue().name, selectQuestion.getFieldValue().filter, selectQuestion.getFieldValue().tag, info.node.value)
        let keys = []
        selectedList.forEach(item=>{
            keys.push(item.key)
        })
        setDefaultSelectedRowKeys(keys)
    };
    const f_filterNameChange=(val)=>{
        selectQuestion.setFieldValue('name', val.target.value.trim())
    }
    const onExpandTree=(keys, expanded)=>{
        setExpandedKeys(keys)
    }
    // 添加题目方法
    const onChange = (nextTargetKeys, direction, moveKeys) => {
        setTargetKeys(nextTargetKeys);
    };
    // 确定添加题目
    const f_addTipOk =()=>{
        addSubjectList(selectedList)
    };
    const searchQuestion = () => {
        searchTable(selectQuestion.getFieldValue().name, selectQuestion.getFieldValue().filter, selectQuestion.getFieldValue().tag, treeItemId)
    };

    const clearForm = () => {
        selectQuestion.setFieldsValue({
            name: '',
            filter: '',
            tag: ''
        })
        searchTable(selectQuestion.getFieldValue().name, selectQuestion.getFieldValue().filter, selectQuestion.getFieldValue().tag, treeItemId)
    };
    const rowSelection = {
        onSelectAll: (selected, selectedRTows, changeRows)=>{
            let newlist = [].concat(selectedList)
            if(selected){
                changeRows.forEach(item=>{
                    if(newlist.indexOf(item.key)==-1){
                        newlist.push(item)
                    }
                })
                setSelectedList(newlist)
                let keys = []
                newlist.forEach(item=>{
                    keys.push(item.key)
                })
                setDefaultSelectedRowKeys(keys)
            }else{
                changeRows.forEach(item=>{
                    let index = newlist.findIndex(v=>{
                        return v.key == item.key
                    })
                    if(index>-1){
                        newlist.splice(index, 1)
                    }
                })
                setSelectedList(newlist)
                let keys = []
                newlist.forEach(item=>{
                    keys.push(item.key)
                })
                setDefaultSelectedRowKeys(keys)
            }
        },
        onSelect: (recode, selected, selectedRows, nativeEvent)=>{
            let newlist = [].concat(selectedList)
            if(selected){
                newlist.push(recode)
            }else{
                let index = newlist.findIndex(v=>{
                    return v.key == recode.key
                })
                newlist.splice(index, 1)
            }
            setSelectedList(newlist)
            let keys = []
            newlist.forEach(item=>{
                keys.push(item.key)
            })
            setDefaultSelectedRowKeys(keys)
        },
        getCheckboxProps: (record) => ({
          name: record.name,
        }),
    };
    const deleteSelectedList=(index)=>{
        let keyList = [].concat(defaultSelectedRowKeys)
        let i = keyList.indexOf(selectedList[index].key)
        keyList.splice(i, 1)
        setDefaultSelectedRowKeys(keyList)
        let list = JSON.parse(JSON.stringify(selectedList))
        list.splice(index, 1)
        setSelectedList(list)
    }
    return (
        <div>
            <Modal
                title={intl.formatMessage({ id: 'train.addTittle' })}
                centered
                open={addTip}
                width={'80%'}
                bodyStyle={{height: 620, 'overflow': "scroll", backgroundColor: "#ddd"}}
                onCancel={() => {
                    setAddTip(false);
                }}
                maskClosable={false}
                okText={intl.formatMessage({ id: 'btn.ok' })}
                cancelText={intl.formatMessage({ id: 'btn.cancle' })}
                onOk={f_addTipOk}
                className="add_modal"
            >
                <div className="question-left">
                    <h2>{intl.formatMessage({ id: 'label.type2' })}</h2>
                    <Tree
                        treeData={treeData}
                        autoExpandParent={true}
                        expandedKeys={expandedKeys || ['0-0']}
                        onExpand={onExpandTree}
                        onSelect={onSelect}
                    />
                </div>
                <div className="question-right">
                    <div className="question-right-form">
                        <Form form={selectQuestion} layout='inline'>
                            <Form.Item label={intl.formatMessage({ id: 'label.question' })} name="name" onChange={f_filterNameChange}>
                                <Input/>
                            </Form.Item>
                            <Form.Item label={intl.formatMessage({ id: 'label.questionType' })} name="filter">
                                <Select
                                    style={{
                                        width: 120,
                                    }}
                                    options={[
                                        {
                                            value: '-1',
                                            label: intl.formatMessage({ id: 'course.all' }),
                                        },
                                        {
                                          value: 'SingleSelectQuestion',
                                          label: intl.formatMessage({ id: 'practice.single' }),
                                        },
                                        {
                                          value: 'MultSelectQuestion',
                                          label: intl.formatMessage({ id: 'practice.multiSelect' }),
                                        },
                                        {
                                            value: 'JudgeQuestion',
                                            label: intl.formatMessage({ id: 'practice.judge' }),
                                        },
                                      ]}
                                />
                            </Form.Item>
                            <Form.Item label={intl.formatMessage({ id: 'label.tag' })} name="tag">
                            <Select
                                    style={{
                                        width: 120,
                                    }}
                                    options={searchParamTags}
                                />
                            </Form.Item>
                            
                        </Form>
                        <div className='addQuestionBtnSearch'>
                            <Button type='primary' onClick={searchQuestion}>{intl.formatMessage({ id: 'btn.query' })}</Button>
                            <Button onClick={clearForm}>{intl.formatMessage({ id: 'btn.clear' })}</Button>
                        </div>
                    </div>
                    {
                        tableLoading?
                        <div style={{textAlign: 'center'}}>
                            <Spin spinning={tableLoading}/>
                        </div>
                        :
                        <div className="question-right-table">
                            <Table
                                rowSelection={{
                                    type: 'selectionType',
                                    ...rowSelection,
                                    selectedRowKeys: defaultSelectedRowKeys
                                }}
                                pagination={{
                                    defaultCurrent: 1,
                                    total: tableData.length,
                                    showSizeChanger: true,
                                    position: ['bottomCenter']
                                }}
                                columns={columns}
                                dataSource={tableData}
                                loading={loading}
                                style={{overflow: 'auto'}}
                                scroll={{
                                    y: 310,
                                }}
                            ></Table>
                        </div>
                    }
                    
                    
                </div>
                <div className="question-right-selected">
                    <h4>{intl.formatMessage({ id: 'train.alSel' })}{selectedList.length}</h4>
                    <div className='selectedItem'>
                        {
                            selectedList.map((item, index)=>(
                                <div style={{position: 'relative',width: '100%'}}>
                                    <div className='selectedItemText' title={item.remark}>
                                        {index+1}:{item.remark}
                                    </div>
                                    <CloseOutline className='closeBtn' title={intl.formatMessage({ id: 'btn.delete' })} onClick={()=>{deleteSelectedList(index)}}/>
                                </div>
                                
                                    
                            ))
                        }
                    </div>
                </div>
                {
                    topicDetailModal?
                    <div className='topicDetail'>
                        <div style={{height: '30px', display:'flex', height: '60px',alignItems:'center',padding: '0 25px'}}>
                            <div style={{marginRight: 'auto',fontSize: 16}}>
                            {intl.formatMessage({ id: 'label.questionDetail' })}
                            </div>
                            <CloseOutline onClick={()=>{setTopicDetailModal(false)}}/>
                        </div>
                        <div dangerouslySetInnerHTML={{__html: topicDetailData}} style={{width: 'calc(100% - 50px)',margin: '0 25px', height: '100%',overflow: 'auto'}}></div>
                    </div>
                    :''
                }
                
            </Modal>
        </div>
    );
};

export default AddQuestion;
