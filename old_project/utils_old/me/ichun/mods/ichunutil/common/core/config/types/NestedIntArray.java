/*    */ package me.ichun.mods.ichunutil.common.core.config.types;
/*    */ 
/*    */ import java.util.ArrayList;
/*    */ import java.util.Map;
/*    */ import java.util.TreeMap;
/*    */ 
/*    */ public class NestedIntArray
/*    */ {
/*  9 */   public TreeMap<Integer, ArrayList<Integer>> values = new TreeMap<>();
/*    */ 
/*    */   
/*    */   public NestedIntArray(TreeMap<Integer, ArrayList<Integer>> vals) {
/* 13 */     this.values = vals;
/*    */   }
/*    */ 
/*    */   
/*    */   public String serialize() {
/* 18 */     StringBuilder sb = new StringBuilder();
/* 19 */     boolean added = false;
/* 20 */     for (Map.Entry<Integer, ArrayList<Integer>> e : this.values.entrySet()) {
/*    */       
/* 22 */       if (added)
/*    */       {
/* 24 */         sb.append(", ");
/*    */       }
/*    */       
/* 27 */       sb.append(e.getKey());
/*    */       
/* 29 */       for (int i = 0; i < ((ArrayList)e.getValue()).size(); i++) {
/*    */         
/* 31 */         sb.append(": ");
/* 32 */         sb.append(((ArrayList)e.getValue()).get(i));
/*    */       } 
/*    */       
/* 35 */       added = true;
/*    */     } 
/* 37 */     return sb.toString();
/*    */   }
/*    */ 
/*    */   
/*    */   public void deserialize(String s, int min, int max, int nestedMin, int nestedMax) {
/* 42 */     String[] split = s.split(", *");
/*    */     
/* 44 */     if (split.length > 0 && !split[0].equalsIgnoreCase(""))
/*    */     {
/* 46 */       for (String splits : split) {
/*    */         
/* 48 */         String[] split1 = splits.split(": *");
/* 49 */         if (split1.length > 0 && !split1[0].equalsIgnoreCase(""))
/*    */           
/*    */           try {
/*    */             
/* 53 */             if (split1.length == 1)
/*    */             {
/* 55 */               int val = Integer.parseInt(split1[0]);
/* 56 */               if (val <= max && val >= min)
/*    */               {
/* 58 */                 this.values.put(Integer.valueOf(val), new ArrayList<>());
/*    */               }
/*    */             }
/*    */             else
/*    */             {
/* 63 */               ArrayList<Integer> ints = new ArrayList<>();
/* 64 */               for (int i = 1; i < split1.length; i++) {
/*    */ 
/*    */                 
/*    */                 try {
/* 68 */                   int j = Integer.parseInt(split1[i]);
/* 69 */                   if (j <= nestedMax && j >= nestedMin)
/*    */                   {
/* 71 */                     ints.add(Integer.valueOf(j));
/*    */                   }
/*    */                 }
/* 74 */                 catch (NumberFormatException e) {
/*    */                   
/* 76 */                   e.printStackTrace();
/*    */                 } 
/*    */               } 
/* 79 */               int val = Integer.parseInt(split1[0]);
/* 80 */               if (val <= max && val >= min)
/*    */               {
/* 82 */                 this.values.put(Integer.valueOf(val), ints);
/*    */               }
/*    */             }
/*    */           
/* 86 */           } catch (NumberFormatException e) {
/*    */             
/* 88 */             e.printStackTrace();
/*    */           }  
/*    */       } 
/*    */     }
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/types/NestedIntArray.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */