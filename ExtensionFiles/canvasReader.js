function Pixel(r,g,b,a){
    	this.R = r;
    	this.G = g;
    	this.B = b;
    	this.A = a;

	this.equalsOtherPixel = function(pixel){
		if(this.R==pixel.R && this.G==pixel.G && this.B==pixel.B && this.A==pixel.A)return true;
		return false;
	}
}

function analyzeCanvas(){
	let grid = {};
	let rowLength = canvas.width*4;
	let midFirstRowIndex = rowLength/2;
	let lastIndex = rowLength*(canvas.height/100);
	let gridPixel, shadowPixel, shadingPixel, cellPixel, currentPixel;

	for(let i=midFirstRowIndex; i<lastIndex; i+=rowLength){
		currentPixel = new Pixel(dataArray[i],dataArray[i+1],dataArray[i+2],dataArray[i+3]);

		if(!gridPixel) gridPixel = currentPixel;
		else if(currentPixel.equalsOtherPixel(gridPixel)) continue;
		else if(!shadowPixel){
			grid.borderThickness = Math.floor(i/rowLength);
			shadowPixel = currentPixel;
		}
		else if(currentPixel.equalsOtherPixel(shadowPixel)) continue;
		else if(!shadingPixel){
			grid.shadowThickness = Math.floor(i/rowLength)-grid.borderThickness;
			shadingPixel = currentPixel;
		}
		else if(currentPixel.equalsOtherPixel(shadingPixel)) continue;
		else{
			cellPixel = currentPixel;
			grid.shadingThickness = Math.floor(i/rowLength)-grid.borderThickness-grid.shadowThickness;
			break;
		}
	}
	if(!cellPixel) grid.shadingThickness = 0;

	let skipBulk = Math.floor(canvas.width/10)*4;
	
	function analyzeSquare(startIndex, isTerminal){
		let endIndex = startIndex+rowLength;
		let firstDimension, firstDimensionRaw, secondDimension, thirdDimension, innerBorder;
		let firstCellPixel, secondCellPixel, thirdCellPixel, cellBorderPixel, cellBorderShadePixel;
		let firstNotCellIndex, secondNotCellIndex, nextSquareFirstIndex;

		for(let i=startIndex+skipBulk; i<endIndex; i+=4){
			currentPixel = new Pixel(dataArray[i],dataArray[i+1],dataArray[i+2],dataArray[i+3]);
		
			if(!firstCellPixel) firstCellPixel = currentPixel;
			else if(!firstDimension && currentPixel.equalsOtherPixel(firstCellPixel)) continue;
			else if(!cellBorderPixel || !cellBorderShadePixel){
				currentPixel.equalsOtherPixel(shadowPixel) ? cellBorderPixel = currentPixel : cellBorderShadePixel = currentPixel;
				if(!firstNotCellIndex){
					firstDimensionRaw = (i-startIndex)/4;
					isTerminal ? firstDimension = firstDimensionRaw+grid.shadowThickness+grid.shadingThickness : firstDimension = firstDimensionRaw;
					firstNotCellIndex = i;
				}
			}
			else if(!innerBorder && currentPixel.equalsOtherPixel(cellBorderPixel)) continue;
			else if(!innerBorder && !currentPixel.equalsOtherPixel(new Pixel(dataArray[i+4],dataArray[i+5],dataArray[i+6],dataArray[i+7]))) continue;
			else if(!secondCellPixel){
				secondCellPixel = currentPixel;
				innerBorder = (i-firstNotCellIndex)/4;
				i+=skipBulk-4;
			}
			else if(!secondDimension && currentPixel.equalsOtherPixel(secondCellPixel)) continue;
			else if(!thirdCellPixel){
				if(!secondNotCellIndex){
					secondDimension = (i-startIndex)/4-firstDimensionRaw-innerBorder;
					i+=innerBorder*4;
					secondNotCellIndex = i;
				}else{
					thirdCellPixel = currentPixel;
					i+=skipBulk-4;
				}
			}
			else if(currentPixel.equalsOtherPixel(thirdCellPixel)) continue;
			else{
				thirdDimension = (i-startIndex)/4-firstDimensionRaw-secondDimension-(2*innerBorder);
				nextSquareFirstIndex = i+grid.borderThickness*4;
				break;
			}			
		}

		if(isTerminal){
			grid.axisOneNineDimension = firstDimension;
			grid.axisTwoEightDimension = secondDimension;
			grid.axisThreeSevenDimension = thirdDimension;
			grid.internalGrid_outside = innerBorder;
		}else{
			grid.axisFourSixDimension = firstDimension;
			grid.axisFiveDimension = secondDimension;
			grid.internalGrid_inside = innerBorder;
		}

		return nextSquareFirstIndex;
	}

	let previousThickness = grid.borderThickness + grid.shadowThickness + grid.shadingThickness;
	let firstSquareStart = rowLength*previousThickness + 4*previousThickness;
	let secondSquareStart = analyzeSquare(firstSquareStart, true);
	let thirdSquareStart = analyzeSquare(secondSquareStart, false);	

	return grid;
}

function CellNumber(cellGrid,cellWidth,cellHeight){
	let pixelToFind = new Pixel(dataArray[0],dataArray[1],dataArray[2],dataArray[3]);

	this.getExtremes = function(cellGrid,cellWidth,cellHeight){
		let topLine;
		let topFound = false;
		let bottomLine = 0;
		let leftLine = cellWidth;
		let rightLine = 0;

		for(let r=0; r<cellHeight; r++){
			for(let c=0; c<cellWidth; c++){
				if(cellGrid[r][c].equalsOtherPixel(pixelToFind)){
					if(!topFound){ topLine = r; topFound = true; }	
					if(r>bottomLine) bottomLine = r;
					if(c>rightLine) rightLine = c;
					if(c<leftLine) leftLine = c;
				}
			}
		}

		let extremes = topFound ? [topLine,rightLine,bottomLine,leftLine] : null;
		return extremes;		
	};

	this.pixelsGrid = (function(getExtremes,cellGrid,cellWidth,cellHeight){
		let extremes = getExtremes(cellGrid,cellWidth,cellHeight);
		if(extremes==null) return null;

		let topLine = extremes[0];
		let rightLine = extremes[1];
		let bottomLine = extremes[2];
		let leftLine = extremes[3];
        
		let numberPixelsGrid = [];
		numberPixelsGrid.length = bottomLine-topLine+1;
		for(let i=0; i<numberPixelsGrid.length; i++){
			numberPixelsGrid[i] = [];
			numberPixelsGrid[i].length = rightLine-leftLine+1;
		}		
		
		let x = 0;
		let y = 0;
		for(let r=0; r<numberPixelsGrid.length; r++){
			for(let c=0; c<numberPixelsGrid[0].length; c++){
				numberPixelsGrid[r][c] = cellGrid[topLine+y][leftLine+x];
				x++;
			}
			x = 0;
			y++;
		}
		return numberPixelsGrid;
	})(this.getExtremes,cellGrid,cellWidth,cellHeight);

	this.getValue = function(pixelsGrid){
		let multiplier = canvas.width/2000;
		let errorMargin = Math.round(2*multiplier);
		let value;
		
		function analyzeLineToSearchNumberPattern(lineType,number,offset){
			let lineToAnalyzeIndex;
			let startLineIndex = 0 + errorMargin;
			let endLineIndex;
			let isInputNumber = true;

			if(lineType=="col"){
				endLineIndex = pixelsGrid.length-errorMargin;
				if(number==1) lineToAnalyzeIndex = pixelsGrid[0].length-1;
				for(let r=startLineIndex; r<endLineIndex; r++){
					if(!pixelsGrid[r][lineToAnalyzeIndex].equalsOtherPixel(pixelToFind)){
						isInputNumber = false;
						break;
					}
				}
			}else if(lineType=="row"){
				endLineIndex = pixelsGrid[0].length-errorMargin;
				if(number==2) lineToAnalyzeIndex = pixelsGrid.length-1;
 				if(number==4) lineToAnalyzeIndex = Math.floor(pixelsGrid.length*0.71);
 				if(number==7 || number==5) lineToAnalyzeIndex = 0;
				if(offset==undefined) offset = 0; 
				for(let c=startLineIndex+offset; c<endLineIndex-offset; c++){
					if(!pixelsGrid[lineToAnalyzeIndex][c].equalsOtherPixel(pixelToFind)){
						isInputNumber = false;
						break;
					}
				}
			}

			return isInputNumber;
		}
		
		if(pixelsGrid==null) return 0;
		value = 1;
		if(analyzeLineToSearchNumberPattern("col",value)) return value;
		value = 2;
		if(analyzeLineToSearchNumberPattern("row",value)) return value;
		value = 4;
		if(analyzeLineToSearchNumberPattern("row",value)) return value;
		value = 7;
		if(analyzeLineToSearchNumberPattern("row",value)) return value;
		value = 5;
		if(analyzeLineToSearchNumberPattern("row",value,Math.round(6*multiplier))) return value;

		let middleRowIndex = Math.floor(pixelsGrid.length/2);
		let gapTopIndex;
		let gapBottomIndex;	
		if(pixelsGrid[middleRowIndex][0+errorMargin].equalsOtherPixel(pixelToFind)){
			value = 6;
			return value;
		}else if(pixelsGrid[middleRowIndex][pixelsGrid[0].length-errorMargin].equalsOtherPixel(pixelToFind)){
			value = 9;
			return value;
		}else{
			for(let r=middleRowIndex; r>=0; r--){
				if(pixelsGrid[r][0+errorMargin].equalsOtherPixel(pixelToFind)){
					gapTopIndex = r;
					break;
				}
			}
			for(let r=middleRowIndex; r<pixelsGrid.length; r++){
				if(pixelsGrid[r][0+errorMargin].equalsOtherPixel(pixelToFind)){
					gapBottomIndex = r;
					break;
				}
			}
			if(gapTopIndex && gapBottomIndex){
				let gapLength = gapBottomIndex-gapTopIndex+1;
				if(gapLength>(pixelsGrid.length*0.4)){
					value = 3;
					return value;
				}
			}
		}

		value = 8;
		return value;
	};

	this.value = this.getValue(this.pixelsGrid);

}

function Cell(index){
	this.index = index;
	this.row = (function(index){
		return Math.floor(index/9)+1;
	})(this.index);
	this.col = (function(index){
		return (index%9)+1;
	})(this.index);
	
	this.getDimension = function(axis){
		if(axis==1 || axis==9) return analyzedCanvas.axisOneNineDimension;
		else if(axis==2 || axis==8) return analyzedCanvas.axisTwoEightDimension;
		else if(axis==3 || axis==7) return analyzedCanvas.axisThreeSevenDimension;
		else if(axis==4 || axis==6) return analyzedCanvas.axisFourSixDimension;
		else return analyzedCanvas.axisFiveDimension;
	}
	this.width = this.getDimension(this.col);
	this.height = this.getDimension(this.row);

	this.getFirstPixelIndex = function(row,col,getDimension){
		function getAxisPreviousPixels_cells(axisPosition,getDimension){
			let pixelNumber = 0;
			for(let i=1; i<axisPosition; i++){
				pixelNumber += getDimension(axisPosition-i);
			} 
			return pixelNumber;
		};
		function getAxisPreviousPixels_grid(axisPosition){
			let pixelNumber = analyzedCanvas.borderThickness;
			let internalGridThickness;
			for(let i=1; i<axisPosition; i++){
				internalGridThickness = (i==4 || i==5) ?  analyzedCanvas.internalGrid_inside : analyzedCanvas.internalGrid_outside;
				i%3==0 ? pixelNumber += analyzedCanvas.borderThickness : pixelNumber += internalGridThickness;
			}
			return pixelNumber;
		};

		let rowBeforePixels_cells = getAxisPreviousPixels_cells(col,getDimension);
		let rowBeforePixels_grid = getAxisPreviousPixels_grid(col);
		let rowBeforePixels = rowBeforePixels_grid + rowBeforePixels_cells;

		let colBeforePixels_cells = getAxisPreviousPixels_cells(row,getDimension);
		let colBeforePixels_grid = getAxisPreviousPixels_grid(row);
		let colBeforePixels = colBeforePixels_grid + colBeforePixels_cells;

		return colBeforePixels*(canvas.width*4) + (rowBeforePixels*4);
	};

	this.pixelsGrid = (function(firstPixelIndex,width,height){
		let cellPixels = [];
		cellPixels.length = height;
		for(let i=0; i<cellPixels.length; i++){
    			cellPixels[i] = [];
    			cellPixels[i].length = width;
		}

		let red,green,blue,opacity;
		let i = firstPixelIndex;

		for(let r=0; r<height; r++){
    			for(let c=0; c<width; c++){
        			red = dataArray[i+(c*4)+(r*canvas.width*4)];
        			green = dataArray[(i+1)+(c*4)+(r*canvas.width*4)];
        			blue = dataArray[(i+2)+(c*4)+(r*canvas.width*4)];
        			opacity = dataArray[(i+3)+(c*4)+(r*canvas.width*4)];
    
        			cellPixels[r][c] = new Pixel(red,green,blue,opacity);
    			}
		}
		
		return cellPixels;
	})(this.getFirstPixelIndex(this.row,this.col,this.getDimension),this.width,this.height);

	this.createNumber = function(){
		let cellNumber = new CellNumber(this.pixelsGrid,this.width,this.height);
		this.pixelsGrid = null;

		return cellNumber;
	};
	this.number = this.createNumber();
	
}