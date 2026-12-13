import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

// Inheritance: a small calendar. First click sets the start date, second click the return date.
public class DateRangePicker extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter MONTH_NAME = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final Runnable onChange;
    private final JLabel monthLabel = Theme.label("", 15f, true, Theme.TEXT);
    private final JButton previousButton = new JButton("<");
    private final JPanel dayGrid = new JPanel(new GridLayout(7, 7, 3, 3));
    private YearMonth month = YearMonth.now();
    private LocalDate startDate;
    private LocalDate endDate;

    public DateRangePicker(Runnable onChange) {
        super(new BorderLayout(0, 10));
        this.onChange = onChange;
        setOpaque(false);
        dayGrid.setOpaque(false);

        JButton nextButton = new JButton(">");
        previousButton.getAccessibleContext().setAccessibleName("Previous month");
        nextButton.getAccessibleContext().setAccessibleName("Next month");
        previousButton.addActionListener(e -> showMonth(month.minusMonths(1)));
        nextButton.addActionListener(e -> showMonth(month.plusMonths(1)));
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(previousButton, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(nextButton, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(dayGrid, BorderLayout.CENTER);
        showMonth(month);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    private void showMonth(YearMonth newMonth) {
        month = newMonth;
        monthLabel.setText(month.format(MONTH_NAME));
        previousButton.setEnabled(month.isAfter(YearMonth.now()));
        dayGrid.removeAll();
        for (String name : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
            JLabel label = Theme.label(name, 12f, false, Theme.MUTED);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            dayGrid.add(label);
        }
        int emptyCells = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int cell = 0; cell < 42; cell++) {
            int day = cell - emptyCells + 1;
            if (day < 1 || day > month.lengthOfMonth()) {
                dayGrid.add(new JLabel());
            } else {
                dayGrid.add(createDayButton(month.atDay(day)));
            }
        }
        dayGrid.revalidate();
        dayGrid.repaint();
    }

    private JButton createDayButton(LocalDate date) {
        JButton button = new JButton(String.valueOf(date.getDayOfMonth()));
        button.setMargin(new Insets(4, 2, 4, 2));
        button.setPreferredSize(new Dimension(42, 34));
        button.putClientProperty("JButton.buttonType", "borderless");
        button.setEnabled(!date.isBefore(LocalDate.now()));
        button.getAccessibleContext().setAccessibleName(date.format(Theme.DATE));
        boolean isEdge = date.equals(startDate) || date.equals(endDate);
        boolean isInside = startDate != null && endDate != null && date.isAfter(startDate) && date.isBefore(endDate);
        if (isEdge) {
            button.setBackground(Theme.BLUE);
            button.setForeground(Color.WHITE);
        } else if (isInside) {
            button.setBackground(new Color(214, 228, 244));
        }
        button.addActionListener(e -> select(date));
        return button;
    }

    private void select(LocalDate date) {
        if (startDate == null || endDate != null || !date.isAfter(startDate)) {
            startDate = date;
            endDate = null;
        } else {
            endDate = date;
        }
        showMonth(month);
        onChange.run();
    }
}
