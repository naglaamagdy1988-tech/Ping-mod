package com.example.pingmod.client;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
 private final Screen parent;
 private int x,y,w,h,row,gap,doneY,contentW,descX,descW;
 private boolean blockOpen,particlesOpen,modsOpen;
 private float blockAnim,particleAnim,modsAnim;
 private int selected;
 private Button blockButton,particleButton,modsButton,doneButton;
 private final List<Button> controls=new ArrayList<>();
 public CoveredBlocksScreen(Screen parent){super(Component.translatable("options.pingmod.menuTitle"));this.parent=parent;}
 private void layout(){
  int m=Math.max(8,Math.min(22,width/32)); w=Math.min(900,width-m*2); h=Math.min(550,height-m*2);
  x=(width-w)/2; y=(height-h)/2; row=Math.max(20,Math.min(28,h/17)); gap=5;
  contentW=Math.max(1,w*58/100-36); descX=x+w*62/100; descW=Math.max(1,x+w-descX-18); doneY=y+h-row-14;
 }
 @Override protected void init(){
  layout();
  blockButton=header(b->blockOpen=!blockOpen); particleButton=header(b->particlesOpen=!particlesOpen); modsButton=header(b->modsOpen=!modsOpen);
  addRenderableWidget(blockButton);addRenderableWidget(particleButton);addRenderableWidget(modsButton);
  controls.clear();
  for(int i=0;i<5;i++){final int n=i;Button b=Button.builder(Component.empty(),v->{selected=n;setValue(n,!getValue(n));v.setMessage(label(n));}).bounds(x+18,y+90,contentW,row).build();b.setAlpha(0);b.active=false;controls.add(b);addRenderableWidget(b);}
  doneButton=Button.builder(Component.translatable("gui.done"),b->Minecraft.getInstance().gui.setScreen(parent)).bounds(x+18,doneY,contentW,row).build();doneButton.setAlpha(0);addRenderableWidget(doneButton);
 }
 private Button header(Button.OnPress action){Button b=Button.builder(Component.empty(),action).bounds(x+18,y+45,contentW,row+7).build();b.setAlpha(0);return b;}
 @Override public void tick(){super.tick();blockAnim=step(blockAnim,blockOpen);particleAnim=step(particleAnim,particlesOpen);modsAnim=step(modsAnim,modsOpen);}
 private static float step(float v,boolean open){float d=(open?1:0)-v;return Math.abs(d)<.018f?(open?1:0):v+d*.30f;}
 private boolean getValue(int i){return switch(i){case 0->VisibilityConfig.isSectionRenderCacheEnabled();case 1->VisibilityConfig.isSixFaceBlockCheckEnabled();case 2->VisibilityConfig.isBlockEntityCullingEnabled();case 3->VisibilityConfig.isMobOcclusionEnabled();default->ParticleCullingConfig.isEnabled();};}
 private void setValue(int i,boolean v){switch(i){case 0->VisibilityConfig.setSectionRenderCacheEnabled(v);case 1->VisibilityConfig.setSixFaceBlockCheckEnabled(v);case 2->VisibilityConfig.setBlockEntityCullingEnabled(v);case 3->VisibilityConfig.setMobOcclusionEnabled(v);default->ParticleCullingConfig.setEnabled(v);}}
 private Component label(int i){String k=switch(i){case 0->"options.pingmod.sectionRenderCache";case 1->"options.pingmod.sixFaceBlockCheck";case 2->"options.pingmod.blockEntityCulling";case 3->"options.pingmod.mobOcclusion";default->"options.pingmod.particleCulling";};return Component.translatable(k+(getValue(i)?".on":".off"));}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float pt){
  layout();int bx=x+18, bw=contentW, headH=row+7;
  int by=y+42, py=by+headH+gap+(int)(4*(row+gap)*blockAnim), myy=py+headH+gap+(int)((row+gap)*particleAnim);
  position(blockButton,bx,by,bw,headH);position(particleButton,bx,py,bw,headH);position(modsButton,bx,myy,bw,headH);
  int[] yy={by+headH+gap,by+headH+gap+row+gap,by+headH+gap+2*(row+gap),by+headH+gap+3*(row+gap),py+headH+gap};
  for(int i=0;i<5;i++){Button b=controls.get(i);position(b,bx,yy[i],bw,row);b.setMessage(label(i));b.active=i<4?blockAnim>.97f:particleAnim>.97f;}
  position(doneButton,bx,doneY,bw,row);
  rounded(g,x,y,w,h,0xD0181818);rounded(g,descX,y+12,descW,h-24,0xE0101010);
  super.extractRenderState(g,mx,my,pt);
  g.centeredText(font,Component.literal("PING MOD SETTINGS"),x+w/2,y+16,0xFFFF5555);
  drawHeader(g,"BLOCK",bx,by,bw,headH,blockAnim,mx,my);
  drawHeader(g,"PARTICLES",bx,py,bw,headH,particleAnim,mx,my);
  drawHeader(g,"MODS",bx,myy,bw,headH,modsAnim,mx,my);
  for(int i=0;i<4;i++)drawSetting(g,bx,yy[i],bw,row,i,blockAnim,mx,my);
  drawSetting(g,bx,yy[4],bw,row,4,particleAnim,mx,my);
  String[] names={"Chunk Performance","Memory Fix","Game Optimization","Extra Culling"};
  if(modsAnim>.01f)for(int i=0;i<4;i++){int sy=myy+headH+gap+(int)(i*(row+gap)*modsAnim);rounded(g,bx,sy,bw,row,alpha(0xFF303030,modsAnim));g.centeredText(font,Component.literal(names[i]+"  ·  Coming soon"),bx+bw/2,sy+(row-8)/2,alpha(0xFFFFFFFF,modsAnim));}
  rounded(g,bx,doneY,bw,row,0xFF303030);g.centeredText(font,Component.translatable("gui.done"),bx+bw/2,doneY+(row-8)/2,0xFFFFFFFF);
  g.centeredText(font,Component.literal("DESCRIPTION"),descX+descW/2,y+34,0xFFFF6666);
  String[] desc={"Caches block states during chunk-section compilation.","Checks all six neighboring faces before skipping a block.","Controls culling of covered block entities.","Controls mob occlusion while preserving spectator visibility.","Culls supported distant particles while simulation continues."};
  String d=selected<desc.length?desc[selected]:"Choose a setting to see its description.";int ty=y+66;
  for(net.minecraft.util.FormattedCharSequence line:font.split(Component.literal(d),descW-24)){g.centeredText(font,line,descX+descW/2,ty,0xFFEAEAEA);ty+=font.lineHeight+4;}
 }
 private void position(Button b,int px,int py,int pw,int ph){b.setX(px);b.setY(py);b.setWidth(pw);b.setHeight(ph);}
 private void drawHeader(GuiGraphicsExtractor g,String name,int px,int py,int pw,int ph,float a,int mx,int my){rounded(g,px,py,pw,ph,inside(mx,my,px,py,pw,ph)?0xFFFF5555:0xFFDA2929);g.centeredText(font,Component.literal(name),px+pw/2,py+(ph-8)/2,0xFFFFFFFF);arrow(g,px+pw-20,py+ph/2,a);}
 private void drawSetting(GuiGraphicsExtractor g,int px,int py,int pw,int ph,int i,float a,int mx,int my){if(a<=.01f)return;rounded(g,px,py,pw,ph,alpha(inside(mx,my,px,py,pw,ph)?0xFF494949:0xFF303030,a));g.centeredText(font,label(i),px+pw/2,py+(ph-8)/2,alpha(0xFFFFFFFF,a));}
 private static int alpha(int c,float a){return (Math.max(0,Math.min(255,(int)(a*255)))<<24)|(c&0xffffff);}
 private static void arrow(GuiGraphicsExtractor g,int cx,int cy,float a){int s=5;if(a<.5f){g.fill(cx-2,cy-s,cx,cy+s+1,0xffffffff);g.fill(cx,cy-s+2,cx+3,cy+s-1,0xffffffff);g.fill(cx+3,cy-s+4,cx+5,cy+s-3,0xffffffff);}else{g.fill(cx-s,cy-2,cx+s+1,cy,0xffffffff);g.fill(cx-s+2,cy,cx+s-1,cy+3,0xffffffff);g.fill(cx-s+4,cy+3,cx+s-3,cy+5,0xffffffff);}}
 private static boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
 private static void rounded(GuiGraphicsExtractor g,int x,int y,int w,int h,int c){int r=Math.min(9,Math.min(w/2,h/2));g.fill(x+r,y,x+w-r,y+h,c);g.fill(x,y+r,x+w,y+h-r,c);for(int q=0;q<r;q++){double dy=r-q-.5;int inset=(int)Math.ceil(r-Math.sqrt(r*r-dy*dy));g.fill(x+inset,y+q,x+w-inset,y+q+1,c);g.fill(x+inset,y+h-q-1,x+w-inset,y+h-q,c);}}
}
