
// 开始的图标
var startImg = new Image();
startImg.src = "/mainFrame/commonResource/images/begin.png";

// 结束的图标
var endImg = new Image();
endImg.src = "/mainFrame/commonResource/images/end.png";

//制单的图标
var formImg = new Image();
formImg.src = "/mainFrame/commonResource/images/form.png";


//审批的图标
var approveImg = new Image();
approveImg.src = "/mainFrame/commonResource/images/approve1.png";

//决策的图标
var decisionImg = new Image();
decisionImg.src = "/mainFrame/commonResource/images/decision.png";

// 作废的图标
var invalidImg = new Image();
invalidImg.src = "/mainFrame/commonResource/images/invalid.png";

function activeShape() {
    this.moveoverStrokeStyle = "#E5C365";
    this.selectStrokeStyle = "#FF0000";
    this.strokeStyle = "#D0D7E2";
    this.id = guidGenerator();
    this.title;
    this.type;

   this.needsign=0;
    this.bselect = false;
    this.ondbclick = function (x, y) {

    }

    this.drawOnePoint = function (pointArry, context) {
        context.save();
        context.strokeStyle = "#D0D7E2";
        context.fillStyle = "#E9ECEE";

        for (var i = 0; i < pointArry.length; ++i) {
            context.beginPath();
            context.rect(pointArry[i][0], pointArry[i][1], pointArry[i][2], pointArry[i][3]);
            context.closePath();
            context.fill();
            context.stroke();

        }
        context.restore();
    }

    this.bmouseOver = false;
    this.onmouseOver = function () {

        this.bmouseOver = false;
    }

    this.onmouseIn = function () {
        this.bmouseOver = true;
    }

    this.isClickInPoint = function (x, y) //判断是否点击在连接点上
    {
        //重载

        return false;
    }

    this.setRefShape = function (x, y, shape)  //设置连接对象
    {
        //重载

        return false;
    }

    this.getRefPoint = function (lineshap) {
        //重载
        return null;
    }

    this.drawPoint = function (context) {
        //重载
    }

    this.startDrag = function (x, y) {
        //重载
    }

    this.onDrag = function (x, y) {
        //重载
    }

    this.endDrag = function (event) {
        //重载
    }

    this.inregion = function (x, y) {
        //重载
        return false;

    }

    this.draw = function (context) {
        //重载

    }




}




function activeStep() {

    this.base = activeShape;
    this.base();
    delete this.base;
    this.type = "step";
    this.left = 0;
    this.top = 0;
    this.width = 40;
    this.height = 40;

    this.startDragX;
    this.startDragY;

    this.actionType = 2;
    this.refShapeA = []; //上方连接点连接线
    this.refProductOut = [];
    this.refShapeB; //下方连接点连接线
    this.title = ""+getLanguage("auto_2653")+"";
    this.dealmaxtime = 2; //办理时限
    this.needalldeal = false; //是否并行处理
    this.dealtype = 0; //0：相关职位人 1:全部职位人 ， 2：指定人
    this.paramID=""; //对应的参数ID
    this.paramValue=""; //对应的参数
    this.oper_argee = true; // true为 同意 可见
    this.oper_disagree = true; // true为 不同意 可见
    this.oper_save = true; // true为 保留意见 可见
    this.oper_check = true; // true为 签收 可见
    this.oper_change = true;  //true为委托可见
    this.oper_sub = false; //提交
    this.caneditfield = "";
    this.caneditfieldid = "";
    this.oper_delete = false; //作废
    this.note_employee; //指定知会人员
    this.note_employeeid;
    this.note_refQuarters; //指定知会上级职位
    this.note_refQuartersid;
    this.note_Quarters; //指定知会职位所有人员
    this.note_Quartersid;
    this.note_TableField;
    this.getInPoint = function () {
        return [{ "left": this.left - 5, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10}];
         
    }

    this.getOutPoint = function () {
        return [{ "left": this.left + this.width, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10}];
        
    }


    this.isinRect = function (rect, x, y) {

        if (rect == null) {
            return false;
        }

        for (var i = 0; i < rect.length; ++i) {
            var temp = rect[i];
            if (x >= temp["left"] && x <= temp["left"] + temp["width"]
    && y >= temp["top"] && y <= temp["top"] + temp["height"]) {

                return true;
            }
        }

        return false;
    }
    this.isInPointRect = function (x, y) {

        return this.isinRect(this.getInPoint(), x, y);

    }


    this.isInOutPointRect = function (x, y) {

        return this.isinRect(this.getOutPoint(), x, y);
    }

    this.setRefShape = function (x, y, shape)  //设置连接线
    {

        if (shape === this) {
            return;
        }

        if (this.isInPointRect(x, y) && shape.startRefShape != null) {
            this.refShapeA.push(shape);
            return true;
        }

        if (this.isInOutPointRect(x, y)) {
            this.refShapeB = shape;

            return true;
        }

        return false;
    }


    this.isClickInPoint = function (x, y) {

        if (this.isInOutPointRect(x, y)) {
            return true;
        }

        if (this.isInPointRect(x, y)) {
            return true;
        }

        return false;
    }



    this.getRefPoint = function (lineshape) {
        var Rect = null;
        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (lineshape === this.refShapeA[i]) {
                Rect = this.getInPoint();
            }
        }

        for (var i = 0; i < this.refProductOut.length; ++i) {
            if (lineshape === this.refProductOut[i]) {
                Rect = this.getOutPoint();
            }
        }


        if (lineshape === this.refShapeB) {
            Rect = this.getOutPoint();
        }

        if (Rect != null) {

            return { "x": Rect[0]["left"] + Rect[0]["width"] / 2, "y": Rect[0]["top"] + Rect[0]["height"] / 2 };
        }

        return null;
    }

    this.removeRefShap = function (lineshape) {

        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (this.refShapeA[i] === lineshape) {
                this.refShapeA.splice(i, 1);
                return;
            }

        }
        if (lineshape === this.refShapeB) {
            this.refShapeB = null;
        }

    }

    this.drawPoint = function (context) {

        var point = [];


        var rect = this.getInPoint();
        if (rect != null) {
            for (var i = 0; i < rect.length; ++i) {
                point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
            }
        }
        if (this.refShapeB == null) {
            var rect = this.getOutPoint();
            if (rect != null) {

                for (var i = 0; i < rect.length; ++i) {
                    point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
                }

            }

        }


        if (point.length > 0) {

            this.drawOnePoint(point, context);
        }
    }

    this.startDrag = function (x, y) {

        this.startDragX = x;
        this.startDragY = y;
    }

    this.onDrag = function (x, y) {

        this.left = this.left + x - this.startDragX;
        this.top = this.top + y - this.startDragY;
        this.startDragX = x;
        this.startDragY = y;


    }

    this.endDrag = function (event) {

    }

    this.inregion = function (x, y) {

        return ((x >= this.left - 5)
            && (x <= this.left + this.width + 5)
            && (y >= this.top - 5)
            && (y <= this.top + this.height + 5));

    }

    this.draw = function (context) {

        context.save();
        context.beginPath();
        context.lineWidth = 2;
        if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }

        else {
            context.strokeStyle = "#D0D7E2";
        }

        context.rect(this.left, this.top, this.width, this.height);
        context.stroke();
        /*    var LinerGradient = context.createLinearGradient(innerWidth, 0, innerWidth, innerWidth);
        LinerGradient.addColorStop(0, "#FDF900");
        LinerGradient.addColorStop(1, "#FECA00");
        context.fillStyle = LinerGradient;
        context.fill();*/


        context.closePath();


        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";
        context.fillStyle = "#000000";
        context.fillText(this.title, this.left + this.width / 2, this.top + this.height + 10, 500);






        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }


}



function activeStepOrg() {

    this.base = activeShape;
    this.base();
    delete this.base;
    this.type = "steporg";
    this.left = 0;
    this.top = 0;
    this.width = 20;
    this.height = 20;

    this.startDragX;
    this.startDragY;

    this.actionType = 2;
    this.refShapeA = []; //上方连接点连接线
    this.refShapeB; //下方连接点连接线
    this.title = "";
    this.dealmaxtime = 2; //办理时限
    this.needalldeal = false; //是否并行处理
    this.dealtype = 0; //0：相关职位人 1:全部职位人 ， 2：指定人
    this.paramID; //对应的参数ID
    this.paramValue; //对应的参数
    this.oper_argee = true; // true为 同意 可见
    this.oper_disagree = true; // true为 不同意 可见
    this.oper_save = true; // true为 保留意见 可见
    this.oper_check = true; // true为 签收 可见
    this.oper_change = true;  //true为委托可见
    this.oper_sub = false; //提交
    this.caneditfield = "";
    this.caneditfieldid = "";
    this.oper_delete = false; //作废
    this.note_employee; //指定知会人员
    this.note_employeeid;
    this.note_refQuarters; //指定知会上级职位
    this.note_refQuartersid;
    this.note_Quarters; //指定知会职位所有人员
    this.note_Quartersid;
    this.note_TableField;
    this.getInPoint = function () {
        return [{ "left": this.left - 2, "top": this.top + this.height / 2 - 15, "width": 5, "height": 20}];

    }

    this.getOutPoint = function () {
        return [{ "left": this.left + this.width, "top": this.top + this.height / 2 - 15, "width": 5, "height": 20}];

    }


    this.isinRect = function (rect, x, y) {

        if (rect == null) {
            return false;
        }

        for (var i = 0; i < rect.length; ++i) {
            var temp = rect[i];
            if (x >= temp["left"] && x <= temp["left"] + temp["width"]
    && y >= temp["top"] && y <= temp["top"] + temp["height"]) {

                return true;
            }
        }

        return false;
    }
    this.isInPointRect = function (x, y) {

        return this.isinRect(this.getInPoint(), x, y);

    }


    this.isInOutPointRect = function (x, y) {

        return this.isinRect(this.getOutPoint(), x, y);
    }

    this.setRefShape = function (x, y, shape)  //设置连接线
    {

        if (shape === this) {
            return;
        }

        if (this.isInPointRect(x, y) && shape.startRefShape != null) {
            this.refShapeA.push(shape);
            return true;
        }

        if (this.isInOutPointRect(x, y)) {
            this.refShapeB = shape;

            return true;
        }

        return false;
    }


    this.isClickInPoint = function (x, y) {
        return false;
        if (this.isInOutPointRect(x, y)) {
            return true;
        }

        if (this.isInPointRect(x, y)) {
            return true;
        }

        return false;
    }



    this.getRefPoint = function (lineshape) {
        var Rect = null;
        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (lineshape === this.refShapeA[i]) {
                Rect = this.getInPoint();
            }
        }
 



        if (lineshape === this.refShapeB) {
            Rect = this.getOutPoint();
        }

        if (Rect != null) {

            return { "x": Rect[0]["left"] + Rect[0]["width"] / 2, "y": Rect[0]["top"] + Rect[0]["height"] / 2 };
        }

        return null;
    }

    this.removeRefShap = function (lineshape) {

        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (this.refShapeA[i] === lineshape) {
                this.refShapeA.splice(i, 1);
                return;
            }

        }
        if (lineshape === this.refShapeB) {
            this.refShapeB = null;
        }

    }

    this.drawPoint = function (context) {

        var point = [];


      /*  var rect = this.getInPoint();
        if (rect != null) {
            for (var i = 0; i < rect.length; ++i) {
                point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
            }
        }*/
        {
            var rect = this.getOutPoint();
           
            if (rect != null) {

                for (var i = 0; i < rect.length; ++i) {
                    point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
                }

            }

        }


        if (point.length > 0) {

            this.drawOnePoint(point, context);
        }
    }

    this.startDrag = function (x, y) {

        this.startDragX = x;
        this.startDragY = y;
    }

    this.onDrag = function (x, y) {

        this.left = this.left + x - this.startDragX;
        this.top = this.top + y - this.startDragY;
        this.startDragX = x;
        this.startDragY = y;


    }

    this.endDrag = function (event) {

    }

    this.inregion = function (x, y) {

        return ((x >= this.left - 5)
            && (x <= this.left + this.width + 5)
            && (y >= this.top - 5)
            && (y <= this.top + this.height + 5));

    }

    this.draw = function (context) {

        context.save();
        context.beginPath();
        context.lineWidth = 2;
        if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }

        else {
            context.strokeStyle = "#D0D7E2";
        }

        context.rect(this.left, this.top, this.width, this.height);
        context.stroke();
        /*    var LinerGradient = context.createLinearGradient(innerWidth, 0, innerWidth, innerWidth);
        LinerGradient.addColorStop(0, "#FDF900");
        LinerGradient.addColorStop(1, "#FECA00");
        context.fillStyle = LinerGradient;
        context.fill();*/


        context.closePath();


        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";
        context.fillStyle = "#000000";
        context.fillText(this.title, this.left + this.width / 2, this.top + this.height + 15, 500);






        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }


}



function activeStepproduct() {

    this.base = activeShape;
    this.base();
    delete this.base;
    this.type = "steproduct";
    this.left = 0;
    this.top = 0;
    this.width = 20;
    this.height = 20;

    this.startDragX;
    this.startDragY;

    this.actionType = 2;
    this.refShapeA = []; //上方连接点连接线
    this.refShapeB; //下方连接点连接线
    this.title = "";
    this.dealmaxtime = 2; //办理时限
    this.needalldeal = false; //是否并行处理
    this.dealtype = 0; //0：相关职位人 1:全部职位人 ， 2：指定人
    this.paramID; //对应的参数ID
    this.paramValue; //对应的参数
    this.oper_argee = true; // true为 同意 可见
    this.oper_disagree = true; // true为 不同意 可见
    this.oper_save = true; // true为 保留意见 可见
    this.oper_check = true; // true为 签收 可见
    this.oper_change = true;  //true为委托可见
    this.oper_sub = false; //提交
    this.caneditfield = "";
    this.caneditfieldid = "";
    this.oper_delete = false; //作废
    this.note_employee; //指定知会人员
    this.note_employeeid;
    this.note_refQuarters; //指定知会上级职位
    this.note_refQuartersid;
    this.note_Quarters; //指定知会职位所有人员
    this.note_Quartersid;
    this.note_TableField;
    this.getInPoint = function () {
        return [{ "left": this.left - 5, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10 }];

    }

    this.getOutPoint = function () {
        return [{ "left": this.left + this.width, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10 }];

    }


    this.isinRect = function (rect, x, y) {

        if (rect == null) {
            return false;
        }

        for (var i = 0; i < rect.length; ++i) {
            var temp = rect[i];
            if (x >= temp["left"] && x <= temp["left"] + temp["width"]
    && y >= temp["top"] && y <= temp["top"] + temp["height"]) {

                return true;
            }
        }

        return false;
    }
    this.isInPointRect = function (x, y) {

        return this.isinRect(this.getInPoint(), x, y);

    }


    this.isInOutPointRect = function (x, y) {

        return this.isinRect(this.getOutPoint(), x, y);
    }

    this.setRefShape = function (x, y, shape)  //设置连接线
    {

        if (shape === this) {
            return;
        }

        if (this.isInPointRect(x, y) && shape.startRefShape != null) {
            this.refShapeA.push(shape);
            return true;
        }

        if (this.isInOutPointRect(x, y)) {
            this.refShapeB = shape;

            return true;
        }

        return false;
    }


    this.isClickInPoint = function (x, y) {
        return false;
        if (this.isInOutPointRect(x, y)) {
            return true;
        }

        if (this.isInPointRect(x, y)) {
            return true;
        }

        return false;
    }



    this.getRefPoint = function (lineshape) {
        var Rect = null;
        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (lineshape === this.refShapeA[i]) {
                Rect = this.getInPoint();
            }
        }




        if (lineshape === this.refShapeB) {
            Rect = this.getOutPoint();
        }

        if (Rect != null) {

            return { "x": Rect[0]["left"] + Rect[0]["width"] / 2, "y": Rect[0]["top"] + Rect[0]["height"] / 2 };
        }

        return null;
    }

    this.removeRefShap = function (lineshape) {

        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (this.refShapeA[i] === lineshape) {
                this.refShapeA.splice(i, 1);
                return;
            }

        }
        if (lineshape === this.refShapeB) {
            this.refShapeB = null;
        }

    }

    this.drawPoint = function (context) {

        var point = [];


        var rect = this.getInPoint();
          if (rect != null) {
              for (var i = 0; i < rect.length; ++i) {
                  point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
              }
          }
         /* if (this.refShapeB == null) {
            var rect = this.getOutPoint();
            if (rect != null) {

                for (var i = 0; i < rect.length; ++i) {
                    point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
                }

            }

        }*/


        if (point.length > 0) {

            this.drawOnePoint(point, context);
        }
    }

    this.startDrag = function (x, y) {

        this.startDragX = x;
        this.startDragY = y;
    }

    this.onDrag = function (x, y) {

        this.left = this.left + x - this.startDragX;
        this.top = this.top + y - this.startDragY;
        this.startDragX = x;
        this.startDragY = y;


    }

    this.endDrag = function (event) {

    }

    this.inregion = function (x, y) {

        return ((x >= this.left - 5)
            && (x <= this.left + this.width + 5)
            && (y >= this.top - 5)
            && (y <= this.top + this.height + 5));

    }

    this.draw = function (context) {

        context.save();
        context.beginPath();
        context.lineWidth = 2;
        if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }

        else {
            context.strokeStyle = "#D0D7E2";
        }

        context.rect(this.left, this.top, this.width, this.height);
        context.stroke();
        /*    var LinerGradient = context.createLinearGradient(innerWidth, 0, innerWidth, innerWidth);
        LinerGradient.addColorStop(0, "#FDF900");
        LinerGradient.addColorStop(1, "#FECA00");
        context.fillStyle = LinerGradient;
        context.fill();*/


        context.closePath();


        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";
        context.fillStyle = "#000000";
        context.fillText(this.title, this.left + this.width / 2, this.top + this.height - 10, 500);






        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }


}





function activeRect() {

    this.base = activeShape;
    this.base();
    delete this.base;
    this.type = "action";
    this.left = 0;
    this.top = 0;
    this.width = 40;
    this.height = 40;

    this.startDragX;
    this.startDragY;
    this.note_CreaterEmployee = true;
    this.actionType = 1;
    this.refShapeA = []; //上方连接点连接线
    this.refShapeB; //下方连接点连接线
    this.title = ""+getLanguage("auto_1207")+"";
    this.dealmaxtime = 2; //办理时限
    this.needalldeal = false; //是否并行处理
    this.dealtype = 0; //0：相关职位人 1:全部职位人 ， 2：指定人
    this.paramID=""; //对应的参数ID
    this.paramValue=""; //对应的参数
    this.oper_argee = true; // true为 同意 可见
    this.oper_disagree = true; // true为 不同意 可见
    this.oper_save=true; // true为 保留意见 可见
    this.oper_check = true; // true为 签收 可见
    this.oper_change = true;  //true为委托可见
    this.oper_sub = false;//提交
    this.caneditfield = "";
    this.caneditfieldid = "";
    this.oper_delete = false;//作废
    this.note_employee; //指定知会人员
    this.note_employeeid;
    this.note_refQuarters; //指定知会上级职位
    this.note_refQuartersid;
    this.note_Quarters; //指定知会职位所有人员
    this.note_Quartersid;
    this.note_TableField;
    this.getInPoint = function () {
        return [{ "left": this.left + this.width / 2 - 5, "top": this.top - 5, "width": 10, "height": 5}];
    }

    this.getOutPoint = function () {
        return [{ "left": this.left + this.width / 2 - 5, "top": this.top + this.height, "width": 10, "height": 5}];
    }


    this.isinRect = function (rect, x, y) {

        if (rect == null) {
            return false;
        }

        for (var i = 0; i < rect.length; ++i) {
            var temp = rect[i];
            if (x >= temp["left"] && x <= temp["left"] + temp["width"]
    && y >= temp["top"] && y <= temp["top"] + temp["height"]) {

                return true;
            }
        }

        return false;
    }
    this.isInPointRect = function (x, y) {

        return this.isinRect(this.getInPoint(), x, y);

    }


    this.isInOutPointRect = function (x, y) {

        return this.isinRect(this.getOutPoint(), x, y);
    }

    this.setRefShape = function (x, y, shape)  //设置连接线
    {

        if (shape === this) {
            return;
        }

        if (this.isInPointRect(x, y) && shape.startRefShape != null) {
            this.refShapeA.push(shape);
            return true;
        }

        if (this.isInOutPointRect(x, y)) {
            this.refShapeB = shape;

            return true;
        }

        return false;
    }


    this.isClickInPoint = function (x, y) {

        if (this.isInOutPointRect(x, y)) {
            return true;
        }

        if (this.isInPointRect(x, y)) {
            return true;
        }

        return false;
    }



    this.getRefPoint = function (lineshape) {
        var Rect = null;
        for (var i = 0; i < this.refShapeA.length; ++i) {
            if (lineshape === this.refShapeA[i]) {
                Rect = this.getInPoint();
            }
        }
        if (lineshape === this.refShapeB) {
            Rect = this.getOutPoint();
        }

        if (Rect != null) {

            return { "x": Rect[0]["left"] + Rect[0]["width"] / 2, "y": Rect[0]["top"] + Rect[0]["height"] / 2 };
        }

        return null;
    }

    this.removeRefShap = function (lineshape) {
         
        for (var i = 0; i < this.refShapeA.length; ++i) {
           
            if (this.refShapeA[i] === lineshape) {

              
                return;
            }

        }
        if (lineshape === this.refShapeB) {
            this.refShapeB = null;
        }

    }

    this.drawPoint = function (context) {

        var point = [];


        var rect = this.getInPoint();
        if (rect != null) {
            for (var i = 0; i < rect.length; ++i) {
                point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
            }
        }
        if (this.refShapeB == null) {
            var rect = this.getOutPoint();
            if (rect != null) {

                for (var i = 0; i < rect.length; ++i) {
                    point.push([rect[i]["left"], rect[i]["top"], rect[i]["width"], rect[i]["height"]]);
                }

            }

        }


        if (point.length > 0) {

            this.drawOnePoint(point, context);
        }
    }

    this.startDrag = function (x, y) {

        this.startDragX = x;
        this.startDragY = y;
    }

    this.onDrag = function (x, y) {

        this.left = this.left + x - this.startDragX;
        this.top = this.top + y - this.startDragY;
        this.startDragX = x;
        this.startDragY = y;


    }

    this.endDrag = function (event) {

    }

    this.inregion = function (x, y) {

        return ((x >= this.left - 5)
            && (x <= this.left + this.width + 5)
            && (y >= this.top - 5)
            && (y <= this.top + this.height + 5));

    }

    this.draw = function (context) {

        context.save();
        context.beginPath();
        
        var left = this.left + 5;
        var top = this.top + 5;
        // 审批是1 制单是0
        if(this.actionType === 1){        	
        	context.drawImage(approveImg, left, top, 30, 30);
        }else{
        	context.drawImage(formImg, left, top , 30, 30);
        }
        context.lineWidth = 2;

        if (this.bselect) {
            context.strokeStyle = this.selectStrokeStyle;
        } else if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }else {
            context.strokeStyle = "#FECA00";
        }
        context.rect(this.left, this.top, this.width, this.height);
        context.stroke();
        context.closePath();
 
        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";

        context.fillText(this.title, this.left + this.width / 2, this.top + this.height + 15, 500);

        context.beginPath();
        context.strokeStyle = "#E4C122";

        context.translate(this.left + this.width / 2, this.top + 20);
       
          
        var innerWidth = 30;
        // context.rect(-1 * innerWidth / 2, 0, innerWidth, innerWidth);
        context.closePath();
       
        /*
        var LinerGradient = context.createLinearGradient(innerWidth, 0, innerWidth, innerWidth);
        LinerGradient.addColorStop(0, "#FDF900");
        LinerGradient.addColorStop(1, "#FECA00");
        context.fillStyle = LinerGradient;
        context.fill();
        context.stroke();*/
       
        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }


}

 
function activestart() {

    this.base = activeRect;
    this.base();
    delete this.base;

    this.pointB; //指向下方连接点

    this.refShapeB; //下方连接点连接线
    this.type = "start";
    this.title = ""+getLanguage("auto_1615")+"";
    //获取输入点区域,每个对象有6个输入点,上方,左,右两侧各两个



    this.getInPoint = function () {
        return null;
    }


    this.draw = function (context) {

        context.save();
        context.beginPath();
        context.lineWidth = 2;

        if (this.bselect) {

            context.strokeStyle = this.selectStrokeStyle;
        }


       else if (this.bmouseOver) {
            context.strokeStyle = this.moveoverStrokeStyle;
        }

        else {
            context.strokeStyle = "#00a2ca";
        }

        context.rect(this.left, this.top, this.width, this.height);

        
    	 var left = this.left + 5;
         var top = this.top + 5;
    	context.drawImage(startImg, left, top , 30, 30);
        context.stroke();
        context.closePath();
        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";
        context.fillText(this.title, this.left + this.width / 2, this.top + this.height+15, 100);
        context.beginPath();

         //context.arc(this.left + this.width / 2, this.top + this.height / 2 - 5, 20, 0, Math.PI * 2);
        context.closePath();
        context.restore();

        /*var LinerGradient = context.createLinearGradient(this.left + this.width / 2, this.top + this.height / 2 - 5 + 20, this.left + this.width / 2, this.top + this.height / 2 - 5 - 20);
        LinerGradient.addColorStop(0, "#728A23");
        LinerGradient.addColorStop(1, "#a1C715");
        context.fillStyle = LinerGradient;
        context.fill();*/
       
       

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }

}
function activedelete() {

    this.base = activeRect;
    this.base();
    delete this.base;





    this.title = ""+getLanguage("delete")+"";
    this.type = "delete";


    this.getOutPoint = function () {
        return null;
    }




    this.draw = function (context) {

        context.save();
        context.beginPath();
        
        var left = this.left + 5;
        var top = this.top + 5;
   	    context.drawImage(invalidImg, left, top , 30, 30);
   	    
        context.lineWidth = 2;
        if (this.bselect) {

            context.strokeStyle = this.selectStrokeStyle;
        }


        else 
        if (this.bmouseOver) {
            context.strokeStyle = this.moveoverStrokeStyle;
        }

        else {
            context.strokeStyle = "red";
        }

        context.rect(this.left, this.top, this.width, this.height);


        context.stroke();
        context.closePath();

        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";

        context.fillText(this.title, this.left + this.width / 2, this.top + this.height+15, 500);
        context.beginPath();
         


         context.arc(this.left + this.width / 2, this.top + this.height / 2 - 5, 20, 0, Math.PI * 2);
        context.closePath();

        /*   var LinerGradient = context.createLinearGradient(this.left + this.width / 2, this.top + this.height / 2 - 5 + 20, this.left + this.width / 2, this.top + this.height / 2 - 5 - 20);
         LinerGradient.addColorStop(0, "#880015");
          LinerGradient.addColorStop(1, "#FF0000");
           context.fillStyle = LinerGradient;
         context.fill();*/




        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }

}


function activeend() {

    this.base = activeRect;
    this.base();
    delete this.base;





    this.title = "end";
    this.type = "end";


   // this.getOutPoint = function () {
    //    return null;
   // }




    this.draw = function (context) {

        context.save();
        context.beginPath();
        context.lineWidth = 2;

        if (this.bselect) {

            context.strokeStyle = this.selectStrokeStyle;
        }


        else
        if (this.bmouseOver) {
            context.strokeStyle = this.moveoverStrokeStyle;
        }

        else {
            context.strokeStyle = "#707070";
        }

        context.rect(this.left, this.top, this.width, this.height);


        context.stroke();
        context.closePath();

        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";

   	    var left = this.left + 5;
        var top = this.top + 5;
   	    context.drawImage(endImg, left, top , 30, 30);
        context.fillText(this.title, this.left + this.width / 2, this.top + this.height + 15, 500);
        context.beginPath();



        // context.arc(this.left + this.width / 2, this.top + this.height / 2 - 5, 20, 0, Math.PI * 2);
        context.closePath();

       /* var LinerGradient = context.createLinearGradient(this.left + this.width / 2, this.top + this.height / 2 - 5 + 20, this.left + this.width / 2, this.top + this.height / 2 - 5 - 20);
        LinerGradient.addColorStop(0, "#3E3E3E");
        LinerGradient.addColorStop(1, "#7B7B7B");
        context.fillStyle = LinerGradient;
        context.fill();*/
        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }

}


function activeDecision() {

    this.base = activeRect;
    this.base();
    delete this.base;



    this.startDragX;
    this.startDragY;
    this.type = "decision";

    this.refTrueTitle = ""+getLanguage("auto_1692")+"";
    this.refFalseTitle = ""+getLanguage("auto_1693")+"";
    this.falseisnopass = true; //假表式驳回
    this.refShapeT; //True连接点连接线
    this.refShapeF; //False连接点连接线
    this.title = ""+getLanguage("auto_2634")+"";

    this.TrueRule="";


    this.getOutPoint = function () {

        return [{ "left": this.left - 5, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10 },
        { "left": this.left + this.width, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10 }
        ];
    }




    this.getTPoint = function () {
        return [{ "left": this.left - 5, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10}];
    }
    this.getFPoint = function () {
        return [{ "left": this.left + this.width, "top": this.top + this.height / 2 - 5, "width": 5, "height": 10}];
    }

    this.isInTPointRect = function (x, y) {
        return this.isinRect(this.getTPoint(), x, y);
    }

    this.isInFPointRect = function (x, y) {
        return this.isinRect(this.getFPoint(), x, y);
    }


    this.setRefShape = function (x, y, shape)  //设置连接线
    {
        if (shape.startRefShape === this) {
            return;
        }

        if (this.isInTPointRect(x, y)) {
            this.refShapeT = shape;

            return true;
        }

        if (this.isInFPointRect(x, y)) {
            this.refShapeF = shape;

            return true;
        }

        if (this.isInPointRect(x, y)) {

            this.refShapeA.push(shape);
            return true;
        }


        return false;
    }





    this.getRefPoint = function (lineshape) {
        var rect = null;
        if (lineshape === this.refShapeT) {

            rect = this.getTPoint();

        }
        else if (lineshape === this.refShapeF) {

            rect = this.getFPoint();
        }


        for (var i = 0; i < this.refShapeA.length; ++i) {

            if (this.refShapeA[i] === lineshape) {
                rect = this.getInPoint();
            }

        }
      
     if(rect != null){
	       return { "x": rect[0]["left"] + rect[0]["width"] / 2, "y": rect[0]["top"] + rect[0]["height"] / 2 };
      } 
	  
     return null;        

    }
    this.removeRefShap = function (lineshape) {
        if (lineshape === this.refShapeT) {
            this.refShapeT = null;
        }

        else if (lineshape === this.refShapeF) {
            this.refShapeF = null;
        }

        if (this.refShapeA != null) {
            for (var i = 0; i < this.refShapeA.length; ++i) {
                if (this.refShapeA[i] === lineshape) {
                    this.refShapeA.splice(i, 1);


                }

            }
        }





    }






    this.draw = function (context) {
        context.save();
        context.beginPath();
        // 决策
        var left = this.left + 5;
        var top = this.top + 5;
        context.drawImage(decisionImg, left, top, 30, 30);
        
        context.lineWidth = 2;
        if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }

        else {
            context.strokeStyle = "#00a2ca";
        }

        context.rect(this.left, this.top, this.width, this.height);


        context.stroke();
        context.closePath();

        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";

        context.fillText(this.title, this.left + this.width / 2, this.top + this.height + 15, 500);
        context.textAlign = "right";

        context.fillText(this.refTrueTitle, this.left - 5, this.top + this.height / 2 - 10, 500);
        context.textAlign = "left";
        context.fillText(this.refFalseTitle, this.left + this.width + 5, this.top + this.height / 2 -10, 500);
       /* context.beginPath();
        context.strokeStyle = "#E4C122";

        context.translate(this.left + this.width / 2, this.top + 10);
        context.rotate(Math.PI / 4);
        var innerWidth = 30;

        context.rect(0, 0, innerWidth, innerWidth);
        context.closePath();*/

       /* var LinerGradient = context.createLinearGradient(innerWidth, 0, innerWidth, innerWidth);
        LinerGradient.addColorStop(0, "#FDF900");
        LinerGradient.addColorStop(1, "#FECA00");
        context.fillStyle = LinerGradient;
        context.fill();
        context.stroke();*/

        context.restore();

        if (this.bmouseOver) {
            this.drawPoint(context);
        }
    }

}
function activeline() {

    this.base = activeShape;
    this.base();
    delete this.base;

    this.rule = "";//规则

    this.dragpointX = null;
    this.dragpointY = null;
    this.dragpointindex = null;
    this.bdragLink = false;

    this.endX;
    this.endY;
    this.pointAry = []; //线转折点;
    this.startRefShape = null;
    this.endRefShape = null;
    this.bdrag = false;
    this.title = "";
    this.type = "line";

    this.setStartRefShape = function (shape) {
        this.startRefShape = shape;
    }

    this.setEndRefShape = function (shape) {
        this.endRefShape = shape;
    }

    this.setEnd = function (shape) {
        this.endRefShape = shape;
    }

    this.isInline = function (startPoint, endPoint, x, y) {



        var minX = startPoint["x"] < endPoint["x"] ? startPoint["x"] : endPoint["x"];
        var minY = startPoint["y"] < endPoint["y"] ? startPoint["y"] : endPoint["y"];

        var maxX = startPoint["x"] > endPoint["x"] ? startPoint["x"] : endPoint["x"];
        var maxY = startPoint["y"] > endPoint["y"] ? startPoint["y"] : endPoint["y"];


        if (x >= minX && x <= maxX && y >= minY && y <= maxY) {

            var X1 = startPoint["x"] - endPoint["x"];
            var Y1 = startPoint["y"] - endPoint["y"];
            var X = x - endPoint["x"];
            var Y = y - endPoint["y"];


            return (Math.abs(Y1 * X - X1 * Y) / Math.sqrt(Y1 * Y1 + X1 * X1)) < 10;
        }


        return false;


    }

    this.startDrag = function (x, y) {

        this.bdrag = true;
        this.dragpointX = x;
        this.dragpointY = y;

        if (this.pointAry.length == 0) {
            this.dragpointindex = -1;
        }
        else {

            this.dragpointindex = this.isinlineLinkPoint(x, y);
            if (this.dragpointindex != null) {
                this.bdragLink = true;
                return;
            }

            var startPoint = this.startRefShape.getRefPoint(this);
            var endPoint = this.pointAry[0];

            if (this.isInline(startPoint, endPoint, x, y)) {
                this.dragpointindex = -1;
                return;
            }


            for (var i = 1; i < this.pointAry.length; ++i) {
                startPoint = this.pointAry[i - 1];
                endPoint = this.pointAry[i];

                if (this.isInline(startPoint, endPoint, x, y)) {
                    this.dragpointindex = i - 1;
                    return;
                }
            }



            var startPoint = this.pointAry[this.pointAry.length - 1];
            var endPoint = this.endRefShape.getRefPoint(this);

            if (this.isInline(startPoint, endPoint, x, y)) {
                this.dragpointindex = this.pointAry.length;
                return;
            }

        }

    }

    this.onDrag = function (x, y) {

        if (this.bdragLink) {
            this.pointAry[this.dragpointindex]["x"] = x;
            this.pointAry[this.dragpointindex]["y"] = y;
        }

        this.dragpointX = x;
        this.dragpointY = y;

    }

    this.endDrag = function (event) {



        var tempPoint = [];

        if (this.endRefShape != null) {
            var binsert = false;

            if (this.dragpointindex == -1) {
                tempPoint.push({ "x": this.dragpointX, "y": this.dragpointY });
                binsert = true;
            }
            for (var i = 0; i < this.pointAry.length; ++i) {
                tempPoint.push(this.pointAry[i]);
                if (i == this.dragpointindex) {

                    tempPoint.push({ "x": this.dragpointX, "y": this.dragpointY });

                    binsert = true;
                }

            }

            if (!binsert) {
                tempPoint.push({ "x": this.dragpointX, "y": this.dragpointY });
            }

            this.pointAry = tempPoint;
        }
        this.dragpointX = null;
        this.dragpointY = null;
        this.dragpointindex = null;
        this.bdragLink = false;
        this.bdrag = false;


    }

    this.getTranslatePoint = function (endPoint, startPoint) {
        var d = Math.pow(Math.pow((endPoint["x"] - startPoint["x"]), 2) + Math.pow((endPoint["y"] - startPoint["y"]), 2), 0.5);

        var NewX = endPoint["x"] - 10 * Math.abs(endPoint["x"] - startPoint["x"]) / d;
        var NewY = endPoint["y"] - 10 * Math.abs(endPoint["y"] - startPoint["y"]) / d;

        return { "x": NewX, "y": NewY };
    }

    this.isPointInLine = function (x, y) {
        if (this.pointAry.length > 0) {

            var startPoint = this.startRefShape.getRefPoint(this);

            var endPoint = this.pointAry[0];

            if (this.isInline(startPoint, endPoint, x, y)) {

                return true;
            }


            for (var i = 1; i < this.pointAry.length; ++i) {
                startPoint = this.pointAry[i - 1];
                endPoint = this.pointAry[i];

                if (this.isInline(startPoint, endPoint, x, y)) {

                    return true;
                }
            }



            var startPoint = this.pointAry[this.pointAry.length - 1];
            var endPoint = this.endRefShape.getRefPoint(this);

            if (this.isInline(startPoint, endPoint, x, y)) {

                return true;
            }

        }
        else {
            var startPoint = this.startRefShape.getRefPoint(this);
            var endPoint = this.endRefShape.getRefPoint(this);

            if(startPoint == null){
            	return false;
            }
            
            if (this.isInline(startPoint, endPoint, x, y)) {

                return true;
            }
        }


        return false;
    }

    this.getLinkRectWidth = function () {
        return 8;
    }

    this.ondbclick = function (x, y) {

        var index = this.isinlineLinkPoint(x, y);

        if (index != null) {

            this.pointAry.splice(index, 1);
        }
    }


    this.isinlineLinkPoint = function (x, y) {

        for (var i = 0; i < this.pointAry.length; ++i) {

            if (x >= this.pointAry[i]["x"] - this.getLinkRectWidth() / 2 && x <= this.pointAry[i]["x"] + this.getLinkRectWidth() / 2 &&
                y >= this.pointAry[i]["y"] - this.getLinkRectWidth() / 2 && y <= this.pointAry[i]["y"] + this.getLinkRectWidth() / 2) {
                return i;
            }



        }

        return null;

    }

    this.inregion = function (x, y) {

        if (this.endRefShape == null) {
            return false;
        }
        //判断是否在转折点上
        if (this.isinlineLinkPoint(x, y) != null) {
            return true;
        }

        //判断是否在线上
        if (this.isPointInLine(x, y)) {
            return true;
        }

        return false;
    }

    this.drawlinkpoint = function (context) {

        context.save();

        context.strokeStyle = "#D0D7E2";
        context.fillStyle = "#E9ECEE";


        for (var i = 0; i < this.pointAry.length; ++i) {

            context.beginPath();
            context.rect(this.pointAry[i]["x"] - this.getLinkRectWidth() / 2, this.pointAry[i]["y"] - this.getLinkRectWidth() / 2, this.getLinkRectWidth(), this.getLinkRectWidth());
            context.closePath();
            context.fill();
            context.stroke();
        }

        context.restore();
    }

    this.draw = function (context) {


        context.save();
        if (this.bmouseOver) {
            context.strokeStyle = "#E5C365";
        }
        else {
            context.strokeStyle = "#D0D7E2";
        }

         
        var startPoint = this.startRefShape.getRefPoint(this);

        if (startPoint == null) {
            return;
        }


      



        context.lineWidth = 2;
        var endPoint = {};
        if (this.endRefShape != null) {


            endPoint = this.endRefShape.getRefPoint(this);
        }
        else {

            endPoint["x"] = this.dragpointX;
            endPoint["y"] = this.dragpointY;
        }

        context.moveTo(startPoint["x"], startPoint["y"]);



       // context.font = "12px sans-serif";
       // context.textAlign = "center";
     // context.textBaseline = "middle";

     //   context.fillText(this.title, (startPoint["x"] + endPoint["x"]) / 2-10,( startPoint["y"] + endPoint["y"])/2-10, 500);


        if (this.bdrag && this.endRefShape != null && !this.bdragLink) {
            var bdrawdragpoint = false;

            if (this.dragpointindex == -1) {
                context.lineTo(this.dragpointX, this.dragpointY);
                bdrawdragpoint = true;
            }

            for (var i = 0; i < this.pointAry.length; ++i) {

                context.lineTo(this.pointAry[i]["x"], this.pointAry[i]["y"]);

                if (this.dragpointindex == i) {
                    context.lineTo(this.dragpointX, this.dragpointY);
                    bdrawdragpoint = true;
                }

            }


            if (!bdrawdragpoint) {
                context.lineTo(this.dragpointX, this.dragpointY);
            }


        }
        else {
            for (var i = 0; i < this.pointAry.length; ++i) {

                context.lineTo(this.pointAry[i]["x"], this.pointAry[i]["y"]);
            }


        }

        context.lineTo(endPoint["x"], endPoint["y"]);

        if (this.pointAry.length > 0) {
            startPoint = this.pointAry[this.pointAry.length - 1];
        }
        context.stroke();



        context.font = "12px sans-serif";
        context.textAlign = "center";
        context.textBaseline = "middle";

        context.fillText(this.title, (endPoint["x"] + startPoint["x"]) / 2, (endPoint["y"] + startPoint["y"]) / 2, 100);

        context.translate(endPoint["x"], endPoint["y"]);

        var rotateAngle = Math.atan((endPoint["y"] - startPoint["y"]) / (endPoint["x"] - startPoint["x"]));
        context.rotate(rotateAngle);

        context.beginPath();

        if ((endPoint["y"] - startPoint["y"] <= 0 &&
            endPoint["x"] - startPoint["x"] >= 0)
            ||
            (endPoint["y"] - startPoint["y"] >= 0 &&
            endPoint["x"] - startPoint["x"] >= 0)) {
            context.moveTo(-10, 0);
            context.lineTo(-10, -5);
            context.lineTo(0, 0);
            context.lineTo(-10, 5);
        }
        else {
            context.moveTo(10, 0);
            context.lineTo(10, -5);
            context.lineTo(0, 0);
            context.lineTo(10, 5);

        }
        context.fillStyle = "#AAAAAA";
        context.fill();
        context.restore();

        if (this.bmouseOver) {
            this.drawlinkpoint(context);
        }

    }

}

function Msg(option) {

    this.clearShape = function () {
        this.shap = [];
        this.draw();
    }
    this.canvas = document.getElementById(option["canvasid"]);

    this.context = this.canvas.getContext("2d");
    this.bmousedown = false;
    this.bstartdrag = false;
    this.currentDragShap = null;
    this.dragrefline = false;  //是否在创建图形对象间连接线

    this.removeShape = function (obj) {
        if (obj == null) {
            return;
        }

        for (var i = 0; i < this.shap.length; ++i) {
           
            if (this.shap[i] === obj) {

                if (this.shap[i].type == "line") {

                    if (this.shap[i].startRefShape != null) {

                        this.shap[i].startRefShape.removeRefShap(this.shap[i]);
                    }
                    if (this.shap[i].endRefShape != null) {

                        this.shap[i].endRefShape.removeRefShap(this.shap[i]);
                    }

                    this.shap.splice(i, 1);

                }


                else 
                if (this.shap[i].type == "action" ||
                this.shap[i].type == "step" ||
               
                this.shap[i].type == "delete"
                ) {

                    var temp = this.shap[i];

                    this.shap.splice(i, 1);
                    if (temp.refShapeA != null) {
                        for (var j = 0; j < temp.refShapeA.length; ++j) {
                            this.removeShape(temp.refShapeA[j]);
                        }
                    }

                    this.removeShape(temp.refShapeB);

                }

                else
                    if ( 
                this.shap[i].type == "productstep" 
                ) {

                        var temp = this.shap[i];

                        this.shap.splice(i, 1);
                        if (temp.refShapeA != null) {
                            for (var j = 0; j < temp.refShapeA.length; ++j) {
                                this.removeShape(temp.refShapeA[j]);
                            }
                        }
                        if (temp.refShapeB != null) {
                            for (var j = 0; j < temp.refShapeB.length; ++j) {
                                this.removeShape(temp.refShapeB[j]);
                            }
                        }
                       

                    }

                else if (this.shap[i].type == "decision") {
                    var temp = this.shap[i];
                    this.shap.splice(i, 1);
                    if (temp.refShapeA != null) {
                        for (var j = 0; j < temp.refShapeA.length; ++j) {
                            this.removeShape(temp.refShapeA[j]);
                        }
                    }
                    this.removeShape(temp.refShapeT);
                    this.removeShape(temp.refShapeF);
                }
                else {

                    return;
                }

                break;
            }
        }



        this.draw();
    }



    this.getCanvasPos = function () {

        var obj = this.canvas;
        var top = 0;
        var left = 0;


        while (obj.tagName != "BODY") {
            top += obj.offsetTop;
            left += obj.offsetLeft;
            obj = obj.offsetParent;
        }

        return { "top": top - this.canvas.parentNode.scrollTop, "left": left - this.canvas.parentNode.scrollLeft };
    }

    this.onmousemouseup = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        if (this.bstartdrag && this.bmousedown) {
            if (this.currentDragShap != null) {
                if (this.dragrefline) {
                    var bsetEndPointSuccess = false;
                    var Shape = this.findShapByPoint(x, y);
                    if (Shape != null)   //如果点击对图形对象上，查看是否点击在连接点上
                    {

                        if (Shape.isClickInPoint(x, y)) //点击在连接点上
                        {

                            if (Shape.setRefShape(x, y, this.currentDragShap)) {
                                this.currentDragShap.endDrag();
                                this.currentDragShap.setEndRefShape(Shape);
                                bsetEndPointSuccess = true;
                            }

                        }

                    }
                    if (!bsetEndPointSuccess) {
                        this.currentDragShap.startRefShape.removeRefShap(this.currentDragShap);
                        this.removeShape(this.currentDragShap);

                    }
                    this.currentDragShap = null;
                }
                else {
                    this.currentDragShap.endDrag();
                    this.currentDragShap = null;
                }
            }
        }
        else {
            if (this.currentDragShap != null) {
                if (this.currentDragShap.type == "line") {
                    if (this.currentDragShap.startRefShape == null ||
                        this.currentDragShap.endRefShape == null) {

                        this.currentDragShap.startRefShape.removeRefShap(this.currentDragShap);
                        this.removeShape(this.currentDragShap);
                    }
                }


            }

        }



        this.dragrefline = false;
        this.bstartdrag = false;
        this.bmousedown = false;
        this.draw();
    };


    this.onmousedown = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        this.currentDragShap = this.findShapByPoint(x, y);


        if (this.currentDragShap != null)   //如果点击对图形对象上，查看是否点击在连接点上
        {

            if (this.currentDragShap.isClickInPoint(x, y)) //点击在连接点上
            {
                var line = new activeline();
                this.currentDragShap.setRefShape(x, y, line);

                line.setStartRefShape(this.currentDragShap);
                this.shap.push(line);
                this.currentDragShap = line;
                this.dragrefline = true;
            }

        }


        this.bmousedown = true;
        this.bstartdrag = false;

    };

    this.clearMouseOverState = function () {
        for (var i = this.shap.length - 1; i >= 0; --i) {
            this.shap[i].onmouseOver();

        }

    }

    this.findShapByPoint = function (x, y) {
        for (var i = this.shap.length - 1; i >= 0; --i) {

            if (this.shap[i].inregion(x, y)) {
                return this.shap[i];
            }
        }

        return null;
    }



    this.onmousemove = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        //var x = event.pageX  -  this.canvas.offsetLeft;
        //var y = event.pageY -this.canvas.offsetTop; 

        if (this.bmousedown && !this.bstartdrag) {
            if (this.currentDragShap != null) {
                this.currentDragShap.startDrag(x, y);

                this.bstartdrag = true;
            }
        }
        else if (this.bmousedown && this.bstartdrag) {
            this.currentDragShap.onDrag(x, y);

        }


        this.clearMouseOverState();

        var curOverShap = this.findShapByPoint(x, y);

        if (curOverShap != null) {
            curOverShap.onmouseIn();
        }


        this.draw();
    };

    this.draw = function () {


        this.context.clearRect(0, 0, $(this.canvas).attr("width"), $(this.canvas).attr("height"));
        for (var i = 0; i < this.shap.length; ++i) {
            this.shap[i].draw(this.context);
        }
    }




    this.ondbclick = function (event) {
        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        // var x = event.pageX  -  this.canvas.offsetLeft;
        // var y = event.pageY -this.canvas.offsetTop; 

        this.currentDragShap = this.findShapByPoint(x, y);


        if (this.currentDragShap != null)   //如果点击对图形对象上，查看是否点击在连接点上
        {
            this.currentDragShap.ondbclick(x, y);
            this.draw(this.context);
        }

    }

    var listener = this;
    this.canvas.addEventListener("mousedown", function (event) { listener.onmousedown(event); });
    this.canvas.addEventListener("mousemove", function (event) { listener.onmousemove(event); });
    this.canvas.addEventListener("mouseup", function (event) { listener.onmousemouseup(event); });
    this.canvas.addEventListener("dblclick", function (event) { listener.ondbclick(event); });

    this.addShape = function (obj) {
        this.shap.push(obj);
        this.draw();
    }

    this.shap = [];
}



 
function BusinessMsg(option) {

    this.clearShape = function () {
        this.shap = [];
        this.draw();
    }
    this.canvas = document.getElementById(option["canvasid"]);

    this.context = this.canvas.getContext("2d");
    this.bmousedown = false;
    this.bstartdrag = false;
    this.currentDragShap = null;
    this.dragrefline = false;  //是否在创建图形对象间连接线

    this.removeShape = function (obj) {
        if (obj == null) {
            return;
        }
        for (var i = 0; i < this.shap.length; ++i) {
            if (this.shap[i] === obj) {
                if (this.shap[i].type == "line") {
                    if (this.shap[i].startRefShape != null) {
                        this.shap[i].startRefShape.removeRefShap(this.shap[i]);
                    }
                    if (this.shap[i].endRefShape != null) {
                        this.shap[i].endRefShape.removeRefShap(this.shap[i]);
                    }
                    this.shap.splice(i, 1);
                }
                else if (this.shap[i].type == "businessStep") {
                    var temp = this.shap[i];
                    this.shap.splice(i, 1);


                    if (temp.refShapeA != null) {
                        for (var j = 0; j < temp.refShapeA.length; ++j) {
                            this.removeShape(temp.refShapeA[j]);
                        }
                    }
                    if (temp.refShapeB != null) {
                        for (var j = 0; j < temp.refShapeB.length; ++j) {
                            this.removeShape(temp.refShapeB[j]);
                        }
                    }

                }
                else if (this.shap[i].type == "action" ||
                this.shap[i].type == "step" ||
                this.shap[i].type == "delete"  
                ) {

                    var temp = this.shap[i];
                    this.shap.splice(i, 1);
                    if (temp.refShapeA != null) {
                        for (var j = 0; j < temp.refShapeA.length; ++j) {
                            this.removeShape(temp.refShapeA[j]);
                        }
                    }
                    this.removeShape(temp.refShapeB);

                }
                else if (this.shap[i].type == "decision") {
                    var temp = this.shap[i];
                    this.shap.splice(i, 1);
                    if (temp.refShapeA != null) {
                        for (var j = 0; j < temp.refShapeA.length; ++j) {
                            this.removeShape(temp.refShapeA[j]);
                        }
                    }
                    this.removeShape(temp.refShapeT);
                    this.removeShape(temp.refShapeF);
                }
                else {

                    return;
                }

                break;
            }
        }

        this.draw();
    }



    this.getCanvasPos = function () {

        var obj = this.canvas;
        var top = 0;
        var left = 0;


        while (obj.tagName != "BODY") {
            top += obj.offsetTop;
            left += obj.offsetLeft;
            obj = obj.offsetParent;
        }

        return { "top": top - this.canvas.parentNode.scrollTop, "left": left - this.canvas.parentNode.scrollLeft };
    }

    this.onmousemouseup = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        if (this.bstartdrag && this.bmousedown) {
            if (this.currentDragShap != null) {
                if (this.dragrefline) {
                    var bsetEndPointSuccess = false;
                    var Shape = this.findShapByPoint(x, y);
                    if (Shape != null)   //如果点击对图形对象上，查看是否点击在连接点上
                    {

                        if (Shape.isClickInPoint(x, y)) //点击在连接点上
                        {

                            if (Shape.setRefShape(x, y, this.currentDragShap)) {
                                this.currentDragShap.endDrag();
                                this.currentDragShap.setEndRefShape(Shape);
                                bsetEndPointSuccess = true;
                            }

                        }

                    }
                    if (!bsetEndPointSuccess) {
                        this.currentDragShap.startRefShape.removeRefShap(this.currentDragShap);
                        this.removeShape(this.currentDragShap);

                    }
                    this.currentDragShap = null;
                }
                else {
                    this.currentDragShap.endDrag();
                    this.currentDragShap = null;
                }
            }
        }
        else {
            if (this.currentDragShap != null) {
                if (this.currentDragShap.type == "line") {
                    if (this.currentDragShap.startRefShape == null ||
                        this.currentDragShap.endRefShape == null) {

                        this.currentDragShap.startRefShape.removeRefShap(this.currentDragShap);
                        this.removeShape(this.currentDragShap);
                    }
                }


            }

        }



        this.dragrefline = false;
        this.bstartdrag = false;
        this.bmousedown = false;
        this.draw();
    };


    this.onmousedown = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        this.currentDragShap = this.findShapByPoint(x, y);


        if (this.currentDragShap != null)   //如果点击对图形对象上，查看是否点击在连接点上
        {

            if (this.currentDragShap.isClickInPoint(x, y)) //点击在连接点上
            {
                var line = new activeline();
                this.currentDragShap.setRefShape(x, y, line);

                line.setStartRefShape(this.currentDragShap);
                this.shap.push(line);
                this.currentDragShap = line;
                this.dragrefline = true;
            }

        }


        this.bmousedown = true;
        this.bstartdrag = false;

    };

    this.clearMouseOverState = function () {
        for (var i = this.shap.length - 1; i >= 0; --i) {
            this.shap[i].onmouseOver();

        }

    }

    this.findShapByPoint = function (x, y) {
        for (var i = this.shap.length - 1; i >= 0; --i) {

            if (this.shap[i].inregion(x, y)) {
                return this.shap[i];
            }
        }

        return null;
    }



    this.onmousemove = function (event) {

        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        //var x = event.pageX  -  this.canvas.offsetLeft;
        //var y = event.pageY -this.canvas.offsetTop; 

        if (this.bmousedown && !this.bstartdrag) {
            if (this.currentDragShap != null) {
                this.currentDragShap.startDrag(x, y);

                this.bstartdrag = true;
            }
        }
        else if (this.bmousedown && this.bstartdrag) {
            this.currentDragShap.onDrag(x, y);

        }


        this.clearMouseOverState();

        var curOverShap = this.findShapByPoint(x, y);

        if (curOverShap != null) {
            curOverShap.onmouseIn();
        }


        this.draw();
    };

    this.draw = function () {


        this.context.clearRect(0, 0, $(this.canvas).attr("width"), $(this.canvas).attr("height"));
        for (var i = 0; i < this.shap.length; ++i) {
            this.shap[i].draw(this.context);
        }
    }




    this.ondbclick = function (event) {
        var point = this.getCanvasPos();
        var x = event.pageX - point["left"]; // this.canvas.offsetLeft;
        var y = event.pageY - point["top"]; // this.canvas.offsetTop;

        // var x = event.pageX  -  this.canvas.offsetLeft;
        // var y = event.pageY -this.canvas.offsetTop; 

        this.currentDragShap = this.findShapByPoint(x, y);


        if (this.currentDragShap != null)   //如果点击对图形对象上，查看是否点击在连接点上
        {
            this.currentDragShap.ondbclick(x, y);
            this.draw(this.context);
        }

    }

    var listener = this;
    this.canvas.addEventListener("mousedown", function (event) { listener.onmousedown(event); });
    this.canvas.addEventListener("mousemove", function (event) { listener.onmousemove(event); });
    this.canvas.addEventListener("mouseup", function (event) { listener.onmousemouseup(event); });
    this.canvas.addEventListener("dblclick", function (event) { listener.ondbclick(event); });

    this.addShape = function (obj) {
        this.shap.push(obj);
        this.draw();
    }

    this.shap = [];
}







 

 
