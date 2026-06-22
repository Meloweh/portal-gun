#version 150

in vec2 texCoord0;
in vec4 vertexColor;
in float itemTime;

out vec4 fragColor;

#define PI 3.1415926535897932384626433832795

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float ring(float r, float center, float width) {
    return exp(-pow((r - center) / width, 2.0));
}

void main() {
    vec2 uv = texCoord0;
    vec2 p = (uv - vec2(0.5)) * 2.0;
    float r = length(p);
    if (r > 1.0) {
        discard;
    }

    float time = itemTime * 0.045;
    float angle = atan(p.y, p.x);
    float swirl = angle + time * 0.9 + 1.65 / max(r, 0.11);
    float turbulence = noise(vec2(cos(swirl), sin(swirl)) * 6.0 + vec2(time * 0.35, -time * 0.21));

    float horizon = smoothstep(0.245, 0.205, r);
    float photonRing = ring(r, 0.285 + turbulence * 0.012, 0.025);
    float diskMask = ring(r, 0.49, 0.125);
    float diskPlane = exp(-pow((p.y + sin(swirl * 2.0) * 0.035) / 0.23, 2.0));
    float frontBoost = smoothstep(-0.8, 0.35, -p.y);
    float accretion = diskMask * diskPlane * (0.45 + turbulence * 0.85) * (0.65 + frontBoost * 0.65);
    float outerHalo = ring(r, 0.73, 0.18) * (0.18 + turbulence * 0.25);
    float blueLens = ring(r, 0.34, 0.055) * (0.25 + noise(p * 8.0 - time) * 0.45);

    vec3 hot = mix(vec3(1.0, 0.27, 0.04), vec3(1.0, 0.82, 0.32), turbulence);
    vec3 lens = vec3(0.16, 0.52, 1.0);
    vec3 color = vec3(0.0);
    color += hot * accretion;
    color += lens * blueLens;
    color += vec3(0.32, 0.64, 1.0) * outerHalo;
    color += vec3(1.0, 0.92, 0.68) * photonRing;

    float alpha = max(max(accretion, blueLens), max(outerHalo, photonRing));
    alpha = max(alpha, horizon);
    color = mix(color, vec3(0.0), horizon);

    if (alpha < 0.01) {
        discard;
    }
    fragColor = vec4(color * vertexColor.rgb, clamp(alpha * vertexColor.a, 0.0, 1.0));
}
