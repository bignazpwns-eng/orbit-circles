package android.graphics;
import java.awt.*;import java.awt.geom.*;public class Canvas{public Graphics2D g;Shape old;public Canvas(Graphics2D g){this.g=g;}
void d(Shape s,Paint p){g.setPaint(p.sh!=null?p.sh.p:new java.awt.Color(p.col,true));if(p.st==Paint.Style.STROKE)g.draw(sk(s,p));else g.fill(s);}
Shape sk(Shape s,Paint p){g.setStroke(new BasicStroke(p.sw,p.cap==Paint.Cap.ROUND?1:0,1));return s;}
public void drawCircle(float x,float y,float r,Paint p){d(new Ellipse2D.Float(x-r,y-r,2*r,2*r),p);}
public void drawArc(RectF b,float s,float w,boolean c,Paint p){if(p.sh instanceof SweepGradient){SweepGradient q=(SweepGradient)p.sh;p.sh=null;int o=p.col;for(float a=0;a<w;a+=1){p.col=q.at(s+a+.5f).getRGB();drawArc(b,s+a,Math.min(1.2f,w-a),c,p);}p.col=o;p.sh=q;return;}d(new Arc2D.Float(b.left,b.top,b.right-b.left,b.bottom-b.top,-s,-w,Arc2D.OPEN),p);}
public void drawLine(float a,float b,float c,float e,Paint p){d(new Line2D.Float(a,b,c,e),p);}public void drawPath(Path q,Paint p){d(q.p,p);}
public void drawRoundRect(float a,float b,float c,float e,float f,float h,Paint p){d(new RoundRectangle2D.Float(a,b,c-a,e-b,2*f,2*h),p);}
public int save(){old=g.getClip();return 0;}public void restore(){g.setClip(old);}public boolean clipOutPath(Path p){Area a=new Area(new Rectangle(-999,-999,9999,9999));a.subtract(new Area(p.p));g.clip(a);return true;}
public void drawText(String s,float x,float y,Paint p){if(p.al==Paint.Align.CENTER)x-=p.measureText(s)/2;d(p.fo().createGlyphVector(Paint.R,s).getOutline(x,y),p);}}