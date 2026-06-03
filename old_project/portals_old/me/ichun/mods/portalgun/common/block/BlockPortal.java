/*     */ package me.ichun.mods.portalgun.common.block;
/*     */ 
/*     */ import java.util.Collection;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.Random;
/*     */ import java.util.stream.Collectors;
/*     */ import javax.annotation.Nullable;
/*     */ import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
/*     */ import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.BlockContainer;
/*     */ import net.minecraft.block.material.Material;
/*     */ import net.minecraft.block.properties.IProperty;
/*     */ import net.minecraft.block.properties.PropertyBool;
/*     */ import net.minecraft.block.state.BlockStateContainer;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.creativetab.CreativeTabs;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.tileentity.TileEntity;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.RayTraceResult;
/*     */ import net.minecraft.world.Explosion;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ public class BlockPortal extends BlockContainer {
/*  37 */   public static final PropertyBool MASTER = PropertyBool.func_177716_a("master");
/*  38 */   public static final AxisAlignedBB AABB = new AxisAlignedBB(0.5D, 0.5D, 0.5D, 0.5D, 0.5D, 0.5D);
/*     */ 
/*     */   
/*     */   public BlockPortal() {
/*  42 */     super(Material.field_151594_q);
/*  43 */     func_180632_j(this.field_176227_L.func_177621_b().func_177226_a((IProperty)MASTER, Boolean.valueOf(false)));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public TileEntity func_149915_a(World world, int meta) {
/*  49 */     if (meta == 1)
/*     */     {
/*  51 */       return (TileEntity)new TilePortalMaster();
/*     */     }
/*  53 */     return (TileEntity)new TilePortalBase();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public BlockStateContainer func_180661_e() {
/*  59 */     return new BlockStateContainer((Block)this, new IProperty[] { (IProperty)MASTER });
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public IBlockState func_176203_a(int meta) {
/*  65 */     return func_176223_P().func_177226_a((IProperty)MASTER, Boolean.valueOf((meta == 1)));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int func_176201_c(IBlockState state) {
/*  71 */     return ((Boolean)state.func_177229_b((IProperty)MASTER)).booleanValue() ? 1 : 0;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_149686_d(IBlockState state) {
/*  77 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean isNormalCube(IBlockState state, IBlockAccess world, BlockPos pos) {
/*  83 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_149662_c(IBlockState state) {
/*  89 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_149703_v() {
/*  95 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public AxisAlignedBB func_180640_a(IBlockState state, World world, BlockPos pos) {
/* 103 */     return AABB.func_186670_a(pos);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_185477_a(IBlockState state, World world, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> list, @Nullable Entity collidingEntity, boolean isActualState) {
/* 111 */     if (collidingEntity == null) {
/*     */       return;
/*     */     }
/*     */     
/* 115 */     TileEntity te = world.func_175625_s(pos);
/* 116 */     if (te instanceof TilePortalBase) {
/*     */       
/* 118 */       TilePortalBase portalBase = (TilePortalBase)te;
/*     */       
/* 120 */       for (Map.Entry<EnumFacing, PortalPlacement> e : (Iterable<Map.Entry<EnumFacing, PortalPlacement>>)portalBase.portals.entrySet()) {
/*     */         
/* 122 */         PortalPlacement placement = e.getValue();
/* 123 */         if (!placement.hasPair() || !placement.setup || placement.destroyed) {
/*     */           continue;
/*     */         }
/*     */ 
/*     */         
/* 128 */         AxisAlignedBB plane = placement.scanRange;
/* 129 */         if (!plane.func_72326_a(mask)) {
/*     */           continue;
/*     */         }
/*     */ 
/*     */         
/* 134 */         list.addAll((Collection<? extends AxisAlignedBB>)placement.getCollisionBoundaries().stream().filter(mask::func_72326_a).collect(Collectors.toList()));
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_180663_b(World world, BlockPos pos, IBlockState state) {
/* 142 */     if (!world.field_72995_K) {
/*     */       
/* 144 */       TileEntity te = world.func_175625_s(pos);
/* 145 */       if (te instanceof TilePortalBase)
/*     */       {
/* 147 */         ((TilePortalBase)te).onBlockRemoval();
/*     */       }
/*     */     } 
/* 150 */     super.func_180663_b(world, pos, state);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void func_189540_a(IBlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos fromPos) {
/* 156 */     if (!world.field_72995_K) {
/*     */       
/* 158 */       TileEntity te = world.func_175625_s(pos);
/* 159 */       if (te instanceof TilePortalBase)
/*     */       {
/* 161 */         ((TilePortalBase)te).checkValidity();
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int func_149745_a(Random random) {
/* 169 */     return 0;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void func_149666_a(CreativeTabs tab, NonNullList<ItemStack> list) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean func_149659_a(Explosion explosionIn) {
/* 181 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
/* 188 */     return super.getLightValue(state, world, pos);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
/* 195 */     return new ItemStack(Items.field_151147_al);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/block/BlockPortal.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */