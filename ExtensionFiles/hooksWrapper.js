window.sudokuSolver = {
	hooks: {
		storeFound: false,
		originalBind: Function.prototype.bind,
		originalAssign: Object.assign,
		saveCurrentGame: null,	
		sudokuStore: null,
		sudokuState: null,
		sudokuCurrentGame: null 
	},
	eventsSimulator: {},
	native: {}
}

Function.prototype.bind = function(thisArg, ...args){
	if(!window.sudokuSolver.hooks.storeFound){
		if(thisArg!=undefined && thisArg!=null && thisArg.store && thisArg.store.state){
			window.sudokuSolver.hooks.sudokuStore = thisArg.store;
			console.log("[STORE] intercettato, salvato in window.sudokuSolver");
			console.log(window.sudokuSolver.hooks.sudokuStore);
			window.sudokuSolver.hooks.storeFound = true;
		}
	}
	return window.sudokuSolver.hooks.originalBind.apply(this, [thisArg, ...args]);
};


Object.assign = function(target,source,source2){
	const sudokuState = window.sudokuSolver.hooks.sudokuState;
	if(source && source.currentGame){
        	for(let i=0; i<81; i++){
            		if(sudokuState==null || source.currentGame.solution[i]!=sudokuState.currentGame.solution[i]){
				window.sudokuSolver.hooks.sudokuState = source;
				console.log("[STATE] intercettato, salvato in window.sudokuSolver");
                		console.log(window.sudokuSolver.hooks.sudokuState);
                		break;
            		}
        	}
    	}
    	return window.sudokuSolver.hooks.originalAssign(target,source,source2);
}

window.sudokuSolver.hooks.saveCurrentGame = function(){
	window.sudokuSolver.eventsSimulator.simulatePencilButtonPress();
	let classicModeOn = window.sudokuSolver.hooks.isClassicMode();
	let currentGameString = classicModeOn ? window.localStorage.main_game : window.localStorage.main_game_killer;
	if((classicModeOn && window.localStorage.main_game) || (!classicModeOn && window.localStorage.main_game_killer)){		
		window.sudokuSolver.hooks.sudokuCurrentGame = JSON.parse(currentGameString);
		console.log("[CURRENTGAME] intercettato, salvato in window.sudokuSolver");
		console.log(window.sudokuSolver.hooks.sudokuCurrentGame);
		clearInterval(window.sudokuSolver.hooks.saveAttemptInterval);
	}
	window.sudokuSolver.eventsSimulator.simulatePencilButtonPress();
}

window.sudokuSolver.hooks.delayedSaveCurrentGame = function(){
	setTimeout(window.sudokuSolver.hooks.saveCurrentGame,1000);
}

window.sudokuSolver.hooks.repeatedSaveCurrentGame = function(){
	setTimeout(()=>{window.sudokuSolver.hooks.saveAttemptInterval = setInterval(window.sudokuSolver.hooks.saveCurrentGame,100);},1000);
}

window.addEventListener("load",window.sudokuSolver.hooks.delayedSaveCurrentGame);