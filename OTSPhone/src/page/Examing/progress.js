import { Slider, Button, WingBlank, WhiteSpace } from 'antd-mobile';
import {useState} from "react";
const OTSProgress=({per})=>{

    const [progress, setProgress] = useState(per);

    return (
        <div>
            <WingBlank>
            <Slider
                    style={{ marginLeft: 10,marginTop:'-3px' }}
                    defaultValue={progress}
                    min={0}
                    max={100}
                    value={per}
                    trackStyle={{
                        backgroundColor: '#2f5496',
                        height: '8px',
                        borderRadius:'7px'
                    }}
                    railStyle={{
                        backgroundColor:'#dddddd',
                        height: '8px',
                        borderRadius:'7px'
                    }}
                    handleStyle={{
                        display:'none'
                    }}
                        />
            </WingBlank>
        </div>
    );
}
export default OTSProgress
