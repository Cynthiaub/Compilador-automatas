package Ejemplos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

import GUI.Interfaz;
import GUI.NumeroLinea;
import analizador.AnalisisLexico;
import analizador.AnalisisSintactico;
import analizador.CodigoIntermedio;
import analizador.Token;

public class CI_Interfaz extends JFrame{
	private static final long serialVersionUID = 1L;
	List<Token> listaTokens = new ArrayList<>();
	
	//colores
    Color fondo= new Color(51,51,51);
    Color lila=new Color(200,162,200);
    Color rosa=new Color(252,175,174);
    Color rosita=new Color(255, 220, 220);
    
  //crear botones
  	JButton btnCI = new JButton("Generar codigo intermedio");
  	JButton btnLimpiar = new JButton("Limpiar");
  	JButton btnSalir =new JButton("Salir");
  	
  	JTextArea AreaTexto = new JTextArea();
  	
  	//tablas
  //tablas
  	String[] ColumnasTokens = {"Token","Tipo", "linea"};
      DefaultTableModel ModeloTokens = new DefaultTableModel(null, ColumnasTokens);
      JTable TablaTokens = new JTable(ModeloTokens);
      JScrollPane ScrollTokens = new JScrollPane(TablaTokens);

      
      DefaultListModel<String> ModeloErrores = new DefaultListModel<>();
      JList<String> ListaErrores = new JList<>(ModeloErrores);
      JScrollPane ScrollErrores = new JScrollPane(ListaErrores);
  	
  //los recuadros de codigo intermedio y codigo objeto
    JScrollPane ScrollCIntermedio = new JScrollPane();
    JTextArea AreaIntermedio = new JTextArea();
  	
    public CI_Interfaz() {
    	setTitle("Compilador");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Componentes();
        setVisible(true);
    }
    
    private void Componentes() {
    	JPanel panelPrincipal = new JPanel(new BorderLayout(0,0));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        panelPrincipal.setBackground(fondo);
        
      //menu de botones
 
		 crearBoton(btnCI);
	     
		 btnCI.addActionListener(e -> generarCI());
	     

        JPanel panelContenido = new JPanel(new BorderLayout(15, 15));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelContenido.setBackground(fondo);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        //area del codigo a analizar
        JPanel panelPrograma = new JPanel(new BorderLayout());
        panelPrograma.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.3),
            Toolkit.getDefaultToolkit().getScreenSize().height));
        
        JLabel lblPrograma = crearEncabezado("PROGRAMA A ANALIZAR");
        panelPrograma.setBackground(fondo);
        panelPrograma.add(lblPrograma, BorderLayout.NORTH);
        
        AreaTexto.setFont(new Font("Consolas", Font.PLAIN, 14));
        AreaTexto.setTabSize(4);
        AreaTexto.setLineWrap(true);
        AreaTexto.setWrapStyleWord(true);

        JScrollPane scrollTexto = new JScrollPane(AreaTexto);
        scrollTexto.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 0, 10, 0),
            BorderFactory.createLineBorder(Color.GRAY)
        ));
        scrollTexto.setBackground(fondo);  
        
        NumeroLinea numeroLinea = new NumeroLinea(AreaTexto);
        scrollTexto.setRowHeaderView(numeroLinea);
        
        panelPrograma.add(scrollTexto, BorderLayout.CENTER);
        

		//resultados ///////
		JPanel panelResultados = new JPanel(new BorderLayout());
		panelResultados.setBackground(fondo);
        JPanel panelTablas = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        
		//tabla de tokens 
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 10);
        panelTablas.add(btnCI, gbc);
        panelTablas.setBackground(fondo);


     // Asignar el JTextArea al JScrollPane
        ScrollCIntermedio.setViewportView(AreaIntermedio);

        // Configurar tamaño y estilo del JScrollPane
        ScrollCIntermedio.setPreferredSize(new Dimension(
            (int)(Toolkit.getDefaultToolkit().getScreenSize().width * 0.17), 250));
        ScrollCIntermedio.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Configurar el JTextArea
        AreaIntermedio.setFont(new Font("Consolas", Font.PLAIN, 14));
        AreaIntermedio.setLineWrap(true);       // salto de línea automático
        AreaIntermedio.setWrapStyleWord(true);  // ajustar por palabra

        // Agregar el JScrollPane al panel
        gbc.gridy = 1;
        gbc.weighty = 0.4;
        gbc.fill = GridBagConstraints.BOTH;
        panelTablas.add(ScrollCIntermedio, gbc);
        
        NumeroLinea numeroLinea1 = new NumeroLinea(AreaIntermedio);
        ScrollCIntermedio.setRowHeaderView(numeroLinea1);
        
        //agregar todo al panel principal
        panelResultados.add(panelTablas, BorderLayout.CENTER);
        //panelContenido.add(panelBotones, BorderLayout.NORTH);
        panelContenido.add(panelPrograma, BorderLayout.WEST);
        panelContenido.add(panelResultados, BorderLayout.CENTER);
      
       
        
        this.getContentPane().add(panelPrincipal);
	}
   
	
	private void crearBoton(JButton boton) {
	    boton.setUI(new javax.swing.plaf.basic.BasicButtonUI()); 
	    boton.setOpaque(true);
	    boton.setContentAreaFilled(true);
	    boton.setBackground(lila);
	    boton.setFont(new Font("Arial", Font.PLAIN, 14));
	    boton.setFocusPainted(false); 
	    boton.setBorder(BorderFactory.createCompoundBorder(
	        BorderFactory.createLineBorder(new Color(140, 90, 40)),
	        BorderFactory.createEmptyBorder(8, 8, 8, 8)
	    ));
	    boton.setPreferredSize(new Dimension(120, 35));
	    
	    boton.addMouseListener(new java.awt.event.MouseAdapter() {
          public void mouseEntered(java.awt.event.MouseEvent evt) {
              boton.setBackground(rosita); 
          }
          public void mouseExited(java.awt.event.MouseEvent evt) {
              boton.setBackground(lila); 
          }
      });
	}

	private void generarCI() {
		listaTokens = AnalisisLexico.analizar(AreaTexto.getText(), ModeloTokens, ModeloErrores); //scanner
		AnalisisSintactico parser = new AnalisisSintactico(listaTokens);//parser
       // CodigoIntermedio ci = new CodigoIntermedio(listaTokens);
       // ci.convertir(); 
      //  AreaIntermedio.setText(ci.obtenerCodigo());
	}
	private JLabel crearEncabezado(String texto) {
		 JLabel encabezado = new JLabel(texto);
	        encabezado.setBackground(rosa);
	        encabezado.setForeground(Color.black);
	        encabezado.setOpaque(true);
	        encabezado.setFont(new Font("Arial", Font.BOLD, 14));
	        encabezado.setHorizontalAlignment(JLabel.CENTER);
	        encabezado.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(new Color(140, 90, 40)),
	            BorderFactory.createEmptyBorder(8, 8, 8, 8)
	        ));
	        return encabezado;
	}
	
	private void limpiarTodo() {
        AreaTexto.setText("");
        
       
    }
	public static void main(String args[]) {
		SwingUtilities.invokeLater(() -> {
            try {
               UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            CI_Interfaz interfaz = new CI_Interfaz();
            interfaz.setLocationRelativeTo(null);
        });
    }
}
