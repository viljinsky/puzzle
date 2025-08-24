/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version3;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

class GridAdapter extends MouseAdapter{
    Component parent;
    Grid grid;
    ArrayList<Point> selected = new ArrayList<>();

    public GridAdapter(Component parent, Grid grid) {
        this.parent = parent;
        this.grid = grid;
        parent.addMouseListener(this);
        parent.addMouseMotionListener(this);
    }
    
    int xOffset,yOffset;

    @Override
    public void mousePressed(MouseEvent e) {
        if (!e.isControlDown()){
            selected.clear();
        }
        xOffset = e.getX();
        yOffset = e.getY();
        for(Point p: grid.points){
            if (new Rectangle(p.x-3,p.y-3,6,6).contains(e.getPoint())){
                selected.add(p);
                System.out.println(p);
            }
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        for(Point p: selected){
            p.x = p.x+ e.getX() - xOffset;
            p.y = p.y+ e.getY() - yOffset;
        }
//        System.out.println((e.getX()-xOffset)+" "+(e.getY()-yOffset));
        xOffset = e.getX() ;
        yOffset = e.getY() ;
        parent.repaint();

    }
    
    
    
    
    
}

class Grid{
    int cols,rows;
    int colwidth = 50;
    int rowheight = 50;
    
    ArrayList<Point> points;

    public Grid(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        initComponnet();
    }
    
    private void initComponnet(){
        points = new ArrayList<>();
        for(int col=0;col<=cols;col++){
            for(int row=0;row<=rows;row++){
                points.add(new Point(col*colwidth,row*rowheight));
            }
        }
    }
    
    public void drawPoint(Graphics g,Point p){
        g.drawRect(p.x-3,p.y-3,6,6);
        
    }
    
    Shape Curve(Point p1,Point p2){
        GeneralPath path = new GeneralPath();
        int dx = (p2.x-p1.x)/6; int dy = (p2.y- p1.y)/6;
        int x1 = p1.x;
        int x2 = x1 + 3*dx;
        int x3 = x1 ;
        int x4 = x1 + 3*dx;
        int x5 = x1 + 6*dx;
        int x6 = x1 ;
        int x7 = x1 + 6*dx;
        
        int y1 = p1.y;
        int y2 = y1 +dy;
        int y3 = y2 +dy+7;
        int y4 = y3 +dy+7;
        int y5 = y4 +dy-7;
        int y6 = y5 +dy-7;
        int y7 = y6 +dy;
        
        
        path.append(new CubicCurve2D.Double(x1,y1,x2,y2,x3,y3,x4,y4), true);
        path.append(new CubicCurve2D.Double(x4,y4,x5,y5,x6,y6,x7,y7), true);
        
        return path;
    }
    
    
    public Shape cellBound(int col,int row){
        GeneralPath path = new GeneralPath();
        path.append(new Line2D.Double(points.get(col*(rows+1) +row),points.get((col+1)*(rows+1)+row)), true);
        path.append(new Line2D.Double(points.get((col+1)*(rows+1) +row),points.get((col+1)*(rows+1) +row+1)), true);
        path.append(new Line2D.Double(points.get((col+1)*(rows+1) +row+1),points.get(col*(rows+1) +row+1)), true);
        path.append(new Line2D.Double(points.get(col*(rows+1) +row+1),points.get(col*(rows+1) +row)), true);
        return path;
    }
    
    public Dimension prefferedSize(){
        return new Dimension(cols*colwidth+1, rows*rowheight+1);
    }
}

class Panel extends JPanel{
    
    Grid grid = new Grid(10,15);
    GridAdapter gridAdapter = new GridAdapter(this, grid);

    public Panel() {
        setPreferredSize(grid.prefferedSize());
       
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D)g;
        for(int col=0;col<grid.cols;col++){
            for(int row=0;row<grid.rows;row++){
                Shape s = grid.cellBound(col, row);
                g.setColor(Color.YELLOW);
                g2.fill(s);
                g.setColor(Color.LIGHT_GRAY);
                g2.draw(s);
            }
        }
        g2.setColor(Color.GRAY);
        for (Point p: grid.points){
            grid.drawPoint(g2, p);
        }
        
        int col=2,row=3;
        Point p1 = grid.points.get(col*(grid.rows+1)+row);
        Point p2 = grid.points.get((col+1)*(grid.rows+1)+row);
        
        g2.setColor(Color.red);
        g2.draw(grid.Curve(p1, p2));
    }
    
    
    
}

/**
 *
 * @author viljinsky
 */
public class Main implements Runnable{

    @Override
    public void run() {
        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new Panel());
        frame.pack();
        frame.setVisible(true);
    }
    
    
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Main());
    }
    
}
