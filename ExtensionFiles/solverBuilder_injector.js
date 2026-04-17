const solverBuilderScript = document.createElement("script");
solverBuilderScript.src = chrome.runtime.getURL("solverBuilder.js");
solverBuilderScript.onload = ()=> script.remove();
document.body.appendChild(solverBuilderScript);

