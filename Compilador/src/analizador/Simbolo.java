package analizador;

public class Simbolo {

	//nombre		tipo simbolo		tipo dato		valor		linea		direccion
	private String nombre;
	private String Tdato; // int	| 	float	| 	boolean
	private String valor;  // numero entero 	|	numero decimal	|	true	|	false
	private int linea; // renglon donde fue declarado
	private int direccion; 
	private String Ensamblador;
	
	public Simbolo(String nombre) {
		super();
		this.nombre = nombre;
	}
	
	public Simbolo(String nombre, String tdato, String valor, int linea, int direccion, String ensamblador) {
		super();
		this.nombre = nombre;
		Tdato = tdato;
		this.valor = valor;
		this.linea = linea;
		this.direccion = direccion;
		Ensamblador=ensamblador;
	}

	public String getEnsamblador() {
		return Ensamblador;
	}

	public void setEnsamblador(String ensamblador) {
		Ensamblador = ensamblador;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	
	public String getTdato() {
		return Tdato;
	}

	public void setTdato(String tdato) {
		Tdato = tdato;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public int getLinea() {
		return linea;
	}

	public void setLinea(int linea) {
		this.linea = linea;
	}

	public int getDireccion() {
		return direccion;
	}

	public void setDireccion(int direccion) {
		this.direccion = direccion;
	}


	
	@Override
	public String toString() {
		return  "Nombre: "+nombre +
				",  Tipo de dato: " + Tdato + ",  Valor: " + valor
				+ ",  Linea: " + linea + ",  Dirección: " + direccion +", Ensamblador: "+Ensamblador;
	}
	@Override
	public boolean equals(Object obj) {
	    if (this == obj) return true;
	    if (obj == null || getClass() != obj.getClass()) return false;
	    Simbolo simbolo = (Simbolo) obj;
	    return nombre != null && nombre.equals(simbolo.nombre);
	}

	@Override
	public int hashCode() {
	    return nombre != null ? nombre.hashCode() : 0;
	}


}
