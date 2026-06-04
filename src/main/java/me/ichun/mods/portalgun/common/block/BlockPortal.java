package me.ichun.mods.portalgun.common.block;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import me.ichun.mods.portalgun.common.portal.world.PortalPlacement;
import me.ichun.mods.portalgun.common.tileentity.TilePortalBase;
import me.ichun.mods.portalgun.common.tileentity.TilePortalMaster;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockPortal extends BlockContainer {
  public static final BooleanProperty MASTER = BooleanProperty.create("master");
  public static final AxisAlignedBB AABB = new AxisAlignedBB(0.5D, 0.5D, 0.5D, 0.5D, 0.5D, 0.5D);


  public BlockPortal() {
    super(Block.Properties.create(Material.CIRCUITS).doesNotBlockMovement().hardnessAndResistance(0.0F, 10000.0F).lightValue(11));
    setDefaultState(this.stateContainer.getBaseState().with(MASTER, Boolean.valueOf(false)));
  }


  public TileEntity createNewTileEntity(IBlockReader world) {
    return (TileEntity)new TilePortalBase();
  }


  public boolean hasTileEntity(IBlockState state) {
    return true;
  }


  public TileEntity createTileEntity(IBlockState state, IBlockReader world) {
    if (((Boolean)state.get(MASTER)).booleanValue())
    {
      return (TileEntity)new TilePortalMaster();
    }
    return (TileEntity)new TilePortalBase();
  }


  protected void fillStateContainer(StateContainer.Builder<Block, IBlockState> builder) {
    builder.add(MASTER);
  }


  public IBlockState getStateFromMeta(int meta) {
    return getDefaultState().with(MASTER, Boolean.valueOf((meta == 1)));
  }


  public int getMetaFromState(IBlockState state) {
    return ((Boolean)state.get(MASTER)).booleanValue() ? 1 : 0;
  }


  public boolean isFullCube(IBlockState state) {
    return false;
  }


  public boolean isNormalCube(IBlockState state, IBlockReader world, BlockPos pos) {
    return false;
  }


  public boolean isOpaqueCube(IBlockState state) {
    return false;
  }


  public boolean isCollidable() {
    return false;
  }


  @SideOnly(Side.CLIENT)
  public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
    return AABB.offset(pos);
  }


  public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> list, @Nullable Entity collidingEntity, boolean isActualState) {
    if (collidingEntity == null) {
      return;
    }

    TileEntity te = world.getTileEntity(pos);
    if (te instanceof TilePortalBase) {

      TilePortalBase portalBase = (TilePortalBase)te;

      for (Map.Entry<EnumFacing, PortalPlacement> e : (Iterable<Map.Entry<EnumFacing, PortalPlacement>>)portalBase.portals.entrySet()) {

        PortalPlacement placement = e.getValue();
        if (!placement.hasPair() || !placement.setup || placement.destroyed) {
          continue;
        }


        AxisAlignedBB plane = placement.scanRange;
        if (!plane.intersects(mask)) {
          continue;
        }


        list.addAll((Collection<? extends AxisAlignedBB>)placement.getCollisionBoundaries().stream().filter(mask::intersects).collect(Collectors.toList()));
      } 
    } 
  }


  public void onReplaced(IBlockState state, World world, BlockPos pos, IBlockState newState, boolean isMoving) {
    if (state.getBlock() != newState.getBlock() && !world.isRemote) {

      TileEntity te = world.getTileEntity(pos);
      if (te instanceof TilePortalBase)
      {
        ((TilePortalBase)te).onBlockRemoval();
      }
    } 
    super.onReplaced(state, world, pos, newState, isMoving);
  }


  public void neighborChanged(IBlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos fromPos) {
    if (!world.isRemote) {

      TileEntity te = world.getTileEntity(pos);
      if (te instanceof TilePortalBase)
      {
        ((TilePortalBase)te).checkValidity();
      }
    } 
  }


  public int quantityDropped(Random random) {
    return 0;
  }


  @SideOnly(Side.CLIENT)
  public void getSubBlocks(ItemGroup tab, NonNullList<ItemStack> list) {}


  public boolean canDropFromExplosion(Explosion explosionIn) {
    return false;
  }


  public int getLightValue(IBlockState state, IWorldReader world, BlockPos pos) {
    return super.getLightValue(state, world, pos);
  }


  public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
    return new ItemStack(Items.PORKCHOP);
  }
}
