import java.io.*;
import java.util.*;

public class pass1_macro {

	public static void main(String[] args) {
		
		FileReader fr = null;
		BufferedReader br =  null;		
		try {
			String inputFile ="input_macro.txt";
			fr = new FileReader(inputFile);
			br = new BufferedReader(fr);
			
			LinkedHashMap<String,Integer> MNT = new LinkedHashMap<String,Integer>();
			ArrayList<LinkedHashMap<String,String>> ALA = new ArrayList<LinkedHashMap<String,String>>();
			ArrayList<String> MDT = new ArrayList<String>();
			
			String ALAoutput = "ALA.txt";
			
			FileWriter f2 = null; 
			BufferedWriter b2 = null; 
			
			f2 = new FileWriter(ALAoutput);
			b2 = new BufferedWriter(f2);
			String sCurrentLine;
			int MNTloc = 0;
			int MDTloc = 0; 
			int isMacro = 0;
			int macroLine = 0 ;
			int start = 0;
		while((sCurrentLine = br.readLine()) != null ) {
		
		String[] s = sCurrentLine.split("\\s+");
		
		if(s.length < 2) continue;
		
		if(s[1].equals("MACRO") && isMacro == 0 ) {
				isMacro +=1 ;
				macroLine = 1;
				continue;
			}	
            if( isMacro != 0 ) {
            	
            	if(s[1].equals("MACRO")) {
            		
            		MDT.add(sCurrentLine);
            		MDTloc++;
    				isMacro +=1 ;
    				macroLine = 1;
    				continue;
    			}          		
            	if( s[1].equals("MEND") ) {
            		MDT.add(sCurrentLine);
            		MDTloc++;
            		isMacro -= 1; 
            		if( isMacro == 0) {
            		macroLine = 0;
            		MNTloc++;
            		}
            		continue;
            	}           	
            	if( macroLine == 1 ) {
            	//System.out.println(s[1]+" "+sCurrentLine);
            	MNT.put( s[1] , MDTloc );
            	
            	// Check if this is a nested macro and if the macro name is a parameter of the outer macro
            	String macroName = s[1];
            	if(isMacro > 1 && ALA.size() > 0 && ALA.get(ALA.size() - 1) != null) {
            		// Check if the macro name matches any parameter of the outer macro (most recent in ALA)
            		for (Map.Entry<String,String> m : (ALA.get(ALA.size() - 1)).entrySet()) {
            			if (m.getValue().equals(macroName)) {
            				macroName = m.getKey(); // Replace with parameter placeholder like #0
            				break;
            			}
            		}
            	}
            	
            	// Build MDT line with potentially substituted macro name
            	String mdtLine = " " + macroName;
            	if(s.length >= 3) {
            		mdtLine += " " + s[2];
            	}
            	
            	MDT.add(mdtLine);
            	LinkedHashMap<String,String> temp = new LinkedHashMap<String,String>();
            	
            	if( s.length >= 3 ) { 
            	
            	String[] ss = s[2].split("\\,");
            	int n = ss.length; 
            	int alapointer = 0;
            	for( int i = 0 ; i<n; i++ ) {
            	           			
            			String alaput = "#" + String.valueOf(alapointer);
            			
            			if( ss[i].indexOf("=") != -1 ) {
            			ss[i] = ss[i].split("=")[0];
            			}
            			
            			temp.put(alaput,ss[i]);
            			alapointer++;
            	           		
            	}
            	
            	}
            	if( temp.isEmpty() ) {
            		ALA.add(null);
            	}
            	else {
            		
            		ALA.add(temp);
            		
                 }
            	
            	MDTloc++;
            	macroLine++;
            	continue;
            	}
            	else {
            		
            		String mdtput = "";
            		String[] parts = sCurrentLine.split("\\s+");
            		String opcode = parts.length > 1 ? parts[1] : "";
            		String operands = parts.length > 2 ? parts[2] : "";
            		String[] ss = operands.isEmpty() ? new String[0] : operands.split(",");
            		
            		// Substitute opcode if it's a parameter
            		if(ALA.size() > 0 && ALA.get(ALA.size() - 1) != null) {
            			for (Map.Entry<String,String> m : (ALA.get(ALA.size() - 1)).entrySet()) {
            				if (opcode.equals(m.getValue())) {
            					opcode = m.getKey();
            					break;
            				}
            			}
            		}
            		
            		mdtput = " " + opcode + " ";
            				
            		for( int i = 0; i<ss.length; i++ ) {		
            			if( i > 0 ) mdtput += ",";
            			
            			int op = 0;
            			String token = ss[i].trim();
            			
            			// Check for parameter substitution, including suffix handling (e.g., &S.BREG)
            			// Use the most recently added ALA (current macro being defined)
            			if(ALA.size() > 0 && ALA.get(ALA.size() - 1) != null) {
            			for (Map.Entry<String,String> m : (ALA.get(ALA.size() - 1)).entrySet()) {
            				String paramValue = m.getValue();
            				
            				// Check exact match or match with suffix (e.g., &S in &S.BREG)
    						if (token.equals(paramValue)) {
    							mdtput += m.getKey(); 
    							op = 1;
    							break;
    						} else if (token.startsWith(paramValue + ".") || token.startsWith(paramValue + ",")) {
    							// Handle cases like &S.BREG where &S is the parameter
    							mdtput += m.getKey() + token.substring(paramValue.length());
    							op = 1;
    							break;
    						}
    					}
    					}
            			
            			if( op == 0 ) { 
            				mdtput += token;
            			}
            			
            			
            			
            		}
            		
            		MDT.add(mdtput);
            		
            		
            		macroLine++; 
            		MDTloc++;
            		continue;
            		
            	}	
			}

			if( start == 1 ) {
				
				
				if( s[1].equals("END") ) {
					start = 0 ; 
					continue;
				}
				int isMacroinprog = 0 ;
				int ifmacrofounditsindinMNT = 0 ;
				int ifmacrofounditsaddinMDT = 0;
				
				for (Map.Entry<String,Integer> m : MNT.entrySet() ) {
					if (m.getKey().equals(s[1]) ) {				
						
						ifmacrofounditsaddinMDT = m.getValue();
						isMacroinprog = 1;
					//	System.out.println("AAAAYYYYEEEAAAHHHH!!!!");	
						break;
						
						
					}
					
					ifmacrofounditsindinMNT++;
				}		
			if( isMacroinprog == 1) {
					
				    String[] s2 = (MDT.get(ifmacrofounditsaddinMDT)).split(" ");
				    ifmacrofounditsaddinMDT++;
				    LinkedHashMap<String,String> ma = new LinkedHashMap<String,String>(); 
				    
				    if( s2.length >= 3 ) {
				    	
					String[] ss = s[2].split("\\,");
				    String[] sss = s2[2].split("\\,");
				    
				    int n = sss.length; 
				    int ml = ss.length;
				    
				    for( int i = 0 ; i<n; i++ ) {
				    	
				    	String tem = "" ;
				    	if( ml==0 ) {
				    		
				    		tem = sss[i].split("\\=")[1];
				    		sss[i] =  sss[i].split("\\=")[0];
				    		
				    	}
				    	else {
				    		
				    		tem = ss[i];
				    		--ml;
				    	
				    	}
				    	for (Map.Entry<String,String> m : (ALA.get(ifmacrofounditsindinMNT)).entrySet() ) {
							if ( m.getValue().equals(sss[i]) ) {				
									ma.put(m.getKey(),tem);								
									sss[i] = tem;
							}
						}
				    }
				    
				    b2.write("ALA for Macro: " + s2[1] + "\n");
				    
				    b2.write( s2[1] + " " );
				    for( int i = 0 ; i<sss.length;  i++  ) {
				    	b2.write(sss[i]);
				    	if( i!= sss.length - 1 ) {
				    		b2.write(",");
				    	}
				    	else {
				    		b2.write("\n");
				    	}
				    }
				    
				    
				    for (Map.Entry<String,String> m : ma.entrySet() ) {
						b2.write( m.getValue() + "\n");
					}
				    
				    b2.write("Expanded Code: "+s2[1]+"\n");
				    }
				    
				    
				    String csCurrentLine;
				    int cisMacro = 0; 
				    int cmacroLine = 0 ;
				    
				    
				    while( isMacroinprog == 1 ) {
				    	
				    	csCurrentLine = MDT.get(ifmacrofounditsaddinMDT);
				    	String[] cs = csCurrentLine.split(" ");
				    	
				    	if(  cs[1].equals("MACRO") && cisMacro == 0) {
				    		
				    	
				    		cisMacro = 1; 
				    		cmacroLine = 1;
				    		ifmacrofounditsaddinMDT++;				    		
				    		continue;
				    	
				    	}
				    	if( cs[1].equals("MEND") && cisMacro==0 ) {
		            		break;
		            	}
				    	
			    	
			    	String tput = "";
            		String csLine = csCurrentLine.trim();
            		int firstSpace = csLine.indexOf(' ');
            		String opcode = "";
            		String operands = "";
            		
            		if(firstSpace != -1) {
            			opcode = csLine.substring(0, firstSpace);
            			if(firstSpace + 1 < csLine.length()) {
            				operands = csLine.substring(firstSpace + 1).trim();
            			}
            		} else {
            			opcode = csLine;
            		}
            		
            		String[] sts = operands.isEmpty() ? new String[0] : operands.split(",");
            		
            		// Substitute opcode based on context
            		if(cisMacro == 0) {
            			// Not inside nested macro - substitute normally using ma
            			for (Map.Entry<String,String> m : ma.entrySet()) {
            				if( m.getKey().equals(opcode.trim())) {
    							opcode = m.getValue();
    							break;
            				}
    					}
            		} else if(cmacroLine == 1) {
            			// Inside nested macro BUT on the definition line - substitute macro name only
            			for (Map.Entry<String,String> m : ma.entrySet()) {
            				if( m.getKey().equals(opcode.trim())) {
    							opcode = m.getValue();
    							break;
            				}
    					}
            		}
            		// else: inside nested macro body - don't substitute
            		
            		tput = " " + opcode + " ";
            				
            		for( int i = 0; i<sts.length; i++ ) {
            			
            			if( i > 0 ) tput += ",";
            			
            			int op1 = 0;
            			String token = sts[i].trim();
            			
            			// Only substitute parameters if we're NOT inside a nested macro definition
            			if(cisMacro == 0) {
            			for (Map.Entry<String,String> m : ma.entrySet()) {
            				
    									
            				if( m.getKey().equals(token)) {
    	    							tput += m.getValue();
    	    							op1 = 1;
    	    							break;
            				} else if (token.startsWith(m.getKey() + ".") || token.startsWith(m.getKey() + ",")) {
            					// Handle cases like #0.BREG where #0 is the parameter placeholder
            					tput += m.getValue() + token.substring(m.getKey().length());
            					op1 = 1;
            					break;
            				}
    					}
    					}
            			
            			if( op1 == 0 ) { 
            				tput += token;
            			}	            			
	            			
	            		}
	            		// Only write to ALA output if we're NOT inside a nested macro definition
	            		if(cisMacro == 0) {
	            			b2.write(tput + "\n");
	            		}
				    	
				    	
				    	if( cisMacro == 1) {	
				    		if( cs[1].equals("MEND") ) {
			            		MDT.add(csCurrentLine);
			            		MDTloc++;
			            		cisMacro = 0; 
			            		cmacroLine = 0;
			            		MNTloc++;
			            		ifmacrofounditsaddinMDT++;
			            		continue;
			            	}
				    		
				    	if( cmacroLine == 1) {
				    		
				    		LinkedHashMap<String,String> temp = new LinkedHashMap<String,String>();
				    		
				    		// Substitute macro name if it's a parameter placeholder
				    		String nestedMacroName = cs[1].trim();
				    		for (Map.Entry<String,String> m : ma.entrySet() ) {
								if ( m.getKey().equals(nestedMacroName) ) {				
										nestedMacroName = m.getValue();
										break;								
								}
							}
				    		
				    		MNT.put( nestedMacroName , MDTloc );
				    		
				    		// Build the MDT entry with substituted name
				    		int n = cs.length;
				    		String putsinmdt = " " + nestedMacroName;
				    		if(n >= 3) {
				    			putsinmdt += " " + cs[2];
				    		}
				    		
			            	MDT.add(putsinmdt);
			            	
			            	if( cs.length >= 3 ) { 
			            	
			            	String[] ss = cs[2].split("\\,");
			            	n = ss.length; 
			            	int alapointer = 0;
			            	for( int i = 0 ; i<n; i++ ) {
			            	           			
			            			String alaput = "#" + String.valueOf(alapointer);
			            			if( ss[i].indexOf("\\=") != -1 ) {
			            			ss[i] = ss[i].split("\\=")[0];
			            			}
			            			temp.put(alaput,ss[i]);
			            			alapointer++;
			            	           		
			            	}
			            	
			            	if( temp.isEmpty() ) {
		                		ALA.add(null);
		                	}
		                	else {
		                		ALA.add(temp);
		                	}
			            	
			            	}
			            	
			            	MDTloc++;
			            	cmacroLine++;
			            	ifmacrofounditsaddinMDT++;
			            	
			            	continue;
				    		
				    		
				    	}
				    	else {
				    		
				    		String mdtput = "";
		            		String[] parts2 = csCurrentLine.split("\\s+");
		            		String opcode2 = parts2.length > 1 ? parts2[1] : "";
		            		String operands2 = parts2.length > 2 ? parts2[2] : "";
		            		String[] ss = operands2.isEmpty() ? new String[0] : operands2.split(",");
		            		
		            		mdtput = " " + opcode2 + " ";
		            				
		            		for( int i = 0; i<ss.length; i++ ) {
		            			
		            			if( i > 0 ) mdtput += ",";
		            			
		            			int op = 0;
		            			String token = ss[i].trim();
		            			
						for (Map.Entry<String,String> m : (ALA.get(MNTloc)).entrySet()) {
							if (m.getValue().equals(token)) {				
								mdtput += m.getKey();
								op = 1;
								break;
							} else if (token.startsWith(m.getValue() + ".") || token.startsWith(m.getValue() + ",")) {
								mdtput += m.getKey() + token.substring(m.getValue().length());
								op = 1;
								break;
							}
						}
						
						if( op == 0 ) { 
		            				mdtput += token;
		            			}
		            		}
		            		
		            		MDT.add(mdtput);
		            		
		            		
		            		cmacroLine++; 
		            		MDTloc++;
		            		ifmacrofounditsaddinMDT++;
		            		continue;
				    	}
				    	
				    	}// if cismacro==1;
				    	
				   
				    	ifmacrofounditsaddinMDT++;		
				    } // while loop
				}
				else {
					continue;
				}	
			}
			if( s[1].equals("START") ) {
				start = 1;
				continue;
			}
			}
			
			FileWriter f = null; 
			BufferedWriter b = null; 
			
			String MNToutput = "MNT.txt";
			f = new FileWriter(MNToutput);
			b = new BufferedWriter(f);
			
			ArrayList<String> arr = new ArrayList<String>();
			ArrayList<Integer> arr2 = new ArrayList<Integer>();
			int k=0;
			for (Map.Entry<String,Integer> m : MNT.entrySet() ) {
				b.write(k+"\t\t"+m.getKey() + "\t" + m.getValue()+"\n");
				arr.add(m.getKey());
				arr2.add(m.getValue());
				k++;
				
			}
			
			FileWriter f1 = null; 
			BufferedWriter b1 = null; 
			
			String MDToutput ="MDT.txt" ;
			 f1 = new FileWriter(MDToutput);
			 b1 = new BufferedWriter(f1);
			
			
			int n = MDT.size();
			
			for( int i = 0 ; i<n; i++ ) {
				
				b1.write(i+"\t\t"+MDT.get(i) + "\n");
				
			}
			b2.write("ALA");
			br.close();
			b.close();
			b1.close();
			b2.close();
		}
		 catch ( IOException e) {
			e.printStackTrace();
		}
	}
}

