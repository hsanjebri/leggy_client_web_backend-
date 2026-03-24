package ordering.application.Utils;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.*;
import ordering.domain.model.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
@Service
public class PdfGenerator {
    /**
     * Generates a PDF report for a single restaurant, displaying orders and financial details.
     *
     * @param restaurantName The name of the restaurant.
     * @param orders         The list of orders to be included in the report.
     * @param commissionPercentage The commission percentage applied by the restaurant.
     * @return A ByteArrayInputStream containing the PDF report.
     */
    public ByteArrayInputStream generateSingleRestaurantReport(
            String restaurantName,
            List<Order> orders,
            double commissionPercentage) {

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);

            // Add page numbers footer
            writer.setPageEvent(new PdfPageFooter());

            document.open();

            // 1. Add logo (aligned to top left)
            try {
                InputStream logoStream = new ClassPathResource("jasper/logo.png").getInputStream();
                Image logo = Image.getInstance(logoStream.readAllBytes());
                logo.scaleToFit(80, 80);
                logo.setAlignment(Image.ALIGN_LEFT); // Align to top-left
                logo.setAbsolutePosition(30, 770); // Adjust position based on your layout needs
                document.add(logo);
            } catch (Exception e) {
                System.err.println("Logo not found: " + e.getMessage());
            }

            // 2. Add the date of PDF generation
            Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            String currentDate = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
            Paragraph dateParagraph = new Paragraph("Generated on: " + currentDate, dateFont);
            dateParagraph.setAlignment(Element.ALIGN_RIGHT);
            document.add(dateParagraph);

            document.add(new Paragraph(" ")); // Empty space

            // 3. Add restaurant title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Paragraph title = new Paragraph("Orders Report for: " + restaurantName, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" ")); // Empty space

            // 4. Add restaurant commission and revenue before the table
            Font commissionFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Paragraph commissionParagraph = new Paragraph(
                    "Restaurant Commission: " + commissionPercentage + "%", commissionFont);
            document.add(commissionParagraph);


            document.add(new Paragraph(" ")); // Empty space

            // 5. Create the table
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new int[]{3, 4, 2, 5, 2});

            // Table Header
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            PdfPCell hcell;

            hcell = new PdfPCell(new Phrase("Order ID", headFont));
            styleHeader(hcell);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Client Name", headFont));
            styleHeader(hcell);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Total", headFont));
            styleHeader(hcell);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Delivery Address", headFont));
            styleHeader(hcell);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Status", headFont));
            styleHeader(hcell);
            table.addCell(hcell);

            // Table rows
            for (Order order : orders) {
                table.addCell(order.getId());
                table.addCell(order.getClient().getFirstName() + " " + order.getClient().getLastName());
                table.addCell(String.format("%.2f CFA", order.getTotal()));
                table.addCell(order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "-");
                table.addCell(order.getOrderStatus().toString());
            }

            document.add(table);

            // 6. Add total orders and total revenue from commissions after the table
            int totalOrders = orders.size();
            Paragraph totalOrdersParagraph = new Paragraph("Total Orders: " + totalOrders, commissionFont);
            document.add(totalOrdersParagraph);

// ✅ New: Total revenue from completed orders
            double completedOrdersRevenue = orders.stream()
                    .filter(order -> order.getOrderStatus().toString().equalsIgnoreCase("COMPLETED"))
                    .mapToDouble(Order::getTotal)
                    .sum();

            Paragraph completedRevenueParagraph = new Paragraph(
                    "Revenue from Completed Orders: " + String.format("%.2f CFA", completedOrdersRevenue), commissionFont);
            document.add(completedRevenueParagraph);



            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void styleHeader(PdfPCell header) {
        header.setBackgroundColor(Color.LIGHT_GRAY);
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setVerticalAlignment(Element.ALIGN_MIDDLE);
        header.setPadding(5);
    }

    // Inner class to add page numbers
    static class PdfPageFooter extends PdfPageEventHelper {
        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 8);

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            Phrase footer = new Phrase("Page " + writer.getPageNumber(), footerFont);
            ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER,
                    footer,
                    (document.right() - document.left()) / 2 + document.leftMargin(),
                    document.bottom() - 10, 0);
        }
    }
}
