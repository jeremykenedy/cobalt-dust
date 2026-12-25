attribute vec3 path,data;
uniform vec2 resolution;
uniform float focus, flares, palette, brightness, t;
varying mediump vec2 uv;
varying mediump vec3 color, shape;
varying mediump float phase;
void main(){
    vec2 aspect=vec2(resolution.y/resolution.x,1.);
    float seed=data.z;
    uv=data.xy;
    phase=mod(.16*t,6.283185);
    vec3 base=vec3(.084,.39,1.);
    vec3 hot=vec3(.53,.93,1.);
    if(palette>.5){base=vec3(.98,.29,.053);hot=vec3(1.,.81,.39);}
    if(palette>1.5){base=vec3(.36,.12,1.);hot=vec3(1.,.44,.82);}
    if(seed<0.){
        color=brightness*base;
        shape=vec3(-1.);
        gl_Position=vec4(data.xy,0.,1.);
        return;
    }
    float theta=seed*348.;
    float depth=fract(path.z+t*(.009+.016*seed));
    float fade=smoothstep(.0,.125,depth)*(1.-smoothstep(.82,1.,depth));
    float speed=.009+.009*sin(theta);
    vec2 xy=fract(path.xy+vec2(t*.008,t*speed)+.021*vec2(sin(theta+t*.34),cos(1.1*theta-t*.21)));
    vec2 center=(xy-.5)*2.7;
    center.x+=.12*sin(center.y*3.+.23*t+theta);
    float defocus=abs(depth-mix(.28,.62,focus));
    float blur=smoothstep(.012,.21,defocus);
    float large=smoothstep(.86,1.,seed);
    float radius=.004+.011*seed+large*.036;
    radius+=blur*defocus*(.042+large*.415);
    radius*=.62+depth;
    float star=flares*large*large*(1.-blur);
    uv.x*=1.+star*3.;
    gl_Position=vec4(center+aspect*radius*uv,0.,1.);
    shape=vec3(blur,large,star);
    float flicker=.76+.24*cos(theta+t*(.58+.9*seed));
    float intensity=mix(.5+2.*large,.042+large*.041,blur)*fade*flicker;
    color=mix(base,hot,fract(theta))*intensity*brightness;
}
