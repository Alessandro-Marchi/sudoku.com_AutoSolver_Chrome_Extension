const readCanvasScript = document.createElement("script");
readCanvasScript.src = chrome.runtime.getURL("canvasReader.js");
readCanvasScript.onload = ()=> script.remove();
document.body.appendChild(readCanvasScript);