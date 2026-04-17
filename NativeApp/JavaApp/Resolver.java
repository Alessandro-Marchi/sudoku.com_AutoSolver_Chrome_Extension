import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;


public class Resolver {
    private static List<Integer> notAllowedNumbers = new ArrayList<>();
    public static int[][] grid = new int[9][9];
    private static List<Integer>[][] possibleNumbers;
    private static int unsolvedBoxes;
    private static boolean powerModeOn = false;
    private static boolean somethingToCheck;
    
    public static void printGrid(int[][] array){
        System.err.println(" --- --- --- --- --- --- --- --- ---");
        for(int i=0; i<array.length; i++){
            for(int i2=0; i2<array[i].length; i2++){
                System.err.print("| " + array[i][i2] + " ");
            }
            System.err.println("| \n --- --- --- --- --- --- --- --- ---");
        }
    }
    
    public static void start(){
        createEmptyPossibleNumbersGrid();
        setInitialUnsolvedBoxesNumber();
        
        printGrid(grid);
        
        resolve();
        if(unsolvedBoxes>0){
            boolean forcingResult = pairsForcingTest();
            if(!forcingResult){
                System.err.println("SUDOKU NON RISOLVIBILE DA QUESTO PROGRAMMA");
                return;
            }
        }
        
        printGrid(grid);
    }
    
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static void resolve(){
        somethingToCheck = true;
        outer:
        while(somethingToCheck){                                          /* partiamo dando per scontato che ci sia qualcosa da controllare */
            System.err.println("------------------------NUOVO CICLO DI RESOLVE()------------------------");
            System.err.println(unsolvedBoxes + " caselle da risolvere");
            for(int i=0; i<grid.length; i++){
                for(int i2=0; i2<grid[i].length; i2++){
                    List<Integer> possibleNumbersPre = new ArrayList<>(possibleNumbers[i][i2]);
                    checkCasella(grid[i][i2],i,i2);                       /* questa riempie la lista dei notAllowedNumbers per la casella */
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
                    if(possibleNumbersPre.isEmpty()){
                        savePossibleNumbers(getPossibleNumbers(),i,i2);     /* al primo giro salvo i posNums a partire dai NotAllowed di checkCasella() */
//                        System.err.println("SALVATI I POSSIBLE NUMBERS DELLA CASELLA IN RIGA " + i + ", COLONNA " + i2 + " -->" + possibleNumbers[i][i2]);
                    }else{
                        for(int num:notAllowedNumbers){     /* nei giri dopo, rimuovo dai posNums aggiornati dai metodi i nuovi NotAllowed (se presenti)*/
                            possibleNumbersPre.remove((Integer)num);
                        }
                        savePossibleNumbers(possibleNumbersPre,i,i2);                                        /* e salvo il risultato come nuovi PosNums */
//                        System.err.println("SALVATI I POSSIBLE NUMBERS DELLA CASELLA IN RIGA " + i + ", COLONNA " + i2 + " -->" + possibleNumbers[i][i2]);
                    }
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/

                    notAllowedNumbers.clear();                            /* pulisco per la prossima casella */
                    if(possibleNumbers[i][i2].size()==1){                        /* se trova casella con singolo valore possibile lo mette */
                        grid[i][i2] = possibleNumbers[i][i2].get(0);
                        unsolvedBoxes--;
                        System.err.println("NUMERO TROVATO: " + grid[i][i2] + " in RIGA " + i + ", COLONNA " + i2 + ". RILANCIO RESOLVE()");
                        continue outer;
                    }
                }
            }
            if(unsolvedBoxes==0){
                System.err.println("Sudoku risolto!");
                return;
            }
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
            System.err.println("Sudoku complicato... provo con più metodi...");

            boolean condition = true;
            while(condition){
                Boolean checkColonneResult = checkColonnePossibleNumbers();
                if(checkColonneResult!=null){
                    if(checkColonneResult){
                        continue outer;
                    }
                }else{
                    condition = false;
                }
            }
            condition = true;
            while(condition){
                Boolean checkRigheResult = checkRighePossibleNumbers();
                if(checkRigheResult!=null){
                    if(checkRigheResult){
                        continue outer;
                    }
                }else{
                    condition = false;
                }
            }
            condition = true;
            while(condition){
                Boolean checkQuadratoResult = checkQuadratoPossibleNumbers();
                if(checkQuadratoResult!=null){
                    if(checkQuadratoResult){
                        continue outer;
                    }
                }else{
                    condition = false;
                }
            }
            if(checkQuadratoDispositions()){
                continue;
            }
            somethingToCheck = false;                                    /* nessun metodo ha trovato risultato, esco dal ciclo (per evitare crash) */
        }
    }
    
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static void setInitialUnsolvedBoxesNumber(){
        for(int r=0; r<9; r++){
            for(int c=0; c<9; c++){
                if(grid[r][c]==0){
                    unsolvedBoxes++;
                }
            }
        }
    }
    
    public static void checkCasella(int num, int riga, int colonna){
        if(num==0){                             
            checkQuadrato(riga, colonna);                                       /* controllo il quadrato per aggiungere a notAllNumbs i numeri presenti */
            checkRiga(riga);
            checkColonna(colonna);
        }else{
            notAllowedNumbers.addAll(Arrays.asList(1,2,3,4,5,6,7,8,9));         /* se c'è già un numero, nessuno è possibile */
        }
    }
    
    public static void checkRiga(int riga){
        for(int i=0; i<9; i++){
            if(grid[riga][i]!=0 && !notAllowedNumbers.contains(grid[riga][i])){
                notAllowedNumbers.add(grid[riga][i]);
            }
        }
    }
    
    public static void checkColonna(int colonna){
        for(int i=0; i<9; i++){
            if(grid[i][colonna]!=0 && !notAllowedNumbers.contains(grid[i][colonna])){
                notAllowedNumbers.add(grid[i][colonna]);
            }
        }
    }
    
    public static void checkQuadrato(int riga, int colonna){
        int primaRiga = findFirst(riga);
        int primaColonna = findFirst(colonna);
        
        for(int r=primaRiga; r<(primaRiga+3);r++){
            for(int c=primaColonna; c<(primaColonna+3); c++){
                if(grid[r][c]!=0){
                    notAllowedNumbers.add(grid[r][c]);
                }
            }
        }
    }
    
    public static int findFirst(int posizione){
        int first;
        if(posizione<=2){
            first = 0;
        }else if(posizione<=5 && posizione>=3){
            first = 3;
        }else{
            first = 6;
        }
        return first;
    }
    
    public static List<Integer> getPossibleNumbers(){               /* mi restituisce la lista con tutti i num possibili da 1 a 9 meno i notAllowed */
        List<Integer> possibleNumbers = new ArrayList<>();
        for(int i=1; i<=9; i++){
            if(!notAllowedNumbers.contains(i)){
                possibleNumbers.add(i);
            }
        }
        return possibleNumbers;
    }
    
    public static void createEmptyPossibleNumbersGrid(){
        possibleNumbers = new List[9][9];
        for(int r=0; r<9; r++){
            for(int c=0; c<9; c++){
                possibleNumbers[r][c] = new ArrayList<>();
            }
        }
    }
    
    public static void savePossibleNumbers(List<Integer> posNums, int riga, int colonna){
        possibleNumbers[riga][colonna] = posNums;
    }

    
/*---- powerModeOFF --> controllo se in una colonna c'è solo un'occorrenza di un possibleNumber (HiddenSingles)----*/
/*---- powerModeON --> controllo se in una colonna ci sono due coppie di possibleNumbers solo nelle stesse due caselle (HiddenPairs) ----*/
    public static Boolean checkColonnePossibleNumbers(){
        System.err.println("Lancio checkColonnePossibleNumbers() con PowerModeOn = " + powerModeOn);
        List<Integer> fullList = new ArrayList<>();  /* creo una lista per tutti i numeri possibili delle caselle di una colonna */ 
        int counter = 0;

        for(int c=0; c<9; c++){                             
            for(int r=0; r<9; r++){
                fullList.addAll(possibleNumbers[r][c]);     /* aggiungo tutti i numeri dellla liste di ogni casella */
            }
            for(int num=1; num<=9; num++){                  /* per ogni num (1-9) controllo quante volte c'è nella colonna */
                for(int i=0; i<fullList.size(); i++){
                    if(fullList.get(i)==num){
                        counter++;
                    }
                } 
                if(counter==1){                             /* se c'è solo una volta scopro dove e lo salvo */
                    for(int r=0; r<9; r++){
                        if(possibleNumbers[r][c].contains(num)){
                            grid[r][c] = num; 
                            System.err.println("SONO METODO CHECK COLONNA E HO TROVATO " + num + ", in posizione: " + r + ", " + c);
                            unsolvedBoxes--;
                            return true;
                        }
                    }
                }
                if(powerModeOn && counter==2){            /* se c'è due volte devo controllare con enhancedMode(). NB solo se powerMode è attiva */
    //                    System.err.println("Lancio enhancedMode() per numero " + num + " della colonna " + c);
                        if(enhancedMode("C",num,-1,c)){   /* se enhancedMode() trova risultato si entra nell'if */
                            /* NB--> "-1" come riga è perchè tanto non verrà usato, sta per riga inesistente */
                            System.err.println("Disattivo powerMode");
                            powerModeOn = false;
                            return true;                  /* enhancedMode() ha trovato risultato, disattivo powerMode e si esce dal metodo */     
                        }
                }
                counter = 0;
            }
            fullList.clear();                             /* pulisco la fullList che servirà per la prossima colonna */
        }
        System.err.println("Metodo checkColonnePossibleNumbers() non trova soluzione...");
        
        if(powerModeOn){                                    /* qua so che è andata anche la enhancedMode() e non ha trovato risultato */
            System.err.println("Ho provato anche con powerMode senza risultati... provo col prossimo metodo");
            powerModeOn = false;
            return null;                                    /* termino finalmente il metodo senza andare diretto al prossimo ciclo */
        }                                                   /* cosi prosegue il flusso di resolve()... */
        
        System.err.println("Attivo powerMode");
        powerModeOn = true;
        return false;                                       /* prossimo giro del miniciclo in resolve(), riparte con powerMode=true */
    }    
    
/*---- powerModeOFF --> controllo se in una riga c'è solo un'occorrenza di un possibleNumber (HiddenSingles)----*/
/*---- powerModeON --> controllo se in una riga ci sono due coppie di possibleNumbers solo nelle stesse due caselle (HiddenPairs) ----*/
    public static Boolean checkRighePossibleNumbers(){
        System.err.println("Lancio checkRighePossibleNumbers() con PowerModeOn = " + powerModeOn);
        List<Integer> fullList = new ArrayList<>();  /* creo una lista per tutti i numeri possibili delle caselle di una riga */ 
        int counter = 0;

        for(int r=0; r<9; r++){                             
            for(int c=0; c<9; c++){
                fullList.addAll(possibleNumbers[r][c]);     /* aggiungo tutti i numeri dellla liste di ogni casella */
            }
            for(int num=1; num<=9; num++){                  /* per ogni num (1-9) controllo quante volte c'è nella riga */
                for(int i=0; i<fullList.size(); i++){
                    if(fullList.get(i)==num){
                        counter++;
                    }
                } 
                if(counter==1){                             /* se c'è solo una volta scopro dove e lo salvo */
                    for(int c=0; c<9; c++){
                        if(possibleNumbers[r][c].contains(num)){
                            grid[r][c] = num; 
                            System.err.println("SONO METODO CHECK RIGA E HO TROVATO " + num + ", in posizione: " + r + ", " + c);
                            unsolvedBoxes--;                     
                            return true;
                        }
                    }
                }
                if(powerModeOn && counter==2){            /* se c'è due volte devo controllare con enhancedMode(). NB solo se powerMode è attiva */
//                    System.err.println("Lancio enhancedMode() per numero " + num + " della riga " + r);
                    if(enhancedMode("R",num,r,-1)){       /* se enhancedMode() trova risultato si entra nell'if */
                        /* NB -1 come colonna è perchè tanto non verrà usato, non mi serve */
                        System.err.println("Disattivo powerMode");
                        powerModeOn = false;
                        return true;                      /* enhancedMode() ha trovato risultato, disattivo powerMode e si esce dal metodo */        
                    }
                }
                counter = 0;
            }
            fullList.clear();
        }
        System.err.println("Metodo checkRighePossibleNumbers() non trova soluzione...");
        
        if(powerModeOn){                                              /* qua so che è andata anche la enhancedMode() e non ha trovato risultato */
            System.err.println("Ho provato anche con powerMode senza risultati... provo col prossimo metodo");
            powerModeOn = false;
            return null;                                              /* termino finalmente il metodo senza andare diretto al prossimo ciclo */
        }                                                             /* cosi prosegue il flusso di resolve()... */
        
        System.err.println("Attivo powerMode");
        powerModeOn = true;
        return false;                                                 /* prossimo giro del miniciclo in resolve(), riparte con powerMode=true */
    }
    
/*---- powerModeOFF --> controllo se in un quadrato c'è solo un'occorrenza di un possibleNumber (HiddenSingles)----*/
/*---- powerModeON --> controllo se in un quadrato ci sono due coppie di possibleNumbers solo nelle stesse due caselle (HiddenPairs)----*/
    public static Boolean checkQuadratoPossibleNumbers(){
        System.err.println("Lancio checkQuadratoPossibleNumbers() con PowerModeOn = " + powerModeOn);
        List<Integer> fullList = new ArrayList<>();              /* creo una lista per tutti i numeri possibili delle caselle di un quadrato */ 
        int pr = 0;                    /* prima riga del quadrato */
        int pc = 0;                    /* prima colonna del quadrato */
        int currentSquareNumber = 1;   /* scorro quadrati andando a capo alla fine della linea */
        int counter = 0;
        
        while(currentSquareNumber<=9){
            for(int r=pr; r<(pr+3); r++){
                for(int c=pc; c<(pc+3); c++){
                    fullList.addAll(possibleNumbers[r][c]);             /* aggiungo tutti i numeri delle liste di ogni casella del quadrato */
                }                                                       /* NB. caselle piene hanno notAllowedNumbers tutti, quindi possible nessuno */
            }
            for(int num=1; num<=9; num++){                  /* per ogni num (1-9) controllo quante volte c'è nella colonna */
                for(int i=0; i<fullList.size(); i++){
                    if(fullList.get(i)==num){
                        counter++;
                    }
                } 
                if(counter==1){                             /* se c'è solo una volta scopro dove e lo salvo */
                    for(int r=pr; r<(pr+3); r++){
                        for(int c=pc; c<(pc+3); c++){
                            if(possibleNumbers[r][c].contains(num)){
                                grid[r][c] = num;
                                System.err.println("SONO METODO CHECK QUADRATO E HO TROVATO " + num + " in posizione: " + r + ", " + c);
                                unsolvedBoxes--;
                                return true;
                            }
                        }
                    }
                    
                }
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
                if(powerModeOn && counter==2){                /* se c'è due volte devo controllare con enhancedMode(). NB solo se powerMode è attiva */
//                    System.err.println("Lancio enhancedMode() per numero " + num + " del quadrato " + currentSquareNumber);
                    if(enhancedMode("Q",num,pr,pc)){          /* se enhancedMode() trova risultato si entra nell'if */
                        System.err.println("Disattivo powerMode");
                        powerModeOn = false;
                        return true;                          /* enhancedMode() ha trovato risultato, disattivo powerMode e si esce dal metodo */
                    }
                }
/*------------------------------------------------------------------------------------------------------------------------------------------------------*/
                counter = 0;
            }
            fullList.clear();                                         /* pulisco fullList per prossimo quadrato */
            
            pc = pc+3;                                                /* meccanismo per scorrere fra i quadrati */
            if(currentSquareNumber==3 || currentSquareNumber==6){
                pr = pr+3;
                pc = 0;
            }
            currentSquareNumber++;
        }
        System.err.println("Metodo checkQuadratoPossibleNumbers() non trova soluzione...");
        
        if(powerModeOn){                                              /* qua so che è andata anche la enhancedMode() e non ha trovato risultato */
            System.err.println("Ho provato anche con powerMode senza risultati... provo col prossimo metodo");
            powerModeOn = false;
            return null;                                              /* termino finalmente il metodo senza andare diretto al prossimo ciclo */
        }                                                             /* cosi prosegue il flusso di resolve()... */
        
        System.err.println("Attivo powerMode");
        powerModeOn = true;
            return false;                                             /* prossimo giro del miniciclo in resolve(), riparte con powerMode=true */
    }

/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/
    
    public static boolean enhancedMode(String controlType, int num, int riga1, int colonna1){
        int[][] positionsNum1 = trovaPosizioni(controlType,num,riga1,colonna1); /* salvo le 2 posizioni del num in array bidim. {{riga1,col1},{riga2,col2}} */
        int counter = 0;
        
        for(int n=1; n<=9; n++){                                                /* ciclo i numeri da 1 a 9 */
            if(n==num){                                                         /* evitando il primo numero già salvato */
                continue;
            }
            switch(controlType){
                case "Q" :  for(int r=riga1; r<(riga1+3); r++){                 /* ciclo le liste dei possibleNumbers delle varie caselle del quadrato */
                                for(int c=colonna1; c<(colonna1+3); c++){
                                    if(possibleNumbers[r][c].contains(n)){      /* se la lista contiene il numero in esame aumenta counter */
                                        counter++;
                                    }
                                }
                            }
                            break;
                case "C" :  for(int r=0; r<9; r++){                             /* ciclo le liste dei possibleNumbers delle varie caselle della colonna */
                                if(possibleNumbers[r][colonna1].contains(n)){   /* se la lista contiene il numero in esame aumenta counter */
                                    counter++;
                                }
                            }
                            break;
                case "R" :  for(int c=0; c<9; c++){                             /* ciclo le liste dei possibleNumbers delle varie caselle della riga */
                                if(possibleNumbers[riga1][c].contains(n)){      /* se la lista contiene il numero in esame aumenta counter */
                                    counter++;
                                }
                            }
                            break;
                default :   System.err.println("ERRORE - tipo di controllo non valido");
            }
            
            if(counter==2){                         /* se trovo un secondo numero (fra i possibleNumbers delle caselle in esame) presente due volte */
                int[][] positionsNum2 = trovaPosizioni(controlType,n,riga1,colonna1);   /* salvo le 2 posizioni del num in array bidimensionale */   
                /* il prossimo if è per controllare che nelle due caselle del primo numero checkato che siano numeri da pulire (oltre a lo stesso e il potenziale
                altro. Se è così ha senso controllare anche che combacino le posizioni */
                if(possibleNumbers[positionsNum1[0][0]][positionsNum1[0][1]].size()>2 || possibleNumbers[positionsNum1[1][0]][positionsNum1[1][1]].size()>2){
                    if(checkSamePositions(positionsNum1, positionsNum2, num, n)){
                        return true;     /* prima check che almeno uno dei due numeri abbia più di 2 possibleNumbers, altrimenti inutile */
                    }                    /* poi check se i due numeri sono nelle due stesse caselle */
                }                        /* se si risultato ottenuto e ritorno true (via al prossimo ciclo) */
            }
            counter = 0;
        }
        return false;                    
    }

    public static int[][] trovaPosizioni(String controlType, int num, int firstRow, int firstCol){
        int[][] posizioni = new int[2][2];
        int positionNumber = 0;
        
        switch(controlType){
            case "Q" :  for(int r=firstRow; r<(firstRow+3); r++){    /* ciclo il quadrato e salvo le posizioni delle due occorrenze del numero in esame */
                            for(int c=firstCol; c<(firstCol+3); c++){
                                if(possibleNumbers[r][c].contains(num)){
                                    posizioni[positionNumber][0] = r;
                                    posizioni[positionNumber][1] = c;
                                    positionNumber++;                        /* trucchetto per passare alla seconda posizione dell'array bidimensionale */
                                }
                            }
                        }
                        break;
            case "C" :  for(int r=0; r<9; r++){                       /* ciclo la colonna e salvo le posizioni delle due occorrenze del numero in esame */
                                if(possibleNumbers[r][firstCol].contains(num)){
                                    posizioni[positionNumber][0] = r;
                                    posizioni[positionNumber][1] = firstCol;
                                    positionNumber++;                        /* trucchetto per passare alla seconda posizione dell'array bidimensionale */
                                }
                        }
                        break;
            case "R" :  for(int c=0; c<9; c++){                          /* ciclo la riga e salvo le posizioni delle due occorrenze del numero in esame */
                            if(possibleNumbers[firstRow][c].contains(num)){
                                posizioni[positionNumber][0] = firstRow;
                                posizioni[positionNumber][1] = c;
                                positionNumber++;                            /* trucchetto per passare alla seconda posizione dell'array bidimensionale */
                            }
                        }
                        break;
            default : System.err.println("ERRORE - tipo di controllo non valido");
        };
        return posizioni;
    }

    public static boolean checkSamePositions(int[][] posizioniNum1, int[][] posizioniNum2, int num1, int num2){
        int[] pos1num1 = posizioniNum1[0];                      /* salvo le due posizioni del primo numero */
        int riga1num1 = pos1num1[0];
        int col1num1 = pos1num1[1];
        int[] pos2num1 = posizioniNum1[1];
        int riga2num1 = pos2num1[0];
        int col2num1 = pos2num1[1];
        
        int[] pos1num2 = posizioniNum2[0];                      /* salvo le due posizioni del secondo numero */
        int riga1num2 = pos1num2[0];
        int col1num2 = pos1num2[1];
        int[] pos2num2 = posizioniNum2[1];
        int riga2num2 = pos2num2[0];
        int col2num2 = pos2num2[1];
        
        if(riga1num1==riga1num2 && col1num1==col1num2){        /* se la prima coppia ha la stessa posizione */
            if(riga2num1==riga2num2 && col2num1==col2num2){    /* check se anche la secondo ha la stessa posizione */
                System.err.println("---------------------------------------------------------------------");
                System.err.println("Questo è un caso su cui agire:");
                System.err.println("riga " + riga1num1 + ", colonna " + col1num1);
                System.err.println("riga " + riga2num1 + ", colonna " + col2num1);
                System.err.println("sono le uniche posizioni possibili nell'ambiente controllato per i numeri " + num1 + " e " + num2);
                System.err.println("---------------------------------------------------------------------");
                possibleNumbers[riga1num1][col1num1].clear();                             /* RISULTATO OTTENUTO (dentro il doppio if) */
                possibleNumbers[riga2num1][col2num1].clear();                             /* pulisco le liste dei possibleNumbers delle due caselle */
                possibleNumbers[riga1num1][col1num1].addAll(Arrays.asList(num1,num2));    /* ed inserisco solo i due numeri in questione */
                possibleNumbers[riga2num1][col2num1].addAll(Arrays.asList(num1,num2));
                System.err.println("Ho pulito i possible numbers della caselle in (riga " + riga1num1 + ", col " + col1num1 + ") e (riga " + riga2num1 + ", col " + col2num1 + ")");
                return true;
            }
        }
        return false;
    }
    
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/

/*----Cerca pattern sameRow/sameCol fra i posNums nei vari quadrati per poi pulire il resto della row/col (PointingPairs - Box-Line Reduction)----*/
    public static boolean checkQuadratoDispositions(){
        System.err.println("Lancio checkQuadratoDispositions() e controllo tutta la griglia");
        int currentSquareNumber = 1;
        int pr = 0;
        int pc = 0;
        boolean somethingDeleted = false;  /* questo diventa true se trovo almeno un possible number da cancellare nella griglia */
        
        while(currentSquareNumber<=9){
//            System.err.println("---------------QUADRATO" + currentSquareNumber + "---------------");
            List<Integer> numbersToCheck = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9));
            for(int r=pr; r<(pr+3); r++){
                for(int c=pc; c<(pc+3); c++){
                    if(possibleNumbers[r][c].isEmpty()){
                        numbersToCheck.remove((Integer)grid[r][c]); /* rimuovo dai numeri da controllare(1-9) quelli già settati nel quadrato */
                    }
                }
            }
            for(int numToCheck:numbersToCheck){
                /*SALVO LE VARIE POSIZIONI NEL QUADRATO DEL NUMERO CICLATO IN QUESTO MOMENTO*/
                List<Integer[]> numberPositions = saveNumberPositions(numToCheck, pr, pc);
//                System.err.println("-----Posizioni del numero " + numToCheck + "-----");
//                for(Integer[] posizione:numberPositions){
//                    System.err.println("Riga " + posizione[0] + " - Colonna " + posizione[1]);
//                }
                /*CONTROLLO SE STESSA RIGA O COLONNA-> se trova scatta pulizia*/
                int[] commonLine = findCommonRowCol(numberPositions); 
                if(commonLine[0]!=-1){
//                    System.err.println("RIGA COMUNE: " + commonLine[0]);
                    /*qua scatta pulizia riga*/
                    if(cleanLine("riga",commonLine[0],numToCheck,pc)){
                        somethingDeleted = true;
                    }
                }else if(commonLine[1]!=-1){
//                    System.err.println("COLONNA COMUNE: " + commonLine[1]);
                    /*qua scatta pulizia colonna*/
                    if(cleanLine("colonna",commonLine[1],numToCheck,pr)){
                        somethingDeleted = true;
                    }
                }
            }
            pc = pc+3;
            if(currentSquareNumber==3 || currentSquareNumber==6){
                pr = pr+3;
                pc = 0;
            }
            currentSquareNumber++;
        }
        String message = somethingDeleted ? "Risultato trovato, avanzamento possibile" : "Nessun risultato, tento un forcing test...";
        System.err.println(message);
        return somethingDeleted;
    }
    
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/

    public static List<Integer[]> saveNumberPositions(int numToCheck, int pr, int pc){
                List<Integer[]> posizioni = new ArrayList<>();
                for(int r=pr; r<(pr+3); r++){
                    for(int c=pc; c<(pc+3); c++){
                        if(possibleNumbers[r][c].contains(numToCheck)){
                            posizioni.add(new Integer[]{r,c});
                        }
                    }
                }
                return posizioni;
    }
    
    public static int[] findCommonRowCol(List<Integer[]> numberPositions){
        int commonRow = -1;
        int commonCol = -1;
        boolean firstIteration = true;
        for(Integer[] posizione:numberPositions){
            if(firstIteration){
                commonRow = posizione[0];
                commonCol = posizione[1];
                firstIteration = false;
                continue;
            }
            if(posizione[0]!=commonRow){
                commonRow = -1;
            }
            if(posizione[1]!=commonCol){
                commonCol = -1;
            }
        }
        int[] result = new int[]{commonRow,commonCol};
        return result;
    }
    
    public static boolean cleanLine(String lineType, int lineNumber, int num, int firstLine){
        boolean somethingToClean = false;
        if(lineType.equals("riga")){
            for(int c=0; c<9; c++){
                if(c>=firstLine && c<(firstLine+3)){
                    continue;
                }
                if(possibleNumbers[lineNumber][c].contains(num)){
                    somethingToClean = true;
                    possibleNumbers[lineNumber][c].remove((Integer)num);
                    System.err.println("Ho rimosso il num " + num + " dai possibleNumbers della casella in riga " + lineNumber + ", colonna " + c);
                    System.err.println("Possible numbers aggiornati: " + possibleNumbers[lineNumber][c]);
                }
            }
        }
        if(lineType.equals("colonna")){
            for(int r=0; r<9; r++){
                if(r>=firstLine && r<(firstLine+3)){
                    continue;
                }
                if(possibleNumbers[r][lineNumber].contains(num)){
                    somethingToClean = true;
                    possibleNumbers[r][lineNumber].remove((Integer)num);
                    System.err.println("Ho rimosso il num " + num + " dai possibleNumbers della casella in riga " + r + ", colonna " + lineNumber);
                    System.err.println("Possible numbers aggiornati: " + possibleNumbers[r][lineNumber]);
                }
            }
        }
        return somethingToClean;
    }
    
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/
/*-----------------------------------------------------------------------------------------------------------------------------------------------------*/
    
    public static boolean pairsForcingTest(){
        for(int r=0; r<9; r++){
            for(int c=0; c<9; c++){
                if(possibleNumbers[r][c].size()==2){                            /* trovo le celle bivalue */
                    System.err.println("TESTO LA CELLA BIVALUE IN -> R" + r + "C" + c + ": " + possibleNumbers[r][c]);
                    if(casellaForcingTest(possibleNumbers[r][c],r,c)){
                        return true;                                    /* tornerà true solo se casellaForcingTest() trova true per uno dei due valori */
                    }
                }
            }
        }
        return false;
    }
    
    public static boolean casellaForcingTest(List<Integer> bivalueList, int riga, int colonna){
        for(int value:bivalueList){
            if(singleNumberForcingTest(value, riga, colonna)){
                return true;
            }
        }
        System.err.println("Ho testato entrambi i valori della casella in R" + riga + "C" + colonna + " senza risultati, avanti con la prossima...");
        return false;
    }
    
    public static boolean singleNumberForcingTest(int num, int riga, int colonna){
        int backUpUnsolvedBoxes = unsolvedBoxes;
        int[][] backUpGrid = new int[9][9];                                             /* inizializzo griglia di backUp */
        List<Integer>[][] backUpPossibleNumbers = new List[9][9];                       /* inizializzo griglia dei possibleNumbers di backUp */ 
        for(int r=0; r<9; r++){
            for(int c=0; c<9; c++){
                backUpGrid[r][c] = grid[r][c];                                          /* ciclandole riempio le due griglie con i valori attuali */
                backUpPossibleNumbers[r][c] = new ArrayList<>(possibleNumbers[r][c]);
            }
        }
        
        System.err.println("Provo a forzare il numero " + num + " nella cella in R" + riga + "C" + colonna);
        grid[riga][colonna] = num;                                                      /* forzo il numero in input e vedo se risolve */
        unsolvedBoxes--;
        resolve();
        
        if(unsolvedBoxes==0){
            System.err.println("Forzando il numero " + num + " non trovo contraddizioni");
            return true;
        }
        
        System.err.println("Ho testato il numero " + num + " ma trovo contraddizioni, ri-setto configurazione griglie pre forcing test...");
        System.err.println("Ri-setto numero caselle da risolvere...");
        unsolvedBoxes = backUpUnsolvedBoxes;
        grid = backUpGrid;
        possibleNumbers = backUpPossibleNumbers;
        return false;
    }
}
