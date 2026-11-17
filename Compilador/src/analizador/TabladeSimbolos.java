
package analizador;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class TabladeSimbolos {

	private List<Simbolo> simbolos;                  
    private Deque<List<Simbolo>> pilaBloques;         
    private final List<String> listaErrores = new ArrayList<>();
    private int numBloque=0;
    private int dir=0;
    
	//tabla de simbolos
	 
	 public TabladeSimbolos() {
		 simbolos = new ArrayList<>();
		}
	     
	 public List<Simbolo> getSimbolos() {
	        return simbolos;
	    }
	   
	 public void agregarSimbolo(Token token, String tipoD) {
	         if(buscarSimbolo(token.getLexema())==null) {
	        	 Simbolo nuevo = new Simbolo(token.getLexema());
		         nuevo.setTdato(tipoD);
		         nuevo.setLinea(token.getRenglon());
		         nuevo.setDireccion(agregarDireccion(tipoD));
		         nuevo.setEnsamblador(agregarTipoE(tipoD));
		         simbolos.add(nuevo);
	         }
	         else {
	        	 listaErrores.add("Error semantico: '" + token.getLexema() + "' ya fue declarado.");
	         }
	     }
	 //variables temporales
	 public void agregarSimbolo(String s, String tipoD) {
		 Simbolo nuevo = new Simbolo(s);
         nuevo.setTdato(tipoD);
         nuevo.setDireccion(agregarDireccion(tipoD));
         nuevo.setEnsamblador(agregarTipoE(tipoD));
         simbolos.add(nuevo);
     }
	 
	 private String agregarTipoE(String tipoD) {
		 String t=null;
		 if("int".equals(tipoD)||"float".equals(tipoD)) {
			 t="DW";
		 }
		 else if("boolean".equals(tipoD)) {
        	 t="DB";
         }
		 return t;
	 }
 	     private int agregarDireccion(String TipoDato) {
	    	 int aux=dir;
	    	 if("int".equals(TipoDato) || "float".equals(TipoDato)) {
	    		 dir=dir+2;
	    	 }
	    	 else if("boolean".equals(TipoDato)) {
	    		 dir=dir+1;
	    	 }
	    	 return aux;
	     }
	    
	     public Simbolo buscarSimbolo(String nombre) {
	    	 Simbolo encontrado=null;
	    	 for (Simbolo s : simbolos) {
                 if (s.getNombre().equals(nombre)) {
                     encontrado=s;
                 }
	    	 }
	         return encontrado;
	     }

	     public void agregarValor(String nombre, String valor) {
	    	    Simbolo s = buscarSimbolo(nombre);
	    	    if (s == null) {
	    	        listaErrores.add("Error semántico: la variable " + nombre + " no fue declarada");
	    	        return;
	    	    }
	    	    String tipoDato = s.getTdato();
	    	    if ("int".equals(tipoDato)) {
	    	        try {
	    	            double val = Double.parseDouble(valor);
	    	            if (val == (int) val) {
	    	                s.setValor(String.valueOf((int) val)); 
	    	            } else {
	    	                listaErrores.add("Error semántico: el valor '" + valor + "' no es un int válido para " + nombre);
	    	            }
	    	        } catch (NumberFormatException e) {
	    	            listaErrores.add("Error semántico: el valor '" + valor + "' no es un int válido para " + nombre);
	    	        }
	    	        return;
	    	    }
	    	    if ("float".equals(tipoDato)) {
	    	        try {
	    	            Float.parseFloat(valor);
	    	            s.setValor(valor);
	    	        } catch (NumberFormatException e) {
	    	            listaErrores.add("Error semántico: el valor '" + valor + "' no es un float válido para " + nombre);
	    	        }
	    	        return;
	    	    }
	    	    if ("boolean".equals(tipoDato)) {
	    	        if ("true".equals(valor) || "false".equals(valor)) {
	    	            s.setValor(valor);
	    	        } else {
	    	            listaErrores.add("Error semántico: el valor '" + valor + "' no es un boolean válido para " + nombre);
	    	        }
	    	        return;
	    	    }
	    	    listaErrores.add("Error semántico: tipo incompatible al asignar '" + valor + "' a " + nombre);
	    	}

    public String obtenerValorVariable(String nombre) {
        for (Simbolo s : simbolos) {
            if (s.getNombre().equals(nombre)) {
                return s.getValor(); 
            }
        }
        return null;
    }
	
	public void mostrarSimbolos() {
	    System.out.println("---- TABLA DE SÍMBOLOS ----");
	    for (Simbolo s : simbolos) {
	        System.out.println(s);
	    }
	    System.out.println("---------------------------");
	    System.out.println("--- ERRORES	---");
	    for(String e: listaErrores) {
	    	System.out.println(e);
	    }
	    System.out.println("---------------------------");
	    
	}
	public List<String> obtenerErrores() {
	    return new ArrayList<>(listaErrores); // devuelve una copia para no modificar la lista interna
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
	private String evaluarPostfija(List<Token> postfija) {
	    List<String> pila = new ArrayList<>();
	    
	    for (Token t : postfija) {
	        int id = t.getTokenid();
	        
	        if (id == 29 || id == 30 || id == 9 || id == 10) { 
	            pila.add(t.getLexema());
	        } else if (id == 27) {
	            String valor = obtenerValorVariable(t.getLexema());
	            if (valor == null) {
	                listaErrores.add("Error semantico: Variable " + t.getLexema() + " no tiene valor asignado.");
	                return null;
	            }
	            pila.add(valor);
	        } else if (id >= 16 && id <= 19) {
	            if (pila.size() < 2) {
	                listaErrores.add("Error semantico: faltan operandos para el operador " + t.getLexema());
	                return null;
	            }
	            String b = pila.remove(pila.size() - 1);
	            String a = pila.remove(pila.size() - 1);
	            String resultado = operar(a, b, t.getLexema());
	            pila.add(resultado);
	        }
	    }
	    return pila.isEmpty() ? null : pila.get(0);
	}

	private String operar(String a, String b, String op) {
	    try {
	        float x = Float.parseFloat(a);
	        float y = Float.parseFloat(b);
	        switch (op) {
	            case "+": return String.valueOf(x + y);
	            case "-": return String.valueOf(x - y);
	            case "*": return String.valueOf(x * y);
	            case "/": return String.valueOf(x / y);
	        }
	    } catch (NumberFormatException e) {
	        
	        listaErrores.add("Error semantico: no se puede operar " + a + " " + op + " " + b);
	    }
	    return null;
	}

	public void asignarExpresion(String nombre, List<Token> tokensExpresion) {
	    List<Token> postfija = infijaAPostfija(tokensExpresion);

	    String resultado = evaluarPostfija(postfija);

	    if (resultado != null) {
	        agregarValor(nombre, resultado);
	    } else {
	        listaErrores.add("Error semantico: al evaluar la expresión para " + nombre);
	    }
	}
	
	///------------------------------------------------------------------------------------------------------------------
	//condiciones
	public boolean validarCondicion(Token izquierda, Token operador, Token derecha, int bloque) {
        Simbolo sIzq = null;
        Simbolo sDer = null;

        if (izquierda.getTokenid() == 27) { // id
            sIzq = buscarSimbolo(izquierda.getLexema());
            if (sIzq == null) {
            	listaErrores.add("Error semántico: variable '" + izquierda.getLexema() + "' no declarada.");
                return false;
            }
        }
        if (derecha != null && derecha.getTokenid() == 27) {
            sDer = buscarSimbolo(derecha.getLexema());
            if (sDer == null) {
            	listaErrores.add("Error semántico: variable '" + derecha.getLexema() + "' no declarada.");
                return false;
            }
        }
        if (operador == null && derecha == null) {
            if (sIzq != null && !"boolean".equals(sIzq.getTdato())) {
            	listaErrores.add("Error semántico: la variable '" + izquierda.getLexema() +
                        "' no es de tipo boolean.");
                return false;
            }
            return true;
        }

        if (operador != null && derecha != null) {
            String tipoIzq = (sIzq != null) ? sIzq.getTdato() : tipoToken(izquierda);
            String tipoDer = (sDer != null) ? sDer.getTdato() : tipoToken(derecha);

            if (!tipoIzq.equals(tipoDer)) {
                listaErrores.add("Error semántico: tipos incompatibles en condición (" +
                        tipoIzq + " " + operador.getLexema() + " " + tipoDer + ")");
                return false;
            }
            return true;
        }
        listaErrores.add("Error semántico: condición inválida.");
        return false;
    }

    private String tipoToken(Token t) {
        if (t == null) return "null";
        if (t.getTokenid() == 29) return "float";  // número decimal
        if (t.getTokenid() == 30) return "int";    // número entero
        if (t.getTokenid() == 9 || t.getTokenid() == 10) return "boolean"; // true/false
        return "desconocido";
    }

    public void esTipoInt(String nombre) {
    	Simbolo s= buscarSimbolo(nombre);
    	if (s == null) {
            // Registrar error semántico en vez de romper
    		listaErrores.add("Error semantico: variable '" + nombre + "' no declarada.");
        }
    	else if(!"int".equals(s.getTdato())) {
    		listaErrores.add("Error semántico: el id '" + nombre + "' debe ser de tipo int");
    	}
    	
        
    	
    }

   
    
}
