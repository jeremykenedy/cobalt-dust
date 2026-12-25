precision mediump float;
varying vec2 uv;
varying vec3 color,shape;
varying float phase;
void main(){
    if(shape.x<0.){
        vec2 p=uv-vec2(.38*cos(phase),1.28);
        float u=p.x/(.22-p.y);
        float light=.72+.18*sin(u*16.+phase)+.06*cos(u*47.-phase)+.04*sin(u*105.+phase);
        float shafts=light/(.55+dot(p,p)*2.3);
        float mist=.061/(.52+abs(uv.y-.24*sin(3.*uv.x+phase)));
        gl_FragColor=vec4(color*(shafts+mist)+vec3(.002,.003,.019),1.);
        return;
    }
    float r2=dot(uv,uv);
    float rim=1.-smoothstep(.0,.21,abs(r2-.71));
    float lens=(.43+.28*r2+.52*rim)*(1.-smoothstep(.58,1.,r2));
    float core=max(0.,1.-r2);
    float spark=core*core*(.13+1.5/(1.+85.*r2));
    float beam=.58*shape.z*max(0.,1.-abs(uv.x)/(1.+3.*shape.z))/(1.+900.*uv.y*uv.y);
    vec3 rgb=color*(mix(spark,lens,shape.x)+beam);
    gl_FragColor=vec4(rgb,1.);
}
