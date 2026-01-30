import { useEffect, useState } from "react";

const PreviewImage = (props)=>{
    const {previewSrc, src} = props;
    const [imgSrc, setImgSrc] = useState(previewSrc)
    const init=()=>{
        setTimeout(()=>{
            var largeImg = new Image();
            largeImg.src = src;
        
            largeImg.onload = function() {
                setImgSrc(this.src)
            };
        }, 1000)
    }
    init()
    return(
        <img src={imgSrc} width={'100%'} height={'100%'}/>
    )
}
export default PreviewImage