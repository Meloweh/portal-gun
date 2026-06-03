/*     */ package me.ichun.mods.ichunutil.common.core.config;
/*     */ import com.google.common.base.Splitter;
/*     */ import com.google.common.collect.Ordering;
/*     */ import java.io.File;
/*     */ import java.lang.reflect.Field;
/*     */ import java.lang.reflect.Modifier;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Comparator;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.TreeMap;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.IIdentifiable;
/*     */ import me.ichun.mods.ichunutil.client.gui.window.element.IListable;
/*     */ import me.ichun.mods.ichunutil.client.keybind.KeyBind;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.ConfigProp;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntBool;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.IntMinMax;
/*     */ import me.ichun.mods.ichunutil.common.core.config.annotations.StringValues;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.Colour;
/*     */ import me.ichun.mods.ichunutil.common.core.config.types.NestedIntArray;
/*     */ import me.ichun.mods.ichunutil.common.core.network.AbstractPacket;
/*     */ import me.ichun.mods.ichunutil.common.iChunUtil;
/*     */ import me.ichun.mods.ichunutil.common.packet.mod.PacketSession;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.util.text.translation.I18n;
/*     */ import net.minecraftforge.common.config.Configuration;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ 
/*     */ public abstract class ConfigBase implements Comparable<ConfigBase>, IIdentifiable, IListable {
/*  32 */   public TreeMap<CategoryInfo, ArrayList<PropInfo>> categories = new TreeMap<>((Comparator<? super CategoryInfo>)Ordering.natural()); private Configuration config;
/*     */   private boolean setup;
/*  34 */   public HashMap<Field, Object> session = new HashMap<>();
/*  35 */   public HashMap<Field, Object> configScreen = new HashMap<>();
/*     */   
/*  37 */   public HashSet<Field> requiresRestart = new HashSet<>();
/*  38 */   public HashSet<Field> sessionProp = new HashSet<>();
/*     */ 
/*     */   
/*  41 */   public HashSet<String> propsToReveal = new HashSet<>();
/*     */ 
/*     */   
/*     */   public ConfigBase(File file) {
/*  45 */     this.config = new Configuration(file);
/*  46 */     this.config.load();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public int compareTo(ConfigBase cfg) {
/*  56 */     return getModName().compareTo(cfg.getModName());
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean equals(Object o) {
/*  62 */     return (o.getClass() == getClass() && ((ConfigBase)o).getModName().equals(getModName()));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getIdentifier() {
/*  68 */     return getModName();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getName() {
/*  74 */     return getModName();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean localizable() {
/*  80 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public void read() {
/*  85 */     readFields(false);
/*  86 */     setCategoryComments();
/*     */   }
/*     */ 
/*     */   
/*     */   public void readFields(boolean write) {
/*  91 */     Field[] fields = getClass().getDeclaredFields();
/*  92 */     for (Field field : fields) {
/*     */       
/*  94 */       field.setAccessible(true);
/*  95 */       if (!Modifier.isTransient(field.getModifiers()) && field.isAnnotationPresent((Class)ConfigProp.class))
/*     */       {
/*  97 */         readProperty(field, write);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void readProperty(Field field, boolean write) {
/* 104 */     ConfigProp propInfo = field.<ConfigProp>getAnnotation(ConfigProp.class);
/* 105 */     if ((propInfo.hidden() && !this.propsToReveal.contains(field.getName())) || (propInfo.side().isClient() && FMLCommonHandler.instance().getSide().isServer())) {
/*     */       return;
/*     */     }
/*     */     
/* 109 */     Class<?> clz = field.getType();
/* 110 */     CategoryInfo info = new CategoryInfo(clz.equals(KeyBind.class) ? "keybind" : (propInfo.module().isEmpty() ? propInfo.category() : ("module." + propInfo.module())));
/* 111 */     ArrayList<PropInfo> fields = null;
/* 112 */     for (Map.Entry<CategoryInfo, ArrayList<PropInfo>> e : this.categories.entrySet()) {
/*     */       
/* 114 */       CategoryInfo inf = e.getKey();
/* 115 */       if (inf.category.equals(info.category)) {
/*     */         
/* 117 */         info = inf;
/* 118 */         fields = e.getValue();
/*     */         break;
/*     */       } 
/*     */     } 
/* 122 */     if (fields == null) {
/*     */       
/* 124 */       fields = new ArrayList<>();
/* 125 */       this.categories.put(info, fields);
/*     */     } 
/* 127 */     String comment = propInfo.comment().equals("undefined") ? I18n.func_74838_a(getModId().toLowerCase() + ".config.prop." + field.getName() + ".comment") : I18n.func_74838_a(propInfo.comment());
/* 128 */     if (Splitter.on(".").splitToList(comment).size() >= 2 && !comment.contains(" ") && !this.setup)
/*     */     {
/* 130 */       iChunUtil.LOGGER.warn("Config property " + field.getName() + " from mod " + getModName() + " may not be localized!");
/*     */     }
/* 132 */     String commentLocal = I18n.func_74838_a(comment);
/* 133 */     List<String> cms = Splitter.on("\\n").splitToList(commentLocal);
/* 134 */     String cm = "";
/* 135 */     for (int ll = 0; ll < cms.size(); ll++) {
/*     */       
/* 137 */       cm = cm + cms.get(ll);
/* 138 */       if (ll != cms.size() - 1)
/*     */       {
/* 140 */         cm = cm + "\n";
/*     */       }
/*     */     } 
/* 143 */     comment = cm;
/*     */     
/*     */     try {
/* 146 */       String category = !propInfo.module().isEmpty() ? ("module." + propInfo.module() + "." + propInfo.category()) : propInfo.category();
/* 147 */       if (clz.equals(int.class)) {
/*     */         
/* 149 */         int min = Integer.MIN_VALUE;
/* 150 */         int max = Integer.MAX_VALUE;
/* 151 */         if (field.isAnnotationPresent((Class)IntMinMax.class)) {
/*     */           
/* 153 */           IntMinMax minMax = field.<IntMinMax>getAnnotation(IntMinMax.class);
/* 154 */           min = minMax.min();
/* 155 */           max = minMax.max();
/*     */         }
/* 157 */         else if (field.isAnnotationPresent((Class)IntBool.class)) {
/*     */           
/* 159 */           min = 0;
/* 160 */           max = 1;
/*     */         } 
/* 162 */         if (write)
/*     */         {
/* 164 */           this.config.get(category, field.getName(), field.getInt(this)).set(field.getInt(this));
/* 165 */           this.config.get(category, field.getName(), field.getInt(this)).setComment(comment);
/*     */         }
/*     */         else
/*     */         {
/* 169 */           field.set(this, Integer.valueOf(this.config.getInt(field.getName(), category, field.getInt(this), min, max, comment)));
/*     */         }
/*     */       
/* 172 */       } else if (clz.equals(int[].class)) {
/*     */         
/* 174 */         int min = Integer.MIN_VALUE;
/* 175 */         int max = Integer.MAX_VALUE;
/* 176 */         if (field.isAnnotationPresent((Class)IntMinMax.class)) {
/*     */           
/* 178 */           IntMinMax minMax = field.<IntMinMax>getAnnotation(IntMinMax.class);
/* 179 */           min = minMax.min();
/* 180 */           max = minMax.max();
/*     */         } 
/* 182 */         if (write)
/*     */         {
/* 184 */           this.config.get(category, field.getName(), (int[])field.get(this)).set((int[])field.get(this));
/* 185 */           this.config.get(category, field.getName(), (int[])field.get(this)).setComment(comment);
/*     */         }
/*     */         else
/*     */         {
/* 189 */           field.set(this, this.config.get(category, field.getName(), (int[])field.get(this), comment, min, max).getIntList());
/*     */         }
/*     */       
/* 192 */       } else if (clz.equals(NestedIntArray.class)) {
/*     */         
/* 194 */         NestedIntArray nestedIntArray = (NestedIntArray)field.get(this);
/* 195 */         int min = Integer.MIN_VALUE;
/* 196 */         int max = Integer.MAX_VALUE;
/* 197 */         int nMin = Integer.MIN_VALUE;
/* 198 */         int nMax = Integer.MAX_VALUE;
/* 199 */         if (field.isAnnotationPresent((Class)IntMinMax.class)) {
/*     */           
/* 201 */           IntMinMax minMax = field.<IntMinMax>getAnnotation(IntMinMax.class);
/* 202 */           min = minMax.min();
/* 203 */           max = minMax.max();
/* 204 */           nMin = minMax.nestedMin();
/* 205 */           nMax = minMax.nestedMax();
/*     */         } 
/* 207 */         if (write)
/*     */         {
/* 209 */           this.config.get(category, field.getName(), nestedIntArray.serialize()).set(nestedIntArray.serialize());
/* 210 */           this.config.get(category, field.getName(), nestedIntArray.serialize()).setComment(comment);
/*     */         }
/*     */         else
/*     */         {
/* 214 */           nestedIntArray.deserialize(this.config.getString(field.getName(), category, nestedIntArray.serialize(), comment), min, max, nMin, nMax);
/*     */         }
/*     */       
/* 217 */       } else if (clz.equals(Colour.class)) {
/*     */         
/* 219 */         Colour clr = (Colour)field.get(this);
/* 220 */         if (write)
/*     */         {
/* 222 */           this.config.get(category, field.getName(), clr.serialize()).set(clr.serialize());
/* 223 */           this.config.get(category, field.getName(), clr.serialize()).setComment(comment);
/*     */         }
/*     */         else
/*     */         {
/* 227 */           clr.deserialize(this.config.getString(field.getName(), category, ((Colour)field.get(this)).serialize(), comment));
/*     */         }
/*     */       
/* 230 */       } else if (clz.equals(String.class)) {
/*     */         
/* 232 */         if (write)
/*     */         {
/* 234 */           this.config.get(category, field.getName(), (String)field.get(this)).set((String)field.get(this));
/* 235 */           this.config.get(category, field.getName(), (String)field.get(this)).setComment(comment);
/*     */ 
/*     */         
/*     */         }
/* 239 */         else if (field.isAnnotationPresent((Class)StringValues.class))
/*     */         {
/* 241 */           StringValues minMax = field.<StringValues>getAnnotation(StringValues.class);
/* 242 */           field.set(this, this.config.getString(field.getName(), category, (String)field.get(this), comment, minMax.values()));
/*     */         }
/*     */         else
/*     */         {
/* 246 */           field.set(this, this.config.getString(field.getName(), category, (String)field.get(this), comment));
/*     */         }
/*     */       
/*     */       }
/* 250 */       else if (clz.equals(String[].class)) {
/*     */         
/* 252 */         if (write)
/*     */         {
/* 254 */           this.config.get(category, field.getName(), (String[])field.get(this)).set((String[])field.get(this));
/* 255 */           this.config.get(category, field.getName(), (String[])field.get(this)).setComment(comment);
/*     */ 
/*     */         
/*     */         }
/* 259 */         else if (field.isAnnotationPresent((Class)StringValues.class))
/*     */         {
/* 261 */           StringValues minMax = field.<StringValues>getAnnotation(StringValues.class);
/* 262 */           field.set(this, this.config.getStringList(field.getName(), category, (String[])field.get(this), comment, minMax.values()));
/*     */         }
/*     */         else
/*     */         {
/* 266 */           field.set(this, this.config.getStringList(field.getName(), category, (String[])field.get(this), comment));
/*     */         }
/*     */       
/*     */       }
/* 270 */       else if (clz.equals(KeyBind.class)) {
/*     */         
/* 272 */         KeyBind bind = (KeyBind)field.get(this);
/* 273 */         if (write) {
/*     */           
/* 275 */           ConfigHandler.configKeybind.get("keybinds", getModId().toLowerCase() + "." + field.getName(), bind.serialize()).set(bind.serialize());
/* 276 */           ConfigHandler.configKeybind.get("keybinds", getModId().toLowerCase() + "." + field.getName(), bind.serialize()).setComment(comment);
/*     */         }
/*     */         else {
/*     */           
/* 280 */           bind.deserialize(ConfigHandler.configKeybind.getString(getModId().toLowerCase() + "." + field.getName(), "keybinds", bind.serialize(), comment));
/* 281 */           bind = iChunUtil.proxy.registerKeyBind(bind, null);
/* 282 */           field.set(this, bind);
/*     */         } 
/*     */       } else {
/*     */         return;
/*     */       } 
/*     */ 
/*     */       
/* 289 */       PropInfo propInfo1 = new PropInfo(!propInfo.nameOverride().isEmpty() ? propInfo.nameOverride() : I18n.func_74838_a(getModId().toLowerCase() + ".config.prop." + field.getName() + ".name"), comment, field);
/* 290 */       if (!fields.contains(propInfo1))
/*     */       {
/* 292 */         fields.add(propInfo1);
/*     */       }
/*     */       
/* 295 */       if (!propInfo.changeable())
/*     */       {
/* 297 */         this.requiresRestart.add(field);
/*     */       }
/* 299 */       if (propInfo.useSession())
/*     */       {
/* 301 */         this.sessionProp.add(field);
/*     */       }
/*     */     }
/* 304 */     catch (Exception exception) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void setCategoryComments() {
/* 311 */     for (Map.Entry<CategoryInfo, ArrayList<PropInfo>> e : this.categories.entrySet()) {
/*     */       String comment;
/* 313 */       CategoryInfo info = e.getKey();
/* 314 */       String cat = info.category;
/*     */       
/* 316 */       if (cat.equals("general") || cat.equals("gameplay") || cat.equals("globalOptions") || cat.equals("serverOptions") || cat.equals("clientOnly") || cat.equals("keybind") || cat.equals("block")) {
/*     */         
/* 318 */         info.name = I18n.func_74838_a(String.format("ichunutil.config.cat.%s.name", new Object[] { cat }));
/* 319 */         comment = I18n.func_74838_a(String.format("ichunutil.config.cat.%s.comment", new Object[] { cat }));
/*     */       }
/*     */       else {
/*     */         
/* 323 */         info.name = I18n.func_74838_a(getModId().toLowerCase() + ".config.cat." + cat + ".name");
/* 324 */         comment = I18n.func_74838_a(getModId().toLowerCase() + ".config.cat." + cat + ".comment");
/*     */       } 
/* 326 */       info.comment = comment;
/* 327 */       this.config.setCategoryComment(cat, comment);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void storeSession() {
/* 333 */     for (Field field : this.sessionProp) {
/*     */ 
/*     */       
/*     */       try {
/* 337 */         field.setAccessible(true);
/* 338 */         this.session.put(field, field.get(this));
/*     */       }
/* 340 */       catch (Exception exception) {}
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void resetSession() {
/* 348 */     for (Map.Entry<Field, Object> e : this.session.entrySet()) {
/*     */ 
/*     */       
/*     */       try {
/* 352 */         ((Field)e.getKey()).setAccessible(true);
/* 353 */         ((Field)e.getKey()).set(this, e.getValue());
/*     */       }
/* 355 */       catch (Exception exception) {}
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void sendPlayerSession(EntityPlayer player) {
/* 363 */     iChunUtil.channel.sendTo((AbstractPacket)new PacketSession(this), player);
/*     */   }
/*     */ 
/*     */   
/*     */   public void updateSessionToAllPlayers() {
/* 368 */     iChunUtil.channel.sendToAll((AbstractPacket)new PacketSession(this));
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onReceiveSession() {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void onSessionChange(Field field, Object original) {}
/*     */ 
/*     */ 
/*     */   
/*     */   public void enterConfigScreen() {
/* 382 */     for (Field field : this.sessionProp) {
/*     */ 
/*     */       
/*     */       try {
/* 386 */         field.setAccessible(true);
/* 387 */         this.configScreen.put(field, field.get(this));
/*     */       }
/* 389 */       catch (Exception exception) {}
/*     */     } 
/*     */ 
/*     */     
/* 393 */     resetSession();
/*     */   }
/*     */ 
/*     */   
/*     */   public void exitConfigScreen() {
/* 398 */     storeSession();
/* 399 */     for (Map.Entry<Field, Object> e : this.configScreen.entrySet()) {
/*     */ 
/*     */       
/*     */       try {
/* 403 */         ((Field)e.getKey()).setAccessible(true);
/* 404 */         ((Field)e.getKey()).set(this, e.getValue());
/*     */       }
/* 406 */       catch (Exception exception) {}
/*     */     } 
/*     */ 
/*     */     
/* 410 */     this.configScreen.clear();
/*     */   }
/*     */ 
/*     */   
/*     */   public void reveal(String... toReveal) {
/* 415 */     boolean add = false;
/* 416 */     for (String s : toReveal)
/*     */     {
/* 418 */       add = (this.propsToReveal.add(s) || add);
/*     */     }
/* 420 */     if (add) {
/*     */       
/* 422 */       read();
/* 423 */       save();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public void onConfigChange(Field field, Object original) {}
/*     */ 
/*     */   
/*     */   public void setup() {
/* 433 */     this.setup = true;
/* 434 */     save(false);
/*     */   }
/*     */ 
/*     */   
/*     */   public void save(boolean readFields) {
/* 439 */     if (readFields)
/*     */     {
/* 441 */       readFields(true);
/*     */     }
/* 443 */     if (this.setup && this.config.hasChanged())
/*     */     {
/* 445 */       this.config.save();
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public void save() {
/* 451 */     save(true);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean hasSetup() {
/* 456 */     return this.setup;
/*     */   }
/*     */   public abstract String getModId();
/*     */   
/*     */   public abstract String getModName();
/*     */   
/*     */   public class CategoryInfo implements Comparable<CategoryInfo>, IIdentifiable, IListable { public final String category;
/*     */     public String name;
/*     */     public String comment;
/*     */     
/*     */     public CategoryInfo(String cat) {
/* 467 */       this.category = this.name = cat;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public int compareTo(CategoryInfo cfg) {
/* 473 */       return this.category.compareTo(cfg.category);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public String getIdentifier() {
/* 479 */       return this.category;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public String getName() {
/* 485 */       return this.name;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public boolean localizable() {
/* 491 */       return false;
/*     */     } }
/*     */ 
/*     */   
/*     */   public class PropInfo
/*     */     implements Comparable<PropInfo>
/*     */   {
/*     */     public final String name;
/*     */     public final String comment;
/*     */     public final Field field;
/*     */     
/*     */     public PropInfo(String name, String comment, Field field) {
/* 503 */       this.name = name;
/* 504 */       this.comment = comment;
/* 505 */       this.field = field;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public boolean equals(Object o) {
/* 511 */       if (o instanceof PropInfo) {
/*     */         
/* 513 */         PropInfo cfg = (PropInfo)o;
/* 514 */         return (this.name.equals(cfg.name) && this.comment.equals(cfg.comment) && this.field.equals(cfg.field));
/*     */       } 
/* 516 */       return false;
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public int compareTo(PropInfo cfg) {
/* 522 */       return this.name.compareTo(cfg.name);
/*     */     }
/*     */   }
/*     */ }


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/ConfigBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */