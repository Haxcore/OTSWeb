import { Picker } from "antd-mobile-v5";
import { useEffect, useState } from "react";
import { selectQuarters, selectPosition } from "../../../util/request";
import { useRequest } from "../../../util/hooks";


const SelectQuarters = (props) => {
    const { showable, depid, dialogBack, dialogCallback } = props
    const [basicColumns, setBasicColumns] = useState([[], []])
    let [positionData, posStatus, onPosRefresh] = useRequest(selectPosition, { depid });//职务体系（左侧树）
    let [quaData, status, onRefresh] = useRequest(selectQuarters, { depid });//职位


    useEffect(() => {
        if (positionData.children) {
            let list = [...positionData.children]
            let arr = []

            list.map(el => {
                el.label = el.data.title;
                el.value = el.metadata.id
            })

            arr[0] = list
            arr[1] = basicColumns[1]
            setBasicColumns(arr)
        }
    }, [positionData.children]);

    useEffect(() => {
        if (quaData.rows) {
            let list = [...quaData.rows]
            let arr = []

            list.map(el => {
                el.label = `${el.cell[10]}(${el.cell[0]})`;
                el.value = el.id
            })

            arr[1] = list
            arr[0] = basicColumns[0]
            setBasicColumns(arr)
        }
    }, [quaData.rows]);


    const onSelect = (val, extend) => {
        onRefresh({ depid, id: val[0] })
    }

    return props.showable ? (
        <div className="selectQuarterPage" >
            <Picker
                visible={showable}
                columns={basicColumns}
                onConfirm={(val, extend) => { dialogCallback(val, extend) }}
                onSelect={(val, extend) => { onSelect(val, extend) }}
                onClose={() => { dialogBack() }}
            >
            </Picker>
        </div>) : null;
}

export default SelectQuarters;