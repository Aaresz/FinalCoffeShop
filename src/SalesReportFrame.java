import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class SalesReportFrame extends JFrame {
    private JPanel SalesReportPage;
    private JLabel TitleLabel;
    private JTable SalesTable;
    private JLabel TotalOrdersLabel;
    private JLabel TotalRevenueLabel;
    private JButton RefreshButton;
    private JButton DetailButton;
    private JButton BackButton;

    private final Color bgMain = new Color(217, 168, 131);
    private final Color bgPanel = new Color(232, 205, 181);
    private final Color bgButton = new Color(176, 132, 95);
    private final Color textBrown = new Color(108, 67, 40);
    private final Color borderBrown = new Color(120, 72, 40);

    public SalesReportFrame() {
        setTitle("Sales Report");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setLocationRelativeTo(null);

        buildUI();
        applyTheme();
        setupActions();
        loadTable();

        setContentPane(SalesReportPage);
        setVisible(true);
    }

    private void buildUI() {
        SalesReportPage = new JPanel(new BorderLayout(15, 15));
        SalesReportPage.setBorder(new EmptyBorder(20, 20, 20, 20));
        SalesReportPage.setBackground(bgMain);

        TitleLabel = new JLabel("SALES REPORT", SwingConstants.CENTER);

        SalesTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(SalesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderBrown, 2));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 2, 20, 10));
        summaryPanel.setOpaque(true);
        summaryPanel.setBackground(bgPanel);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderBrown, 2),
                new EmptyBorder(12, 12, 12, 12)
        ));

        TotalOrdersLabel = new JLabel("Total Orders: 0");
        TotalRevenueLabel = new JLabel("Total Revenue: 0.0");

        summaryPanel.add(TotalOrdersLabel);
        summaryPanel.add(TotalRevenueLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        buttonPanel.setOpaque(false);

        RefreshButton = new JButton("REFRESH");
        DetailButton = new JButton("VIEW DETAIL");
        BackButton = new JButton("BACK");

        buttonPanel.add(RefreshButton);
        buttonPanel.add(DetailButton);
        buttonPanel.add(BackButton);

        JPanel southPanel = new JPanel(new BorderLayout(12, 12));
        southPanel.setOpaque(false);
        southPanel.add(summaryPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        SalesReportPage.add(TitleLabel, BorderLayout.NORTH);
        SalesReportPage.add(scrollPane, BorderLayout.CENTER);
        SalesReportPage.add(southPanel, BorderLayout.SOUTH);
    }

    private void applyTheme() {
        Font titleFont = new Font("UD Digi Kyokasho NK", Font.BOLD, 36);
        Font uiFont = new Font("UD Digi Kyokasho NK", Font.BOLD, 20);

        applyFontToAll(SalesReportPage, uiFont);
        TitleLabel.setFont(titleFont);
        TitleLabel.setForeground(textBrown);

        TotalOrdersLabel.setForeground(textBrown);
        TotalRevenueLabel.setForeground(textBrown);

        styleButton(RefreshButton);
        styleButton(DetailButton);
        styleButton(BackButton);

        SalesTable.setRowHeight(34);
        SalesTable.setBackground(bgPanel);
        SalesTable.setForeground(textBrown);
        SalesTable.setGridColor(borderBrown);
        SalesTable.setSelectionBackground(new Color(191, 150, 116));
        SalesTable.setSelectionForeground(Color.WHITE);

        JTableHeader header = SalesTable.getTableHeader();
        header.setBackground(bgButton);
        header.setForeground(new Color(255, 244, 230));
        header.setFont(uiFont);
        header.setBorder(BorderFactory.createLineBorder(borderBrown, 2));
    }

    private void setupActions() {
        RefreshButton.addActionListener(e -> loadTable());

        DetailButton.addActionListener(e -> showSelectedOrderDetail());

        BackButton.addActionListener(e -> {
            new ManagementFrame();
            dispose();
        });
    }

    private void loadTable() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Order No.");
        model.addColumn("Items Count");
        model.addColumn("Items Preview");
        model.addColumn("Total");

        int index = 1;
        for (Order order : AppSession.salesReport.getOrders()) {
            StringBuilder preview = new StringBuilder();

            for (int i = 0; i < order.getItems().size(); i++) {
                OrderItem item = order.getItems().get(i);
                preview.append(item.getProduct().getName());
                if (i < order.getItems().size() - 1) {
                    preview.append(", ");
                }
            }

            model.addRow(new Object[]{
                    index,
                    order.getItems().size(),
                    preview.toString(),
                    order.getTotal()
            });
            index++;
        }

        SalesTable.setModel(model);

        TotalOrdersLabel.setText("Total Orders: " + AppSession.salesReport.getTotalOrders());
        TotalRevenueLabel.setText("Total Revenue: " + AppSession.salesReport.getTotalRevenue());
    }

    private void showSelectedOrderDetail() {
        int row = SalesTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order");
            return;
        }

        Order order = AppSession.salesReport.getOrders().get(row);

        StringBuilder detail = new StringBuilder();
        detail.append("===== ORDER DETAIL =====\n\n");

        for (OrderItem item : order.getItems()) {
            detail.append(item.getProduct().getName())
                    .append(" [")
                    .append(item.getTemperature())
                    .append(", ")
                    .append(item.getSweetness())
                    .append("] x ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(item.getSubTotal())
                    .append("\n");
        }

        detail.append("\n--------------------------\n");
        detail.append("Total: ").append(order.getTotal());

        JTextArea area = new JTextArea(detail.toString(), 14, 35);
        area.setEditable(false);
        area.setFont(new Font("UD Digi Kyokasho NK", Font.BOLD, 18));
        area.setBackground(bgPanel);
        area.setForeground(textBrown);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderBrown, 2));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Sales Detail",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void styleButton(JButton button) {
        button.setBackground(bgButton);
        button.setForeground(new Color(255, 244, 230));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(borderBrown, 2));
    }

    private void applyFontToAll(Component component, Font font) {
        component.setFont(font);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyFontToAll(child, font);
            }
        }
    }
}