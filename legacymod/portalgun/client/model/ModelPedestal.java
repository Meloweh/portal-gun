/*     */ package portalgun.client.model;public class ModelPedestal extends awt { public float renderTick; public axx[] base; public axx[] pedestal; public axx[] gun; public axx Base1;
/*     */   public axx Base1B;
/*     */   public axx Base1F;
/*     */   public axx Base1L;
/*     */   public axx Base1R;
/*     */   public axx Base2;
/*     */   public axx Base2F;
/*     */   public axx Base2B;
/*     */   public axx Base3;
/*     */   public axx Base3R;
/*     */   public axx Base3L;
/*     */   public axx Base3B;
/*     */   
/*     */   public ModelPedestal() {
/*  15 */     this.t = 128;
/*  16 */     this.u = 64;
/*     */     
/*  18 */     this.Base1 = new axx(this, 0, 0);
/*  19 */     this.Base1.a(-7.0F, 20.0F, -7.0F, 14, 3, 14);
/*  20 */     this.Base1.a(0.0F, 1.0F, 0.0F);
/*  21 */     this.Base1.b(128, 64);
/*  22 */     this.Base1.i = true;
/*  23 */     setRotation(this.Base1, 0.0F, 0.0F, 0.0F);
/*  24 */     this.Base1B = new axx(this, 0, 17);
/*  25 */     this.Base1B.a(-6.0F, 20.0F, 7.0F, 12, 3, 1);
/*  26 */     this.Base1B.a(0.0F, 1.0F, 0.0F);
/*  27 */     this.Base1B.b(128, 64);
/*  28 */     this.Base1B.i = true;
/*  29 */     setRotation(this.Base1B, 0.0F, 0.0F, 0.0F);
/*  30 */     this.Base1F = new axx(this, 0, 17);
/*  31 */     this.Base1F.a(-6.0F, 20.0F, -8.0F, 12, 3, 1);
/*  32 */     this.Base1F.a(0.0F, 1.0F, 0.0F);
/*  33 */     this.Base1F.b(128, 64);
/*  34 */     this.Base1F.i = true;
/*  35 */     setRotation(this.Base1F, 0.0F, 0.0F, 0.0F);
/*  36 */     this.Base1L = new axx(this, 0, 21);
/*  37 */     this.Base1L.a(7.0F, 20.0F, -6.0F, 1, 3, 12);
/*  38 */     this.Base1L.a(0.0F, 1.0F, 0.0F);
/*  39 */     this.Base1L.b(128, 64);
/*  40 */     this.Base1L.i = true;
/*  41 */     setRotation(this.Base1L, 0.0F, 0.0F, 0.0F);
/*  42 */     this.Base1R = new axx(this, 0, 21);
/*  43 */     this.Base1R.a(-8.0F, 20.0F, -6.0F, 1, 3, 12);
/*  44 */     this.Base1R.a(0.0F, 1.0F, 0.0F);
/*  45 */     this.Base1R.b(128, 64);
/*  46 */     this.Base1R.i = true;
/*  47 */     setRotation(this.Base1R, 0.0F, 0.0F, 0.0F);
/*  48 */     this.Base2 = new axx(this, 0, 36);
/*  49 */     this.Base2.a(-7.0F, 19.5F, -6.0F, 14, 1, 12);
/*  50 */     this.Base2.a(0.0F, 1.0F, 0.0F);
/*  51 */     this.Base2.b(128, 64);
/*  52 */     this.Base2.i = true;
/*  53 */     setRotation(this.Base2, 0.0F, 0.0F, 0.0F);
/*  54 */     this.Base2F = new axx(this, 0, 49);
/*  55 */     this.Base2F.a(-6.0F, 19.5F, -7.0F, 12, 1, 1);
/*  56 */     this.Base2F.a(0.0F, 1.0F, 0.0F);
/*  57 */     this.Base2F.b(128, 64);
/*  58 */     this.Base2F.i = true;
/*  59 */     setRotation(this.Base2F, 0.0F, 0.0F, 0.0F);
/*  60 */     this.Base2B = new axx(this, 0, 49);
/*  61 */     this.Base2B.a(-6.0F, 19.5F, 6.0F, 12, 1, 1);
/*  62 */     this.Base2B.a(0.0F, 1.0F, 0.0F);
/*  63 */     this.Base2B.b(128, 64);
/*  64 */     this.Base2B.i = true;
/*  65 */     setRotation(this.Base2B, 0.0F, 0.0F, 0.0F);
/*  66 */     this.Base3 = new axx(this, 0, 51);
/*  67 */     this.Base3.a(-3.0F, 18.5F, -3.0F, 6, 1, 6);
/*  68 */     this.Base3.a(0.0F, 1.0F, 0.0F);
/*  69 */     this.Base3.b(128, 64);
/*  70 */     this.Base3.i = true;
/*  71 */     setRotation(this.Base3, 0.0F, 0.0F, 0.0F);
/*  72 */     this.Base3R = new axx(this, 24, 53);
/*  73 */     this.Base3R.a(-4.0F, 18.5F, -2.0F, 1, 1, 4);
/*  74 */     this.Base3R.a(0.0F, 1.0F, 0.0F);
/*  75 */     this.Base3R.b(128, 64);
/*  76 */     this.Base3R.i = true;
/*  77 */     setRotation(this.Base3R, 0.0F, 0.0F, 0.0F);
/*  78 */     this.Base3L = new axx(this, 24, 53);
/*  79 */     this.Base3L.a(3.0F, 18.5F, -2.0F, 1, 1, 4);
/*  80 */     this.Base3L.a(0.0F, 1.0F, 0.0F);
/*  81 */     this.Base3L.b(128, 64);
/*  82 */     this.Base3L.i = true;
/*  83 */     setRotation(this.Base3L, 0.0F, 0.0F, 0.0F);
/*  84 */     this.Base3B = new axx(this, 34, 56);
/*  85 */     this.Base3B.a(-2.0F, 18.5F, 3.0F, 4, 1, 1);
/*  86 */     this.Base3B.a(0.0F, 1.0F, 0.0F);
/*  87 */     this.Base3B.b(128, 64);
/*  88 */     this.Base3B.i = true;
/*  89 */     setRotation(this.Base3B, 0.0F, 0.0F, 0.0F);
/*  90 */     this.Base3F = new axx(this, 34, 56);
/*  91 */     this.Base3F.a(-2.0F, 18.5F, -4.0F, 4, 1, 1);
/*  92 */     this.Base3F.a(0.0F, 1.0F, 0.0F);
/*  93 */     this.Base3F.b(128, 64);
/*  94 */     this.Base3F.i = true;
/*  95 */     setRotation(this.Base3F, 0.0F, 0.0F, 0.0F);
/*  96 */     this.Base4 = new axx(this, 26, 17);
/*  97 */     this.Base4.a(-2.0F, 10.5F, -2.0F, 4, 8, 4);
/*  98 */     this.Base4.a(0.0F, 1.0F, 0.0F);
/*  99 */     this.Base4.b(128, 64);
/* 100 */     this.Base4.i = true;
/* 101 */     setRotation(this.Base4, 0.0F, 0.0F, 0.0F);
/* 102 */     this.Base4F = new axx(this, 42, 17);
/* 103 */     this.Base4F.a(-1.0F, 11.5F, -2.5F, 2, 7, 1);
/* 104 */     this.Base4F.a(0.0F, 1.0F, 0.0F);
/* 105 */     this.Base4F.b(128, 64);
/* 106 */     this.Base4F.i = true;
/* 107 */     setRotation(this.Base4F, 0.0F, 0.0F, 0.0F);
/* 108 */     this.Base4B = new axx(this, 42, 17);
/* 109 */     this.Base4B.a(-1.0F, 11.5F, 1.5F, 2, 7, 1);
/* 110 */     this.Base4B.a(0.0F, 1.0F, 0.0F);
/* 111 */     this.Base4B.b(128, 64);
/* 112 */     this.Base4B.i = true;
/* 113 */     setRotation(this.Base4B, 0.0F, 0.0F, 0.0F);
/* 114 */     this.Base4R = new axx(this, 48, 17);
/* 115 */     this.Base4R.a(-2.5F, 11.5F, -1.0F, 1, 7, 2);
/* 116 */     this.Base4R.a(0.0F, 1.0F, 0.0F);
/* 117 */     this.Base4R.b(128, 64);
/* 118 */     this.Base4R.i = true;
/* 119 */     setRotation(this.Base4R, 0.0F, 0.0F, 0.0F);
/* 120 */     this.Base4L = new axx(this, 48, 17);
/* 121 */     this.Base4L.a(1.5F, 11.5F, -1.0F, 1, 7, 2);
/* 122 */     this.Base4L.a(0.0F, 1.0F, 0.0F);
/* 123 */     this.Base4L.b(128, 64);
/* 124 */     this.Base4L.i = true;
/* 125 */     setRotation(this.Base4L, 0.0F, 0.0F, 0.0F);
/* 126 */     this.Base5 = new axx(this, 56, 0);
/* 127 */     this.Base5.a(-1.0F, 1.5F, -1.0F, 2, 9, 2);
/* 128 */     this.Base5.a(0.0F, 1.0F, 0.0F);
/* 129 */     this.Base5.b(128, 64);
/* 130 */     this.Base5.i = true;
/* 131 */     setRotation(this.Base5, 0.0F, 0.0F, 0.0F);
/* 132 */     this.Base5T = new axx(this, 26, 29);
/* 133 */     this.Base5T.a(-1.5F, 2.0F, -1.5F, 3, 1, 3);
/* 134 */     this.Base5T.a(0.0F, 1.0F, 0.0F);
/* 135 */     this.Base5T.b(128, 64);
/* 136 */     this.Base5T.i = true;
/* 137 */     setRotation(this.Base5T, 0.0F, 0.0F, 0.0F);
/* 138 */     this.Base5B = new axx(this, 26, 29);
/* 139 */     this.Base5B.a(-1.5F, 10.0F, -1.5F, 3, 1, 3);
/* 140 */     this.Base5B.a(0.0F, 1.0F, 0.0F);
/* 141 */     this.Base5B.b(128, 64);
/* 142 */     this.Base5B.i = true;
/* 143 */     setRotation(this.Base5B, 0.0F, 0.0F, 0.0F);
/* 144 */     this.Base6 = new axx(this, 38, 29);
/* 145 */     this.Base6.a(-2.0F, 0.5F, -2.0F, 4, 2, 4);
/* 146 */     this.Base6.a(0.0F, 1.0F, 0.0F);
/* 147 */     this.Base6.b(128, 64);
/* 148 */     this.Base6.i = true;
/* 149 */     setRotation(this.Base6, 0.0F, 0.0F, 0.0F);
/* 150 */     this.Base6F = new axx(this, 0, 58);
/* 151 */     this.Base6F.a(-2.0F, 0.0F, -2.5F, 4, 1, 1);
/* 152 */     this.Base6F.a(0.0F, 1.0F, 0.0F);
/* 153 */     this.Base6F.b(128, 64);
/* 154 */     this.Base6F.i = true;
/* 155 */     setRotation(this.Base6F, 0.0F, 0.0F, 0.0F);
/* 156 */     this.Base6B = new axx(this, 0, 58);
/* 157 */     this.Base6B.a(-2.0F, 0.0F, 1.5F, 4, 1, 1);
/* 158 */     this.Base6B.a(0.0F, 1.0F, 0.0F);
/* 159 */     this.Base6B.b(128, 64);
/* 160 */     this.Base6B.i = true;
/* 161 */     setRotation(this.Base6B, 0.0F, 0.0F, 0.0F);
/* 162 */     this.Base6R = new axx(this, 10, 58);
/* 163 */     this.Base6R.a(-2.5F, 0.0F, -2.0F, 1, 1, 4);
/* 164 */     this.Base6R.a(0.0F, 1.0F, 0.0F);
/* 165 */     this.Base6R.b(128, 64);
/* 166 */     this.Base6R.i = true;
/* 167 */     setRotation(this.Base6R, 0.0F, 0.0F, 0.0F);
/* 168 */     this.Base6L = new axx(this, 10, 58);
/* 169 */     this.Base6L.a(1.5F, 0.0F, -2.0F, 1, 1, 4);
/* 170 */     this.Base6L.a(0.0F, 1.0F, 0.0F);
/* 171 */     this.Base6L.b(128, 64);
/* 172 */     this.Base6L.i = true;
/* 173 */     setRotation(this.Base6L, 0.0F, 0.0F, 0.0F);
/* 174 */     this.Base6T = new axx(this, 0, 60);
/* 175 */     this.Base6T.a(-1.0F, 0.0F, -1.0F, 2, 1, 2);
/* 176 */     this.Base6T.a(0.0F, 1.0F, 0.0F);
/* 177 */     this.Base6T.b(128, 64);
/* 178 */     this.Base6T.i = true;
/* 179 */     setRotation(this.Base6T, 0.0F, 0.0F, 0.0F);
/* 180 */     this.BaseScreen1 = new axx(this, 38, 54);
/* 181 */     this.BaseScreen1.a(-5.3F, -2.5F, -4.5F, 4, 1, 9);
/* 182 */     this.BaseScreen1.a(0.0F, 1.0F, 0.0F);
/* 183 */     this.BaseScreen1.b(128, 64);
/* 184 */     this.BaseScreen1.i = true;
/* 185 */     setRotation(this.BaseScreen1, 0.0F, 0.0F, -0.837758F);
/* 186 */     this.BaseArmB = new axx(this, 54, 17);
/* 187 */     this.BaseArmB.a(-0.5F, 1.0F, -5.5F, 1, 1, 4);
/* 188 */     this.BaseArmB.a(0.0F, 1.0F, 0.0F);
/* 189 */     this.BaseArmB.b(128, 64);
/* 190 */     this.BaseArmB.i = true;
/* 191 */     setRotation(this.BaseArmB, -0.5759587F, 0.0F, 0.0F);
/* 192 */     this.BaseArmF = new axx(this, 54, 22);
/* 193 */     this.BaseArmF.a(-0.5F, 1.5F, 0.7F, 1, 1, 2);
/* 194 */     this.BaseArmF.a(0.0F, 1.0F, 0.0F);
/* 195 */     this.BaseArmF.b(128, 64);
/* 196 */     this.BaseArmF.i = true;
/* 197 */     setRotation(this.BaseArmF, 1.047198F, 0.0F, 0.0F);
/* 198 */     this.GunIndicatorLight = new axx(this, 116, 7);
/* 199 */     this.GunIndicatorLight.a(-0.5F, -5.4F, -3.0F, 1, 2, 1);
/* 200 */     this.GunIndicatorLight.a(0.0F, 0.0F, 0.0F);
/* 201 */     this.GunIndicatorLight.b(128, 64);
/* 202 */     this.GunIndicatorLight.i = true;
/* 203 */     setRotation(this.GunIndicatorLight, 0.0349066F, 0.0F, 0.0F);
/* 204 */     this.GunCore = new axx(this, 116, 0);
/* 205 */     this.GunCore.a(-1.0F, -3.5F, -1.0F, 2, 2, 4);
/* 206 */     this.GunCore.a(0.0F, 0.0F, 0.0F);
/* 207 */     this.GunCore.b(128, 64);
/* 208 */     this.GunCore.i = true;
/* 209 */     setRotation(this.GunCore, 0.0F, 0.0F, 0.0F);
/* 210 */     this.GunCoreLight = new axx(this, 121, 7);
/* 211 */     this.GunCoreLight.a(-0.5F, -3.0F, 6.5F, 1, 1, 1);
/* 212 */     this.GunCoreLight.a(0.0F, 0.0F, 0.0F);
/* 213 */     this.GunCoreLight.b(128, 64);
/* 214 */     this.GunCoreLight.i = true;
/* 215 */     setRotation(this.GunCoreLight, 0.0F, 0.0F, 0.0F);
/* 216 */     this.GunCoreCover = new axx(this, 93, 27);
/* 217 */     this.GunCoreCover.a(-1.5F, -4.0F, -1.0F, 3, 3, 4);
/* 218 */     this.GunCoreCover.a(0.0F, 0.0F, 0.0F);
/* 219 */     this.GunCoreCover.b(128, 64);
/* 220 */     this.GunCoreCover.i = true;
/* 221 */     setRotation(this.GunCoreCover, 0.0F, 0.0F, 0.0F);
/* 222 */     this.GunCoreBackplate = new axx(this, 98, 41);
/* 223 */     this.GunCoreBackplate.a(-1.5F, -4.0F, -1.08F, 3, 3, 1);
/* 224 */     this.GunCoreBackplate.a(0.0F, 0.0F, 0.0F);
/* 225 */     this.GunCoreBackplate.b(128, 64);
/* 226 */     this.GunCoreBackplate.i = true;
/* 227 */     setRotation(this.GunCoreBackplate, 0.0F, 0.0F, 0.0F);
/* 228 */     this.GunGrip = new axx(this, 72, 26);
/* 229 */     this.GunGrip.a(-2.5F, -3.0F, 2.0F, 5, 3, 5);
/* 230 */     this.GunGrip.a(0.0F, 0.0F, 0.0F);
/* 231 */     this.GunGrip.b(128, 64);
/* 232 */     this.GunGrip.i = true;
/* 233 */     setRotation(this.GunGrip, 0.0F, 0.0F, 0.0F);
/* 234 */     this.GunPreMuzzle = new axx(this, 72, 35);
/* 235 */     this.GunPreMuzzle.a(-2.0F, -4.5F, 3.0F, 4, 4, 3);
/* 236 */     this.GunPreMuzzle.a(0.0F, 0.0F, 0.0F);
/* 237 */     this.GunPreMuzzle.b(128, 64);
/* 238 */     this.GunPreMuzzle.i = true;
/* 239 */     setRotation(this.GunPreMuzzle, 0.0F, 0.0F, 0.0F);
/* 240 */     this.GunMuzzleTop = new axx(this, 87, 41);
/* 241 */     this.GunMuzzleTop.a(-1.5F, -4.0F, 6.0F, 3, 1, 2);
/* 242 */     this.GunMuzzleTop.a(0.0F, 0.0F, 0.0F);
/* 243 */     this.GunMuzzleTop.b(128, 64);
/* 244 */     this.GunMuzzleTop.i = true;
/* 245 */     setRotation(this.GunMuzzleTop, 0.0F, 0.0F, 0.0F);
/* 246 */     this.GunMuzzleBottom = new axx(this, 87, 41);
/* 247 */     this.GunMuzzleBottom.a(-1.5F, -2.0F, 6.0F, 3, 1, 2);
/* 248 */     this.GunMuzzleBottom.a(0.0F, 0.0F, 0.0F);
/* 249 */     this.GunMuzzleBottom.b(128, 64);
/* 250 */     this.GunMuzzleBottom.i = true;
/* 251 */     setRotation(this.GunMuzzleBottom, 0.0F, 0.0F, 0.0F);
/* 252 */     this.GunMuzzleLeft = new axx(this, 82, 43);
/* 253 */     this.GunMuzzleLeft.a(-1.5F, -3.0F, 7.0F, 1, 1, 1);
/* 254 */     this.GunMuzzleLeft.a(0.0F, 0.0F, 0.0F);
/* 255 */     this.GunMuzzleLeft.b(128, 64);
/* 256 */     this.GunMuzzleLeft.i = true;
/* 257 */     setRotation(this.GunMuzzleLeft, 0.0F, 0.0F, 0.0F);
/* 258 */     this.GunMuzzleRight = new axx(this, 82, 43);
/* 259 */     this.GunMuzzleRight.a(0.5F, -3.0F, 7.0F, 1, 1, 1);
/* 260 */     this.GunMuzzleRight.a(0.0F, 0.0F, 0.0F);
/* 261 */     this.GunMuzzleRight.b(128, 64);
/* 262 */     this.GunMuzzleRight.i = true;
/* 263 */     setRotation(this.GunMuzzleRight, 0.0F, 0.0F, 0.0F);
/* 264 */     this.GunUnderShaft = new axx(this, 87, 35);
/* 265 */     this.GunUnderShaft.a(-2.0F, -2.5F, -1.0F, 4, 2, 3);
/* 266 */     this.GunUnderShaft.a(0.0F, 0.0F, 0.0F);
/* 267 */     this.GunUnderShaft.b(128, 64);
/* 268 */     this.GunUnderShaft.i = true;
/* 269 */     setRotation(this.GunUnderShaft, 0.0F, 0.0F, 0.0F);
/* 270 */     this.GunTopClaw1 = new axx(this, 109, 27);
/* 271 */     this.GunTopClaw1.a(-0.5F, -9.5F, -1.0F, 1, 4, 1);
/* 272 */     this.GunTopClaw1.a(0.0F, 0.0F, 0.0F);
/* 273 */     this.GunTopClaw1.b(128, 64);
/* 274 */     this.GunTopClaw1.i = true;
/* 275 */     setRotation(this.GunTopClaw1, -0.8551066F, 0.0F, 0.0F);
/* 276 */     this.GunTopClaw2 = new axx(this, 114, 27);
/* 277 */     this.GunTopClaw2.a(-0.5F, -6.6F, 6.92F, 1, 1, 3);
/* 278 */     this.GunTopClaw2.a(0.0F, 0.0F, 0.0F);
/* 279 */     this.GunTopClaw2.b(128, 64);
/* 280 */     this.GunTopClaw2.i = true;
/* 281 */     setRotation(this.GunTopClaw2, 0.0645423F, 0.0F, 0.0F);
/* 282 */     this.GunTopClaw3 = new axx(this, 109, 33);
/* 283 */     this.GunTopClaw3.a(-0.5F, -4.3F, 10.7F, 1, 2, 1);
/* 284 */     this.GunTopClaw3.a(0.0F, 0.0F, 0.0F);
/* 285 */     this.GunTopClaw3.b(128, 64);
/* 286 */     this.GunTopClaw3.i = true;
/* 287 */     setRotation(this.GunTopClaw3, 0.2890614F, 0.0F, 0.0F);
/* 288 */     this.GunRightClaw1 = new axx(this, 114, 32);
/* 289 */     this.GunRightClaw1.a(3.0F, -3.8F, 0.3F, 4, 1, 1);
/* 290 */     this.GunRightClaw1.a(0.0F, 0.0F, 0.0F);
/* 291 */     this.GunRightClaw1.b(128, 64);
/* 292 */     this.GunRightClaw1.i = true;
/* 293 */     setRotation(this.GunRightClaw1, 0.0F, -0.8922821F, 0.4363323F);
/* 294 */     this.GunRightClaw2 = new axx(this, 114, 27);
/* 295 */     this.GunRightClaw2.a(2.2F, -1.9F, 6.8F, 1, 1, 3);
/* 296 */     this.GunRightClaw2.a(0.0F, 0.0F, 0.0F);
/* 297 */     this.GunRightClaw2.b(128, 64);
/* 298 */     this.GunRightClaw2.i = true;
/* 299 */     setRotation(this.GunRightClaw2, 0.0F, 0.1745329F, 0.4363323F);
/* 300 */     this.GunRightClaw3 = new axx(this, 114, 35);
/* 301 */     this.GunRightClaw3.a(-1.3F, -0.8F, 10.0F, 2, 1, 1);
/* 302 */     this.GunRightClaw3.a(0.0F, 0.0F, 0.0F);
/* 303 */     this.GunRightClaw3.b(128, 64);
/* 304 */     this.GunRightClaw3.i = true;
/* 305 */     setRotation(this.GunRightClaw3, 0.0F, 0.4476944F, 0.4363323F);
/* 306 */     this.GunLeftClaw1 = new axx(this, 114, 32);
/* 307 */     this.GunLeftClaw1.a(-7.0F, -3.8F, 0.3F, 4, 1, 1);
/* 308 */     this.GunLeftClaw1.a(0.0F, 0.0F, 0.0F);
/* 309 */     this.GunLeftClaw1.b(128, 64);
/* 310 */     this.GunLeftClaw1.i = true;
/* 311 */     setRotation(this.GunLeftClaw1, 0.0F, 0.8922821F, -0.4363323F);
/* 312 */     this.GunLeftClaw2 = new axx(this, 114, 27);
/* 313 */     this.GunLeftClaw2.a(-3.1F, -1.9F, 6.8F, 1, 1, 3);
/* 314 */     this.GunLeftClaw2.a(0.0F, 0.0F, 0.0F);
/* 315 */     this.GunLeftClaw2.b(128, 64);
/* 316 */     this.GunLeftClaw2.i = true;
/* 317 */     setRotation(this.GunLeftClaw2, 0.0F, -0.1745329F, -0.4363323F);
/* 318 */     this.GunLeftClaw3 = new axx(this, 114, 35);
/* 319 */     this.GunLeftClaw3.a(-0.7F, -0.8F, 10.0F, 2, 1, 1);
/* 320 */     this.GunLeftClaw3.a(0.0F, 0.0F, 0.0F);
/* 321 */     this.GunLeftClaw3.b(128, 64);
/* 322 */     this.GunLeftClaw3.i = true;
/* 323 */     setRotation(this.GunLeftClaw3, 0.0F, -0.4476944F, -0.4363323F);
/* 324 */     this.GunUnderShellRight = new axx(this, 72, 47);
/* 325 */     this.GunUnderShellRight.a(-0.7F, -3.2F, -7.0F, 3, 3, 6);
/* 326 */     this.GunUnderShellRight.a(0.0F, 0.0F, 0.0F);
/* 327 */     this.GunUnderShellRight.b(128, 64);
/* 328 */     this.GunUnderShellRight.i = true;
/* 329 */     setRotation(this.GunUnderShellRight, 0.0F, 0.0F, 0.0F);
/* 330 */     this.GunUnderShellLeft = new axx(this, 72, 47);
/* 331 */     this.GunUnderShellLeft.a(-2.3F, -3.2F, -7.0F, 3, 3, 6);
/* 332 */     this.GunUnderShellLeft.a(0.0F, 0.0F, 0.0F);
/* 333 */     this.GunUnderShellLeft.b(128, 64);
/* 334 */     this.GunUnderShellLeft.i = true;
/* 335 */     setRotation(this.GunUnderShellLeft, 0.0F, 0.0F, 0.0F);
/* 336 */     this.GunShellRight = new axx(this, 93, 0);
/* 337 */     this.GunShellRight.a(0.6F, -5.3F, -8.0F, 2, 4, 8);
/* 338 */     this.GunShellRight.a(0.0F, 0.0F, 0.0F);
/* 339 */     this.GunShellRight.b(128, 64);
/* 340 */     this.GunShellRight.i = true;
/* 341 */     setRotation(this.GunShellRight, 0.0349066F, 0.0F, 0.0F);
/* 342 */     this.GunShellLeft = new axx(this, 72, 0);
/* 343 */     this.GunShellLeft.a(-2.6F, -5.3F, -8.0F, 2, 4, 8);
/* 344 */     this.GunShellLeft.a(0.0F, 0.0F, 0.0F);
/* 345 */     this.GunShellLeft.b(128, 64);
/* 346 */     this.GunShellLeft.i = true;
/* 347 */     setRotation(this.GunShellLeft, 0.0349066F, 0.0F, 0.0F);
/* 348 */     this.GunShellLeftCenter = new axx(this, 91, 13);
/* 349 */     this.GunShellLeftCenter.a(-1.1F, -5.3F, -8.0F, 1, 4, 8);
/* 350 */     this.GunShellLeftCenter.a(0.0F, 0.0F, 0.0F);
/* 351 */     this.GunShellLeftCenter.b(128, 64);
/* 352 */     this.GunShellLeftCenter.i = true;
/* 353 */     setRotation(this.GunShellLeftCenter, 0.0349066F, 0.0F, 0.0F);
/* 354 */     this.GunShellRightCenter = new axx(this, 72, 13);
/* 355 */     this.GunShellRightCenter.a(0.1F, -5.3F, -8.0F, 1, 4, 8);
/* 356 */     this.GunShellRightCenter.a(0.0F, 0.0F, 0.0F);
/* 357 */     this.GunShellRightCenter.b(128, 64);
/* 358 */     this.GunShellRightCenter.i = true;
/* 359 */     setRotation(this.GunShellRightCenter, 0.0349066F, 0.0F, 0.0F);
/* 360 */     this.GunShellRightBumper = new axx(this, 110, 18);
/* 361 */     this.GunShellRightBumper.a(1.5F, -2.7F, -6.6F, 1, 2, 5);
/* 362 */     this.GunShellRightBumper.a(0.0F, 0.0F, 0.0F);
/* 363 */     this.GunShellRightBumper.b(128, 64);
/* 364 */     this.GunShellRightBumper.i = true;
/* 365 */     setRotation(this.GunShellRightBumper, 0.0349066F, 0.0F, 0.0F);
/* 366 */     this.GunShellLeftBumper = new axx(this, 110, 18);
/* 367 */     this.GunShellLeftBumper.a(-2.5F, -2.7F, -6.6F, 1, 2, 5);
/* 368 */     this.GunShellLeftBumper.a(0.0F, 0.0F, 0.0F);
/* 369 */     this.GunShellLeftBumper.b(128, 64);
/* 370 */     this.GunShellLeftBumper.i = true;
/* 371 */     setRotation(this.GunShellLeftBumper, 0.0349066F, 0.0F, 0.0F);
/* 372 */     this.GunDark1 = new axx(this, 72, 57);
/* 373 */     this.GunDark1.a(-2.0F, -3.2F, -6.5F, 4, 1, 6);
/* 374 */     this.GunDark1.a(0.0F, 0.0F, 0.0F);
/* 375 */     this.GunDark1.b(128, 64);
/* 376 */     this.GunDark1.i = true;
/* 377 */     setRotation(this.GunDark1, 0.0F, 0.0F, 0.0F);
/* 378 */     this.GunDark2 = new axx(this, 93, 56);
/* 379 */     this.GunDark2.a(-0.5F, -5.0F, -7.0F, 1, 2, 6);
/* 380 */     this.GunDark2.a(0.0F, 0.0F, 0.0F);
/* 381 */     this.GunDark2.b(128, 64);
/* 382 */     this.GunDark2.i = true;
/* 383 */     setRotation(this.GunDark2, 0.0349066F, 0.0F, 0.0F);
/*     */     
/* 385 */     this.base = new axx[] { this.Base1, this.Base1B, this.Base1F, this.Base1L, this.Base1R, this.Base2, this.Base2F, this.Base2B };
/*     */ 
/*     */ 
/*     */     
/* 389 */     this.pedestal = new axx[] { this.Base3, this.Base3R, this.Base3L, this.Base3B, this.Base3F, this.Base4, this.Base4F, this.Base4B, this.Base4R, this.Base4L, this.Base5, this.Base5T, this.Base5B, this.Base6, this.Base6F, this.Base6B, this.Base6R, this.Base6L, this.Base6T, this.BaseScreen1 };
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 395 */     this.gun = new axx[] { this.GunCoreBackplate, this.GunGrip, this.GunPreMuzzle, this.GunMuzzleTop, this.GunMuzzleBottom, this.GunMuzzleLeft, this.GunMuzzleRight, this.GunUnderShaft, this.GunTopClaw1, this.GunTopClaw2, this.GunTopClaw3, this.GunRightClaw1, this.GunRightClaw2, this.GunRightClaw3, this.GunLeftClaw1, this.GunLeftClaw2, this.GunLeftClaw3, this.GunUnderShellRight, this.GunUnderShellLeft, this.GunShellRight, this.GunShellLeft, this.GunShellLeftCenter, this.GunShellRightCenter, this.GunShellRightBumper, this.GunShellLeftBumper, this.GunDark1, this.GunDark2, this.BaseArmB, this.BaseArmF };
/*     */   }
/*     */   public axx Base3F; public axx Base4; public axx Base4F; public axx Base4B; public axx Base4R; public axx Base4L; public axx Base5; public axx Base5T; public axx Base5B; public axx Base6; public axx Base6F; public axx Base6B; public axx Base6R; public axx Base6L; public axx Base6T; public axx BaseScreen1; public axx BaseArmB; public axx BaseArmF; public axx GunIndicatorLight; public axx GunCore; public axx GunCoreLight; public axx GunCoreCover; public axx GunCoreBackplate; public axx GunGrip; public axx GunPreMuzzle; public axx GunMuzzleTop; public axx GunMuzzleBottom; public axx GunMuzzleLeft; public axx GunMuzzleRight; public axx GunUnderShaft; public axx GunTopClaw1; public axx GunTopClaw2; public axx GunTopClaw3; public axx GunRightClaw1; public axx GunRightClaw2; public axx GunRightClaw3; public axx GunLeftClaw1; public axx GunLeftClaw2; public axx GunLeftClaw3; public axx GunUnderShellRight; public axx GunUnderShellLeft; public axx GunShellRight; public axx GunShellLeft; public axx GunShellLeftCenter;
/*     */   public axx GunShellRightCenter;
/*     */   public axx GunShellRightBumper;
/*     */   public axx GunShellLeftBumper;
/*     */   public axx GunDark1;
/*     */   public axx GunDark2;
/*     */   
/*     */   public void a(lq entity, float f, float f1, float f2, float f3, float f4, float f5) {
/* 405 */     a(f, f1, f2, f3, f4, f5, entity);
/*     */     
/* 407 */     GL11.glEnable(3042);
/* 408 */     GL11.glBlendFunc(770, 771);
/*     */     
/* 410 */     for (axx model : this.base)
/*     */     {
/* 412 */       model.b(f5);
/*     */     }
/*     */     
/* 415 */     GL11.glPushMatrix();
/*     */     
/* 417 */     GL11.glRotatef(180.0F + f3 + (f3 - f4) * this.renderTick, 0.0F, 1.0F, 0.0F);
/*     */     
/* 419 */     EntityPedestal apg = (EntityPedestal)entity;
/* 420 */     float retract = Math.abs(apg.getUseTimer() + (apg.getUseTimer() - apg.prevUseTimer) * this.renderTick) / 60.0F * 22.0F + 1.0F;
/* 421 */     for (int i = 0; i < this.pedestal.length; i++) {
/*     */       
/* 423 */       (this.pedestal[i]).d = retract;
/* 424 */       this.pedestal[i].b(f5);
/*     */     } 
/* 426 */     if (apg.getPortalGun() != null) {
/*     */       
/* 428 */       for (axx model : this.gun)
/*     */       {
/* 430 */         model.b(f5);
/*     */       }
/*     */       
/* 433 */       int renderColour = apg.getColour();
/*     */       
/* 435 */       float ff = (renderColour >> 16 & 0xFF) / 255.0F;
/* 436 */       float ff1 = (renderColour >> 8 & 0xFF) / 255.0F;
/* 437 */       float ff2 = (renderColour & 0xFF) / 255.0F;
/*     */       
/* 439 */       float ff3 = 0.5F;
/* 440 */       float ff10 = ff3 * ff;
/* 441 */       float ff13 = ff3 * ff1;
/* 442 */       float ff16 = ff3 * ff2;
/*     */       
/* 444 */       float ff19 = 1.2F;
/*     */       
/* 446 */       GL11.glColor4f(ff10 * ff19, ff13 * ff19, ff16 * ff19, 0.98F);
/*     */       
/* 448 */       this.GunIndicatorLight.a(f5);
/* 449 */       this.GunCore.a(f5);
/* 450 */       this.GunCoreLight.a(f5);
/*     */       
/* 452 */       GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
/*     */       
/* 454 */       this.GunCoreCover.a(f5);
/*     */     } 
/*     */ 
/*     */     
/* 458 */     GL11.glPopMatrix();
/* 459 */     GL11.glDisable(3042);
/*     */   }
/*     */ 
/*     */   
/*     */   private void setRotation(axx model, float x, float y, float z) {
/* 464 */     model.f = x;
/* 465 */     model.g = y;
/* 466 */     model.h = z;
/*     */   }
/*     */   
/*     */   public void a(float f, float f1, float f2, float f3, float f4, float f5, lq ent) {} }


/* Location:              /mnt/hdd/Downloads/portalgun1.4.5v2.zip!/portalgun/client/model/ModelPedestal.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */