package analizador;

import java.util.ArrayList;
import java.util.List;

public class AnalisisSemantico {
	/*
	 * en el semantico vamos a verificar:
	 * 
	 * -en declaracion agregar simbolos nuevos  				*
	 * -en asignacion verificar el valor con el tipo de dato
	 * -en iteracion que id sea int
	 * -en condicion que tenga logica todo
	 * -el for tambien
	 * */
	
	public List<Simbolo> simbolos; 
	private final List<String> listaErrores = new ArrayList<>();
	
	
	 private boolean hayError = false;
	 private boolean found=false;  //found=true cuando la sentencia este correcta
	  
	 private boolean errores = false;
	 private String error;

	//tabla de simbolos
	
	public void agregarSimbolo(Token token, String tipoS, String tipoD) { //se manda llamar en declaracion de variable y en programa
		Simbolo nuevo = new Simbolo(token.getLexema());
		nuevo.setTsimbolo(tipoS);
		nuevo.setTdato(tipoD);
	    if (simbolos.contains(nuevo)) {
	        listaErrores.add("Error semántico: El identificador " + token.getLexema() + " ya fue declarado ");
	    } else {
	        simbolos.add(nuevo);
	    }
	}
	
	public void agregarValor() { //se manda llamar en asignaciondevalor 
		//checamos si el simbolo ya fue declarado
		//si no, mandamos un mensaje de error 
		
		//el valor puede ser:
		// int 		- numero entero
		// boolean	- true o false
		// float	- numero decimal
		
	}
	
	
	public void agregarLinea() {
		
	}
	public void asignarDireccion() {
		
	}

}
