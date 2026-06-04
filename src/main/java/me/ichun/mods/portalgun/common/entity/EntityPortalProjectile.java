package me.ichun.mods.portalgun.common.entity;

import me.ichun.mods.ichunutil.common.core.util.EntityHelper;
import me.ichun.mods.ichunutil.common.item.ItemHandler;
import me.ichun.mods.portalgun.common.PortalGun;
import me.ichun.mods.portalgun.common.core.ChunkLoadHandler;
import me.ichun.mods.portalgun.common.core.SoundIndex;
import me.ichun.mods.portalgun.common.portal.PortalGunHelper;
import me.ichun.mods.portalgun.common.portal.info.PortalInfo;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Rotations;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityPortalProjectile extends Entity {
  private static final DataParameter<Integer> COLOUR = EntityDataManager.createKey(EntityPortalProjectile.class, DataSerializers.VARINT);
  private static final DataParameter<Integer> SHOOTER = EntityDataManager.createKey(EntityPortalProjectile.class, DataSerializers.VARINT);
  private static final DataParameter<Integer> DISTANCE = EntityDataManager.createKey(EntityPortalProjectile.class, DataSerializers.VARINT);
  private static final DataParameter<BlockPos> SPAWN_POS = EntityDataManager.createKey(EntityPortalProjectile.class, DataSerializers.BLOCK_POS);
  private static final DataParameter<Rotations> VELOCITY = EntityDataManager.createKey(EntityPortalProjectile.class, DataSerializers.ROTATIONS);

  public int age;

  public int portalWidth;

  public int portalHeight;

  public PortalInfo portalInfo;

  public EntityLivingBase shooter;


  public EntityPortalProjectile(World worldIn) {
    super(worldIn);

    setSize(0.3F, 0.3F);

    this.portalWidth = 1;
    this.portalHeight = 2;
    this.portalInfo = null;
  }


  public EntityPortalProjectile(World worldIn, Entity shooter, int width, int height, PortalInfo info, int distance) {
    this(worldIn);

    if (shooter instanceof EntityLivingBase) {

      getDataManager().set(SHOOTER, Integer.valueOf(shooter.getEntityId()));
      this.shooter = (EntityLivingBase)shooter;
    } 

    this.portalWidth = width;
    this.portalHeight = height;
    this.portalInfo = info;

    getDataManager().set(COLOUR, Integer.valueOf(this.portalInfo.colour));
    getDataManager().set(DISTANCE, Integer.valueOf(distance));

    Vec3d location = EntityHelper.getEntityPositionEyes(shooter, 1.0F);
    Vec3d look = shooter.getLook(1.0F).normalize();
    setLocationAndAngles(location.x, location.y, location.z, shooter.rotationYaw, 0.0F);
    double velo = 4.98D + Math.random() * 0.02D;
    EntityHelper.setVelocity(this, look.x * velo, look.y * velo, look.z * velo);
    getDataManager().set(SPAWN_POS, new BlockPos((float)this.posX, (float)this.posY, (float)this.posZ));
    getDataManager().set(VELOCITY, new Rotations((float)this.motionX, (float)this.motionY, (float)this.motionZ));
  }


  public void entityInit() {
    getDataManager().register(COLOUR, Integer.valueOf(16777215));
    getDataManager().register(SHOOTER, Integer.valueOf(-1));
    getDataManager().register(DISTANCE, Integer.valueOf(10000));
    getDataManager().register(SPAWN_POS, BlockPos.ORIGIN);
    getDataManager().register(VELOCITY, new Rotations(0.0F, 0.0F, 0.0F));
  }


  public void setColour(int i) {
    getDataManager().set(COLOUR, Integer.valueOf(i));
  }


  public int getColour() {
    return ((Integer)getDataManager().get(COLOUR)).intValue();
  }


  @SideOnly(Side.CLIENT)
  public boolean isInRangeToRenderDist(double distance) {
    double d0 = getEntityBoundingBox().getAverageEdgeLength() * 20.0D;

    if (Double.isNaN(d0))
    {
      d0 = 1.0D;
    }

    d0 = d0 * 64.0D * getRenderDistanceWeight();
    return (distance < d0 * d0);
  }


  public void onUpdate() {
    super.onUpdate();
    if (this.age > PortalGun.config.maxShootDistance / 5.0D + 10.0D || getDistance(((BlockPos)getDataManager().get(SPAWN_POS)).getX(), ((BlockPos)getDataManager().get(SPAWN_POS)).getY(), ((BlockPos)getDataManager().get(SPAWN_POS)).getZ()) > (PortalGun.config.maxShootDistance + 5)) {

      setDead();
      return;
    } 
    if (this.world.isRemote) {

      if (this.age == 0) {

        setLocationAndAngles(((BlockPos)getDataManager().get(SPAWN_POS)).getX(), ((BlockPos)getDataManager().get(SPAWN_POS)).getY(), ((BlockPos)getDataManager().get(SPAWN_POS)).getZ(), this.rotationYaw, this.rotationPitch);
        this.motionX = ((Rotations)getDataManager().get(VELOCITY)).getX();
        this.motionY = ((Rotations)getDataManager().get(VELOCITY)).getY();
        this.motionZ = ((Rotations)getDataManager().get(VELOCITY)).getZ();
      } 
      if (this.shooter == null && ((Integer)getDataManager().get(SHOOTER)).intValue() >= 0) {

        Entity ent = this.world.getEntityByID(((Integer)getDataManager().get(SHOOTER)).intValue());
        if (ent instanceof EntityLivingBase) {

          this.shooter = (EntityLivingBase)ent;
        }
        else {

          getDataManager().set(SHOOTER, Integer.valueOf(-1));
        } 
      } 
    } 

    Vec3d vec31 = new Vec3d(this.posX, this.posY, this.posZ);
    Vec3d vec3 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
    RayTraceResult mop = EntityHelper.rayTraceBlocks(this.world, 5.0D, vec31, vec3, (PortalGun.config.canFireThroughLiquid == 0), false, true, false);

    if (mop != null && mop.typeOfHit == RayTraceResult.Type.BLOCK) {

      BlockPos pos = mop.getBlockPos();
      IBlockState iblockstate1 = this.world.getBlockState(pos);
      Block block = iblockstate1.getBlock();

      if (iblockstate1.getMaterial() != Material.AIR)
      {
        block.onEntityCollidedWithBlock(this.world, pos, iblockstate1, this);
      }
      if (iblockstate1.getMaterial() == Material.GLASS && PortalGun.config.canFireThroughGlass == 1) {

        setPosition(mop.hitVec.x - this.motionX * 0.9800000190734863D, mop.hitVec.y - this.motionY * 0.9800000190734863D, mop.hitVec.z - this.motionZ * 0.9800000190734863D);

      }
      else {

        Vec3d lookDir = new Vec3d(EnumFacing.fromAngle(this.rotationYaw).getDirectionVec());
        EnumFacing lookEF = EnumFacing.getFacingFromVector((float)lookDir.x, 0.0F, (float)lookDir.z);
        if (!this.world.isRemote)
        {
          if (PortalGunHelper.spawnPortal(this.world, pos, mop.sideHit, lookEF, this.portalInfo, this.portalWidth, this.portalHeight, (PortalGun.config.canPortalsResizeWhenCreated == 1))) {

            if (this.shooter != null)
            {
              ItemStack is = ItemHandler.getUsableDualHandedItem(this.shooter);
              if (is.getTagCompound() != null) {

                NBTTagCompound tag = is.getTagCompound();
                tag.setBoolean("lastFired", this.portalInfo.isTypeA);
                if (this.shooter instanceof EntityPlayer) {

                  ((EntityPlayer)this.shooter).inventory.markDirty();
                }
                else {

                  this.shooter.setItemStackToSlot((this.shooter.getHeldItem(EnumHand.MAIN_HAND) == is) ? EntityEquipmentSlot.MAINHAND : EntityEquipmentSlot.OFFHAND, is);
                } 
              } 
              EntityHelper.playSoundAtEntity((Entity)this.shooter, this.portalInfo.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, this.shooter.getSoundCategory(), 0.2F, 1.0F + (this.shooter.getRNG().nextFloat() - this.shooter.getRNG().nextFloat()) * 0.1F);
            }

          } else {

            if (this.shooter != null)
            {
              EntityHelper.playSoundAtEntity((Entity)this.shooter, SoundIndex.pg_portal_invalid_surface_swt, this.shooter.getSoundCategory(), 0.2F, 1.0F + (this.shooter.getRNG().nextFloat() - this.shooter.getRNG().nextFloat()) * 0.1F);
            }
            EntityHelper.playSoundAtEntity(this, SoundIndex.p_portal_invalid_surface, SoundCategory.BLOCKS, 0.4F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F);
          } 
        }

        setDead();

        return;
      } 
    } 
    if (tryCreateMoonPortal(vec3)) {
      return;
    }
    this.posX += this.motionX;
    this.posY += this.motionY;
    this.posZ += this.motionZ;

    if (isInWater())
    {
      for (int i1 = 0; i1 < 4; i1++) {

        float f8 = 0.25F;
        this.world.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * f8, this.posY - this.motionY * f8, this.posZ - this.motionZ * f8, this.motionX, this.motionY, this.motionZ, new int[0]);
      } 
    }

    setPosition(this.posX, this.posY, this.posZ);
    doBlockCollisions();

    this.age++;
  }


  public void setDead() {
    super.setDead();
    if (!this.world.isRemote)
    {
      ChunkLoadHandler.removeTicket(this);
    }
  }


  private boolean tryCreateMoonPortal(Vec3d nextPos) {
    if (this.world.isRemote || PortalGun.config.moonPortals != 1 || this.portalInfo == null || this.shooter == null)
    {
      return false;
    }
    if (this.motionY <= 0.0D || !this.world.provider.isSurfaceWorld() || this.world.isDaytime())
    {
      return false;
    }

    int worldHeight = this.world.getActualHeight();
    if (nextPos.y < worldHeight)
    {
      return false;
    }

    BlockPos skyPos = new BlockPos(this.posX, Math.min(worldHeight - 1, Math.max(1, this.posY)), this.posZ);
    if (!this.world.canBlockSeeSky(skyPos))
    {
      return false;
    }

    this.portalInfo.setMoonPortal();
    PortalGun.eventHandlerServer.updatePortalInfo(this.world, this.portalInfo, false);
    ItemStack is = ItemHandler.getUsableDualHandedItem(this.shooter);
    if (is.getTagCompound() != null) {

      NBTTagCompound tag = is.getTagCompound();
      tag.setBoolean("lastFired", this.portalInfo.isTypeA);
      if (this.shooter instanceof EntityPlayer) {

        ((EntityPlayer)this.shooter).inventory.markDirty();
      }
      else {

        this.shooter.setItemStackToSlot((this.shooter.getHeldItem(EnumHand.MAIN_HAND) == is) ? EntityEquipmentSlot.MAINHAND : EntityEquipmentSlot.OFFHAND, is);
      }
    }
    EntityHelper.playSoundAtEntity((Entity)this.shooter, this.portalInfo.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, this.shooter.getSoundCategory(), 0.2F, 1.0F + (this.shooter.getRNG().nextFloat() - this.shooter.getRNG().nextFloat()) * 0.1F);
    setDead();
    return true;
  }


  public void readEntityFromNBT(NBTTagCompound tag) {
    setColour(tag.getInteger("colour"));

    this.portalWidth = tag.getInteger("portalWidth");
    this.portalHeight = tag.getInteger("portalHeight");
    this.portalInfo = (new PortalInfo()).readFromNBT(tag.getCompoundTag("portalInfo"));
  }


  public void writeEntityToNBT(NBTTagCompound tag) {
    tag.setInteger("colour", getColour());

    tag.setInteger("portalWidth", this.portalWidth);
    tag.setInteger("portalHeight", this.portalHeight);
    tag.setTag("portalInfo", (NBTBase)this.portalInfo.writeToNBT(new NBTTagCompound()));
  }


  @SideOnly(Side.CLIENT)
  public boolean canRenderOnFire() {
    return false;
  }
}
