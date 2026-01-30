import { Slider, Button, WingBlank, WhiteSpace } from 'antd-mobile';
import {useState} from "react";
const OTSProgress=({per})=>{

    const [progress, setProgress] = useState(per);

    return (
        <div>
            <WingBlank>
            <Slider
                    style={{ marginLeft: 30, marginRight: 10,marginTop:-4 }}
                    defaultValue={progress}
                    min={0}
                    max={100}
                    value={per}
                    disabled={true}
                    trackStyle={{
                        backgroundColor: 'blue',
                        height: '5px',
                    }}
                    railStyle={{
                        height: '5px',
                    }}
                    handleStyle={{
                        borderColor: 'blue',
                        height: '14px',
                        width: '14px',
                        marginLeft: '-7px',
                        marginTop: '-4.5px',
                        backgroundColor: 'blue',
                    }}
                        />
            </WingBlank>
        </div>
    );
}
export default OTSProgress
