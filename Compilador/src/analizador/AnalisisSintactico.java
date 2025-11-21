package analizador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.swing.DefaultListModel;


public class AnalisisSintactico {
	
    private Iterator<Token> tokens;
    private TabladeSimbolos tablaSimbolos;
	private Token tokenActual;
    private int renglon;
    private int bloque;
    
    private boolean hayError = false;
    private boolean found=false;  //found=true cuando la sentencia este correcta
    private final List<String> listaErrores = new ArrayList<>();

    private String error;

    public AnalisisSintactico(List<Token> tokens) {
        this.tokens = tokens.iterator();
        tablaSimbolos = new TabladeSimbolos();
        if (this.tokens.hasNext()) {
            this.tokenActual = this.tokens.next();
        } else {
            this.tokenActual = null;
        }
    }

    public boolean analizar(DefaultListModel<String> modeloErrores) {
        modeloErrores.clear();
        listaErrores.clear();
        
        
        found = false;
        error = null;

        programa();

        // Vuelca errores al modelo
        if (!listaErrores.isEmpty()) {
            for (String e : listaErrores) {
                modeloErrores.addElement(e);
            }
        }
        if (!hayError) {
            modeloErrores.addElement("No se detectaron errores sintácticos :)");
        }
        tablaSimbolos.mostrarSimbolos();
        return hayError;
    }

    // =====================
    //     GRAMÁTICA
    // =====================

    // Class Id { ListaDecl* }
    private boolean programa() {
    	found=false;
    	if(tokenActual != null && tokenActual.getTokenid()==1) {				//Class
    		avanzar();
    		if(tokenActual != null && tokenActual.getTokenid()==27) {			//id
    			avanzar();
    			if(tokenActual != null && tokenActual.getTokenid()==11) {		//{
    				avanzar();
    				if(listaDecl()==true) {
    					if(tokenActual != null && tokenActual.getTokenid()==12) {// }
    						avanzar();
    						if(tokenActual==null) {  
        						found=true;
    						}                    
    						else {
    							found=false;
                                mensajeError("No debe haber código después de la llave de cierre '}'.");
                            }

    					}
    				}
    			}
    		}
    	}
    	
    	if(found==false) {
    		mensajeError("Error sintactico :(");
    	}
    	return found;
    }

    // ListaDecl -> decl*
    private boolean listaDecl() {
        found = false;
        while (tokenActual != null && tokenActual.getTokenid() != 12) { 
            if (!decl()) {
                return false; 
            }
        }
        if (tokenActual == null) {
            mensajeError("Error sintáctico: falta la llave de cierre '}' en el bloque de la clase."); // no se encontro}
        } else {
            found = true;// se encontro }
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
            mensajeError("Declaración inválida");
            avanzar();
        }
        return found;
    }

    // print id;
    private boolean estatutoPrint() {
    	avanzar();
    	found=false;
		if(tokenActual.getTokenid()==27) {
			avanzar();
			if(tokenActual.getTokenid()==13) {
				avanzar();
    			found=true;
			}
		}
    	if(found==false) {
    		mensajeError("Declaracion print invalida");
    	}
        return found;
    }
    // Tipo Id ;
    private boolean declaracionVariable() {
    	String tipoD=tokenActual.getLexema();
    	avanzar();
        found=false;
    	if(tokenActual.getTokenid()==27) {
    		Token nuevo=tokenActual;
    		avanzar();
    		if(tokenActual.getTokenid()==13) {
    			avanzar();
    			found=true;
    			tablaSimbolos.agregarSimbolo(nuevo, tipoD);
    		}
    	}
    	
    	if(!found) {
    		mensajeError("Declaración de variable invalida.");
    	}
    	return found;
    }

    // Id = valor ;
    private boolean declaracionAsignacion() {
    	Token idToken = tokenActual;
    	avanzar();
    	found=false;
    	if(tokenActual.getTokenid()==20) {
			avanzar();
			List<Token> tokensExpresion = new ArrayList<>();
			if(valor(tokensExpresion)==true) {
				if(tokenActual.getTokenid()==13) {
					avanzar();
					found=true;
					tablaSimbolos.asignarExpresion(idToken.getLexema(), tokensExpresion);
				}
			}
		}
    	if(!found) {
    		mensajeError("Asignasión de valor invalida.");
    	}    	
    	return found;
    }

    // if (condición) { ListaDecl* }
    private boolean estatutoIf() {
    	avanzar();
    	found = false;
    	if(tokenActual.getTokenid()==14) {
			avanzar();
			if(condicion()) {
				if(tokenActual.getTokenid()==15) {
					avanzar();
					if(tokenActual.getTokenid()==11) {
						avanzar();
						if(listaDecl()) {
							if(tokenActual.getTokenid()==12) {
								avanzar();
								found = true;
								
							}
						}
					}
				}
			}
		}
    	if(!found) {
    		mensajeError("Declaración if invalida.");
    	}    	
    	return found;

    }

    // while (condición) { ListaDecl* }
    private boolean estatutoWhile() {
    	avanzar();
    	found = false;
    	if(tokenActual.getTokenid()==14) {
			avanzar();
			if(condicion()) {
				if(tokenActual.getTokenid()==15) {
					avanzar();
					if(tokenActual.getTokenid()==11) {
						avanzar();
						if(listaDecl()) {
							if(tokenActual.getTokenid()==12) {
								avanzar();
								found = true;
							}
						}
					}
				}
			}
		}
    	if(!found) {
    		mensajeError("Declaración del bucle while invalida.");
    	}    	
    	return found;
    }

    // for (Tipo Id ; condición ; iteración) { ListaDecl* }
    private boolean estatutoFor() {
    	avanzar();
    	found = false;
    	if(tokenActual.getTokenid()==14) {
			avanzar();
			if(tokenActual.getTokenid()==27) {
				if(declaracionAsignacion()) {
					if(condicion()) {
						if(tokenActual.getTokenid()==13) {
							avanzar();
							if(iteracion()) {
								if(tokenActual.getTokenid()==15) {
									avanzar();
									if(tokenActual.getTokenid()==11) {
										avanzar();
										if(listaDecl()) {
											if(tokenActual.getTokenid()==12) {
												avanzar();
												found=true;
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
    	if(!found) {
    		mensajeError("Declaración del bucle for invalida.");
    	}    	
    	return found;
    }

    // Iteración     Id+ | Id-
    private boolean iteracion() {
    	found=false;
        String simbolo;
        if (tokenActual.getTokenid() == 27) { // Id
        	simbolo=tokenActual.getLexema();
            avanzar();
            if (tokenActual.getTokenid() == 16 ) { // + +
                avanzar();
                if(tokenActual.getTokenid()==16) {
                	avanzar();
                	tablaSimbolos.esTipoInt(simbolo);
                	found=true;
                }
            }
            else if(tokenActual.getTokenid()==17) {//- -
            	avanzar();
            	if(tokenActual.getTokenid()==17) {
            		avanzar();
            		found=true;
            	}
            }
        }
        return found;
    }
    
 //  [id|ndecimal|nentero] opr [id|ndecimal|nentero] 
 private boolean condicion() {
	 found = false;
	 if(tokenActual.getTokenid()>=27  || tokenActual.getTokenid()>=29 || tokenActual.getTokenid()>=30) {
		 Token izquierda = tokenActual;
		 avanzar();
		 if(tokenActual.getTokenid()>=21 && tokenActual.getTokenid()<=26) {  //op relacionales
			 Token operador = tokenActual;
			 avanzar();
			 if(tokenActual.getTokenid()>=27  || tokenActual.getTokenid()>=29 || tokenActual.getTokenid()>=30 ) {
				 Token derecha = tokenActual;
				 tablaSimbolos.validarCondicion(izquierda, operador, derecha, bloque);
				 avanzar();
				 found=true;
			 }
		 }
	 }
		if(!found) {
			mensajeError("Condicion invalida.");
 	}
 	return found;
 }
    
// Id | Num | true | false | '(' valor op valor ')'
 	private boolean valor(List<Token> tokensExpresion) {
 		 found = false;
 	    if (tokenActual == null) {
 	        mensajeError("Se esperaba un valor pero no hay más tokens.");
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
 	           // mensajeError("Expresión inválida");
 	            avanzar();
 	            break;
 	    }

 	    if (!found) {
 	        mensajeError("Valor inválido.");
 	    }
 	    return found;
 	}	

//===============================================================================================================================================0
 	// metodos 


    private void avanzar() {
        if (tokens.hasNext()) {
        	tokenActual = tokens.next();
        	renglon=tokenActual.getRenglon();
        } else {
        	tokenActual = null;
        }
    }

    private void mensajeError(String mensaje) {
        hayError = true;
        String msg = "Error sintactico en línea " + renglon + ": " + mensaje;
        this.error = msg; 
        listaErrores.add(msg);
        System.err.println(msg);
    }
    public boolean isErrores() {
        return hayError;
    }

    public String getError() {
        return error;
    }

    public String exito() {
        return "Análisis sintáctico realizado correctamente";
    }
    
    public List<String> obtenerErroresSemanticos() {
        if (tablaSimbolos != null) {
            return tablaSimbolos.obtenerErrores(); // reutiliza el método de la tabla
        }
        return new ArrayList<>();
    }
    
    public TabladeSimbolos getTablaSimbolos() {
		return tablaSimbolos;
	}

	public void setTablaSimbolos(TabladeSimbolos tablaSimbolos) {
		this.tablaSimbolos = tablaSimbolos;
	}
    
}

  	