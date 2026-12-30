package android.graphics;
public class LinearGradient extends Shader{public LinearGradient(float a,float b,float c,float d,int[] k,float[] s,TileMode t){p=new java.awt.LinearGradientPaint(a,b,c,d,s==null?new float[]{0,1}:s,cs(k));}
static java.awt.Color[] cs(int[] k){java.awt.Color[] r=new java.awt.Color[k.length];for(int i=0;i<k.length;i++)r[i]=new java.awt.Color(k[i],true);return r;}}