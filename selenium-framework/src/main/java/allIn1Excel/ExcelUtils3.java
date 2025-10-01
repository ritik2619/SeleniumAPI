package allIn1Excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelUtils3 {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private String filePath; 
 
    public ExcelUtils3(String sheetName,String pcid, String country) {
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet(sheetName); 
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("SophiaURL");
        header.createCell(1).setCellValue("AjoURL");
        header.createCell(2).setCellValue("SophiaPaywall_SS");
        header.createCell(3).setCellValue("AjoPaywall_SS");
        header.createCell(4).setCellValue("SophiaOfferID");
        header.createCell(5).setCellValue("AjoOffer ID");
        header.createCell(6).setCellValue("SophiaProduct Name");
        header.createCell(7).setCellValue("AjoProduct Name");
        header.createCell(8).setCellValue("SophiaProductPrice");
        header.createCell(9).setCellValue("AjoProductPrice");
        header.createCell(10).setCellValue("SophiaCheckoutPage_SS");
        header.createCell(11).setCellValue("AjoCheckoutPage_SS");
        header.createCell(12).setCellValue("Status");
        header.createCell(13).setCellValue("Validation Result");
        header.createCell(14).setCellValue("SophiaBulletPoint");
        header.createCell(15).setCellValue("AjoBulletPoint");
        header.createCell(16).setCellValue("BulletPoint Validation");
        header.createCell(17).setCellValue("BulletPoint Status");
        header.createCell(18).setCellValue("Sophia CommitmentType");
        header.createCell(19).setCellValue("Ajo CommitmentType");
        header.createCell(20).setCellValue("Sophia Selected commitmentType");
        header.createCell(21).setCellValue("Ajo Selected commitmentType");
        header.createCell(22).setCellValue("Sophia Chechkout Page");
        header.createCell(23).setCellValue("Ajo Chechkout Page");
        
       

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
       // filePath = "results/Paywall_Report_" + timestamp + ".xlsx";
       
        filePath = "results/Paywall_Report_" + timestamp + "_PCID=" + pcid + "_" + country + ".xlsx";
        
        

        
    }

    public static List<Map<String, String>> getTestCasesFromExcel(String inputFilePath) throws IOException {
        List<Map<String, String>> testCases = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(inputFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();
            Row headerRow = sheet.getRow(0);

            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String executeFlag = row.getCell(0).getStringCellValue();
                if (!"Y".equalsIgnoreCase(executeFlag)) continue;

                Map<String, String> testCase = new HashMap<>();
                for (int j = 1; j < headerRow.getPhysicalNumberOfCells(); j++) {
                    String key = headerRow.getCell(j).getStringCellValue();
                    Cell cell = row.getCell(j);
                    String value = "";
                    if (cell != null) {
                        switch (cell.getCellType()) {
                            case STRING:
                                value = cell.getStringCellValue().trim();
                                break;
                            case NUMERIC:
                                value = String.valueOf((int) cell.getNumericCellValue()); // removes .0
                                break;
                            case BOOLEAN:
                                value = String.valueOf(cell.getBooleanCellValue());
                                break;
                            default:
                                value = cell.toString().trim();
                        }
                    }
                    testCase.put(key, value);
                }
                testCases.add(testCase);
            }
        }
        return testCases;
    }
 
    public void writeRowWithImageSophiaAjo(int rowNum, String sophiaUrl, String ajoUrl,
                                           String SophiaPaywall_SS, String AjoPaywall_SS,
                                           String SophiaOfferID, String AjoOfferID,
                                           String SophiaProductName, String AjoProductName,
                                           String SophiaPrice, String AjoPrice,
                                           String SophiaChkOut_SS, String AjoChkOut_SS, 
                                           String SophiaBulletPoint, String AjoBulletPoint,
                                           String SophiaCommitmentType,String AjoCommitmentType,
                                           String SophiaSelectedcommitmentType, String AjoSelectedcommitmentType) throws IOException {
        Row row = sheet.createRow(rowNum);
        row.setHeight((short) (120 * 15));
        row.createCell(0).setCellValue(sophiaUrl);
        row.createCell(1).setCellValue(ajoUrl);
        row.createCell(2).setCellValue(SophiaPaywall_SS);
        row.createCell(3).setCellValue(AjoPaywall_SS);
        row.createCell(4).setCellValue(SophiaOfferID);
        row.createCell(5).setCellValue(AjoOfferID);
        row.createCell(6).setCellValue(SophiaProductName);
        row.createCell(7).setCellValue(AjoProductName);
        row.createCell(8).setCellValue(SophiaPrice);
        row.createCell(9).setCellValue(AjoPrice);
        row.createCell(10).setCellValue(SophiaChkOut_SS);
        row.createCell(11).setCellValue(AjoChkOut_SS);
        row.createCell(14).setCellValue(SophiaBulletPoint);
        row.createCell(15).setCellValue(AjoBulletPoint);
        row.createCell(18).setCellValue(SophiaCommitmentType);
        row.createCell(19).setCellValue(AjoCommitmentType);
        row.createCell(20).setCellValue(SophiaSelectedcommitmentType);
        row.createCell(21).setCellValue(AjoSelectedcommitmentType);
        
        

      //SophiaSelectedcommitmentType AjoSelectedcommitmentType
        addImageToCell(SophiaPaywall_SS, rowNum, 2, 3);
        addImageToCell(AjoPaywall_SS, rowNum, 3, 4);
        addImageToCell(SophiaChkOut_SS, rowNum, 10, 11);
        addImageToCell(AjoChkOut_SS, rowNum, 11, 12);

        boolean enableValidation = (sophiaUrl != null && !sophiaUrl.isEmpty() &&
                                    ajoUrl != null && !ajoUrl.isEmpty());
        if (enableValidation) {
            Cell statusCell = row.createCell(12);
            Cell resultCell = row.createCell(13);
            Cell BulletresultCell = row.createCell(16);
            Cell BulletresultCellStatus = row.createCell(17);
            Cell SophiaChechkoutPageStatus = row.createCell(22);
            Cell AjoChechkoutPageStatus = row.createCell(23);
            
            CellStyle passStyle = workbook.createCellStyle();
            CellStyle failStyle = workbook.createCellStyle();
            Font passFont = workbook.createFont();
            Font failFont = workbook.createFont();
            passFont.setColor(IndexedColors.GREEN.getIndex());
            failFont.setColor(IndexedColors.RED.getIndex());
            passStyle.setFont(passFont);
            failStyle.setFont(failFont);

            if (SophiaProductName != null && AjoProductName != null &&
                SophiaPrice != null && AjoPrice != null &&
                SophiaProductName.equalsIgnoreCase(AjoProductName) &&
                SophiaPrice.equalsIgnoreCase(AjoPrice)) {
                statusCell.setCellValue("PASS");
                statusCell.setCellStyle(passStyle);
                resultCell.setCellValue("Values Match");
                resultCell.setCellStyle(passStyle);
            } else {
                statusCell.setCellValue("FAIL");
                statusCell.setCellStyle(failStyle);
                resultCell.setCellValue("Values Mismatch");
                resultCell.setCellStyle(failStyle);
            }
            
            // SophiaBulletPoint AjoBulletPoint
            
            if (SophiaBulletPoint != null && AjoBulletPoint != null  &&
            		SophiaBulletPoint.equalsIgnoreCase(AjoBulletPoint) ) {
            	BulletresultCellStatus.setCellValue("PASS");
            	BulletresultCellStatus.setCellStyle(passStyle);
                    BulletresultCell.setCellValue("Values Match");
                    BulletresultCell.setCellStyle(passStyle);
                } else {
                	BulletresultCellStatus.setCellValue("FAIL");
                	BulletresultCellStatus.setCellStyle(failStyle);
                    BulletresultCell.setCellValue("Values Mismatch");
                    BulletresultCell.setCellStyle(failStyle);
                }
            
            //SophiaCommitmentType==SophiaSelectedcommitmentType  
            if (SophiaCommitmentType != null && SophiaSelectedcommitmentType != null  &&
            		SophiaCommitmentType.equalsIgnoreCase(SophiaSelectedcommitmentType) ) {
            	SophiaChechkoutPageStatus.setCellValue("Launched Correctly!!");
            	SophiaChechkoutPageStatus.setCellStyle(passStyle);
                    
                } else {
                	SophiaChechkoutPageStatus.setCellValue("Not Launched Correctly XX");
                	SophiaChechkoutPageStatus.setCellStyle(failStyle);
                   
                }
            
            //AjoCommitmentType==AjoSelectedcommitmentType
            if (AjoCommitmentType != null && AjoSelectedcommitmentType != null  &&
            		AjoCommitmentType.equalsIgnoreCase(AjoSelectedcommitmentType) ) {
            	AjoChechkoutPageStatus.setCellValue("Launched Correctly!!");
            	AjoChechkoutPageStatus.setCellStyle(passStyle);
                    
                } else {
                	AjoChechkoutPageStatus.setCellValue("Not Launched Correctly XX");
                	AjoChechkoutPageStatus.setCellStyle(failStyle);
                    
                }
            
            
            
        }
    }

    private void addImageToCell(String imagePath, int rowNum, int col1, int col2) throws IOException {
        if (imagePath == null || imagePath.isEmpty()) return;
        try (InputStream is = new FileInputStream(imagePath)) {
            byte[] bytes = IOUtils.toByteArray(is);
            int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
            XSSFDrawing drawing = sheet.createDrawingPatriarch();
            CreationHelper helper = workbook.getCreationHelper();
            ClientAnchor anchor = helper.createClientAnchor();
            anchor.setCol1(col1);
            anchor.setRow1(rowNum);
            anchor.setCol2(col2);
            anchor.setRow2(rowNum + 1);
            drawing.createPicture(anchor, pictureIdx);
        }
    }

    public void saveFile() throws IOException {
        File dir = new File("results");
        if (!dir.exists()) dir.mkdirs();
        try (FileOutputStream out = new FileOutputStream(filePath)) {
            workbook.write(out);
        }
        workbook.close();
        System.out.println("Excel file saved at: " + filePath);
    }
}
