package codigoObjeto;

public class FilaC {
    String instruccion;
    String etiqueta;
    int tamano;        // DB = 1, DW = 2
    int direccion;     //decimal
    String offset;		//dir binaria
    String contenido;  // binario
    String desp;
    String datos;

    
    public FilaC(String instruccion, String etiqueta, int tamano, int direccion, String offset, String contenido,
			String desp, String datos) {
		super();
		this.instruccion = instruccion;
		this.etiqueta = etiqueta;
		this.tamano = tamano;
		this.direccion = direccion;
		this.offset = offset;
		this.contenido = contenido;
		this.desp = desp;
		this.datos = datos;
	}
    


	public FilaC() {
		super();
	}



	public String getInstruccion() {
		return instruccion;
	}


	public void setInstruccion(String instruccion) {
		this.instruccion = instruccion;
	}


	public String getEtiqueta() {
		return etiqueta;
	}


	public void setEtiqueta(String etiqueta) {
		this.etiqueta = etiqueta;
	}


	public int getTamano() {
		return tamano;
	}


	public void setTamano(int tamano) {
		this.tamano = tamano;
	}


	public int getDireccion() {
		return direccion;
	}


	public void setDireccion(int direccion) {
		this.direccion = direccion;
	}


	public String getOffset() {
		return offset;
	}


	public void setOffset(String offset) {
		this.offset = offset;
	}


	public String getContenido() {
		return contenido;
	}


	public void setContenido(String contenido) {
		this.contenido = contenido;
	}


	public String getDesp() {
		return desp;
	}


	public void setDesp(String desp) {
		this.desp = desp;
	}


	public String getDatos() {
		return datos;
	}


	public void setDatos(String datos) {
		this.datos = datos;
	}

	@Override
	public String toString() {
	    // Si el contenido es nulo o "0000 0000", devolver cadena vacía
	    if (contenido == null || contenido.equals("0000 0000")) {
	        return "";
	    }
	    return offset + " | " + contenido + " " + desp;
	}
}