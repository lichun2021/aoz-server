/**
 * Created by Administrator on 2018/4/17.
 */
var global={};



//$.getJSON("../json/fightReport.json",function(data){
//    createTable(data);
//});
function createTable(params){
	console.log("xxxxxxxxxx",params);
    var data=params[0];
    var header=params[1].source;

    var selector=params[2];
    console.log("params",data,header,selector);
    data=pretreatment(data[0]);
    var $div=$("<div></div>");
    var $table1=getTable(data["attackers"],getAttackerHeader(),"attacker"+new Date().getTime());
    var $table2=getTable(data["defenders"],getDefenderHeader(),"defender"+new Date().getTime());
    $(".body").find(".position").html(FightPosition[data.pub.node_gid]+"(X:"+data.pub.X+"&nbsp;"+"Y:"+data.pub.Y+")");
    $div.append($table1);
    $div.append($table2);
    $(".table").empty().append($div);

    $(".body").show();
}
function getTable(data,header,selector){
    if(global[selector]){alert("键不允许重复"); return;}
    global[selector]=data;
    var $table=$("<table class='gridtable'></table>");
    //创建表头
    var $tr=$("<tr></tr>").appendTo($table);
    for(var pro in header){
        var title=pro;
        if("callback"==title){
            var $th=$("<th></th>").appendTo($tr);
            $th.text("操作");
            continue;
        }
        var $th=$("<th></th>").appendTo($tr);
        $th.text(header[title]);
    }
    //创建数据部分
    for(var j=0;j<data.length;j++){
        var row=data[j];
        var $tr=$("<tr></tr>").appendTo($table);
        for(var pro in header){
            if("callback"===pro){
                var ele=header[pro];
                var $bu=$("<input type='button' value='"+ele["label"]+"' data-index='"+j+"' data-table='"+selector+"'/>");
                $bu.click(this,function(){
                    ele["callback"](this);
                });
                $("<td></td>").append($bu).appendTo($tr);
                continue;
            }
            $("<td></td>").text(row[pro]).appendTo($tr);
        }
    }
    //删除不符合条件的行
    var $trs=$table.children("tbody").length<1?$table.children("tr"):$table.children("tbody").children("tr");
    $trs.each(function(index,tr){
        if(index==0){return true;}
        var uid=$(tr).children("td:first").text();
        if(!uid||uid.length<1){$(tr).remove();}
    });
    return $table;
}
//预处理数据,分为进攻方和防守方
function pretreatment(data){
    var attackers=[];
    var defenders=[];

    var attackerArr=data["attackers"].split(",");
    var defenderArr=data["defenders"].split(",");

    var death_soldiers_str=data["death_soldiers"];
    var death_soldiers=JSON.parse(death_soldiers_str);
    var survived_soldiers_str=data["survived_soldiers"];
    var survived_soldiers=JSON.parse(survived_soldiers_str);
    var power_lose_str=data["power_lose"];
    var power_lose=JSON.parse(power_lose_str);
    var wounded_soldiers_str=data["wounded_soldiers"];
    var wounded_soldiers=JSON.parse(wounded_soldiers_str);
    var kill_soldiers_str=data["kill_soldiers"];
    var kill_soldiers=JSON.parse(kill_soldiers_str);


    for(var i=0;i<attackerArr.length;i++){
        var attacker={};
        //攻击方数据封装
        attacker["attacker"]=attackerArr[i];
        attacker["death_soldiers"]=death_soldiers[attacker["attacker"]];//损失的士兵
        attacker["total_death_soldiers"]=getTotal(attacker["death_soldiers"]);//总的士兵损失量
        attacker["survived_soldiers"]=survived_soldiers[attacker["attacker"]];//存活的士兵
        attacker["total_survived_soldiers"]=getTotal(attacker["survived_soldiers"]);//总的士兵存活量
        attacker["total_attacker"]=data["total_attacker"];
        attacker["troops"]=data["atk_troops"];
        attacker["power_lose"]=power_lose[attacker["attacker"]];//损失的战力
        attacker["wounded_soldiers"]=wounded_soldiers[attacker["attacker"]];//受伤的士兵
        attacker["total_wounded_soldiers"]=getTotal(attacker["wounded_soldiers"]);
        attacker["kill_soldiers"]=kill_soldiers[attacker["attacker"]];//消灭的士兵
        attacker["total_kill_soldiers"]=getTotal(attacker["kill_soldiers"]);//消灭士兵的总数量
        attacker["total_troops"]=(+attacker["total_survived_soldiers"])+(+attacker["total_wounded_soldiers"])+(+attacker["total_death_soldiers"]);
        attackers.push(attacker);
    }
    for(var i=0;i<defenderArr.length;i++){
        var defender={};
        defender["defender"]=defenderArr[i];
        defender["death_soldiers"]=death_soldiers[defender["defender"]];
        defender["total_death_soldiers"]=getTotal(defender["death_soldiers"]);
        defender["survived_soldiers"]=survived_soldiers[defender["defender"]];
        defender["total_survived_soldiers"]=getTotal(defender["survived_soldiers"]);
        defender["total_defender"]=data["total_defender"];
        defender["troops"]=data["def_troops"];
        defender["power_lose"]=power_lose[defender["defender"]];
        defender["wounded_soldiers"]=wounded_soldiers[defender["defender"]];
        defender["total_wounded_soldiers"]=getTotal(defender["wounded_soldiers"]);

        defender["kill_soldiers"]=kill_soldiers[defender["defender"]];//消灭的士兵
        defender["total_kill_soldiers"]=getTotal(defender["kill_soldiers"]);//消灭士兵的总数量
        
        defender["total_troops"]=(+defender["total_survived_soldiers"])+(+defender["total_wounded_soldiers"])+(+defender["total_death_soldiers"]);
        defenders.push(defender);
    }
    var pub={};
    pub["battle_id"]=data["battle_id"];
    pub["atk_troops"]=data["atk_troops"];
    pub["attacker_powerlose"]=data["attacker_powerlose"];
    pub["battle_type"]=data["battle_type"];
    pub["def_troops"]=data["def_troops"];
    pub["start_time"]=data["start_time"];
    pub["end_time"]=data["end_time"];
    pub["id"]=data["id"];
    pub["is_attack_win"]=data["is_attack_win"];
    pub["kw_first"]=data["kw_first"];
    pub["kw_second"]=data["kw_second"];
    pub["node_id"]=data["node_id"];
    pub["quick_fight"]=data["quick_fight"];
    pub["report_id"]=data["report_id"];
    pub["id"]=data["id"];
    pub["node_gid"]=data["node_gid"];
    pub["Y"]=data["Y"];
    pub["X"]=data["X"];
    data={};
    data["attackers"]=attackers;
    data["defenders"]=defenders;
    data["pub"]=pub;
    return data;
}

function getAttackerHeader(){
    return {
        "attacker":"进攻方uid",
        "total_attacker":"进攻方领主人数",
        "total_troops":"部队总数",
        "power_lose":"兵力损失",
        "total_survived_soldiers":"存活士兵总数",
        "total_wounded_soldiers":"受伤士兵总数",
        "total_kill_soldiers":"消灭士兵总数",
        "total_death_soldiers":"损失士兵总数",
        "callback":{"label":"兵力详情","callback":function(obj){
            if($(".detail").children().length>0){
                $(".detail").empty();
            }
            callbackHandler(obj);
        }}
    };
}
function callbackHandler(obj){
    var index=obj.dataset.index;
    var selector=obj.dataset.table;
    var rowData=global[selector][index];
    var survived_soldiers=rowData["survived_soldiers"];//存活对象
    var wounded_soldiers=rowData["wounded_soldiers"];//受伤对象
    var death_soldiers=rowData["death_soldiers"];//损失对象
    var kill_soldiers=rowData["kill_soldiers"];//消灭对象

    var oo=getSuitObject(survived_soldiers,wounded_soldiers,death_soldiers,kill_soldiers);
    var $table=$("<table class='gridtable'></table>");

    for(var pro in oo){
        var $tr=$("<tr></tr>").appendTo($table);
        var name=Warrior[pro];
        $("<td colspan=2 rowspan='1'></td>").appendTo($tr).text(name);

        var $inTable1=create1(survived_soldiers?survived_soldiers[pro]:"",wounded_soldiers?wounded_soldiers[pro]:"");
        var $inTable2=create2(kill_soldiers?kill_soldiers[pro]:"",death_soldiers?death_soldiers[pro]:"");
        $("<td></td>").appendTo($tr).append($inTable1);
        $("<td></td>").appendTo($tr).append($inTable2);
    }
    $table.appendTo(".detail");
}

function getSuitObject(survived_soldiers,wounded_soldiers,death_soldiers,kill_soldiers){
    return $.extend(true,{},survived_soldiers,wounded_soldiers,death_soldiers,kill_soldiers);
}

function create1(survived_soldiers,wounded_soldiers){
    $table=$("<table class='inngridtable'></table>");
    var $tr=$("<tr></tr>").appendTo($table);
    $("<td></td>").appendTo($tr).text("存活");
    $("<td></td>").appendTo($tr).text(survived_soldiers);

    var $tr=$("<tr></tr>").appendTo($table);
    $("<td></td>").appendTo($tr).text("受伤");
    $("<td></td>").appendTo($tr).text(wounded_soldiers);
    return $table.get(0);
}
function create2(kill_soldiers,death_soldiers){
    $table=$("<table class='inngridtable'></table>");
    var $tr=$("<tr></tr>").appendTo($table);
    $("<td></td>").appendTo($tr).text("消灭");
    $("<td></td>").appendTo($tr).text(kill_soldiers);

    var $tr=$("<tr></tr>").appendTo($table);
    $("<td></td>").appendTo($tr).text("损失");
    $("<td></td>").appendTo($tr).text(death_soldiers);
    return $table.get(0);
}

function getDefenderHeader(){
    return {
        "defender":"防守方uid",
        "total_defender":"防守方领主人数",
        "total_troops":"部队总数",
        "power_lose":"兵力损失",
        "total_survived_soldiers":"存活士兵总数",
        "total_wounded_soldiers":"受伤士兵总数",
        "total_kill_soldiers":"消灭士兵总数",
        "total_death_soldiers":"损失士兵总数",
        "callback":{"label":"兵力详情","callback":function(obj){
            if($(".detail").children().length>0){
                $(".detail").empty();
            }
            callbackHandler(obj);
        }}
    };
}

function getTotal(data){
    var total=0;
    for(var pro in data){
        var value=data[pro];
        if(!isNaN(value)){
            total+=(+value);
        }
    }
    return total;
}

function createDialog(options){
    var $dialog=$("<div class='dialog'></div>");
    var $titleDIV=$("<div class='dialog-title'></div>").appendTo($dialog);
    var $title=$("<div>"+options.title+"</div>").appendTo($titleDIV);

    var $content=$("<div></div>").appendTo($dialog);
    var $close=$("<div></div>").appendTo($titleDIV);
    $titleDIV.append('<div></div>');
    if(options.content&&typeof options.content=="string"){
        $("<div>"+options.content+"</div>").appendTo($content);
    }else{
        var $div=getTable(options.data,options.header,null);
        $content.append($div);
    }
    $("body").append($dialog);
}

function headerDefine(){
    return {
        "atk_troops":"atk_troops",
        "attacker_powerlose":"attacker_powerlose",
        "attackers":"攻击方",
        "battle_id":"战报id",
        "battle_type":"battle_type",
        "death_soldiers":"death_soldiers",
        "def_troops":"def_troops",
        "defender_powerlose":"defender_powerlose",
        "defenders":"defenders",
        "end_time":"end_time",
        "id":"id",
        "is_attack_win":"is_attack_win",
        "kill_soldiers":"kill_soldiers",
        "kw_first":"kw_first",
        "kw_second":"kw_second",
        "node_id":"node_id",
        "power_lose":"power_lose",
        "quick_fight":"quick_fight",
        "report_id":"report_id",
        "start_time":"start_time",
        "survived_soldiers":"survived_soldiers",
        "total_attacker":"total_attacker",
        "total_defender":"total_defender",
        "troops":"troops",
        "wounded_soldiers":"wounded_soldiers"
    };
}