var Global={
    "tables3":null,
    "tables4":null,
    "total":null,
    "832":null,
    "data1":null,
    "data2":null,
    "1042_1043":null,
    "downTable":{"label":[],"table":[]},
    "add":function(label,table){
        var labels=this.downTable.label;
        if(!isExist(label,labels)){
            this.downTable.label.push(label);
            this.downTable.table.push(table);
        }
        function isExist(str,arr){
            for(var i=0;i<arr.length;i++){
                var la=arr[i];
                if(str===la){
                    return true;
                }
            }
            return false;
        }
    },
    "get":function(label){
    	var labels=this.downTable.label;
    	var index=getIndex(label,labels);
    	return this.downTable.table[index];
    	
    	function getIndex(label,arr){
    		var index=-1;
    		for(var i=0;i<arr.length;i++){
    			var la=arr[i];
    			if(label===la){index=i;break;}
    		}
    		return index;
    	}
    }
};

function init(){
    $("body").show();
    $("#but3").get(0).disabled=true;
}
function init3(obj){
	$("#content").empty();
	if(Global["tables3"]&&Global["tables3"].length>0){
		appendHtml3(Global["tables3"].clone(),$(".but3Div [type='button']"));
        obj.disabled=false;
        $(".but3Div").show();
        return;
	}
    $.ajax({
    	url:"api/start_report_html",
        dataType:"json",
        data:{"report":3},
        success:function(data){
        	if(!data.success){alert("出错");return;}
        	data=data.result;
            data=pretreatment(data);
            var body=data.match(/<body>[\s\S]*<\/body>/)[0].toLowerCase();//使用正则提取body片段
            var body=body.replace(/<body>/g,'<body><div>');
            var body=body.replace(/<\/body>/g,'</body></div>');
            var $div=$(body);
            var tables=$div.find('table.hovertable');
            Global["tables3"]=tables;
            appendHtml3(tables,$(".but3Div [type='button']"));
            obj.disabled=false;
            $(".but3Div").show();
        }
    })
}
function init4(obj){
	$("#content").empty();
	if(Global["tables4"]&&Global["tables4"].length>0){
		appendHtml4(Global["tables4"].clone(),$(".but4Div [type='button']"));
        obj.disabled=false;
        $(".but4Div").show();
        return;
	}
    $.ajax({
    	url:"api/start_report_html",
        dataType:"json",
        data:{"report":4},
        success:function(data){
        	if(!data.success){alert("出错");return;}
        	data=data.result;
            data=pretreatment(data);
            var body=data.match(/<body>[\s\S]*<\/body>/)[0].toLowerCase();//使用正则提取body片段
            var body=body.replace(/<body>/g,'<body><div>');
            var body=body.replace(/<\/body>/g,'</body></div>');
            var $div=$(body);
            var tables=$div.find('table.hovertable');
            Global["tables4"]=tables;
            appendHtml4(tables,$(".but4Div [type='button']"));
            obj.disabled=false;
            $("#but3").get(0).disabled=false;
            $(".but4Div").show();
        }
    })
}