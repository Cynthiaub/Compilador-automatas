package analizador;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.table.DefaultTableModel;


public class AnalisisLexico {
	//private static List<Token> listaTokens = new ArrayList<>();
	
	public static List<Token> analizar(String codigo, DefaultTableModel modeloLexemas, DefaultListModel<String> modeloErrores) {
        modeloLexemas.setRowCount(0);
        modeloErrores.clear();
        List<Token> listaTokens = new ArrayList<>();
      
        boolean error = false;
        
        String[] palabrasReservadas = {
            "Class", "if", "for", "while", "print", "int", "boolean",
            "float", "true", "false"
        };
        List<String> listaID = new ArrayList<>();

        //List<Token> listaTokens = new ArrayList<>();

        int i=0, inicio=0, tipo;
        String token = null;
        int renglon=1;
        while(i < codigo.length()) {
        	char c=codigo.charAt(i);
        	
        	switch(c) {
        	//simbolos
        	case '{':
        		 listaTokens.add(new Token(11, "{", renglon));
        		i++; 
        		break;
            case '}':
        		listaTokens.add(new Token(12, "}", renglon));
        		i++;
            	break;
            case ';':            	
            	listaTokens.add(new Token(13, ";", renglon));
            	i++; 
            	break;
            case '(':
            	listaTokens.add(new Token(14, "(", renglon));
            	i++; 
            	break;
            case ')':
            	listaTokens.add(new Token(15, ")", renglon));
            	i++; 
            	break;
        	
            //operadores aritmeticos
            case '+':
            	listaTokens.add(new Token(16, "+", renglon));
            	i++; 
            	break;
            case '-':
            	listaTokens.add(new Token(17, "-", renglon));
            	i++; 
            	break;
            case '*':
            	listaTokens.add(new Token(18, "*", renglon));
            	i++; 
            	break;
            case '/':
            	listaTokens.add(new Token(19, "/", renglon));
            	i++; 
            	break;
        	
            //operadores relacionales
            case '<':
            	if(i+1 < codigo.length() && codigo.charAt(i+1)=='=') {
            		listaTokens.add(new Token(21, "<=", renglon));
            		i+=2;
            	}
            	else {
            		listaTokens.add(new Token(22, "<", renglon));
            		i++;
            	}
            	break;
            	
            case '>':
            	if(i+1 < codigo.length() && codigo.charAt(i+1)=='=') {
            		listaTokens.add(new Token(23, ">=", renglon));
            		i+=2;
            	}
            	else {
            		listaTokens.add(new Token(24, ">", renglon));
            		i++;
            	}
            	break;
            	
            case '=':
            	if(i+1 < codigo.length() && codigo.charAt(i+1)=='=') {
            		listaTokens.add(new Token(25, "==", renglon));
            		i+=2;
            	}
            	else {
            		listaTokens.add(new Token(20, "=", renglon));
            		i++;
            	}
            	break;
            	
            case '!':
            	if(i+1 < codigo.length() && codigo.charAt(i+1)=='=') {
            		listaTokens.add(new Token(26, "!=", renglon));
            		i+=2;
            	}
            	else {
                    listaTokens.add(new Token(0, "!", renglon));
            		modeloErrores.addElement("Error: caracter '!' inválido en línea " + renglon);
                    error=true;
                    i++;
                }
                break;
            	

            case '\t'://espacio en blanco
                i++; 
                break;

            case '\n'://salto de linea
                renglon++;
                i++;
                break;

            default:
                if(Character.isWhitespace(c)) {
                    i++;
                    break;
                }
            	//id o palabra reservada
            	if(Character.isLetter(c)) {
            		inicio = i;
            		while(i < codigo.length() && (Character.isLetterOrDigit(codigo.charAt(i)))) {
            			i++;
            		}
            		String palabra = codigo.substring(inicio, i);
                	if(Arrays.asList(palabrasReservadas).contains(palabra)) {
                	    listaTokens.add(new Token(getIdPorPalabra(palabra), palabra, renglon));
                	} else {
                	    listaTokens.add(new Token(27, palabra, renglon)); // ID
                	    listaID.add(palabra);
                	}
                	
            	}
            	
            	
            	
            	
            	//numero
            	else if(Character.isDigit(c)) {
            		inicio = i;
            		boolean haypunto=false;
            		while (i < codigo.length() && (Character.isDigit(codigo.charAt(i)) || 
            				(!haypunto && codigo.charAt(i) == '.'))) {
            	        if (codigo.charAt(i) == '.') {
            	            haypunto = true; 
            	        }
            	        i++;
            	        
            	    }
            		String numero = codigo.substring(inicio, i);
            		token=numero;
            	    if (numero.endsWith(".")) {
            	        tipo=0;
            	        error=true;
            	        modeloErrores.addElement("	Error: número decimal '" + numero + "' no valido en la línea " + renglon);
            	    } else if (haypunto) {
            	    	tipo=29;
            	    } else {
            	    	tipo=30;
            	    }
            	   listaTokens.add(new Token(tipo, token, renglon));
            	}
            	
            	
            	else {
            	   listaTokens.add(new Token(0, String.valueOf(c), renglon));
            	    modeloErrores.addElement("	Error: caracter '" + c + "' no valido en la línea " + renglon);
            	    i++;
            	    error=true;
            	}
            	
            	break;
            	
        	}
        }
        for (Token t : listaTokens) {
            modeloLexemas.addRow(new Object[]{t.getLexema(), t.getTipoToken(), t.getRenglon()});
        }

        if (!error) {
            modeloErrores.addElement("No se detectaron errores lexicos :)");
        }

        //return error;
        return listaTokens;

	}
	
	private static int getIdPorPalabra(String palabra) {
	    switch (palabra) {
	        case "Class": return 1;
	        case "int": return 2;
	        case "boolean": return 3;
	        case "float": return 4;
	        case "if": return 5;
	        case "for": return 6;
	        case "while": return 7;
	        case "print": return 8;
	        case "true": return 9;
	        case "false": return 10;
	        default: return 27; // ID
	    }
	}
}
