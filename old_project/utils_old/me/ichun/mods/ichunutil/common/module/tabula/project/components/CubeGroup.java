/*    */ package me.ichun.mods.ichunutil.common.module.tabula.project.components;
/*    */ 
/*    */ import java.util.ArrayList;
/*    */ import org.apache.commons.lang3.RandomStringUtils;
/*    */ 
/*    */ public class CubeGroup {
/*    */   public ArrayList<CubeInfo> cubes;
/*    */   public ArrayList<CubeGroup> cubeGroups;
/*    */   public String name;
/*    */   public boolean txMirror;
/*    */   public boolean hidden;
/*    */   public ArrayList<String> metadata;
/*    */   public String identifier;
/*    */   
/*    */   public CubeGroup(String name) {
/* 16 */     this.cubes = new ArrayList<>();
/* 17 */     this.cubeGroups = new ArrayList<>();
/*    */ 
/*    */ 
/*    */     
/* 21 */     this.txMirror = false;
/*    */     
/* 23 */     this.hidden = false;
/*    */     
/* 25 */     this.metadata = new ArrayList<>();
/*    */     this.name = name;
/*    */     this.identifier = RandomStringUtils.randomAscii(20);
/*    */   }
/*    */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/project/components/CubeGroup.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */