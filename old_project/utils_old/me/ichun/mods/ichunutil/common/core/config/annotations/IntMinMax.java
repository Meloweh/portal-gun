package me.ichun.mods.ichunutil.common.core.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
public @interface IntMinMax {
  int min() default -2147483648;
  
  int max() default 2147483647;
  
  int nestedMin() default -2147483648;
  
  int nestedMax() default 2147483647;
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/core/config/annotations/IntMinMax.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */