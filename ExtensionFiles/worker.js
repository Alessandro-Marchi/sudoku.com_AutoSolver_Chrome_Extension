chrome.runtime.onMessage.addListener((msg,sender,sendResponse)=>{
	if(msg.source !== "solver-extension") return;
	if(msg.type === "extension_to_worker"){
		console.log("[WORKER] - Messaggio ricevuto da content-script");
		console.log("msg:");
		console.log(msg);

		const tabID = sender.tab.id;
		const port = chrome.runtime.connectNative("native_resolver");	
		
		port.onMessage.addListener(response=>{
			console.log("[WORKER] - Messaggio ricevuto da Native-App");
			console.log("response:");
			console.log(response);
			
			chrome.tabs.sendMessage(tabID,{
				source: "service-worker",
				type: "worker_to_extension",
				payload: response
			});
			console.log("[WORKER] - Messaggio girato a content-script");
			console.log("Payload:");
			console.log(response)
		});

		port.onDisconnect.addListener(() => {
  			console.log("Native host disconnesso", chrome.runtime.lastError);
		});

		port.postMessage(msg.payload);
		console.log("[WORKER] - Messaggio inviato a Native-App");
		console.log("Payload:");
		console.log(msg.payload);
	}
});

