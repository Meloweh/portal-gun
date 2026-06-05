#version 150

in vec2 texCoord0;
in vec4 vertexColor;
in float portalTime;

out vec4 fragColor;

#define PI 3.1415926535897932384626433832795

float rand(vec2 c) {
    return fract(sin(dot(c.xy, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = rand(i);
    float b = rand(i + vec2(1.0, 0.0));
    float c = rand(i + vec2(0.0, 1.0));
    float d = rand(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 5; i++) {
        value += amplitude * noise(p);
        p *= 2.0;
        amplitude *= 0.5;
    }
    return value;
}

void main() {
    vec2 coord = texCoord0;
    vec2 centered = coord - vec2(0.5);
    float dist = length(centered);
    if (dist > 0.53) {
        discard;
    }

    float time = portalTime / 20.0;
    float swirlAngle = dist * 16.0 - time * 0.65;
    float cs = cos(swirlAngle);
    float sn = sin(swirlAngle);
    vec2 swirl = vec2(centered.x * cs - centered.y * sn, centered.x * sn + centered.y * cs);

    vec3 portalColor = max(vertexColor.rgb, vec3(0.02));
    float slowNoise = fbm(swirl * 8.0 + vec2(time * 0.18, -time * 0.11));
    float fastNoise = fbm(swirl * 22.0 + vec2(-time * 0.65, time * 0.42));

    float innerMask = 1.0 - smoothstep(0.00, 0.34, dist);
    float innerGlow = innerMask * (0.18 + 0.36 * slowNoise);

    float innerRing = smoothstep(0.24, 0.32, dist) * (1.0 - smoothstep(0.35, 0.42, dist));
    innerRing *= 0.75 + fastNoise * 0.85;

    float outerRing = smoothstep(0.34, 0.43, dist) * (1.0 - smoothstep(0.48, 0.53, dist));
    outerRing *= 0.55 + slowNoise * 0.95;

    float shadow = smoothstep(0.31, 0.38, dist) * (1.0 - smoothstep(0.42, 0.50, dist));
    vec3 color = vec3(0.0, 0.0, 0.035) * innerMask;
    color += portalColor * innerGlow;
    color += portalColor * innerRing * 1.65;
    color += portalColor * outerRing * 1.35;
    color *= 1.0 - shadow * 0.28;

    float alpha = clamp(innerMask * 0.65 + innerRing + outerRing, 0.0, 1.0) * vertexColor.a;
    if (alpha < 0.02) {
        discard;
    }
    fragColor = vec4(color, alpha);
}
