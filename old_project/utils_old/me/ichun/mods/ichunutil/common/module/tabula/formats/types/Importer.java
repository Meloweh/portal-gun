package me.ichun.mods.ichunutil.common.module.tabula.formats.types;

import java.io.File;
import me.ichun.mods.ichunutil.common.module.tabula.project.ProjectInfo;

public abstract class Importer {
  public abstract ProjectInfo createProjectInfo(File paramFile);
  
  public abstract int getProjectVersion();
}


/* Location:              /mnt/hdd/Downloads/iChunUtil-1.12.2-7.2.2.jar!/me/ichun/mods/ichunutil/common/module/tabula/formats/types/Importer.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */