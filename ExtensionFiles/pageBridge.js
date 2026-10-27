window.addEventListener("message",(event)=>{
	if(event.source !== window) return;
	if(!event.data || event.data.source !== "solver-extension") return;
	if(event.data.type === "extension_to_page"){
		console.log("[WEBPAGE] - Messaggio ricevuto da content-script");	
		console.log("Event:");
		console.log(event);
		let native = window.sudokuSolver.native;
		native.solution = event.data.payload.solution;
		if(native.isSolutionOk()){
			native.cleanGrid();
			native.drawGrid();
		}else{
			alert("Native app non in grado di trovare una soluzione");
		}
	}
});


if(window.sudokuSolver.hooks.isClassicMode()){
	//VECCHIA CATTURA NON PIÙ FUNZIONANTE
	//Liste canvas diverse a seconda di caricamento con o senza devTools aperto
	//var canvas = document.querySelectorAll("canvas")[1];

	var canvas = document.querySelector("#game").childNodes[0];
	var canvasContext2D = canvas.getContext("2d");
	var canvasImg = canvasContext2D.getImageData(0,0,canvas.width,canvas.height);
	var dataArray = canvasImg.data;
	var analyzedCanvas = analyzeCanvas();

	let canvasArray = [];
	for(let i=0; i<81; i++){
    		canvasArray.push(new Cell(i).number.value);
	}
	canvas = null;
	canvasContext2D = null;
	canvasImg = null;
	dataArray = null;
	analyzedCanvas = null;

	window.postMessage({
		source: "web-page",
		type: "page_to_extension",
		payload: canvasArray
	});
	console.log("[WEBPAGE] - Messaggio inviato a content-script");
	console.log("Payload:");
	console.log(canvasArray);
}else{
	alert("Native Application Resolver funzionante solo in modalità: \"classic\"");
}

