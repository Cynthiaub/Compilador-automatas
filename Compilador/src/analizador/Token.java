package analizador;

public class Token {
	private String tipoToken; //pal-reservada
	private int tokenid; //2
	private String lexema;//int
	private int renglon;
	public Token(int tokenid, String lexema, int renglon) {
		super();
		this.tipoToken = obtenerTipoPorId(tokenid);
		this.tokenid = tokenid;
		this.lexema = lexema;
		this.renglon = renglon;
	}
	private String obtenerTipoPorId(int id) {
        switch (id) {
            case 1: //Class
            case 2: //int
            case 3: //boolean
            case 4: //float
            case 5:	//if
            case 6: //for
            case 7: //while
            case 8: //print
            case 9:	//true
            case 10: //false
            	return "PAL-RESERVADA";
      
            case 11: return "LLAVE-A"; 				//	{
            case 12: return "LLAVE-C";				//	}
            case 13: return "PUNTO-COMA";			//	;
            case 14: return "PARENTESIS-A";			//	(
            case 15: return "PARENTESIS-C";			//	)
            case 16: return "OP-SUMA";				//	+
            case 17: return "OP-RESTA";				//	-
            case 18: return "OP-MULT";				//	*
            case 19: return "OP-DIV";				//  /
            case 20: return "SIM-ASIGNACION";		//	=
            case 21: return "OP-MENOR-IGUAL";		//	<=
            case 22: return "OP-MENOR-QUE";			//	<
            case 23: return "OP-MAYOR-IGUAL";		//	>=
            case 24: return "OP-MAYOR-QUE";			//	>
            case 25: return "OP-IGUAL-QUE";			// 	==
            case 26: return "OP-DIFERENTE-A";		//	!=
            case 27: return "ID";					
            case 28: return "TEXTO";
            case 29: return "NUM-DECIMAL";
            case 30: return "NUM-ENTERO";
            default: return "ERROR";
        }
    }
	public String getTipoToken() {
		return tipoToken;
	}
	public void setTipoToken(String tipoToken) {
		this.tipoToken = tipoToken;
	}
	public int getTokenid() {
		return tokenid;
	}
	public void setTokenid(int tokenid) {
		this.tokenid = tokenid;
	}
	public String getLexema() {
		return lexema;
	}
	public void setLexema(String lexema) {
		this.lexema = lexema;
	}
	public int getRenglon() {
		return renglon;
	}
	public void setRenglon(int renglon) {
		this.renglon = renglon;
	}
	
	


}
