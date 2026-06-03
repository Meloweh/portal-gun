/*     */ package me.ichun.mods.ichunutil.common.module.worldportals.common.packet;
/*     */ 
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.module.worldportals.common.WorldPortals;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.entity.player.EntityPlayerMP;
/*     */ import net.minecraft.entity.projectile.EntityArrow;
/*     */ import net.minecraftforge.fml.common.network.NetworkRegistry;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ 
/*     */ public class PacketEntityLocation
/*     */   extends AbstractPacket
/*     */ {
/*     */   public int id;
/*     */   public double lX;
/*     */   public double lY;
/*     */   public double lZ;
/*     */   public double x;
/*     */   public double y;
/*     */   public double z;
/*     */   public float prevYaw;
/*     */   public float prevPitch;
/*     */   public float yaw;
/*     */   public float pitch;
/*     */   public double mX;
/*     */   public double mY;
/*     */   public double mZ;
/*     */   
/*     */   public PacketEntityLocation() {}
/*     */   
/*     */   public PacketEntityLocation(Entity ent) {
/*  35 */     this.id = ent.func_145782_y();
/*  36 */     this.lX = ent.field_70142_S;
/*  37 */     this.lY = ent.field_70137_T;
/*  38 */     this.lZ = ent.field_70136_U;
/*  39 */     this.x = ent.field_70165_t;
/*  40 */     this.y = ent.field_70163_u;
/*  41 */     this.z = ent.field_70161_v;
/*  42 */     this.prevYaw = ent.field_70126_B;
/*  43 */     this.prevPitch = ent.field_70127_C;
/*  44 */     this.yaw = ent.field_70177_z;
/*  45 */     this.pitch = ent.field_70125_A;
/*  46 */     this.mX = ent.field_70159_w;
/*  47 */     this.mY = ent.field_70181_x;
/*  48 */     this.mZ = ent.field_70179_y;
/*     */   }
/*     */ 
/*     */   
/*     */   public PacketEntityLocation(int id, double lastX, double lastY, double lastZ, double x, double y, double z, float prevYaw, float prevPitch, float yaw, float pitch, double mX, double mY, double mZ) {
/*  53 */     this.id = id;
/*  54 */     this.lX = lastX;
/*  55 */     this.lY = lastY;
/*  56 */     this.lZ = lastZ;
/*  57 */     this.x = x;
/*  58 */     this.y = y;
/*  59 */     this.z = z;
/*  60 */     this.prevYaw = prevYaw;
/*  61 */     this.prevPitch = prevPitch;
/*  62 */     this.yaw = yaw;
/*  63 */     this.pitch = pitch;
/*  64 */     this.mX = mX;
/*  65 */     this.mY = mY;
/*  66 */     this.mZ = mZ;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void writeTo(ByteBuf buf) {
/*  72 */     buf.writeInt(this.id);
/*  73 */     buf.writeDouble(this.lX);
/*  74 */     buf.writeDouble(this.lY);
/*  75 */     buf.writeDouble(this.lZ);
/*  76 */     buf.writeDouble(this.x);
/*  77 */     buf.writeDouble(this.y);
/*  78 */     buf.writeDouble(this.z);
/*  79 */     buf.writeFloat(this.prevYaw);
/*  80 */     buf.writeFloat(this.prevPitch);
/*  81 */     buf.writeFloat(this.yaw);
/*  82 */     buf.writeFloat(this.pitch);
/*  83 */     buf.writeDouble(this.mX);
/*  84 */     buf.writeDouble(this.mY);
/*  85 */     buf.writeDouble(this.mZ);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void readFrom(ByteBuf buf) {
/*  91 */     this.id = buf.readInt();
/*  92 */     this.lX = buf.readDouble();
/*  93 */     this.lY = buf.readDouble();
/*  94 */     this.lZ = buf.readDouble();
/*  95 */     this.x = buf.readDouble();
/*  96 */     this.y = buf.readDouble();
/*  97 */     this.z = buf.readDouble();
/*  98 */     this.prevYaw = buf.readFloat();
/*  99 */     this.prevPitch = buf.readFloat();
/* 100 */     this.yaw = buf.readFloat();
/* 101 */     this.pitch = buf.readFloat();
/* 102 */     this.mX = buf.readDouble();
/* 103 */     this.mY = buf.readDouble();
/* 104 */     this.mZ = buf.readDouble();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void execute(Side side, EntityPlayer player) {
/* 110 */     Entity ent = player.func_130014_f_().func_73045_a(this.id);
/* 111 */     if (ent != null && (!(player.func_130014_f_()).field_72995_K || player != ent)) {
/*     */       
/* 113 */       ent.func_70012_b(this.x, this.y, this.z, this.yaw, this.pitch);
/* 114 */       ent.field_70159_w = this.mX;
/* 115 */       ent.field_70181_x = this.mY;
/* 116 */       ent.field_70179_y = this.mZ;
/* 117 */       if (!(player.func_130014_f_()).field_72995_K) {
/*     */         
/* 119 */         if (ent instanceof EntityPlayerMP && ent == player) {
/*     */           
/* 121 */           EntityPlayerMP ply = (EntityPlayerMP)ent;
/* 122 */           ply.field_71135_a.field_184343_A = ply.field_71135_a.field_147368_e;
/* 123 */           ply.func_70080_a(this.x, this.y, this.z, this.yaw, this.pitch);
/* 124 */           ply.field_70159_w = this.mX;
/* 125 */           ply.field_70181_x = this.mY;
/* 126 */           ply.field_70179_y = this.mZ;
/*     */         } 
/* 128 */         WorldPortals.channel.sendToAllAround(new PacketEntityLocation(ent), new NetworkRegistry.TargetPoint(ent.field_71093_bK, ent.field_70165_t, ent.field_70163_u, ent.field_70161_v, 256.0D));
/*     */       }
/*     */       else {
/*     */         
/* 132 */         float yawDifference = 0.0F;
/* 133 */         float prevYawDifference = 0.0F;
/* 134 */         EntityLivingBase living = null;
/* 135 */         float riderYaw = 0.0F;
/* 136 */         float prevRiderYaw = 0.0F;
/*     */         
/* 138 */         if (ent instanceof EntityLivingBase) {
/*     */           
/* 140 */           living = (EntityLivingBase)ent;
/* 141 */           yawDifference = living.field_70761_aq - ent.field_70177_z;
/* 142 */           prevYawDifference = living.field_70760_ar - ent.field_70177_z;
/*     */         } 
/*     */         
/* 145 */         for (Entity passenger : ent.func_184188_bt()) {
/*     */           
/* 147 */           riderYaw = passenger.field_70177_z - ent.field_70177_z;
/* 148 */           prevRiderYaw = passenger.field_70126_B - ent.field_70177_z;
/*     */         } 
/*     */         
/* 151 */         ent.field_70142_S = ent.field_70169_q = this.lX;
/* 152 */         ent.field_70137_T = ent.field_70167_r = this.lY;
/* 153 */         ent.field_70136_U = ent.field_70166_s = this.lZ;
/* 154 */         ent.field_70165_t = this.x;
/* 155 */         ent.field_70163_u = this.y;
/* 156 */         ent.field_70161_v = this.z;
/* 157 */         ent.field_70126_B = this.prevYaw;
/* 158 */         ent.field_70127_C = this.prevPitch;
/* 159 */         ent.field_70177_z = this.yaw;
/* 160 */         ent.field_70125_A = this.pitch;
/* 161 */         ent.func_70107_b(ent.field_70165_t, ent.field_70163_u, ent.field_70161_v);
/*     */         
/* 163 */         for (Entity passenger : ent.func_184188_bt()) {
/*     */           
/* 165 */           ent.func_184232_k(passenger);
/* 166 */           passenger.field_70177_z = passenger.field_70126_B = ent.field_70177_z;
/* 167 */           passenger.field_70177_z += riderYaw;
/* 168 */           passenger.field_70126_B += prevRiderYaw;
/*     */         } 
/*     */         
/* 171 */         if (ent instanceof EntityLivingBase) {
/*     */           
/* 173 */           living.field_70761_aq = living.field_70760_ar = ent.field_70177_z;
/* 174 */           living.field_70761_aq += yawDifference;
/* 175 */           living.field_70760_ar += prevYawDifference;
/*     */         }
/* 177 */         else if (ent instanceof EntityArrow) {
/*     */           
/* 179 */           ((EntityArrow)ent).field_70254_i = false;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public Side receivingSide() {
/* 188 */     return null;
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/worldportals/common/packet/PacketEntityLocation.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */