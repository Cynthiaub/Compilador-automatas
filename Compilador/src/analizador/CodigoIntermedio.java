package analizador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import codigoObjeto.SegCodigo;
import codigoObjeto.SegDatos;

public class CodigoIntermedio {
	Token izquierda = null;
	Token derecha = null;
	Token operador = null;
	String nombre;
	
	private int contadorTemp =1;
	private Iterator<Token> tokens;
    public TabladeSimbolos tablaSimbolos;
    public SegDatos datos;
    private Token tokenActual;
    
    private boolean hayError = false;
    private boolean found=false; 
    
    	private boolean procimpN=false;
    	private boolean procimpB=false;
	    private StringBuilder codigo = new StringBuilder();

	    private StringBuilder inicio = new StringBuilder();
	    private StringBuilder codigof = new StringBuilder();
	    private int etiquetaContador = 1;
	    //metodos principales
	    
	    private String tablaCodigo;

	    public void setTablaCodigo(String tablaCodigo) {
	        this.tablaCodigo = tablaCodigo;
	    }

	    public String getTablaCodigo() {
	        return tablaCodigo;
	    }
	    
	    public void escribir(String linea) {
	        codigo.append(linea).append("\n");
	    }

	    public String nuevaEtiqueta(String prefijo) {
	        return prefijo + (etiquetaContador++);
	    }

	    public String obtenerCodigo() {
	        return codigof.toString();
	    }
	    
	    public String getData() {
	    	return inicio.toString();
	    }
	    public String getCode() {
	    	return inicio.toString();
	    }

	    public void limpiar() {
	        codigo.setLength(0);
	        etiquetaContador = 0;
	    }
	
	    private void avanzar() {
	        if (tokens.hasNext()) {
	        	tokenActual = tokens.next();
	        } else {
	        	tokenActual = null;
	        }
	    }
	    //-----------------------------------------------------------------------------------------------------------------------------------
	    public CodigoIntermedio(List<Token> tokens, TabladeSimbolos tablaSimbolos) {
	        this.tokens = tokens.iterator();
	        this.tablaSimbolos = tablaSimbolos;
	        if (this.tokens.hasNext()) {
	            this.tokenActual = this.tokens.next();
	        } else {
	            this.tokenActual = null;
	        }
	    }
	    public boolean convertir() {
	    	programa();
	    	inicio.append("\t TITLE \t"+nombre+"\n\t .MODEL \t small \n\t .STACK \t 100h \n\t .DATA\n");
			//lista de variables
			 if (tablaSimbolos != null ) {
	                for (Simbolo s : tablaSimbolos.getSimbolos()) {
	                	inicio.append("\t" + s.getNombre() + "\t"+s.getEnsamblador()+" \t ?\n");
	                }
	            }
			 
			 codigof.append(inicio).append(codigo); 
			 datos = new SegDatos(); 
			 datos.generarTablaDatos(tablaSimbolos); 
			 SegCodigo seg = new SegCodigo();
			 seg.cargarPrograma(codigo.toString(),datos);

			 tablaCodigo = datos.tablaDatosToString() + "\n" + seg.tablaCodigoToString();

			 datos.imprimirTablaCodigo();
			 seg.imprimirTablaCodigo();
			 return hayError;
	    }
	    
	    private boolean programa() {
	    	found=false;
	    	if(tokenActual != null && tokenActual.getTokenid()==1) {				//Class
	    		avanzar();
	    		if(tokenActual != null && tokenActual.getTokenid()==27) {	
	    			nombre=tokenActual.getLexema();
	    			avanzar();
	    			if(tokenActual != null && tokenActual.getTokenid()==11) {		//{
	    				avanzar();
	    				escribir("\t .CODE");
	    				escribir(" main PROC");
	    				if(listaDecl()==true) {
	    					if(tokenActual != null && tokenActual.getTokenid()==12) {// }
	    						avanzar();
	    						if(tokenActual==null) {  
	        						found=true;
	        						escribir("\t MOV AH, 4Ch\n"
	        							   + "\t INT 21h");
	        						escribir("main endp");
	        						if(procimpN) {
	        							escribir("NUM_IMP	PROC\n"
	        									+ "\tPUSH	AX\n"
	        									+ "\tPUSH	BX\n"
	        									+ "\tPUSH	CX\n"
	        									+ "\tPUSH	DX\n"
	        									+ "\tMOV	CX, 0\n"
	        									+ "\tMOV	BX, 10\n\n"
	        									+ "CICLO_DIV:\n"
	        									+ "\t XOR	DX, DX\n"
	        									+ "\t DIV	BX\n"
	        									+ "\tPUSH	DX\n"
	        									+ "\tINC	CX\n"
	        									+ "\tCMP	AX, 0\n"
	        									+ "\t	JNE	CICLO_DIV\n"
	        									+ "CICLO_IMPRIMIR:\n"
	        									+ "	\tPOP	DX\n"
	        									+ "\tADD	DL, '0'\n"
	        									+ "\tMOV	AH, 2\n"
	        									+ "\tINT	21h\n"
	        									+ "\tLOOP	CICLO_IMPRIMIR\n"
	        									+ "\tMOV	DL, 13\n"
	        									+ "\tMOV	AH, 2\n"
	        									+ "\tINT	21h\n"
	        									+ "\tMOV	DL, 10\n"
	        									+ "\tMOV	AH, 2\n"
	        									+ "\tINT	21h\n"
	        									+ "\tPOP	DX\n"
	        									+ "\tPOP	CX\n"
	        									+ "\tPOP	BX\n"
	        									+ "\tPOP	AX\n"
	        									+ "\tRET\n"
	        									+ "NUM_IMP	ENDP");
	        						}
	        						if(procimpB) {
	        							escribir("BL_IMP	PROC\r\n"
	        									+ "\tPUSH	AX\r\n"
	        									+ "\tPUSH	DX\r\n"
	        									+ "\tCMP	AL, 0\r\n"
	        									+ "\tJE	IMPRIME_CERO\r\n"
	        									+ "\tMOV	DL, '1'\r\n"
	        									+ "\tJMP	IMPRIME_CARACTER\r\n"
	        									+ "IMPRIME_CERO:\r\n"
	        									+ "\tMOV	DL, '0'\r\n"
	        									+ "IMPRIME_CARACTER:\r\n"
	        									+ "\tMOV	AH, 2\r\n"
	        									+ "\tINT	21h\r\n"
	        									+ "\tMOV	DL, 13\r\n"
	        									+ "\tMOV	AH, 2\r\n"
	        									+ "\tINT	21h\r\n"
	        									+ "\tMOV	DL, 10\r\n"
	        									+ "\tMOV	AH, 2\r\n"
	        									+ "\tINT	21h\r\n"
	        									+ "\tPOP	DX\r\n"
	        									+ "\tPOP	AX\r\n"
	        									+ "	RET\r\n"
	        									+ "BL_IMP	ENDP");
	    						}                    
	        					escribir("end main");
	    					}
	    				}
	    			}
	    		}
	    	}
	    	}
	    	return found;
	    }

	    private boolean listaDecl() {
	        found = false;
	        while (tokenActual != null && tokenActual.getTokenid() != 12) { 
	            if (!decl()) {  
	               
	                return false;
	            }
	        }
	        if (tokenActual != null) {
	            found = true;
	        }
	        return found;
	    }

	 // Decl
	    private boolean decl() {
	    	found=false;
	    	if (tokenActual == null) return true;
	        int id = tokenActual.getTokenid();
	        if (id == 2 || id == 3 || id == 4) { // int, boolean, float
	            declaracionVariable();
	        } else if (id == 27) { // ID
	            declaracionAsignacion();
	        } else if (id == 5) { // if
	            estatutoIf();
	        } else if (id == 6) { // for
	            estatutoFor();
	        } else if (id == 7) { // while
	            estatutoWhile();
	        } else if (id == 8) { // print
	        	estatutoPrint();
	        } else {
	           avanzar();
	        }
	        return found;
	    }
	    
	    // Tipo Id ;
	    private boolean declaracionVariable() {
	    	avanzar();
	        found=false;
	    	if(tokenActual.getTokenid()==27) {
	    		avanzar();
	    		if(tokenActual.getTokenid()==13) {
	    			avanzar();
	    			found=true;
	    		}
	    	}
	    	return found;
	    }

	 // Id = valor ;
	    private boolean declaracionAsignacion() {
	        Token idToken = tokenActual;
	        avanzar();
	        found = false;
	        if (tokenActual != null && tokenActual.getTokenid() == 20) { // =
	            avanzar();
	            List<Token> tokensExpresion = new ArrayList<>();
	            if (valor(tokensExpresion)) {
	                if (tokenActual != null && tokenActual.getTokenid() == 13) { // ;
	                    avanzar();
	                    found = true;
	                    List<Token> postfija = infijaAPostfija(tokensExpresion);
	                    generarCIAsignacion(postfija, idToken.getLexema());
	                }
	            }
	        }
	        return found;
	    }
	    
    // if (condición) { ListaDecl* }
	    private boolean estatutoIf() {
	    	avanzar();
	    	found = false;
	       // String etiquetaFin = nuevaEtiqueta("fin_if_");
	        String etiquetaFin = "fin_if_"+(etiquetaContador++);
	    	if(tokenActual.getTokenid()==14) {
				avanzar();
				if(condicion(etiquetaFin)) {
					if(tokenActual.getTokenid()==15) {
						avanzar();
						if(tokenActual.getTokenid()==11) {
							avanzar();
							escribir("\t ; codigo si la condicion if("+izquierda.getLexema()+operador.getLexema()+derecha.getLexema()+") se cumple\n");
							if(listaDecl()) {
								if(tokenActual.getTokenid()==12) {
									avanzar();
									found = true;
							        escribir(etiquetaFin + ":");
								}
							}
						}
					}
				}
			} 	
	    	return found;
	    }
	//  [id|ndecimal|nentero] opr [id|ndecimal|nentero] 
	    private boolean condicion(String etiquetaFin) {
	   	 found = false;
	   	 if(tokenActual.getTokenid()==27  || tokenActual.getTokenid()==29 || tokenActual.getTokenid()==30) {
	   		 izquierda = tokenActual;
	   		 avanzar();
	   		 if(tokenActual.getTokenid()>=21 && tokenActual.getTokenid()<=26) {  //op relacional
	   			 operador = tokenActual;
	   			 avanzar();
	   			 if(tokenActual.getTokenid()>=27  || tokenActual.getTokenid()>=29 || tokenActual.getTokenid()>=30 ) {
	   				 derecha = tokenActual;
	   				 avanzar();
	   				 found=true;
	   		        escribir("\t MOV \t AX, \t " + izquierda.getLexema() );
	   		        escribir("\t CMP \t AX, \t " + derecha.getLexema() );
	   		     // salto 
	   		     //el salto el lo opuesto al operador
	   		        switch (operador.getLexema()) {
	   		            case "==":
	   		                escribir("\t JNE \t " + etiquetaFin); // salta si no son iguales
	   		                break;
	   		            case "!=":
	   		                escribir("\t JE \t " + etiquetaFin);  // salta si son iguales
	   		                break;
	   		            case ">":
	   		                escribir("\t JLE \t " + etiquetaFin); // salta si AX <= derecha
	   		                break;
	   		            case "<":
	   		                escribir("\t JGE \t " + etiquetaFin); // salta si AX >= derecha
	   		                break;
	   		            case ">=":
	   		                escribir("\t JL \t " + etiquetaFin);  // salta si AX < derecha
	   		                break;
	   		            case "<=":
	   		                escribir("\t JG \t " + etiquetaFin);  // salta si AX > derecha
	   		                break;
	   		            default:
	   		                 break;
	   		        }
	   			 }
	   		 }
	   	 }
	    	return found;
	    }

	 // while (condición) { ListaDecl* }
	    private boolean estatutoWhile() {
	        avanzar();
	        found = false;
	        String etiquetaInicio = "inicio_while_"+(etiquetaContador++);
	        String etiquetaFin = "fin_while_"+(etiquetaContador++);
	        escribir(etiquetaInicio + ":");
	        if (tokenActual != null && tokenActual.getTokenid() == 14) { // (
	            avanzar();
	            if (condicion(etiquetaFin)) {
	                if (tokenActual != null && tokenActual.getTokenid() == 15) { // )
	                    avanzar();
	                    if (tokenActual != null && tokenActual.getTokenid() == 11) { // {
	                        avanzar();
	                        if (listaDecl()) {
	                            if (tokenActual != null && tokenActual.getTokenid() == 12) { // }
	                                avanzar();
	                                escribir("\t JMP \t " + etiquetaInicio);
	                                escribir(etiquetaFin + ":");
	                                found = true;
	                            }
	                        }
	                    }
	                }
	            }
	        }
	        return found;
	    }

	 // for (asignación ; condición ; iteración) { ListaDecl* }
	    private boolean estatutoFor() {
	        avanzar();
	        found = false;
	        String etiquetaInicio = "inicio_for_"+(etiquetaContador++);
	        String etiquetaFin = "fin_for_"+(etiquetaContador++);
	        if (tokenActual != null && tokenActual.getTokenid() == 14) { // (
	            avanzar();
	            // Asignación
	            if (tokenActual != null && tokenActual.getTokenid() == 27) {
	                if (declaracionAsignacion()) {
	                    escribir(etiquetaInicio + ":");
	                    if (condicion(etiquetaFin)) {
	                        if (tokenActual != null && tokenActual.getTokenid() == 13) { // ;
	                            avanzar();
	                            if (iteracion()) {
	                                if (tokenActual != null && tokenActual.getTokenid() == 15) { // )
	                                    avanzar();
	                                    if (tokenActual != null && tokenActual.getTokenid() == 11) { // {
	                                        avanzar();
	                                        escribir("\t ; --- Cuerpo del FOR ---");
	                                        if (listaDecl()) {
	                                            if (tokenActual != null && tokenActual.getTokenid() == 12) { // }
	                                                avanzar();
	                                                escribir("\t JMP \t " + etiquetaInicio);
	                                                escribir(etiquetaFin + ":");

	                                                found = true;
	                                            }
	                                        }
	                                    }
	                                }
	                            }
	                        }
	                    }
	                }
	            }
	        }

	        return found;
	    }
	    
	 // Iteración     Id++ | Id--
	    private boolean iteracion() {
	        found = false;
	        String simbolo;
	        if (tokenActual.getTokenid() == 27) { // ID
	            simbolo = tokenActual.getLexema();
	            avanzar();
	            escribir("MOV AX, " + simbolo);
	            if (tokenActual.getTokenid() == 16) { // +
	                avanzar();
	                if (tokenActual.getTokenid() == 16) {
	                    avanzar();
	                    escribir("\t ADD AX, 1");
//	                    escribir("\t INC \t AX");
	                    found = true;
	                }
	            }
	            else if (tokenActual.getTokenid() == 17) { // -
	                avanzar();
	                if (tokenActual.getTokenid() == 17) {
	                    avanzar();
	                    escribir("SUB AX, 1");
//	                    escribir("\t DEC \t AX");
	                    found = true;
	                }
	            }
                escribir("\t MOV " + simbolo + ", AX");
	        }
	        return found;
	    }

	    private boolean valor(List<Token> tokensExpresion) {
	 		 found = false;
	 	    if (tokenActual == null) {
	 	        return found;
	 	    }
	 	    int id = tokenActual.getTokenid();
	 	    switch (id) {
	 	        case 27: // Id
	 	        case 29: // número entero
	 	        case 30: // número decimal
	 	        case 9:  // true
	 	        case 10: // false
	 	            tokensExpresion.add(tokenActual);
	 	            avanzar();
	 	            found = true;
	 	            break;
	 	        case 14: // '(' valor op valor ')'
	 	            tokensExpresion.add(tokenActual);
	 	            avanzar();
	 	            if (valor(tokensExpresion)) {
	 	                if (tokenActual.getTokenid() >= 16 && tokenActual.getTokenid() <= 19) {
	 	                    tokensExpresion.add(tokenActual);
	 	                    avanzar();
	 	                    if (valor(tokensExpresion)) {
	 	                        if (tokenActual.getTokenid() == 15) {
	 	                            tokensExpresion.add(tokenActual);
	 	                            avanzar();
	 	                            found = true;
	 	                        }
	 	                    }
	 	                }
	 	            }
	 	            break;
	 	        default:
	 	            avanzar();
	 	            break;
	 	    }

	 	    return found;
	 	}	
	  ///metodos para evaluar operaciones
		private List<Token> infijaAPostfija(List<Token> tokens) {
		    List<Token> salida = new ArrayList<>();
		    List<Token> pila = new ArrayList<>();
		    
		    for (Token t : tokens) {
		        int id = t.getTokenid();
		        
		        if (id == 27 || id == 29 || id == 30 || id == 9 || id == 10) {
		            // Id, enteros, decimales, true, false
		            salida.add(t);
		        } else if (id >= 16 && id <= 19) { 
		            // Operadores (+, -, *, /)
		            while (!pila.isEmpty() && precedencia(pila.get(pila.size() - 1)) >= precedencia(t)) {
		                salida.add(pila.remove(pila.size() - 1));
		            }
		            pila.add(t);
		        } else if (id == 14) { // (
		            pila.add(t);
		        } else if (id == 15) { // )
		            while (!pila.isEmpty() && pila.get(pila.size() - 1).getTokenid() != 14) {
		                salida.add(pila.remove(pila.size() - 1));
		            }
		            pila.remove(pila.size() - 1); // quitar '('
		        }
		    }
		    while (!pila.isEmpty()) {
		        salida.add(pila.remove(pila.size() - 1));
		    }
		    return salida;
		}

		private int precedencia(Token t) { //metdo para asignar la prioridad
		    switch (t.getTokenid()) {
		        case 18: // * 
		        case 19: // /
		            return 2;
		        case 16: // +
		        case 17: // -
		            return 1;
		        default:
		            return 0;
		    }
		}

		private void generarCIAsignacion(List<Token> postfija, String destino) {
			Simbolo simDestino = tablaSimbolos.buscarSimbolo(destino);
			String tipoDestino = simDestino.getTdato();
			boolean esBooleano = tipoDestino.equals("boolean");
			
		    List<String> pila = new ArrayList<>();
		   //( int tempCount = 1;

		    for (Token t : postfija) {
		        int id = t.getTokenid();

		        if (id == 29 || id == 30 || id == 9 || id == 10 || id == 27) {
		            pila.add(t.getLexema());
		        } else if (id >= 16 && id <= 19) { // operador + - * /
		            if (pila.size() < 2) {
		                return;
		            }

		            String b = pila.remove(pila.size() - 1);
		            String a = pila.remove(pila.size() - 1);
		            String temp = "TMP" + (contadorTemp++);
		            tablaSimbolos.agregarSimbolo(temp, tipoDestino);
		           
		            escribir("\t MOV \t AX, " + a);
		            switch (t.getLexema()) {
		                case "+": escribir("\t ADD \t AX, " + b); break;
		                case "-": escribir("\t SUB \t AX, " + b); break;
		                case "*": 
		                	escribir("\t MOV \t BX, " + b);
		                    escribir("\t MUL \t BX");
		                    break;
		                case "/":
		                    escribir("\t MOV \t BX, " + b);
		                    escribir("\t DIV \t BX");
		                    break;
		            }
		            escribir("\t MOV \t " + temp + ", AX");
		            pila.add(temp);
		            
		        }
		    }
		    if (!pila.isEmpty()) {
		        String resultado = pila.get(pila.size() - 1);
		        if (resultado.equalsIgnoreCase("true")) resultado = "1";
		        if (resultado.equalsIgnoreCase("false")) resultado = "0";

		        if (esBooleano) {
		            escribir("\t MOV \t AL, " + resultado);
		            escribir("\t MOV \t " + destino + ", AL");
		        } else {
		            escribir("\t MOV \t AX, " + resultado);
		            escribir("\t MOV \t " + destino + ", AX");
		        }
		    }
		    escribir("\n");
		}
		


		private boolean estatutoPrint() {
	    	avanzar();
	    	found=false;
			if(tokenActual.getTokenid()==27) {
				String id=tokenActual.getLexema();
				Simbolo s=tablaSimbolos.buscarSimbolo(id);
				String tipo=s.getTdato();
				if("boolean".equals(tipo)) {
					 escribir("\t MOV \t AL, " + id);
					 escribir("\t CALL BL_IMP");
					 procimpB=true;
					 }
				else {
					escribir("\t MOV \t AX, " + id);
					escribir("\t CALL NUM_IMP");
					procimpN=true;
		         
				}
				avanzar();
				if(tokenActual.getTokenid()==13) {
					avanzar();
	    			found=true;
			        escribir("");
				}
			}
	        return found;
	    }


}

