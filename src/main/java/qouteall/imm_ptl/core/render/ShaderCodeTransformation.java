package qouteall.imm_ptl.core.render;

import com.mojang.blaze3d.shaders.Program;
import com.mojang.logging.LogUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import qouteall.imm_ptl.core.IPGlobal;

import java.util.List;
import java.util.Set;

public class ShaderCodeTransformation {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static enum ShaderType {
        vs, fs
    }
    
    private static boolean matches(ShaderType me, Program.Type type) {
        if (type == Program.Type.FRAGMENT) {
            return me == ShaderType.fs;
        }
        else if (type == Program.Type.VERTEX) {
            return me == ShaderType.vs;
        }
        return false;
    }
    
    // snakeyaml does not allow passing generic type
    // so use another wrapper type to make list generic type work
    public static class ConfigsObj {
        public List<Config> configs;
    }
    
    public static class TransformationEntry {
        public String comment;
        public String pattern;
        public String replacement;
    }
    
    public static class Config {
        public String comment;
        public ShaderType type;
        public Set<String> affectedShaders;
        public List<TransformationEntry> transformations;
        public boolean debugOutput;
    }
    
    private static List<Config> configs;
    
    public static void init() {
        if (IPGlobal.enableClippingMechanism) {
            configs = createEmbeddedConfigs();
            LOGGER.info("Loaded Shader Code Transformation");
        }
        else {
            LOGGER.info("Shader Transformation Disabled");
        }
    }

    private static List<Config> createEmbeddedConfigs() {
        String mainPattern = "void ( )*main( )*\\(( )*( )*\\)( )*(\n)*\\{";
        String lastBracePattern = "\\}(?![\\S\\s]*\\})";

        return List.of(
            config(
                ShaderType.vs,
                Set.of(
                    "rendertype_solid",
                    "rendertype_cutout",
                    "rendertype_cutout_mipped",
                    "rendertype_translucent"
                ),
                List.of(entry(
                    mainPattern,
                    """
                    uniform vec4 iportal_ClippingEquation;
                    void main() {
                        gl_ClipDistance[0] = dot(Position.xyz + ChunkOffset, iportal_ClippingEquation.xyz) +
                            iportal_ClippingEquation.w;
                    """
                ))
            ),
            config(
                ShaderType.vs,
                Set.of(
                    "rendertype_entity_solid",
                    "rendertype_entity_cutout",
                    "rendertype_entity_cutout_no_cull",
                    "rendertype_entity_cutout_no_cull_z_offset",
                    "rendertype_item_entity_translucent_cull",
                    "rendertype_entity_translucent_cull",
                    "rendertype_entity_translucent",
                    "rendertype_entity_smooth_cutout",
                    "rendertype_beacon_beam",
                    "rendertype_entity_translucent_emissive",
                    "portal_area",
                    "particle"
                ),
                List.of(entry(
                    mainPattern,
                    """
                    uniform vec4 iportal_ClippingEquation;
                    void main() {
                        gl_ClipDistance[0] = dot(Position.xyz, iportal_ClippingEquation.xyz) +
                            iportal_ClippingEquation.w;
                    """
                ))
            ),
            config(
                ShaderType.vs,
                Set.of(
                    "iris_gbuffers_terrain",
                    "iris_gbuffers_water"
                ),
                List.of(
                    entry(
                        mainPattern,
                        """
                        uniform vec4 iportal_ClippingEquation;
                        void main() {
                        """
                    ),
                    entry(
                        lastBracePattern,
                        """
                        gl_ClipDistance[0] = dot(
                            (iris_ModelViewMatrix * getVertexPosition()).xyz, iportal_ClippingEquation.xyz
                        ) + iportal_ClippingEquation.w;
                        }
                        """
                    )
                )
            ),
            config(
                ShaderType.vs,
                Set.of("sodium:blocks/block_layer_opaque.vsh"),
                List.of(
                    entry(
                        mainPattern,
                        """
                        uniform vec4 iportal_ClippingEquation;
                        void main() {
                        """
                    ),
                    entry(
                        lastBracePattern,
                        """
                        gl_ClipDistance[0] = dot(
                            (u_ModelViewMatrix * vec4(position, 1.0)).xyz, iportal_ClippingEquation.xyz
                        ) + iportal_ClippingEquation.w;
                        }
                        """
                    )
                )
            )
        );
    }

    private static Config config(ShaderType type, Set<String> affectedShaders, List<TransformationEntry> transformations) {
        Config config = new Config();
        config.type = type;
        config.affectedShaders = affectedShaders;
        config.transformations = transformations;
        config.debugOutput = false;
        return config;
    }

    private static TransformationEntry entry(String pattern, String replacement) {
        TransformationEntry entry = new TransformationEntry();
        entry.pattern = pattern;
        entry.replacement = replacement.stripTrailing();
        return entry;
    }
    
    public static String transform(Program.Type type, String shaderId, String inputCode) {
        if (configs == null) {
            LOGGER.info("Shader Transform Skipping {}", shaderId);
            return inputCode;
        }
        
        Config selected = getConfig(type, shaderId);
        
        if (selected == null) {
            return inputCode;
        }
        
        String result = inputCode;
        
        for (TransformationEntry entry : selected.transformations) {
            String replacement = String.join("\n", entry.replacement);
            result = result.replaceAll(entry.pattern, replacement);
        }
        
        if (selected.debugOutput) {
            LOGGER.info("Shader Transformed {}\n{}", shaderId, result);
        }
        
        return result;
    }
    
    @Nullable
    private static Config getConfig(Program.Type type, String shaderId) {
        return configs.stream().filter(
            config -> matches(config.type, type) &&
                config.affectedShaders.contains(shaderId)
        ).findFirst().orElse(null);
    }
    
    public static boolean shouldAddUniform(String shaderName) {
        if (configs == null) {
            LOGGER.info("Shader Transform Skipping {} in shouldAddUniform", shaderName);
            return false;
        }
        
        return configs.stream().anyMatch(config -> config.affectedShaders.contains(shaderName));
    }
}
