/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package SDGSweden;

import oru.inf.InfDB;
import oru.inf.InfException;


/**
 *
 * @author aesha
 */
public class SDGSweden {
    private static InfDB idb;
    
   public static void main(String[] args){
       
       try{
      idb =new InfDB("sdgsweden", "3306", "dbAdmin2024", "dbAdmin2024PW");
      new InloggningsFonster(idb).setVisible(true);
      System.out.println("funkar");
       }
       
       
       
       catch(InfException ettUndantagsFel)
       {
       System.out.println("Något blev fel");
       }
   }  
   }
