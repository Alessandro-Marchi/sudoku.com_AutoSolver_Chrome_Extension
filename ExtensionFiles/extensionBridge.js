window.addEventListener("message",(event)=>{
	if(event.source !== window) return;
	if(!event.data || event.data.source !== "web-page") return;
	if(event.data.type === "page_to_extension"){	
		console.log("[CONTENTSCRIPT] - Messaggio ricevuto da webpage");
		console.log("Event:");
		console.log(event);
	
		const canvasValues = event.data.payload;
		
		chrome.runtime.sendMessage({
			source: "solver-extension",
			type: "extension_to_worker",
			payload: canvasValues
		});
		console.log("[CONTENTSCRIPT] - Messaggio girato a worker");
		console.log("Payload:");
		console.log(canvasValues);
	}
});

chrome.runtime.onMessage.addListener((msg, sender, sendResponse)=>{
	if(msg.source !== "service-worker") return;
	if(msg.type === "worker_to_extension"){
		console.log("[CONTENTSCRIPT] - Messaggio ricevuto da worker");
		console.log("msg:");
		console.log(msg);

		window.postMessage({
			source: "solver-extension",
			type: "extension_to_page",
			payload: msg.payload
		},"*");
		console.log("[CONTENTSCRIPT] - Messaggio girato a webpage");
		console.log("Payload:");
		console.log(msg.payload);
	}
});



