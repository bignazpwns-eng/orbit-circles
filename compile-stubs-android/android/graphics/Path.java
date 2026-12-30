package android.graphics;
import java.awt.geom.*;public class Path{public enum Direction{CW}public enum Op{UNION,INTERSECT,DIFFERENCE}Path2D.Float p=new Path2D.Float();
public void moveTo(float a,float b){p.moveTo(a,b);}public void lineTo(float a,float b){p.lineTo(a,b);}public void close(){p.closePath();}
public void addCircle(float x,float y,float r,Direction d){p.append(new Ellipse2D.Float(x-r,y-r,2*r,2*r),false);}public void addRect(float a,float b,float c,float d,Direction e){p.append(new Rectangle2D.Float(a,b,c-a,d-b),false);}
public boolean op(Path o,Op k){p.setWindingRule(1);Area a=new Area(p),b=new Area(o.p);if(k==Op.UNION)a.add(b);else if(k==Op.INTERSECT)a.intersect(b);else a.subtract(b);p=new Path2D.Float(a);return true;}}