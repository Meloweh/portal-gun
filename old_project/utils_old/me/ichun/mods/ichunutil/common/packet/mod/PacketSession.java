/*     */ package me.ichun.mods.ichunutil.common.packet.mod;
/*     */ 
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import java.lang.reflect.Field;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import java.util.TreeMap;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigBase;
/*     */ import me.ichun.mods.ichunutil.common.core.config.ConfigHandler;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.Colour;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.NestedIntArray;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraftforge.fml.common.network.ByteBufUtils;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ 
/*     */ public class PacketSession
/*     */   extends AbstractPacket
/*     */ {
/*     */   public ConfigBase config;
/*     */   public String modId;
/*     */   public HashMap<String, Object> vars;
/*     */   
/*     */   public PacketSession() {}
/*     */   
/*     */   public PacketSession(ConfigBase config) {
/*  28 */     this.config = config;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void writeTo(ByteBuf buffer) {
/*  34 */     ByteBufUtils.writeUTF8String(buffer, this.config.getModId());
/*     */     
/*  36 */     for (Map.Entry<Field, Object> e : (Iterable<Map.Entry<Field, Object>>)this.config.session.entrySet()) {
/*     */       
/*  38 */       ByteBufUtils.writeUTF8String(buffer, ((Field)e.getKey()).getName());
/*     */       
/*  40 */       Object obj = e.getValue();
/*  41 */       Class<?> clz = obj.getClass();
/*  42 */       if (clz.equals(int.class) || clz.equals(Integer.class)) {
/*     */         
/*  44 */         buffer.writeInt(0);
/*     */         
/*  46 */         buffer.writeInt(((Integer)obj).intValue()); continue;
/*     */       } 
/*  48 */       if (clz.equals(int[].class)) {
/*     */         
/*  50 */         buffer.writeInt(1);
/*     */         
/*  52 */         int[] ints = (int[])obj;
/*  53 */         buffer.writeInt(ints.length);
/*  54 */         for (int i = 0; i < ints.length; i++)
/*     */         {
/*  56 */           buffer.writeInt(ints[i]); } 
/*     */         continue;
/*     */       } 
/*  59 */       if (clz.equals(NestedIntArray.class)) {
/*     */         
/*  61 */         buffer.writeInt(2);
/*     */         
/*  63 */         ByteBufUtils.writeUTF8String(buffer, ((NestedIntArray)obj).serialize());
/*     */         continue;
/*     */       } 
/*  66 */       if (clz.equals(Colour.class)) {
/*     */         
/*  68 */         buffer.writeInt(3);
/*     */         
/*  70 */         ByteBufUtils.writeUTF8String(buffer, ((Colour)obj).serialize()); continue;
/*     */       } 
/*  72 */       if (clz.equals(String.class)) {
/*     */         
/*  74 */         buffer.writeInt(4);
/*     */         
/*  76 */         ByteBufUtils.writeUTF8String(buffer, (String)obj); continue;
/*     */       } 
/*  78 */       if (clz.equals(String[].class)) {
/*     */         
/*  80 */         buffer.writeInt(5);
/*     */         
/*  82 */         String[] strings = (String[])obj;
/*  83 */         buffer.writeInt(strings.length);
/*  84 */         for (int i = 0; i < strings.length; i++)
/*     */         {
/*  86 */           ByteBufUtils.writeUTF8String(buffer, strings[i]);
/*     */         }
/*     */         
/*     */         continue;
/*     */       } 
/*  91 */       throw new RuntimeException("Trying to send an unsupported field for a session: " + clz.getName());
/*     */     } 
/*     */     
/*  94 */     ByteBufUtils.writeUTF8String(buffer, "##endPacket");
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void readFrom(ByteBuf buffer) {
/* 100 */     this.modId = ByteBufUtils.readUTF8String(buffer);
/* 101 */     this.vars = new HashMap<>();
/*     */     
/* 103 */     String var = ByteBufUtils.readUTF8String(buffer);
/* 104 */     while (!var.equals("##endPacket")) {
/*     */       
/* 106 */       int type = buffer.readInt();
/*     */       
/* 108 */       if (type == 0) {
/*     */         
/* 110 */         this.vars.put(var, Integer.valueOf(buffer.readInt()));
/*     */       }
/* 112 */       else if (type == 1) {
/*     */         
/* 114 */         int[] ints = new int[buffer.readInt()];
/* 115 */         for (int i = 0; i < ints.length; i++)
/*     */         {
/* 117 */           ints[i] = buffer.readInt();
/*     */         }
/*     */         
/* 120 */         this.vars.put(var, ints);
/*     */       }
/* 122 */       else if (type == 2) {
/*     */         
/* 124 */         NestedIntArray ints = new NestedIntArray(new TreeMap<>());
/* 125 */         ints.deserialize(ByteBufUtils.readUTF8String(buffer), -2147483648, 2147483647, -2147483648, 2147483647);
/*     */         
/* 127 */         this.vars.put(var, ints);
/*     */       }
/* 129 */       else if (type == 3) {
/*     */         
/* 131 */         Colour clr = new Colour(0);
/* 132 */         clr.deserialize(ByteBufUtils.readUTF8String(buffer));
/*     */         
/* 134 */         this.vars.put(var, clr);
/*     */       }
/* 136 */       else if (type == 4) {
/*     */         
/* 138 */         this.vars.put(var, ByteBufUtils.readUTF8String(buffer));
/*     */       }
/* 140 */       else if (type == 5) {
/*     */         
/* 142 */         String[] ints = new String[buffer.readInt()];
/* 143 */         for (int i = 0; i < ints.length; i++)
/*     */         {
/* 145 */           ints[i] = ByteBufUtils.readUTF8String(buffer);
/*     */         }
/*     */         
/* 148 */         this.vars.put(var, ints);
/*     */       } 
/*     */       
/* 151 */       var = ByteBufUtils.readUTF8String(buffer);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void execute(Side side, EntityPlayer player) {
/* 158 */     for (ConfigBase conf : ConfigHandler.configs) {
/*     */       
/* 160 */       if (conf.getModId().equals(this.modId)) {
/*     */         
/* 162 */         for (Field field : conf.sessionProp) {
/*     */ 
/*     */           
/*     */           try {
/* 166 */             field.setAccessible(true);
/* 167 */             if (this.vars.containsKey(field.getName()))
/*     */             {
/* 169 */               Object ori = field.get(conf);
/* 170 */               field.set(conf, this.vars.get(field.getName()));
/* 171 */               conf.onSessionChange(field, ori);
/*     */             }
/*     */           
/* 174 */           } catch (Exception exception) {}
/*     */         } 
/*     */ 
/*     */         
/* 178 */         conf.onReceiveSession();
/*     */         break;
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   public Side receivingSide() {
/* 185 */     return Side.CLIENT;
/*     */   }
/*     */   public boolean requiresMainThread() {
/* 188 */     return false;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/packet/mod/PacketSession.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */