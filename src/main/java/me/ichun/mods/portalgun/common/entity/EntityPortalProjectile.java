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
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.INBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.init.Particles;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Rotations;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityPortalProjectile extends Entity implements IEntityAdditionalSpawnData {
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
    super(PortalGun.entityPortalProjectileType != null ? PortalGun.entityPortalProjectileType : EntityType.SNOWBALL, worldIn);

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


  protected void registerData() {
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
    double d0 = getBoundingBox().getAverageEdgeLength() * 20.0D;

    if (Double.isNaN(d0))
    {
      d0 = 1.0D;
    }

    d0 = d0 * 64.0D * getRenderDistanceWeight();
    return (distance < d0 * d0);
  }


  public void tick() {
    super.tick();
    if (this.age > PortalGun.config.maxShootDistance / 5.0D + 10.0D || getDistance(((BlockPos)getDataManager().get(SPAWN_POS)).getX(), ((BlockPos)getDataManager().get(SPAWN_POS)).getY(), ((BlockPos)getDataManager().get(SPAWN_POS)).getZ()) > (PortalGun.config.maxShootDistance + 5)) {

      remove();
      return;
    } 
    if (this.world.isRemote) {

      if (this.age == 0) {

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

    if (mop != null && mop.type == RayTraceResult.Type.BLOCK) {

      BlockPos pos = mop.getBlockPos();
      IBlockState iblockstate1 = this.world.getBlockState(pos);
      Block block = iblockstate1.getBlock();

      if (iblockstate1.getMaterial() != Material.AIR)
      {
        iblockstate1.onEntityCollision(this.world, pos, this);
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
              if (is.getTag() != null) {

                NBTTagCompound tag = is.getTag();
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

        remove();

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
        this.world.spawnParticle(Particles.BUBBLE, this.posX - this.motionX * f8, this.posY - this.motionY * f8, this.posZ - this.motionZ * f8, this.motionX, this.motionY, this.motionZ);
      } 
    }

    setPosition(this.posX, this.posY, this.posZ);
    doBlockCollisions();

    this.age++;
  }


  public void remove() {
    super.remove();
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
    if (this.motionY <= 0.0D || !this.world.dimension.isSurfaceWorld() || this.world.isDaytime())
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
    if (is.getTag() != null) {

      NBTTagCompound tag = is.getTag();
      tag.setBoolean("lastFired", this.portalInfo.isTypeA);
      if (this.shooter instanceof EntityPlayer) {

        ((EntityPlayer)this.shooter).inventory.markDirty();
      }
      else {

        this.shooter.setItemStackToSlot((this.shooter.getHeldItem(EnumHand.MAIN_HAND) == is) ? EntityEquipmentSlot.MAINHAND : EntityEquipmentSlot.OFFHAND, is);
      }
    }
    EntityHelper.playSoundAtEntity((Entity)this.shooter, this.portalInfo.isTypeA ? SoundIndex.p_portal_open_blue : SoundIndex.p_portal_open_red, this.shooter.getSoundCategory(), 0.2F, 1.0F + (this.shooter.getRNG().nextFloat() - this.shooter.getRNG().nextFloat()) * 0.1F);
    remove();
    return true;
  }


  protected void readAdditional(NBTTagCompound tag) {
    setColour(tag.getInt("colour"));

    this.portalWidth = tag.getInt("portalWidth");
    this.portalHeight = tag.getInt("portalHeight");
    this.portalInfo = (new PortalInfo()).readFromNBT(tag.getCompound("portalInfo"));
  }


  protected void writeAdditional(NBTTagCompound tag) {
    tag.setInt("colour", getColour());

    tag.setInt("portalWidth", this.portalWidth);
    tag.setInt("portalHeight", this.portalHeight);
    tag.setTag("portalInfo", (INBTBase)this.portalInfo.writeToNBT(new NBTTagCompound()));
  }


  public void writeSpawnData(PacketBuffer buffer) {
    buffer.writeInt(getColour());
    buffer.writeInt(((Integer)getDataManager().get(SHOOTER)).intValue());
    buffer.writeInt(((Integer)getDataManager().get(DISTANCE)).intValue());
    buffer.writeBlockPos((BlockPos)getDataManager().get(SPAWN_POS));
    Rotations velocity = (Rotations)getDataManager().get(VELOCITY);
    buffer.writeFloat(velocity.getX());
    buffer.writeFloat(velocity.getY());
    buffer.writeFloat(velocity.getZ());
    buffer.writeInt(this.portalWidth);
    buffer.writeInt(this.portalHeight);
  }


  public void readSpawnData(PacketBuffer buffer) {
    getDataManager().set(COLOUR, Integer.valueOf(buffer.readInt()));
    getDataManager().set(SHOOTER, Integer.valueOf(buffer.readInt()));
    getDataManager().set(DISTANCE, Integer.valueOf(buffer.readInt()));
    getDataManager().set(SPAWN_POS, buffer.readBlockPos());
    Rotations velocity = new Rotations(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    getDataManager().set(VELOCITY, velocity);
    this.motionX = velocity.getX();
    this.motionY = velocity.getY();
    this.motionZ = velocity.getZ();
    this.portalWidth = buffer.readInt();
    this.portalHeight = buffer.readInt();
  }


  @SideOnly(Side.CLIENT)
  public boolean canRenderOnFire() {
    return false;
  }
}
