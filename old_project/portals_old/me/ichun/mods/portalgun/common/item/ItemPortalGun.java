/*     */ package me.ichun.mods.portalgun.common.item;
/*     */ 
/*     */ import com.mojang.util.UUIDTypeAdapter;
/*     */ import java.util.List;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.util.ITooltipFlag;
/*     */ import net.minecraft.creativetab.CreativeTabs;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.item.EnumAction;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.EnumActionResult;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ public class ItemPortalGun
/*     */   extends Item
/*     */ {
/*     */   public ItemPortalGun() {
/*  30 */     this.field_77777_bU = 1;
/*  31 */     func_77656_e(0);
/*  32 */     func_77627_a(true);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, EntityPlayer player) {
/*  38 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
/*  44 */     return true;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
/*  50 */     return EnumActionResult.SUCCESS;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void func_150895_a(CreativeTabs tab, NonNullList<ItemStack> subItems) {
/*  57 */     if (func_194125_a(tab)) {
/*     */       
/*  59 */       ItemStack stack = new ItemStack(this, 1, 0);
/*  60 */       NBTTagCompound stackTag = new NBTTagCompound();
/*  61 */       stackTag.func_74778_a("uuid", "Global");
/*  62 */       stackTag.func_74778_a("username", "Global");
/*  63 */       stackTag.func_74778_a("channelName", "Chell");
/*  64 */       stackTag.func_74768_a("width", 1);
/*  65 */       stackTag.func_74768_a("height", 2);
/*  66 */       stackTag.func_74768_a("grabStrength", 4);
/*  67 */       stackTag.func_74757_a("lastFired", true);
/*  68 */       stack.func_77982_d(stackTag);
/*  69 */       subItems.add(stack);
/*     */       
/*  71 */       ItemStack stack1 = new ItemStack(this, 1, 0);
/*  72 */       NBTTagCompound stackTag1 = new NBTTagCompound();
/*  73 */       stackTag1.func_74778_a("uuid", "Global");
/*  74 */       stackTag1.func_74778_a("username", "Global");
/*  75 */       stackTag1.func_74778_a("channelName", "Atlas");
/*  76 */       stackTag1.func_74768_a("width", 1);
/*  77 */       stackTag1.func_74768_a("height", 2);
/*  78 */       stackTag1.func_74768_a("grabStrength", 4);
/*  79 */       stackTag1.func_74757_a("lastFired", true);
/*  80 */       stack1.func_77982_d(stackTag1);
/*  81 */       subItems.add(stack1);
/*     */       
/*  83 */       ItemStack stack2 = new ItemStack(this, 1, 0);
/*  84 */       NBTTagCompound stackTag2 = new NBTTagCompound();
/*  85 */       stackTag2.func_74778_a("uuid", "Global");
/*  86 */       stackTag2.func_74778_a("username", "Global");
/*  87 */       stackTag2.func_74778_a("channelName", "P-body");
/*  88 */       stackTag2.func_74768_a("width", 1);
/*  89 */       stackTag2.func_74768_a("height", 2);
/*  90 */       stackTag2.func_74768_a("grabStrength", 4);
/*  91 */       stackTag2.func_74757_a("lastFired", true);
/*  92 */       stack2.func_77982_d(stackTag2);
/*  93 */       subItems.add(stack2);
/*     */ 
/*     */       
/*  96 */       ItemStack is = new ItemStack(this, 1, 0);
/*  97 */       NBTTagCompound tag = new NBTTagCompound();
/*  98 */       tag.func_74778_a("uuid", Minecraft.func_71410_x().func_110432_I().func_148255_b());
/*  99 */       tag.func_74778_a("username", Minecraft.func_71410_x().func_110432_I().func_111285_a());
/* 100 */       tag.func_74778_a("channelName", "Creative Inventory");
/* 101 */       tag.func_74768_a("width", 1);
/* 102 */       tag.func_74768_a("height", 2);
/* 103 */       tag.func_74768_a("grabStrength", 4);
/* 104 */       tag.func_74757_a("lastFired", true);
/* 105 */       is.func_77982_d(tag);
/* 106 */       subItems.add(is);
/*     */       
/* 108 */       ItemStack is1 = new ItemStack(this, 1, 0);
/* 109 */       NBTTagCompound tag1 = new NBTTagCompound();
/* 110 */       tag1.func_74778_a("uuid", Minecraft.func_71410_x().func_110432_I().func_148255_b());
/* 111 */       tag1.func_74778_a("username", Minecraft.func_71410_x().func_110432_I().func_111285_a());
/* 112 */       tag1.func_74778_a("channelName", "Creative Inventory Type #2");
/* 113 */       tag1.func_74768_a("width", 1);
/* 114 */       tag1.func_74768_a("height", 2);
/* 115 */       tag1.func_74768_a("grabStrength", 4);
/* 116 */       tag1.func_74757_a("lastFired", true);
/* 117 */       is1.func_77982_d(tag1);
/* 118 */       subItems.add(is1);
/*     */       
/* 120 */       ItemStack is2 = new ItemStack(this, 1, 0);
/* 121 */       NBTTagCompound tag2 = new NBTTagCompound();
/* 122 */       tag2.func_74778_a("uuid", Minecraft.func_71410_x().func_110432_I().func_148255_b());
/* 123 */       tag2.func_74778_a("username", Minecraft.func_71410_x().func_110432_I().func_111285_a());
/* 124 */       tag2.func_74778_a("channelName", "Creative Inventory Type #3");
/* 125 */       tag2.func_74768_a("width", 1);
/* 126 */       tag2.func_74768_a("height", 2);
/* 127 */       tag2.func_74768_a("grabStrength", 4);
/* 128 */       tag2.func_74757_a("lastFired", true);
/* 129 */       is2.func_77982_d(tag2);
/* 130 */       subItems.add(is2);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void func_77624_a(ItemStack is, @Nullable World world, List<String> list, ITooltipFlag flag) {
/* 138 */     NBTTagCompound tag = is.func_77978_p();
/* 139 */     if (tag != null) {
/*     */       
/* 141 */       String name = tag.func_74779_i("username");
/* 142 */       String channel = tag.func_74779_i("channelName");
/* 143 */       if (name.equals("Global")) {
/*     */         
/* 145 */         list.add(I18n.func_74838_a("portalgun.info.global"));
/*     */       }
/* 147 */       else if (!name.isEmpty()) {
/*     */         
/* 149 */         list.add(I18n.func_74837_a("portalgun.info.owner", new Object[] { name }));
/*     */       } 
/* 151 */       list.add(I18n.func_74837_a("portalgun.info.channel", new Object[] { channel }));
/* 152 */       list.add(I18n.func_74837_a("portalgun.info.size", new Object[] { Integer.valueOf(tag.func_74762_e("width")), Integer.valueOf(tag.func_74762_e("height")) }));
/* 153 */       list.add(I18n.func_74838_a("portalgun.info.grabStrength" + tag.func_74762_e("grabStrength")));
/*     */     }
/*     */     else {
/*     */       
/* 157 */       list.add(I18n.func_74838_a("portalgun.info.newPortalGun"));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
/* 164 */     return (slotChanged || !oldStack.func_77969_a(newStack) || oldStack.func_77978_p() == null || newStack.func_77978_p() == null || !oldStack.func_77978_p().func_74779_i("uuid").equals(newStack.func_77978_p().func_74779_i("uuid")) || !oldStack.func_77978_p().func_74779_i("channelName").equals(newStack.func_77978_p().func_74779_i("channelName")) || oldStack.func_77978_p().func_74767_n("lastFired") != newStack.func_77978_p().func_74767_n("lastFired"));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public EnumAction func_77661_b(ItemStack par1ItemStack) {
/* 170 */     return EnumAction.BOW;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public int func_77626_a(ItemStack stack) {
/* 176 */     return Integer.MAX_VALUE;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void setRandomNBTTags(ItemStack is, EntityPlayer player) {
/* 181 */     NBTTagCompound tag = new NBTTagCompound();
/* 182 */     tag.func_74778_a("uuid", UUIDTypeAdapter.fromUUID(player.func_146103_bH().getId()));
/* 183 */     tag.func_74778_a("username", player.func_70005_c_());
/* 184 */     tag.func_74778_a("channelName", "Random Channel #" + is.hashCode());
/* 185 */     tag.func_74768_a("width", 1);
/* 186 */     tag.func_74768_a("height", 2);
/* 187 */     tag.func_74768_a("grabStrength", 4);
/* 188 */     tag.func_74757_a("lastFired", true);
/* 189 */     is.func_77982_d(tag);
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/PortalGun-1.12.2-7.1.0/!/me/ichun/mods/portalgun/common/item/ItemPortalGun.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */