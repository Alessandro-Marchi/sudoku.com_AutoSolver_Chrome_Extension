import java.io.*;
import java.util.Arrays;
import java.io.InputStream;

public class Communicator {
	public static InputStream stdin = System.in;
	public static OutputStream stdout = System.out;	

	public static void start() throws Exception {
		fillGridWithChromeInputMessage();

		Resolver.start();
		System.err.println("Elaborazione griglia effettuata");

		sendOutputMessageToChrome();
	}

	//------------------------------------------------------------------------------------------
	public static void fillGridWithChromeInputMessage() throws Exception {
		int messageLength = getMessageLength();	
		byte[] byteArrayMessage = stdin.readNBytes(messageLength);
		System.err.println("Byte-message-input: " + Arrays.toString(byteArrayMessage));

		int[] arrayInput = createInputArray(byteArrayMessage);
        	System.err.println("Array-input: " + Arrays.toString(arrayInput));

		
        	fillGridWithInput(arrayInput);
        	System.err.println("Griglia (filled with input):");
	}

	public static int getMessageLength() throws Exception{
		byte[] lengthArray = stdin.readNBytes(4);
		System.err.println("Input-message-length (4 byte little-endian): " + Arrays.toString(lengthArray));

		int messageLength = lengthArray[0]>=0?lengthArray[0]:256+lengthArray[0];
		System.err.println("Input-message-length (int 32bit): " + messageLength);
		return messageLength;
	}

	public static int[] createInputArray(byte[] byteMessageArray){
		int[] arrayInput = new int[81];
        	for(int i=0, j=0; i<byteMessageArray.length; i++){
            		if(i%2!=0){
                		arrayInput[j] = byteMessageArray[i]-48;
                		j++;
            		}
        	}
		return arrayInput;
	}

	public static void fillGridWithInput(int[] arrayInput){
		for(int r=0, i=0; r<9; r++){
            		for(int c=0; c<9; c++){
                		Resolver.grid[r][c] = arrayInput[i];
             		   	i++;
            		}
        	}
	}

	//------------------------------------------------------------------------------------------
	public static void sendOutputMessageToChrome() throws Exception {
		byte[] solution = createOutputArray();
        	System.err.println("Array-output: " + Arrays.toString(solution));
        
		sendSolutionMessage(solution);
	}

	public static byte[] createOutputArray(){
		byte[] solution = new byte[81];
        
        	for(int r=0, i=0; r<9; r++){
            		for(int c=0; c<9; c++){
                		solution[i] = (byte)Resolver.grid[r][c];
                		i++;
            		}
        	}
		return solution;
	}

	public static void sendSolutionMessage(byte[] solutionArray) throws Exception {
		String jsonTemplate = "{\"solution\":[0" + ",0".repeat(80) + "]}";
        	System.err.println("JSON template: " + jsonTemplate);

		       
        	byte[] outMessage = new byte[4+jsonTemplate.length()];        
        	outMessage[0] = -80;
          
        	for(int i=0, j=4, k=0; i<jsonTemplate.length(); i++, j++){
            		if(jsonTemplate.charAt(i)!='0'){
                		outMessage[j] = (byte)jsonTemplate.charAt(i);
            		}else{
                		outMessage[j] = (byte)(solutionArray[k]+48);
                		k++;
            		}
        	}	
		
		System.err.println("Byte-message-output: " + Arrays.toString(outMessage));
		stdout.write(outMessage);
	}
}