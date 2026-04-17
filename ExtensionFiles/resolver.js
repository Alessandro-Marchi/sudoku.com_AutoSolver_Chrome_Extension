const sudokuSolver = window.sudokuSolver;
if(sudokuSolver.hooks.sudokuStore!=null){
	console.log("Resolving through sudokuStore");
	let values = sudokuSolver.hooks.sudokuStore.state.currentGame.values;

	for(let i=0;i<81;i++){
    		sudokuSolver.hooks.sudokuStore.state.selectedCell=i;

		if(values[i].val==0 || (values[i].mistake && values[i].mistake==true)){
       			sudokuSolver.hooks.sudokuStore.dispatch("updateBoard", {
          			type: "value",
          			value: 	sudokuSolver.hooks.sudokuStore.state.currentGame.solution[i]
       			})
    		}
	}
}else if(sudokuSolver.hooks.sudokuState!=null){
	console.log("Resolving through sudokuState");
	let values = sudokuSolver.hooks.sudokuState.currentGame.values;

	for(let i=0; i<81; i++){
    		sudokuSolver.hooks.sudokuState.selectedCell = i;
		if(values[i].val==0 || (values[i].mistake && values[i].mistake==true)){
    			sudokuSolver.eventsSimulator.simulateNumpadItemPress(sudokuSolver.hooks.sudokuState.currentGame.solution[i]);
		}
	}
}else if(sudokuSolver.hooks.sudokuCurrentGame!=null){
	console.log("Resolving through sudokuCurrentGame");
	sudokuSolver.hooks.saveCurrentGame();
	let values = sudokuSolver.hooks.sudokuCurrentGame.values;
	let selectedCell = sudokuSolver.eventsSimulator.selectFirstCell();

	for(let i=0; i<81; i++){
		if(values[i].val==0 || (values[i].mistake && values[i].mistake==true)){
    			sudokuSolver.eventsSimulator.simulateNumpadItemPress(sudokuSolver.hooks.sudokuState.currentGame.solution[i]);
		}
		selectedCell = sudokuSolver.eventsSimulator.selectNextCell(selectedCell);
	}
	
}else{
	alert("Soluzione non disponibile, ricaricare la pagina");
}