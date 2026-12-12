var count = null;
var	Report=(function(){
	function cLevel(idle,action){
		return function(){
			count && clearTimeout(count);
			count=setTimeout(function(){action();}, idle);
		};
	}
	function init(){
		$("#clearResult").click(function(){
			$.post("api/clearSelectResult",function(data){
				if(data.success){
					alert("清理成功");
				}else{
					alert("清理失败");
				}
				
			},"json");
		});
		$("#cLevel").click(function(){
			var server_id=$("#c_server_id").val();
			cLevel(10000,function(){
				console.log("++++++++++++++++++++++++++++++++++");
				$.post("api/countryLevel",{"server_id":server_id},function(data){
					if(Report.isDebug){console.log(data);}
				},"json");
			});
		});
		$("#suggest").click(function(){
			var is_cn_group=$("[name='serverType']:checked").val();
			$.post("api/suggestServerByType",{"is_cn_group":is_cn_group},function(data){
				if(Report.isDebug){console.log(data);}
				var table=PageUtils.createRange(data);
				$("<div style='width:280px;'></div>").appendTo(".tableDiv").html(table);
			},"json");
		});
		$("#monitor").click(function(){
			var server_id=$("#server_id").val();
			$.post("api/monitorServerByCountrys",{"server_id":server_id},function(data){
				if(Report.isDebug){console.log(data);}
				var table='<div><h3>服务器id:'+server_id+'</h3></div>';
				table+=PageUtils.countryMonitor(data.result);
				$(".tableDiv").html(table);
			},"json");
		});
		$("#select").click(function(){
			$(".tableDiv").hide();
			$.post("api/monitorServerQuality",function(data){
				if(Report.isDebug){console.log(data);}
				if(!data.status){
					$(".tableDiv").html("<h2>"+data.desc+"</h2>");
					$(".tableDiv").show();
					return false;
				}
				
				var html="";
				data=data.data;
				var arr=classify(data.pay);
				data.cn.pay=arr["cn"];
				data.us.pay=arr["us"];
				
				html+='<div class="one">';
					var one=createHtml(data.cn);
					
					html+=one;
				html+='</div>';
				
				html+='<div class="one">';
					var two=createHtml(data.us);
					
					html+=two
				html+='</div>';
				
				$(".tableDiv").html(html);
				setTimeout(function(){
					colorPicker();
					$(".tableDiv").show();
				},1000*1);
				
			},"json");
		});
	}
	
	function classify(data){
		var camel_ios=new Array();
		var camel_google=new Array();
		var camel_zh_ios=new Array();
		var camel_cn_google=new Array();
		
		var arr={};
		var map1={"camel_ios":data["camel_ios"]};
		var map2={"camel_google":data["camel_google"]};
		var map3={"camel_zh_ios":data["camel_zh_ios"]};
		var map4={"camel_cn_google":data["camel_cn_google"]};
		
//		arr["cn"]=new Array(map1,map2);
//		arr["us"]=new Array(map3,map4);
		arr["cn"]=new Array(map3,map4);
		arr["us"]=new Array(map1,map2);
		return arr;
	}
	
	//cn或者us
	function createHtml(cn){
		payHtml="";
		var pays=cn.pay;
			//日付费
			payHtml+='<div>';
				for(var i=0;i<pays.length;i++){
					var pay=pays[i];
					for (var key in pay){
						if(pay[key]){
							payHtml+=PageUtils.payByDay(pay[key],key);continue;
						}
					}
				}
				payHtml+='<div class="bClear"></div>';
			payHtml+='</div>';
				
			//新服
			payHtml+='<div class="leftFloat" style="margin-top:10px;">';
				payHtml+=createNew(cn.newServer);
			payHtml+='</div>';
			payHtml+='<div class="bClear"></div>';
			//次新服
			payHtml+='<div class="leftFloat" style="margin-top:10px;">';
				payHtml+=createNew(cn.secondServer);
			payHtml+='</div>';
			payHtml+='<div class="bClear"></div>';
			
			payHtml+=PageUtils.trendTable(cn.trend);

		return payHtml;
	}
	function createNew(data){
		var table='';
		table+='<div class="leftFloat">';
			table+=PageUtils.createRange(data.range);
		table+='</div>';
		
		table+='<div class="leftFloat">';
		if(data.cLevel.A){ table+=PageUtils.countryLevel(data.cLevel); }
		table+='</div>';
		
		table+='<div class="leftFloat">';
			table+=PageUtils.createNewJump(data.newJumpList);
		table+='</div>';
		table+='<div class="bClear"></div>';
		
		table+='<div>';
			table+=PageUtils.countryMonitor(data.monitorList);
		table+='</div>';
		return table;
	}
	
	return {"init":init,"isDebug":true};
})();
function isNumber(val){
    var regPos = /^\d+(\.\d+)?$/; //非负浮点数
    var regNeg = /^([-|+]*(([0-9]+\.[0-9]*[0-9][0-9]*)|([0-9]*[0-9][0-9]*\.[0-9]+)|([0-9]*[0-9][0-9]*)))$/; //负浮点数
    return regPos.test(val) || regNeg.test(val);
}
var PageUtils=(function(){
	//30天趋势
	function trendTable(data){
		var table="<table class='table'><tr><td>";
		var arr=["server_id","open_day","lengh","D1_pay","D2_pay","D3_pay","D4_pay","D5_pay","D6_pay","D7_pay","D8_pay","D9_pay","D10_pay","D15_pay","D20_pay","D30_pay"];
		table+=arr.join("</td><td>");
		table+='</td></tr>';
		for(var i=0;i<data.length;i++){
			var row=data[i];
			table+='<tr>';
			for(var j=0;j<arr.length;j++){
				var value=row[arr[j]];
				if((j!=0&&j!=2)&&isNumber(value)){
					table+='<td>'+(+value).toFixed(2)+'</td>';continue;
				}
				table+='<td>'+value+'</td>';
			}
			table+='</tr>';
		}
		table+='</table>';
		return table;
	}
	
	
	//服务器范围
	function createRange(data){
		//data["openServerTime"]=toUTC(strToDate(data.openServerTime),"yyyy-MM-dd HH:mm:ss");
		//data["statisticsTime"]=toUTC(strToDate(data.statisticsTime),"yyyy-MM-dd HH:mm:ss");
		data["openServerTime"]=data.openServerTime;
		data["statisticsTime"]=data.statisticsTime;
		
		var table='<table class="table">';
		table+='<tr><td>服务器</td><td>'+data.server_id+'</td></tr>';
		table+='<tr><td>类型</td><td>'+data.type+'</td></tr>';
		table+='<tr><td>开服时间(UTC)</td><td>'+data.openServerTime+'</td></tr>';
		table+='<tr><td>统计时间(UTC)</td><td>'+data.statisticsTime+'</td></tr>';
		table+='<tr><td>开服时长</td><td>'+data.interval+'</td></tr>';
		table+='<tr><td>独立IP(gs)</td><td>'+data.disnectIPs+'</td></tr>';
		table+='<tr><td>自然量(af)</td><td>'+data.organic+'</td></tr>';
		table+='<tr><td>非自然量(af)</td><td>'+data.uorganic+'</td></tr>';
		table+='<tr><td>自然量(%)</td><td>'+(+data.proportion).toFixed(2)+'%</td></tr>';
		table+='</table>';
		return table;
	}
	//字符串转日期
	function strToDate(str){
		return new Date(Date.parse(str.replace(/-/g,"/")));
	}
	//本地日期转utc日期
	function toUTC(date,pattern){
		 var str = pattern;
			 var Week = ['日','一','二','三','四','五','六'];  
			 str=str.replace(/yyyy|YYYY/,date.getUTCFullYear());
			 str=str.replace(/yy|YY/,(date.getUTCFullYear() % 100)>9?(date.getUTCFullYear() % 100).toString():'0' + (date.getUTCFullYear() % 100));
			  
			 str=str.replace(/MM/,(date.getUTCMonth()+1)>9?(date.getUTCMonth()+1).toString():'0' + (date.getUTCMonth()+1));
			 str=str.replace(/M/g,(date.getUTCMonth()+1));
			  
			 str=str.replace(/w|W/g,Week[date.getUTCDay()]);
			  
			 str=str.replace(/dd|DD/,date.getUTCDate()>9?date.getUTCDate().toString():'0' + date.getUTCDate());
			 str=str.replace(/d|D/g,date.getUTCDate());
			  
			 str=str.replace(/hh|HH/,date.getUTCHours()>9?date.getUTCHours().toString():'0' + date.getUTCHours());
			 str=str.replace(/h|H/g,date.getUTCHours());
			 str=str.replace(/mm/,date.getUTCMinutes()>9?date.getUTCMinutes().toString():'0' + date.getUTCMinutes());
			 str=str.replace(/m/g,date.getUTCMinutes());
			  
			 str=str.replace(/ss|SS/,date.getUTCSeconds()>9?date.getUTCSeconds().toString():'0' + date.getUTCSeconds());
			 str=str.replace(/s|S/g,date.getUTCSeconds());
			 return str;
	}
	
	
	//本服，跳服占比
	function createNewJump(data){
		var row=data[0];
		var o1={"user":row["new_user"],"pay":row["new_pay"],"proportion":row["org_Proportion"]};
		var o2={"user":row["jump_users"],"pay":row["jump_pay"],"proportion":row["jump_Proportion"]};
		data={"本服":o1,"跳服":o2};
		
		var table='<table class="table">';
		table+='<tr><td>	</td><td>付费用户</td><td>付费量</td><td>占比</td></tr>';
		for(var key in data){
			var proportion=+(data[key]["proportion"]);
			var p=data[key]["pay"];
			data[key]["proportion"]=isNumber(proportion)?(proportion*100).toFixed(2)+"%":0;
			data[key]["pay"]=isNumber(p)?(+p).toFixed(2):0;
			table+='<tr><td>'+key+'</td><td>'+data[key]["user"]+'</td><td>'+data[key]["pay"]+'</td><td>'+data[key]["proportion"]+'</td></tr>';	
		}
		table+='</table>';
		return table;
	}
	//国家分级
	function createCLevel(data){
		var table='<table class="table">';
		table+='<tr><td>分级</td><td>总UID</td><td>总UID占比</td><td>五级绝对值</td></tr>';
		var row=wrap(data["A"],"proportion");
		table+='<tr><td>A</td><td>'+row["uids"]+'</td><td>'+row["proportion"]+'</td><td>'+row["five"]+'</td></tr>';
		row=wrap(data["I"],"proportion");
		table+='<tr><td>I</td><td>'+row["uids"]+'</td><td>'+row["proportion"]+'</td><td>'+row["five"]+'</td></tr>';
		row=wrap(data["II"],"proportion");
		table+='<tr><td>II</td><td>'+row["uids"]+'</td><td>'+row["proportion"]+'</td><td>'+row["five"]+'</td></tr>';
		row=wrap(data["III"],"proportion");
		table+='<tr><td>III</td><td>'+row["uids"]+'</td><td>'+row["proportion"]+'</td><td>'+row["five"]+'</td></tr>';
		table+='</table>';
		return table;
	}
	function wrap(data,flag){
		var proportion=+data[flag];
		data[flag]=isNumber(proportion)?(proportion*100).toFixed(2)+"%":0;
		return data;
	}
	
	
	//分日付费
	function createTable(data,name){
		var table='<div class="leftFloat"><div><h5>'+name+'</h5></div>';
		table+='<table class="table"><thead><tr>';
		var fistRow=data[0];
		
		var header=["install_date","d1","d2","d3","d4","d5","d6","d7","d15","d30"];
		for(var i=0;i<header.length;i++){
			var colName=header[i];
			table+='<td>'+colName+'</td>';
		}
		table+='</tr></thead>';
		table+='<tbody>';
		for(var i=0;i<data.length;i++){
			var row=data[i];
			table+='<tr>'
			for (var j=0;j<header.length;j++){
				var colName=header[j];
				if(!row){continue;}
				if(isNumber(row[colName])){
					table+='<td>'+(+row[colName]).toFixed(2)+'</td>';continue;
				}
				table+='<td>'+row[colName]+'</td>';
			}
			table+='</tr>';
		}
		table+='</tbody></table></div>';
		return table;
	}
	//开服参考-服务器国家监控(即时)
	function monitor(data){
		var table='<table class="table">';
		table+='<thead><tr><th>注册渠道</th><th>国家</th><th>UID数量</th><th>设备数量</th><th>一级停留</th><th>二级停留</th><th>满五级</th><th>五级率</th><th>满十级</th><th>建号当日流失</th><th>次日登录</th><th>三日登录</th><th>七日登录</th><th>近二日活跃</th><th>小号率</th><th>付费用户</th><th>付费率</th><th>累计付费</th><th>跳服率</th><th>次登率</th></tr>';
		table+='</thead>';
		for(var i=0;i<data.length;i++){
			var row=data[i];
			row=wrap(row,"小号率");
			row=wrap(row,"跳服率");
			row=wrap(row,"次登率");
			row=wrap(row,"五级率");
			row=wrap(row,"付费率");
			temp='<tr>'+
						'<td>'+row["注册渠道"]+'</td>'+
						'<td>'+row["国家"]+'</td>'+
						'<td>'+row["UID数量"]+'</td>'+
						'<td>'+row["设备数量"]+'</td>'+
						'<td>'+row["一级停留"]+'</td>'+
						'<td>'+row["二级停留"]+'</td>'+
						'<td>'+row["满五级"]+'</td>'+
						'<td>'+row["五级率"]+'</td>'+
						'<td>'+row["满十级"]+'</td>'+
						'<td>'+row["建号当日流失"]+'</td>'+
						'<td>'+row["次日登录"]+'</td>'+
						'<td>'+row["三日登录"]+'</td>'+
						'<td>'+row["七日登录"]+'</td>'+
						'<td>'+row["近二日活跃"]+'</td>'+
						'<td>'+row["小号率"]+'</td>'+
						'<td>'+row["付费用户"]+'</td>'+
						'<td>'+row["付费率"]+'</td>'+
						'<td>'+(+row["累计付费"]).toFixed(2)+'</td>'+
						'<td>'+row["跳服率"]+'</td>'+
						'<td>'+row["次登率"]+'</td>'
					+'</tr>';
			table+=temp;
		}
		table+='</table>';
		return table;
	}
	
	
	
	return {
		"countryMonitor":monitor,//国家监控
		"payByDay":createTable,//每日付费
		"countryLevel":createCLevel,//国家分级
		"createNewJump":createNewJump,//本服、跳服占比
		"createRange":createRange,//服务器范围
		"trendTable":trendTable
	}
})();

function createTable($dom,options){
    $dom.hide();
    if(!$dom instanceof  jQuery){$dom=$($dom);}
    var header=options["columns"];
    var data=options["data"];
    var $head=$('<thead><tr></tr></thead>').appendTo($dom);
    $.each(header,function(index,element){
        $('<th>'+element["label"]+'</th>').appendTo($head.find('tr'));
    });
    var $tbody=$('<tbody></tbody>').appendTo($dom);
    $.each(data,function(index,element){
        var $tr=$('<tr></tr>').appendTo($tbody);
        $.each(header,function(ind,ele){
        	if(!element){return;}
            var value=element[ele["field"]];
            if(options.filterValue){
                value=options.filterValue(value);
            }
            $('<td>'+value+'</td>').appendTo($tr);
        });
    });
    $dom.show();
}
$(function(){
		Report.init();
		

});

//添加色阶
function colorPicker(){
	var $tables=$("body").find("table");
	console.log($tables);
	$tables.each(function(index,ele){
		var cols=[];
		switch(index){
			case 0:
			case 1:
			case 9:
			case 10:
				var tds=trans(ele);
				for(var i=0;i<tds.length;i++){
					var rows=tds[i];
					for(var j=0;j<rows.length;j++){
						if(j===0){continue;}
						if(+($(rows[j]).text())===0){continue;}
						var rgb=calculateColor(i,tds.length-1,0);
						//var rgb=calculateColor(i,tds[0][j],tds[tds.length-1],tds[i][j]);
						$(rows[j]).css({"background-color":rgb});
					}
				}
				break;
			case 4:
			case 7:
			case 14:
			case 18:
				var tds=trans1(ele);
				
				for(var i=0;i<tds.length;i++){
					var rows=tds[i];
					for(var j=0;j<rows.length;j++){
						if(j===0){continue;}
						if(+($(rows[j]).text())===0){continue;}
						if(j===7||j===14||j===16||j===18||j===19){
							var rgb=calculateColor(i,tds.length-1,0);
							$(rows[j]).css({"background-color":rgb});
						}
					}
				}
				break;
			case 8:
			case 19:
				var tds=trans2(ele);
				for(var i=0;i<tds.length;i++){
					var rows=tds[i];
					for(var j=0;j<rows.length;j++){
						if(j===0){continue;}
						if(+($(rows[j]).text())===0){continue;}
						if(j>2){
							var rgb=calculateColor(i,tds.length-1,0);
							$(rows[j]).css({"background-color":rgb});
						}
					}
				}
				break;
		}
		
		
	});
	function calculateColor(index,max,min){
		var r,g,b;
		var rmin=99,rmax=220;
		var gmin=50,gmax=220;
		//计算中间值
		var medium=Math.ceil((max-min)/2);
		//从最大到中间
		if(index<medium){
			var num=(max-medium)+1;
			var gap=(gmax-gmin)/num;
			g=Math.ceil(gmin+(index/num)*(gmax-gmin));
			r=rmax-15;
			g=g-15;
			b=90-15;
			return "rgb("+r+","+g+","+b+")";
		}
		//中间值
		if(index==medium){
			return "rgb("+235+","+230+","+120+")";
		}
		
		//从中间到最小
		if(index>medium){
			var num=(max-medium)+1;
			var gap=(rmax-rmin)/num;
			var r=Math.ceil(rmax-((index-medium+1)/num)*(rmax-rmin));
			return "rgb("+r+","+200+","+120+")";
		}
	}
	function calculateColor1(index,maxValue,minValue,currentValue){
		var r,g,b;
		var rmax=248,rmin=99;
		var gmax=235,gmin=105;
		var bmax=123,bmin=107;
		//计算中间值
		var medium=Math.ceil((maxValue+minValue)/2);
		var gap=Math.ceil(maxValue-minValue);
		var rgap=(rmax-rmin)/gap;
		var ggap=(gmax-gmin)/gap;
		var bgap=(bmax-bmin)/gap;
		//从最大到中间
		if(currentValue<medium-20){
			r=rmax;
			g=Math.ceil();
			
			return "rgb("+r+","+g+","+b+")";
		}
		//中间值
		if(currentValue-medium<20||currentValue-medium>-20){
			return "rgb("+235+","+230+","+120+")";
		}
		
		//从中间到最小
		if(currentValue>medium+20){
			var num=(max-medium)+1;
			var gap=(rmax-rmin)/num;
			var r=Math.ceil(rmax-((index-medium+1)/num)*(rmax-rmin));
			return "rgb("+r+","+200+","+120+")";
		}
	}
	
	function trans2(ele){
		var table=[];
		var $table=$(ele);
		//获取td
		$table.find("tr").each(function(index,tr){
			if(index===0){return true;}
			$tds=$(tr).find("td");
			if($tds.length<1){return true;}
			table.push([]);
			var last=null;
			$tds.each(function(index1,td){
				var text=$(td).text();
				if(text.indexOf("%")>-1){text=text.substring(0,text.indexOf("%"))}
				var flag=!text||0===(+text);
				if(flag){return true;}
				if($(td).text()===last){
					$(td).text("");
					return true;
				}
				last=$(td).text();
				table[index-1][index1]=td;
			});
		});
		//排序
		for(var j=0;j<table[0].length;j++){//对每一列进行降序排序 
	       //对第j列进行排序 
	       var m,n;
	       var t;
	       for(m=table.length-1;m>0;m--){
	            for(n=0;n<m;n++){
	            	var td1Str=$(table[n][j]).text();
	            	var td2Str=$(table[n+1][j]).text();
	            	if(td1Str.indexOf("%")>-1){td1Str=td1Str.substring(0,td1Str.indexOf("%"))}
	            	if(td2Str.indexOf("%")>-1){td2Str=td2Str.substring(0,td2Str.indexOf("%"))}
	            	var td1=+td1Str;
	            	var td2=+td2Str;
	                  if(td1<td2){
	                      t=table[n][j];
	                      table[n][j]=table[n+1][j];
	                      table[n+1][j]=t;
	                  }
	            }
	       } 
	    }
		return table;
	}
	
	
	function trans1(ele){
		var table=[];
		var $table=$(ele);
		//获取td
		$table.find("tr").each(function(index,tr){
			if(index===0){return true;}
			$tds=$(tr).find("td");
			if($tds.length<1){return true;}
			var x=$($tds.get(2)).text();
			table.push([]);
			if(+x<11){return true;}
			$tds.each(function(index1,td){
				var text=$(td).text();
				if(text.indexOf("%")>-1){text=text.substring(0,text.indexOf("%"))}
				var flag=!text||0===(+text);
				if(flag){return true;}
				if(table[index-1]){
					table[index-1][index1]=td;
				}
			});
		});
		//排序
		for(var j=0;j<table[0].length;j++){//对每一列进行降序排序 
	       //对第j列进行排序 
	       var m,n;
	       var t;
	       for(m=table.length-1;m>0;m--){
	            for(n=0;n<m;n++){
	            	var td1Str=$(table[n][j]).text();
	            	var td2Str=$(table[n+1][j]).text();
	            	if(td1Str.indexOf("%")>-1){td1Str=td1Str.substring(0,td1Str.indexOf("%"))}
	            	if(td2Str.indexOf("%")>-1){td2Str=td2Str.substring(0,td2Str.indexOf("%"))}
	            	var td1=+td1Str;
	            	var td2=+td2Str;
	                  if(td1<td2){
	                      t=table[n][j];
	                      table[n][j]=table[n+1][j];
	                      table[n+1][j]=t;
	                  }
	            }
	       } 
	    }
		return table;
	}
	
	
	function trans(ele){
		var table=[];
		var $table=$(ele);
		//获取td
		$table.find("tr").each(function(index,tr){
			if(index===0){return true;}
			$tds=$(tr).find("td");
			if($tds.length<1){return true;}
			table.push([]);
			$tds.each(function(index1,td){
				var text=$(td).text();
				if(text.indexOf("%")>-1){text=text.substring(0,text.indexOf("%"))}
				var flag=!text||0===(+text);
				if(flag){return true;}
				table[index-1][index1]=td;
			});
		});
		//排序
		for(var j=0;j<table[0].length;j++){//对每一列进行降序排序 
	       //对第j列进行排序 
	       var m,n;
	       var t;
	       for(m=table.length-1;m>0;m--){
	            for(n=0;n<m;n++){
	            	var td1Str=$(table[n][j]).text();
	            	var td2Str=$(table[n+1][j]).text();
	            	if(td1Str.indexOf("%")>-1){td1Str=td1Str.substring(0,td1Str.indexOf("%"))}
	            	if(td2Str.indexOf("%")>-1){td2Str=td2Str.substring(0,td2Str.indexOf("%"))}
	            	var td1=+td1Str;
	            	var td2=+td2Str;
	                  if(td1<td2){
	                      t=table[n][j];
	                      table[n][j]=table[n+1][j];
	                      table[n+1][j]=t;
	                  }
	            }
	       } 
	    }
		return table;
	}
}

















function newFunction(data){
	//日付费
	function pay(data){
		var pay=data.pay;
		var options={
				"columns":[
				    {"field":"install_date","label":"install_date"},
				    {"field":"d1","label":"d1"},
				    {"field":"d2","label":"d2"},
				    {"field":"d3","label":"d3"},
				    {"field":"d4","label":"d4"},
				    {"field":"d5","label":"d5"},
				    {"field":"d6","label":"d6"},
				    {"field":"d7","label":"d7"},
				    {"field":"d15","label":"d15"},
				    {"field":"d30","label":"d30"},
				    ],
				"data":data,
				"filterValue":function(value){
					if(isNumber(value)){
						return (+value).toFixed(2);
					}else{
						return value;
					}
				}	
		};
		for(var key in pay){
			options.data=pay[key];
			createTable($('.'+key),options);
		}
	}
	pay(data.data);
}

