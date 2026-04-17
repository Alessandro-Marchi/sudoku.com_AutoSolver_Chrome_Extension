const eventsSimulator = window.sudokuSolver.eventsSimulator;
eventsSimulator.pencilButton = document.querySelector(".game-controls-pencil");
eventsSimulator.eraseButton = document.querySelector(".game-controls-erase");
eventsSimulator.numbersButtons = document.querySelectorAll(".numpad-item");
eventsSimulator.newClassicGameButtons = document.querySelector(".game-controls-wrapper").children[1].children[1].children[1].children[1].children[0].children;
eventsSimulator.newKillerGameButtons = document.querySelector(".game-controls-wrapper").children[1].children[1].children[1].children[2].children[0].children;

eventsSimulator.simulateArrowKeyPress = function(arrowName){
	let keyboardCode;
	switch(arrowName){
		case "up" : keyboardCode = 38;
		break;
		case "down" : keyboardCode = 40;
		break;
		case "left" : keyboardCode = 37;
		break;
		case "right" : keyboardCode = 39;
	}
	window.dispatchEvent(new KeyboardEvent("keydown",{keyCode:keyboardCode}));
}
eventsSimulator.selectFirstCell = function(){
	for(let i=0; i<8; i++){
        	this.simulateArrowKeyPress("up");
        	this.simulateArrowKeyPress("left");
    	}
	return 0;
}
eventsSimulator.simulateNumpadItemPress = function(numberToPress){
	let correctButton = this.numbersButtons[numberToPress-1];
	correctButton.dispatchEvent(new MouseEvent("mousedown",{bubbles:true}));
	correctButton.dispatchEvent(new MouseEvent("mouseup",{bubbles:true}));
	correctButton.dispatchEvent(new MouseEvent("click",{bubbles:true}));
}
eventsSimulator.selectNextCell = function(selectedCell){
	let rowsLastCellIndexes = [];
	for(let i=8; i<81; i+=9){
		rowsLastCellIndexes.push(i);
	}
	if(rowsLastCellIndexes.includes(selectedCell)){
		this.simulateArrowKeyPress("down");
		for(let i=0; i<8; i++){
			this.simulateArrowKeyPress("left");
		}
	}else{
		this.simulateArrowKeyPress("right");
	}
	return selectedCell+1;
}
eventsSimulator.simulatePencilButtonPress = function(){
	this.pencilButton.dispatchEvent(new MouseEvent("mousedown",{bubbles:true}));
	this.pencilButton.dispatchEvent(new MouseEvent("mouseup",{bubbles:true}));
	this.pencilButton.dispatchEvent(new MouseEvent("click",{bubbles:true}));
}
eventsSimulator.simulateEraseButtonPress = function(){
	this.eraseButton.dispatchEvent(new MouseEvent("mousedown"));
}

window.sudokuSolver.hooks.isClassicMode = function(){
	let classic = document.querySelector(".header_menu").children[0];
	if(classic.classList.contains("active")){
		return true;
	}
	return false;
}

window.sudokuSolver.native.cleanGrid = function(){
	let selectedCell = sudokuSolver.eventsSimulator.selectFirstCell();
	for(let i=0; i<81; i++){
		sudokuSolver.eventsSimulator.simulateEraseButtonPress();
		selectedCell = sudokuSolver.eventsSimulator.selectNextCell(selectedCell);
	}
}
window.sudokuSolver.native.isSolutionOk = function(){
	this.solution.forEach((cellValue)=>{
		if(cellValue==0)return false;
	});
	return true;
}
window.sudokuSolver.native.drawGrid = function(){	
	if(this.solution){
		let selectedCell = sudokuSolver.eventsSimulator.selectFirstCell();
		for(let i=0; i<81; i++){
			sudokuSolver.eventsSimulator.simulateNumpadItemPress(this.solution[i]);
			selectedCell = sudokuSolver.eventsSimulator.selectNextCell(selectedCell);
		}
	}
}

const setNewGameButtonsHandlers = function(buttonsList){
	for(let i=0; i<buttonsList.length; i++){
		buttonsList[i].addEventListener("click",window.sudokuSolver.hooks.repeatedSaveCurrentGame);
	}
}

setNewGameButtonsHandlers(eventsSimulator.newClassicGameButtons);
setNewGameButtonsHandlers(eventsSimulator.newKillerGameButtons);