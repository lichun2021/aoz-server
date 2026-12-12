/**
 * Created by Administrator on 2018/4/13.
 */
//预处理html字符串，使其成为一个合格的html字符串
function pretreatment(data){
    data=data.replace(/\r\n/g,"");
    data=data.replace(/\\"/g,"'");
    data=data.replace(/>[\s]*</g,"><");
    data=data.replace(/{[\s]*/g,'{');
    data=data.replace(/[\s]*}/g,'}');
    data=data.replace(/;[\s]*/g,';');
    data=data.replace(/BODY/g,"body");
    data=data.replace(/HEAD/g,"head");
    return data;
}

//合并map
function mergeData(data1,data2){
    for(var i=0;i<data1.length;i++){
        var item=data1[i];
        var mItem=findMapFromList(data2,"server_id",item["server_id"]);
        if(mItem){
            $.extend(true,item,mItem);
            data1[i]=item;
        }
    }
    return data1;
}

function getMaxLength(data){
    var x=[];
    for(var i=0;i<data.length;i++){
        var item=data[i];
        var length=Object.getOwnPropertyNames(item).length;
        if(length> x.length){
            x.length=0;
            for(var pro in item){
                x.push(pro);
            }
        }
    }
    return x;
}





function tableTaiQi(table,sday){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,element){
        if(index<2){return true;}
        var flag=true;
        var day=-1;
        $(element).children("td").each(function(index,td){
            var $td=$(td);
            if(1===index){
                var text=$td.text().replace(/^\s+|\s+$/g,"");
                flag=(text.indexOf("t")===-1||text.indexOf("c")!==-1)?true:false;
            }
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
            }

            if(3===index){
                day= +($td.text());
                if((day>sday&&sday>0)||(1===day&&sday>0)||flag){
                    $td.parent().remove();
                    return false;
                }
                return true;//结束本次循环
            }
        });
    });
    
    
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add("tableTaiQi",domTable);
    return domTable;
}

function findMapFromList(list,label,value){
    for(var i=0;i<list.length;i++){
        var map=list[i];
        if((+map[label])===(+value)){
            return map;
        }
    }
    return null;
}

function wrap(queryId,data){
    var result=[];
    switch(queryId){
        case 832:
            var column=data["column"];
            data=data["data"];
            for(var i=0;i<data.length;i++){
                var arr=data[i];
                var obj=new Object();
                for(var j=0;j<column.length;j++){
                    obj[column[j]]=arr[j];
                }
                result.push(obj);
            }
            break;
        case 1042:
            var column=data["column"];
            data=data["data"];
            for(var i=0;i<data.length;i++){
                var arr=data[i];
                var obj=new Object();
                for(var j=0;j<column.length;j++){
                    if("currency"===column[j]){
                        obj["yesterday_currency"]=arr[j];
                    }else if("dau"===column[j]){
                        obj["yesterday_dau"]=arr[j];
                    }else{
                        obj[column[j]]=arr[j];
                    }
                }
                result.push(obj);
            }
            break;
        default:
            var column=data["column"];
            data=data["data"];
            for(var i=0;i<data.length;i++){
                var arr=data[i];
                var obj=new Object();
                for(var j=0;j<column.length;j++){
                    obj[column[j]]=arr[j];
                }
                result.push(obj);
            }
            break;
    }
    return result;
}



function appendHtml4(tables,$buts){
    tables.hide();
    $buts.each(function(index,element){
        var table=tables.get(index);
        switch(index){
            case 0:
            	Global["total"]=$(table).clone();
                bind(element,table,table1);
                break;
            case 1:
                bind(element,table,table2,32,"ccccc");
                break;
            case 2:
                bind(element,table,table3,32,"ddddd");
                break;
            case 3:
                bind(element,table,table4);
                break;
            case 4:
                bind(element,table,table5);
                break;
            case 5:
                bind(element,table,table6);
                break;
            case 6:
                bind(element,table,table7);
                break;
            case 7:
                bind(element,table,table8);
                break;
            case 8:
                bind(element,table,table9);
                break;
        }
    });
}

function bind(element,table,fun,params,label){
	$(element).unbind('click');
    $(element).click(function(){
        if(fun&&typeof fun=="function"){
            if(params){
                table=fun(table,params,label);
            }else{
                table=fun(table,label);
            }
        }
        $("#content").empty();
        $(table).appendTo("#content").show();
    });
}



function format(date,pattern){
    var str = pattern;
    var Week = ['日','一','二','三','四','五','六'];
    str=str.replace(/yyyy|YYYY/,date.getFullYear());
    str=str.replace(/yy|YY/,(date.getYear() % 100)>9?(date.getYear() % 100).toString():'0' + (date.getYear() % 100));

    str=str.replace(/MM/,(date.getMonth()+1)>9?(date.getMonth()+1).toString():'0' + (date.getMonth()+1));
    str=str.replace(/M/g,(date.getMonth()+1));

    str=str.replace(/w|W/g,Week[date.getDay()]);

    str=str.replace(/dd|DD/,date.getDate()>9?date.getDate().toString():'0' + date.getDate());
    str=str.replace(/d|D/g,date.getDate());

    str=str.replace(/hh|HH/,date.getHours()>9?date.getHours().toString():'0' + date.getHours());
    str=str.replace(/h|H/g,date.getHours());
    str=str.replace(/mm/,date.getMinutes()>9?date.getMinutes().toString():'0' + date.getMinutes());
    str=str.replace(/m/g,date.getMinutes());

    str=str.replace(/ss|SS/,date.getSeconds()>9?date.getSeconds().toString():'0' + date.getSeconds());
    str=str.replace(/s|S/g,date.getSeconds());
    return str;
};
function table1(table){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                //dateStr="20"+dateStr;
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
                return true;
            }
            if(3===index){
                day=+($td.text());
                if(day>32||1===day){
                    $td.parent().remove();
                    return false;//跳出循环
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(title.indexOf("ltv")+"ltv".length);
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    //}
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add("table1",domTable);
    return domTable;
}
function table2(table,sday,label){//sday赛选的天数
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var flag=true;
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(1===index){
                var text=$td.text().replace(/^\s+|\s+$/g,"");
                flag=0!==text.length?true:false;
            }
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                //dateStr="20"+dateStr;
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
            }

            if(3===index){
                day= +($td.text());
                if((day>sday&&sday>0)||(1===day&&sday>0)||flag){
                    $td.parent().remove();
                    return false;
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(title.indexOf("ltv")+"ltv".length);
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    // }
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add(label,domTable);
    return domTable;
}
function table3(table,sday,label){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var flag=true;
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(1===index){
                var text=$td.text().replace(/^\s+|\s+$/g,"");
                flag=text.indexOf("c")==-1?true:false;
            }
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
            }

            if(3===index){
                day= +($td.text());
                if((day>sday&&sday>0)||(1===day&&sday>0)||flag){
                    $td.parent().remove();
                    return false;
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(title.indexOf("ltv")+"ltv".length);
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    // }
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add(label,domTable);
    return domTable;
}
function table4(table){
    var $table=$(table);
    return $table.get(0);
}
function table5(table){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
                return true;
            }
            if(3===index){
                day=+($td.text());
                if(day>32||1===day){
                    $td.parent().remove();
                    return false;//跳出循环
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(0,title.indexOf("留"));
                    y="次"===y?2:y;
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    //}
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add("table5",domTable);
    return domTable;
}
function table6(table){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var flag=true;
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(1===index){
                var text=$td.text().replace(/^\s+|\s+$/g,"");
                flag=0!==text.length?true:false;
            }
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
            }

            if(3===index){
                day= +($td.text());
                if((day>32)||1===day||flag){
                    $td.parent().remove();
                    return false;
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(0,title.indexOf("留"));
                    y="次"===y?2:y;
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    // }
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add("table6",domTable);
    return domTable;
}
function table7(table){
    var $table=$(table);
    var header=$table.find("tr").eq(1).find("td");
    $table.find("tr").each(function(index,element){
        if(index<2){return true;}
        var flag=true;
        var day=-1;
        $(element).find("td").each(function(index,element){
            var $td=$(element);
            if(1===index){
                var text=$td.text().replace(/^\s+|\s+$/g,"");
                flag=text.indexOf("c")==-1?true:false;
            }
            if(2===index){
                var dateStr=$td.text().replace(/-/g,"/");
                dateStr=dateStr.indexOf("20")===0?dateStr:"20"+dateStr;
                var date=new  Date(Date.parse(dateStr));
                $td.text(format(date,"yyyy-MM-dd"));
            }

            if(3===index){
                day= +($td.text());
                if((day>32)||1===day||flag){
                    $td.parent().remove();
                    return false;
                }
                return true;//结束本次循环
            }
            if(index>4){
                for(var i=5;i<header.length;i++){
                    if(index!==i){continue;}
                    var title=$(header.get(i)).text();
                    var y=title.substring(0,title.indexOf("留"));
                    y="次"===y?2:y;
                    //if(index===i){
                    if((+y)>=day&&day!==-1){
                        $td.text("");
                    }
                    // }
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add("table7",domTable);
    return domTable;
}
function table8(table){
    var $table=$(table);
    return $table.get(0);
}
function table9(table){
    var $table=$(table);
    return $table.get(0);
}
