$(function(){
		//自适应页面
		$("#gmtool-layout").layout();
		$(document).ready(function(){  
	        var height1 = $(window).height()-20;  
	        $("#gmtool-layout").attr("style","width:100%;height:"+height1+"px");  
	        $("#gmtool-layout").layout("resize",{  
	            width:"100%",  
	            height:height1+"px"
	        });  
	    }); 
	    $(window).resize(function(){  
	        var height1 = $(window).height()-30;  
	        $("#gmtool-layout").attr("style","width:100%;height:"+height1+"px");  
	        $("#gmtool-layout").layout("resize",{ 
	            width:"100%",  
	            height:height1+"px"  
	        });  
	    });
	    //初始化页面数据
	    init();
	    //展示页面
		$("#main").removeClass("hideClass");
		
	    function init(){
	    	var west=$("#gmtool-layout").layout("panel","west").panel("body");
	    	var height=west.height();
	    	var $accordion=west.find(".easyui-accordion");
	    	//先生成html代码并插入dom树中
	    	$accordion.html("");
	    	var $s=createAccordionHtml();
	    	$accordion.append($s.children());
	    	
	    	var style=document.createElement("style");
	    	style.innerHTML="ul li{list-style-type:none;}";
	    	$accordion.prepend(style);
	    	//初始化伸缩板
	    	$accordion.accordion({
	    		fit:true,
	    		border:false,
	    		animate:true
	    	});
	    }
	    
	    function createAccordionHtml(){
	    	var user=GMTool.user;
	    	var pages=user.page;
	    	var categorys={};
	    	for(var i=0;i<pages.length;i++){
	    		var page=pages[i];
	    		if(!categorys[page.category]){
	    			categorys[page.category]=[];
	    		}
	    		categorys[page.category].push(page);
	    	}
	    	var pageHtml=$('<div></div>');
	    	for(var pro in categorys){
	    		var arr=categorys[pro];
	    		var item=$('<div></div>').appendTo(pageHtml).attr('title',pro).attr('style',"padding:10px;");
	    		var ul=$('<ul></ul>').appendTo(item);
	    		for(var i=0;i<arr.length;i++){
	    			var page=arr[i];
	    			var li=$('<li></li>').appendTo(ul);
	    			$('<input type="button"/>').appendTo(li).attr("value",page.name).attr("data-url",page.clazz).click(this,function(){
	    				GMTool.dispatch(this);
	    			});
	    		}
	    	}
	    	return pageHtml;
	    }
	})