/*     */ package me.ichun.mods.portalgun.common.portal.info;
/*     */ 
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.Vec3i;
/*     */ import net.minecraft.world.World;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PortalInfo
/*     */ {
/*     */   public String uuid;
/*     */   public String channelName;
/*     */   public boolean isTypeA;
/*  23 */   public int colour = 16777215;
/*  24 */   private BlockPos pos = new BlockPos(-1, -1, -1);
/*     */   
/*     */   private PortalInfo pair;
/*     */   
/*     */   public PortalInfo setInfo(String uuid, String channelName, boolean isTypeA) {
/*  29 */     this.uuid = uuid;
/*  30 */     this.channelName = channelName;
/*  31 */     this.isTypeA = isTypeA;
/*  32 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo setColour(int i) {
/*  37 */     this.colour = i;
/*  38 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo setPos(int x, int y, int z) {
/*  43 */     this.pos = new BlockPos(x, y, z);
/*  44 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo setPos(BlockPos pos) {
/*  49 */     this.pos = new BlockPos((Vec3i)pos);
/*  50 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public BlockPos getPos() {
/*  55 */     return this.pos;
/*     */   }
/*     */ 
/*     */   
/*     */   public void setPair(PortalInfo pair) {
/*  60 */     this.pair = pair;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo getPair() {
/*  65 */     return this.pair;
/*     */   }
/*     */ 
/*     */   
/*     */   public TilePortalMaster getTileEntity(World world) {
/*  70 */     if (this.pos.func_177956_o() >= 0) {
/*     */       
/*  72 */       TileEntity te = world.func_175625_s(this.pos);
/*  73 */       if (te instanceof TilePortalMaster)
/*     */       {
/*  75 */         return (TilePortalMaster)te;
/*     */       }
/*     */     } 
/*  78 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalPlacement getPortalPlacement(World world) {
/*  83 */     if (this.pos.func_177956_o() >= 0) {
/*     */       
/*  85 */       TileEntity te = world.func_175625_s(this.pos);
/*  86 */       if (te instanceof TilePortalBase) {
/*     */         
/*  88 */         PortalPlacement pp = ((TilePortalBase)te).getPortalPlacementFromInfo(this);
/*  89 */         if (pp != null && pp.world == null)
/*     */         {
/*  91 */           pp.setWorld(world);
/*     */         }
/*  93 */         return pp;
/*     */       } 
/*     */     } 
/*  96 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public PortalInfo readFromNBT(NBTTagCompound tag) {
/* 101 */     this.uuid = tag.func_74779_i("uuid");
/* 102 */     this.channelName = tag.func_74779_i("channelName");
/* 103 */     this.isTypeA = tag.func_74767_n("isTypeA");
/* 104 */     this.colour = tag.func_74762_e("colour");
/* 105 */     setPos(tag.func_74762_e("x"), tag.func_74762_e("y"), tag.func_74762_e("z"));
/*     */     
/* 107 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound writeToNBT(NBTTagCompound tag) {
/* 112 */     tag.func_74778_a("uuid", this.uuid);
/* 113 */     tag.func_74778_a("channelName", this.channelName);
/* 114 */     tag.func_74757_a("isTypeA", this.isTypeA);
/* 115 */     tag.func_74768_a("colour", this.colour);
/*     */     
/* 117 */     tag.func_74768_a("x", this.pos.func_177958_n());
/* 118 */     tag.func_74768_a("y", this.pos.func_177956_o());
/* 119 */     tag.func_74768_a("z", this.pos.func_177952_p());
/*     */     
/* 121 */     return tag;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isPair(PortalInfo info) {
/* 126 */     return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA != this.isTypeA);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isSameType(PortalInfo info) {
/* 131 */     return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA == this.isTypeA);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean equals(Object o) {
/* 137 */     if (o instanceof PortalInfo) {
/*     */       
/* 139 */       PortalInfo info = (PortalInfo)o;
/* 140 */       return (info.uuid.equals(this.uuid) && info.channelName.equals(this.channelName) && info.isTypeA == this.isTypeA && info.pos.equals(this.pos));
/*     */     } 
/* 142 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int hashCode() {
/* 148 */     return (this.uuid + "_" + this.channelName + "_" + (this.isTypeA ? "A" : "B")).hashCode();
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/portal/info/PortalInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */