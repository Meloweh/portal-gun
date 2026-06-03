package me.ichun.mods.ichunutil.common.core.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.minecraftforge.fml.relauncher.Side;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
public @interface ConfigProp {
  boolean changeable() default true;
  
  boolean useSession() default false;
  
  boolean hidden() default false;
  
  String category() default "general";
  
  String comment() default "undefined";
  
  String nameOverride() default "";
  
  String module() default "";
  
  Side side() default Side.SERVER;
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/annotations/ConfigProp.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */