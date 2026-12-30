/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package SDGSweden;

import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 *
 * @author evang
 */
public class Validering {
  //metod som kontrollerar att man inte lämnat textrutan tomm. om rutan är tomm skrivs det ut ett felmeddelande.
   public static boolean textFaltHarVärde(JTextField rutaAttKolla){
     boolean resultat=true;
     
     if(rutaAttKolla.getText().isEmpty()){
         JOptionPane.showMessageDialog(null, "Inmatningsrutan är tomm");
         resultat=false;
         rutaAttKolla.requestFocus();
     }
     
     
     return resultat;
   }
}

// metod som kontrollerar om en sträng matats in där en int ska matas in.om en sträng matats in då fräkser metoden omvandla
   //den till en int. annars skrivs ett felmeddelande på skärmen.

   //public static boolean arHeltal(JTextField rutaAttKolla){
   //  boolean resultat= true;
    // try {
       // String inStrang = rutaAttKolla.getText();
       //Integer.parseInt(inStrang);
//rutaAttKolla.requestFocus();
    // }
             
      //   catch(NumberFormatException e){
        //            JOptionPane.showMessageDialog(null, "Var god ange ett heltal");
                // resultat=false;
        // }     
     
    // return resultat; 
  // }
//}
 
//public static boolean arDatumKorrekt(JTextField rutaAttKolla) {

   // boolean resultat = true;

    //try {
        //LocalDate.parse(rutaAttKolla.getText());
    //} catch (DateTimeParseException e) {
       // JOptionPane.showMessageDialog(null, "Ange ett giltigt datum enligt formatet ÅÅÅÅ-MM-DD");
        //resultat = false;
        //rutaAttKolla.requestFocus();
    //}

    //return resultat;
//}
   
   //public static boolean startDatumForeSlutDatum(JTextField startDatum, JTextField slutDatum) {

   // LocalDate start = LocalDate.parse(startDatum.getText());
    //LocalDate slut = LocalDate.parse(slutDatum.getText());

    //if (start.isAfter(slut)) {
        //JOptionPane.showMessageDialog(null, "Startdatum kan inte vara efter slutdatum");
        //startDatum.requestFocus();
        //return false;
    //}

    //return true;
//}

