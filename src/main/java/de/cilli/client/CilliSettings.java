package de.cilli.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class CilliSettings extends Screen {
    private final Screen parent;
    private boolean editor;
    private String selected;
    private int filter;
    private final String[] filters={"ALL","HUD","PVP","SURVIVAL"};
    private final String[] keys={"brand","fps","coordinates","armor","ping","effects","keystrokes","cps","zoom"};
    private final String[] names={"CILLI","FPS","Coordinates","Armor HUD","Ping","Effects","Keystrokes","CPS","Zoom (C)"};
    CilliSettings(Screen parent){super(Component.literal("CILLI"));this.parent=parent;}
    private void button(String label,int x,int y,int w,int h,Button.OnPress action){addRenderableWidget(Button.builder(Component.literal(label),action).bounds(x,y,w,h).build());}
    private void rebuild(){clearWidgets();init();}
    @Override protected void init(){
        int left=12, cw=Math.max(70,(width-36)/2);
        if(editor){
            button("Done",width-76,height-24,70,20,b->{selected=null;editor=false;rebuild();});
            int y=6;
            for(int i=0;i<CilliClient.KEYS.length;i++){
                String k=CilliClient.KEYS[i]; if(!CilliClient.enabled(k))continue;
                button(CilliClient.TITLES[i],width-100,y,94,18,b->{selected=k;rebuild();}); y+=19;
            }
            if(selected!=null){
                button("Save",6,height-24,52,20,b->{selected=null;CilliClient.save();rebuild();});
                button("<",62,height-24,22,20,b->nudge(-5,0));
                button(">",86,height-24,22,20,b->nudge(5,0));
                button("^",110,height-24,22,20,b->nudge(0,-5));
                button("v",134,height-24,22,20,b->nudge(0,5));
            }
            return;
        }
        button("Filter: "+filters[filter],12,40,110,18,b->{filter=(filter+1)%filters.length;rebuild();});
        button("HUD: "+(CilliClient.enabled("hud")?"ON":"OFF"),width-90,40,78,18,b->{CilliClient.toggle("hud");rebuild();});
        int j=0;
        for(int i=0;i<keys.length;i++){
            String k=keys[i];
            if(filter==1&&i==8||filter==2&&!(i==3||i==4||i>=6)||filter==3&&!(i==2||i==3||i==5||i==8))continue;
            int x=left+(j%2)*(cw+8),y=62+(j/2)*24;j++;
            int extra=i==8?0:42;
            button(names[i]+(CilliClient.enabled(k)?" +":" -"),x,y,cw-extra,20,b->{CilliClient.toggle(k);rebuild();});
            if(extra>0){button("C",x+cw-40,y,19,20,b->{CilliClient.set(k+".color",CilliClient.pos(k+".color",0)+1);});button("O",x+cw-20,y,20,20,b->{CilliClient.set(k+".opacity",CilliClient.pos(k+".opacity",217)>100?70:217);});}
        }
        int y=62+((j+1)/2)*24;
        button("HUD EDITOR",left,y,cw,20,b->{editor=true;rebuild();});
        button("BACK",left+cw+8,y,cw,20,b->onClose());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){
        int orange=0xFFFF922B, white=0xFFF5F5F5;
        if(editor){
            g.fill(0,0,width,height,0x55201A15);
            for(String k:CilliClient.KEYS)if(CilliClient.enabled(k))CilliClient.draw(g,k,CilliClient.pos(k+".x",6),CilliClient.pos(k+".y",CilliClient.defaultY(k)),true);
            g.text(Minecraft.getInstance().font,selected==null?"Select HUD on right":"Use arrow buttons to move HUD",6,height-38,white,true);
        }else{
            g.fill(0,0,width,height,0xFF161412);g.fill(0,0,width,3,orange);
            CilliClient.logo(g,12,8,2);g.text(Minecraft.getInstance().font,"by Yunus",12,33,white,false);
            g.text(Minecraft.getInstance().font,"MODULES / ALPHA 0.4.3",90,12,orange,false);
        }
        super.extractRenderState(g,mx,my,delta);
    }
    private void nudge(int dx,int dy){
        if(selected==null)return;
        int x=CilliClient.pos(selected+".x",6),y=CilliClient.pos(selected+".y",CilliClient.defaultY(selected));
        CilliClient.move(selected,Math.max(0,Math.min(width-CilliClient.boxW(selected),x+dx)),Math.max(0,Math.min(height-CilliClient.boxH(selected),y+dy)));
    }
    void updateEditor(){
        if(!editor||selected==null)return;
        int x=CilliClient.pos(selected+".x",6),y=CilliClient.pos(selected+".y",CilliClient.defaultY(selected));
        int dx=(CilliInput.key(79)?2:0)-(CilliInput.key(80)?2:0),dy=(CilliInput.key(81)?2:0)-(CilliInput.key(82)?2:0);
        if(dx!=0||dy!=0)CilliClient.move(selected,Math.max(0,Math.min(width-CilliClient.boxW(selected),x+dx)),Math.max(0,Math.min(height-CilliClient.boxH(selected),y+dy)));
    }
    @Override public void onClose(){if(editor){selected=null;editor=false;rebuild();return;}Minecraft.getInstance().setScreenAndShow(parent);}
}
