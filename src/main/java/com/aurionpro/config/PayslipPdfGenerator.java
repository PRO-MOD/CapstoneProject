package com.aurionpro.config;


import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.aurionpro.dto.PayslipResponseDTO;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;


public class PayslipPdfGenerator {

    public static ByteArrayInputStream generatePayslipPdf(PayslipResponseDTO payslip) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

         
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Payslip - " + payslip.getOrganizationName(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            
            PdfPTable empTable = new PdfPTable(2);
            empTable.setWidthPercentage(100);
            empTable.setSpacingBefore(10f);
            empTable.setSpacingAfter(10f);

            empTable.addCell("Employee Name:");
            empTable.addCell(payslip.getEmployeeName());

            empTable.addCell("Department:");
            empTable.addCell(payslip.getDepartmentName());

            empTable.addCell("Organization:");
            empTable.addCell(payslip.getOrganizationName());

            empTable.addCell("Month:");
            empTable.addCell(String.valueOf(payslip.getMonth()));

            document.add(empTable);

           
            PdfPTable salaryTable = new PdfPTable(2);
            salaryTable.setWidthPercentage(100);
            salaryTable.setSpacingBefore(15f);
            salaryTable.setSpacingAfter(15f);

            addSalaryRow(salaryTable, "Basic Salary", payslip.getBasicSalary());
            addSalaryRow(salaryTable, "HRA", payslip.getHra());
            addSalaryRow(salaryTable, "DA", payslip.getDa());
            addSalaryRow(salaryTable, "Other Allowances", payslip.getOtherAllowances());
            addSalaryRow(salaryTable, "PF", payslip.getPf());
            addSalaryRow(salaryTable, "Bonus", payslip.getBonus());
            addSalaryRow(salaryTable, "Gross Salary", payslip.getGrossSalary());
            addSalaryRow(salaryTable, "Deductions", payslip.getDeductions());
            addSalaryRow(salaryTable, "Net Salary", payslip.getNetSalary());

            document.add(salaryTable);

           
            Paragraph footer = new Paragraph(
                    "This is a system-generated payslip. No signature is required.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, Color.GRAY)
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            document.add(footer);

            document.close();

        } catch (DocumentException e) {
            throw new RuntimeException("Error generating payslip PDF: " + e.getMessage());
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private static void addSalaryRow(PdfPTable table, String label, Double value) {
        table.addCell(label);
        table.addCell(String.format("%.2f", value != null ? value : 0.0));
    }
}
