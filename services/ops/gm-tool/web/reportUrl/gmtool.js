var GMTool={
	"token":null,
	"user":null,
	"init":{},
	"ajax":null,
	"layout":null,
	"dialog":null,
	"loadPanel":null
};

(function(){
	initialize();
	
	
	
function initialize(){
	GMTool.init=init;
	GMTool.ajax=ajax;
	GMTool.dispatch=dispatch;
	GMTool.panel=panel;
}
function init(){
	$("#login").click(function(){
		var name=$("#loginName").val();
		var pwd=$("#password").val();
		login(name,pwd);
	});
	function login(name,pwd){
		var params={"name":name,"pwd":pwd};
		$.ajax({
			url:"api/login_html",
			data:params,
			type:"post",
			dataType:"json",
			success:function(data){
				if(!data.success){err($("errDialog"));return;}
				success(data);
			},
			error:function(xhr,errType,err){
				err($("errDialog"),errType);
			}
		});
	}
	
	function success(data){
		//保存访问后跳的token
		GMTool.token=data.token;
		GMTool.user=data.user;
		//移除登录页div
		$(".showClass").remove();
		
		var script=data.html.match(/<script type=\"text\/javascript\" src[\s\S]*<\/script>/)[0];//使用正则提取body片段
		var body=data.html.replace(/<script[\s\S]*<\/script>/g,"");
		//初始化布局
		$j=$(body);
		$("#main").append($j);
		$("#main").get(0).style.width="100%";
		$("#main").get(0).style.height="100%";
		
		//引入js并执行
		runScript(script);
//		var scripts=script.split(/\r\n/);
//		$.each(scripts,function(index,element){
//			setTimeout(function(){
//				var s=document.createElement("script");
//				var src=element.match(/src=\"[\s\S]*\"/)[0].replace("src=\"","").replace("\"","");
//				if(src){
//					s.src=src;
//				}else{
//					s.innerHTML=element.replace("<script>","").replace("</script>","");
//				}
//				$("body").get(0).appendChild(s);
//			}, 200*index);
//		})
		
	}
	
	//加载菜单栏
	function loadMenu($panel){}
	function err($div,content){
		if(content){
			$div.html(content);return;
			$div.removeClass("hideClass");
		}
		var err="<div class='err'><h1>出现异常</h1></div>";
		$div.append(err);
		$div.removeClass("hideClass");
	}
	
	
	
	

}

function loadPanel($div,options){
	var success=options.success;
	options.success=function(data){
		var html=data.result;
		$div.html(html);
		success(data);
	}
	GMTool.ajax(options);
}

function panel($obj,options){
	options.url=options.href;
	options.href=null;
	options.success=success;
	GMTool.ajax(options);
	function success(data){
		data=JSON.parse(data);
		if(!data.success){alert("功能还未完成");return;}
		options.content=data.result;
		var script=data.result.match(/<script type=\"text\/javascript\" src[\s\S]*<\/script>/)[0];//使用正则提取body片段
		var body=data.result.replace(/<script[\s\S]*<\/script>/g,"");
		options.content=body;
		options.script=script;
		$obj.panel(options);
		$.parser.parse($obj.parent());//动态加载页面后重新解析渲染组件
	}
	
}

function ajax(options){
	options.url="api/"+options.url;
	if(!options.data){options.data={};}
	var params=$.extend(true,{},options.data,{"token":GMTool.token},{"random":Math.random()});
	options.data=params;
	$.ajax(options);
}

//调度器
function dispatch(obj,callback){
	console.log(obj.dataset.url);
	var options={
		href:obj.dataset.url,
		onOpen:function(){
			//引入js并执行
			runScript(options.script);
		}
	};
	var $center=$("#gmtool-layout").layout("panel","center");
	GMTool.panel($center,options);
}
function runScript(script){
	var scripts=script.split(/\r\n/);
	$.each(scripts,function(index,element){
		setTimeout(function(){
			var s=document.createElement("script");
			var src=element.match(/src=\"[\s\S]*\"/)[0].replace("src=\"","").replace("\"","");
			if(src){
				s.src=src;
			}else{
				s.innerHTML=element.replace("<script>","").replace("</script>","");
			}
			$("body").get(0).appendChild(s);
		}, 600*index);
	})
}
})();

