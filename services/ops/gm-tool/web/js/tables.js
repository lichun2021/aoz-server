var proxy_data=null;
$("#load").click(this,function(e){
	var url="data.json";
	url="api/payAutoMonitorReport";
	var start=$("#start").val();
	var end=$("#end").val();
	if(proxy_data!=null){
		success(proxy_data);return;
	}



	$.post(url,{"start":start,"end":end},function(data) {
		if(!data.success){alert("出错");return;}
		success(data);
	},"json");
});

function success(data){
	proxy_data=data;
	try{
		if(data.length<1){return;}
	}catch(err){
		console.log(err);		
	}
		var result = data.result;
		var html = '<table border=2>';
		var tbHead = ['标识', 'server_id','开服日期', '开服天数','当日新增', 'DAU','总付费用户','当日新增付费用户','当日登陆付费', '当日付费用户', '当日付费量','当日交易次数','付费用户钻石余量', '付费用户钻石增加', '付费用户钻石花费','付费用户PVE总次数','付费用户登录总次数', '付费用户总战力上升','付费用户总战力消耗', '付费用户死兵_123','付费用户死兵_456', '付费用户死兵_789', '付费用户死兵_1011','付费用户伤兵_123', '付费用户伤兵_456', '付费用户伤兵_789', '付费用户伤兵_1011',  ];
		
		for(var j = 0; j < tbHead.length; j++) {
			var th = $('<th></th>');
			$('.tableHead').append(th);
			$('.tbl').append(tr);
			th.text(tbHead[j]);	
		}

		for(var i = 0; i < result.length; i++) {
			var obj = result[i];
			var tr = $('<tr></tr>');
			for(var x = 0; x < tbHead.length; x++) {
				var td = $('<td></td>');
				var text=obj[tbHead[x]];
				if((text+"").indexOf(".")!=-1){
					text=round(text);
				}
				td.text(text);
				tr.append(td);
			}
			$('.tbl').append(tr);
		}
		sort();
		$("#US").removeClass("hide");
		$("#CN").removeClass("hide");
		$("#T").removeClass("hide");


}



var change = function(e) {
	var mouse = $(e);
	mouse.mousemove(function() {
		mouse.css({
			"background-color": "black",
			"color": "white"
			
		});
	})
	
	mouse.mouseout(function() {
		mouse.css({
			"background-color": "green",
			"color": "yellow"
		});
	})
	
	mouse.mousedown(function(){
		mouse.css({
			"border":"solid 2px black"
			
		})
	})
	
	mouse.mouseup(function(){
		mouse.css({
			"border":"solid 2px #DCDCDC"
		})
	})
	
}


 


change("#US");
change("#CN");
change("#T");
change("#load");


$('#US').click(function(){
	var a = $("table tr").find("td:eq(0)") 
	console.log(a)
	for(var i=0;i<a.length;i++){
		 	a[i].parentNode.style.display = "table-row"
		if(a[i].textContent!="海外服"){
			a[i].parentNode.style.display ="none"
		}
	}
	sort();
})
    
$('#T').click(function(){
	var a = $("table tr").find("td:eq(0)") 
	for(var i=0;i<a.length;i++){
		 	a[i].parentNode.style.display = "table-row"
		if(a[i].textContent!="泰奇服"){
			a[i].parentNode.style.display ="none"
		}
	}
	sort();
})


$('#CN').click(function(){
	var a = $("table tr").find("td:eq(0)") 
	for(var i=0;i<a.length;i++){
	a[i].parentNode.style.display = "table-row"
		if(a[i].textContent!="国服"){
			a[i].parentNode.style.display ="none"
		}
	}
	sort();
})
//排序
function sort(table){
	var tableData=[];
	var trs=$("table").find("tr:visible");
	//提取td元素
	for(var i=0;i<trs.length;i++){
		var tr=trs.get(i);
		var tds=$(tr).find("td");
		if(tds.length>1){
			var row=[];
			for(var j=0;j<tds.length;j++){
				row.push(tds[j]);
			}
			tableData.push(row);
		}
	}
	//对第j列进行降序排列
	for(var j=0;j<tableData[0].length;j++){
		var m,n;
		var t;
		for(m=tableData.length-1;m>0;m--){
			for(n=0;n<m;n++){
				var td1Str=$(tableData[n][j]).text();
				var td2Str=$(tableData[n+1][j]).text();
				if(td1Str.indexOf("%")>-1){td1Str=td1Str.substring(0,td1Str.indexOf("%"))}
				if(td2Str.indexOf("%")>-1){td2Str=td2Str.substring(0,td2Str.indexOf("%"))}
				var td1=+td1Str;
				var td2=+td2Str;
				if(td1<td2){
					t=tableData[n][j];
					tableData[n][j]=tableData[n+1][j];
					tableData[n+1][j]=t;
				}
			}
		}
	}
	colorScale(tableData);
	console.log(tableData);
}

function colorScale(tableData){
	var cols=tableData[0].length;
					var rows=tableData.length;
					for(var i=0;i<tableData.length;i++){
						for(var j=0;j<tableData[i].length;j++){
							if(j==7||j==9||j==10||j==12||j==14||j==17||j==18){
								addColor(tableData[i][j],tableData[0][j],tableData[rows-1][j]);
							}
						}
					}
					
					function addColor(td,maxtd,mintd){
						scale = chroma.scale(['green','yellow', 'red']);
						var maxtdStr=$(maxtd).text();
						if(maxtdStr.indexOf("%")>-1){maxtdStr=maxtdStr.substring(0,maxtdStr.indexOf("%"))}
						var max=+maxtdStr;
						
						var mintdStr=$(mintd).text();
						if(mintdStr.indexOf("%")>-1){mintdStr=mintdStr.substring(0,mintdStr.indexOf("%"))}
						var min=+mintdStr;
						
						
						var gap=max-min;
						var td1Str=$(td).text();
						if(td1Str.indexOf("%")>-1){td1Str=td1Str.substring(0,td1Str.indexOf("%"))}
						var td1=+td1Str;
						var m=td1-min;
						var color=scale((m+0.0)/gap).hex();
						$(td).css({"backgroundColor":color});
					}
	
	
	
}

function round(num){
					if(typeof num=="string"&&num.indexOf("%")!=-1){
						num=num.substring(0,num.indexOf("%"));
						return (+num).toFixed(2)+"%";
					}
					return (+num).toFixed(2);
				}





