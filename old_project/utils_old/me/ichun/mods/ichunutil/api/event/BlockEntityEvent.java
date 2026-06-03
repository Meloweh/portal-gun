/*     */ package me.ichun.mods.ichunutil.api.event;
/*     */ 
/*     */ import java.util.Collection;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.event.world.WorldEvent;
/*     */ import net.minecraftforge.fml.common.eventhandler.Cancelable;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class BlockEntityEvent
/*     */   extends WorldEvent
/*     */ {
/*     */   public BlockEntityEvent(World world) {
/*  24 */     super(world);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @Cancelable
/*     */   public static class Pickup
/*     */     extends BlockEntityEvent
/*     */   {
/*     */     private final EntityLivingBase living;
/*     */ 
/*     */ 
/*     */     
/*     */     private final Collection<BlockPos> poses;
/*     */ 
/*     */ 
/*     */     
/*     */     public Pickup(World world, EntityLivingBase living, Collection<BlockPos> poses) {
/*  43 */       super(world);
/*  44 */       this.living = living;
/*  45 */       this.poses = poses;
/*     */     }
/*     */ 
/*     */     
/*     */     public EntityLivingBase getEntityLiving() {
/*  50 */       return this.living;
/*     */     }
/*     */ 
/*     */     
/*     */     public Collection<BlockPos> getPoses() {
/*  55 */       return this.poses;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @Cancelable
/*     */   public static class Place
/*     */     extends BlockEntityEvent
/*     */   {
/*     */     private final Entity blockEntity;
/*     */ 
/*     */     
/*     */     private final EntityLivingBase living;
/*     */ 
/*     */     
/*     */     private final IBlockState blockState;
/*     */ 
/*     */     
/*     */     private final BlockPos pos;
/*     */ 
/*     */ 
/*     */     
/*     */     public Place(World world, Entity blockEntity, EntityLivingBase living, IBlockState blockState, BlockPos blockPos) {
/*  79 */       super(world);
/*  80 */       this.blockEntity = blockEntity;
/*  81 */       this.living = living;
/*  82 */       this.blockState = blockState;
/*  83 */       this.pos = blockPos;
/*     */     }
/*     */ 
/*     */     
/*     */     public Entity getBlockEntity() {
/*  88 */       return this.blockEntity;
/*     */     }
/*     */ 
/*     */     
/*     */     public EntityLivingBase getEntityLiving() {
/*  93 */       return this.living;
/*     */     }
/*     */ 
/*     */     
/*     */     public IBlockState getBlockState() {
/*  98 */       return this.blockState;
/*     */     }
/*     */ 
/*     */     
/*     */     public BlockPos getPos() {
/* 103 */       return this.pos;
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/api/event/BlockEntityEvent.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */