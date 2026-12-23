package de.cilli.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
final class CilliSettings extends Screen {
    private final Screen parent;
    private boolean editor=false, held=false;
    private String selected=null;
    private int dx,dy;
    private int filter;
    CilliSettings(Screen parent){super(Component.literal("CILLI"));this.parent=parent;}
    private boolean hit(int mx,int my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    private void text(GuiGraphicsExtractor g,String s,int x,int y,int c){g.text(Minecraft.getInstance().font,s,x,y,c,false);}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        long window=GLFW.glfwGetCurrentContext();
        boolean down=window!=0 && GLFW.glfwGetMouseButton(window,GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS;
        boolean click=down&&!held; held=down;
        int orange=0xFFFF922B, white=0xFFF5F5F5;
        if(editor){
            g.fill(0,0,width,height,0x55201A15);
            if(click){selected=null; for(String k:CilliClient.KEYS){if(!CilliClient.enabled(k))continue; int x=CilliClient.pos(k+".x",6),y=CilliClient.pos(k+".y",CilliClient.defaultY(k)); if(hit(mx,my,x,y,CilliClient.boxW(k),CilliClient.boxH(k))){selected=k;dx=mx-x;dy=my-y;}}}
            if(down&&selected!=null){CilliClient.move(selected,Math.max(0,Math.min(width-CilliClient.boxW(selected),mx-dx)),Math.max(0,Math.min(height-CilliClient.boxH(selected),my-dy)));}
            if(!down)selected=null;
            for(String k:CilliClient.KEYS)if(CilliClient.enabled(k))CilliClient.draw(g,k,CilliClient.pos(k+".x",6),CilliClient.pos(k+".y",CilliClient.defaultY(k)),true);
            g.fill(width/2-75,height-22,width/2+75,height,0xFF27221E);text(g,"Done | Drag HUD elements",width/2-70,height-15,white);
            if(click&&hit(mx,my,width/2-75,height-22,150,22)){editor=false;selected=null;} return;
        }
        g.fill(0,0,width,height,0xF0161412); int left=12, top=58; int cw=Math.max(70,(width-36)/2), ch=24;
        CilliClient.logo(g,12,8,2);text(g,"by Yunus",12,33,white);text(g,"MODULES / ALPHA 0.4.1",90,12,orange);
        String[] filters={"ALL","HUD","PVP","SURVIVAL"};
        text(g,"Filter: "+filters[filter],12,45,white);
        if(click&&hit(mx,my,8,40,100,16))filter=(filter+1)%filters.length;
        String[] keys={"brand","fps","coordinates","armor","ping","effects","keystrokes","cps","zoom"};
        String[] names={"CILLI","FPS","Coordinates","Armor HUD","Ping","Effects","Keystrokes","CPS","Zoom (C)"};
        int j=0;
        for(int i=0;i<keys.length;i++){
            String k=keys[i];
            if(filter==1&&i==8||filter==2&&!(i==3||i==4||i>=6)||filter==3&&!(i==2||i==3||i==5||i==8))continue;
            int x=left+(j%2)*(cw+8),y=top+(j/2)*(ch+3);j++;
            boolean on=CilliClient.enabled(k);
            g.fill(x,y,x+cw,y+ch,hit(mx,my,x,y,cw,ch)?0xFF39312B:0xFF25211E);
            text(g,names[i],x+5,y+4,white);
            g.fill(x+5,y+14,x+25,y+21,on?orange:0xFF555555);
            if(i!=8){g.fill(x+cw-24,y+13,x+cw-15,y+22,CilliClient.tint(k));text(g,"O",x+cw-11,y+13,white);}
            if(click&&hit(mx,my,x,y,cw,ch)){
                if(i!=8&&mx>=x+cw-24&&my>=y+12){
                    if(mx<x+cw-13)CilliClient.set(k+".color",CilliClient.pos(k+".color",0)+1);
                    else CilliClient.set(k+".opacity",CilliClient.pos(k+".opacity",217)>100?70:217);
                }else CilliClient.toggle(k);
            }
        }
        int y=top+((j+1)/2)*(ch+3);
        g.fill(left,y,left+cw,y+20,orange);text(g,"HUD EDITOR",left+5,y+5,0xFF171411);
        g.fill(left+cw+8,y,left+2*cw+8,y+20,0xFF39312B);text(g,"BACK",left+cw+14,y+5,white);
        if(click&&hit(mx,my,left,y,cw,20))editor=true;else if(click&&hit(mx,my,left+cw+8,y,cw,20))onClose();
    }
    @Override public void onClose(){if(editor){editor=false;return;}Minecraft.getInstance().setScreenAndShow(parent);}
}
