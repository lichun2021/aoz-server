/**
 * Created by Administrator on 2018/4/16.
 */
function appendHtml3(tables,$buts){
    tables.hide();
    if(!Global["total"]){alert("请先执行\"LTV留存\"按钮");return;}
    $buts.each(function(index,element){
        var table=tables.get(index);
        switch(index){
            case 0:
                bind0(element,table,remove$);
                break;
            case 1:
                bind0(element,table,remove$);
                break;
            case 2:
                bind0(element,table,remove$);
                break;
            case 3:
                bind0(element,table,remove$);
                break;
            case 4://回收汇总
                bind0(element,table,table05);
                break;
            case 5:
                bind0(element,table,remove$);
                break;
            case 6:
                bind0(element,table,remove$);
                break;
            case 7:
                bind0(element,table,function(table){
                	Global.add("分平台数据",table);
                	table=Global.get("分平台数据"); 
                	$("#content").empty();
                    $(table).appendTo("#content").show();
                });
                break;
            case 8:
                bind0(element,table,remove$);
                break;
            case 9://服务器整体回收对比
                bind0(element,$(Global["total"]).clone(),table010);
                break;
        }
    })
}

//回收汇总
function table05(table,obj){
    if(Global["832"]){
        $("#content").empty();
        $(Global["832"]).appendTo("#content").show();
        
        if($("#butDiv1042_1043").is(":visible")){
        	$("#butDiv1042_1043").hide();
        }
        if(!$("#butDiv832").is(":visible")){
        	$("#butDiv832").show();
        }
        return;
    }
    var params={id:832,sql_condition:"{}",server_id:null};
    obj.disabled=true;
    $.ajax({
        url:"api/custom_query",
        dataType:"json",
        data:params,
        success:function(data){
            if(!data.success){alert("查询出错");return;}
            data=wrap(832,data);
            table=mergeTable(table,data);
            Global["832"]=table;
            $("#content").empty();
            $(table).appendTo("#content").show();
            obj.disabled=false;
            if($("#butDiv1042_1043").length>0){$("#butDiv1042_1043").hide();}
            var bb=$("#content").before("<div id='butDiv832'></div>");
            $("#butDiv832").hide();
            $("<input type='button' value='标志为空'/>").appendTo("#butDiv832").click(function(){
                var table=$(Global["832"]).clone();
                table=table2(table,-1,"aaaa");
                $("#content").empty();
                $(table).appendTo("#content").show();
            });
            $("<input type='button' value='CN'/>").appendTo("#butDiv832").click(function(){
                var table=$(Global["832"]).clone();
                table=table3(table,-1,"bbbbb");
                $("#content").empty();
                $(table).appendTo("#content").show();
            });
            $("<input type='button' value='泰奇'/>").appendTo("#butDiv832").click(function(){
                var table=$(Global["832"]).clone();
                table=tableTaiQi(table,-1);
                $("#content").empty();
                $(table).appendTo("#content").show();
            });
            $("#butDiv832").show();
        }
    });
}

function table010(table,obj){
    if(Global){
        if(Global["data1"]&&Global["data2"]){
        	if(Global["total"]&&!table){
        		table=$(Global["total"]).clone();
        	}
            table=mergeTable010(table,jQuery.extend(true, [], Global["data1"]),jQuery.extend(true, [], Global["data2"]));
            table=removeTd(table);
            $("#content").empty();
            $(table).appendTo("#content").show();
            
            if($("#butDiv832").is(":visible")){
            	$("#butDiv832").hide();
            }
            if(!$("#butDiv1042_1043").is(":visible")){
            	$("#butDiv1042_1043").show();
            }
            return;
        }
    }
    var params={id:1043,sql_condition:"{}",server_id:null};
    obj.disabled=true;
    $.ajax({
        url:"api/custom_query",
        type:"get",
        dataType:"json",
        data:params,
        success:function(data1){
            if(!data1.success){alert("数据获取失败");return;}
            data1=wrap(1043,data1);
            Global["data1"]=data1;
            var params2={id:1042,sql_condition:"{}",server_id:null};
            $.ajax({
                url:"api/custom_query",
                type:"get",
                dataType:"json",
                data:params2,
                success:function(data2){
                	obj.disabled=false;
                    data2=wrap(1042,data2);
                    Global["data2"]=data2;
                    table=mergeTable010(table,data1,data2);
                    table=removeTd(table);
                    Global["1042_1043"]=table;
                    $("#content").empty();
                    $(table).appendTo("#content").show();
                    
                    if($("#butDiv832").length>0){$("#butDiv832").hide();}
                    var bb=$("#content").before("<div id='butDiv1042_1043'></div>");
                    
                    $("#butDiv1042_1043").hide();
                    $("<input type='button' value='国际'/>").appendTo("#butDiv1042_1043").click(function(){
                        var table=$(Global["1042_1043"]).clone();
                        table=groupByServerType(table,"国际","us");
                        $("#content").empty();
                        $(table).appendTo("#content").show();
                    });
                    $("<input type='button' value='国内'/>").appendTo("#butDiv1042_1043").click(function(){
                        var table=$(Global["1042_1043"]).clone();
                        table=groupByServerType(table,"国内","cn");
                        $("#content").empty();
                        $(table).appendTo("#content").show();
                    });
                    $("<input type='button' value='泰奇'/>").appendTo("#butDiv1042_1043").click(function(){
                        var table=$(Global["1042_1043"]).clone();
                        table=groupByServerType(table,"泰奇","taiqi");
                        $("#content").empty();
                        $(table).appendTo("#content").show();
                    });
                    $("#butDiv1042_1043").show();
                }
            });
        }
    });
}

function groupByServerType(table,type,label){
    var $table=$(table);
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,tr){
        $(tr).children("td").each(function(i,td){
            if(index===0){return true;}
            if(index>0){
                if(i==2){
                    var type1=$(td).text();
                    if(type!==type1){
                        $(td).parent().remove();
                        return false;
                    }
                }
            }
        });
    });
    //return $table.get(0);
    var domTable=$table.get(0);
    Global.add(label,domTable);
    return domTable;
}

//删除多余的列
function removeTd(table){
    var $table=$(table);
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,tr){
        $(tr).children("td").each(function(i,td){
            if(index===0){
                if(i==11||i==12||i==13||i==15){$(td).remove();}
                return true;
            }
            if(index==1){
                if(i==11){
                    var sId=$(td).text().substring(1);
                    if(0===(+sId)){
                        $(tr).remove();
                        return false;
                    }else{
                        $(td).remove();
                    }
                }
                if(i==12||i==13||i==15){$(td).remove();}
                return true;
            }
            if(index>1){
                if(i==3){
                    var time=$(td).text();
                    time=time.indexOf("20")===0?time:"20"+time;
                    time=time.replace(/-/g,"/");
                    console.log(time);
                    time=time.match(/20[0-9]{1}[0-9]{1}\/[0-2]{1}[0-9]{1}\/[0-3]{1}[0-9]{1}[\s]{1}[0-2]{1}[0-9]{1}:[0-6]{1}[0-9]{1}:[0-6]{1}[0-9]{1}/)[0];
                    var date=new  Date(Date.parse(time));
                    $(td).text(format(date,"yyyy-MM-dd"));
                }else if(i==11||i==12||i==13||i==15){$(td).remove();}

            }
            
//            var $tab=$(td).find("table");
//        	if($tab.length>0){
//        		var text=$tab.text();
//        		if(text.indexOf("$")!=-1){text=text.replace("$","")}
//        		$(td).html(text);
//        	}
            var tdText=$(td).text();
        	if(tdText.indexOf("$")!=-1){tdText=tdText.replace("$","")}
        	$(td).text(tdText);
        });

    });
    return $table.get(0);
}

function remove$(table){
	var $table=$(table);
	var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
	$trs.each(function(index,tr){
		$(tr).children("td").each(function(i,td){
//			var $tab=$(td).find("table");
//        	if($tab.length>0){
//        		var text=$tab.text();
//        		$(td).html(text);
//        	}
			var tdText=$(td).text();
        	if(tdText.indexOf("$")!=-1){tdText=tdText.replace("$","")}
        	$(td).text(tdText);
		});
	});
	return $table.get(0);
}

//合表
function mergeTable010(table,data1,data2){
    var data=mergeData(data1,data2);
    var max=getMaxLength(data);
    var $table=$(table);
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,tr){
        if(index==0){//移除标题栏
            $(tr).remove();
            return true;
        }
        if(index==1){//处理表头
            var $td0=null;
            for(var i=0;i<max.length;i++){
                var title=max[i];
                var $td=$("<td class='td2'></td>");
                $td.text(title);
                if(i==0){
                    $td0=$(tr).children("td:first");
                }
                $td0.before($td);
            }
            return true;
        }
        var serverId=$(tr).find("td").eq(0).text().substring(1);
        var map=findMapFromList(data,"server_id",serverId);
        if(map){
            var $td0=null;
            for(var i=0;i<max.length;i++){
                var title=max[i];
                var tdStr="<td class='td1'></td>";
                var $td=$(tdStr);
                $td.text(map[title]?map[title]:"");
                if(i==0) {
                    $td0 = $(tr).children("td:first");
                }
                $td0.before($td);
            }
        }else{
            var $td0=null;
            for(var i=0;i<max.length;i++){
                var title=max[i];
                var tdStr="<td></td>";
                var $td=$(tdStr);
                $td.text("");
                if(i==0) {
                    $td0 = $(tr).children("td:first");
                }
                $td0.before($td);
            }
        }
    });
    return $table.get(0);
}

//合表
function mergeTable(table,data){
    var $table=$(table);
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,tr){
        if(index==0){
            $("<th ></th>").appendTo(tr);
            $("<th ></th>").appendTo(tr);
            return true;
        }
        if(index==1){
            $("<td class='td2'></td>").appendTo(tr).text("14days_avg_currency");
            //
            $("<td class='td2'></td>").appendTo(tr).text("avg");
            
            
            
            //
            
            return true;
        }
        
        var totalPay=0;
        var days=0;
        //处理内嵌表
        $(tr).children("td").each(function(index,td){
//        	var $tab=$(td).find("table");
//        	if($tab.length>0){
//        		var text=$tab.text();
//        		if(text.indexOf("$")!=-1){text=text.replace("$","")}
//        		$(td).html(text);
//        	}
        	var tdText=$(td).text();
        	if(tdText.indexOf("$")!=-1){tdText=tdText.replace("$","")}
        	$(td).text(tdText);
        	if(index==3){
        		console.log(td);
        		days=+($(td).text());
        	}
        	if(index==6){
        		console.log(td);
        		totalPay=+($(td).text().replace(/,/g,''));
        	}
        });
        
        var serverId=$(tr).find("td").eq(0).text();
        var map=findMapFromList(data,"server_id",serverId);
        if(map){
            $("<td class='td3'></td>").appendTo(tr).text(map["avg_currency"]);
            //
            var avg=totalPay/days;
            
            $("<td class='td3'></td>").appendTo(tr).text(avg);
            
            
            
            
            //
        }
    });
    return $table.get(0);
}


function bind0(element,table,fun){
	var events=$._data(element,"events");
	if(events&&events["click"]){//如果有其他的事件，全部移除
		$(element).unbind();
	}
    $(element).click(this,function(){
        if(fun&&typeof fun=="function"){
            table=fun(table,this);
            if(table){
            	$("#content").empty();
                $(table).appendTo("#content").show();
            }
        }else{
            $("#content").empty();
            $(table).appendTo("#content").show();
        }
    });
}