#version 150

uniform sampler2D DepthSampler;
uniform float SourceX;
uniform float SourceY;
uniform float SourceWidth;
uniform float SourceHeight;
uniform float TextureWidth;
uniform float TextureHeight;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 sourceUv = vec2(
        (SourceX + texCoord.x * SourceWidth) / TextureWidth,
        (SourceY + texCoord.y * SourceHeight) / TextureHeight
    );
    gl_FragDepth = texture(DepthSampler, sourceUv).r;
    fragColor = vec4(0.0);
}
