package com.orbitcircles.widget; import java.util.*;
final class FreeLayout { boolean trio; final float w,h; final ArrayList<Node> nodes=new ArrayList<>(); FreeLayout(float a,float b){w=a;h=b;}
 static final class Node{int action,type;float r,x,y;CircleOptions style;Node(float a,float b,float c,int t){} Node copy(){return this;}}
 static final class Resolved { final int action,type; final float r,x,y; final CircleOptions style;
 Resolved(float a,float b,float c,int t,CircleOptions s){this(a,b,c,t,s,0);} Resolved(float a,float b,float c,int t,CircleOptions s,int i){x=a;y=b;r=c;type=t;style=s;action=i;} }
 static boolean special(int t){return true;} static int styleRole(int t){return 0;} int newType(){return 0;} Resolved[] resolve(float a,float b,boolean c){return null;}
 String encodeBase(){return "";} static FreeLayout decodeBase(String s){return null;} FreeLayout copyBase(){return this;} FreeLayout reCanvasBase(float a,float b){return this;} static FreeLayout fromGeometryBase(DialGeometry g){return null;} }
