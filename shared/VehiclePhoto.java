import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.*;

// Inheritance: a JPanel that shows a vehicle's photo, or a drawing if it has no photo
public class VehiclePhoto extends JPanel {
    private static final long serialVersionUID = 1L;
    private transient BufferedImage photo;
    private transient Icon drawing;

    public VehiclePhoto(BufferedImage photo, String vehicleType) {
        setOpaque(false);
        setPreferredSize(new Dimension(250, 140));
        setPhoto(photo);
        setVehicleType(vehicleType);
    }

    public void setPhoto(BufferedImage photo) {
        this.photo = photo;
        repaint();
    }

    public void setVehicleType(String vehicleType) {
        drawing = new VehicleIcon(vehicleType, 190);
        repaint();
    }

    // Overriding: draws the photo so it fills the space without being stretched
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (photo == null) {
            drawing.paintIcon(this, graphics, (getWidth() - drawing.getIconWidth()) / 2,
                    (getHeight() - drawing.getIconHeight()) / 2);
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double scale = Math.max((double) getWidth() / photo.getWidth(), (double) getHeight() / photo.getHeight());
        int width = (int) Math.ceil(photo.getWidth() * scale);
        int height = (int) Math.ceil(photo.getHeight() * scale);
        g.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
        g.drawImage(photo, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
        g.dispose();
    }
}
