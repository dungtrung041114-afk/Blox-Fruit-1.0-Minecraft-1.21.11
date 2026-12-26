# Draws the fruit item models. Run from the project root.
import json,math,random
from PIL import Image,ImageDraw
A='src/main/resources/assets/dondevilfruits/'
m=math
def H(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))
LV=[.66,.84,1.0,1.17]
# ---- shapes: f(x,y,z) -> bool, x/z centred, y 0..16
def ell(cx,cy,cz,a,b,c,p=2): return lambda x,y,z: abs((x-cx)/a)**p+abs((y-cy)/b)**p+abs((z-cz)/c)**p<=1
def ball(cx,cy,cz,r): return ell(cx,cy,cz,r,r,r)
def cap(p,q,r0,r1=None):
    r1=r0 if r1 is None else r1
    d=[q[i]-p[i] for i in range(3)]; L=sum(v*v for v in d) or 1
    def f(x,y,z):
        w=(x-p[0],y-p[1],z-p[2]); t=max(0,min(1,sum(w[i]*d[i] for i in range(3))/L))
        return m.dist(w,[d[i]*t for i in range(3)])<=r0+(r1-r0)*t
    return f
def any_(*fs): return lambda x,y,z: any(f(x,y,z) for f in fs)
def pear(x,y,z): return ball(0,5.5,0,5)(x,y,z) or cap((0,6,0),(0,11,0),4.2,2.4)(x,y,z)
def drop(x,y,z): return ball(0,5.5,0,4.8)(x,y,z) or cap((0,6,0),(1.2,13.5,0),4,.4)(x,y,z)
def gourd(x,y,z): return ball(0,4.8,0,4.6)(x,y,z) or ball(0,10.3,0,3.1)(x,y,z)
def heart(x,y,z):
    X,Y,Z=x/5.6,(y-7)/5.4,z/3.9
    return (X*X+Z*Z+Y*Y-1)**3-(X*X)*(Y**3)-.1*Z*Z*Y**3<=0
def cluster(n,R,r,cy=7,seed=1):
    pts=[]
    for i in range(n):
        v=1-2*(i+.5)/n; a=i*2.39996; s=m.sqrt(1-v*v)
        pts.append(ball(R*s*m.cos(a),cy+R*v,R*s*m.sin(a),r))
    return any_(ball(0,cy,0,R),*pts)
def ribbed(cy,a,b,n=8,d=.09):
    def f(x,y,z):
        k=1+d*abs(m.sin(m.atan2(z,x)*n/2))
        return (x*x+z*z)/(a*k)**2+((y-cy)/b)**2<=1
    return f
def ring(cy,R,r,tilt=0): return lambda x,y,z: (m.hypot(x,z)-R)**2+(y-cy-x*tilt)**2<=r*r
def around(n,f): return any_(*[f(m.cos(2*m.pi*i/n+.4),m.sin(2*m.pi*i/n+.4),i) for i in range(n)])
def studs(cy,R,n,length,r=1.1,tip=.25):
    fs=[]
    for i in range(n):
        v=1-2*(i+.5)/n; a=i*2.39996; s=m.sqrt(1-v*v); u=(s*m.cos(a),v,s*m.sin(a))
        if v>.85: continue
        fs.append(cap((u[0]*R,cy+u[1]*R,u[2]*R),(u[0]*(R+length),cy+u[1]*(R+length),u[2]*(R+length)),r,tip))
    return any_(*fs)
def both(f): return any_(*[f(-1),f(1)])
def wings(y,lift): return both(lambda s: any_(*[cap((s*4,y-i,0),(s*(9.5-i),y+lift-i*2.1,-.5),1,.45) for i in range(3)]))
def horns(y,x,tx,ty): return both(lambda s: any_(cap((s*x,y,0),(s*tx,ty,0),1.2,.7),cap((s*tx,ty,0),(s*(tx-1),ty+2,0),.7,.3)))
def ears(y,x,h): return both(lambda s: cap((s*x,y,0),(s*(x+1),y+h,0),1.7,.25))
def eyes(y,z,x=2): return lambda X,Y,Z: any(ell(s*x,y,v*z,1.1,.6,1.1)(X,Y,Z) for s in (-1,1) for v in (-1,1))
def fangs(y,z): return any_(*[cap((s*1.6,y,v*z),(s*1.4,y-2.4,v*z),.7,.2) for s in (-1,1) for v in (-1,1)])
# ---- surface patterns: f(x,y,z) -> True where the second colour goes
SEEDS=[]
for i in range(11):
    v=1-2*(i+.5)/11; r=m.sqrt(1-v*v); SEEDS.append((r*m.cos(i*2.39996+.5),v,r*m.sin(i*2.39996+.5)))
def swirls(x,y,z):
    v=(x,y-6.5,z); L=m.sqrt(sum(a*a for a in v)) or 1; u=[a/L for a in v]
    n,q=max(enumerate(SEEDS),key=lambda t:sum(t[1][i]*u[i] for i in range(3)))
    ang=m.acos(max(-1,min(1,sum(q[i]*u[i] for i in range(3)))))
    e=(-q[2],0,q[0]); el=m.hypot(*e) or 1; e=[a/el for a in e]
    g=(q[1]*e[2]-q[2]*e[1],q[2]*e[0]-q[0]*e[2],q[0]*e[1]-q[1]*e[0])
    th=m.atan2(sum(u[i]*g[i] for i in range(3)),sum(u[i]*e[i] for i in range(3)))
    return ang<.09 or (ang<.5 and m.sin((-1 if n%2 else 1)*th-ang*13)>.4)
def stripes(x,y,z): return m.sin(y*1.7+m.sin(m.atan2(z,x)*3)*1.6)>.6
def tiger(x,y,z): return m.sin(m.atan2(z,x)*9+m.sin(y*1.3)*1.8)>.62 and abs(y-7)<4.5
def scales(x,y,z):
    a=m.atan2(z,x)*5; row=m.floor(y/1.6); return m.hypot(((a+row*.5)%1)-.5,(y/1.6-row)-.5)>.52
def cracks(x,y,z): return abs(m.sin(x*.9+m.sin(y*1.1)*1.7)+m.sin(z*.9+m.sin(x*.8)*1.5))<.22
def spots(x,y,z): return m.sin(x*1.5)*m.sin(y*1.5+1)*m.sin(z*1.5+2)>.33
def zigzag(x,y,z):
    a=m.atan2(z,x)*8/m.pi; t=abs((a%2)-1); return abs((y-7)-(t*3-1.5))<.55 or abs((y-3.5)-(t*2-1))<.4
def waves(x,y,z): return m.sin(m.hypot(x,y-7)*2.3)>.65
def lattice(x,y,z):
    a=m.atan2(z,x)*4; return min(abs(m.sin((a+y)*.9)),abs(m.sin((a-y)*.9)))<.25
def spiral(x,y,z): return m.sin(m.atan2(z,x)*3+y*1.0)>.7
def bands(x,y,z): return abs(y-5)<.6 or abs(y-9)<.6
# ---- real-fruit silhouettes
def apple(x,y,z):
    r=m.hypot(x,z); return (r/5.9)**2.3+abs((y-6.3)/5.4)**2.3<=1 and not (y>10.3+r*.55) and not (y<2-r*.6)
orange=ell(0,6.5,0,5.6,5.5,5.6)
def pearf(x,y,z): return ball(0,5,0,5.2)(x,y,z) or cap((0,6,0),(0,11,0),3.9,2.2)(x,y,z)
melon=ribbed(6.5,5.5,5.5,10,.08)
pumpkin=ribbed(5.8,5.9,4.6,8,.16)
grapes=cluster(16,3.5,2.3,6.2,4)
berry=cluster(34,4.6,1.25,6.5,2)
def lemon(x,y,z): return ell(0,6.8,0,4.7,5.8,4.7)(x,y,z) or cap((0,1.6,0),(0,.3,0),1.6,.7)(x,y,z)
def banana(x,y,z): return any_(cap((-6,9.5,0),(-3,4,0),1.6,3.2),cap((-3,4,0),(1,2.8,0),3.2,3.6),cap((1,2.8,0),(4.5,5.5,0),3.6,2.8),cap((4.5,5.5,0),(5,11,0),2.8,1.4))(x,y,z)
def strawberry(x,y,z): return cap((0,1.2,0),(0,8,0),1.2,5.6)(x,y,z) and y<11
def gourdf(x,y,z): return ball(0,4.4,0,4.8)(x,y,z) or ball(0,10,0,3.2)(x,y,z)
def mango(x,y,z): return ell((y-6.5)*.28,6.5,0,5,5.9,4.3)(x,y,z)
def starfruit(x,y,z):
    k=.72+.34*max(0,m.cos(m.atan2(z,x)*5))**1.5
    return (x*x+z*z)/(5.9*k)**2+((y-6.5)/5.9)**2<=1
def figf(x,y,z): return ball(0,4.8,0,5)(x,y,z) or cap((0,6,0),(0,12,0),3.8,.9)(x,y,z)
def chili(x,y,z): return any_(cap((0,10,0),(0,5.5,0),3.9,3.4),cap((0,5.5,0),(2.5,2.3,0),3.4,2),cap((2.5,2.3,0),(6,1.8,0),2,.5))(x,y,z)
def cherry(x,y,z): return ball(-3.2,4.4,0,3.9)(x,y,z) or ball(3.2,5.6,0,3.9)(x,y,z) or cap((-3,7,0),(0,11.5,0),.8)(x,y,z) or cap((3,8,0),(0,11.5,0),.8)(x,y,z)
peach=heart
def leaves(y,n,l,rise): return around(n,lambda c,s,i:cap((c*1.2,y,s*1.2),(c*l,y+rise-i%2*1.2,s*l),1.1,.25))
def pineapple(x,y,z): return ell(0,6,0,4.8,5.6,4.8,2.4)(x,y,z)
def bumps(cy,R,n,r): return studs(cy,R,n,.9,r,r*.6)
# id: skin colour, curl colour, leaf colour, silhouette, natural part (leaves, scales) or None
L='5f9e32'
F={
'rocket':('d8343c','8f1420',L,chili,None),'spin':('2bb5a0','0f6b62',L,melon,None),'blade':('9aa6b4','4f5a6b',L,starfruit,None),
'spring':('f0902a','a34e0c',L,pumpkin,None),'bomb':('39424f','12161e',L,orange,None),'spike':('a8734a','5c3820',L,pineapple,leaves(11,6,4.5,4)),
'diamond':('5cc6ea','1f7ca8',L,starfruit,leaves(12,4,3.5,.5)),'rubber':('e5604c','8e2a22',L,mango,None),'ghost':('d7ddef','8289bd',L,pearf,None),
'quake':('dfe5ec','7b8a9c',L,apple,None),'love':('f56aa0','b02766',L,peach,leaves(10,2,5,1)),'creation':('e7bd38','1f8a58',L,lemon,None),
'spider':('e3e6ea','59606e',L,berry,None),'sound':('3d8fe0','1b4a90',L,banana,None),'portal':('6a35a8','35d0f0',L,apple,None),
'pain':('b93a3a','6b1414',L,cherry,None),'gravity':('5d3a8e','2a1650',L,pumpkin,None),'shadow':('2e2a45','7c56b0',L,figf,None),
'venom':('7d3aa0','6fd43a',L,grapes,leaves(10.5,3,6,1)),'spirit':('63cfbc','1d8a7c',L,lemon,None),'magnet':('c63a46','d8dee8',L,gourdf,None),
'control':('3a78bc','f29a8c',L,orange,leaves(11.3,3,4.5,1)),'smoke':('a3abb6','666f7c',L,gourdf,None),'flame':('f0631c','a81c08',L,pearf,None),
'ice':('a9dcf5','ffffff',L,melon,None),'sand':('dcb066','94692f',L,melon,leaves(11.2,2,5.5,1.5)),'dark':('35204d','120a1c',L,berry,None),
'light':('f8e05a','c29a10',L,banana,None),'magma':('5a3830','ff7a1a','ff9a2e',orange,bumps(6.5,5.2,18,1.2)),'lightning':('55b4ee','ffe93a',L,lemon,None),
'blizzard':('cfe8fa','4f93cc',L,strawberry,leaves(10.8,6,5.5,.3)),'dough':('f2dcae','b98a4c',L,pumpkin,None),'gas':('93d9cc','37807c',L,figf,None),
'eagle':('a06c44','f3e2c2',L,mango,leaves(11.8,2,5,1.5)),'buddha':('efc02c','9c6c06',L,pearf,leaves(12,2,5.5,1)),'phoenix':('2f86dc','ffcf45',L,figf,leaves(10,5,5.5,3)),
'mammoth':('7e5a40','d3ac7c',L,apple,None),'trex':('5c9632','2b5214','9bd14a',mango,studs(6.5,4.6,14,2.2,1.4,.3)),
'tiger':('f28a18','3a1c0c',L,orange,leaves(11.4,4,4,1.2)),'yeti':('e6f3fa','63aede',L,grapes,None),
'kitsune':('2460d8','9ef2ff','37c8f0',apple,leaves(9.8,5,6.5,3.5)),'dragon':('c22f56','f8c53c','7fbf3a',orange,studs(6.5,4.6,16,3,1.6,.25)),
}
STEM=[H('3f6b2a'),H('8db842')]
def stem_voxels(top,bx=0.0):
    """Curled devil-fruit vine: short neck, then a tightening spiral."""
    pts=[(bx,top-.6+t*.35,0) for t in range(7)]
    y0=top+1.5; R=2.3; cx,cy=bx+R,y0
    for t in range(40):
        u=t/39; a=m.pi-u*m.pi*2.6; r=R*(1-.75*u)
        pts.append((cx+r*m.cos(a),cy+r*m.sin(a),0))
    out={}
    for n,p in enumerate(pts):
        rad=max(.45,.95-n*.012); c=1 if (n//4)%2 else 0
        for i in range(int(m.floor((p[0]+8-rad)*2)),int(m.ceil((p[0]+8+rad)*2))):
            for j in range(int(m.floor((p[1]-rad)*2)),int(m.ceil((p[1]+rad)*2))):
                for k in range(int(m.floor((8-rad)*2)),int(m.ceil((8+rad)*2))):
                    if m.dist(((i+.5)/2-8,(j+.5)/2,(k+.5)/2-8),p)<=rad: out[(i,j,k)]=c
    return out
DIR={'west':(-1,0,0),'east':(1,0,0),'down':(0,-1,0),'up':(0,1,0),'north':(0,0,-1),'south':(0,0,1)}
def mesh(S):
    ex={p:[f for f,v in DIR.items() if (p[0]+v[0],p[1]+v[1],p[2]+v[2]) not in S] for p in S}
    todo={p for p in S if ex[p]}; els=[]
    for p in sorted(todo):
        if p not in todo: continue
        size=[1,1,1]
        for ax in (0,2,1):
            while True:
                rg=[range(p[a],p[a]+size[a]) if a!=ax else [p[a]+size[a]] for a in range(3)]
                if all((x,y,z) in todo and S[(x,y,z)]==S[p] for x in rg[0] for y in rg[1] for z in rg[2]): size[ax]+=1
                else: break
        cells=[(x,y,z) for x in range(p[0],p[0]+size[0]) for y in range(p[1],p[1]+size[1]) for z in range(p[2],p[2]+size[2])]
        todo-=set(cells); c,s=S[p]; uv=[c*2+.25,s*2+.25,c*2+1.75,s*2+1.75]
        els.append({"from":[v/2 for v in p],"to":[(p[a]+size[a])/2 for a in range(3)],"faces":{f:{"uv":uv,"texture":"#t"} for f in sorted(set().union(*(ex[q] for q in cells)))}})
    return els,ex
def paint(tex,col,rgb):
    for s,k in enumerate(LV):
        for i in range(4):
            for j in range(4): tex.putpixel((col*4+i,s*4+j),tuple(min(255,int(v*k)) for v in rgb)+(255,))
LV=[.55,.68,.8,.9,1.0,1.1,1.22,1.4]
LIGHT=[v/m.sqrt(.3**2+.8**2+.55**2) for v in (.3,.8,.55)]
def shade(x,y,z):
    v=(x,y-6.5,z); L=m.sqrt(sum(a*a for a in v)) or 1
    d=sum(v[i]*LIGHT[i] for i in range(3))/L
    return 7 if d>.985 else max(0,min(6,int((d+1)*3.1+.3)))
order="rocket spin blade spring bomb spike diamond rubber ghost quake love creation spider sound portal pain gravity shadow venom spirit magnet control smoke flame ice sand dark light magma lightning blizzard dough gas eagle buddha phoenix mammoth trex tiger yeti kitsune dragon".split()
assert sorted(order)==sorted(F)
sheet=Image.new('RGB',(6*280,7*300),(40,44,52)); d=ImageDraw.Draw(sheet); counts=[]
for n,name in enumerate(order):
    main,sec,third,body,feat=F[name]; cols=[H(main),H(sec),H(third),*STEM]
    V={}
    for i in range(-4,36):
        for j in range(-6,36):
            for k in range(-4,36):
                x,y,z=(i+.5)/2-8,(j+.5)/2,(k+.5)/2-8
                if body(x,y,z): V[(i,j,k)]=1 if swirls(x,y,z) else 0
                elif feat and feat(x,y,z): V[(i,j,k)]=2
    top=max([j for (i,j,k),c in V.items() if 14<=i<=17 and 14<=k<=17 and c<2])/2+.5
    for p,c in stem_voxels(top).items(): V[p]=3+c
    S={p:(c,shade((p[0]+.5)/2-8,(p[1]+.5)/2,(p[2]+.5)/2-8)) for p,c in V.items()}
    els,ex=mesh(S); counts.append(len(els))
    tex=Image.new('RGBA',(32,32),(0,0,0,0))
    for c,col in enumerate(cols):
        for s,k in enumerate(LV):
            rgb=tuple(min(255,int(v*k+max(0,k-1)*90)) for v in col)
            for i in range(4):
                for j in range(4): tex.putpixel((c*4+i,s*4+j),rgb+(255,))
    tex.save(A+f'textures/item/{name}.png')
    path=A+f'models/item/{name}.json'; model=json.load(open(path)); model['elements']=els
    json.dump(model,open(path,'w'),separators=(',',':'))
    ox,oy=n%6*280+140,n//6*300+165
    pr=lambda x,y,z:(ox+(x-z)*.866*4.8,oy+(x+z-32)*.5*4.8-(y-14)*5.5)
    for q in sorted(S,key=lambda q:(sum(q),q)):
        x,y,z=q; c,s=S[q]; rgb=tex.getpixel((c*4,s*4))[:3]
        for f,pts,k in (('up',[(x,y+1,z),(x+1,y+1,z),(x+1,y+1,z+1),(x,y+1,z+1)],1.05),('south',[(x,y,z+1),(x+1,y,z+1),(x+1,y+1,z+1),(x,y+1,z+1)],.92),('east',[(x+1,y,z),(x+1,y,z+1),(x+1,y+1,z+1),(x+1,y+1,z)],.8)):
            if f in ex[q]: d.polygon([pr(*v) for v in pts],fill=tuple(min(255,int(t*k)) for t in rgb))
    d.text((ox-25,oy+125),name,fill=(255,255,255))
sheet.save('/mnt/user-data/outputs/models-preview-v4.png')
print('elements',min(counts),max(counts))
