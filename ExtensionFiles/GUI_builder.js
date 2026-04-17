const sudokuWrapper = document.querySelector("#sudoku-wrapper");

const myWrapper = document.createElement("div");
myWrapper.innerHTML = '<div>Sniff Solution</div><div>Native Solution</div>';
myWrapper.style.display = "flex";
myWrapper.style.justifyContent = "right";
sudokuWrapper.appendChild(myWrapper);

const sniffButton = myWrapper.children[0];
sniffButton.classList.add("btn");
sniffButton.style.margin = "10px 0px 0px 0px";
sniffButton.style.width = "38%";
sniffButton.style.height = "50px";
sniffButton.style.display = "flex";
sniffButton.style.justifyContent = "center";	
sniffButton.style.alignItems = "center";
sniffButton.addEventListener("click",()=>{
	const resolverScript = document.createElement("script");
	resolverScript.src = chrome.runtime.getURL("resolver.js");
	resolverScript.onload = () => script.remove();
	document.body.appendChild(resolverScript);
	sniffButton.remove();
	resolveButton.remove();
});

const resolveButton = myWrapper.children[1];
resolveButton.classList.add("btn");
resolveButton.style.margin = "10px 0px 0px 10px";
resolveButton.style.width = "38%";
resolveButton.style.height = "50px";
resolveButton.style.display = "flex";
resolveButton.style.justifyContent = "center";	
resolveButton.style.alignItems = "center";
resolveButton.addEventListener("click",()=>{
	console.log("Resolving through Native-Application");

	const pageBridgeScript = document.createElement("script");
	pageBridgeScript.src = chrome.runtime.getURL("pageBridge.js");
	pageBridgeScript.onload = () => script.remove();
	document.body.appendChild(pageBridgeScript);
	sniffButton.remove();
	resolveButton.remove();
});

