/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package SDGSweden;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import oru.inf.InfDB;
import oru.inf.InfException;


/**
 *
 * @author aesha
 */
public class Projekt extends javax.swing.JFrame {
     private InfDB idb;
     private int aid;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Projekt.class.getName());

    /**
     * Creates new form Projekt
     */
    public Projekt(InfDB idb, int aid) {
         this.idb=idb;
         //sparar den inloggade användarens unika ID
         this.aid=aid;
        initComponents();
        //döljer partnerknappen innan projekten hämtas
        btnVisaPartner.setVisible(false);
        //döljer partnertabellen när fönstret öppnas
        scrollPartner.setVisible(false);
        visaMinaProjekt();
        //Hämtar partneruppgifter när fönstret öppnas.
        visaPartner();
        
    }
  //hämtar och visar den inloggade användarens projekt  
   private void visaMinaProjekt(){
       try{
        //använder den inloggade användarens aid för att hämta personens tilldelade projekt
       String sqlFraga= "Select projekt.pid, projektnamn, beskrivning, startdatum, slutdatum, status, prioritet from ans_proj,projekt "
       + "where ans_proj.pid=projekt.pid and "
       + "ans_proj.aid= "+aid;
        ArrayList<HashMap<String, String>> allaProjekt=idb.fetchRows(sqlFraga);
        //Hämtar tabellens modell för att kunna lägga till projekten som rader
        DefaultTableModel modell=(DefaultTableModel)tblMinaProjekt.getModel();
         for(HashMap<String, String> projekt: allaProjekt){
        int projektid= Integer.parseInt(projekt.get("pid"));
        String projektnamn= projekt.get("projektnamn");
        String beskrivning= projekt.get("beskrivning");
        String startdatum = projekt.get("startdatum");
        String slutdatum = projekt.get("slutdatum");
        String status= projekt.get("status");
        String prioritet= projekt.get("prioritet");
        modell.addRow(new Object[]{projektid,projektnamn,beskrivning,startdatum,slutdatum,status,prioritet});
         }
        // visar partnerknappen om användaren har tilldelade projekt
        //getroecount returnerar antalet rader i tabellen
        //visar partnerknappen om det finns projekt
        if(tblMinaProjekt.getRowCount()>0){
         btnVisaPartner.setVisible(true);    
         }
       }catch (InfException ex) {
            System.out.println(ex.getMessage());
     }
    }
   private void visaPartner(){
   //hämtar och visar partner som samarbetar i användarens tilldelade projekt.
   try{
   String sqlFraga="SELECT partner.namn,kontaktperson,kontaktepost,telefon, adress,branch, stad from ans_proj,projekt_partner,partner "
+ "where ans_proj.pid=projekt_partner.pid and "
+ "projekt_partner.partner_pid=partner.pid and "
+ "ans_proj.aid= "+aid;
  ArrayList<HashMap<String, String>> allaPartner=idb.fetchRows(sqlFraga);
  DefaultTableModel modell=(DefaultTableModel)tblPartner.getModel();
  for(HashMap<String, String> partner: allaPartner){
      String namn= partner.get("namn");
      String kontaktperson=partner.get("kontaktperson");
      String kontaktepost=partner.get("kontaktepost");
      String telefon=partner.get("telefon");
      String adress=partner.get("adress");
      String branch=partner.get("branch");
      String stad=partner.get("stad");
      //hämtar stadens namn med hjälp av stadens id
      String sqlStad="select namn from stad "
              + "where sid= "+ stad;
      String stadnamn=idb.fetchSingle(sqlStad);
      modell.addRow(new Object[]{namn,kontaktperson,kontaktepost,telefon,adress,branch,stadnamn});
  } 
   }catch (InfException ex) {
            System.out.println(ex.getMessage());    
   }
   }
   
   
   //söker efter aktiva projekt på användarens avdelning inom ett datumintervall
   private void sokProjekt(LocalDate frandatum, LocalDate tilldatum){
       try{
        //hämtar avdelningsnumret med hjälp av den inloggade användarens aid
        //använder fetchsingel eftersom vi bara behöver ett värde
        //avdelningsnumret används sedan för att söka efter projekt
        //som anställda på samma avdelning är delaktiga i.
        String sqlFraga= "Select avdelning from anstalld "
         + " where aid= "+ aid;
        String avdelning=idb.fetchSingle(sqlFraga);
        //använder Distinct för att undvika att samma projekt visas flera gånger
        //när flera anställda på samma avdelning deltar i projektet
        //visar även projekt som börjar före eller slutar efter
        //det valda datumintervallet, om projekten pågår under 
        //någon del av intervallet
    String sqlProjekt="select Distinct projekt.pid,projektnamn,beskrivning,startdatum,slutdatum,status,prioritet from anstalld,ans_proj,projekt where " 
     +"anstalld.aid=ans_proj.aid and " 
     +"ans_proj.pid=projekt.pid and  "
     +" anstalld.avdelning= " + avdelning + " and  "
     +"status='pågående' and  "
     +"startdatum<='"+ tilldatum + "' and  "
     +"slutdatum>='"+ frandatum + "' ";
    //hämtar alla projekt som uppfyller sökvillkoren
 ArrayList<HashMap<String, String>> soktaProjekt=idb.fetchRows(sqlProjekt);
  DefaultTableModel modell=(DefaultTableModel)tblSokProjekt.getModel();
    //tömmer tabellen innan nya sökresultat visas ifall användaren har gjort ny sökning
    modell.setRowCount(0);
      //kontrollerar om sökningen gav några resultat
      if(soktaProjekt==null||soktaProjekt.isEmpty()){
        JOptionPane.showMessageDialog(this,"Inga aktiva projekt hittades inom det valda datumintervallet");
        return;
      }
  for(HashMap<String, String> projekt: soktaProjekt){ 
    int projektid= Integer.parseInt(projekt.get("pid"));
        String projektnamn= projekt.get("projektnamn");
        String beskrivning= projekt.get("beskrivning");
        String startdatum = projekt.get("startdatum");
        String slutdatum = projekt.get("slutdatum");
        String status= projekt.get("status");
        String prioritet= projekt.get("prioritet");
        modell.addRow(new Object[]{projektid,projektnamn,beskrivning,startdatum,slutdatum,status,prioritet});  
  }     
  }catch (InfException ex) {
     System.out.println(ex.getMessage());
   }
   }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabProjekt = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        scrollMinaProjekt = new javax.swing.JScrollPane();
        tblMinaProjekt = new javax.swing.JTable();
        btnVisaPartner = new javax.swing.JButton();
        scrollPartner = new javax.swing.JScrollPane();
        tblPartner = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lblFranDatum = new javax.swing.JLabel();
        tfFranDatum = new javax.swing.JTextField();
        lblTillDatum = new javax.swing.JLabel();
        tfTillDatum = new javax.swing.JTextField();
        btnSokProjekt = new javax.swing.JButton();
        scrollSokProjekt = new javax.swing.JScrollPane();
        tblSokProjekt = new javax.swing.JTable();
        lblFrånDatumFormat = new javax.swing.JLabel();
        lblTillDatumFormat = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Projekt");

        tblMinaProjekt.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Projekt-ID", "Projektnamn", "Beskrivning", "Startdatum", "Slutdatum", "Status", "Prioritet"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollMinaProjekt.setViewportView(tblMinaProjekt);
        if (tblMinaProjekt.getColumnModel().getColumnCount() > 0) {
            tblMinaProjekt.getColumnModel().getColumn(0).setPreferredWidth(90);
            tblMinaProjekt.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblMinaProjekt.getColumnModel().getColumn(2).setPreferredWidth(250);
            tblMinaProjekt.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblMinaProjekt.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblMinaProjekt.getColumnModel().getColumn(5).setPreferredWidth(100);
            tblMinaProjekt.getColumnModel().getColumn(6).setPreferredWidth(80);
        }

        btnVisaPartner.setText("Visa Partner");
        btnVisaPartner.addActionListener(this::btnVisaPartnerActionPerformed);

        tblPartner.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Namn", "Kontaktperson", "kontaktepost", "Telefon", "Adress", "Bransch", "Stad"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPartner.setViewportView(tblPartner);
        if (tblPartner.getColumnModel().getColumnCount() > 0) {
            tblPartner.getColumnModel().getColumn(0).setPreferredWidth(160);
            tblPartner.getColumnModel().getColumn(1).setPreferredWidth(120);
            tblPartner.getColumnModel().getColumn(2).setPreferredWidth(210);
            tblPartner.getColumnModel().getColumn(3).setPreferredWidth(120);
            tblPartner.getColumnModel().getColumn(4).setPreferredWidth(150);
            tblPartner.getColumnModel().getColumn(5).setPreferredWidth(110);
            tblPartner.getColumnModel().getColumn(6).setPreferredWidth(90);
        }

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnVisaPartner)
                .addContainerGap(642, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(scrollMinaProjekt, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPartner))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(scrollMinaProjekt, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnVisaPartner)
                .addGap(18, 18, 18)
                .addComponent(scrollPartner, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 120, Short.MAX_VALUE))
        );

        tabProjekt.addTab("Mina projekt", jPanel1);

        lblFranDatum.setText("Från datum:");

        lblTillDatum.setText("Till datum:");

        btnSokProjekt.setText("Sök");
        btnSokProjekt.addActionListener(this::btnSokProjektActionPerformed);

        tblSokProjekt.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Projekt-ID", "Projektnamn", "Beskrivning", "Startdatum", "Slutdatum", "Status", "Prioritet"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollSokProjekt.setViewportView(tblSokProjekt);
        if (tblSokProjekt.getColumnModel().getColumnCount() > 0) {
            tblSokProjekt.getColumnModel().getColumn(0).setPreferredWidth(90);
            tblSokProjekt.getColumnModel().getColumn(1).setPreferredWidth(110);
            tblSokProjekt.getColumnModel().getColumn(2).setPreferredWidth(250);
            tblSokProjekt.getColumnModel().getColumn(3).setPreferredWidth(110);
            tblSokProjekt.getColumnModel().getColumn(4).setPreferredWidth(110);
            tblSokProjekt.getColumnModel().getColumn(5).setPreferredWidth(100);
            tblSokProjekt.getColumnModel().getColumn(6).setPreferredWidth(90);
        }

        lblFrånDatumFormat.setForeground(new java.awt.Color(102, 102, 102));
        lblFrånDatumFormat.setText("ÅÅÅÅ-MM-DD");

        lblTillDatumFormat.setForeground(new java.awt.Color(102, 102, 102));
        lblTillDatumFormat.setText("ÅÅÅÅ-MM-DD");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSokProjekt)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFranDatum, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTillDatum))
                        .addGap(33, 33, 33)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfFranDatum, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tfTillDatum, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFrånDatumFormat)
                            .addComponent(lblTillDatumFormat))))
                .addContainerGap(386, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollSokProjekt, javax.swing.GroupLayout.DEFAULT_SIZE, 728, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFranDatum, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfFranDatum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFrånDatumFormat))
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTillDatum)
                    .addComponent(tfTillDatum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTillDatumFormat))
                .addGap(32, 32, 32)
                .addComponent(btnSokProjekt)
                .addGap(18, 18, 18)
                .addComponent(scrollSokProjekt, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        tabProjekt.addTab("Sök projekt", jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(tabProjekt)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabProjekt)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVisaPartnerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVisaPartnerActionPerformed
   // kontrollerar om partnertabellen är synlig
      //visar eller döljer partnertabellen när användaren klickar på knappen
      if(scrollPartner.isVisible()){
       scrollPartner.setVisible(false);     
      }else{
          scrollPartner.setVisible(true);
      }
      //uppdaterar panelen alltså gränssnittet så att knappen fungerar som den ska
      //när partnertabellen visas eller döljs.
      jPanel1.revalidate();
      jPanel1.repaint();
     
    }//GEN-LAST:event_btnVisaPartnerActionPerformed

    private void btnSokProjektActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSokProjektActionPerformed
      //hämtar datum som användaren har skrivit in
      String franDatum= tfFranDatum.getText();
      String tillDatum=tfTillDatum.getText();
      //kontrollerar om något av datumfälten är tomt
      if(franDatum.isEmpty()|| tillDatum.isEmpty()){
          JOptionPane.showMessageDialog(this,"Ange både fråndatum och tilldatum");
          //avbryter sökningen om ett datum saknas
          return;
      }
       //vi ville också kontrollerar att användare har skrivit giltiga datum
       try{
       //omvandla texten till datum
        LocalDate startdatum=LocalDate.parse(franDatum);
        LocalDate slutdatum=LocalDate.parse(tillDatum);
        //nu kontrollerar vi om att startdatum inte är efter slutdatum
        if(startdatum.isAfter(slutdatum)){
         JOptionPane.showMessageDialog(this,"Fråndatum får inte vara efter tilldatum");  
         return;
        }
        //startar sökningen med de kontrollerade datumen
        sokProjekt(startdatum,slutdatum);
       } //visar ett felmeddelande om något datum är fel
       catch(DateTimeParseException ex){
       JOptionPane.showMessageDialog(this,"Ange ett giltigt datum i formatet ÅÅÅÅ-MM-DD");
    }
    }//GEN-LAST:event_btnSokProjektActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        //java.awt.EventQueue.invokeLater(() -> new Projekt().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSokProjekt;
    private javax.swing.JButton btnVisaPartner;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblFranDatum;
    private javax.swing.JLabel lblFrånDatumFormat;
    private javax.swing.JLabel lblTillDatum;
    private javax.swing.JLabel lblTillDatumFormat;
    private javax.swing.JScrollPane scrollMinaProjekt;
    private javax.swing.JScrollPane scrollPartner;
    private javax.swing.JScrollPane scrollSokProjekt;
    private javax.swing.JTabbedPane tabProjekt;
    private javax.swing.JTable tblMinaProjekt;
    private javax.swing.JTable tblPartner;
    private javax.swing.JTable tblSokProjekt;
    private javax.swing.JTextField tfFranDatum;
    private javax.swing.JTextField tfTillDatum;
    // End of variables declaration//GEN-END:variables
}
